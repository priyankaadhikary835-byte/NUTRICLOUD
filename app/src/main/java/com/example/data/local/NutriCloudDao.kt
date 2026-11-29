package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.model.CartItemEntity
import com.example.data.model.CartItemWithFood
import com.example.data.model.CategoryEntity
import com.example.data.model.FoodItemEntity
import com.example.data.model.HospitalAccountEntity
import com.example.data.model.KitchenSettingsEntity
import com.example.data.model.OrderEntity
import com.example.data.model.OrderItemEntity
import com.example.data.model.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NutriCloudDao {

    // Users & Auth
    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE mobile = :mobile LIMIT 1")
    suspend fun getUserByMobile(mobile: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeUserById(id: Long): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Long): UserEntity?

    @Query("SELECT COUNT(*) FROM users WHERE role = 'ADMIN'")
    fun observeAdminCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM users WHERE role = 'ADMIN'")
    suspend fun getAdminCount(): Int

    @Query("SELECT * FROM users WHERE role = 'CUSTOMER' ORDER BY createdAt DESC")
    fun observeAllCustomers(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity)

    // Categories
    @Query("SELECT * FROM categories ORDER BY sortOrder ASC, name ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE LOWER(name) = LOWER(:name) LIMIT 1")
    suspend fun getCategoryByName(name: String): CategoryEntity?

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun getCategoryCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: CategoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<CategoryEntity>)

    @Update
    suspend fun updateCategory(category: CategoryEntity)

    @Delete
    suspend fun deleteCategory(category: CategoryEntity)

    @Query("DELETE FROM categories")
    suspend fun deleteAllCategories()

    // Food Menu
    @Query("SELECT * FROM food_items ORDER BY updatedAt DESC, name ASC")
    fun observeAllFoods(): Flow<List<FoodItemEntity>>

    @Query("SELECT * FROM food_items WHERE isAvailable = 1 ORDER BY name ASC")
    fun observeAvailableFoods(): Flow<List<FoodItemEntity>>

    @Query("SELECT * FROM food_items WHERE id = :foodId LIMIT 1")
    suspend fun getFoodById(foodId: Long): FoodItemEntity?

    @Query("SELECT COUNT(*) FROM food_items")
    suspend fun getFoodCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFood(food: FoodItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoods(foods: List<FoodItemEntity>)

    @Update
    suspend fun updateFood(food: FoodItemEntity)

    @Query("UPDATE food_items SET isAvailable = :isAvailable, updatedAt = :updatedAt WHERE id = :foodId")
    suspend fun updateFoodAvailability(foodId: Long, isAvailable: Boolean, updatedAt: Long)

    @Query("DELETE FROM food_items WHERE id = :foodId")
    suspend fun deleteFoodById(foodId: Long)

    @Query("DELETE FROM food_items")
    suspend fun deleteAllFoods()

    // Cart
    @Transaction
    @Query("SELECT * FROM cart_items WHERE userId = :userId ORDER BY id ASC")
    fun observeCartWithFoods(userId: Long): Flow<List<CartItemWithFood>>

    @Query("SELECT * FROM cart_items WHERE userId = :userId AND foodId = :foodId LIMIT 1")
    suspend fun getCartItem(userId: Long, foodId: Long): CartItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartItem(item: CartItemEntity): Long

    @Update
    suspend fun updateCartItem(item: CartItemEntity)

    @Query("DELETE FROM cart_items WHERE id = :cartItemId")
    suspend fun deleteCartItemById(cartItemId: Long)

    @Query("DELETE FROM cart_items WHERE userId = :userId")
    suspend fun clearCartForUser(userId: Long)

    // Orders
    @Query("SELECT * FROM orders WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeOrdersForUser(userId: Long): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE orderType = 'HOSPITAL_BULK' AND userId = :userId ORDER BY createdAt DESC")
    fun observeHospitalOrdersForUser(userId: Long): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun observeAllOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE id = :orderId LIMIT 1")
    fun observeOrderById(orderId: Long): Flow<OrderEntity?>

    @Query("SELECT * FROM order_items WHERE orderId = :orderId")
    fun observeOrderItems(orderId: Long): Flow<List<OrderItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderItems(items: List<OrderItemEntity>)

    @Query("UPDATE orders SET status = :status, updatedAt = :updatedAt WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: Long, status: String, updatedAt: Long)

    @Query("UPDATE orders SET paymentStatus = :paymentStatus, gatewayTxnRef = :txnRef, updatedAt = :updatedAt WHERE id = :orderId")
    suspend fun updateOrderPayment(orderId: Long, paymentStatus: String, txnRef: String, updatedAt: Long)

    // Hospitals
    @Query("SELECT * FROM hospital_accounts ORDER BY createdAt DESC")
    fun observeAllHospitals(): Flow<List<HospitalAccountEntity>>

    @Query("SELECT * FROM hospital_accounts WHERE ownerUserId = :userId ORDER BY createdAt DESC")
    fun observeHospitalsForUser(userId: Long): Flow<List<HospitalAccountEntity>>

    @Query("SELECT COUNT(*) FROM hospital_accounts")
    suspend fun getHospitalCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHospital(hospital: HospitalAccountEntity): Long

    @Update
    suspend fun updateHospital(hospital: HospitalAccountEntity)

    @Query("UPDATE hospital_accounts SET isVerified = :verified WHERE id = :hospitalId")
    suspend fun updateHospitalVerification(hospitalId: Long, verified: Boolean)

    // Kitchen Settings
    @Query("SELECT * FROM kitchen_settings WHERE id = 1 LIMIT 1")
    fun observeKitchenSettings(): Flow<KitchenSettingsEntity?>

    @Query("SELECT * FROM kitchen_settings WHERE id = 1 LIMIT 1")
    suspend fun getKitchenSettings(): KitchenSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertKitchenSettings(settings: KitchenSettingsEntity)

    @Query("UPDATE kitchen_settings SET logoUri = :logoUri WHERE id = 1")
    suspend fun updateLogoUri(logoUri: String)
}
