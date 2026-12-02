package com.example.data.local

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.util.UUID

private val Context.guestDataStore by preferencesDataStore(name = "dona_court_guest_prefs")

data class SavedCustomerContact(
    val name: String = "",
    val phone: String = ""
)

class GuestPreferences(context: Context) {
    private val appContext = context.applicationContext ?: context

    @Volatile
    private var cachedFallbackGuestId: String? = null

    private object Keys {
        val GUEST_ID = stringPreferencesKey("guest_id")
        val CUSTOMER_NAME = stringPreferencesKey("customer_name")
        val CUSTOMER_PHONE = stringPreferencesKey("customer_phone")
    }

    suspend fun getOrCreateGuestId(): String {
        return try {
            val existing = appContext.guestDataStore.data
                .catch { error ->
                    if (error is IOException) {
                        Log.w(TAG, "Failed reading guestDataStore; using empty defaults", error)
                        emit(emptyPreferences())
                    } else {
                        throw error
                    }
                }
                .first()[Keys.GUEST_ID]

            if (!existing.isNullOrBlank() && existing.length >= 16) {
                cachedFallbackGuestId = existing
                return existing
            }

            val generated = cachedFallbackGuestId ?: generateGuestId().also { cachedFallbackGuestId = it }
            try {
                appContext.guestDataStore.edit { prefs ->
                    prefs[Keys.GUEST_ID] = generated
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Unable to persist generated guest ID; continuing with session ID", e)
            }
            generated
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Error resolving guest ID; falling back to in-memory ID", e)
            cachedFallbackGuestId ?: generateGuestId().also { cachedFallbackGuestId = it }
        }
    }

    val savedContact: Flow<SavedCustomerContact> = appContext.guestDataStore.data
        .catch { error ->
            if (error is IOException) {
                Log.w(TAG, "Failed reading saved customer contact", error)
                emit(emptyPreferences())
            } else {
                throw error
            }
        }
        .map { prefs ->
            SavedCustomerContact(
                name = prefs[Keys.CUSTOMER_NAME].orEmpty(),
                phone = prefs[Keys.CUSTOMER_PHONE].orEmpty()
            )
        }

    suspend fun saveCustomerContact(name: String, phone: String) {
        try {
            appContext.guestDataStore.edit { prefs ->
                prefs[Keys.CUSTOMER_NAME] = name.trim()
                prefs[Keys.CUSTOMER_PHONE] = phone.trim()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Failed saving customer contact to DataStore", e)
        }
    }

    private fun generateGuestId(): String =
        "guest_${UUID.randomUUID().toString().replace("-", "_")}"

    private companion object {
        const val TAG = "GuestPreferences"
    }
}
