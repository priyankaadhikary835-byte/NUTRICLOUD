package com.example.ui.screens.admin

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CategoryEntity
import com.example.data.model.DIET_MEAL_SLOTS
import com.example.data.model.FoodItemEntity
import com.example.ui.components.FoodImage
import com.example.ui.components.VegMark
import com.example.ui.components.formatInr
import com.example.ui.theme.NutriBlueContainer
import com.example.ui.theme.NutriBlueSecondary
import com.example.ui.theme.NutriError
import com.example.ui.theme.NutriGreenContainer
import com.example.ui.theme.NutriGreenPrimary
import com.example.ui.theme.NutriOnBlueContainer
import com.example.ui.theme.NutriOnGreenContainer
import kotlinx.coroutines.launch

@Composable
fun AdminFoodManagementScreen(
    foods: List<FoodItemEntity>,
    onAddNewFood: () -> Unit,
    onEditFood: (FoodItemEntity) -> Unit,
    onToggleAvailability: (Long, Boolean) -> Unit,
    onDeleteFood: (Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var search by remember { mutableStateOf("") }
    var foodToDelete by remember { mutableStateOf<FoodItemEntity?>(null) }

    val filtered = foods.filter {
        search.isBlank() || it.name.contains(search, ignoreCase = true) || it.categoryName.contains(search, ignoreCase = true)
    }

    if (foodToDelete != null) {
        AlertDialog(
            onDismissRequest = { foodToDelete = null },
            title = { Text("Delete Food Item?") },
            text = { Text("Remove '${foodToDelete!!.name}' permanently from the NUTRICLOUD menu?") },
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

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddNewFood,
                containerColor = NutriGreenPrimary,
                contentColor = Color.White,
                modifier = Modifier.testTag("admin_fab_add_food")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add New Food")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search menu items to edit or reprice...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { food ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                FoodImage(
                                    imageUri = food.imageUri,
                                    contentDescription = food.name,
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        VegMark(food.isVeg)
                                        Text(food.categoryName, style = MaterialTheme.typography.labelSmall, color = NutriBlueSecondary)
                                    }
                                    Text(food.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${formatInr(food.priceInr)} • ${food.calories} kcal • ${food.proteinGrams}g P", style = MaterialTheme.typography.bodySmall, color = NutriGreenPrimary, fontWeight = FontWeight.SemiBold)
                                }
                            }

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
                                    Text(if (food.isAvailable) "Available" else "Hidden", style = MaterialTheme.typography.labelMedium)
                                }

                                Row {
                                    OutlinedButton(onClick = { onEditFood(food) }) {
                                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Edit")
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    IconButton(onClick = { foodToDelete = food }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete food", tint = NutriError)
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
fun AdminAddEditFoodScreen(
    existingFood: FoodItemEntity?,
    categories: List<CategoryEntity>,
    initialCategory: String? = null,
    initialMealSlot: String? = null,
    onPersistPickedImage: suspend (android.net.Uri) -> String?,
    onSaveFood: (FoodItemEntity) -> Unit,
    onCancel: () -> Unit
) {
    BackHandler { onCancel() }
    val scope = rememberCoroutineScope()

    var name by remember(existingFood?.id, initialCategory, initialMealSlot) { mutableStateOf(existingFood?.name ?: "") }
    var selectedCategory by remember(existingFood?.id, categories, initialCategory) {
        mutableStateOf(
            existingFood?.categoryName
                ?: initialCategory
                ?: categories.firstOrNull()?.name
                ?: "Type 1 Diabetes"
        )
    }
    var description by remember(existingFood?.id) { mutableStateOf(existingFood?.description ?: "") }
    var priceText by remember(existingFood?.id) { mutableStateOf(existingFood?.priceInr?.toInt()?.toString() ?: "") }
    var caloriesText by remember(existingFood?.id) { mutableStateOf(existingFood?.calories?.toString() ?: "250") }
    var proteinText by remember(existingFood?.id) { mutableStateOf(existingFood?.proteinGrams?.toString() ?: "12.0") }
    var carbsText by remember(existingFood?.id) { mutableStateOf(existingFood?.carbsGrams?.toString() ?: "30.0") }
    var fatText by remember(existingFood?.id) { mutableStateOf(existingFood?.fatGrams?.toString() ?: "6.0") }
    var ingredients by remember(existingFood?.id) { mutableStateOf(existingFood?.ingredients ?: "") }
    var portionSizes by remember(existingFood?.id) { mutableStateOf(existingFood?.portionSizes ?: "") }
    var imageUri by remember(existingFood?.id) { mutableStateOf(existingFood?.imageUri ?: "res:khichdi") }
    var isAvailable by remember(existingFood?.id) { mutableStateOf(existingFood?.isAvailable ?: true) }
    var isVeg by remember(existingFood?.id) { mutableStateOf(existingFood?.isVeg ?: true) }
    var mealSlot by remember(existingFood?.id, initialMealSlot) {
        mutableStateOf(existingFood?.mealSlot ?: initialMealSlot ?: "Breakfast")
    }
    var catExpanded by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val savedPath = onPersistPickedImage(uri)
                if (savedPath != null) {
                    imageUri = savedPath
                }
            }
        }
    }

    val presetImages = listOf(
        "res:khichdi" to "Khichdi",
        "res:diabetic_thali" to "Diabetic Thali",
        "res:juice_bowl" to "Soup & Juice",
        "res:hero_kitchen" to "Wellness Tray"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (existingFood == null) "Add New Food Item" else "Edit Food Item",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Food Image", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                FoodImage(
                    imageUri = imageUri,
                    contentDescription = name.ifBlank { "Food preview" },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_pick_food_image_button")
                ) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Upload / Replace Image from Device Gallery")
                }

                Text("Or choose a quick kitchen photo:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(presetImages) { (key, label) ->
                        Surface(
                            color = if (imageUri == key) NutriGreenContainer else NutriBlueContainer.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.clickable { imageUri = key }
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (imageUri == key) NutriOnGreenContainer else NutriOnBlueContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Food Name *") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_food_name_input")
                )

                ExposedDropdownMenuBox(expanded = catExpanded, onExpandedChange = { catExpanded = !catExpanded }) {
                    OutlinedTextField(
                        value = selectedCategory,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Food Category *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                        categories.forEach { cat ->
                            DropdownMenuItem(text = { Text(cat.name) }, onClick = { selectedCategory = cat.name; catExpanded = false })
                        }
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Food Description *") },
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_food_desc_input")
                )

                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Price in ₹ (INR) *") },
                    prefix = { Text("₹ ", fontWeight = FontWeight.Bold, color = NutriGreenPrimary) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_food_price_input")
                )

                Text("Nutritional Information", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = caloriesText,
                        onValueChange = { caloriesText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Calories (kcal)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = proteinText,
                        onValueChange = { proteinText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Protein (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = carbsText,
                        onValueChange = { carbsText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Carbs (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fatText,
                        onValueChange = { fatText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Fat (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = ingredients,
                    onValueChange = { ingredients = it },
                    label = { Text("Food Items / Ingredients *") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = portionSizes,
                    onValueChange = { portionSizes = it },
                    label = { Text("Portion Sizes (e.g. Oats ½ cup, Almonds 5-6)") },
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_food_portion_input")
                )

                Text("Meal Section (4 Daily Sections)", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DIET_MEAL_SLOTS) { slot ->
                        FilterChip(selected = mealSlot == slot, onClick = { mealSlot = slot }, label = { Text(slot) })
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Pure Vegetarian", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isVeg, onCheckedChange = { isVeg = it })
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Available for Customers", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isAvailable, onCheckedChange = { isAvailable = it })
                }

                if (errorMsg != null) {
                    Text(errorMsg!!, color = NutriError, style = MaterialTheme.typography.bodySmall)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            val price = priceText.toDoubleOrNull()
                            if (name.isBlank() || price == null || price <= 0.0) {
                                errorMsg = "Enter a valid food name and price in ₹."
                                return@Button
                            }
                            errorMsg = null
                            onSaveFood(
                                FoodItemEntity(
                                    id = existingFood?.id ?: 0L,
                                    name = name.trim(),
                                    categoryName = selectedCategory,
                                    description = description.trim().ifBlank { "Freshly prepared NUTRICLOUD clinical meal." },
                                    priceInr = price,
                                    calories = caloriesText.toIntOrNull() ?: 250,
                                    proteinGrams = proteinText.toDoubleOrNull() ?: 10.0,
                                    carbsGrams = carbsText.toDoubleOrNull() ?: 35.0,
                                    fatGrams = fatText.toDoubleOrNull() ?: 5.0,
                                    ingredients = ingredients.trim().ifBlank { "Fresh Indian clinical kitchen ingredients" },
                                    portionSizes = portionSizes.trim(),
                                    imageUri = imageUri,
                                    isAvailable = isAvailable,
                                    isVeg = isVeg,
                                    mealSlot = mealSlot
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NutriGreenPrimary),
                        modifier = Modifier
                            .weight(1.4f)
                            .testTag("admin_save_food_button")
                    ) {
                        Text(if (existingFood == null) "Publish to Menu" else "Save Changes", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminCategoriesScreen(
    categories: List<CategoryEntity>,
    onSaveCategory: (CategoryEntity) -> Unit,
    onDeleteCategory: (CategoryEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    var catName by remember { mutableStateOf("") }
    var catDesc by remember { mutableStateOf("") }
    var isClinical by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (editingCategory == null) "Add New Diet / Food Category" else "Edit Category: ${editingCategory!!.name}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = catName,
                        onValueChange = { catName = it },
                        label = { Text("Category Name") },
                        placeholder = { Text("e.g. Post-Surgery Recovery Diet") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_new_category_name_input")
                    )
                    OutlinedTextField(
                        value = catDesc,
                        onValueChange = { catDesc = it },
                        label = { Text("Short Clinical Description") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Clinical Therapeutic Diet?", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = isClinical, onCheckedChange = { isClinical = it })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        if (editingCategory != null) {
                            OutlinedButton(
                                onClick = {
                                    editingCategory = null
                                    catName = ""
                                    catDesc = ""
                                    isClinical = true
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Cancel Edit")
                            }
                        }
                        Button(
                            onClick = {
                                if (catName.isNotBlank()) {
                                    val target = editingCategory
                                    onSaveCategory(
                                        CategoryEntity(
                                            id = target?.id ?: 0L,
                                            name = catName.trim(),
                                            description = catDesc.trim().ifBlank { "Custom NUTRICLOUD category" },
                                            isClinicalDiet = isClinical,
                                            sortOrder = target?.sortOrder ?: (categories.size + 1)
                                        )
                                    )
                                    editingCategory = null
                                    catName = ""
                                    catDesc = ""
                                    isClinical = true
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NutriGreenPrimary),
                            modifier = Modifier
                                .weight(1.4f)
                                .testTag("admin_add_category_button")
                        ) {
                            Text(if (editingCategory == null) "Add Category" else "Save Category", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Text("All Active Categories (${categories.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        items(categories, key = { it.id }) { cat ->
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(cat.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(cat.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row {
                        IconButton(onClick = {
                            editingCategory = cat
                            catName = cat.name
                            catDesc = cat.description
                            isClinical = cat.isClinicalDiet
                        }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit category", tint = NutriBlueSecondary)
                        }
                        IconButton(onClick = { onDeleteCategory(cat) }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete category", tint = NutriError)
                        }
                    }
                }
            }
        }
    }
}
