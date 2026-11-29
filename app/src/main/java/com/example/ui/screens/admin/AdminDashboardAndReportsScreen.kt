package com.example.ui.screens.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CategoryEntity
import com.example.data.model.FoodItemEntity
import com.example.data.model.HospitalAccountEntity
import com.example.data.model.KitchenSettingsEntity
import com.example.data.model.OrderEntity
import com.example.data.model.OrderStatus
import com.example.data.model.UserEntity
import com.example.ui.components.DynamicAppLogo
import com.example.ui.components.OrderStatusChip
import com.example.ui.components.formatInr
import com.example.ui.theme.NutriBlueContainer
import com.example.ui.theme.NutriBlueSecondary
import com.example.ui.theme.NutriError
import com.example.ui.theme.NutriGreenContainer
import com.example.ui.theme.NutriGreenPrimary
import com.example.ui.theme.NutriOnBlueContainer
import com.example.ui.theme.NutriOnGreenContainer
import com.example.ui.theme.NutriWarningContainer

@Composable
fun AdminDashboardScreen(
    adminUser: UserEntity?,
    foods: List<FoodItemEntity>,
    categories: List<CategoryEntity>,
    orders: List<OrderEntity>,
    customers: List<UserEntity>,
    hospitals: List<HospitalAccountEntity>,
    kitchenSettings: KitchenSettingsEntity,
    onNavigate: (AdminRoute) -> Unit,
    onLogout: () -> Unit
) {
    val activeOrders = orders.count { it.status != OrderStatus.DELIVERED.label && it.status != OrderStatus.CANCELLED.label }
    val totalRevenue = orders.filter { it.status != OrderStatus.CANCELLED.label }.sumOf { it.totalInr }
    val availableFoods = foods.count { it.isAvailable }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                color = NutriBlueContainer,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.size(56.dp)
                    ) {
                        DynamicAppLogo(
                            logoUri = kitchenSettings.logoUri,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(6.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("NUTRICLOUD Admin Control Center", style = MaterialTheme.typography.labelMedium, color = NutriBlueSecondary, fontWeight = FontWeight.Bold)
                        Text("Welcome, ${adminUser?.name ?: "Kitchen Admin"}", style = MaterialTheme.typography.headlineSmall, color = NutriOnBlueContainer, fontWeight = FontWeight.Bold)
                        Text("Changes to diet menus, logo branding, prices & orders update the Customer App immediately.", style = MaterialTheme.typography.bodySmall, color = NutriOnBlueContainer.copy(alpha = 0.85f))
                    }
                }
            }
        }

        // 2x2 KPI Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    KpiCard(
                        title = "Total Revenue",
                        value = formatInr(totalRevenue),
                        subtitle = "${orders.count { it.status != OrderStatus.CANCELLED.label }} valid orders",
                        icon = Icons.Filled.CurrencyRupee,
                        containerColor = NutriGreenContainer,
                        contentColor = NutriOnGreenContainer,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = "Active Orders",
                        value = "$activeOrders",
                        subtitle = "${orders.count { it.status == OrderStatus.NEW.label }} new awaiting",
                        icon = Icons.Filled.ReceiptLong,
                        containerColor = NutriWarningContainer,
                        contentColor = Color(0xFF92400E),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    KpiCard(
                        title = "Menu Dishes",
                        value = "$availableFoods / ${foods.size}",
                        subtitle = "${categories.size} diet categories",
                        icon = Icons.Filled.Fastfood,
                        containerColor = Color.White,
                        contentColor = NutriGreenPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = "Accounts",
                        value = "${customers.size} Patients",
                        subtitle = "${hospitals.size} partner hospitals",
                        icon = Icons.Filled.People,
                        containerColor = Color.White,
                        contentColor = NutriBlueSecondary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            Text("Admin Quick Modules", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    AdminTile("Diet Menu Planner", Icons.Filled.RestaurantMenu, NutriGreenPrimary, Modifier.weight(1f).testTag("admin_tile_diet_menu")) {
                        onNavigate(AdminRoute.DIET_MENU_MANAGEMENT)
                    }
                    AdminTile("Branding & Logo", Icons.Filled.Palette, NutriBlueSecondary, Modifier.weight(1f).testTag("admin_tile_branding")) {
                        onNavigate(AdminRoute.BRANDING_SETTINGS)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    AdminTile("Add New Food", Icons.Filled.AddCircle, NutriGreenPrimary, Modifier.weight(1f).testTag("admin_tile_add_food")) {
                        onNavigate(AdminRoute.ADD_FOOD)
                    }
                    AdminTile("Food Management", Icons.Filled.Fastfood, NutriBlueSecondary, Modifier.weight(1f).testTag("admin_tile_food_mgmt")) {
                        onNavigate(AdminRoute.FOOD_MANAGEMENT)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    AdminTile("Categories", Icons.Filled.Category, NutriGreenPrimary, Modifier.weight(1f).testTag("admin_tile_categories")) {
                        onNavigate(AdminRoute.CATEGORIES)
                    }
                    AdminTile("Order Management", Icons.Filled.ReceiptLong, NutriBlueSecondary, Modifier.weight(1f).testTag("admin_tile_orders")) {
                        onNavigate(AdminRoute.ORDER_MANAGEMENT)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    AdminTile("Customers", Icons.Filled.People, NutriGreenPrimary, Modifier.weight(1f).testTag("admin_tile_customers")) {
                        onNavigate(AdminRoute.CUSTOMER_MANAGEMENT)
                    }
                    AdminTile("Hospitals", Icons.Filled.LocalHospital, NutriBlueSecondary, Modifier.weight(1f).testTag("admin_tile_hospitals")) {
                        onNavigate(AdminRoute.HOSPITAL_MANAGEMENT)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    AdminTile("Sales Reports", Icons.Filled.Assessment, NutriGreenPrimary, Modifier.weight(1f).testTag("admin_tile_reports")) {
                        onNavigate(AdminRoute.SALES_REPORTS)
                    }
                    AdminTile("Settings & Offers", Icons.Filled.Settings, NutriBlueSecondary, Modifier.weight(1f).testTag("admin_tile_settings")) {
                        onNavigate(AdminRoute.SETTINGS)
                    }
                }
                OutlinedCard(
                    onClick = onLogout,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("admin_dashboard_logout_button")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = NutriError)
                        Spacer(Modifier.width(8.dp))
                        Text("Logout from Admin Dashboard", color = NutriError, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        if (orders.isNotEmpty()) {
            item {
                Text("Recent Incoming Orders", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            items(orders.take(3).size) { idx ->
                val order = orders[idx]
                Card(
                    onClick = { onNavigate(AdminRoute.ORDER_MANAGEMENT) },
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${order.orderCode} • ${order.customerName}", fontWeight = FontWeight.Bold)
                            Text("${order.itemsSummary}", maxLines = 1, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(formatInr(order.totalInr), fontWeight = FontWeight.Bold, color = NutriGreenPrimary)
                            Spacer(Modifier.height(4.dp))
                            OrderStatusChip(order.status)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(22.dp))
            Text(title, style = MaterialTheme.typography.labelMedium, color = contentColor.copy(alpha = 0.85f))
            Text(value, style = MaterialTheme.typography.titleLarge, color = contentColor, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = contentColor.copy(alpha = 0.75f))
        }
    }
}

@Composable
private fun AdminTile(
    label: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun AdminSalesReportsScreen(
    orders: List<OrderEntity>,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val validOrders = orders.filter { it.status != OrderStatus.CANCELLED.label }
    val totalGross = validOrders.sumOf { it.subtotalInr }
    val totalDiscounts = validOrders.sumOf { it.discountInr }
    val totalDelivery = validOrders.sumOf { it.deliveryChargeInr }
    val totalNet = validOrders.sumOf { it.totalInr }
    val patientRevenue = validOrders.filter { it.orderType != "HOSPITAL_BULK" }.sumOf { it.totalInr }
    val hospitalRevenue = validOrders.filter { it.orderType == "HOSPITAL_BULK" }.sumOf { it.totalInr }
    val paymentGroups = validOrders.groupBy { it.paymentMethod }
    val statusGroups = orders.groupBy { it.status }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Sales & Revenue Reports (INR ₹)", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Revenue Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    ReportRow("Valid Orders Count", "${validOrders.size}")
                    ReportRow("Gross Meal Sales", formatInr(totalGross))
                    ReportRow("Delivery Charges Collected", formatInr(totalDelivery))
                    ReportRow("Promotional Discounts", "-${formatInr(totalDiscounts)}")
                    HorizontalDivider()
                    ReportRow("Net Revenue", formatInr(totalNet), highlight = true)
                    ReportRow("Patient / Individual Orders", formatInr(patientRevenue))
                    ReportRow("Hospital Bulk Orders", formatInr(hospitalRevenue))
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Payment Method Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (paymentGroups.isEmpty()) {
                        Text("No completed or active orders yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        paymentGroups.forEach { (method, list) ->
                            ReportRow("$method (${list.size})", formatInr(list.sumOf { it.totalInr }))
                        }
                    }
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Order Status Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OrderStatus.entries.forEach { st ->
                        val count = statusGroups[st.label]?.size ?: 0
                        ReportRow(st.label, "$count orders")
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportRow(label: String, value: String, highlight: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = if (highlight) NutriGreenPrimary else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = if (highlight) NutriGreenPrimary else MaterialTheme.colorScheme.onSurface)
    }
}
