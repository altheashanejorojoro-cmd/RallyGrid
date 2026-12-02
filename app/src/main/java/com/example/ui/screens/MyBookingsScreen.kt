package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.SportsTennis
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BookingEntity
import com.example.data.local.SyncStatus
import com.example.data.model.PickleballCatalog
import com.example.ui.theme.CourtEmerald
import com.example.ui.theme.CourtEmeraldDeep
import com.example.ui.theme.PickleballAmberInk
import com.example.ui.theme.PickleballYellow

@Composable
fun MyBookingsScreen(
    bookings: List<BookingEntity>,
    isOnline: Boolean,
    pendingSyncCount: Int,
    onSyncNow: () -> Unit,
    onCancelBooking: (BookingEntity) -> Unit,
    onBrowseCourts: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pendingCancel by remember { mutableStateOf<BookingEntity?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(CourtEmeraldDeep, CourtEmerald)
                    )
                )
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = PickleballYellow,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ConfirmationNumber,
                            contentDescription = null,
                            tint = PickleballAmberInk,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.my_bookings_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isOnline) "Real-time Firestore sync active" else "Offline cache • Saved on this phone",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
                if (pendingSyncCount > 0 && isOnline) {
                    Button(
                        onClick = onSyncNow,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.testTag("bookings_sync_now_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sync,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.size(6.dp))
                        Text(stringResource(R.string.action_sync_now))
                    }
                }
            }
        }

        if (bookings.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(28.dp),
                    border = BorderStroke(2.dp, PickleballYellow),
                    modifier = Modifier.size(84.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SportsTennis,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(20.dp)
                    )
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    text = stringResource(R.string.my_bookings_empty_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.my_bookings_empty_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(22.dp))
                Button(
                    onClick = onBrowseCourts,
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("empty_browse_courts_button")
                ) {
                    Text(stringResource(R.string.cta_book_first_court))
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(bookings, key = { it.bookingId }) { booking ->
                    CourtPassTicketCard(
                        booking = booking,
                        onCancelClick = { pendingCancel = booking }
                    )
                }
            }
        }
    }

    val targetCancel = pendingCancel
    if (targetCancel != null) {
        AlertDialog(
            onDismissRequest = { pendingCancel = null },
            title = { Text(stringResource(R.string.dialog_cancel_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.dialog_cancel_message,
                        targetCancel.courtName,
                        "${targetCancel.dateKey} ${PickleballCatalog.formatTimeRange(targetCancel.startHour, targetCancel.durationHours)}"
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onCancelBooking(targetCancel)
                        pendingCancel = null
                    },
                    modifier = Modifier.testTag("confirm_cancel_booking_button")
                ) {
                    Text(
                        text = stringResource(R.string.action_confirm_cancel),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingCancel = null }) {
                    Text(stringResource(R.string.action_keep_booking))
                }
            }
        )
    }
}

