package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.BookingEntity
import com.example.data.local.CachedSlotEntity
import com.example.data.local.SavedCustomerContact
import com.example.data.local.SyncStatus
import com.example.data.model.DayOption
import com.example.data.model.PickleballCatalog
import com.example.data.model.RateBreakdown
import com.example.data.repository.CourtBookingRepository
import com.example.data.repository.ReservationResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SlotSelection(
    val courtId: String,
    val dateKey: String,
    val startHour: Int,
    val durationHours: Int
) {
    val hours: List<Int> get() = (startHour until (startHour + durationHours)).toList()
}

data class BookingConfirmationBanner(
    val booking: BookingEntity,
    val isOfflineQueued: Boolean
)

data class BookingUiState(
    val days: List<DayOption> = PickleballCatalog.upcomingDays(),
    val selectedDateKey: String = PickleballCatalog.upcomingDays().first().dateKey,
    val selectedCourtId: String = PickleballCatalog.courts.first().id,
    val bookedSlotsForDate: List<CachedSlotEntity> = emptyList(),
    val selection: SlotSelection? = null,
    val rateBreakdown: RateBreakdown? = null,
    val myBookings: List<BookingEntity> = emptyList(),
    val pendingSyncCount: Int = 0,
    val isOnline: Boolean = true,
    val customerName: String = "",
    val customerPhone: String = "",
    val playerCount: Int = 4,
    val customerNotes: String = "",
    val policyAccepted: Boolean = false,
    val savedContact: SavedCustomerContact? = null,
    val nameError: String? = null,
    val phoneError: String? = null,
    val policyError: String? = null,
    val isCheckoutSheetOpen: Boolean = false,
    val isSubmitting: Boolean = false,
    val confirmationBanner: BookingConfirmationBanner? = null,
    val transientMessage: String? = null,
    val isSyncingNow: Boolean = false,
    val cloudSyncWarning: String? = null
) {
    val isPlayerInfoReady: Boolean
        get() = customerName.trim().length >= 2 &&
            customerPhone.count { it.isDigit() } >= 7 &&
            customerPhone.trim().length <= 24 &&
            policyAccepted
}

