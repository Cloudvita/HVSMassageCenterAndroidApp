package com.hanumanvyayamshala.satyamassage.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.hanumanvyayamshala.satyamassage.model.SessionPackage
import com.hanumanvyayamshala.satyamassage.ui.BookingViewModel
import com.hanumanvyayamshala.satyamassage.ui.screens.DetailsScreen
import com.hanumanvyayamshala.satyamassage.ui.screens.HomeScreen
import com.hanumanvyayamshala.satyamassage.ui.screens.MyBookingsScreen
import com.hanumanvyayamshala.satyamassage.ui.screens.PackageScreen
import com.hanumanvyayamshala.satyamassage.ui.screens.ReceiptScreen
import com.hanumanvyayamshala.satyamassage.ui.screens.ScheduleScreen
import com.hanumanvyayamshala.satyamassage.ui.screens.SummaryScreen
import com.hanumanvyayamshala.satyamassage.util.PractitionerContact

object Routes {
    const val HOME = "home"
    const val BOOKINGS = "bookings"
    const val PACKAGE = "book/package"
    const val SCHEDULE = "book/schedule"
    const val DETAILS = "book/details"
    const val SUMMARY = "book/summary"
    const val RECEIPT = "receipt/{bookingId}?fresh={fresh}"

    fun receipt(id: String, fresh: Boolean = false) = "receipt/$id?fresh=$fresh"
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab(Routes.HOME, "Home", Icons.Filled.Home),
    Tab(Routes.BOOKINGS, "My Bookings", Icons.AutoMirrored.Filled.List),
)

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    // One activity-scoped ViewModel shared across the whole booking flow.
    val vm: BookingViewModel = viewModel(factory = BookingViewModel.Factory)
    val context = LocalContext.current
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showTabs = currentRoute == Routes.HOME || currentRoute == Routes.BOOKINGS

    fun startBooking(pkg: SessionPackage?) {
        vm.startNewBooking(pkg)
        navController.navigate(Routes.PACKAGE)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showTabs) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = null, modifier = Modifier.size(28.dp)) },
                            label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    onBook = ::startBooking,
                    onCall = { PractitionerContact.dial(context) },
                )
            }
            composable(Routes.BOOKINGS) {
                MyBookingsScreen(
                    vm = vm,
                    onOpen = { id -> navController.navigate(Routes.receipt(id)) },
                    onBook = { startBooking(null) },
                )
            }
            composable(Routes.PACKAGE) {
                PackageScreen(
                    vm = vm,
                    onBack = { navController.popBackStack() },
                    onNext = { navController.navigate(Routes.SCHEDULE) },
                )
            }
            composable(Routes.SCHEDULE) {
                ScheduleScreen(
                    vm = vm,
                    onBack = { navController.popBackStack() },
                    onNext = { navController.navigate(Routes.DETAILS) },
                )
            }
            composable(Routes.DETAILS) {
                DetailsScreen(
                    vm = vm,
                    onBack = { navController.popBackStack() },
                    onNext = { navController.navigate(Routes.SUMMARY) },
                )
            }
            composable(Routes.SUMMARY) {
                SummaryScreen(
                    vm = vm,
                    onBack = { navController.popBackStack() },
                    onConfirmed = { id ->
                        // Clear the booking steps so Back from the receipt returns Home.
                        navController.navigate(Routes.receipt(id, fresh = true)) {
                            popUpTo(Routes.HOME)
                        }
                    },
                )
            }
            composable(
                route = Routes.RECEIPT,
                arguments = listOf(
                    navArgument("bookingId") { type = NavType.StringType },
                    navArgument("fresh") { type = NavType.BoolType; defaultValue = false },
                ),
            ) { entry ->
                ReceiptScreen(
                    vm = vm,
                    bookingId = entry.arguments?.getString("bookingId").orEmpty(),
                    isFresh = entry.arguments?.getBoolean("fresh") ?: false,
                    onBack = { navController.popBackStack() },
                    onHome = { navController.popBackStack(Routes.HOME, inclusive = false) },
                )
            }
        }
    }
}
