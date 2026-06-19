package com.example.rentalhub.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.rentalhub.ui.admin.customer.AddEditCustomerScreen
import com.example.rentalhub.ui.admin.customer.CustomerDetailScreen
import com.example.rentalhub.ui.admin.customer.CustomerListScreen
import com.example.rentalhub.ui.admin.dashboard.AdminDashboardScreen
import com.example.rentalhub.ui.admin.payment.PaymentDetailScreen
import com.example.rentalhub.ui.admin.payment.PaymentListScreen
import com.example.rentalhub.ui.admin.property.AddEditPropertyScreen
import com.example.rentalhub.ui.admin.property.PropertyDetailScreen
import com.example.rentalhub.ui.admin.property.PropertyListScreen
import com.example.rentalhub.ui.admin.rental.AddEditRentalScreen
import com.example.rentalhub.ui.admin.rental.RentalMappingScreen
import com.example.rentalhub.ui.admin.reports.ReportDetailScreen
import com.example.rentalhub.ui.admin.reports.ReportsScreen
import com.example.rentalhub.ui.admin.utility.UtilityManagementScreen
import com.example.rentalhub.ui.auth.LoginScreen
import com.example.rentalhub.ui.components.RentalBottomBar
import com.example.rentalhub.ui.customer.dashboard.CustomerDashboardScreen
import com.example.rentalhub.ui.customer.history.PaymentHistoryScreen
import com.example.rentalhub.ui.customer.history.ReceiptScreen
import com.example.rentalhub.ui.customer.payment.CustomerPaymentScreen
import com.example.rentalhub.ui.customer.payment.PaymentGatewayScreen
import com.example.rentalhub.ui.customer.utility.CustomerUtilityScreen

/**
 * Main navigation host for the RentalHub app.
 * Handles role-based routing between Admin and Customer flows.
 */
