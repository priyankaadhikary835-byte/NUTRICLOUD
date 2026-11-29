package com.example.ui.screens.admin

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.FoodItemEntity
import com.example.ui.components.DynamicAppLogo
import com.example.ui.theme.NutriBlueSecondary
import com.example.ui.viewmodel.AdminViewModel
import kotlinx.coroutines.launch

enum class AdminRoute(val title: String, val icon: ImageVector) {
    DASHBOARD("Dashboard", Icons.Filled.Dashboard),
    DIET_MENU_MANAGEMENT("Diet Menu Planner", Icons.Filled.RestaurantMenu),
    BRANDING_SETTINGS("Branding & Logo", Icons.Filled.Palette),
    FOOD_MANAGEMENT("Food Management", Icons.Filled.Fastfood),
    ADD_FOOD("Add New Food", Icons.Filled.AddCircle),
    CATEGORIES("Categories", Icons.Filled.Category),
    ORDER_MANAGEMENT("Order Management", Icons.Filled.ReceiptLong),
    CUSTOMER_MANAGEMENT("Customer Management", Icons.Filled.People),
    HOSPITAL_MANAGEMENT("Hospital Management", Icons.Filled.LocalHospital),
    SALES_REPORTS("Sales Reports", Icons.Filled.Assessment),
    SETTINGS("Settings", Icons.Filled.Settings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminShell(
    viewModel: AdminViewModel,
    onLogout: () -> Unit
) {
    val adminUser by viewModel.adminUser.collectAsStateWithLifecycle()
    val foods by viewModel.allFoods.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val orders by viewModel.allOrders.collectAsStateWithLifecycle()
    val customers by viewModel.customers.collectAsStateWithLifecycle()
    val hospitals by viewModel.hospitals.collectAsStateWithLifecycle()
    val kitchenSettings by viewModel.kitchenSettings.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    var currentRoute by rememberSaveable { mutableStateOf(AdminRoute.DASHBOARD) }
    var editingFood by remember { mutableStateOf<FoodItemEntity?>(null) }
    var prefillCategory by remember { mutableStateOf<String?>(null) }
    var prefillMealSlot by remember { mutableStateOf<String?>(null) }
    var addFoodReturnRoute by remember { mutableStateOf(AdminRoute.FOOD_MANAGEMENT) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    val primaryAdminRoutes = listOf(
        AdminRoute.DASHBOARD,
        AdminRoute.DIET_MENU_MANAGEMENT,
        AdminRoute.FOOD_MANAGEMENT,
        AdminRoute.ORDER_MANAGEMENT,
        AdminRoute.BRANDING_SETTINGS
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = Color.White) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DynamicAppLogo(
                        logoUri = kitchenSettings.logoUri,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("NUTRICLOUD ADMIN", style = MaterialTheme.typography.titleLarge, color = NutriBlueSecondary, fontWeight = FontWeight.Bold)
                        Text(adminUser?.email ?: "Verified Kitchen Admin", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                HorizontalDivider()
                AdminRoute.entries.forEach { route ->
                    NavigationDrawerItem(
                        selected = currentRoute == route,
                        onClick = {
                            if (route == AdminRoute.ADD_FOOD) {
                                editingFood = null
                                prefillCategory = null
                                prefillMealSlot = null
                                addFoodReturnRoute = AdminRoute.FOOD_MANAGEMENT
                            }
                            currentRoute = route
                            scope.launch { drawerState.close() }
                        },
                        icon = { Icon(route.icon, contentDescription = null) },
                        label = { Text(route.title) }
                    )
                }
                HorizontalDivider()
                NavigationDrawerItem(
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onLogout()
                    },
                    icon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null) },
                    label = { Text("Logout") }
                )
            }
        }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWideScreen = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                DynamicAppLogo(
                                    logoUri = kitchenSettings.logoUri,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = if (currentRoute == AdminRoute.ADD_FOOD && editingFood != null) "Edit Food Item" else currentRoute.title,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        navigationIcon = {
                            if (currentRoute != AdminRoute.DASHBOARD) {
                                IconButton(onClick = { currentRoute = AdminRoute.DASHBOARD }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Dashboard")
                                }
                            } else {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("admin_drawer_button")
                                ) {
                                    Icon(Icons.Filled.Menu, contentDescription = "Open Admin Menu")
                                }
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = {
                                    editingFood = null
                                    prefillCategory = null
                                    prefillMealSlot = null
                                    addFoodReturnRoute = AdminRoute.FOOD_MANAGEMENT
                                    currentRoute = AdminRoute.ADD_FOOD
                                },
                                modifier = Modifier.testTag("admin_topbar_add_food")
                            ) {
                                Icon(Icons.Filled.AddCircle, contentDescription = "Add New Food")
                            }
                            IconButton(
                                onClick = { currentRoute = AdminRoute.SETTINGS },
                                modifier = Modifier.testTag("admin_topbar_settings")
                            ) {
                                Icon(Icons.Filled.Settings, contentDescription = "Settings")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                    )
                },
                bottomBar = {
                    if (!isWideScreen) {
                        NavigationBar(containerColor = Color.White) {
                            primaryAdminRoutes.forEach { route ->
                                NavigationBarItem(
                                    selected = currentRoute == route,
                                    onClick = { currentRoute = route },
                                    icon = { Icon(route.icon, contentDescription = route.title) },
                                    label = {
                                        val short = when (route) {
                                            AdminRoute.DASHBOARD -> "Home"
                                            AdminRoute.DIET_MENU_MANAGEMENT -> "Diets"
                                            AdminRoute.FOOD_MANAGEMENT -> "Foods"
                                            AdminRoute.ORDER_MANAGEMENT -> "Orders"
                                            AdminRoute.BRANDING_SETTINGS -> "Logo"
                                            else -> route.title
                                        }
                                        Text(short, maxLines = 1)
                                    }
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
                    if (isWideScreen) {
                        NavigationRail(containerColor = Color.White, modifier = Modifier.fillMaxHeight()) {
                            primaryAdminRoutes.forEach { route ->
                                NavigationRailItem(
                                    selected = currentRoute == route,
                                    onClick = { currentRoute = route },
                                    icon = { Icon(route.icon, contentDescription = route.title) },
                                    label = { Text(route.title) }
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        when (currentRoute) {
                            AdminRoute.DASHBOARD -> AdminDashboardScreen(
                                adminUser = adminUser,
                                foods = foods,
                                categories = categories,
                                orders = orders,
                                customers = customers,
                                hospitals = hospitals,
                                kitchenSettings = kitchenSettings,
                                onNavigate = { route ->
                                    if (route == AdminRoute.ADD_FOOD) {
                                        editingFood = null
                                        prefillCategory = null
                                        prefillMealSlot = null
                                        addFoodReturnRoute = AdminRoute.FOOD_MANAGEMENT
                                    }
                                    currentRoute = route
                                },
                                onLogout = onLogout
                            )
                            AdminRoute.DIET_MENU_MANAGEMENT -> AdminDietMenuManagementScreen(
                                categories = categories,
                                foods = foods,
                                onAddMealForSlot = { catName, slot ->
                                    editingFood = null
                                    prefillCategory = catName
                                    prefillMealSlot = slot
                                    addFoodReturnRoute = AdminRoute.DIET_MENU_MANAGEMENT
                                    currentRoute = AdminRoute.ADD_FOOD
                                },
                                onEditFood = { food ->
                                    editingFood = food
                                    prefillCategory = null
                                    prefillMealSlot = null
                                    addFoodReturnRoute = AdminRoute.DIET_MENU_MANAGEMENT
                                    currentRoute = AdminRoute.ADD_FOOD
                                },
                                onToggleAvailability = viewModel::toggleFoodAvailability,
                                onDeleteFood = viewModel::deleteFoodItem,
                                onOpenCategories = { currentRoute = AdminRoute.CATEGORIES },
                                onBack = { currentRoute = AdminRoute.DASHBOARD }
                            )
                            AdminRoute.BRANDING_SETTINGS -> AdminBrandingSettingsScreen(
                                settings = kitchenSettings,
                                onPersistPickedLogo = viewModel::persistPickedLogo,
                                onSaveLogoGlobally = viewModel::updateAppLogo,
                                onResetDefaultLogo = viewModel::resetAppLogo,
                                onBack = { currentRoute = AdminRoute.DASHBOARD }
                            )
                            AdminRoute.FOOD_MANAGEMENT -> AdminFoodManagementScreen(
                                foods = foods,
                                onAddNewFood = {
                                    editingFood = null
                                    prefillCategory = null
                                    prefillMealSlot = null
                                    addFoodReturnRoute = AdminRoute.FOOD_MANAGEMENT
                                    currentRoute = AdminRoute.ADD_FOOD
                                },
                                onEditFood = { food ->
                                    editingFood = food
                                    prefillCategory = null
                                    prefillMealSlot = null
                                    addFoodReturnRoute = AdminRoute.FOOD_MANAGEMENT
                                    currentRoute = AdminRoute.ADD_FOOD
                                },
                                onToggleAvailability = viewModel::toggleFoodAvailability,
                                onDeleteFood = viewModel::deleteFoodItem,
                                onBack = { currentRoute = AdminRoute.DASHBOARD }
                            )
                            AdminRoute.ADD_FOOD -> AdminAddEditFoodScreen(
                                existingFood = editingFood,
                                categories = categories,
                                initialCategory = prefillCategory,
                                initialMealSlot = prefillMealSlot,
                                onPersistPickedImage = viewModel::persistPickedImage,
                                onSaveFood = { food ->
                                    viewModel.saveFoodItem(food) {
                                        editingFood = null
                                        prefillCategory = null
                                        prefillMealSlot = null
                                        currentRoute = addFoodReturnRoute
                                    }
                                },
                                onCancel = {
                                    editingFood = null
                                    prefillCategory = null
                                    prefillMealSlot = null
                                    currentRoute = addFoodReturnRoute
                                }
                            )
                            AdminRoute.CATEGORIES -> AdminCategoriesScreen(
                                categories = categories,
                                onSaveCategory = viewModel::saveCategory,
                                onDeleteCategory = viewModel::deleteCategory,
                                onBack = { currentRoute = AdminRoute.DASHBOARD }
                            )
                            AdminRoute.ORDER_MANAGEMENT -> AdminOrderManagementScreen(
                                orders = orders,
                                onUpdateOrderStatus = viewModel::updateOrderStatus,
                                onBack = { currentRoute = AdminRoute.DASHBOARD }
                            )
                            AdminRoute.CUSTOMER_MANAGEMENT -> AdminCustomerManagementScreen(
                                customers = customers,
                                orders = orders,
                                onBack = { currentRoute = AdminRoute.DASHBOARD }
                            )
                            AdminRoute.HOSPITAL_MANAGEMENT -> AdminHospitalManagementScreen(
                                hospitals = hospitals,
                                orders = orders,
                                onToggleVerification = viewModel::toggleHospitalVerification,
                                onBack = { currentRoute = AdminRoute.DASHBOARD }
                            )
                            AdminRoute.SALES_REPORTS -> AdminSalesReportsScreen(
                                orders = orders,
                                onBack = { currentRoute = AdminRoute.DASHBOARD }
                            )
                            AdminRoute.SETTINGS -> AdminSettingsScreen(
                                settings = kitchenSettings,
                                onSaveSettings = viewModel::saveKitchenSettings,
                                onLogout = onLogout,
                                onBack = { currentRoute = AdminRoute.DASHBOARD }
                            )
                        }
                    }
                }
            }
        }
    }
}
