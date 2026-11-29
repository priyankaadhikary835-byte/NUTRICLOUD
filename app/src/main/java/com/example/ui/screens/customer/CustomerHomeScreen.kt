package com.example.ui.screens.customer

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CategoryEntity
import com.example.data.model.FoodItemEntity
import com.example.data.model.KitchenSettingsEntity
import com.example.data.model.OrderEntity
import com.example.data.model.UserEntity
import com.example.ui.components.FoodImage
import com.example.ui.components.OrderStatusChip
import com.example.ui.components.VegMark
import com.example.ui.components.formatInr
import com.example.ui.theme.NutriBlueContainer
import com.example.ui.theme.NutriBlueSecondary
import com.example.ui.theme.NutriGreenContainer
import com.example.ui.theme.NutriGreenPrimary
import com.example.ui.theme.NutriOnBlueContainer
import com.example.ui.theme.NutriOnGreenContainer
import com.example.ui.theme.NutriSurfaceBlueTint

@Composable
fun CustomerHomeScreen(
    user: UserEntity?,
    categories: List<CategoryEntity>,
    foods: List<FoodItemEntity>,
    recentOrders: List<OrderEntity>,
    kitchenSettings: KitchenSettingsEntity,
    onSelectCategory: (String) -> Unit,
    onOpenDietPlanner: () -> Unit,
    onOpenAllCategories: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenHospitalServices: () -> Unit,
    onOpenOrders: () -> Unit,
    onOpenContactUs: () -> Unit,
    onAddToCart: (Long) -> Unit,
    onFoodClick: (FoodItemEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Welcome Header & Active Offer Banner
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Namaste, ${user?.name?.split(" ")?.firstOrNull() ?: "Guest"}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (user?.hospitalName?.isNotBlank() == true)
                                "${user.hospitalName} • Ward ${user.ward.ifBlank { "-" }}, Bed ${user.bedNumber.ifBlank { "-" }}"
                            else
                                "Clinical & Therapeutic Meals • Ready in 35 mins",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        color = NutriGreenContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "FSSAI Verified",
                            style = MaterialTheme.typography.labelSmall,
                            color = NutriOnGreenContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                // Hero Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(onClick = onOpenMenu)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_kitchen_1795827699757),
                        contentDescription = "NUTRICLOUD Hospital Kitchen Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xD9052E16), Color(0x660C4A6E), Color.Transparent)
                                )
                            )
                            .padding(18.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(0.75f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "HEALTHY FOOD • SMART NUTRITION",
                                style = MaterialTheme.typography.labelSmall,
                                color = NutriGreenContainer
                            )
                            Text(
                                text = "Doctor-Guided Indian Meals for Faster Recovery",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = onOpenDietPlanner,
                                    colors = ButtonDefaults.buttonColors(containerColor = NutriGreenPrimary),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("home_open_diet_planner_button")
                                ) {
                                    Text("Diet Plans", style = MaterialTheme.typography.labelMedium)
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                                FilledTonalButton(
                                    onClick = onOpenMenu,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("home_explore_menu_button")
                                ) {
                                    Text("Full Menu", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }

                // Active Offer Strip
                if (kitchenSettings.activeOfferCode.isNotBlank() && kitchenSettings.activeOfferDiscountPercent > 0) {
                    Surface(
                        color = NutriBlueContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.LocalOffer, contentDescription = null, tint = NutriBlueSecondary)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = kitchenSettings.activeOfferTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NutriOnBlueContainer
                                )
                                Text(
                                    text = "Use code ${kitchenSettings.activeOfferCode} at checkout • Free delivery above ${formatInr(kitchenSettings.freeDeliveryAboveInr)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NutriOnBlueContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Active Order Live Tracker Snippet
        val activeOrder = recentOrders.firstOrNull { it.status != "Delivered" && it.status != "Cancelled" }
        if (activeOrder != null) {
            item {
                Card(
                    onClick = onOpenOrders,
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Active Kitchen Order • ${activeOrder.orderCode}", style = MaterialTheme.typography.labelMedium, color = NutriBlueSecondary)
                            Spacer(Modifier.height(2.dp))
                            Text(activeOrder.itemsSummary, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text("Total: ${formatInr(activeOrder.totalInr)} • ${activeOrder.deliveryTimeSlot}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.width(8.dp))
                        OrderStatusChip(activeOrder.status)
                    }
                }
            }
        }

        // Therapeutic Diet Categories Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Patient Diet Categories", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    TextButton(onClick = onOpenAllCategories, modifier = Modifier.testTag("home_all_categories_button")) {
                        Text("View All (${categories.size})")
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(categories) { cat ->
                        Surface(
                            onClick = { onSelectCategory(cat.name) },
                            color = if (cat.isClinicalDiet) NutriSurfaceBlueTint else NutriGreenContainer.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.width(156.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Icon(
                                    imageVector = if (cat.isClinicalDiet) Icons.Filled.MedicalServices else Icons.Filled.Restaurant,
                                    contentDescription = null,
                                    tint = if (cat.isClinicalDiet) NutriBlueSecondary else NutriGreenPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = cat.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = cat.description,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Featured Healthcare Meals
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Chef & Dietitian Specials", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                TextButton(onClick = onOpenMenu) { Text("Full Menu") }
            }
        }

        items(foods.take(5), key = { it.id }) { food ->
            Card(
                onClick = { onFoodClick(food) },
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FoodImage(
                        imageUri = food.imageUri,
                        contentDescription = food.name,
                        modifier = Modifier
                            .size(88.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            VegMark(food.isVeg)
                            Surface(color = NutriBlueContainer, shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    text = food.categoryName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NutriOnBlueContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Text(food.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${food.calories} kcal • ${food.proteinGrams}g protein", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = formatInr(food.priceInr),
                                style = MaterialTheme.typography.titleMedium,
                                color = NutriGreenPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            FilledTonalButton(
                                onClick = { onAddToCart(food.id) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = NutriGreenContainer,
                                    contentColor = NutriOnGreenContainer
                                )
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }

        // Quick Actions: Hospital Services & Contact Us
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedCard(
                    onClick = onOpenHospitalServices,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.LocalHospital, contentDescription = null, tint = NutriBlueSecondary)
                        Text("Hospital Bulk Meals", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Multi-patient ward & bed meal scheduling", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                OutlinedCard(
                    onClick = onOpenContactUs,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.SupportAgent, contentDescription = null, tint = NutriGreenPrimary)
                        Text("Nutrition Desk", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("24x7 Indian kitchen helpline & support", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun CustomerCategoriesScreen(
    categories: List<CategoryEntity>,
    onSelectCategory: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Therapeutic Diets & Meal Categories",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Tap any clinical diet or Indian meal category to view dietitian-approved options.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(categories, key = { it.id }) { cat ->
                Card(
                    onClick = { onSelectCategory(cat.name) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (cat.isClinicalDiet) NutriSurfaceBlueTint else Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Icon(
                                imageVector = if (cat.isClinicalDiet) Icons.Filled.Favorite else Icons.Filled.Category,
                                contentDescription = null,
                                tint = if (cat.isClinicalDiet) NutriBlueSecondary else NutriGreenPrimary
                            )
                            Surface(
                                color = if (cat.isClinicalDiet) NutriBlueContainer else NutriGreenContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = if (cat.isClinicalDiet) "Clinical" else "Kitchen",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (cat.isClinicalDiet) NutriOnBlueContainer else NutriOnGreenContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(cat.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = cat.description.ifBlank { "Fresh Indian clinical nutrition" },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