@Composable
fun RentalNavHost(
    navController: NavHostController = rememberNavController()
) {
    var isAdmin by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var loggedInUserId by rememberSaveable { mutableStateOf(0L) }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Determine if bottom bar should be shown
    val showBottomBar = remember(currentRoute) {
        currentRoute != null && !currentRoute.contains("Login") && !currentRoute.contains("Splash")
                && !currentRoute.contains("AddEdit") && !currentRoute.contains("Detail")
                && !currentRoute.contains("Gateway") && !currentRoute.contains("Receipt")
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar && isAdmin != null) {
                RentalBottomBar(
                    selectedTab = selectedTab,
                    onTabSelected = { tab ->
                        selectedTab = tab
                        when {
                            isAdmin == true -> when (tab) {
                                0 -> navController.navigate(AdminDashboardRoute) {
                                    popUpTo(AdminDashboardRoute) { inclusive = true }
                                }
                                1 -> navController.navigate(PropertyListRoute) {
                                    popUpTo(AdminDashboardRoute)
                                }
                                2 -> navController.navigate(CustomerListRoute) {
                                    popUpTo(AdminDashboardRoute)
                                }
                                3 -> navController.navigate(PaymentListRoute) {
                                    popUpTo(AdminDashboardRoute)
                                }
                                4 -> navController.navigate(ReportsRoute) {
                                    popUpTo(AdminDashboardRoute)
                                }
                            }
                            isAdmin == false -> when (tab) {
                                0 -> navController.navigate(CustomerDashboardRoute) {
                                    popUpTo(CustomerDashboardRoute) { inclusive = true }
                                }
                                1 -> navController.navigate(CustomerUtilityRoute) {
                                    popUpTo(CustomerDashboardRoute)
                                }
                                2 -> navController.navigate(CustomerPaymentRoute) {
                                    popUpTo(CustomerDashboardRoute)
                                }
                                3 -> navController.navigate(PaymentHistoryRoute) {
                                    popUpTo(CustomerDashboardRoute)
                                }
                            }
                        }
                    },
                    isAdmin = isAdmin ?: true
                )
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = LoginRoute,
            modifier = Modifier.padding(paddingValues),
            enterTransition = {
                fadeIn(animationSpec = tween(300)) + slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Start, tween(300)
                )
            },
            exitTransition = {
                fadeOut(animationSpec = tween(300)) + slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Start, tween(300)
                )
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(300)) + slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.End, tween(300)
                )
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(300)) + slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.End, tween(300)
                )
            }
        ) {
            // ===== AUTH =====
            composable<LoginRoute> {
                LoginScreen(
                    onLoginSuccess = { userId, role ->
                        loggedInUserId = userId
                        isAdmin = role == "ADMIN"
                        selectedTab = 0
                        if (role == "ADMIN") {
                            navController.navigate(AdminDashboardRoute) {
                                popUpTo(LoginRoute) { inclusive = true }
                            }
                        } else {
                            navController.navigate(CustomerDashboardRoute) {
                                popUpTo(LoginRoute) { inclusive = true }
                            }
                        }
                    }
                )
            }

            // ===== ADMIN SCREENS =====
            composable<AdminDashboardRoute> {
                AdminDashboardScreen(
                    onPropertyClick = { navController.navigate(PropertyDetailRoute(it)) },
                    onAddProperty = { navController.navigate(AddEditPropertyRoute()) },
                    onAddTenant = { navController.navigate(AddEditCustomerRoute()) },
                    onPaymentClick = { navController.navigate(PaymentDetailRoute(it)) },
                    onViewAllPayments = {
                        selectedTab = 3
                        navController.navigate(PaymentListRoute)
                    }
                )
            }

            composable<PropertyListRoute> {
                PropertyListScreen(
                    onPropertyClick = { navController.navigate(PropertyDetailRoute(it)) },
                    onAddProperty = { navController.navigate(AddEditPropertyRoute()) }
                )
            }

            composable<PropertyDetailRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<PropertyDetailRoute>()
                PropertyDetailScreen(
                    propertyId = route.propertyId,
                    onBack = { navController.popBackStack() },
                    onEdit = { navController.navigate(AddEditPropertyRoute(it)) },
                    onManageUtilities = { navController.navigate(UtilityManagementRoute) }
                )
            }

            composable<AddEditPropertyRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<AddEditPropertyRoute>()
                AddEditPropertyScreen(
                    propertyId = route.propertyId,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }

            composable<CustomerListRoute> {
                CustomerListScreen(
                    onCustomerClick = { navController.navigate(CustomerDetailRoute(it)) },
                    onAddCustomer = { navController.navigate(AddEditCustomerRoute()) }
                )
            }

            composable<CustomerDetailRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<CustomerDetailRoute>()
                CustomerDetailScreen(
                    customerId = route.customerId,
                    onBack = { navController.popBackStack() },
                    onEdit = { navController.navigate(AddEditCustomerRoute(it)) }
                )
            }

            composable<AddEditCustomerRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<AddEditCustomerRoute>()
                AddEditCustomerScreen(
                    customerId = route.customerId,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }

            composable<RentalMappingListRoute> {
                RentalMappingScreen(
                    onAddMapping = { navController.navigate(AddEditRentalRoute()) },
                    onMappingClick = { navController.navigate(AddEditRentalRoute(it)) }
                )
            }

            composable<AddEditRentalRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<AddEditRentalRoute>()
                AddEditRentalScreen(
                    mappingId = route.mappingId,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }

            composable<UtilityManagementRoute> {
                UtilityManagementScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable<PaymentListRoute> {
                PaymentListScreen(
                    onPaymentClick = { navController.navigate(PaymentDetailRoute(it)) }
                )
            }

            composable<PaymentDetailRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<PaymentDetailRoute>()
                PaymentDetailScreen(
                    paymentId = route.paymentId,
                    onBack = { navController.popBackStack() },
                    onViewReceipt = { navController.navigate(ReceiptRoute(it)) }
                )
            }

            composable<ReportsRoute> {
                ReportsScreen(
                    onReportClick = { reportType ->
                        navController.navigate(ReportsRoute)
                    }
                )
            }

            // ===== CUSTOMER SCREENS =====
            composable<CustomerDashboardRoute> {
                CustomerDashboardScreen(
                    userId = loggedInUserId.toLong(),
                    onPayNow = {
                        selectedTab = 2
                        navController.navigate(CustomerPaymentRoute)
                    },
                    onViewUtilities = {
                        selectedTab = 1
                        navController.navigate(CustomerUtilityRoute)
                    }
                )
            }

            composable<CustomerUtilityRoute> {
                CustomerUtilityScreen(
                    userId = loggedInUserId.toLong()
                )
            }

            composable<CustomerPaymentRoute> {
                CustomerPaymentScreen(
                    userId = loggedInUserId.toLong(),
                    onProceedToGateway = {
                        navController.navigate(PaymentGatewayRoute)
                    }
                )
            }

            composable<PaymentGatewayRoute> {
                PaymentGatewayScreen(
                    onPaymentComplete = {
                        navController.navigate(CustomerDashboardRoute) {
                            popUpTo(CustomerDashboardRoute) { inclusive = true }
                        }
                        selectedTab = 0
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable<PaymentHistoryRoute> {
                PaymentHistoryScreen(
                    userId = loggedInUserId.toLong(),
                    onViewReceipt = { navController.navigate(ReceiptRoute(it)) }
                )
            }

            composable<ReceiptRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<ReceiptRoute>()
                ReceiptScreen(
                    paymentId = route.paymentId,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
