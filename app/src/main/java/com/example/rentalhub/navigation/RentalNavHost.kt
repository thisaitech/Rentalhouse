package com.example.rentalhub.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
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
import com.example.rentalhub.ui.admin.notifications.AdminNotificationsScreen
import com.example.rentalhub.ui.admin.bill.BillDetailScreen
import com.example.rentalhub.ui.admin.bill.BillListScreen
import com.example.rentalhub.ui.admin.payment.PaymentDetailScreen
import com.example.rentalhub.ui.admin.payment.PaymentListScreen
import com.example.rentalhub.ui.admin.payment.AddPaymentScreen
import com.example.rentalhub.ui.admin.property.AddEditPropertyScreen
import com.example.rentalhub.ui.admin.property.PropertyDetailScreen
import com.example.rentalhub.ui.admin.property.PropertyListScreen
import com.example.rentalhub.ui.admin.rental.AddEditRentalScreen
import com.example.rentalhub.ui.admin.rental.RentalMappingScreen
import com.example.rentalhub.ui.admin.profile.AdminProfileScreen
import com.example.rentalhub.ui.admin.reports.ReportsScreen
import com.example.rentalhub.ui.admin.utility.AddUtilityScreen
import com.example.rentalhub.ui.admin.utility.UtilityManagementScreen
import com.example.rentalhub.ui.auth.LoginScreen
import com.example.rentalhub.ui.components.RentalBottomBar
import com.example.rentalhub.ui.customer.dashboard.CustomerDashboardScreen
import com.example.rentalhub.ui.customer.history.PaymentHistoryScreen
import com.example.rentalhub.ui.customer.history.ReceiptScreen
import com.example.rentalhub.ui.customer.payment.CustomerPaymentScreen
import com.example.rentalhub.ui.customer.payment.PaymentGatewayScreen
import com.example.rentalhub.ui.customer.profile.CustomerProfileScreen
import com.example.rentalhub.ui.customer.utility.CustomerUtilityScreen

/**
 * Main navigation host for the RentalHub app.
 * Handles role-based routing between Admin and Customer flows.
 */
