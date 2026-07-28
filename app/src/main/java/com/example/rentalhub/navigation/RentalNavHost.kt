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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.rentalhub.domain.model.PaymentMethod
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
import com.example.rentalhub.ui.auth.SessionViewModel
import com.example.rentalhub.ui.auth.SplashDestination
import com.example.rentalhub.ui.auth.SplashScreen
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
    navController: NavHostController = rememberNavController(),
    sessionViewModel: SessionViewModel = hiltViewModel()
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

    fun enterApp(userId: Long, admin: Boolean) {
        loggedInUserId = userId
        isAdmin = admin
        selectedTab = 0
    }

    /**
     * Leaves a destination the current role may not view. Falls back to the login
     * screen when there is nothing signed in to return to.
     */
    fun exitGuardedRoute() {
        val home = when (isAdmin) {
            true -> AdminDashboardRoute
            false -> CustomerDashboardRoute
            null -> LoginRoute
        }
        selectedTab = 0
        navController.navigate(home) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    /** Clears the stored session and rewinds the whole back stack to the login screen. */
    fun logout() {
        sessionViewModel.logout()
        isAdmin = null
        loggedInUserId = 0L
        selectedTab = 0
        navController.navigate(LoginRoute) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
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
            startDestination = SplashRoute,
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
            composable<SplashRoute> {
                SplashScreen(
                    onNavigate = { destination ->
                        when (destination) {
                            is SplashDestination.Login -> navController.navigate(LoginRoute) {
                                popUpTo(SplashRoute) { inclusive = true }
                            }
                            is SplashDestination.Admin -> {
                                enterApp(destination.userId, admin = true)
                                navController.navigate(AdminDashboardRoute) {
                                    popUpTo(SplashRoute) { inclusive = true }
                                }
                            }
                            is SplashDestination.Customer -> {
                                enterApp(destination.customerId, admin = false)
                                navController.navigate(CustomerDashboardRoute) {
                                    popUpTo(SplashRoute) { inclusive = true }
                                }
                            }
                        }
                    }
                )
            }

            composable<LoginRoute> {
                LoginScreen(
                    onLoginSuccess = { userId, role ->
                        val admin = role == "ADMIN"
                        enterApp(userId, admin)
                        navController.navigate(
                            if (admin) AdminDashboardRoute else CustomerDashboardRoute
                        ) {
                            popUpTo(LoginRoute) { inclusive = true }
                        }
                    }
                )
            }

            // ===== ADMIN SCREENS =====
            roleGuarded<AdminDashboardRoute>({ isAdmin == true }, ::exitGuardedRoute) {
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

            roleGuarded<AdminNotificationsRoute>({ isAdmin == true }, ::exitGuardedRoute) {
                AdminNotificationsScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            roleGuarded<AdminProfileRoute>({ isAdmin == true }, ::exitGuardedRoute) { backStackEntry ->
                val route = backStackEntry.toRoute<AdminProfileRoute>()
                AdminProfileScreen(
                    userId = route.userId,
                    onBack = { navController.popBackStack() },
                    onLogout = ::logout
                )
            }

            roleGuarded<PropertyListRoute>({ isAdmin == true }, ::exitGuardedRoute) { backStackEntry ->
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

            roleGuarded<PropertyDetailRoute>({ isAdmin == true }, ::exitGuardedRoute) { backStackEntry ->
                val route = backStackEntry.toRoute<PropertyDetailRoute>()
                PropertyDetailScreen(
                    propertyId = route.propertyId,
                    onBack = { navController.popBackStack() },
                    onEdit = { navController.navigate(AddEditPropertyRoute(it)) },
                    onAssignTenant = { navController.navigate(AddEditRentalRoute(prefillPropertyId = it)) },
                    onManageUtilities = { navController.navigate(UtilityManagementRoute) }
                )
            }

            roleGuarded<AddEditPropertyRoute>({ isAdmin == true }, ::exitGuardedRoute) { backStackEntry ->
                val route = backStackEntry.toRoute<AddEditPropertyRoute>()
                val safePropertyId = if (route.propertyId == -1L) null else route.propertyId
                AddEditPropertyScreen(
                    propertyId = safePropertyId,
                    prefillType = route.prefillType,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }

            roleGuarded<CustomerListRoute>({ isAdmin == true }, ::exitGuardedRoute) {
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

            roleGuarded<CustomerDetailRoute>({ isAdmin == true }, ::exitGuardedRoute) { backStackEntry ->
                val route = backStackEntry.toRoute<CustomerDetailRoute>()
                CustomerDetailScreen(
                    customerId = route.customerId,
                    onBack = { navController.popBackStack() },
                    onEdit = { navController.navigate(AddEditCustomerRoute(it)) },
                    onAssignProperty = { navController.navigate(AddEditRentalRoute(prefillCustomerId = it)) }
                )
            }

            roleGuarded<AddEditCustomerRoute>({ isAdmin == true }, ::exitGuardedRoute) { backStackEntry ->
                val route = backStackEntry.toRoute<AddEditCustomerRoute>()
                val safeCustomerId = if (route.customerId == -1L) null else route.customerId
                AddEditCustomerScreen(
                    customerId = safeCustomerId,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }

            roleGuarded<RentalMappingListRoute>({ isAdmin == true }, ::exitGuardedRoute) {
                RentalMappingScreen(
                    onAddMapping = { navController.navigate(AddEditRentalRoute()) },
                    onMappingClick = { navController.navigate(AddEditRentalRoute(it)) },
                    onBack = { navController.popBackStack() }
                )
            }

            roleGuarded<AddEditRentalRoute>({ isAdmin == true }, ::exitGuardedRoute) { backStackEntry ->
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

            roleGuarded<UtilityManagementRoute>({ isAdmin == true }, ::exitGuardedRoute) {
                UtilityManagementScreen(
                    onAddUtility = { navController.navigate(AddUtilityRoute) },
                    onBack = { navController.popBackStack() }
                )
            }

            roleGuarded<AddUtilityRoute>({ isAdmin == true }, ::exitGuardedRoute) {
                AddUtilityScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }

            roleGuarded<BillListRoute>({ isAdmin == true }, ::exitGuardedRoute) {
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

            roleGuarded<BillDetailRoute>({ isAdmin == true }, ::exitGuardedRoute) { backStackEntry ->
                val route = backStackEntry.toRoute<BillDetailRoute>()
                BillDetailScreen(
                    billId = route.billId,
                    onBack = { navController.popBackStack() }
                )
            }

            roleGuarded<PaymentListRoute>({ isAdmin == true }, ::exitGuardedRoute) {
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
            
            roleGuarded<AddPaymentRoute>({ isAdmin == true }, ::exitGuardedRoute) {
                AddPaymentScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }

            roleGuarded<PaymentDetailRoute>({ isAdmin == true }, ::exitGuardedRoute) { backStackEntry ->
                val route = backStackEntry.toRoute<PaymentDetailRoute>()
                PaymentDetailScreen(
                    paymentId = route.paymentId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            roleGuarded<ReportsRoute>({ isAdmin == true }, ::exitGuardedRoute) {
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
            roleGuarded<CustomerDashboardRoute>({ isAdmin == false }, ::exitGuardedRoute) {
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
                    onViewHistory = {
                        selectedTab = 3
                        navController.navigate(PaymentHistoryRoute)
                    },
                    onProfileClick = {
                        navController.navigate(CustomerProfileRoute(loggedInUserId))
                    }
                )
            }

            roleGuarded<CustomerProfileRoute>({ isAdmin == false }, ::exitGuardedRoute) { backStackEntry ->
                val route = backStackEntry.toRoute<CustomerProfileRoute>()
                CustomerProfileScreen(
                    customerId = route.customerId,
                    onBack = { navController.popBackStack() },
                    onLogout = ::logout
                )
            }

            roleGuarded<CustomerUtilityRoute>({ isAdmin == false }, ::exitGuardedRoute) {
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

            roleGuarded<CustomerPaymentRoute>({ isAdmin == false }, ::exitGuardedRoute) {
                CustomerPaymentScreen(
                    userId = loggedInUserId,
                    onProceedToGateway = { method ->
                        navController.navigate(PaymentGatewayRoute(method.name))
                    },
                    onBack = {
                        selectedTab = 0
                        navController.navigate(CustomerDashboardRoute) {
                            popUpTo(CustomerDashboardRoute) { inclusive = true }
                        }
                    }
                )
            }

            roleGuarded<PaymentGatewayRoute>({ isAdmin == false }, ::exitGuardedRoute) { backStackEntry ->
                val route = backStackEntry.toRoute<PaymentGatewayRoute>()
                PaymentGatewayScreen(
                    userId = loggedInUserId,
                    method = PaymentMethod.fromString(route.method),
                    onPaymentComplete = {
                        selectedTab = 1
                        navController.navigate(CustomerUtilityRoute) {
                            popUpTo(CustomerDashboardRoute)
                            launchSingleTop = true
                        }
                    },
                    onViewReceipt = { paymentId ->
                        navController.navigate(ReceiptRoute(paymentId))
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            roleGuarded<PaymentHistoryRoute>({ isAdmin == false }, ::exitGuardedRoute) {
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

            roleGuarded<ReceiptRoute>({ isAdmin == false }, ::exitGuardedRoute) { backStackEntry ->
                val route = backStackEntry.toRoute<ReceiptRoute>()
                ReceiptScreen(
                    paymentId = route.paymentId,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
