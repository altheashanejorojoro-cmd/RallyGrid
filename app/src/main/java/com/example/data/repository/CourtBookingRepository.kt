package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.local.BookingEntity
import com.example.data.local.CachedSlotEntity
import com.example.data.local.GuestPreferences
import com.example.data.local.PickleballDao
import com.example.data.local.PickleballDatabase
import com.example.data.local.SavedCustomerContact
import com.example.data.local.SyncStatus
import com.example.data.model.BookingDoc
import com.example.data.model.CourtSlotDoc
import com.example.data.model.OperationType
import com.example.data.model.PickleballCatalog
import com.example.data.model.handleFirestoreError
import com.example.data.remote.FirestoreInitResult
import com.example.data.remote.SafeFirestoreProvider
import com.example.util.CryptoUtils
import com.example.util.NetworkMonitor
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID
import kotlin.random.Random

sealed interface ReservationResult {
    data class SyncedOnline(val booking: BookingEntity) : ReservationResult
    data class SavedOfflinePending(val booking: BookingEntity) : ReservationResult
    data class SlotConflict(val message: String) : ReservationResult
    data class ValidationError(val message: String) : ReservationResult
}

data class SyncSummary(
    val syncedCount: Int,
    val conflictCount: Int,
    val stillPendingCount: Int
)

