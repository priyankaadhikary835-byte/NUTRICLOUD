package com.example.ui.screens.admin

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CategoryEntity
import com.example.data.model.DIET_MEAL_SLOTS
import com.example.data.model.FoodItemEntity
import com.example.data.model.KitchenSettingsEntity
import com.example.ui.components.DynamicAppLogo
import com.example.ui.components.FoodImage
import com.example.ui.components.NutriCloudBrandHeader
import com.example.ui.components.NutritionBadgeRow
import com.example.ui.components.VegMark
import com.example.ui.components.formatInr
import com.example.ui.theme.NutriBlueContainer
import com.example.ui.theme.NutriBlueSecondary
import com.example.ui.theme.NutriError
import com.example.ui.theme.NutriGreenContainer
import com.example.ui.theme.NutriGreenPrimary
import com.example.ui.theme.NutriOnBlueContainer
import com.example.ui.theme.NutriOnGreenContainer
import com.example.ui.theme.NutriSurfaceBlueTint
import kotlinx.coroutines.launch

@Composable
fun AdminBrandingSettingsScreen(
    settings: KitchenSettingsEntity,
    onPersistPickedLogo: suspend (Uri) -> String?,
    onSaveLogoGlobally: (String) -> Unit,
    onResetDefaultLogo: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val scope = rememberCoroutineScope()

    var draftLogoUri by remember(settings.logoUri) { mutableStateOf(settings.logoUri) }
    var statusNotice by remember { mutableStateOf<String?>(null) }

    val logoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val savedPath = onPersistPickedLogo(uri)
                if (savedPath != null) {
                    draftLogoUri = savedPath
                    statusNotice = "Logo loaded into preview. Tap 'Save Logo Globally' to publish across the entire app."
                } else {
                    statusNotice = "Unable to read the selected logo file. Supported formats: PNG, JPG, SVG, WebP."
                }
            }
        }
    }

    val hasPendingChange = draftLogoUri != settings.logoUri

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Branding & Logo Settings",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Upload a custom NUTRICLOUD logo (PNG, JPG, SVG, or WebP) and apply it globally across Top Header, Login Screens, Admin Control Center, and Customer App headers.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Live Header Preview Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(18.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (hasPendingChange) "Unsaved Logo Preview" else "Active Global Logo",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        color = if (hasPendingChange) NutriBlueContainer else NutriGreenContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = if (hasPendingChange) "Preview" else "Live",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (hasPendingChange) NutriOnBlueContainer else NutriOnGreenContainer,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(NutriSurfaceBlueTint),
                    contentAlignment = Alignment.Center
                ) {
                    DynamicAppLogo(
                        logoUri = draftLogoUri,
                        modifier = Modifier
                            .size(116.dp)
                            .clip(RoundedCornerShape(18.dp))
                    )
                }

                Text("App Header Preview:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Surface(
                    color = Color(0xFFF8FAFC),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    NutriCloudBrandHeader(
                        logoUri = draftLogoUri,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                if (statusNotice != null) {
                    Surface(
                        color = NutriBlueContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = statusNotice!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = NutriOnBlueContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        logoPickerLauncher.launch(
                            arrayOf("image/png", "image/jpeg", "image/webp", "image/svg+xml", "image/*")
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_upload_logo_button")
                ) {
                    Icon(Icons.Filled.UploadFile, contentDescription = null, tint = NutriBlueSecondary)
                    Spacer(Modifier.width(8.dp))
                    Text("Upload Logo (PNG, JPG, SVG, WebP)", color = NutriBlueSecondary, fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = {
                        onSaveLogoGlobally(draftLogoUri)
                        statusNotice = "Saved! Your brand logo is now active across the entire application."
                    },
                    enabled = draftLogoUri != settings.logoUri,
                    colors = ButtonDefaults.buttonColors(containerColor = NutriGreenPrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("admin_save_logo_button")
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Save Logo Globally", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = {
                        draftLogoUri = "res:default_logo"
                        onResetDefaultLogo()
                        statusNotice = "Restored default NUTRICLOUD cloud & green leaf logo."
                    },
                    enabled = settings.logoUri != "res:default_logo" || draftLogoUri != "res:default_logo",
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_reset_logo_button")
                ) {
                    Icon(Icons.Filled.RestartAlt, contentDescription = null, tint = NutriError)
                    Spacer(Modifier.width(8.dp))
                    Text("Reset to Default NUTRICLOUD Logo", color = NutriError)
                }
            }
        }

        Surface(
            color = NutriBlueContainer.copy(alpha = 0.55f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Palette, contentDescription = null, tint = NutriBlueSecondary)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Global Sync Active: Saved branding immediately updates Top Headers, Patient & Admin Login Screens, Admin Control Center banner, and Customer App headers.",
                    style = MaterialTheme.typography.bodySmall,
                    color = NutriOnBlueContainer
                )
            }
        }
    }
}

