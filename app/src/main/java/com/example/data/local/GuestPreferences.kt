package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.guestDataStore by preferencesDataStore(name = "dona_court_guest_prefs")

data class SavedCustomerContact(
    val name: String = "",
    val phone: String = ""
)

class GuestPreferences(private val context: Context) {
    private val appContext = context.applicationContext

    private object Keys {
        val GUEST_ID = stringPreferencesKey("guest_id")
        val CUSTOMER_NAME = stringPreferencesKey("customer_name")
        val CUSTOMER_PHONE = stringPreferencesKey("customer_phone")
    }

    suspend fun getOrCreateGuestId(): String {
        val existing = appContext.guestDataStore.data.first()[Keys.GUEST_ID]
        if (!existing.isNullOrBlank() && existing.length >= 16) {
            return existing
        }
        val generated = "guest_${UUID.randomUUID().toString().replace("-", "_")}"
        appContext.guestDataStore.edit { prefs ->
            prefs[Keys.GUEST_ID] = generated
        }
        return generated
    }

    val savedContact: Flow<SavedCustomerContact> = appContext.guestDataStore.data.map { prefs ->
        SavedCustomerContact(
            name = prefs[Keys.CUSTOMER_NAME].orEmpty(),
            phone = prefs[Keys.CUSTOMER_PHONE].orEmpty()
        )
    }

    suspend fun saveCustomerContact(name: String, phone: String) {
        appContext.guestDataStore.edit { prefs ->
            prefs[Keys.CUSTOMER_NAME] = name.trim()
            prefs[Keys.CUSTOMER_PHONE] = phone.trim()
        }
    }
}
