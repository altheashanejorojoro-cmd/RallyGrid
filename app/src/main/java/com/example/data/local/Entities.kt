package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class SyncStatus {
    SYNCED,
    PENDING_SYNC,
    CONFLICT,
    CANCELLED_PENDING_SYNC,
    CANCELLED
}

@Entity(tableName = "cached_slots")
data class CachedSlotEntity(
    @PrimaryKey val slotId: String,
    val courtId: String,
    val dateKey: String,
    val hour: Int,
    val bookingCode: String,
    val lockHash: String,
    val status: String, // "booked" | "cancelled"
    val isOwnedByThisDevice: Boolean,
    val isPendingLocal: Boolean,
    val updatedAtMillis: Long
)

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey val bookingId: String,
    val guestId: String,
    val bookingCode: String,
    val courtId: String,
    val courtName: String,
    val dateKey: String,
    val startHour: Int,
    val durationHours: Int,
    val customerName: String,
    val customerPhone: String,
    val playerCount: Int,
    val totalPhp: Int,
    val depositPhp: Int,
    val rateSummary: String,
    val notes: String?,
    val status: String, // "confirmed" | "cancelled"
    val syncStatus: String, // SyncStatus.name
    val errorNote: String?,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)
