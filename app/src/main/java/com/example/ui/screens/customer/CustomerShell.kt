package com.example.ui.screens.customer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.FoodItemEntity
import com.example.ui.components.DynamicAppLogo
import com.example.ui.theme.NutriBlueSecondary
import com.example.ui.theme.NutriGreenPrimary
import com.example.ui.viewmodel.CustomerViewModel

enum class CustomerRoute(val title: String) {
    HOME("NUTRICLOUD"),
    CATEGORIES("Diet Categories"),
    DIET_PLANNER("Diet Meal Planner"),
    MENU("Food Menu"),
    CART("My Cart"),
    ORDERS("My Orders"),
    HOSPITAL("Hospital Services"),
    PROFILE("My Profile"),
    CONTACT("Contact Us")
}

private data class CustomerNavTab(
    val route: CustomerRoute,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val primaryTabs = listOf(
    CustomerNavTab(CustomerRoute.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    CustomerNavTab(CustomerRoute.MENU, "Menu", Icons.Filled.RestaurantMenu, Icons.Outlined.RestaurantMenu),
    CustomerNavTab(CustomerRoute.HOSPITAL, "Hospital", Icons.Filled.LocalHospital, Icons.Outlined.LocalHospital),
    CustomerNavTab(CustomerRoute.ORDERS, "Orders", Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong),
    CustomerNavTab(CustomerRoute.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerShell(
    viewModel: CustomerViewModel,
    onLogout: () -> Unit
) {
    val user by viewModel.user.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val allAvailableFoods by viewModel.allAvailableFoods.collectAsStateWithLifecycle()
    val filteredFoods by viewModel.filteredFoods.collectAsStateWithLifecycle()
    val filterState by viewModel.filterState.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val hospitalOrders by viewModel.hospitalOrders.collectAsStateWithLifecycle()
    val hospitals by viewModel.hospitals.collectAsStateWithLifecycle()
    val kitchenSettings by viewModel.kitchenSettings.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()
    val lastPlacedOrder by viewModel.lastPlacedOrder.collectAsStateWithLifecycle()

    var currentRoute by rememberSaveable { mutableStateOf(CustomerRoute.HOME) }
    var selectedPlannerCategory by rememberSaveable { mutableStateOf("Type 1 Diabetes") }
    var selectedFoodForSheet by remember { mutableStateOf<FoodItemEntity?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    val cartCount = cartItems.sumOf { it.cartItem.quantity }
    val isSecondaryScreen = currentRoute in setOf(
        CustomerRoute.CATEGORIES,
        CustomerRoute.DIET_PLANNER,
        CustomerRoute.CART,
        CustomerRoute.CONTACT
    )

    selectedFoodForSheet?.let { food ->
        val qtyInCart = cartItems.firstOrNull { it.food.id == food.id }?.cartItem?.quantity ?: 0
        FoodDetailBottomSheet(
            food = food,
            quantityInCart = qtyInCart,
            onDismiss = { selectedFoodForSheet = null },
            onAddToCart = { delta -> viewModel.addToCart(food.id, delta) }
        )
    }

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
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = currentRoute.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (currentRoute == CustomerRoute.HOME) NutriGreenPrimary else MaterialTheme.colorScheme.onSurface
                                )
                                if (currentRoute == CustomerRoute.HOME) {
                                    Text(
                                        text = "HEALTHY FOOD • SMART NUTRITION",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NutriBlueSecondary
                                    )
                                }
                            }
                        }
                    },
                    navigationIcon = {
                        if (isSecondaryScreen) {
                            IconButton(onClick = { currentRoute = CustomerRoute.HOME }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { currentRoute = CustomerRoute.CATEGORIES },
                            modifier = Modifier.testTag("topbar_categories_button")
                        ) {
                            Icon(Icons.Filled.Category, contentDescription = "Diet Categories")
                        }
                        IconButton(
                            onClick = { currentRoute = CustomerRoute.CONTACT },
                            modifier = Modifier.testTag("topbar_contact_button")
                        ) {
                            Icon(Icons.Filled.SupportAgent, contentDescription = "Contact Us")
                        }
                        IconButton(
                            onClick = { currentRoute = CustomerRoute.CART },
                            modifier = Modifier.testTag("topbar_cart_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (cartCount > 0) {
                                        Badge(containerColor = NutriGreenPrimary) { Text("$cartCount") }
                                    }
                                }
                            ) {
                                Icon(Icons.Filled.ShoppingCart, contentDescription = "My Cart")
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                )
            },
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar(containerColor = Color.White) {
                        primaryTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentRoute = tab.route },
                                icon = {
                                    Icon(
                                        if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_customer_${tab.route.name.lowercase()}")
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
                    NavigationRail(
                        containerColor = Color.White,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        primaryTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentRoute = tab.route },
                                icon = {
                                    Icon(
                                        if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (currentRoute) {
                        CustomerRoute.HOME -> CustomerHomeScreen(
                            user = user,
                            categories = categories,
                            foods = allAvailableFoods,
                            recentOrders = orders,
                            kitchenSettings = kitchenSettings,
                            onSelectCategory = { catName ->
                                selectedPlannerCategory = catName
                                currentRoute = CustomerRoute.DIET_PLANNER
                            },
                            onOpenDietPlanner = {
                                selectedPlannerCategory = user?.dietPreference?.ifBlank { null }
                                    ?: categories.firstOrNull()?.name
                                    ?: "Type 1 Diabetes"
                                currentRoute = CustomerRoute.DIET_PLANNER
                            },
                            onOpenAllCategories = { currentRoute = CustomerRoute.CATEGORIES },
                            onOpenMenu = { currentRoute = CustomerRoute.MENU },
                            onOpenHospitalServices = { currentRoute = CustomerRoute.HOSPITAL },
                            onOpenOrders = { currentRoute = CustomerRoute.ORDERS },
                            onOpenContactUs = { currentRoute = CustomerRoute.CONTACT },
                            onAddToCart = { foodId -> viewModel.addToCart(foodId, 1) },
                            onFoodClick = { food -> selectedFoodForSheet = food }
                        )
                        CustomerRoute.CATEGORIES -> CustomerCategoriesScreen(
                            categories = categories,
                            onSelectCategory = { catName ->
                                selectedPlannerCategory = catName
                                currentRoute = CustomerRoute.DIET_PLANNER
                            },
                            onBack = { currentRoute = CustomerRoute.HOME }
                        )
                        CustomerRoute.DIET_PLANNER -> DietCategoryPlannerScreen(
                            categories = categories,
                            foods = allAvailableFoods,
                            cartItems = cartItems,
                            selectedCategoryName = selectedPlannerCategory,
                            onSelectCategory = { catName -> selectedPlannerCategory = catName },
                            onAddSingleMealToCart = viewModel::addToCart,
                            onOrderCompletePackage = viewModel::addDailyPackageToCart,
                            onOpenCart = { currentRoute = CustomerRoute.CART },
                            onFoodClick = { food -> selectedFoodForSheet = food },
                            onBack = { currentRoute = CustomerRoute.HOME }
                        )
                        CustomerRoute.MENU -> CustomerMenuScreen(
                            foods = filteredFoods,
                            categories = categories,
                            cartItems = cartItems,
                            filterState = filterState,
                            onSearchChange = viewModel::setSearchQuery,
                            onSelectCategory = viewModel::setSelectedCategory,
                            onToggleVegOnly = viewModel::setVegOnly,
                            onSelectMealSlot = viewModel::setMealSlot,
                            onAddToCart = viewModel::addToCart,
                            onFoodClick = { food -> selectedFoodForSheet = food }
                        )
                        CustomerRoute.CART -> CustomerCartAndCheckoutScreen(
                            user = user,
                            cartItems = cartItems,
                            kitchenSettings = kitchenSettings,
                            lastPlacedOrder = lastPlacedOrder,
                            onUpdateQty = viewModel::addToCart,
                            onRemoveItem = viewModel::removeFromCart,
                            onPlaceOrder = viewModel::placePatientOrder,
                            onDismissConfirmation = viewModel::clearLastPlacedOrder,
                            onGoToOrders = { currentRoute = CustomerRoute.ORDERS },
                            onBrowseMenu = { currentRoute = CustomerRoute.MENU },
                            onBack = { currentRoute = CustomerRoute.HOME }
                        )
                        CustomerRoute.ORDERS -> CustomerOrdersScreen(
                            orders = orders,
                            onBrowseMenu = { currentRoute = CustomerRoute.MENU }
                        )
                        CustomerRoute.HOSPITAL -> HospitalServicesScreen(
                            hospitals = hospitals,
                            hospitalOrders = hospitalOrders,
                            categories = categories,
                            foods = allAvailableFoods,
                            onRegisterHospital = viewModel::registerHospital,
                            onPlaceBulkOrder = viewModel::placeHospitalBulkOrder
                        )
                        CustomerRoute.PROFILE -> CustomerProfileScreen(
                            user = user,
                            categories = categories,
                            onSaveProfile = viewModel::updateProfile,
                            onOpenContactUs = { currentRoute = CustomerRoute.CONTACT },
                            onLogout = onLogout
                        )
                        CustomerRoute.CONTACT -> ContactUsScreen(
                            kitchenSettings = kitchenSettings,
                            onBack = { currentRoute = CustomerRoute.HOME }
                        )
                    }
                }
            }
        }
    }
}
