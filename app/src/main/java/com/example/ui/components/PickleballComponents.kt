package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.SportsTennis
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SavedCustomerContact
import com.example.data.model.PickleballCatalog
import com.example.data.model.RateBreakdown
import com.example.ui.BookingConfirmationBanner
import com.example.ui.theme.CourtEmerald
import com.example.ui.theme.CourtEmeraldDeep
import com.example.ui.theme.CourtLimeBright
import com.example.ui.theme.PickleballAmberInk
import com.example.ui.theme.PickleballYellow

@Composable
fun PickleballHeroHeader(
    isOnline: Boolean,
    pendingSyncCount: Int,
    isSyncingNow: Boolean,
    onSyncNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF064E2B),
                            CourtEmeraldDeep,
                            CourtEmerald,
                            Color(0xFF159957)
                        )
                    )
                )
                .drawBehind {
                    // Court perspective lines
                    val lineColor = Color.White.copy(alpha = 0.14f)
                    val stroke = 2.dp.toPx()
                    drawRect(
                        color = lineColor,
                        topLeft = Offset(size.width * 0.54f, 10.dp.toPx()),
                        size = Size(size.width * 0.50f, size.height - 20.dp.toPx()),
                        style = Stroke(width = stroke)
                    )
                    // Kitchen line
                    drawLine(
                        color = PickleballYellow.copy(alpha = 0.30f),
                        start = Offset(size.width * 0.67f, 10.dp.toPx()),
                        end = Offset(size.width * 0.67f, size.height - 10.dp.toPx()),
                        strokeWidth = stroke
                    )
                    // Centerline
                    drawLine(
                        color = lineColor,
                        start = Offset(size.width * 0.67f, size.height * 0.5f),
                        end = Offset(size.width, size.height * 0.5f),
                        strokeWidth = stroke
                    )
                    // 3D-feel perforated pickleball glow
                    val ballCenter = Offset(size.width * 0.88f, size.height * 0.38f)
                    val ballRadius = 42.dp.toPx()
                    drawCircle(
                        color = PickleballYellow.copy(alpha = 0.16f),
                        radius = ballRadius + 10.dp.toPx(),
                        center = ballCenter
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(PickleballYellow, Color(0xFFCA8A04)),
                            center = Offset(ballCenter.x - 10f, ballCenter.y - 10f),
                            radius = ballRadius
                        ),
                        radius = ballRadius,
                        center = ballCenter,
                        alpha = 0.92f
                    )
                    val holeOffsets = listOf(
                        Offset(-15f, -14f),
                        Offset(10f, -18f),
                        Offset(-2f, -1f),
                        Offset(18f, 2f),
                        Offset(-17f, 12f),
                        Offset(7f, 16f)
                    )
                    holeOffsets.forEach { hole ->
                        drawCircle(
                            color = Color(0xFF0A4726),
                            radius = 4.2.dp.toPx(),
                            center = Offset(
                                ballCenter.x + hole.x.dp.toPx(),
                                ballCenter.y + hole.y.dp.toPx()
                            )
                        )
                    }
                }
                .statusBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 36.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = PickleballYellow,
                        shape = CircleShape,
                        shadowElevation = 4.dp
                    ) {
                        Icon(
                            imageVector = Icons.Default.SportsTennis,
                            contentDescription = null,
                            tint = PickleballAmberInk,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.venue_name),
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = PickleballYellow,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = stringResource(R.string.venue_location),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }
                }

                Text(
                    text = "PICKLEBALL COURT BOOKING",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = PickleballYellow
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = if (isOnline) Color.White.copy(alpha = 0.18f) else PickleballYellow,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                        modifier = Modifier.testTag("connectivity_status_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (isOnline) Icons.Default.CloudDone else Icons.Default.CloudOff,
                                contentDescription = null,
                                tint = if (isOnline) CourtLimeBright else PickleballAmberInk,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = stringResource(
                                    if (isOnline) R.string.status_live_sync else R.string.status_offline_mode
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isOnline) Color.White else PickleballAmberInk
                            )
                        }
                    }

                    Surface(
                        color = PickleballYellow,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = stringResource(R.string.venue_tagline),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = PickleballAmberInk,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                        )
                    }
                }

                AnimatedVisibility(visible = pendingSyncCount > 0) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.pending_sync_banner, pendingSyncCount),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            )
                            if (isOnline) {
                                Surface(
                                    color = PickleballYellow,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable(enabled = !isSyncingNow) { onSyncNow() }
                                        .testTag("sync_now_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (isSyncingNow) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(12.dp),
                                                strokeWidth = 2.dp,
                                                color = PickleballAmberInk
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Default.Sync,
                                                contentDescription = null,
                                                tint = PickleballAmberInk,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                        Text(
                                            text = stringResource(R.string.action_sync_now),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = PickleballAmberInk
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Overlapping Floating Promo Deal Strip
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            border = BorderStroke(1.5.dp, PickleballYellow),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .offset(y = (-20).dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DealHighlightPill(
                    price = "₱150/hr",
                    label = "Daytime 9–5",
                    bgColor = MaterialTheme.colorScheme.primaryContainer,
                    inkColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(6.dp))
                DealHighlightPill(
                    price = "₱450",
                    label = "2h Eve Deal",
                    bgColor = MaterialTheme.colorScheme.secondaryContainer,
                    inkColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(6.dp))
                DealHighlightPill(
                    price = "₱200/hr",
                    label = "3+ Hrs Eve",
                    bgColor = PickleballYellow,
                    inkColor = PickleballAmberInk,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DealHighlightPill(
    price: String,
    label: String,
    bgColor: Color,
    inkColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = price,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = inkColor,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = inkColor.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun MiniPickleballCourtGraphic(
    isSelected: Boolean,
    isCovered: Boolean,
    modifier: Modifier = Modifier
) {
    val courtSurface = if (isSelected) Color(0xFF0E7C47) else Color(0xFF15803D)
    val kitchenColor = if (isSelected) Color(0xFFFEF08A) else Color(0xFFBBF7D0)
    val lineColor = Color.White.copy(alpha = 0.92f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF064E2B))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val pad = 7.dp.toPx()
            val courtW = size.width - pad * 2
            val courtH = size.height - pad * 2

            // Court floor
            drawRoundRect(
                color = courtSurface,
                topLeft = Offset(pad, pad),
                size = Size(courtW, courtH),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )

            // Non-volley Kitchen zones (middle 30%)
            val kitchenLeft = pad + courtW * 0.34f
            val kitchenWidth = courtW * 0.32f
            drawRect(
                color = kitchenColor.copy(alpha = 0.28f),
                topLeft = Offset(kitchenLeft, pad),
                size = Size(kitchenWidth, courtH)
            )

            // Outer court boundary
            drawRect(
                color = lineColor,
                topLeft = Offset(pad, pad),
                size = Size(courtW, courtH),
                style = Stroke(width = 1.6.dp.toPx())
            )

            // Kitchen lines
            drawLine(
                color = PickleballYellow,
                start = Offset(kitchenLeft, pad),
                end = Offset(kitchenLeft, pad + courtH),
                strokeWidth = 1.5.dp.toPx()
            )
            drawLine(
                color = PickleballYellow,
                start = Offset(kitchenLeft + kitchenWidth, pad),
                end = Offset(kitchenLeft + kitchenWidth, pad + courtH),
                strokeWidth = 1.5.dp.toPx()
            )

            // Service center lines
            val midY = pad + courtH / 2f
            drawLine(
                color = lineColor,
                start = Offset(pad, midY),
                end = Offset(kitchenLeft, midY),
                strokeWidth = 1.2.dp.toPx()
            )
            drawLine(
                color = lineColor,
                start = Offset(kitchenLeft + kitchenWidth, midY),
                end = Offset(pad + courtW, midY),
                strokeWidth = 1.2.dp.toPx()
            )

            // Net center line
            val netX = pad + courtW / 2f
            drawLine(
                color = Color.White,
                start = Offset(netX, pad - 3.dp.toPx()),
                end = Offset(netX, pad + courtH + 3.dp.toPx()),
                strokeWidth = 2.4.dp.toPx()
            )
        }

        Surface(
            color = if (isCovered) PickleballYellow else Color.White.copy(alpha = 0.92f),
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
        ) {
            Text(
                text = if (isCovered) "COVERED" else "OPEN AIR",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = PickleballAmberInk,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
fun PlayerInformationCard(
    customerName: String,
    customerPhone: String,
    playerCount: Int,
    customerNotes: String,
    policyAccepted: Boolean,
    savedContact: SavedCustomerContact?,
    nameError: String?,
    phoneError: String?,
    policyError: String?,
    isInfoReady: Boolean,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onPlayerCountChange: (Int) -> Unit,
    onNotesChange: (String) -> Unit,
    onPolicyChecked: (Boolean) -> Unit,
    onApplySavedContact: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isInfoReady) 2.dp else 1.5.dp,
            color = if (isInfoReady) MaterialTheme.colorScheme.primary else PickleballYellow
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        shape = MaterialTheme.shapes.large,
        modifier = modifier
            .fillMaxWidth()
            .testTag("player_info_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.section_player_info),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.sheet_subtitle_no_signin),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = if (isInfoReady) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        PickleballYellow
                    },
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isInfoReady) Icons.Default.CheckCircle else Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = if (isInfoReady) MaterialTheme.colorScheme.primary else PickleballAmberInk,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isInfoReady) "Ready" else "Required",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (isInfoReady) MaterialTheme.colorScheme.onPrimaryContainer else PickleballAmberInk
                        )
                    }
                }
            }

            if (savedContact != null &&
                (customerName.isBlank() || customerPhone.isBlank())
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onApplySavedContact() }
                        .testTag("use_saved_contact_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Use previous: ${savedContact.name} (${savedContact.phone})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            OutlinedTextField(
                value = customerName,
                onValueChange = onNameChange,
                label = { Text(stringResource(R.string.label_customer_name)) },
                placeholder = { Text(stringResource(R.string.hint_customer_name)) },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                isError = nameError != null,
                supportingText = nameError?.let { err -> { Text(err) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("inline_customer_name_input")
            )

            OutlinedTextField(
                value = customerPhone,
                onValueChange = onPhoneChange,
                label = { Text(stringResource(R.string.label_customer_phone)) },
                placeholder = { Text(stringResource(R.string.hint_customer_phone)) },
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                isError = phoneError != null,
                supportingText = phoneError?.let { err -> { Text(err) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Next
                ),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("inline_customer_phone_input")
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Group,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = stringResource(R.string.label_player_count),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        2 to "2 Players",
                        4 to "4 Players",
                        6 to "6 Players",
                        8 to "8+ Group"
                    ).forEach { (count, label) ->
                        val selected = playerCount == count
                        Surface(
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            shape = RoundedCornerShape(50),
                            border = if (selected) BorderStroke(1.5.dp, PickleballYellow) else null,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable { onPlayerCountChange(count) }
                                .testTag("player_count_chip_$count")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) PickleballYellow else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = customerNotes,
                onValueChange = onNotesChange,
                label = { Text(stringResource(R.string.label_notes)) },
                placeholder = { Text(stringResource(R.string.hint_notes)) },
                leadingIcon = { Icon(Icons.AutoMirrored.Filled.Notes, contentDescription = null) },
                maxLines = 2,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                ),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("inline_customer_notes_input")
            )

            Surface(
                color = if (policyError != null) {
                    MaterialTheme.colorScheme.errorContainer
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                },
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.small)
                    .clickable { onPolicyChecked(!policyAccepted) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = policyAccepted,
                        onCheckedChange = onPolicyChecked,
                        colors = CheckboxDefaults.colors(
                            checkedColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("inline_policy_checkbox")
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.label_policy_checkbox),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (policyError != null) {
                                MaterialTheme.colorScheme.onErrorContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                        if (policyError != null) {
                            Text(
                                text = policyError,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ConfirmationSuccessCard(
    banner: BookingConfirmationBanner,
    onDismiss: () -> Unit,
    onViewMyBookings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val booking = banner.booking
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("booking_confirmation_card"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (banner.isOfflineQueued) {
                            "Pass Queued Offline • ${booking.bookingCode}"
                        } else {
                            "Court Locked In • ${booking.bookingCode}"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.action_close),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Text(
                text = "${booking.courtName} • ${booking.dateKey} • ${PickleballCatalog.formatTimeRange(booking.startHour, booking.durationHours)}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = if (banner.isOfflineQueued) {
                    "Saved for ${booking.customerName} (${booking.customerPhone}, ${booking.playerCount} players). Auto-syncs when back online. 50% Reservation Fee: ₱${booking.depositPhp}."
                } else {
                    "Reserved for ${booking.customerName} (${booking.customerPhone}, ${booking.playerCount} players). Total ₱${booking.totalPhp} • 50% Fee: ₱${booking.depositPhp}."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onViewMyBookings,
                    modifier = Modifier.testTag("view_bookings_from_banner")
                ) {
                    Text("View Court Pass →")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReservationCheckoutSheet(
    courtName: String,
    dateLabel: String,
    breakdown: RateBreakdown,
    customerName: String,
    customerPhone: String,
    playerCount: Int,
    customerNotes: String,
    policyAccepted: Boolean,
    savedContact: SavedCustomerContact?,
    nameError: String?,
    phoneError: String?,
    policyError: String?,
    isOnline: Boolean,
    isSubmitting: Boolean,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onPlayerCountChange: (Int) -> Unit,
    onNotesChange: (String) -> Unit,
    onPolicyChecked: (Boolean) -> Unit,
    onApplySavedContact: () -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.sheet_title_details),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.sheet_subtitle_no_signin),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (breakdown.savingsPhp > 0) {
                    Surface(
                        color = PickleballYellow,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                tint = PickleballAmberInk,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = stringResource(R.string.label_you_save, breakdown.savingsPhp),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = PickleballAmberInk
                            )
                        }
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "$courtName • $dateLabel",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "${PickleballCatalog.formatTimeRange(breakdown.startHour, breakdown.durationHours)} (${breakdown.durationHours} hr${if (breakdown.durationHours > 1) "s" else ""})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = breakdown.rateSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                }
            }

            if (savedContact != null && (customerName.isBlank() || customerPhone.isBlank())) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onApplySavedContact() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Use previous: ${savedContact.name} (${savedContact.phone})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            OutlinedTextField(
                value = customerName,
                onValueChange = onNameChange,
                label = { Text(stringResource(R.string.label_customer_name)) },
                placeholder = { Text(stringResource(R.string.hint_customer_name)) },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                isError = nameError != null,
                supportingText = nameError?.let { err -> { Text(err) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("customer_name_input")
            )

            OutlinedTextField(
                value = customerPhone,
                onValueChange = onPhoneChange,
                label = { Text(stringResource(R.string.label_customer_phone)) },
                placeholder = { Text(stringResource(R.string.hint_customer_phone)) },
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                isError = phoneError != null,
                supportingText = phoneError?.let { err -> { Text(err) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Next
                ),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("customer_phone_input")
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.label_player_count),
                    style = MaterialTheme.typography.labelLarge
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(2 to "2", 4 to "4", 6 to "6", 8 to "8+").forEach { (count, label) ->
                        val selected = playerCount == count
                        Surface(
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(50),
                            border = if (selected) BorderStroke(1.5.dp, PickleballYellow) else null,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable { onPlayerCountChange(count) }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            ) {
                                Text(
                                    text = "$label players",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) PickleballYellow else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = customerNotes,
                onValueChange = onNotesChange,
                label = { Text(stringResource(R.string.label_notes)) },
                placeholder = { Text(stringResource(R.string.hint_notes)) },
                leadingIcon = { Icon(Icons.AutoMirrored.Filled.Notes, contentDescription = null) },
                maxLines = 2,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                ),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("customer_notes_input")
            )

            Surface(
                color = if (policyError != null) {
                    MaterialTheme.colorScheme.errorContainer
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                },
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.small)
                    .clickable { onPolicyChecked(!policyAccepted) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = policyAccepted,
                        onCheckedChange = onPolicyChecked,
                        modifier = Modifier.testTag("sheet_policy_checkbox")
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.label_policy_checkbox),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (policyError != null) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface
                        )
                        if (policyError != null) {
                            Text(
                                text = policyError,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                ),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.label_total_rate),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (breakdown.savingsPhp > 0) {
                                Text(
                                    text = "₱${breakdown.regularPricePhp}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        textDecoration = TextDecoration.LineThrough
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "₱${breakdown.totalPhp}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.label_deposit_due),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "₱${breakdown.depositPhp}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.label_balance_venue),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "₱${breakdown.balancePhp}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (!isOnline) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        Text(
                            text = "Offline Mode: Saved locally & synced automatically when back online.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Button(
                onClick = onSubmit,
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("confirm_reservation_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(stringResource(R.string.cta_submitting))
                } else {
                    Text(
                        text = "${stringResource(R.string.cta_confirm_reservation)} • ₱${breakdown.totalPhp}",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}