class CourtBookingRepository(
    private val db: FirebaseFirestore?,
    private val dao: PickleballDao,
    private val guestPrefs: GuestPreferences,
    private val networkMonitor: NetworkMonitor,
    val cloudUnavailableReason: String? = null
) {
    private constructor(
        appContext: Context,
        initResult: FirestoreInitResult
    ) : this(
        db = initResult.firestore,
        dao = PickleballDatabase.getInstance(appContext).pickleballDao(),
        guestPrefs = GuestPreferences(appContext),
        networkMonitor = NetworkMonitor(appContext),
        cloudUnavailableReason = initResult.errorMessage
    )

    constructor(context: Context) : this(
        appContext = context.applicationContext ?: context,
        initResult = SafeFirestoreProvider.initialize(context.applicationContext ?: context)
    )

    val isCloudAvailable: Boolean
        get() = db != null

    val isOnline: Flow<Boolean> = networkMonitor.isOnline
    val savedContact: Flow<SavedCustomerContact> = guestPrefs.savedContact

    fun observeBookedSlots(dateKey: String): Flow<List<CachedSlotEntity>> =
        dao.observeBookedSlotsForDate(dateKey)
            .catch { error ->
                Log.e(TAG, "Error observing cached slots for $dateKey", error)
                emit(emptyList())
            }

    fun observeMyBookings(): Flow<List<BookingEntity>> =
        dao.observeAllBookings()
            .catch { error ->
                Log.e(TAG, "Error observing local bookings", error)
                emit(emptyList())
            }

    /**
     * Real-time Firestore snapshot listener for public court availability on [dateKey].
     * Mirrors server state into Room while preserving any unsynced local offline reservations.
     */
    fun syncCourtSlotsRealtime(dateKey: String): Flow<Result<Unit>> = flow {
        val firestore = db
        if (firestore == null) {
            emit(Result.failure(IllegalStateException(cloudUnavailableReason ?: "Firestore unavailable")))
            return@flow
        }

        val path = "court_slots"
        var guestId: String? = null
        try {
            guestId = guestPrefs.getOrCreateGuestId()
            firestore.collection(path)
                .whereEqualTo("dateKey", dateKey)
                .snapshots()
                .map { querySnapshot ->
                    val docs = querySnapshot.documents.mapNotNull { snap ->
                        try {
                            snap.toObject(
                                CourtSlotDoc::class.java,
                                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                            )
                        } catch (e: Exception) {
                            Log.w(TAG, "Skipping malformed court_slot document ${snap.id}", e)
                            null
                        }
                    }
                    val myBookings = dao.getPendingSyncBookings()
                    val myOwnedBookingHashes = myBookings.map {
                        CryptoUtils.sha256Hex("${it.guestId}:${it.bookingId}")
                    }.toSet()

                    val bookedEntities = docs
                        .filter { it.status == "booked" }
                        .map { doc ->
                            val slotId = doc.id.ifBlank {
                                "${doc.courtId}_${doc.dateKey}_${doc.hour}"
                            }
                            CachedSlotEntity(
                                slotId = slotId,
                                courtId = doc.courtId,
                                dateKey = doc.dateKey,
                                hour = doc.hour.toInt(),
                                bookingCode = doc.bookingCode,
                                lockHash = doc.lockHash,
                                status = doc.status,
                                isOwnedByThisDevice = doc.lockHash in myOwnedBookingHashes,
                                isPendingLocal = false,
                                updatedAtMillis = doc.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
                            )
                        }

                    dao.clearSyncedSlotsForDate(dateKey)
                    if (bookedEntities.isNotEmpty()) {
                        dao.upsertSlots(bookedEntities)
                    }
                    Result.success(Unit)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    handleFirestoreError(rootError, OperationType.LIST, path, guestId)
                    emit(Result.failure(rootError))
                }
                .collect { emit(it) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path, guestId)
            emit(Result.failure(e))
        }
    }

    /**
     * Real-time listener for this guest's own reservations in Firestore, merging safely with
     * any local offline-queued bookings in Room.
     */
    fun syncMyBookingsRealtime(): Flow<Result<Unit>> = flow {
        val firestore = db
        if (firestore == null) {
            emit(Result.failure(IllegalStateException(cloudUnavailableReason ?: "Firestore unavailable")))
            return@flow
        }

        var guestId = "unknown_guest"
        var path = "guests/unknown_guest/bookings"
        try {
            guestId = guestPrefs.getOrCreateGuestId()
            path = "guests/$guestId/bookings"
            firestore.collection("guests")
                .document(guestId)
                .collection("bookings")
                .snapshots()
                .map { querySnapshot ->
                    val remoteDocs = querySnapshot.documents.mapNotNull { snap ->
                        try {
                            snap.toObject(
                                BookingDoc::class.java,
                                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                            )
                        } catch (e: Exception) {
                            Log.w(TAG, "Skipping malformed booking document ${snap.id}", e)
                            null
                        }
                    }
                    val toUpsert = mutableListOf<BookingEntity>()
                    for (doc in remoteDocs) {
                        val bookingId = doc.id
                        if (bookingId.isBlank()) continue
                        val existingLocal = dao.getBookingById(bookingId)
                        // Never overwrite unsynced local mutations
                        if (existingLocal != null &&
                            (existingLocal.syncStatus == SyncStatus.PENDING_SYNC.name ||
                                existingLocal.syncStatus == SyncStatus.CANCELLED_PENDING_SYNC.name)
                        ) {
                            continue
                        }
                        val syncStatus = if (doc.status == "cancelled") {
                            SyncStatus.CANCELLED.name
                        } else {
                            SyncStatus.SYNCED.name
                        }
                        toUpsert.add(
                            BookingEntity(
                                bookingId = bookingId,
                                guestId = doc.guestId,
                                bookingCode = doc.bookingCode,
                                courtId = doc.courtId,
                                courtName = doc.courtName,
                                dateKey = doc.dateKey,
                                startHour = doc.startHour.toInt(),
                                durationHours = doc.durationHours.toInt(),
                                customerName = doc.customerName,
                                customerPhone = doc.customerPhone,
                                playerCount = doc.playerCount.toInt().coerceIn(1, 16),
                                totalPhp = doc.totalPhp.toInt(),
                                depositPhp = doc.depositPhp.toInt(),
                                rateSummary = doc.rateSummary,
                                notes = doc.notes,
                                status = doc.status,
                                syncStatus = syncStatus,
                                errorNote = null,
                                createdAtMillis = doc.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                                updatedAtMillis = doc.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
                            )
                        )
                    }
                    if (toUpsert.isNotEmpty()) {
                        dao.upsertBookings(toUpsert)
                    }
                    Result.success(Unit)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    handleFirestoreError(rootError, OperationType.LIST, path, guestId)
                    emit(Result.failure(rootError))
                }
                .collect { emit(it) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path, guestId)
            emit(Result.failure(e))
        }
    }

    suspend fun createReservation(
        courtId: String,
        dateKey: String,
        startHour: Int,
        durationHours: Int,
        customerName: String,
        customerPhone: String,
        playerCount: Int,
        notes: String?
    ): ReservationResult {
        val cleanName = customerName.trim()
        val cleanPhone = customerPhone.trim()
        val cleanNotes = notes?.trim()?.takeIf { it.isNotBlank() }?.take(200)

        if (cleanName.length !in 2..80) {
            return ReservationResult.ValidationError("Please enter your full name (2–80 characters).")
        }
        val digitCount = cleanPhone.count { it.isDigit() }
        if (digitCount < 7 || cleanPhone.length !in 7..24) {
            return ReservationResult.ValidationError("Please enter a valid mobile or phone number.")
        }
        if (playerCount !in 1..16) {
            return ReservationResult.ValidationError("Please choose how many players are playing (1–16).")
        }
        if (startHour < PickleballCatalog.OPEN_HOUR ||
            durationHours < 1 ||
            startHour + durationHours > PickleballCatalog.LAST_START_HOUR + 1
        ) {
            return ReservationResult.ValidationError("Selected hours must be between 9:00 AM and 12:00 MN.")
        }

        val hours = (startHour until (startHour + durationHours)).toList()
        return try {
            val existingLocalConflicts = dao.getBookedSlotsInRange(courtId, dateKey, hours)
            if (existingLocalConflicts.isNotEmpty()) {
                return ReservationResult.SlotConflict(
                    "One or more selected hours are already reserved. Please refresh and choose another slot."
                )
            }

            guestPrefs.saveCustomerContact(cleanName, cleanPhone)
            val guestId = guestPrefs.getOrCreateGuestId()
            val bookingId = "bk_${UUID.randomUUID().toString().replace("-", "").take(20)}"
            val bookingCode = "DT-${Random.nextInt(1000, 9999)}"
            val court = PickleballCatalog.getCourtById(courtId)
            val pricing = PickleballCatalog.calculateRate(startHour, durationHours)
            val nowMillis = System.currentTimeMillis()
            val lockHash = CryptoUtils.sha256Hex("$guestId:$bookingId")

            val booking = BookingEntity(
                bookingId = bookingId,
                guestId = guestId,
                bookingCode = bookingCode,
                courtId = court.id,
                courtName = court.name,
                dateKey = dateKey,
                startHour = startHour,
                durationHours = durationHours,
                customerName = cleanName,
                customerPhone = cleanPhone,
                playerCount = playerCount,
                totalPhp = pricing.totalPhp,
                depositPhp = pricing.depositPhp,
                rateSummary = pricing.rateSummary,
                notes = cleanNotes,
                status = "confirmed",
                syncStatus = SyncStatus.PENDING_SYNC.name,
                errorNote = null,
                createdAtMillis = nowMillis,
                updatedAtMillis = nowMillis
            )

            val localSlots = hours.map { hour ->
                CachedSlotEntity(
                    slotId = "${court.id}_${dateKey}_$hour",
                    courtId = court.id,
                    dateKey = dateKey,
                    hour = hour,
                    bookingCode = bookingCode,
                    lockHash = lockHash,
                    status = "booked",
                    isOwnedByThisDevice = true,
                    isPendingLocal = true,
                    updatedAtMillis = nowMillis
                )
            }

            // Persist immediately in Room so the app is 100% functional offline
            dao.upsertBooking(booking)
            dao.upsertSlots(localSlots)

            if (db == null || !networkMonitor.checkCurrentConnectivity()) {
                return ReservationResult.SavedOfflinePending(booking)
            }

            when (val syncOutcome = pushBookingToFirestore(booking)) {
                is PushOutcome.Success -> ReservationResult.SyncedOnline(
                    booking.copy(syncStatus = SyncStatus.SYNCED.name)
                )
                is PushOutcome.Conflict -> ReservationResult.SlotConflict(syncOutcome.message)
                is PushOutcome.OfflineOrRetryable -> ReservationResult.SavedOfflinePending(booking)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error creating reservation", e)
            ReservationResult.ValidationError("Could not save reservation locally. Please try again.")
        }
    }

    suspend fun syncPendingReservations(): SyncSummary {
        return try {
            val pendingList = dao.getPendingSyncBookings()
            if (db == null || !networkMonitor.checkCurrentConnectivity()) {
                return SyncSummary(0, 0, pendingList.size)
            }

            var synced = 0
            var conflicts = 0
            var remaining = 0

            for (item in pendingList) {
                when (item.syncStatus) {
                    SyncStatus.PENDING_SYNC.name -> {
                        when (pushBookingToFirestore(item)) {
                            is PushOutcome.Success -> synced++
                            is PushOutcome.Conflict -> conflicts++
                            is PushOutcome.OfflineOrRetryable -> remaining++
                        }
                    }
                    SyncStatus.CANCELLED_PENDING_SYNC.name -> {
                        if (pushCancellationToFirestore(item)) {
                            synced++
                        } else {
                            remaining++
                        }
                    }
                }
            }
            SyncSummary(synced, conflicts, remaining)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed syncing pending reservations", e)
            SyncSummary(0, 0, 0)
        }
    }

    suspend fun cancelReservation(booking: BookingEntity): Result<Unit> {
        return try {
            val hours = (booking.startHour until (booking.startHour + booking.durationHours)).toList()
            val slotIds = hours.map { "${booking.courtId}_${booking.dateKey}_$it" }
            val nowMillis = System.currentTimeMillis()

            // If it was never synced to Firestore (or offline conflict), cancel locally immediately
            if (booking.syncStatus == SyncStatus.CONFLICT.name) {
                dao.upsertBooking(
                    booking.copy(
                        status = "cancelled",
                        syncStatus = SyncStatus.CANCELLED.name,
                        updatedAtMillis = nowMillis
                    )
                )
                return Result.success(Unit)
            }

            val updatedBooking = booking.copy(
                status = "cancelled",
                syncStatus = SyncStatus.CANCELLED_PENDING_SYNC.name,
                updatedAtMillis = nowMillis
            )
            dao.upsertBooking(updatedBooking)
            dao.markSlotsCancelled(slotIds, isPending = true)

            if (db != null && networkMonitor.checkCurrentConnectivity()) {
                pushCancellationToFirestore(updatedBooking)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Error cancelling reservation ${booking.bookingId}", e)
            Result.failure(e)
        }
    }

    private sealed interface PushOutcome {
        data object Success : PushOutcome
        data class Conflict(val message: String) : PushOutcome
        data object OfflineOrRetryable : PushOutcome
    }

    private suspend fun pushBookingToFirestore(booking: BookingEntity): PushOutcome {
        val firestore = db ?: return PushOutcome.OfflineOrRetryable
        val hours = (booking.startHour until (booking.startHour + booking.durationHours)).toList()
        val slotIds = hours.map { "${booking.courtId}_${booking.dateKey}_$it" }
        val lockHash = CryptoUtils.sha256Hex("${booking.guestId}:${booking.bookingId}")
        val bookingPath = "guests/${booking.guestId}/bookings/${booking.bookingId}"

        return try {
            // Check server availability for every hour first
            val existingDocs = mutableMapOf<String, DocumentSnapshot>()
            for (slotId in slotIds) {
                val snap = firestore.collection("court_slots").document(slotId).get(Source.SERVER).await()
                if (snap.exists() && snap.getString("status") == "booked") {
                    val existingHash = snap.getString("lockHash")
                    if (existingHash != lockHash) {
                        val conflictMsg =
                            "Slot conflict: ${booking.courtName} at ${PickleballCatalog.formatHour(snap.getLong("hour")?.toInt() ?: booking.startHour)} was already reserved online."
                        dao.upsertBooking(
                            booking.copy(
                                syncStatus = SyncStatus.CONFLICT.name,
                                errorNote = conflictMsg,
                                updatedAtMillis = System.currentTimeMillis()
                            )
                        )
                        dao.deleteSlotsByIds(slotIds)
                        return PushOutcome.Conflict(conflictMsg)
                    }
                }
                existingDocs[slotId] = snap
            }

            val batch = firestore.batch()
            val bookingRef = firestore.collection("guests")
                .document(booking.guestId)
                .collection("bookings")
                .document(booking.bookingId)

            val bookingPayload = mapOf(
                "guestId" to booking.guestId,
                "bookingCode" to booking.bookingCode,
                "courtId" to booking.courtId,
                "courtName" to booking.courtName,
                "dateKey" to booking.dateKey,
                "startHour" to booking.startHour,
                "durationHours" to booking.durationHours,
                "customerName" to booking.customerName,
                "customerPhone" to booking.customerPhone,
                "playerCount" to booking.playerCount,
                "totalPhp" to booking.totalPhp,
                "depositPhp" to booking.depositPhp,
                "rateSummary" to booking.rateSummary,
                "status" to "confirmed",
                "notes" to booking.notes?.takeIf { it.isNotBlank() },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            batch.set(bookingRef, bookingPayload)

            for ((index, hour) in hours.withIndex()) {
                val slotId = slotIds[index]
                val slotRef = firestore.collection("court_slots").document(slotId)
                val existingSnap = existingDocs[slotId]
                if (existingSnap != null && existingSnap.exists()) {
                    if (existingSnap.getString("status") == "cancelled") {
                        batch.update(
                            slotRef,
                            mapOf(
                                "bookingCode" to booking.bookingCode,
                                "lockHash" to lockHash,
                                "status" to "booked",
                                "cancelProof" to "",
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                } else {
                    batch.set(
                        slotRef,
                        mapOf(
                            "courtId" to booking.courtId,
                            "dateKey" to booking.dateKey,
                            "hour" to hour,
                            "bookingCode" to booking.bookingCode,
                            "lockHash" to lockHash,
                            "status" to "booked",
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            batch.commit().await()

            dao.upsertBooking(
                booking.copy(
                    syncStatus = SyncStatus.SYNCED.name,
                    errorNote = null,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
            dao.upsertSlots(
                hours.mapIndexed { idx, hour ->
                    CachedSlotEntity(
                        slotId = slotIds[idx],
                        courtId = booking.courtId,
                        dateKey = booking.dateKey,
                        hour = hour,
                        bookingCode = booking.bookingCode,
                        lockHash = lockHash,
                        status = "booked",
                        isOwnedByThisDevice = true,
                        isPendingLocal = false,
                        updatedAtMillis = System.currentTimeMillis()
                    )
                }
            )
            PushOutcome.Success
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseFirestoreException) {
            handleFirestoreError(e, OperationType.WRITE, bookingPath, booking.guestId)
            when (e.code) {
                FirebaseFirestoreException.Code.PERMISSION_DENIED,
                FirebaseFirestoreException.Code.ALREADY_EXISTS -> {
                    val conflictMsg = "Slot was already claimed online. Please choose a different time."
                    dao.upsertBooking(
                        booking.copy(
                            syncStatus = SyncStatus.CONFLICT.name,
                            errorNote = conflictMsg,
                            updatedAtMillis = System.currentTimeMillis()
                        )
                    )
                    dao.deleteSlotsByIds(slotIds)
                    PushOutcome.Conflict(conflictMsg)
                }
                else -> PushOutcome.OfflineOrRetryable
            }
        } catch (e: Exception) {
            Log.w(TAG, "Offline or transient error syncing reservation", e)
            PushOutcome.OfflineOrRetryable
        }
    }

    private suspend fun pushCancellationToFirestore(booking: BookingEntity): Boolean {
        val firestore = db ?: return false
        val hours = (booking.startHour until (booking.startHour + booking.durationHours)).toList()
        val slotIds = hours.map { "${booking.courtId}_${booking.dateKey}_$it" }
        val cancelProof = "${booking.guestId}:${booking.bookingId}"
        val bookingPath = "guests/${booking.guestId}/bookings/${booking.bookingId}"

        return try {
            val batch = firestore.batch()
            val bookingRef = firestore.collection("guests")
                .document(booking.guestId)
                .collection("bookings")
                .document(booking.bookingId)

            val bookingSnap = bookingRef.get(Source.SERVER).await()
            if (bookingSnap.exists() && bookingSnap.getString("status") == "confirmed") {
                batch.update(
                    bookingRef,
                    mapOf(
                        "status" to "cancelled",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            for (slotId in slotIds) {
                val slotRef = firestore.collection("court_slots").document(slotId)
                val slotSnap = slotRef.get(Source.SERVER).await()
                if (slotSnap.exists() &&
                    slotSnap.getString("status") == "booked" &&
                    slotSnap.getString("lockHash") == CryptoUtils.sha256Hex(cancelProof)
                ) {
                    batch.update(
                        slotRef,
                        mapOf(
                            "status" to "cancelled",
                            "cancelProof" to cancelProof,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            batch.commit().await()
            dao.upsertBooking(
                booking.copy(
                    status = "cancelled",
                    syncStatus = SyncStatus.CANCELLED.name,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
            dao.markSlotsCancelled(slotIds, isPending = false)
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, bookingPath, booking.guestId)
            false
        }
    }

    fun cleanup() {
        networkMonitor.unregister()
    }

    private companion object {
        const val TAG = "CourtBookingRepo"
    }
}