@Composable
private fun CourtPassTicketCard(
    booking: BookingEntity,
    onCancelClick: () -> Unit
) {
    val syncStatus = remember(booking.syncStatus) {
        SyncStatus.entries.firstOrNull { it.name == booking.syncStatus } ?: SyncStatus.PENDING_SYNC
    }
    val isCancelled = booking.status == "cancelled" ||
        syncStatus == SyncStatus.CANCELLED ||
        syncStatus == SyncStatus.CANCELLED_PENDING_SYNC

    val badgeColor = when (syncStatus) {
        SyncStatus.SYNCED -> MaterialTheme.colorScheme.primaryContainer
        SyncStatus.PENDING_SYNC -> PickleballYellow
        SyncStatus.CONFLICT -> MaterialTheme.colorScheme.errorContainer
        SyncStatus.CANCELLED, SyncStatus.CANCELLED_PENDING_SYNC -> MaterialTheme.colorScheme.surfaceVariant
    }
    val badgeInk = when (syncStatus) {
        SyncStatus.SYNCED -> MaterialTheme.colorScheme.onPrimaryContainer
        SyncStatus.PENDING_SYNC -> PickleballAmberInk
        SyncStatus.CONFLICT -> MaterialTheme.colorScheme.onErrorContainer
        SyncStatus.CANCELLED, SyncStatus.CANCELLED_PENDING_SYNC -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val badgeText = when (syncStatus) {
        SyncStatus.SYNCED -> stringResource(R.string.sync_badge_synced)
        SyncStatus.PENDING_SYNC -> stringResource(R.string.sync_badge_pending)
        SyncStatus.CONFLICT -> stringResource(R.string.sync_badge_conflict)
        SyncStatus.CANCELLED, SyncStatus.CANCELLED_PENDING_SYNC -> stringResource(R.string.sync_badge_cancelled)
    }
    val badgeIcon = when (syncStatus) {
        SyncStatus.SYNCED -> Icons.Default.CloudDone
        SyncStatus.PENDING_SYNC -> Icons.Default.CloudQueue
        SyncStatus.CONFLICT -> Icons.Default.ErrorOutline
        SyncStatus.CANCELLED, SyncStatus.CANCELLED_PENDING_SYNC -> Icons.Default.CalendarMonth
    }
    val canvasBg = MaterialTheme.colorScheme.background
    val outlineColor = MaterialTheme.colorScheme.outline

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isCancelled) {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = if (syncStatus == SyncStatus.CONFLICT) 1.5.dp else 1.dp,
            color = if (syncStatus == SyncStatus.CONFLICT) MaterialTheme.colorScheme.error else outlineColor.copy(alpha = 0.7f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isCancelled) 0.dp else 4.dp),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("booking_card_${booking.bookingCode}")
    ) {
        Column {
            // Ticket Top Strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (isCancelled) {
                            Brush.horizontalGradient(listOf(Color(0xFF475569), Color(0xFF64748B)))
                        } else {
                            Brush.horizontalGradient(listOf(CourtEmeraldDeep, CourtEmerald))
                        }
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = PickleballYellow,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = booking.bookingCode,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = PickleballAmberInk,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = booking.courtName,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Surface(
                        color = badgeColor,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = badgeIcon,
                                contentDescription = null,
                                tint = badgeInk,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeInk,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Schedule & Player Info Body
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "${booking.dateKey} • ${PickleballCatalog.formatTimeRange(booking.startHour, booking.durationHours)} (${booking.durationHours} hr${if (booking.durationHours > 1) "s" else ""})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = booking.customerName,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = booking.customerPhone,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Group,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "${booking.playerCount}p",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (!booking.notes.isNullOrBlank()) {
                    Text(
                        text = "Note: ${booking.notes}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (!booking.errorNote.isNullOrBlank() && syncStatus == SyncStatus.CONFLICT) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = booking.errorNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }

            // Perforated Ticket Tear Line
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(18.dp)
            ) {
                val radius = 9.dp.toPx()
                val midY = size.height / 2f
                drawCircle(
                    color = canvasBg,
                    radius = radius,
                    center = Offset(0f, midY)
                )
                drawCircle(
                    color = canvasBg,
                    radius = radius,
                    center = Offset(size.width, midY)
                )
                drawLine(
                    color = outlineColor.copy(alpha = 0.55f),
                    start = Offset(radius + 4.dp.toPx(), midY),
                    end = Offset(size.width - radius - 4.dp.toPx(), midY),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                )
            }

            // Ticket Stub Footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 14.dp, top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Total ₱${booking.totalPhp} • 50% Fee: ₱${booking.depositPhp}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = booking.rateSummary,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!isCancelled) {
                    OutlinedButton(
                        onClick = onCancelClick,
                        modifier = Modifier.testTag("cancel_booking_${booking.bookingCode}")
                    ) {
                        Text(stringResource(R.string.action_cancel_booking))
                    }
                }
            }
        }
    }
}
