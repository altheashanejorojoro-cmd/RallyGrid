package com.example.data.model

import android.util.Log
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import org.json.JSONObject

@Keep
@IgnoreExtraProperties
data class CourtSlotDoc(
    @DocumentId val id: String = "",
    val courtId: String = "",
    val dateKey: String = "",
    val hour: Long = 0L,
    val bookingCode: String = "",
    val lockHash: String = "",
    val cancelProof: String? = null,
    val status: String = "booked",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BookingDoc(
    @DocumentId val id: String = "",
    val guestId: String = "",
    val bookingCode: String = "",
    val courtId: String = "",
    val courtName: String = "",
    val dateKey: String = "",
    val startHour: Long = 0L,
    val durationHours: Long = 1L,
    val customerName: String = "",
    val customerPhone: String = "",
    val playerCount: Long = 4L,
    val totalPhp: Long = 0L,
    val depositPhp: Long = 0L,
    val rateSummary: String = "",
    val status: String = "confirmed",
    val notes: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(
    exception: Throwable,
    operationType: OperationType,
    path: String?,
    guestId: String? = null
): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val authInfoJson = JSONObject().apply {
        put("userId", guestId ?: JSONObject.NULL)
        put("authMode", "guest_phone_booking")
        put("providerInfo", JSONArray())
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}
