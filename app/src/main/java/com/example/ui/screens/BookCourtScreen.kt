package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CachedSlotEntity
import com.example.data.model.CourtInfo
import com.example.data.model.DayOption
import com.example.data.model.PickleballCatalog
import com.example.ui.BookingUiState
import com.example.ui.components.ConfirmationSuccessCard
import com.example.ui.components.MiniPickleballCourtGraphic
import com.example.ui.components.PickleballHeroHeader
import com.example.ui.components.PlayerInformationCard
import com.example.ui.theme.CourtEmerald
import com.example.ui.theme.CourtEmeraldDeep
import com.example.ui.theme.PickleballAmberInk
import com.example.ui.theme.PickleballYellow

@Composable
fun BookCourtScreen(
    state: BookingUiState,
    onSelectDate: (String) -> Unit,
    onSelectCourt: (String) -> Unit,
    onTapHour: (Int) -> Unit,
    onSelectQuickDuration: (Int) -> Unit,
    onClearSelection: () -> Unit,
    onOpenCheckout: () -> Unit,
    onSyncNow: () -> Unit,
    onDismissConfirmation: () -> Unit,
    onNavigateToBookings: () -> Unit,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onPlayerCountChange: (Int) -> Unit,
    onNotesChange: (String) -> Unit,
    onPolicyChecked: (Boolean) -> Unit,
    onApplySavedContact: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedCourt = PickleballCatalog.getCourtById(state.selectedCourtId)
    val selectedDay = state.days.firstOrNull { it.dateKey == state.selectedDateKey } ?: state.days.first()

    val bookedMapForCourt = state.bookedSlotsForDate
        .filter { it.courtId == state.selectedCourtId && it.dateKey == state.selectedDateKey }
        .associateBy { it.hour }

    val selectedHoursSet = state.selection?.hours?.toSet() ?: emptySet()

    Column(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                PickleballHeroHeader(
                    isOnline = state.isOnline,
                    pendingSyncCount = state.pendingSyncCount,
                    isSyncingNow = state.isSyncingNow,
                    onSyncNow = onSyncNow
                )
            }

            if (!state.cloudSyncWarning.isNullOrBlank()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, PickleballYellow),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("cloud_sync_warning_banner")
                    ) {
                        Text(
                            text = state.cloudSyncWarning,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            if (state.confirmationBanner != null) {
                item {
                    ConfirmationSuccessCard(
                        banner = state.confirmationBanner,
                        onDismiss = onDismissConfirmation,
                        onViewMyBookings = {
                            onDismissConfirmation()
                            onNavigateToBookings()
                        },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // Step 1: Pick Date
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.section_pick_date),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = selectedDay.friendlyLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.days, key = { it.dateKey }) { day ->
                            DateChip(
                                day = day,
                                isSelected = day.dateKey == state.selectedDateKey,
                                onClick = { onSelectDate(day.dateKey) }
                            )
                        }
                    }
                }
            }

            // Step 2: Visual Mini-Court Cards
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.section_pick_court),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(PickleballCatalog.courts, key = { it.id }) { court ->
                            val bookedCount = state.bookedSlotsForDate.count {
                                it.courtId == court.id && it.dateKey == state.selectedDateKey
                            }
                            val totalHours = PickleballCatalog.operatingHours.size
                            val openCount = (totalHours - bookedCount).coerceAtLeast(0)
                            CourtCard(
                                court = court,
                                openHoursCount = openCount,
                                totalHoursCount = totalHours,
                                isSelected = court.id == state.selectedCourtId,
                                onClick = { onSelectCourt(court.id) }
                            )
                        }
                    }
                }
            }

            // Step 3: Interactive Hourly Slots
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(R.string.section_pick_hours),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.tap_hint_hours),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    AnimatedVisibility(visible = state.selection != null) {
                        val currentSel = state.selection
                        if (currentSel != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Duration:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                listOf(
                                    1 to "1 hr",
                                    2 to "2 hrs",
                                    3 to "3 hrs",
                                    4 to "4 hrs"
                                ).forEach { (hrs, label) ->
                                    val isActive = currentSel.durationHours == hrs
                                    Surface(
                                        color = if (isActive) {
                                            PickleballYellow
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant
                                        },
                                        shape = RoundedCornerShape(50),
                                        border = if (isActive) {
                                            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                        } else null,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(50))
                                            .clickable { onSelectQuickDuration(hrs) }
                                            .testTag("quick_duration_$hrs")
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Medium
                                            ),
                                            color = if (isActive) PickleballAmberInk else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    RatePeriodHeader(
                        title = stringResource(R.string.badge_daytime),
                        subtitle = "9:00 AM – 5:00 PM • ₱150 / hr",
                        isEvening = false
                    )
                    HourlySlotGrid(
                        hours = PickleballCatalog.operatingHours.filter { !PickleballCatalog.isEveningHour(it) },
                        bookedMap = bookedMapForCourt,
                        selectedHours = selectedHoursSet,
                        onTapHour = onTapHour
                    )

                    Spacer(Modifier.height(4.dp))

                    RatePeriodHeader(
                        title = stringResource(R.string.badge_evening),
                        subtitle = "5:00 PM – 12:00 MN • ₱250/hr • 2h ₱450 • 3+h ₱200/hr",
                        isEvening = true
                    )
                    HourlySlotGrid(
                        hours = PickleballCatalog.operatingHours.filter { PickleballCatalog.isEveningHour(it) },
                        bookedMap = bookedMapForCourt,
                        selectedHours = selectedHoursSet,
                        onTapHour = onTapHour
                    )
                }
            }

            // Step 4: Mandatory Customer Information Card directly in the flow
            item {
                PlayerInformationCard(
                    customerName = state.customerName,
                    customerPhone = state.customerPhone,
                    playerCount = state.playerCount,
                    customerNotes = state.customerNotes,
                    policyAccepted = state.policyAccepted,
                    savedContact = state.savedContact,
                    nameError = state.nameError,
                    phoneError = state.phoneError,
                    policyError = state.policyError,
                    isInfoReady = state.isPlayerInfoReady,
                    onNameChange = onNameChange,
                    onPhoneChange = onPhoneChange,
                    onPlayerCountChange = onPlayerCountChange,
                    onNotesChange = onNotesChange,
                    onPolicyChecked = onPolicyChecked,
                    onApplySavedContact = onApplySavedContact,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Energetic Bottom Action Bar
        Surface(
            tonalElevation = 8.dp,
            shadowElevation = 12.dp,
            color = CourtEmeraldDeep,
            modifier = Modifier.fillMaxWidth()
        ) {
            val breakdown = state.rateBreakdown
            if (breakdown == null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.EventAvailable,
                        contentDescription = null,
                        tint = PickleballYellow
                    )
                    Text(
                        text = stringResource(R.string.cta_select_slots),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${selectedCourt.shortName} • ${PickleballCatalog.formatTimeRange(breakdown.startHour, breakdown.durationHours)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (breakdown.savingsPhp > 0) {
                                    Surface(
                                        color = PickleballYellow,
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = "SAVE ₱${breakdown.savingsPhp}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = PickleballAmberInk,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "${breakdown.rateSummary} • 50% Deposit: ₱${breakdown.depositPhp}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = onClearSelection,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("clear_selection_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear selected hours",
                                tint = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }

                    Button(
                        onClick = onOpenCheckout,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PickleballYellow,
                            contentColor = PickleballAmberInk
                        ),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("proceed_to_booking_button")
                    ) {
                        if (breakdown.savingsPhp > 0) {
                            Text(
                                text = "₱${breakdown.regularPricePhp}",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    textDecoration = TextDecoration.LineThrough
                                ),
                                color = PickleballAmberInk.copy(alpha = 0.65f)
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(
                            text = stringResource(
                                if (state.isPlayerInfoReady) {
                                    R.string.cta_continue_booking
                                } else {
                                    R.string.cta_enter_info_to_book
                                },
                                "₱${breakdown.totalPhp}"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DateChip(
    day: DayOption,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) PickleballYellow else MaterialTheme.colorScheme.outline
        ),
        shadowElevation = if (isSelected) 5.dp else 1.dp,
        modifier = Modifier
            .width(74.dp)
            .heightIn(min = 80.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable { onClick() }
            .testTag("date_chip_${day.dateKey}")
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = day.dayOfWeekShort,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (isSelected) PickleballYellow else MaterialTheme.colorScheme.primary
            )
            Text(
                text = day.dayNumber,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = day.monthShort,
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) {
                    Color.White.copy(alpha = 0.9f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

@Composable
private fun CourtCard(
    court: CourtInfo,
    openHoursCount: Int,
    totalHoursCount: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val openFraction = if (totalHoursCount > 0) openHoursCount.toFloat() / totalHoursCount else 0f

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 5.dp else 1.dp),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .width(224.dp)
            .clip(MaterialTheme.shapes.large)
            .clickable { onClick() }
            .testTag("court_card_${court.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MiniPickleballCourtGraphic(
                isSelected = isSelected,
                isCovered = court.isCovered
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = court.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (isSelected) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(50)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected court",
                            tint = PickleballYellow,
                            modifier = Modifier
                                .padding(3.dp)
                                .size(14.dp)
                        )
                    }
                }
            }

            Text(
                text = "${court.surface} • ${court.features}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LinearProgressIndicator(
                    progress = { openFraction },
                    color = if (openHoursCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                )
                Text(
                    text = if (openHoursCount > 0) "$openHoursCount of $totalHoursCount hrs open" else "Fully booked",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (openHoursCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun RatePeriodHeader(
    title: String,
    subtitle: String,
    isEvening: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(
                if (isEvening) {
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFFFEF08A), Color(0xFFFDE047))
                    )
                } else {
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFFD5F7E0), Color(0xFFBBF7D0))
                    )
                }
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = if (isEvening) PickleballAmberInk else CourtEmerald,
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    imageVector = if (isEvening) Icons.Default.NightsStay else Icons.Default.WbSunny,
                    contentDescription = null,
                    tint = PickleballYellow,
                    modifier = Modifier
                        .padding(6.dp)
                        .size(16.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isEvening) PickleballAmberInk else CourtEmeraldDeep
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isEvening) PickleballAmberInk.copy(alpha = 0.85f) else CourtEmeraldDeep.copy(alpha = 0.85f)
                )
            }
            if (isEvening) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = null,
                    tint = PickleballAmberInk,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun HourlySlotGrid(
    hours: List<Int>,
    bookedMap: Map<Int, CachedSlotEntity>,
    selectedHours: Set<Int>,
    onTapHour: (Int) -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val columns = if (maxWidth >= 560.dp) 4 else 3
        val rows = hours.chunked(columns)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rows.forEach { rowHours ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowHours.forEach { hour ->
                        val bookedSlot = bookedMap[hour]
                        val isSelected = hour in selectedHours
                        HourSlotCell(
                            hour = hour,
                            bookedSlot = bookedSlot,
                            isSelected = isSelected,
                            onClick = { onTapHour(hour) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(columns - rowHours.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun HourSlotCell(
    hour: Int,
    bookedSlot: CachedSlotEntity?,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBooked = bookedSlot != null
    val isMine = bookedSlot?.isOwnedByThisDevice == true
    val isEvening = PickleballCatalog.isEveningHour(hour)
    val baseRate = if (isEvening) PickleballCatalog.EVENING_REGULAR_RATE_PHP else PickleballCatalog.DAYTIME_RATE_PHP

    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.03f else 1f,
        animationSpec = spring(),
        label = "slot_scale"
    )

    val containerColor: Color
    val contentColor: Color
    val borderStroke: BorderStroke
    val statusLabel: String

    when {
        isSelected -> {
            containerColor = MaterialTheme.colorScheme.primary
            contentColor = Color.White
            borderStroke = BorderStroke(2.5.dp, PickleballYellow)
            statusLabel = stringResource(R.string.badge_selected)
        }
        isMine -> {
            containerColor = MaterialTheme.colorScheme.secondaryContainer
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            borderStroke = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary)
            statusLabel = stringResource(R.string.badge_yours)
        }
        isBooked -> {
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
            borderStroke = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            statusLabel = stringResource(R.string.badge_booked)
        }
        else -> {
            containerColor = MaterialTheme.colorScheme.surface
            contentColor = MaterialTheme.colorScheme.onSurface
            borderStroke = BorderStroke(
                1.2.dp,
                if (isEvening) Color(0xFFEAB308).copy(alpha = 0.65f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            )
            statusLabel = "₱$baseRate"
        }
    }

    Surface(
        color = containerColor,
        contentColor = contentColor,
        shape = MaterialTheme.shapes.small,
        border = borderStroke,
        shadowElevation = if (isSelected) 5.dp else if (!isBooked) 1.dp else 0.dp,
        modifier = modifier
            .scale(scale)
            .heightIn(min = 60.dp)
            .clip(MaterialTheme.shapes.small)
            .clickable(enabled = !isBooked) { onClick() }
            .testTag("hour_slot_$hour")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "${PickleballCatalog.formatHourShort(hour)}–${PickleballCatalog.formatHourShort(hour + 1)}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                maxLines = 1
            )
            Text(
                text = statusLabel,
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) PickleballYellow else contentColor.copy(alpha = 0.85f),
                fontWeight = if (isSelected || isMine) FontWeight.ExtraBold else FontWeight.Medium
            )
        }
    }
}