@Composable
fun RentalNavHost(
    navController: NavHostController = rememberNavController()
) {
    var isAdmin by remember { mutableStateOf<Boolean?>(null) }
    var loggedInUserId by remember { mutableStateOf(0L) }
    var selectedTab by remember { mutableIntStateOf(0) }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Determine if bottom bar should be shown
    val showBottomBar = remember(currentRoute) {
        currentRoute != null && !currentRoute.contains("Login") && !currentRoute.contains("Splash")
                && !currentRoute.contains("AddEdit") && !currentRoute.contains("Detail")
                && !currentRoute.contains("Gateway") && !currentRoute.contains("Receipt")
                && !currentRoute.contains("BillDetail")
                && !currentRoute.contains("AdminNotifications")
                && !currentRoute.contains("Profile")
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
                                1 -> navController.navigate(PropertyListRoute(statusFilter = "ALL", typeFilter = "ALL")) {
                                    popUpTo(AdminDashboardRoute)
                                    launchSingleTop = true
                                }
                                2 -> navController.navigate(CustomerListRoute) {
                                    popUpTo(AdminDashboardRoute)
                                }
                                3 -> navController.navigate(BillListRoute) {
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
                fadeIn(animationSpec = tween(380, easing = FastOutSlowInEasing)) + slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Start,
                    tween(380, easing = FastOutSlowInEasing)
                ) { fullWidth -> fullWidth / 8 }
            },
            exitTransition = {
                fadeOut(animationSpec = tween(280, easing = FastOutSlowInEasing)) + slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Start,
                    tween(280, easing = FastOutSlowInEasing)
                ) { fullWidth -> fullWidth / 8 }
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(380, easing = FastOutSlowInEasing)) + slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.End,
                    tween(380, easing = FastOutSlowInEasing)
                ) { fullWidth -> fullWidth / 8 }
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(280, easing = FastOutSlowInEasing)) + slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.End,
                    tween(280, easing = FastOutSlowInEasing)
                ) { fullWidth -> fullWidth / 8 }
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
                    onAddProperty = { type ->
                        navController.navigate(AddEditPropertyRoute(prefillType = type))
                    },
                    onAddTenant = { navController.navigate(AddEditCustomerRoute()) },
                    onManageLeases = { navController.navigate(RentalMappingListRoute) },
                    onPaymentClick = { navController.navigate(PaymentDetailRoute(it)) },
                    onViewAllPayments = {
                        selectedTab = 3
                        navController.navigate(BillListRoute)
                    },
                    onProfileClick = {
                        navController.navigate(AdminProfileRoute(loggedInUserId))
                    },
                    onTotalPropertiesClick = {
                        selectedTab = 1
                        navController.navigate(PropertyListRoute(statusFilter = "ALL")) {
                            launchSingleTop = true
                        }
                    },
                    onOccupiedClick = {
                        selectedTab = 1
                        navController.navigate(PropertyListRoute(statusFilter = "OCCUPIED")) {
                            launchSingleTop = true
                        }
                    },
                    onVacantClick = {
                        selectedTab = 1
                        navController.navigate(PropertyListRoute(statusFilter = "VACANT")) {
                            launchSingleTop = true
                        }
                    },
                    onCollectionsClick = {
                        selectedTab = 3
                        navController.navigate(BillListRoute) {
                            launchSingleTop = true
                        }
                    },
                    onNotificationsClick = {
                        navController.navigate(AdminNotificationsRoute)
                    }
                )
            }

            composable<AdminNotificationsRoute> {
                AdminNotificationsScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable<AdminProfileRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<AdminProfileRoute>()
                AdminProfileScreen(
                    userId = route.userId,
                    onBack = { navController.popBackStack() }
                )
            }

            composable<PropertyListRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<PropertyListRoute>()
                PropertyListScreen(
                    onPropertyClick = { navController.navigate(PropertyDetailRoute(it)) },
                    onAddProperty = { navController.navigate(AddEditPropertyRoute()) },
                    onBack = {
                        selectedTab = 0
                        navController.navigate(AdminDashboardRoute) {
                            popUpTo(AdminDashboardRoute) { inclusive = true }
                        }
                    },
                    initialStatusFilter = route.statusFilter,
                    initialTypeFilter = route.typeFilter
                )
            }

            composable<PropertyDetailRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<PropertyDetailRoute>()
                PropertyDetailScreen(
                    propertyId = route.propertyId,
                    onBack = { navController.popBackStack() },
                    onEdit = { navController.navigate(AddEditPropertyRoute(it)) },
                    onAssignTenant = { navController.navigate(AddEditRentalRoute(prefillPropertyId = it)) },
                    onManageUtilities = { navController.navigate(UtilityManagementRoute) }
                )
            }

            composable<AddEditPropertyRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<AddEditPropertyRoute>()
                val safePropertyId = if (route.propertyId == -1L) null else route.propertyId
                AddEditPropertyScreen(
                    propertyId = safePropertyId,
                    prefillType = route.prefillType,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }

            composable<CustomerListRoute> {
                CustomerListScreen(
                    onCustomerClick = { navController.navigate(CustomerDetailRoute(it)) },
                    onAddCustomer = { navController.navigate(AddEditCustomerRoute()) },
                    onBack = {
                        selectedTab = 0
                        navController.navigate(AdminDashboardRoute) {
                            popUpTo(AdminDashboardRoute) { inclusive = true }
                        }
                    }
                )
            }

            composable<CustomerDetailRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<CustomerDetailRoute>()
                CustomerDetailScreen(
                    customerId = route.customerId,
                    onBack = { navController.popBackStack() },
                    onEdit = { navController.navigate(AddEditCustomerRoute(it)) },
                    onAssignProperty = { navController.navigate(AddEditRentalRoute(prefillCustomerId = it)) }
                )
            }

            composable<AddEditCustomerRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<AddEditCustomerRoute>()
                val safeCustomerId = if (route.customerId == -1L) null else route.customerId
                AddEditCustomerScreen(
                    customerId = safeCustomerId,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }

            composable<RentalMappingListRoute> {
                RentalMappingScreen(
                    onAddMapping = { navController.navigate(AddEditRentalRoute()) },
                    onMappingClick = { navController.navigate(AddEditRentalRoute(it)) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable<AddEditRentalRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<AddEditRentalRoute>()
                val safeMappingId = if (route.mappingId == -1L) null else route.mappingId
                val safePrefillCustomerId = if (route.prefillCustomerId == -1L) null else route.prefillCustomerId
                val safePrefillPropertyId = if (route.prefillPropertyId == -1L) null else route.prefillPropertyId
                AddEditRentalScreen(
                    mappingId = safeMappingId,
                    prefillCustomerId = safePrefillCustomerId,
                    prefillPropertyId = safePrefillPropertyId,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }

            composable<UtilityManagementRoute> {
                UtilityManagementScreen(
                    onAddUtility = { navController.navigate(AddUtilityRoute) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable<AddUtilityRoute> {
                AddUtilityScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }

            composable<BillListRoute> {
                BillListScreen(
                    onBack = {
                        selectedTab = 0
                        navController.navigate(AdminDashboardRoute) {
                            popUpTo(AdminDashboardRoute) { inclusive = true }
                        }
                    },
                    onViewBill = { navController.navigate(BillDetailRoute(it)) },
                    onViewPayments = { navController.navigate(PaymentListRoute) }
                )
            }

            composable<BillDetailRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<BillDetailRoute>()
                BillDetailScreen(
                    billId = route.billId,
                    onBack = { navController.popBackStack() }
                )
            }

            composable<PaymentListRoute> {
                PaymentListScreen(
                    onNavigateToDetail = { navController.navigate(PaymentDetailRoute(it)) },
                    onAddPayment = { navController.navigate(AddPaymentRoute) },
                    onBack = {
                        selectedTab = 0
                        navController.navigate(AdminDashboardRoute) {
                            popUpTo(AdminDashboardRoute) { inclusive = true }
                        }
                    }
                )
            }
            
            composable<AddPaymentRoute> {
                AddPaymentScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }

            composable<PaymentDetailRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<PaymentDetailRoute>()
                PaymentDetailScreen(
                    paymentId = route.paymentId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable<ReportsRoute> {
                ReportsScreen(
                    onBack = {
                        selectedTab = 0
                        navController.navigate(AdminDashboardRoute) {
                            popUpTo(AdminDashboardRoute) { inclusive = true }
                        }
                    },
                    onTotalCollectionsClick = {
                        selectedTab = 3
                        navController.navigate(BillListRoute) { launchSingleTop = true }
                    },
                    onFineCollectionsClick = {
                        selectedTab = 3
                        navController.navigate(BillListRoute) { launchSingleTop = true }
                    },
                    onTotalPaymentsClick = {
                        selectedTab = 3
                        navController.navigate(PaymentListRoute) { launchSingleTop = true }
                    },
                    onActiveLeasesClick = { navController.navigate(RentalMappingListRoute) },
                    onTotalPropertiesClick = {
                        selectedTab = 1
                        navController.navigate(PropertyListRoute(statusFilter = "ALL")) { launchSingleTop = true }
                    },
                    onOccupiedClick = {
                        selectedTab = 1
                        navController.navigate(PropertyListRoute(statusFilter = "OCCUPIED")) { launchSingleTop = true }
                    },
                    onVacantClick = {
                        selectedTab = 1
                        navController.navigate(PropertyListRoute(statusFilter = "VACANT")) { launchSingleTop = true }
                    },
                    onOccupancyRateClick = {
                        selectedTab = 1
                        navController.navigate(PropertyListRoute(statusFilter = "OCCUPIED")) { launchSingleTop = true }
                    },
                    onPropertyTypeClick = { type ->
                        selectedTab = 1
                        navController.navigate(
                            PropertyListRoute(statusFilter = "ALL", typeFilter = type.name)
                        ) { launchSingleTop = true }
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
                    },
                    onProfileClick = {
                        navController.navigate(CustomerProfileRoute(loggedInUserId))
                    }
                )
            }

            composable<CustomerProfileRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<CustomerProfileRoute>()
                CustomerProfileScreen(
                    customerId = route.customerId,
                    onBack = { navController.popBackStack() }
                )
            }

            composable<CustomerUtilityRoute> {
                CustomerUtilityScreen(
                    userId = loggedInUserId.toLong(),
                    onBack = {
                        selectedTab = 0
                        navController.navigate(CustomerDashboardRoute) {
                            popUpTo(CustomerDashboardRoute) { inclusive = true }
                        }
                    },
                    onPayNow = {
                        selectedTab = 2
                        navController.navigate(CustomerPaymentRoute)
                    },
                    onViewReceipt = { navController.navigate(ReceiptRoute(it)) }
                )
            }

            composable<CustomerPaymentRoute> {
                CustomerPaymentScreen(
                    userId = loggedInUserId.toLong(),
                    onProceedToGateway = {
                        navController.navigate(PaymentGatewayRoute)
                    },
                    onBack = {
                        selectedTab = 0
                        navController.navigate(CustomerDashboardRoute) {
                            popUpTo(CustomerDashboardRoute) { inclusive = true }
                        }
                    }
                )
            }

            composable<PaymentGatewayRoute> {
                PaymentGatewayScreen(
                    onPaymentComplete = {
                        selectedTab = 1
                        navController.navigate(CustomerUtilityRoute) {
                            popUpTo(PaymentGatewayRoute) { inclusive = true }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable<PaymentHistoryRoute> {
                PaymentHistoryScreen(
                    userId = loggedInUserId.toLong(),
                    onViewReceipt = { navController.navigate(ReceiptRoute(it)) },
                    onBack = {
                        selectedTab = 0
                        navController.navigate(CustomerDashboardRoute) {
                            popUpTo(CustomerDashboardRoute) { inclusive = true }
                        }
                    }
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