@Composable
fun AdminDietMenuManagementScreen(
    categories: List<CategoryEntity>,
    foods: List<FoodItemEntity>,
    onAddMealForSlot: (categoryName: String, mealSlot: String) -> Unit,
    onEditFood: (FoodItemEntity) -> Unit,
    onToggleAvailability: (Long, Boolean) -> Unit,
    onDeleteFood: (Long) -> Unit,
    onOpenCategories: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var selectedCategoryName by rememberSaveable(categories) {
        mutableStateOf(categories.firstOrNull()?.name ?: "Type 1 Diabetes")
    }
    if (categories.isNotEmpty() && categories.none { it.name.equals(selectedCategoryName, ignoreCase = true) }) {
        selectedCategoryName = categories.first().name
    }

    var foodToDelete by remember { mutableStateOf<FoodItemEntity?>(null) }

    if (foodToDelete != null) {
        AlertDialog(
            onDismissRequest = { foodToDelete = null },
            title = { Text("Remove Meal Item?") },
            text = { Text("Delete '${foodToDelete!!.name}' from ${foodToDelete!!.categoryName} (${foodToDelete!!.mealSlot})?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteFood(foodToDelete!!.id)
                        foodToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NutriError)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { foodToDelete = null }) { Text("Cancel") }
            }
        )
    }

    val categoryFoods = foods.filter { it.categoryName.equals(selectedCategoryName, ignoreCase = true) }
    val totalCalories = categoryFoods.sumOf { it.calories }
    val totalProtein = categoryFoods.sumOf { it.proteinGrams }
    val totalCarbs = categoryFoods.sumOf { it.carbsGrams }
    val totalFat = categoryFoods.sumOf { it.fatGrams }
    val totalPrice = categoryFoods.sumOf { it.priceInr }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Diet Category Menu Planner",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Manage the 9 permanent clinical diets & 4 daily meal sections",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(onClick = onOpenCategories) {
                    Text("Edit Categories")
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories, key = { it.id }) { cat ->
                    val isSelected = cat.name.equals(selectedCategoryName, ignoreCase = true)
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategoryName = cat.name },
                        label = { Text(cat.name) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NutriBlueSecondary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        // Daily Totals Summary for Selected Diet Category
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, NutriGreenPrimary.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$selectedCategoryName • Daily Totals",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = NutriBlueSecondary
                        )
                        Text(
                            text = formatInr(totalPrice),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = NutriGreenPrimary
                        )
                    }
                    NutritionBadgeRow(
                        calories = totalCalories,
                        proteinGrams = totalProtein,
                        carbsGrams = totalCarbs,
                        fatGrams = totalFat
                    )
                }
            }
        }

        // 4 Meal Sections
        DIET_MEAL_SLOTS.forEach { slot ->
            val slotFoods = categoryFoods.filter {
                it.mealSlot.equals(slot, ignoreCase = true) ||
                    (slot == "Evening Snacks" && it.mealSlot.equals("Snacks", ignoreCase = true))
            }

            item(key = "admin_slot_header_$slot") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$slot (${slotFoods.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(
                        onClick = { onAddMealForSlot(selectedCategoryName, slot) },
                        modifier = Modifier.testTag("admin_add_meal_${slot.lowercase().replace(" ", "_")}")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add $slot")
                    }
                }
            }

            if (slotFoods.isEmpty()) {
                item(key = "admin_slot_empty_$slot") {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "No $slot item configured.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(onClick = { onAddMealForSlot(selectedCategoryName, slot) }) {
                                Text("Add Item")
                            }
                        }
                    }
                }
            } else {
                items(slotFoods, key = { "admin_${slot}_${it.id}" }) { food ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                FoodImage(
                                    imageUri = food.imageUri,
                                    contentDescription = food.name,
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        VegMark(food.isVeg)
                                        Text(
                                            text = formatInr(food.priceInr),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = NutriGreenPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(food.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    if (food.portionSizes.isNotBlank()) {
                                        Text(
                                            text = "Portions: ${food.portionSizes}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NutriBlueSecondary
                                        )
                                    }
                                    Text(
                                        text = "Items: ${food.ingredients}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Switch(
                                        checked = food.isAvailable,
                                        onCheckedChange = { onToggleAvailability(food.id, it) }
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (food.isAvailable) "Visible" else "Hidden", style = MaterialTheme.typography.labelMedium)
                                }
                                Row {
                                    OutlinedButton(onClick = { onEditFood(food) }) {
                                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Edit Meal")
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    IconButton(onClick = { foodToDelete = food }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete meal", tint = NutriError)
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
