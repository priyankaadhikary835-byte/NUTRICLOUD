package com.example.ui.screens.customer

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DinnerDining
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LunchDining
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CartItemWithFood
import com.example.data.model.CategoryEntity
import com.example.data.model.DIET_MEAL_SLOTS
import com.example.data.model.FoodItemEntity
import com.example.ui.components.DietarySafetyDisclaimerCard
import com.example.ui.components.FoodImage
import com.example.ui.components.NutritionBadgeRow
import com.example.ui.components.VegMark
import com.example.ui.components.formatInr
import com.example.ui.components.formatMacroGrams
import com.example.ui.theme.NutriBlueContainer
import com.example.ui.theme.NutriBlueSecondary
import com.example.ui.theme.NutriGreenContainer
import com.example.ui.theme.NutriGreenPrimary
import com.example.ui.theme.NutriOnBlueContainer
import com.example.ui.theme.NutriOnGreenContainer
import com.example.ui.theme.NutriSurfaceBlueTint

@Composable
fun DietCategoryPlannerScreen(
    categories: List<CategoryEntity>,
    foods: List<FoodItemEntity>,
    cartItems: List<CartItemWithFood>,
    selectedCategoryName: String,
    onSelectCategory: (String) -> Unit,
    onAddSingleMealToCart: (Long, Int) -> Unit,
    onOrderCompletePackage: (List<Pair<Long, Int>>) -> Unit,
    onOpenCart: () -> Unit,
    onFoodClick: (FoodItemEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val activeCategory = categories.firstOrNull {
        it.name.equals(selectedCategoryName, ignoreCase = true)
    } ?: categories.firstOrNull()
    val activeCategoryName = activeCategory?.name ?: "Type 1 Diabetes"

    val categoryFoods = remember(foods, activeCategoryName) {
        foods.filter { it.categoryName.equals(activeCategoryName, ignoreCase = true) }
    }

    // Per-food serving count for daily nutrition calculation & package ordering (defaults to 1 serving)
    val plannerQuantities = remember(activeCategoryName, categoryFoods) {
        mutableStateMapOf<Long, Int>().apply {
            categoryFoods.forEach { put(it.id, 1) }
        }
    }

    val cartQtyMap = cartItems.associate { it.food.id to it.cartItem.quantity }

    // Reactive total daily nutrition & package price across all 4 sections
    val totalCalories = categoryFoods.sumOf { food ->
        val qty = plannerQuantities[food.id] ?: 1
        food.calories * qty
    }
    val totalProtein = categoryFoods.sumOf { food ->
        val qty = plannerQuantities[food.id] ?: 1
        food.proteinGrams * qty
    }
    val totalCarbs = categoryFoods.sumOf { food ->
        val qty = plannerQuantities[food.id] ?: 1
        food.carbsGrams * qty
    }
    val totalFat = categoryFoods.sumOf { food ->
        val qty = plannerQuantities[food.id] ?: 1
        food.fatGrams * qty
    }
    val totalPackagePrice = categoryFoods.sumOf { food ->
        val qty = plannerQuantities[food.id] ?: 1
        food.priceInr * qty
    }
    val selectedPackagePairs = categoryFoods.mapNotNull { food ->
        val qty = plannerQuantities[food.id] ?: 1
        if (qty > 0) food.id to qty else null
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Diet Category Selector Row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Select Clinical Diet Plan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories, key = { it.id }) { cat ->
                        val isSelected = cat.name.equals(activeCategoryName, ignoreCase = true)
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectCategory(cat.name) },
                            label = {
                                Text(
                                    cat.name,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NutriGreenPrimary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("planner_cat_${cat.name.lowercase().replace(" ", "_")}")
                        )
                    }
                }
            }
        }

        // Category Overview Banner
        if (activeCategory != null) {
            item {
                Surface(
                    color = NutriSurfaceBlueTint,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, NutriBlueContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = activeCategory.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = NutriBlueSecondary,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(color = NutriGreenContainer, shape = RoundedCornerShape(50)) {
                                Text(
                                    text = "4 Daily Meals",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NutriOnGreenContainer,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (activeCategory.description.isNotBlank()) {
                            Text(
                                text = activeCategory.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = NutriOnBlueContainer
                            )
                        }
                    }
                }
            }
        }

        item {
            DietarySafetyDisclaimerCard()
        }

        // 4 Permanent Meal Sections: Breakfast, Lunch, Evening Snacks, Dinner
        DIET_MEAL_SLOTS.forEach { slot ->
            val slotFoods = categoryFoods.filter {
                it.mealSlot.equals(slot, ignoreCase = true) ||
                    (slot == "Evening Snacks" && it.mealSlot.equals("Snacks", ignoreCase = true))
            }

            item(key = "section_header_$slot") {
                MealSectionHeader(slot = slot, itemCount = slotFoods.size)
            }

            if (slotFoods.isEmpty()) {
                item(key = "section_empty_$slot") {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No $slot meal configured yet for $activeCategoryName.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            } else {
                items(slotFoods, key = { "${slot}_${it.id}" }) { food ->
                    val servings = plannerQuantities[food.id] ?: 1
                    val inCartQty = cartQtyMap[food.id] ?: 0

                    DietPlannerMealCard(
                        food = food,
                        servings = servings,
                        inCartQty = inCartQty,
                        onDecreaseServings = {
                            if (servings > 0) plannerQuantities[food.id] = servings - 1
                        },
                        onIncreaseServings = {
                            plannerQuantities[food.id] = servings + 1
                        },
                        onOrderMeal = {
                            onAddSingleMealToCart(food.id, servings.coerceAtLeast(1))
                        },
                        onFoodClick = { onFoodClick(food) }
                    )
                }
            }
        }

        // TOTAL DAILY NUTRITION & Complete Daily Package Card
        item(key = "total_daily_nutrition") {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.5.dp, NutriGreenPrimary.copy(alpha = 0.45f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("total_daily_nutrition_card")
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
                        Column {
                            Text(
                                text = "TOTAL DAILY NUTRITION",
                                style = MaterialTheme.typography.labelLarge,
                                color = NutriBlueSecondary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$activeCategoryName • Full Day Plan",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Daily Total", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = formatInr(totalPackagePrice),
                                style = MaterialTheme.typography.headlineSmall,
                                color = NutriGreenPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    NutritionBadgeRow(
                        calories = totalCalories,
                        proteinGrams = totalProtein,
                        carbsGrams = totalCarbs,
                        fatGrams = totalFat
                    )

                    Surface(
                        color = NutriSurfaceBlueTint,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            TotalStatRow("Total Calories", "$totalCalories kcal")
                            TotalStatRow("Total Protein", formatMacroGrams(totalProtein))
                            TotalStatRow("Total Carbohydrates", formatMacroGrams(totalCarbs))
                            TotalStatRow("Total Fat", formatMacroGrams(totalFat))
                        }
                    }

                    Button(
                        onClick = { onOrderCompletePackage(selectedPackagePairs) },
                        enabled = selectedPackagePairs.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = NutriGreenPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("order_complete_daily_package_button")
                    ) {
                        Icon(Icons.Filled.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Order Complete Daily Package (${formatInr(totalPackagePrice)})",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (cartItems.isNotEmpty()) {
                        OutlinedButton(
                            onClick = onOpenCart,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("planner_go_to_cart_button")
                        ) {
                            Icon(Icons.Filled.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp), tint = NutriBlueSecondary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Proceed to Cart & Checkout (${cartItems.sumOf { it.cartItem.quantity }} items)",
                                color = NutriBlueSecondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MealSectionHeader(slot: String, itemCount: Int) {
    val icon: ImageVector = when (slot) {
        "Breakfast" -> Icons.Filled.WbSunny
        "Lunch" -> Icons.Filled.LunchDining
        "Evening Snacks" -> Icons.Filled.LocalCafe
        else -> Icons.Filled.DinnerDining
    }
    val tint = when (slot) {
        "Breakfast" -> Color(0xFFD97706)
        "Lunch" -> NutriGreenPrimary
        "Evening Snacks" -> NutriBlueSecondary
        else -> Color(0xFF4338CA)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                color = tint.copy(alpha = 0.14f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(34.dp)
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.padding(7.dp))
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = slot,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = if (itemCount == 1) "1 Meal Option" else "$itemCount Meal Options",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DietPlannerMealCard(
    food: FoodItemEntity,
    servings: Int,
    inCartQty: Int,
    onDecreaseServings: () -> Unit,
    onIncreaseServings: () -> Unit,
    onOrderMeal: () -> Unit,
    onFoodClick: () -> Unit
) {
    Card(
        onClick = onFoodClick,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("planner_meal_card_${food.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                FoodImage(
                    imageUri = food.imageUri,
                    contentDescription = food.name,
                    modifier = Modifier
                        .size(96.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        VegMark(food.isVeg)
                        Surface(color = NutriBlueContainer, shape = RoundedCornerShape(6.dp)) {
                            Text(
                                text = food.mealSlot,
                                style = MaterialTheme.typography.labelSmall,
                                color = NutriOnBlueContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        if (inCartQty > 0) {
                            Surface(color = NutriGreenContainer, shape = RoundedCornerShape(6.dp)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(12.dp), tint = NutriOnGreenContainer)
                                    Spacer(Modifier.width(3.dp))
                                    Text("$inCartQty in Cart", style = MaterialTheme.typography.labelSmall, color = NutriOnGreenContainer)
                                }
                            }
                        }
                    }

                    Text(
                        text = food.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = food.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Food Items & Portion Sizes
            Surface(
                color = Color(0xFFF8FAFC),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Food Items: ${food.ingredients}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (food.portionSizes.isNotBlank()) {
                        Text(
                            text = "Portion Sizes: ${food.portionSizes}",
                            style = MaterialTheme.typography.bodySmall,
                            color = NutriBlueSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            NutritionBadgeRow(
                calories = food.calories,
                proteinGrams = food.proteinGrams,
                carbsGrams = food.carbsGrams,
                fatGrams = food.fatGrams
            )

            HorizontalDivider(color = Color(0xFFE2E8F0))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = formatInr(food.priceInr),
                        style = MaterialTheme.typography.titleLarge,
                        color = NutriGreenPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text("per serving", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = NutriBlueContainer.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onDecreaseServings,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "Decrease servings", tint = NutriOnBlueContainer)
                            }
                            Text(
                                text = "$servings",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = NutriOnBlueContainer
                            )
                            IconButton(
                                onClick = onIncreaseServings,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Increase servings", tint = NutriOnBlueContainer)
                            }
                        }
                    }

                    FilledTonalButton(
                        onClick = onOrderMeal,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = NutriGreenContainer,
                            contentColor = NutriOnGreenContainer
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("order_single_meal_${food.id}")
                    ) {
                        Text("Order Meal", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun TotalStatRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = NutriOnBlueContainer)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = NutriBlueSecondary)
    }
}
