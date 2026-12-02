package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.SportsTennis
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.SportsTennis
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.model.PickleballCatalog
import com.example.data.repository.CourtBookingRepository
import com.example.ui.components.ReservationCheckoutSheet
import com.example.ui.screens.BookCourtScreen
import com.example.ui.screens.MyBookingsScreen
import com.example.ui.screens.RatesAndVenueScreen

const val ROUTE_BOOK = "book"
const val ROUTE_BOOKINGS = "my_bookings"
const val ROUTE_RATES = "rates"

private data class NavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val Destinations = listOf(
    NavDestination(
        route = ROUTE_BOOK,
        labelRes = R.string.nav_book,
        selectedIcon = Icons.Filled.SportsTennis,
        unselectedIcon = Icons.Outlined.SportsTennis,
        testTag = "nav_tab_book"
    ),
    NavDestination(
        route = ROUTE_BOOKINGS,
        labelRes = R.string.nav_bookings,
        selectedIcon = Icons.Filled.ConfirmationNumber,
        unselectedIcon = Icons.Outlined.ConfirmationNumber,
        testTag = "nav_tab_bookings"
    ),
    NavDestination(
        route = ROUTE_RATES,
        labelRes = R.string.nav_rates,
        selectedIcon = Icons.Filled.LocalOffer,
        unselectedIcon = Icons.Outlined.LocalOffer,
        testTag = "nav_tab_rates"
    )
)

@Composable
fun DonaCourtApp() {
    val context = LocalContext.current.applicationContext
    val viewModel: BookingViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                BookingViewModel(CourtBookingRepository(context))
            }
        }
    )

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_BOOK
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.transientMessage) {
        val msg = state.transientMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissTransientMessage()
        }
    }

    val activeBookingsCount = remember(state.myBookings) {
        state.myBookings.count { it.status == "confirmed" }
    }

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.navigationBars,
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        Destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    NavItemIcon(
                                        dest = dest,
                                        selected = selected,
                                        badgeCount = if (dest.route == ROUTE_BOOKINGS) activeBookingsCount else 0
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail {
                        Destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    NavItemIcon(
                                        dest = dest,
                                        selected = selected,
                                        badgeCount = if (dest.route == ROUTE_BOOKINGS) activeBookingsCount else 0
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_BOOK,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 840.dp)
                    ) {
                        composable(ROUTE_BOOK) {
                            BookCourtScreen(
                                state = state,
                                onSelectDate = viewModel::selectDate,
                                onSelectCourt = viewModel::selectCourt,
                                onTapHour = viewModel::onHourTapped,
                                onSelectQuickDuration = viewModel::setQuickDuration,
                                onClearSelection = viewModel::clearSelection,
                                onOpenCheckout = viewModel::openCheckoutSheet,
                                onSyncNow = viewModel::syncPendingNow,
                                onDismissConfirmation = viewModel::dismissConfirmationBanner,
                                onNavigateToBookings = { navigateTo(ROUTE_BOOKINGS) },
                                onNameChange = viewModel::onNameChanged,
                                onPhoneChange = viewModel::onPhoneChanged,
                                onPlayerCountChange = viewModel::onPlayerCountSelected,
                                onNotesChange = viewModel::onNotesChanged,
                                onPolicyChecked = viewModel::onPolicyChecked,
                                onApplySavedContact = viewModel::applySavedContact
                            )
                        }
                        composable(ROUTE_BOOKINGS) {
                            MyBookingsScreen(
                                bookings = state.myBookings,
                                isOnline = state.isOnline,
                                pendingSyncCount = state.pendingSyncCount,
                                onSyncNow = viewModel::syncPendingNow,
                                onCancelBooking = viewModel::cancelBooking,
                                onBrowseCourts = { navigateTo(ROUTE_BOOK) }
                            )
                        }
                        composable(ROUTE_RATES) {
                            RatesAndVenueScreen(
                                onBookNow = { navigateTo(ROUTE_BOOK) }
                            )
                        }
                    }
                }
            }
        }
    }

    val checkoutBreakdown = state.rateBreakdown
    if (state.isCheckoutSheetOpen && checkoutBreakdown != null) {
        val court = PickleballCatalog.getCourtById(state.selectedCourtId)
        val day = state.days.firstOrNull { it.dateKey == state.selectedDateKey } ?: state.days.firstOrNull()
        val dateLabel = if (day != null) "${day.friendlyLabel} (${day.dateKey})" else state.selectedDateKey
        ReservationCheckoutSheet(
            courtName = court.name,
            dateLabel = dateLabel,
            breakdown = checkoutBreakdown,
            customerName = state.customerName,
            customerPhone = state.customerPhone,
            playerCount = state.playerCount,
            customerNotes = state.customerNotes,
            policyAccepted = state.policyAccepted,
            savedContact = state.savedContact,
            nameError = state.nameError,
            phoneError = state.phoneError,
            policyError = state.policyError,
            isOnline = state.isOnline,
            isSubmitting = state.isSubmitting,
            onNameChange = viewModel::onNameChanged,
            onPhoneChange = viewModel::onPhoneChanged,
            onPlayerCountChange = viewModel::onPlayerCountSelected,
            onNotesChange = viewModel::onNotesChanged,
            onPolicyChecked = viewModel::onPolicyChecked,
            onApplySavedContact = viewModel::applySavedContact,
            onSubmit = viewModel::submitReservation,
            onDismiss = viewModel::closeCheckoutSheet
        )
    }
}

@Composable
private fun NavItemIcon(
    dest: NavDestination,
    selected: Boolean,
    badgeCount: Int
) {
    val icon = if (selected) dest.selectedIcon else dest.unselectedIcon
    if (badgeCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ) {
                    Text(badgeCount.toString())
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = stringResource(dest.labelRes))
        }
    } else {
        Icon(imageVector = icon, contentDescription = stringResource(dest.labelRes))
    }
}
