package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CachedSlotEntity::class, BookingEntity::class],
    version = 2,
    exportSchema = false
)
abstract class PickleballDatabase : RoomDatabase() {
    abstract fun pickleballDao(): PickleballDao

    companion object {
        @Volatile
        private var INSTANCE: PickleballDatabase? = null

        fun getInstance(context: Context): PickleballDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PickleballDatabase::class.java,
                    "dona_court_pickleball.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
