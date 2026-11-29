package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.NutriCloudDatabase
import com.example.data.local.SessionPreferences
import com.example.data.model.DIET_MEAL_SLOTS
import com.example.data.repository.NutriCloudRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: NutriCloudDatabase
    private lateinit var repository: NutriCloudRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, NutriCloudDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = NutriCloudRepository(context, db.dao(), SessionPreferences(context))
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `brand name matches NUTRICLOUD`() {
        val appName = context.getString(R.string.app_name)
        assertEquals("NUTRICLOUD", appName)
    }

    @Test
    fun `seeds all 9 permanent diet categories with 4 meals each and exact daily nutrition`() = runBlocking {
        repository.ensureSeedData()

        val categories = repository.categoriesFlow.first()
        val expectedNames = listOf(
            "Type 1 Diabetes",
            "Type 2 Diabetes",
            "Renal Diet",
            "Liver Diet",
            "Cardiac Diet",
            "Postnatal Mother Diet",
            "Pregnant Women Diet",
            "Orthopedic Patient Diet",
            "General Diet"
        )
        assertEquals(expectedNames, categories.map { it.name })

        val foods = repository.allFoodsFlow.first()
        assertEquals(36, foods.size)

        expectedNames.forEach { catName ->
            val catFoods = foods.filter { it.categoryName == catName }
            assertEquals("Expected 4 meals for $catName", 4, catFoods.size)
            assertEquals(DIET_MEAL_SLOTS.toSet(), catFoods.map { it.mealSlot }.toSet())
            assertTrue(catFoods.all { it.portionSizes.isNotBlank() && it.priceInr > 0.0 })
        }

        val type1Foods = foods.filter { it.categoryName == "Type 1 Diabetes" }
        assertEquals(764, type1Foods.sumOf { it.calories })
        assertEquals(53.0, type1Foods.sumOf { it.proteinGrams }, 0.01)
        assertEquals(77.0, type1Foods.sumOf { it.carbsGrams }, 0.01)
        assertEquals(27.0, type1Foods.sumOf { it.fatGrams }, 0.01)
    }

    @Test
    fun `only verified admin can update and reset global logo and customer can add full daily package`() = runBlocking {
        repository.ensureSeedData()

        val adminResult = repository.setupInitialAdmin("Dr. Admin", "9876500001", "admin@nutricloud.in", "AdminPass123")
        assertTrue(adminResult.isSuccess)
        val admin = adminResult.getOrThrow()

        val customerResult = repository.registerCustomer("Ananya Rao", "9876543210", "ananya@example.in", "pass1234")
        assertTrue(customerResult.isSuccess)
        val customer = customerResult.getOrThrow()

        // Non-admin must be blocked from updating logo
        val blockedLogoUpdate = repository.updateAppLogo(customer.id, "/tmp/custom_logo.svg")
        assertTrue(blockedLogoUpdate.isFailure)

        // Admin updates logo globally
        val allowedLogoUpdate = repository.updateAppLogo(admin.id, "/tmp/custom_logo.svg")
        assertTrue(allowedLogoUpdate.isSuccess)
        assertEquals("/tmp/custom_logo.svg", repository.kitchenSettingsFlow.first().logoUri)

        // Admin resets back to default logo
        val resetResult = repository.resetAppLogo(admin.id)
        assertTrue(resetResult.isSuccess)
        assertEquals("res:default_logo", repository.kitchenSettingsFlow.first().logoUri)

        // Customer adds complete daily meal package for Cardiac Diet
        val cardiacMeals = repository.availableFoodsFlow.first().filter { it.categoryName == "Cardiac Diet" }
        repository.addMultipleToCart(customer.id, cardiacMeals.map { it.id to 1 })
        val cart = repository.observeCart(customer.id).first()
        assertEquals(4, cart.size)
    }
}
