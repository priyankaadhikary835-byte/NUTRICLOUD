package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.local.NutriCloudDao
import com.example.data.local.SessionPreferences
import com.example.data.local.SessionState
import com.example.data.model.CartItemEntity
import com.example.data.model.CartItemWithFood
import com.example.data.model.CategoryEntity
import com.example.data.model.FoodItemEntity
import com.example.data.model.HospitalAccountEntity
import com.example.data.model.KitchenSettingsEntity
import com.example.data.model.OrderEntity
import com.example.data.model.OrderItemEntity
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentStatus
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.data.security.PasswordHasher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class NutriCloudRepository(
    private val context: Context,
    private val dao: NutriCloudDao,
    private val sessionPrefs: SessionPreferences
) {
    val sessionFlow: Flow<SessionState> = sessionPrefs.sessionFlow
    val adminCountFlow: Flow<Int> = dao.observeAdminCount()
    val categoriesFlow: Flow<List<CategoryEntity>> = dao.observeCategories()
    val allFoodsFlow: Flow<List<FoodItemEntity>> = dao.observeAllFoods()
    val availableFoodsFlow: Flow<List<FoodItemEntity>> = dao.observeAvailableFoods()
    val allOrdersFlow: Flow<List<OrderEntity>> = dao.observeAllOrders()
    val allCustomersFlow: Flow<List<UserEntity>> = dao.observeAllCustomers()
    val allHospitalsFlow: Flow<List<HospitalAccountEntity>> = dao.observeAllHospitals()
    val kitchenSettingsFlow: Flow<KitchenSettingsEntity> = dao.observeKitchenSettings()
        .map { it ?: KitchenSettingsEntity() }

    suspend fun ensureSeedData() = withContext(Dispatchers.IO) {
        if (dao.getKitchenSettings() == null) {
            dao.upsertKitchenSettings(KitchenSettingsEntity())
        }
        val hasPermanentDietPlanner = dao.getCategoryByName("Type 1 Diabetes") != null
        if (!hasPermanentDietPlanner) {
            dao.deleteAllCategories()
            dao.deleteAllFoods()

            val permanentCategories = listOf(
                CategoryEntity(name = "Type 1 Diabetes", description = "Precision carb-counted meals with balanced insulin-friendly macros", isClinicalDiet = true, sortOrder = 1),
                CategoryEntity(name = "Type 2 Diabetes", description = "Low-GI high-fiber Indian meals for glycemic stability", isClinicalDiet = true, sortOrder = 2),
                CategoryEntity(name = "Renal Diet", description = "Kidney-safe low-salt, controlled potassium & phosphorus menu", isClinicalDiet = true, sortOrder = 3),
                CategoryEntity(name = "Liver Diet", description = "Hepatic-gentle low-fat, zero-added-sugar clinical nutrition", isClinicalDiet = true, sortOrder = 4),
                CategoryEntity(name = "Cardiac Diet", description = "Heart-protective low-sodium, zero-trans-fat balanced meals", isClinicalDiet = true, sortOrder = 5),
                CategoryEntity(name = "Postnatal Mother Diet", description = "Iron, calcium & protein-rich recovery meals for new mothers", isClinicalDiet = true, sortOrder = 6),
                CategoryEntity(name = "Pregnant Women Diet", description = "Folate, protein & micronutrient-dense maternal nutrition", isClinicalDiet = true, sortOrder = 7),
                CategoryEntity(name = "Orthopedic Patient Diet", description = "Calcium & high-protein bone and tissue healing meals", isClinicalDiet = true, sortOrder = 8),
                CategoryEntity(name = "General Diet", description = "Balanced daily Indian clinical wellness nutrition", isClinicalDiet = true, sortOrder = 9)
            )
            dao.insertCategories(permanentCategories)

            val initialMenu = listOf(
                // 1. Type 1 Diabetes
                FoodItemEntity(
                    name = "Whole Wheat Toast, Boiled Egg & Blueberries",
                    categoryName = "Type 1 Diabetes",
                    description = "Glycemic-balanced morning plate with whole wheat fiber, high-quality egg protein, and antioxidant berries.",
                    priceInr = 120.0,
                    calories = 244,
                    proteinGrams = 13.0,
                    carbsGrams = 30.0,
                    fatGrams = 8.0,
                    ingredients = "Whole Wheat Bread, Boiled Egg, Fresh Blueberries",
                    portionSizes = "Whole Wheat Bread (2 slices), Boiled Egg (1), Blueberries (½ cup)",
                    imageUri = "res:hero_kitchen",
                    isVeg = false,
                    mealSlot = "Breakfast"
                ),
                FoodItemEntity(
                    name = "Brown Rice, Grilled Chicken & Green Salad",
                    categoryName = "Type 1 Diabetes",
                    description = "Controlled-carb lunch featuring slow-release brown rice, lean grilled chicken breast, and crisp green salad.",
                    priceInr = 180.0,
                    calories = 251,
                    proteinGrams = 25.0,
                    carbsGrams = 22.0,
                    fatGrams = 7.0,
                    ingredients = "Brown Rice, Grilled Chicken, Cucumber, Lettuce, Tomato, Lemon",
                    portionSizes = "Brown Rice (½ cup), Grilled Chicken (75 g), Green Salad (1 bowl)",
                    imageUri = "res:hero_kitchen",
                    isVeg = false,
                    mealSlot = "Lunch"
                ),
                FoodItemEntity(
                    name = "Plain Curd & Soaked Almonds",
                    categoryName = "Type 1 Diabetes",
                    description = "Light probiotic evening snack paired with healthy monounsaturated fats to prevent sugar spikes.",
                    priceInr = 70.0,
                    calories = 95,
                    proteinGrams = 5.0,
                    carbsGrams = 5.0,
                    fatGrams = 6.0,
                    ingredients = "Fresh Plain Curd, Almonds",
                    portionSizes = "Plain Curd (100 g), Almonds (5 pieces)",
                    imageUri = "res:juice_bowl",
                    isVeg = true,
                    mealSlot = "Evening Snacks"
                ),
                FoodItemEntity(
                    name = "2 Small Chapati, Mixed Vegetables & Curd",
                    categoryName = "Type 1 Diabetes",
                    description = "Light evening dinner prepared with minimal oil seasonal vegetables and cooling probiotic curd.",
                    priceInr = 140.0,
                    calories = 174,
                    proteinGrams = 10.0,
                    carbsGrams = 20.0,
                    fatGrams = 6.0,
                    ingredients = "Whole Wheat Chapati, Mixed Seasonal Vegetables, Minimal Oil, Fresh Curd",
                    portionSizes = "2 small Chapati, Mixed Vegetables (1 katori), Curd (½ cup)",
                    imageUri = "res:diabetic_thali",
                    isVeg = true,
                    mealSlot = "Dinner"
                ),

                // 2. Type 2 Diabetes
                FoodItemEntity(
                    name = "Oats Porridge, Almonds & Sugar-Free Tea",
                    categoryName = "Type 2 Diabetes",
                    description = "Soluble-fiber oats porridge with crunchy almonds and unsweetened spiced Indian tea.",
                    priceInr = 100.0,
                    calories = 150,
                    proteinGrams = 6.0,
                    carbsGrams = 18.0,
                    fatGrams = 6.0,
                    ingredients = "Rolled Oats, Almonds, Sugar-free Tea",
                    portionSizes = "Oats Porridge (½ cup), Almonds (5–6), Sugar-free Tea (1 cup)",
                    imageUri = "res:khichdi",
                    isVeg = true,
                    mealSlot = "Breakfast"
                ),
                FoodItemEntity(
                    name = "Quinoa, Grilled Fish / Paneer & Green Salad",
                    categoryName = "Type 2 Diabetes",
                    description = "Low-GI protein-rich midday platter with steamed quinoa, grilled paneer/fish, and fresh garden greens.",
                    priceInr = 190.0,
                    calories = 232,
                    proteinGrams = 22.0,
                    carbsGrams = 18.0,
                    fatGrams = 8.0,
                    ingredients = "Quinoa, Grilled Fish / Paneer, Fresh Green Salad",
                    portionSizes = "Quinoa (½ cup), Grilled Fish / Paneer (75 g), Green Salad (1 bowl)",
                    imageUri = "res:diabetic_thali",
                    isVeg = true,
                    mealSlot = "Lunch"
                ),
                FoodItemEntity(
                    name = "Roasted Chana & Herbal Tea",
                    categoryName = "Type 2 Diabetes",
                    description = "High-fiber roasted Bengal gram paired with soothing tulsi-ginger herbal infusion.",
                    priceInr = 65.0,
                    calories = 108,
                    proteinGrams = 6.5,
                    carbsGrams = 13.0,
                    fatGrams = 3.0,
                    ingredients = "Roasted Chana, Tulsi Ginger Herbal Tea",
                    portionSizes = "Roasted Chana (½ cup), Herbal Tea (1 cup)",
                    imageUri = "res:juice_bowl",
                    isVeg = true,
                    mealSlot = "Evening Snacks"
                ),
                FoodItemEntity(
                    name = "Vegetable Soup, Steamed Broccoli & Paneer",
                    categoryName = "Type 2 Diabetes",
                    description = "Warm clear vegetable soup alongside steamed broccoli, carrots, and low-fat grilled paneer.",
                    priceInr = 150.0,
                    calories = 150,
                    proteinGrams = 14.0,
                    carbsGrams = 10.0,
                    fatGrams = 6.0,
                    ingredients = "Clear Vegetable Soup, Broccoli, Carrots, Low-Fat Paneer",
                    portionSizes = "Vegetable Soup (1 bowl), Steamed Broccoli & Carrots (1 cup), Paneer (50 g)",
                    imageUri = "res:juice_bowl",
                    isVeg = true,
                    mealSlot = "Dinner"
                ),

                // 3. Renal Diet
                FoodItemEntity(
                    name = "Renal Oats Porridge (Limited Milk)",
                    categoryName = "Renal Diet",
                    description = "Kidney-friendly morning oats prepared with measured limited milk to control phosphorus and potassium.",
                    priceInr = 95.0,
                    calories = 197,
                    proteinGrams = 8.0,
                    carbsGrams = 30.0,
                    fatGrams = 5.0,
                    ingredients = "Rolled Oats, Limited Toned Milk, Water",
                    portionSizes = "Oats Porridge (1 bowl with limited milk)",
                    imageUri = "res:khichdi",
                    isVeg = true,
                    mealSlot = "Breakfast"
                ),
                FoodItemEntity(
                    name = "Steamed Rice & Low-Salt Vegetable Curry",
                    categoryName = "Renal Diet",
                    description = "Easy-to-digest steamed white rice with leached low-potassium vegetable curry cooked with minimal salt.",
                    priceInr = 150.0,
                    calories = 262,
                    proteinGrams = 12.0,
                    carbsGrams = 40.0,
                    fatGrams = 6.0,
                    ingredients = "Steamed White Rice, Leached Seasonal Vegetables, Low Salt Spices",
                    portionSizes = "Steamed Rice (1 cup), Low-Salt Vegetable Curry (1 katori)",
                    imageUri = "res:diabetic_thali",
                    isVeg = true,
                    mealSlot = "Lunch"
                ),
                FoodItemEntity(
                    name = "Cucumber & Boiled Egg White",
                    categoryName = "Renal Diet",
                    description = "Low-phosphorus high-biological-value egg white paired with refreshing peeled cucumber slices.",
                    priceInr = 60.0,
                    calories = 73,
                    proteinGrams = 6.0,
                    carbsGrams = 10.0,
                    fatGrams = 1.0,
                    ingredients = "Peeled Cucumber, Boiled Egg White",
                    portionSizes = "Cucumber (1 medium), Boiled Egg White (2 whites)",
                    imageUri = "res:juice_bowl",
                    isVeg = false,
                    mealSlot = "Evening Snacks"
                ),
                FoodItemEntity(
                    name = "Roti with Lauki / Tori Sabzi",
                    categoryName = "Renal Diet",
                    description = "Soft wheat rotis served with renal-safe bottle gourd or ridge gourd curry.",
                    priceInr = 130.0,
                    calories = 205,
                    proteinGrams = 10.0,
                    carbsGrams = 30.0,
                    fatGrams = 5.0,
                    ingredients = "Whole Wheat Roti, Lauki (Bottle Gourd), Tori (Ridge Gourd), Cumin",
                    portionSizes = "2 Roti, Lauki / Tori Sabzi (1 bowl)",
                    imageUri = "res:diabetic_thali",
                    isVeg = true,
                    mealSlot = "Dinner"
                ),

                // 4. Liver Diet
                FoodItemEntity(
                    name = "Oats Porridge (Low-Fat Milk)",
                    categoryName = "Liver Diet",
                    description = "Light hepatic-friendly oats cooked in skimmed low-fat milk for easy morning digestion.",
                    priceInr = 95.0,
                    calories = 197,
                    proteinGrams = 8.0,
                    carbsGrams = 30.0,
                    fatGrams = 5.0,
                    ingredients = "Rolled Oats, Low-Fat Milk",
                    portionSizes = "Oats Porridge (1 bowl with low-fat milk)",
                    imageUri = "res:khichdi",
                    isVeg = true,
                    mealSlot = "Breakfast"
                ),
                FoodItemEntity(
                    name = "Steamed Rice, Mixed Veg & Moong Dal",
                    categoryName = "Liver Diet",
                    description = "Gentle zero-oil-tadka yellow moong dal with steamed rice and boiled-sautéed mixed vegetables.",
                    priceInr = 155.0,
                    calories = 262,
                    proteinGrams = 12.0,
                    carbsGrams = 40.0,
                    fatGrams = 6.0,
                    ingredients = "Steamed Rice, Yellow Moong Dal, Mixed Vegetables, Turmeric",
                    portionSizes = "Steamed Rice (1 cup), Mixed Vegetables (1 katori), Moong Dal (1 katori)",
                    imageUri = "res:khichdi",
                    isVeg = true,
                    mealSlot = "Lunch"
                ),
                FoodItemEntity(
                    name = "Low-Fat Curd (Without Sugar)",
                    categoryName = "Liver Diet",
                    description = "Cooling unsweetened low-fat curd supporting gut flora and hepatic recovery.",
                    priceInr = 60.0,
                    calories = 111,
                    proteinGrams = 6.0,
                    carbsGrams = 15.0,
                    fatGrams = 3.0,
                    ingredients = "Low-Fat Skimmed Curd",
                    portionSizes = "Low-Fat Curd (150 g, without sugar)",
                    imageUri = "res:juice_bowl",
                    isVeg = true,
                    mealSlot = "Evening Snacks"
                ),
                FoodItemEntity(
                    name = "Chapati & Boiled Vegetables",
                    categoryName = "Liver Diet",
                    description = "Soft phulka chapatis served with mildly seasoned steamed vegetables for light liver workload.",
                    priceInr = 130.0,
                    calories = 205,
                    proteinGrams = 10.0,
                    carbsGrams = 30.0,
                    fatGrams = 5.0,
                    ingredients = "Whole Wheat Chapati, Boiled Carrot, Beans, Bottle Gourd",
                    portionSizes = "2 Chapati, Boiled Vegetables (1 bowl)",
                    imageUri = "res:diabetic_thali",
                    isVeg = true,
                    mealSlot = "Dinner"
                ),

                // 5. Cardiac Diet
                FoodItemEntity(
                    name = "Oats Porridge with Berries & Skim Milk",
                    categoryName = "Cardiac Diet",
                    description = "Beta-glucan rich oats cooked in fat-free skim milk topped with heart-protective berries.",
                    priceInr = 115.0,
                    calories = 205,
                    proteinGrams = 10.0,
                    carbsGrams = 30.0,
                    fatGrams = 5.0,
                    ingredients = "Rolled Oats, Fresh Berries, Skim Milk",
                    portionSizes = "Oats Porridge (1 bowl), Berries (¼ cup), Skim Milk (150 ml)",
                    imageUri = "res:juice_bowl",
                    isVeg = true,
                    mealSlot = "Breakfast"
                ),
                FoodItemEntity(
                    name = "Brown Rice, Dal & Mixed Vegetables",
                    categoryName = "Cardiac Diet",
                    description = "Cholesterol-free high-fiber Indian lunch with brown rice, comforting dal, and low-sodium vegetables.",
                    priceInr = 160.0,
                    calories = 288,
                    proteinGrams = 14.0,
                    carbsGrams = 40.0,
                    fatGrams = 8.0,
                    ingredients = "Brown Rice, Yellow Dal, Mixed Vegetables, Garlic, Herbs",
                    portionSizes = "Brown Rice (¾ cup), Dal (1 katori), Mixed Vegetables (1 katori)",
                    imageUri = "res:diabetic_thali",
                    isVeg = true,
                    mealSlot = "Lunch"
                ),
                FoodItemEntity(
                    name = "Sprouts Salad / Unsalted Nuts",
                    categoryName = "Cardiac Diet",
                    description = "Crunchy moong sprouts salad with heart-healthy unsalted walnuts and almonds.",
                    priceInr = 75.0,
                    calories = 142,
                    proteinGrams = 7.0,
                    carbsGrams = 15.0,
                    fatGrams = 6.0,
                    ingredients = "Moong Sprouts, Tomato, Lemon, Unsalted Almonds & Walnuts",
                    portionSizes = "Sprouts Salad (1 small bowl) / Unsalted Nuts (15 g)",
                    imageUri = "res:diabetic_thali",
                    isVeg = true,
                    mealSlot = "Evening Snacks"
                ),
                FoodItemEntity(
                    name = "Grilled Fish / Chicken & Steamed Vegetables",
                    categoryName = "Cardiac Diet",
                    description = "Omega-rich grilled fish or lean chicken breast with lightly herbed steamed greens.",
                    priceInr = 185.0,
                    calories = 223,
                    proteinGrams = 20.0,
                    carbsGrams = 20.0,
                    fatGrams = 7.0,
                    ingredients = "Grilled Fish / Lean Chicken, Broccoli, Beans, Carrots, Lemon Pepper",
                    portionSizes = "Grilled Fish / Chicken (90 g), Steamed Vegetables (1.5 cups)",
                    imageUri = "res:hero_kitchen",
                    isVeg = false,
                    mealSlot = "Dinner"
                ),

                // 6. Postnatal Mother Diet
                FoodItemEntity(
                    name = "Oats, Milk & Fresh Fruits Bowl",
                    categoryName = "Postnatal Mother Diet",
                    description = "Nourishing galactagogue-friendly warm oats with calcium-rich milk and seasonal fruits.",
                    priceInr = 120.0,
                    calories = 251,
                    proteinGrams = 12.0,
                    carbsGrams = 35.0,
                    fatGrams = 7.0,
                    ingredients = "Rolled Oats, Toned Milk, Apple, Banana, Pomegranate",
                    portionSizes = "Oats (½ cup), Milk (200 ml), Mixed Fruits (½ cup)",
                    imageUri = "res:juice_bowl",
                    isVeg = true,
                    mealSlot = "Breakfast"
                ),
                FoodItemEntity(
                    name = "Brown Rice, Dal & Vegetables Thali",
                    categoryName = "Postnatal Mother Diet",
                    description = "Restorative postpartum midday meal rich in plant protein, iron, and dietary fiber.",
                    priceInr = 170.0,
                    calories = 342,
                    proteinGrams = 18.0,
                    carbsGrams = 45.0,
                    fatGrams = 10.0,
                    ingredients = "Brown Rice, Toor & Moong Dal, Spinach & Seasonal Vegetables, Ajwain",
                    portionSizes = "Brown Rice (1 cup), Dal (1 bowl), Vegetables (1 bowl)",
                    imageUri = "res:diabetic_thali",
                    isVeg = true,
                    mealSlot = "Lunch"
                ),
                FoodItemEntity(
                    name = "Sprouts & Paneer Salad",
                    categoryName = "Postnatal Mother Diet",
                    description = "High-protein, calcium-boosting evening snack combining steamed sprouts with soft paneer cubes.",
                    priceInr = 80.0,
                    calories = 137,
                    proteinGrams = 8.0,
                    carbsGrams = 15.0,
                    fatGrams = 5.0,
                    ingredients = "Steamed Moong Sprouts, Fresh Paneer Cubes, Cucumber, Roasted Jeera",
                    portionSizes = "Sprouts / Paneer Salad (1 bowl, 120 g)",
                    imageUri = "res:diabetic_thali",
                    isVeg = true,
                    mealSlot = "Evening Snacks"
                ),
                FoodItemEntity(
                    name = "Chapati, Sabzi & Curd",
                    categoryName = "Postnatal Mother Diet",
                    description = "Warm comforting whole-wheat chapatis with mild home-style sabzi and probiotic curd.",
                    priceInr = 145.0,
                    calories = 268,
                    proteinGrams = 14.0,
                    carbsGrams = 35.0,
                    fatGrams = 8.0,
                    ingredients = "Whole Wheat Chapati, Mild Seasonal Sabzi, Fresh Curd",
                    portionSizes = "2 Chapati, Sabzi (1 bowl), Curd (½ cup)",
                    imageUri = "res:hero_kitchen",
                    isVeg = true,
                    mealSlot = "Dinner"
                ),

                // 7. Pregnant Women Diet
                FoodItemEntity(
                    name = "Whole Grain Porridge, Milk & Fruits",
                    categoryName = "Pregnant Women Diet",
                    description = "Folate and calcium-enriched whole grain porridge cooked in milk with fresh vitamin-rich fruits.",
                    priceInr = 120.0,
                    calories = 231,
                    proteinGrams = 12.0,
                    carbsGrams = 30.0,
                    fatGrams = 7.0,
                    ingredients = "Whole Grain Dalia/Oats, Milk, Fresh Fruits",
                    portionSizes = "Whole Grain Porridge (1 bowl), Milk (180 ml), Fruits (½ cup)",
                    imageUri = "res:juice_bowl",
                    isVeg = true,
                    mealSlot = "Breakfast"
                ),
                FoodItemEntity(
                    name = "Brown Rice / Chapati, Dal & Green Vegetables",
                    categoryName = "Pregnant Women Diet",
                    description = "Balanced maternal lunch loaded with iron-rich leafy greens, protein dal, and complex grains.",
                    priceInr = 165.0,
                    calories = 334,
                    proteinGrams = 16.0,
                    carbsGrams = 45.0,
                    fatGrams = 10.0,
                    ingredients = "Brown Rice / Chapati, Yellow Dal, Palak & Methi Green Vegetables",
                    portionSizes = "Brown Rice (¾ cup) or 2 Chapati, Dal (1 bowl), Green Vegetables (1 bowl)",
                    imageUri = "res:diabetic_thali",
                    isVeg = true,
                    mealSlot = "Lunch"
                ),
                FoodItemEntity(
                    name = "Curd & Sprouts Salad",
                    categoryName = "Pregnant Women Diet",
                    description = "Probiotic curd paired with hygienically steamed moong sprouts for healthy fetal growth.",
                    priceInr = 75.0,
                    calories = 137,
                    proteinGrams = 8.0,
                    carbsGrams = 15.0,
                    fatGrams = 5.0,
                    ingredients = "Fresh Curd, Steamed Sprouts, Grated Carrot",
                    portionSizes = "Curd (½ cup), Steamed Sprouts Salad (1 small bowl)",
                    imageUri = "res:diabetic_thali",
                    isVeg = true,
                    mealSlot = "Evening Snacks"
                ),
                FoodItemEntity(
                    name = "Chapati, Paneer / Fish & Vegetables",
                    categoryName = "Pregnant Women Diet",
                    description = "Wholesome dinner supplying DHA/protein from fresh paneer or well-cooked fish and vegetables.",
                    priceInr = 175.0,
                    calories = 248,
                    proteinGrams = 14.0,
                    carbsGrams = 30.0,
                    fatGrams = 8.0,
                    ingredients = "Whole Wheat Chapati, Fresh Paneer / Cooked Fish, Mixed Vegetables",
                    portionSizes = "2 Chapati, Paneer / Fish (60 g), Vegetables (1 bowl)",
                    imageUri = "res:hero_kitchen",
                    isVeg = true,
                    mealSlot = "Dinner"
                ),

                // 8. Orthopedic Patient Diet
                FoodItemEntity(
                    name = "Milk, Oats & Berries Bone-Care Bowl",
                    categoryName = "Orthopedic Patient Diet",
                    description = "High-calcium and protein breakfast supporting fracture healing and bone mineralization.",
                    priceInr = 120.0,
                    calories = 230,
                    proteinGrams = 14.0,
                    carbsGrams = 30.0,
                    fatGrams = 6.0,
                    ingredients = "Fortified Milk, Rolled Oats, Fresh Berries",
                    portionSizes = "Milk (200 ml), Oats (½ cup), Berries (¼ cup)",
                    imageUri = "res:juice_bowl",
                    isVeg = true,
                    mealSlot = "Breakfast"
                ),
                FoodItemEntity(
                    name = "Chapati, Dal & Green Vegetables",
                    categoryName = "Orthopedic Patient Diet",
                    description = "Mineral-rich lunch with green leafy vegetables, whole wheat rotis, and protein-dense dal.",
                    priceInr = 155.0,
                    calories = 296,
                    proteinGrams = 16.0,
                    carbsGrams = 40.0,
                    fatGrams = 8.0,
                    ingredients = "Whole Wheat Chapati, Mixed Dal, Spinach & Green Beans",
                    portionSizes = "2 Chapati, Dal (1 bowl), Green Vegetables (1 bowl)",
                    imageUri = "res:diabetic_thali",
                    isVeg = true,
                    mealSlot = "Lunch"
                ),
                FoodItemEntity(
                    name = "Curd & Roasted Chana",
                    categoryName = "Orthopedic Patient Diet",
                    description = "Calcium-rich curd paired with protein-packed roasted Bengal gram for mid-evening strength.",
                    priceInr = 70.0,
                    calories = 137,
                    proteinGrams = 8.0,
                    carbsGrams = 15.0,
                    fatGrams = 5.0,
                    ingredients = "Fresh Curd, Roasted Chana",
                    portionSizes = "Curd (100 g), Roasted Chana (½ cup)",
                    imageUri = "res:khichdi",
                    isVeg = true,
                    mealSlot = "Evening Snacks"
                ),
                FoodItemEntity(
                    name = "Fish / Chicken / Tofu, Vegetables & Quinoa",
                    categoryName = "Orthopedic Patient Diet",
                    description = "High-protein tissue-repair dinner featuring fish/chicken/tofu, colorful vegetables, and quinoa/rice.",
                    priceInr = 190.0,
                    calories = 272,
                    proteinGrams = 20.0,
                    carbsGrams = 30.0,
                    fatGrams = 8.0,
                    ingredients = "Fish / Chicken / Tofu, Mixed Vegetables, Quinoa or Rice",
                    portionSizes = "Fish/Chicken/Tofu (80 g), Vegetables (1 bowl), Quinoa / Rice (½ cup)",
                    imageUri = "res:hero_kitchen",
                    isVeg = false,
                    mealSlot = "Dinner"
                ),

                // 9. General Diet
                FoodItemEntity(
                    name = "Oats Porridge / Whole Grain Cereal & Milk",
                    categoryName = "General Diet",
                    description = "Wholesome everyday clinical breakfast combining whole grains and warm toned milk.",
                    priceInr = 100.0,
                    calories = 205,
                    proteinGrams = 10.0,
                    carbsGrams = 30.0,
                    fatGrams = 5.0,
                    ingredients = "Oats Porridge / Whole Grain Cereal, Toned Milk",
                    portionSizes = "Oats / Whole Grain Cereal (1 bowl), Milk (180 ml)",
                    imageUri = "res:khichdi",
                    isVeg = true,
                    mealSlot = "Breakfast"
                ),
                FoodItemEntity(
                    name = "Rice or Roti, Dal, Vegetables & Salad",
                    categoryName = "General Diet",
                    description = "Complete Indian clinical wellness thali with rice/roti, tempered dal, seasonal sabzi, and salad.",
                    priceInr = 150.0,
                    calories = 288,
                    proteinGrams = 14.0,
                    carbsGrams = 40.0,
                    fatGrams = 8.0,
                    ingredients = "Rice or Whole Wheat Roti, Dal, Seasonal Vegetables, Fresh Salad",
                    portionSizes = "Rice (¾ cup) or 2 Roti, Dal (1 katori), Vegetables (1 katori), Salad",
                    imageUri = "res:diabetic_thali",
                    isVeg = true,
                    mealSlot = "Lunch"
                ),
                FoodItemEntity(
                    name = "Curd / Buttermilk & Roasted Nuts",
                    categoryName = "General Diet",
                    description = "Refreshing probiotic curd or spiced chaas accompanied by lightly roasted nuts.",
                    priceInr = 70.0,
                    calories = 133,
                    proteinGrams = 7.0,
                    carbsGrams = 15.0,
                    fatGrams = 5.0,
                    ingredients = "Curd / Buttermilk, Roasted Almonds & Cashews",
                    portionSizes = "Curd (100 g) / Buttermilk (1 glass), Roasted Nuts (15 g)",
                    imageUri = "res:juice_bowl",
                    isVeg = true,
                    mealSlot = "Evening Snacks"
                ),
                FoodItemEntity(
                    name = "Chapati, Vegetables / Paneer / Tofu",
                    categoryName = "General Diet",
                    description = "Light and satisfying dinner with whole wheat chapatis and homestyle paneer/tofu & vegetables.",
                    priceInr = 150.0,
                    calories = 239,
                    proteinGrams = 14.0,
                    carbsGrams = 30.0,
                    fatGrams = 7.0,
                    ingredients = "Whole Wheat Chapati, Mixed Vegetables, Paneer / Tofu",
                    portionSizes = "2 Chapati, Vegetables & Paneer / Tofu (1 bowl)",
                    imageUri = "res:hero_kitchen",
                    isVeg = true,
                    mealSlot = "Dinner"
                )
            )
            dao.insertFoods(initialMenu)
        }
    }

    fun observeUser(userId: Long): Flow<UserEntity?> = dao.observeUserById(userId)

    fun observeCart(userId: Long): Flow<List<CartItemWithFood>> = dao.observeCartWithFoods(userId)

    fun observeUserOrders(userId: Long): Flow<List<OrderEntity>> = dao.observeOrdersForUser(userId)

    fun observeUserHospitalOrders(userId: Long): Flow<List<OrderEntity>> = dao.observeHospitalOrdersForUser(userId)

    fun observeUserHospitals(userId: Long): Flow<List<HospitalAccountEntity>> = dao.observeHospitalsForUser(userId)

    fun observeOrderItems(orderId: Long): Flow<List<OrderItemEntity>> = dao.observeOrderItems(orderId)

    suspend fun registerCustomer(
        name: String,
        mobileTenDigits: String,
        email: String,
        password: String
    ): Result<UserEntity> = withContext(Dispatchers.IO) {
        try {
            val cleanMobile = "+91 ${mobileTenDigits.filter { it.isDigit() }.takeLast(10)}"
            if (name.isBlank()) return@withContext Result.failure(IllegalArgumentException("Please enter your full name."))
            if (mobileTenDigits.filter { it.isDigit() }.length != 10) {
                return@withContext Result.failure(IllegalArgumentException("Enter a valid 10-digit Indian mobile number."))
            }
            if (!email.contains("@") || !email.contains(".")) {
                return@withContext Result.failure(IllegalArgumentException("Enter a valid email address."))
            }
            if (password.length < 6) {
                return@withContext Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
            }
            if (dao.getUserByEmail(email.trim()) != null) {
                return@withContext Result.failure(IllegalStateException("An account with this email already exists."))
            }
            if (dao.getUserByMobile(cleanMobile) != null) {
                return@withContext Result.failure(IllegalStateException("An account with this mobile number already exists."))
            }
            val salt = PasswordHasher.generateSalt()
            val hash = PasswordHasher.hashPassword(password, salt)
            // Security guarantee: public registration ALWAYS sets UserRole.CUSTOMER
            val newUser = UserEntity(
                name = name.trim(),
                mobile = cleanMobile,
                email = email.trim().lowercase(),
                passwordHash = hash,
                salt = salt,
                role = UserRole.CUSTOMER.name
            )
            val id = dao.insertUser(newUser)
            val saved = newUser.copy(id = id)
            sessionPrefs.saveSession(id, UserRole.CUSTOMER.name)
            Result.success(saved)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginCustomer(emailOrMobile: String, password: String): Result<UserEntity> =
        withContext(Dispatchers.IO) {
            try {
                val input = emailOrMobile.trim()
                val user = if (input.contains("@")) {
                    dao.getUserByEmail(input)
                } else {
                    val digits = input.filter { it.isDigit() }.takeLast(10)
                    dao.getUserByMobile("+91 $digits")
                }
                if (user == null || user.role != UserRole.CUSTOMER.name) {
                    return@withContext Result.failure(IllegalArgumentException("Invalid customer credentials."))
                }
                if (!PasswordHasher.verifyPassword(password, user.salt, user.passwordHash)) {
                    return@withContext Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
                }
                sessionPrefs.saveSession(user.id, UserRole.CUSTOMER.name)
                Result.success(user)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun setupInitialAdmin(
        name: String,
        mobileTenDigits: String,
        email: String,
        password: String
    ): Result<UserEntity> = withContext(Dispatchers.IO) {
        try {
            if (dao.getAdminCount() > 0) {
                return@withContext Result.failure(IllegalStateException("Administrator account already exists. Please sign in."))
            }
            if (name.isBlank() || !email.contains("@") || password.length < 8) {
                return@withContext Result.failure(IllegalArgumentException("Enter valid name, email, and an 8+ character admin password."))
            }
            val digits = mobileTenDigits.filter { it.isDigit() }.takeLast(10)
            if (digits.length != 10) {
                return@withContext Result.failure(IllegalArgumentException("Enter a valid 10-digit Indian mobile number."))
            }
            if (dao.getUserByEmail(email.trim()) != null) {
                return@withContext Result.failure(IllegalStateException("Email already registered."))
            }
            val salt = PasswordHasher.generateSalt()
            val hash = PasswordHasher.hashPassword(password, salt)
            val admin = UserEntity(
                name = name.trim(),
                mobile = "+91 $digits",
                email = email.trim().lowercase(),
                passwordHash = hash,
                salt = salt,
                role = UserRole.ADMIN.name
            )
            val id = dao.insertUser(admin)
            val saved = admin.copy(id = id)
            sessionPrefs.saveSession(id, UserRole.ADMIN.name)
            Result.success(saved)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginAdmin(email: String, password: String): Result<UserEntity> =
        withContext(Dispatchers.IO) {
            try {
                val user = dao.getUserByEmail(email.trim())
                if (user == null || user.role != UserRole.ADMIN.name) {
                    return@withContext Result.failure(SecurityException("Unauthorized: Administrator privileges required."))
                }
                if (!PasswordHasher.verifyPassword(password, user.salt, user.passwordHash)) {
                    return@withContext Result.failure(SecurityException("Invalid administrator password."))
                }
                sessionPrefs.saveSession(user.id, UserRole.ADMIN.name)
                Result.success(user)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun logout() {
        sessionPrefs.clearSession()
    }

    suspend fun updateCustomerProfile(user: UserEntity) = withContext(Dispatchers.IO) {
        dao.updateUser(user)
    }

    // Cart Operations
    suspend fun addToCart(userId: Long, foodId: Long, delta: Int = 1) = withContext(Dispatchers.IO) {
        val existing = dao.getCartItem(userId, foodId)
        if (existing == null) {
            if (delta > 0) {
                dao.insertCartItem(CartItemEntity(userId = userId, foodId = foodId, quantity = delta))
            }
        } else {
            val newQty = existing.quantity + delta
            if (newQty <= 0) {
                dao.deleteCartItemById(existing.id)
            } else {
                dao.updateCartItem(existing.copy(quantity = newQty))
            }
        }
    }

    suspend fun removeCartItem(cartItemId: Long) = withContext(Dispatchers.IO) {
        dao.deleteCartItemById(cartItemId)
    }

    suspend fun placeOrder(
        user: UserEntity,
        cartItems: List<CartItemWithFood>,
        hospitalName: String,
        ward: String,
        roomNumber: String,
        bedNumber: String,
        deliveryAddress: String,
        city: String,
        state: String,
        pinCode: String,
        deliveryTimeSlot: String,
        deliveryInstructions: String,
        promoCode: String,
        paymentMethod: PaymentMethod,
        gatewayConfirmed: Boolean,
        gatewayTxnRef: String
    ): Result<OrderEntity> = withContext(Dispatchers.IO) {
        try {
            if (cartItems.isEmpty()) {
                return@withContext Result.failure(IllegalStateException("Your cart is empty."))
            }
            if (pinCode.filter { it.isDigit() }.length != 6) {
                return@withContext Result.failure(IllegalArgumentException("Enter a valid 6-digit Indian PIN code."))
            }
            if (paymentMethod.isOnlineGateway && !gatewayConfirmed) {
                return@withContext Result.failure(IllegalStateException("Payment has not been confirmed by the gateway yet."))
            }

            val settings = dao.getKitchenSettings() ?: KitchenSettingsEntity()
            val subtotal = cartItems.sumOf { it.food.priceInr * it.cartItem.quantity }
            val deliveryCharge = if (subtotal >= settings.freeDeliveryAboveInr) 0.0 else settings.deliveryChargeInr
            val discount = if (promoCode.isNotBlank() &&
                promoCode.equals(settings.activeOfferCode, ignoreCase = true) &&
                settings.activeOfferDiscountPercent > 0
            ) {
                (subtotal * settings.activeOfferDiscountPercent) / 100.0
            } else 0.0
            val total = (subtotal + deliveryCharge - discount).coerceAtLeast(0.0)
            val summary = cartItems.joinToString(", ") { "${it.food.name} x${it.cartItem.quantity}" }
            val orderCode = "NC-${(100000..999999).random()}"

            val paymentStatus = when {
                !paymentMethod.isOnlineGateway -> PaymentStatus.PENDING_COD
                gatewayConfirmed -> PaymentStatus.CONFIRMED
                else -> PaymentStatus.AWAITING_GATEWAY
            }

            val order = OrderEntity(
                orderCode = orderCode,
                userId = user.id,
                customerName = user.name,
                customerMobile = user.mobile,
                orderType = "PATIENT",
                hospitalName = hospitalName.trim(),
                ward = ward.trim(),
                roomNumber = roomNumber.trim(),
                bedNumber = bedNumber.trim(),
                deliveryAddress = deliveryAddress.trim(),
                city = city.trim(),
                state = state.trim(),
                pinCode = pinCode.trim(),
                deliveryTimeSlot = deliveryTimeSlot,
                deliveryInstructions = deliveryInstructions.trim(),
                subtotalInr = subtotal,
                deliveryChargeInr = deliveryCharge,
                discountInr = discount,
                promoCode = if (discount > 0) settings.activeOfferCode else "",
                totalInr = total,
                paymentMethod = paymentMethod.label,
                paymentStatus = paymentStatus,
                gatewayTxnRef = gatewayTxnRef,
                status = OrderStatus.NEW.label,
                itemsSummary = summary
            )

            val orderId = dao.insertOrder(order)
            dao.insertOrderItems(
                cartItems.map {
                    OrderItemEntity(
                        orderId = orderId,
                        foodId = it.food.id,
                        foodName = it.food.name,
                        quantity = it.cartItem.quantity,
                        unitPriceInr = it.food.priceInr
                    )
                }
            )
            dao.clearCartForUser(user.id)
            Result.success(order.copy(id = orderId))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Hospital Accounts & Bulk Patient Meal Ordering
    suspend fun registerHospitalAccount(
        userId: Long,
        hospitalName: String,
        registrationCode: String,
        contactPerson: String,
        mobileTenDigits: String,
        email: String,
        address: String,
        city: String,
        state: String,
        pinCode: String,
        activeBeds: Int
    ): Result<HospitalAccountEntity> = withContext(Dispatchers.IO) {
        try {
            if (hospitalName.isBlank() || registrationCode.isBlank()) {
                return@withContext Result.failure(IllegalArgumentException("Hospital name and registration ID are required."))
            }
            if (mobileTenDigits.filter { it.isDigit() }.length != 10) {
                return@withContext Result.failure(IllegalArgumentException("Enter a valid 10-digit Indian phone number."))
            }
            if (pinCode.filter { it.isDigit() }.length != 6) {
                return@withContext Result.failure(IllegalArgumentException("Enter a valid 6-digit Indian PIN code."))
            }
            val hospital = HospitalAccountEntity(
                ownerUserId = userId,
                hospitalName = hospitalName.trim(),
                registrationCode = registrationCode.trim().uppercase(),
                contactPerson = contactPerson.trim(),
                mobile = "+91 ${mobileTenDigits.filter { it.isDigit() }.takeLast(10)}",
                email = email.trim().lowercase(),
                address = address.trim(),
                city = city.trim(),
                state = state.trim(),
                pinCode = pinCode.trim(),
                activeBeds = activeBeds,
                isVerified = true
            )
            val id = dao.insertHospital(hospital)
            Result.success(hospital.copy(id = id))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    data class PatientMealRow(
        val patientName: String,
        val ward: String,
        val bedNumber: String,
        val dietCategory: String,
        val food: FoodItemEntity,
        val quantity: Int = 1
    )

    suspend fun placeHospitalBulkOrder(
        user: UserEntity,
        hospital: HospitalAccountEntity,
        patientRows: List<PatientMealRow>,
        mealSchedule: String,
        deliveryInstructions: String,
        paymentMethod: PaymentMethod,
        gatewayConfirmed: Boolean,
        gatewayTxnRef: String
    ): Result<OrderEntity> = withContext(Dispatchers.IO) {
        try {
            if (patientRows.isEmpty()) {
                return@withContext Result.failure(IllegalStateException("Add at least one patient meal row."))
            }
            if (paymentMethod.isOnlineGateway && !gatewayConfirmed) {
                return@withContext Result.failure(IllegalStateException("Payment gateway confirmation required."))
            }
            val subtotal = patientRows.sumOf { it.food.priceInr * it.quantity }
            val orderCode = "NCH-${(100000..999999).random()}"
            val patientNamesSummary = patientRows.joinToString(" | ") {
                "${it.patientName} (${it.ward}/Bed ${it.bedNumber} - ${it.dietCategory})"
            }
            val itemsSummary = patientRows.joinToString(", ") {
                "${it.food.name} x${it.quantity} [${it.patientName}]"
            }
            val paymentStatus = if (paymentMethod.isOnlineGateway) PaymentStatus.CONFIRMED else PaymentStatus.PENDING_COD

            val order = OrderEntity(
                orderCode = orderCode,
                userId = user.id,
                customerName = "${hospital.hospitalName} (${hospital.contactPerson})",
                customerMobile = hospital.mobile,
                orderType = "HOSPITAL_BULK",
                hospitalName = hospital.hospitalName,
                ward = patientRows.map { it.ward }.distinct().joinToString(", "),
                roomNumber = "Bulk Ward Dispatch",
                bedNumber = patientRows.map { it.bedNumber }.distinct().joinToString(", "),
                patientNames = patientNamesSummary,
                mealSchedule = mealSchedule,
                deliveryAddress = hospital.address,
                city = hospital.city,
                state = hospital.state,
                pinCode = hospital.pinCode,
                deliveryTimeSlot = when (mealSchedule) {
                    "Breakfast" -> "07:30 AM - 08:30 AM"
                    "Lunch" -> "12:00 PM - 01:00 PM"
                    else -> "07:00 PM - 08:00 PM"
                },
                deliveryInstructions = deliveryInstructions.trim(),
                subtotalInr = subtotal,
                deliveryChargeInr = 0.0,
                discountInr = 0.0,
                totalInr = subtotal,
                paymentMethod = paymentMethod.label,
                paymentStatus = paymentStatus,
                gatewayTxnRef = gatewayTxnRef,
                status = OrderStatus.NEW.label,
                itemsSummary = itemsSummary
            )
            val orderId = dao.insertOrder(order)
            dao.insertOrderItems(
                patientRows.map {
                    OrderItemEntity(
                        orderId = orderId,
                        foodId = it.food.id,
                        foodName = it.food.name,
                        quantity = it.quantity,
                        unitPriceInr = it.food.priceInr,
                        patientTag = "${it.patientName} • ${it.ward} Bed ${it.bedNumber}"
                    )
                }
            )
            Result.success(order.copy(id = orderId))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Admin Food, Category, Order, Hospital, Settings Management (Role-checked)
    private suspend fun requireAdminRole(adminUserId: Long) {
        val user = dao.getUserById(adminUserId)
        if (user == null || user.role != UserRole.ADMIN.name) {
            throw SecurityException("Unauthorized: Admin access verified against database role failed.")
        }
    }

    suspend fun addMultipleToCart(userId: Long, items: List<Pair<Long, Int>>) = withContext(Dispatchers.IO) {
        items.forEach { (foodId, qty) ->
            if (qty > 0) {
                val existing = dao.getCartItem(userId, foodId)
                if (existing == null) {
                    dao.insertCartItem(CartItemEntity(userId = userId, foodId = foodId, quantity = qty))
                } else {
                    dao.updateCartItem(existing.copy(quantity = existing.quantity + qty))
                }
            }
        }
    }

    suspend fun copyPickedImageToInternalStorage(uri: Uri, folder: String = "food_images"): Result<String> = withContext(Dispatchers.IO) {
        try {
            val mimeType = context.contentResolver.getType(uri)?.lowercase() ?: ""
            val ext = when {
                mimeType.contains("svg") -> "svg"
                mimeType.contains("png") -> "png"
                mimeType.contains("webp") -> "webp"
                else -> "jpg"
            }
            val dir = File(context.filesDir, folder).apply { if (!exists()) mkdirs() }
            val destFile = File(dir, "img_${UUID.randomUUID()}.$ext")
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output -> input.copyTo(output) }
            } ?: return@withContext Result.failure(IllegalStateException("Unable to read selected image."))
            Result.success(destFile.absolutePath)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveFoodItem(adminUserId: Long, food: FoodItemEntity): Result<Long> =
        withContext(Dispatchers.IO) {
            try {
                requireAdminRole(adminUserId)
                val updated = food.copy(updatedAt = System.currentTimeMillis())
                val id = if (food.id == 0L) {
                    dao.insertFood(updated)
                } else {
                    dao.updateFood(updated)
                    food.id
                }
                Result.success(id)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun toggleFoodAvailability(adminUserId: Long, foodId: Long, available: Boolean): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                requireAdminRole(adminUserId)
                dao.updateFoodAvailability(foodId, available, System.currentTimeMillis())
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun deleteFoodItem(adminUserId: Long, foodId: Long): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                requireAdminRole(adminUserId)
                dao.deleteFoodById(foodId)
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun saveCategory(adminUserId: Long, category: CategoryEntity): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                requireAdminRole(adminUserId)
                if (category.id == 0L) dao.insertCategory(category) else dao.updateCategory(category)
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun deleteCategory(adminUserId: Long, category: CategoryEntity): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                requireAdminRole(adminUserId)
                dao.deleteCategory(category)
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun updateOrderStatus(adminUserId: Long, orderId: Long, status: OrderStatus): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                requireAdminRole(adminUserId)
                dao.updateOrderStatus(orderId, status.label, System.currentTimeMillis())
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun toggleHospitalVerification(adminUserId: Long, hospitalId: Long, verified: Boolean): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                requireAdminRole(adminUserId)
                dao.updateHospitalVerification(hospitalId, verified)
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun saveKitchenSettings(adminUserId: Long, settings: KitchenSettingsEntity): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                requireAdminRole(adminUserId)
                dao.upsertKitchenSettings(settings)
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun updateAppLogo(adminUserId: Long, logoUri: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                requireAdminRole(adminUserId)
                if (dao.getKitchenSettings() == null) {
                    dao.upsertKitchenSettings(KitchenSettingsEntity(logoUri = logoUri))
                } else {
                    dao.updateLogoUri(logoUri)
                }
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun resetAppLogo(adminUserId: Long): Result<Unit> =
        updateAppLogo(adminUserId, "res:default_logo")
}
