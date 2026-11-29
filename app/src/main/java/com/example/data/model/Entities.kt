package com.example.data.model

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Relation

enum class UserRole {
    CUSTOMER,
    ADMIN
}

enum class OrderStatus(val label: String) {
    NEW("New"),
    ACCEPTED("Accepted"),
    PREPARING("Preparing"),
    READY_FOR_DELIVERY("Ready for Delivery"),
    OUT_FOR_DELIVERY("Out for Delivery"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled");

    companion object {
        fun fromLabel(label: String): OrderStatus =
            entries.firstOrNull { it.label.equals(label, ignoreCase = true) || it.name.equals(label, ignoreCase = true) }
                ?: NEW
    }
}

enum class PaymentMethod(val label: String, val isOnlineGateway: Boolean) {
    UPI("UPI", true),
    GOOGLE_PAY("Google Pay", true),
    PHONEPE("PhonePe", true),
    PAYTM("Paytm", true),
    INDIAN_GATEWAY("Indian Payment Gateway", true),
    CASH_ON_DELIVERY("Cash on Delivery", false)
}

object PaymentStatus {
    const val AWAITING_GATEWAY = "Awaiting Gateway Confirmation"
    const val CONFIRMED = "Confirmed"
    const val PENDING_COD = "Pending (COD)"
    const val FAILED = "Failed"
}

val DIET_MEAL_SLOTS = listOf("Breakfast", "Lunch", "Evening Snacks", "Dinner")

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val mobile: String,
    val email: String,
    val passwordHash: String,
    val salt: String,
    val role: String = UserRole.CUSTOMER.name,
    val hospitalName: String = "",
    val ward: String = "",
    val roomNumber: String = "",
    val bedNumber: String = "",
    val address: String = "",
    val city: String = "Bengaluru",
    val state: String = "Karnataka",
    val pinCode: String = "",
    val dietPreference: String = "Type 1 Diabetes",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val isClinicalDiet: Boolean = true,
    val sortOrder: Int = 0
)

@Entity(tableName = "food_items")
data class FoodItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val categoryName: String,
    val description: String,
    val priceInr: Double,
    val calories: Int,
    val proteinGrams: Double,
    val carbsGrams: Double,
    val fatGrams: Double,
    val ingredients: String,
    val portionSizes: String = "",
    val imageUri: String = "res:khichdi",
    val isAvailable: Boolean = true,
    val isVeg: Boolean = true,
    val mealSlot: String = "Breakfast",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val foodId: Long,
    val quantity: Int = 1,
    val specialNote: String = ""
)

data class CartItemWithFood(
    @Embedded val cartItem: CartItemEntity,
    @Relation(
        parentColumn = "foodId",
        entityColumn = "id"
    )
    val food: FoodItemEntity
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderCode: String,
    val userId: Long,
    val customerName: String,
    val customerMobile: String,
    val orderType: String = "PATIENT", // PATIENT or HOSPITAL_BULK
    val hospitalName: String = "",
    val ward: String = "",
    val roomNumber: String = "",
    val bedNumber: String = "",
    val patientNames: String = "",
    val mealSchedule: String = "Lunch",
    val deliveryAddress: String = "",
    val city: String = "",
    val state: String = "",
    val pinCode: String = "",
    val deliveryTimeSlot: String = "12:30 PM - 01:00 PM",
    val deliveryInstructions: String = "",
    val subtotalInr: Double,
    val deliveryChargeInr: Double,
    val discountInr: Double = 0.0,
    val promoCode: String = "",
    val totalInr: Double,
    val paymentMethod: String,
    val paymentStatus: String,
    val gatewayTxnRef: String = "",
    val status: String = OrderStatus.NEW.label,
    val itemsSummary: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "order_items")
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long,
    val foodId: Long,
    val foodName: String,
    val quantity: Int,
    val unitPriceInr: Double,
    val patientTag: String = ""
)

@Entity(tableName = "hospital_accounts")
data class HospitalAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerUserId: Long,
    val hospitalName: String,
    val registrationCode: String,
    val contactPerson: String,
    val mobile: String,
    val email: String,
    val address: String,
    val city: String,
    val state: String,
    val pinCode: String,
    val activeBeds: Int = 50,
    val isVerified: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "kitchen_settings")
data class KitchenSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val deliveryChargeInr: Double = 30.0,
    val freeDeliveryAboveInr: Double = 399.0,
    val activeOfferCode: String = "CARE10",
    val activeOfferDiscountPercent: Int = 10,
    val activeOfferTitle: String = "10% Off Patient Wellness Meals",
    val kitchenHelpline: String = "+91 80 4568 9200",
    val kitchenEmail: String = "care@nutricloud.in",
    val kitchenAddress: String = "42 Residency Road, Ashok Nagar, Bengaluru, Karnataka - 560025",
    val logoUri: String = "res:default_logo"
)