@OptIn(ExperimentalCoroutinesApi::class)
class BookingViewModel(
    private val repository: CourtBookingRepository
) : ViewModel() {

    private val days = PickleballCatalog.upcomingDays()
    private val selectedDateKey = MutableStateFlow(days.first().dateKey)
    private val selectedCourtId = MutableStateFlow(PickleballCatalog.courts.first().id)
    private val selection = MutableStateFlow<SlotSelection?>(null)

    private val customerName = MutableStateFlow("")
    private val customerPhone = MutableStateFlow("")
    private val playerCount = MutableStateFlow(4)
    private val customerNotes = MutableStateFlow("")
    private val policyAccepted = MutableStateFlow(false)
    private val savedContactState = MutableStateFlow<SavedCustomerContact?>(null)

    private val nameError = MutableStateFlow<String?>(null)
    private val phoneError = MutableStateFlow<String?>(null)
    private val policyError = MutableStateFlow<String?>(null)
    private val isCheckoutSheetOpen = MutableStateFlow(false)
    private val isSubmitting = MutableStateFlow(false)
    private val confirmationBanner = MutableStateFlow<BookingConfirmationBanner?>(null)
    private val transientMessage = MutableStateFlow<String?>(null)
    private val isSyncingNow = MutableStateFlow(false)
    private val cloudSyncWarning = MutableStateFlow(repository.cloudUnavailableReason)

    private val bookedSlotsFlow = selectedDateKey
        .flatMapLatest { date ->
            repository.observeBookedSlots(date)
        }
        .catch { emit(emptyList()) }

    private val myBookingsFlow = repository.observeMyBookings()
        .catch { emit(emptyList()) }

    init {
        viewModelScope.launch {
            selectedDateKey
                .flatMapLatest { date ->
                    repository.syncCourtSlotsRealtime(date)
                }
                .catch { error ->
                    emit(Result.failure(error))
                }
                .collect { }
        }

        viewModelScope.launch {
            repository.syncMyBookingsRealtime()
                .catch { error ->
                    emit(Result.failure(error))
                }
                .collect { }
        }

        // Expose saved contact as an optional quick-fill chip rather than bypassing input
        viewModelScope.launch {
            repository.savedContact
                .catch { emit(SavedCustomerContact()) }
                .collect { saved ->
                    if (saved.name.isNotBlank() && saved.phone.isNotBlank()) {
                        savedContactState.value = saved
                    }
                }
        }

        viewModelScope.launch {
            repository.isOnline
                .distinctUntilChanged()
                .filter { it }
                .catch { /* Ignore transient connectivity flow issues */ }
                .collect {
                    syncPendingInternal(showFeedbackIfSynced = true)
                }
        }
    }

    private data class PlayerFields(
        val name: String,
        val phone: String,
        val players: Int,
        val notes: String,
        val policyAccepted: Boolean,
        val savedContact: SavedCustomerContact?
    )

    private data class FormUiMeta(
        val nameErr: String?,
        val phoneErr: String?,
        val policyErr: String?,
        val sheetOpen: Boolean,
        val submitting: Boolean,
        val banner: BookingConfirmationBanner?,
        val message: String?,
        val syncing: Boolean,
        val cloudWarning: String?
    )

    private val playerFieldsFlow = combine(
        customerName,
        customerPhone,
        playerCount,
        customerNotes,
        policyAccepted,
        savedContactState
    ) { values ->
        PlayerFields(
            name = values[0] as String,
            phone = values[1] as String,
            players = values[2] as Int,
            notes = values[3] as String,
            policyAccepted = values[4] as Boolean,
            savedContact = values[5] as SavedCustomerContact?
        )
    }

    private val formUiMetaFlow = combine(
        nameError,
        phoneError,
        policyError,
        isCheckoutSheetOpen,
        isSubmitting,
        confirmationBanner,
        transientMessage,
        isSyncingNow,
        cloudSyncWarning
    ) { values ->
        FormUiMeta(
            nameErr = values[0] as String?,
            phoneErr = values[1] as String?,
            policyErr = values[2] as String?,
            sheetOpen = values[3] as Boolean,
            submitting = values[4] as Boolean,
            banner = values[5] as BookingConfirmationBanner?,
            message = values[6] as String?,
            syncing = values[7] as Boolean,
            cloudWarning = values[8] as String?
        )
    }

    val uiState: StateFlow<BookingUiState> = combine(
        selectedDateKey,
        selectedCourtId,
        bookedSlotsFlow,
        selection,
        myBookingsFlow,
        repository.isOnline,
        playerFieldsFlow,
        formUiMetaFlow
    ) { values ->
        val dateKey = values[0] as String
        val courtId = values[1] as String
        @Suppress("UNCHECKED_CAST")
        val slots = values[2] as List<CachedSlotEntity>
        val currentSel = values[3] as SlotSelection?
        @Suppress("UNCHECKED_CAST")
        val bookings = values[4] as List<BookingEntity>
        val online = values[5] as Boolean
        val fields = values[6] as PlayerFields
        val meta = values[7] as FormUiMeta

        val bookedHoursSet = slots
            .filter { it.courtId == courtId && it.dateKey == dateKey }
            .map { it.hour }
            .toSet()
        val validSelection = currentSel?.takeIf { sel ->
            sel.courtId == courtId &&
                sel.dateKey == dateKey &&
                sel.hours.none { it in bookedHoursSet }
        }
        val breakdown = validSelection?.let {
            PickleballCatalog.calculateRate(it.startHour, it.durationHours)
        }
        val pendingCount = bookings.count {
            it.syncStatus == SyncStatus.PENDING_SYNC.name ||
                it.syncStatus == SyncStatus.CANCELLED_PENDING_SYNC.name
        }

        BookingUiState(
            days = days,
            selectedDateKey = dateKey,
            selectedCourtId = courtId,
            bookedSlotsForDate = slots,
            selection = validSelection,
            rateBreakdown = breakdown,
            myBookings = bookings,
            pendingSyncCount = pendingCount,
            isOnline = online && meta.cloudWarning == null,
            customerName = fields.name,
            customerPhone = fields.phone,
            playerCount = fields.players,
            customerNotes = fields.notes,
            policyAccepted = fields.policyAccepted,
            savedContact = fields.savedContact,
            nameError = meta.nameErr,
            phoneError = meta.phoneErr,
            policyError = meta.policyErr,
            isCheckoutSheetOpen = meta.sheetOpen,
            isSubmitting = meta.submitting,
            confirmationBanner = meta.banner,
            transientMessage = meta.message,
            isSyncingNow = meta.syncing,
            cloudSyncWarning = meta.cloudWarning
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = BookingUiState(
            days = days,
            isOnline = repository.isCloudAvailable,
            cloudSyncWarning = repository.cloudUnavailableReason
        )
    )

    fun selectDate(dateKey: String) {
        if (selectedDateKey.value != dateKey) {
            selectedDateKey.value = dateKey
            selection.value = null
        }
    }

    fun selectCourt(courtId: String) {
        if (selectedCourtId.value != courtId) {
            selectedCourtId.value = courtId
            selection.value = null
        }
    }

    fun onHourTapped(hour: Int) {
        val courtId = selectedCourtId.value
        val dateKey = selectedDateKey.value
        val bookedHours = uiState.value.bookedSlotsForDate
            .filter { it.courtId == courtId && it.dateKey == dateKey }
            .map { it.hour }
            .toSet()

        if (hour in bookedHours) {
            transientMessage.value = "${PickleballCatalog.formatHour(hour)} is already reserved."
            return
        }

        val current = uiState.value.selection
        if (current == null || current.courtId != courtId || current.dateKey != dateKey) {
            selection.value = SlotSelection(courtId, dateKey, hour, 1)
            return
        }

        if (current.startHour == hour && current.durationHours == 1) {
            selection.value = null
            return
        }

        if (hour == current.startHour) {
            selection.value = SlotSelection(courtId, dateKey, hour, 1)
            return
        }

        val rangeStart = minOf(current.startHour, hour)
        val rangeEnd = maxOf(current.startHour + current.durationHours - 1, hour)
        val spanHours = (rangeStart..rangeEnd).toList()

        if (spanHours.any { it in bookedHours }) {
            selection.value = SlotSelection(courtId, dateKey, hour, 1)
            transientMessage.value = "Cannot bridge across a booked hour. Selected ${PickleballCatalog.formatHour(hour)} instead."
        } else {
            selection.value = SlotSelection(
                courtId = courtId,
                dateKey = dateKey,
                startHour = rangeStart,
                durationHours = spanHours.size
            )
        }
    }

    fun setQuickDuration(hoursCount: Int) {
        val current = uiState.value.selection ?: return
        val courtId = current.courtId
        val dateKey = current.dateKey
        val bookedHours = uiState.value.bookedSlotsForDate
            .filter { it.courtId == courtId && it.dateKey == dateKey }
            .map { it.hour }
            .toSet()

        val targetHours = (current.startHour until (current.startHour + hoursCount)).toList()
        if (targetHours.last() > PickleballCatalog.LAST_START_HOUR) {
            transientMessage.value = "Court closes at 12:00 MN."
            return
        }
        if (targetHours.any { it in bookedHours }) {
            transientMessage.value = "One of those consecutive hours is already booked."
            return
        }
        selection.value = current.copy(durationHours = hoursCount)
    }

    fun clearSelection() {
        selection.value = null
    }

    fun openCheckoutSheet() {
        if (uiState.value.selection == null) return
        // Validate inline fields immediately so missing info is highlighted in the sheet
        validateInputs(showErrors = !uiState.value.isPlayerInfoReady)
        isCheckoutSheetOpen.value = true
    }

    fun closeCheckoutSheet() {
        if (!isSubmitting.value) {
            isCheckoutSheetOpen.value = false
        }
    }

    fun onNameChanged(value: String) {
        customerName.value = value
        if (nameError.value != null && value.trim().length >= 2) {
            nameError.value = null
        }
    }

    fun onPhoneChanged(value: String) {
        customerPhone.value = value
        if (phoneError.value != null && value.count { it.isDigit() } >= 7) {
            phoneError.value = null
        }
    }

    fun onPlayerCountSelected(count: Int) {
        playerCount.value = count.coerceIn(1, 16)
    }

    fun onNotesChanged(value: String) {
        customerNotes.value = value
    }

    fun onPolicyChecked(checked: Boolean) {
        policyAccepted.value = checked
        if (checked) {
            policyError.value = null
        }
    }

    fun applySavedContact() {
        val saved = savedContactState.value ?: return
        customerName.value = saved.name
        customerPhone.value = saved.phone
        nameError.value = null
        phoneError.value = null
    }

    private fun validateInputs(showErrors: Boolean): Boolean {
        val cleanName = customerName.value.trim()
        val cleanPhone = customerPhone.value.trim()
        var valid = true

        if (cleanName.length < 2) {
            if (showErrors) {
                nameError.value = "Please enter at least 2 characters for your full name."
            }
            valid = false
        } else {
            nameError.value = null
        }

        if (cleanPhone.count { it.isDigit() } < 7 || cleanPhone.length > 24) {
            if (showErrors) {
                phoneError.value = "Please enter a valid mobile/phone number (at least 7 digits)."
            }
            valid = false
        } else {
            phoneError.value = null
        }

        if (!policyAccepted.value) {
            if (showErrors) {
                policyError.value = "Please confirm the 50% non-refundable booking policy."
            }
            valid = false
        } else {
            policyError.value = null
        }

        return valid
    }

    fun submitReservation() {
        val currentSel = uiState.value.selection ?: return
        if (!validateInputs(showErrors = true)) return

        val cleanName = customerName.value.trim()
        val cleanPhone = customerPhone.value.trim()

        viewModelScope.launch {
            isSubmitting.value = true
            val result = try {
                repository.createReservation(
                    courtId = currentSel.courtId,
                    dateKey = currentSel.dateKey,
                    startHour = currentSel.startHour,
                    durationHours = currentSel.durationHours,
                    customerName = cleanName,
                    customerPhone = cleanPhone,
                    playerCount = playerCount.value,
                    notes = customerNotes.value
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                ReservationResult.ValidationError("Could not complete booking right now. Please try again.")
            } finally {
                isSubmitting.value = false
            }

            when (result) {
                is ReservationResult.SyncedOnline -> {
                    isCheckoutSheetOpen.value = false
                    selection.value = null
                    customerNotes.value = ""
                    confirmationBanner.value = BookingConfirmationBanner(
                        booking = result.booking,
                        isOfflineQueued = false
                    )
                }
                is ReservationResult.SavedOfflinePending -> {
                    isCheckoutSheetOpen.value = false
                    selection.value = null
                    customerNotes.value = ""
                    confirmationBanner.value = BookingConfirmationBanner(
                        booking = result.booking,
                        isOfflineQueued = true
                    )
                }
                is ReservationResult.SlotConflict -> {
                    isCheckoutSheetOpen.value = false
                    selection.value = null
                    transientMessage.value = result.message
                }
                is ReservationResult.ValidationError -> {
                    transientMessage.value = result.message
                }
            }
        }
    }

    fun cancelBooking(booking: BookingEntity) {
        viewModelScope.launch {
            val result = try {
                repository.cancelReservation(booking)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
            transientMessage.value = if (result.isSuccess) {
                "Released ${booking.courtName} (${booking.bookingCode})."
            } else {
                "Unable to release slot right now. Please try again."
            }
        }
    }

    fun syncPendingNow() {
        viewModelScope.launch {
            syncPendingInternal(showFeedbackIfSynced = true)
        }
    }

    private suspend fun syncPendingInternal(showFeedbackIfSynced: Boolean) {
        if (isSyncingNow.value) return
        isSyncingNow.value = true
        val summary = try {
            repository.syncPendingReservations()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        } finally {
            isSyncingNow.value = false
        } ?: return

        if (showFeedbackIfSynced && (summary.syncedCount > 0 || summary.conflictCount > 0)) {
            transientMessage.value = when {
                summary.conflictCount > 0 && summary.syncedCount > 0 ->
                    "Synced ${summary.syncedCount} booking(s); ${summary.conflictCount} had a slot conflict."
                summary.conflictCount > 0 ->
                    "${summary.conflictCount} offline booking(s) conflicted with another player's slot. Check My Passes."
                else ->
                    "Synced ${summary.syncedCount} offline reservation(s) to live schedule!"
            }
        }
    }

    fun dismissConfirmationBanner() {
        confirmationBanner.value = null
    }

    fun dismissTransientMessage() {
        transientMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        repository.cleanup()
    }
}
