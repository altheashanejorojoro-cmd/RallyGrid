package com.example.data.remote

import android.content.Context
import android.content.res.Resources
import android.util.Log
import com.example.R
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.firestore.FirebaseFirestore

data class FirestoreInitResult(
    val firestore: FirebaseFirestore?,
    val databaseId: String?,
    val errorMessage: String?
)

/**
 * Safely initializes [FirebaseApp] (if not already auto-initialized by FirebaseInitProvider)
 * and resolves the configured [FirebaseFirestore] instance without crashing the app on launch
 * when Firebase configuration or Google Play services are unavailable.
 */
object SafeFirestoreProvider {
    private const val TAG = "SafeFirestoreProvider"

    fun initialize(context: Context): FirestoreInitResult {
        val appContext = context.applicationContext ?: context
        val databaseId = readDatabaseId(appContext)
        if (databaseId.isNullOrBlank()) {
            val msg = "Cloud sync disabled: Firestore database ID is not configured."
            Log.w(TAG, msg)
            return FirestoreInitResult(
                firestore = null,
                databaseId = null,
                errorMessage = msg
            )
        }

        val firebaseApp = ensureFirebaseApp(appContext)
        if (firebaseApp == null) {
            val msg = "Cloud sync unavailable on startup. Bookings will be saved offline locally."
            Log.w(TAG, msg)
            return FirestoreInitResult(
                firestore = null,
                databaseId = databaseId,
                errorMessage = msg
            )
        }

        return try {
            val firestore = FirebaseFirestore.getInstance(firebaseApp, databaseId)
            FirestoreInitResult(
                firestore = firestore,
                databaseId = databaseId,
                errorMessage = null
            )
        } catch (e: Exception) {
            val msg = "Cloud sync unavailable (${e.localizedMessage ?: e::class.java.simpleName}). Saved offline locally."
            Log.e(TAG, "Failed to initialize FirebaseFirestore for database '$databaseId'", e)
            FirestoreInitResult(
                firestore = null,
                databaseId = databaseId,
                errorMessage = msg
            )
        } catch (e: LinkageError) {
            val msg = "Cloud sync unavailable in this runtime environment. Saved offline locally."
            Log.e(TAG, "Linkage error initializing FirebaseFirestore", e)
            FirestoreInitResult(
                firestore = null,
                databaseId = databaseId,
                errorMessage = msg
            )
        }
    }

    private fun readDatabaseId(context: Context): String? {
        return try {
            context.getString(R.string.firestore_database_id)
                .trim()
                .takeIf { it.isNotEmpty() }
        } catch (e: Resources.NotFoundException) {
            Log.e(TAG, "Missing R.string.firestore_database_id resource", e)
            null
        } catch (e: Exception) {
            Log.e(TAG, "Failed reading R.string.firestore_database_id", e)
            null
        }
    }

    private fun ensureFirebaseApp(context: Context): FirebaseApp? {
        return try {
            val existingApps = FirebaseApp.getApps(context)
            if (existingApps.isNotEmpty()) {
                return try {
                    FirebaseApp.getInstance()
                } catch (_: IllegalStateException) {
                    existingApps.firstOrNull()
                }
            }

            val options = FirebaseOptions.fromResource(context)
            if (options == null) {
                Log.w(TAG, "FirebaseOptions.fromResource(context) returned null")
                return null
            }
            FirebaseApp.initializeApp(context, options)
        } catch (e: IllegalStateException) {
            // Handle concurrent initialization race safely
            try {
                FirebaseApp.getApps(context).firstOrNull()
            } catch (_: Exception) {
                Log.e(TAG, "FirebaseApp initialization failed", e)
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error during FirebaseApp initialization", e)
            null
        }
    }
}
