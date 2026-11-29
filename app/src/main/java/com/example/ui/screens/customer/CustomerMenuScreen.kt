package com.example.ui.screens.customer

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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.ui.theme.NutriBlueContainer
import com.example.ui.theme.NutriBlueSecondary
import com.example.ui.theme.NutriGreenContainer
import com.example.ui.theme.NutriGreenPrimary
import com.example.ui.theme.NutriOnBlueContainer
import com.example.ui.theme.NutriOnGreenContainer
import com.example.ui.viewmodel.MenuFilterState

@Composable
fun CustomerMenuScreen(
    foods: List<FoodItemEntity>,
    categories: List<CategoryEntity>,
    cartItems: List<CartItemWithFood>,
    filterState: MenuFilterState,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onToggleVegOnly: (Boolean) -> Unit,
    onSelectMealSlot: (String) -> Unit,
    onAddToCart: (Long, Int) -> Unit,
    onFoodClick: (FoodItemEntity) -> Unit
) {
    val qtyMap = cartItems.associate { it.food.id to it.cartItem.quantity }
    val mealSlots = listOf("All") + DIET_MEAL_SLOTS

    Column(modifier = Modifier.fillMaxSize()) {
        // Search & Filter Controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = filterState.searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search khichdi, diabetic, renal, protein...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (filterState.searchQuery.isNotBlank()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("menu_search_input")
            )

            // Veg & Meal Slot chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = filterState.vegOnly,
                        onClick = { onToggleVegOnly(!filterState.vegOnly) },
                        label = { Text("Pure Veg") },
                        leadingIcon = { VegMark(isVeg = true) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NutriGreenContainer,
                            selectedLabelColor = NutriOnGreenContainer
                        )
                    )
                }
                items(mealSlots) { slot ->
                    FilterChip(
                        selected = filterState.selectedMealSlot == slot,
                        onClick = { onSelectMealSlot(slot) },
                        label = { Text(if (slot == "All") "All Meals" else slot) }
                    )
                }
            }

            // Category Filter Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = filterState.selectedCategory == "All",
                        onClick = { onSelectCategory("All") },
                        label = { Text("All Diets") },
                        leadingIcon = { Icon(Icons.Filled.FilterList, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }
                items(categories, key = { it.id }) { cat ->
                    FilterChip(
                        selected = filterState.selectedCategory.equals(cat.name, ignoreCase = true),
                        onClick = { onSelectCategory(cat.name) },
                        label = { Text(cat.name) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NutriBlueContainer,
                            selectedLabelColor = NutriOnBlueContainer
                        )
                    )
                }
            }
        }

        if (foods.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Filled.RestaurantMenu, contentDescription = null, modifier = Modifier.size(56.dp), tint = NutriGreenPrimary)
                Spacer(Modifier.height(10.dp))
                Text("No meals match your diet filter", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Try clearing search or selecting All Diets.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                TextButton(onClick = {
                    onSearchChange("")
                    onSelectCategory("All")
                    onToggleVegOnly(false)
                    onSelectMealSlot("All")
                }) {
                    Text("Reset Filters")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(foods, key = { it.id }) { food ->
                    val currentQty = qtyMap[food.id] ?: 0
                    Card(
                        onClick = { onFoodClick(food) },
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                    Text(food.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    if (food.portionSizes.isNotBlank()) {
                                        Text(
                                            text = "Portion: ${food.portionSizes}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NutriBlueSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = food.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            NutritionBadgeRow(
                                calories = food.calories,
                                proteinGrams = food.proteinGrams,
                                carbsGrams = food.carbsGrams,
                                fatGrams = food.fatGrams
                            )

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
                                    Text(food.mealSlot, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }

                                if (currentQty == 0) {
                                    Button(
                                        onClick = { onAddToCart(food.id, 1) },
                                        colors = ButtonDefaults.buttonColors(containerColor = NutriGreenPrimary),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.testTag("add_food_${food.id}")
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Add to Cart")
                                    }
                                } else {
                                    Surface(
                                        color = NutriGreenContainer,
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(onClick = { onAddToCart(food.id, -1) }) {
                                                Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity", tint = NutriOnGreenContainer)
                                            }
                                            Text(
                                                text = "$currentQty",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = NutriOnGreenContainer
                                            )
                                            IconButton(onClick = { onAddToCart(food.id, 1) }) {
                                                Icon(Icons.Filled.Add, contentDescription = "Increase quantity", tint = NutriOnGreenContainer)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodDetailBottomSheet(
    food: FoodItemEntity,
    quantityInCart: Int,
    onDismiss: () -> Unit,
    onAddToCart: (Int) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FoodImage(
                imageUri = food.imageUri,
                contentDescription = food.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(18.dp))
            )

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                VegMark(food.isVeg)
                Surface(color = NutriBlueContainer, shape = RoundedCornerShape(50)) {
                    Text(
                        text = food.categoryName,
                        style = MaterialTheme.typography.labelMedium,
                        color = NutriOnBlueContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Surface(color = NutriGreenContainer, shape = RoundedCornerShape(50)) {
                    Text(
                        text = food.mealSlot,
                        style = MaterialTheme.typography.labelMedium,
                        color = NutriOnGreenContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(food.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(food.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            NutritionBadgeRow(
                calories = food.calories,
                proteinGrams = food.proteinGrams,
                carbsGrams = food.carbsGrams,
                fatGrams = food.fatGrams
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Food Items & Ingredients", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(food.ingredients, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (food.portionSizes.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text("Portion Sizes", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(food.portionSizes, style = MaterialTheme.typography.bodySmall, color = NutriBlueSecondary, fontWeight = FontWeight.SemiBold)
                }
            }

            DietarySafetyDisclaimerCard()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Price", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatInr(food.priceInr), style = MaterialTheme.typography.headlineSmall, color = NutriGreenPrimary, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = {
                        onAddToCart(1)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NutriGreenPrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (quantityInCart > 0) "Add Another ($quantityInCart in Cart)" else "Add to Cart")
                }
            }
        }
    }
}
