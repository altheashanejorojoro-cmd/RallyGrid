package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PickleballDao {
    @Query("SELECT * FROM cached_slots WHERE dateKey = :dateKey AND status = 'booked'")
    fun observeBookedSlotsForDate(dateKey: String): Flow<List<CachedSlotEntity>>

    @Query("SELECT * FROM cached_slots WHERE dateKey = :dateKey AND courtId = :courtId AND hour IN (:hours) AND status = 'booked'")
    suspend fun getBookedSlotsInRange(courtId: String, dateKey: String, hours: List<Int>): List<CachedSlotEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSlots(slots: List<CachedSlotEntity>)

    @Query("DELETE FROM cached_slots WHERE dateKey = :dateKey AND isPendingLocal = 0")
    suspend fun clearSyncedSlotsForDate(dateKey: String)

    @Query("DELETE FROM cached_slots WHERE slotId IN (:slotIds)")
    suspend fun deleteSlotsByIds(slotIds: List<String>)

    @Query("UPDATE cached_slots SET status = 'cancelled', isPendingLocal = :isPending WHERE slotId IN (:slotIds)")
    suspend fun markSlotsCancelled(slotIds: List<String>, isPending: Boolean)

    @Query("SELECT * FROM bookings ORDER BY dateKey DESC, startHour DESC, createdAtMillis DESC")
    fun observeAllBookings(): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE bookingId = :bookingId LIMIT 1")
    suspend fun getBookingById(bookingId: String): BookingEntity?

    @Query("SELECT * FROM bookings WHERE syncStatus IN ('PENDING_SYNC', 'CANCELLED_PENDING_SYNC') ORDER BY createdAtMillis ASC")
    suspend fun getPendingSyncBookings(): List<BookingEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBooking(booking: BookingEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookings(bookings: List<BookingEntity>)
}
