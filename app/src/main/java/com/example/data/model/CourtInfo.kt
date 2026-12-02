package com.example.data.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class CourtInfo(
    val id: String,
    val name: String,
    val shortName: String,
    val surface: String,
    val features: String,
    val isCovered: Boolean
)

data class DayOption(
    val dateKey: String,
    val dayOfWeekShort: String,
    val dayNumber: String,
    val monthShort: String,
    val friendlyLabel: String,
    val isToday: Boolean
)

data class RateBreakdown(
    val startHour: Int,
    val durationHours: Int,
    val daytimeHours: Int,
    val eveningHours: Int,
    val daytimeTotalPhp: Int,
    val eveningTotalPhp: Int,
    val regularPricePhp: Int,
    val totalPhp: Int,
    val depositPhp: Int,
    val balancePhp: Int,
    val savingsPhp: Int,
    val dealTag: String?,
    val rateSummary: String
)

object PickleballCatalog {
    const val OPEN_HOUR = 9
    const val LAST_START_HOUR = 23 // 11:00 PM - 12:00 MN
    const val EVENING_START_HOUR = 17 // 5:00 PM

    const val DAYTIME_RATE_PHP = 150
    const val EVENING_REGULAR_RATE_PHP = 250
    const val EVENING_TWO_HOUR_DEAL_PHP = 450
    const val EVENING_THREE_PLUS_RATE_PHP = 200

    val courts: List<CourtInfo> = listOf(
        CourtInfo(
            id = "court_1",
            name = "Court 1 • Main Covered",
            shortName = "Court 1",
            surface = "Pro Cushion Acrylic",
            features = "Roofed • LED Lights",
            isCovered = true
        ),
        CourtInfo(
            id = "court_2",
            name = "Court 2 • East Covered",
            shortName = "Court 2",
            surface = "Tournament Matte",
            features = "Roofed • Breezy Side",
            isCovered = true
        ),
        CourtInfo(
            id = "court_3",
            name = "Court 3 • Garden Open",
            shortName = "Court 3",
            surface = "All-Weather Court",
            features = "Open Air • Floodlit",
            isCovered = false
        )
    )

    val operatingHours: List<Int> = (OPEN_HOUR..LAST_START_HOUR).toList()

    fun getCourtById(courtId: String): CourtInfo =
        courts.firstOrNull { it.id == courtId } ?: courts.first()

    fun formatHour(hour24: Int): String {
        return when {
            hour24 == 0 || hour24 == 24 -> "12:00 MN"
            hour24 == 12 -> "12:00 PM"
            hour24 < 12 -> "$hour24:00 AM"
            else -> "${hour24 - 12}:00 PM"
        }
    }

    fun formatHourShort(hour24: Int): String {
        return when {
            hour24 == 0 || hour24 == 24 -> "12 MN"
            hour24 == 12 -> "12 PM"
            hour24 < 12 -> "$hour24 AM"
            else -> "${hour24 - 12} PM"
        }
    }

    fun formatTimeRange(startHour: Int, durationHours: Int): String {
        return "${formatHour(startHour)} – ${formatHour(startHour + durationHours)}"
    }

    fun upcomingDays(count: Int = 14): List<DayOption> {
        val keyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dowFormat = SimpleDateFormat("EEE", Locale.US)
        val dayNumFormat = SimpleDateFormat("d", Locale.US)
        val monthFormat = SimpleDateFormat("MMM", Locale.US)
        val fullFormat = SimpleDateFormat("EEE, MMM d", Locale.US)

        return List(count) { offset ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }
            val date = cal.time
            val friendly = when (offset) {
                0 -> "Today"
                1 -> "Tomorrow"
                else -> fullFormat.format(date)
            }
            DayOption(
                dateKey = keyFormat.format(date),
                dayOfWeekShort = if (offset == 0) "TODAY" else dowFormat.format(date).uppercase(Locale.US),
                dayNumber = dayNumFormat.format(date),
                monthShort = monthFormat.format(date),
                friendlyLabel = friendly,
                isToday = offset == 0
            )
        }
    }

    fun isEveningHour(hour: Int): Boolean = hour >= EVENING_START_HOUR

    fun calculateRate(startHour: Int, durationHours: Int): RateBreakdown {
        val hours = (startHour until (startHour + durationHours)).toList()
        val daytimeHours = hours.count { !isEveningHour(it) }
        val eveningHours = hours.count { isEveningHour(it) }

        val daytimeTotal = daytimeHours * DAYTIME_RATE_PHP
        val eveningTotal = when (eveningHours) {
            0 -> 0
            1 -> EVENING_REGULAR_RATE_PHP
            2 -> EVENING_TWO_HOUR_DEAL_PHP
            else -> eveningHours * EVENING_THREE_PLUS_RATE_PHP
        }

        val total = daytimeTotal + eveningTotal
        val regularPrice = (daytimeHours * DAYTIME_RATE_PHP) + (eveningHours * EVENING_REGULAR_RATE_PHP)
        val savings = (regularPrice - total).coerceAtLeast(0)
        val deposit = (total + 1) / 2
        val balance = total - deposit

        val dealTag = when {
            eveningHours >= 3 -> "3+ HR EVENING DEAL • ₱200/HR"
            eveningHours == 2 -> "2-HR EVENING DEAL • SAVE ₱50"
            daytimeHours > 0 && eveningHours == 0 -> "DAYTIME PROMO • ₱150/HR"
            daytimeHours > 0 && eveningHours == 1 -> "DAY + EVENING COMBO"
            else -> "EVENING REGULAR RATE"
        }

        val parts = mutableListOf<String>()
        if (daytimeHours > 0) {
            parts.add("${daytimeHours}h Day @ ₱150")
        }
        if (eveningHours == 1) {
            parts.add("1h Eve @ ₱250")
        } else if (eveningHours == 2) {
            parts.add("2h Eve Deal (₱450)")
        } else if (eveningHours >= 3) {
            parts.add("${eveningHours}h Eve Deal @ ₱200")
        }

        return RateBreakdown(
            startHour = startHour,
            durationHours = durationHours,
            daytimeHours = daytimeHours,
            eveningHours = eveningHours,
            daytimeTotalPhp = daytimeTotal,
            eveningTotalPhp = eveningTotal,
            regularPricePhp = regularPrice,
            totalPhp = total,
            depositPhp = deposit,
            balancePhp = balance,
            savingsPhp = savings,
            dealTag = dealTag,
            rateSummary = parts.joinToString(" + ").ifBlank { "Standard Rate" }
        )
    }
}
