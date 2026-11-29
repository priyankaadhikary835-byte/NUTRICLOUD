package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.CartItemWithFood
import com.example.data.model.CategoryEntity
import com.example.data.model.FoodItemEntity
import com.example.data.model.HospitalAccountEntity
import com.example.data.model.KitchenSettingsEntity
import com.example.data.model.OrderEntity
import com.example.data.model.PaymentMethod
import com.example.data.model.UserEntity
import com.example.data.repository.NutriCloudRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MenuFilterState(
    val searchQuery: String = "",
    val selectedCategory: String = "All",
    val vegOnly: Boolean = false,
    val selectedMealSlot: String = "All"
)

class CustomerViewModel(
    private val repository: NutriCloudRepository,
    private val userId: Long
) : ViewModel() {

    val user: StateFlow<UserEntity?> = repository.observeUser(userId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val categories: StateFlow<List<CategoryEntity>> = repository.categoriesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAvailableFoods: StateFlow<List<FoodItemEntity>> = repository.availableFoodsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _filterState = MutableStateFlow(MenuFilterState())
    val filterState: StateFlow<MenuFilterState> = _filterState.asStateFlow()

    val filteredFoods: StateFlow<List<FoodItemEntity>> = combine(
        allAvailableFoods,
        _filterState
    ) { foods, filter ->
        foods.filter { item ->
            val matchesQuery = filter.searchQuery.isBlank() ||
                item.name.contains(filter.searchQuery, ignoreCase = true) ||
                item.description.contains(filter.searchQuery, ignoreCase = true) ||
                item.ingredients.contains(filter.searchQuery, ignoreCase = true) ||
                item.categoryName.contains(filter.searchQuery, ignoreCase = true)
            val matchesCategory = filter.selectedCategory == "All" ||
                item.categoryName.equals(filter.selectedCategory, ignoreCase = true)
            val matchesVeg = !filter.vegOnly || item.isVeg
            val matchesSlot = filter.selectedMealSlot == "All" ||
                item.mealSlot.equals(filter.selectedMealSlot, ignoreCase = true) ||
                item.mealSlot.equals("All Day", ignoreCase = true)
            matchesQuery && matchesCategory && matchesVeg && matchesSlot
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartItems: StateFlow<List<CartItemWithFood>> = repository.observeCart(userId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orders: StateFlow<List<OrderEntity>> = repository.observeUserOrders(userId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hospitalOrders: StateFlow<List<OrderEntity>> = repository.observeUserHospitalOrders(userId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hospitals: StateFlow<List<HospitalAccountEntity>> = repository.observeUserHospitals(userId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val kitchenSettings: StateFlow<KitchenSettingsEntity> = repository.kitchenSettingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), KitchenSettingsEntity())

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _lastPlacedOrder = MutableStateFlow<OrderEntity?>(null)
    val lastPlacedOrder: StateFlow<OrderEntity?> = _lastPlacedOrder.asStateFlow()

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun clearLastPlacedOrder() {
        _lastPlacedOrder.value = null
    }

    fun setSearchQuery(query: String) {
        _filterState.value = _filterState.value.copy(searchQuery = query)
    }

    fun setSelectedCategory(category: String) {
        _filterState.value = _filterState.value.copy(selectedCategory = category)
    }

    fun setVegOnly(vegOnly: Boolean) {
        _filterState.value = _filterState.value.copy(vegOnly = vegOnly)
    }

    fun setMealSlot(slot: String) {
        _filterState.value = _filterState.value.copy(selectedMealSlot = slot)
    }

    fun addToCart(foodId: Long, delta: Int = 1) {
        viewModelScope.launch {
            repository.addToCart(userId, foodId, delta)
            if (delta > 0) {
                _feedbackMessage.value = "Added to cart"
            }
        }
    }

    fun addDailyPackageToCart(items: List<Pair<Long, Int>>) {
        if (items.isEmpty()) {
            _feedbackMessage.value = "Select at least one meal to add."
            return
        }
        viewModelScope.launch {
            repository.addMultipleToCart(userId, items)
            _feedbackMessage.value = "Complete daily meal package added to cart"
        }
    }

    fun removeFromCart(cartItemId: Long) {
        viewModelScope.launch {
            repository.removeCartItem(cartItemId)
        }
    }

    fun updateProfile(updated: UserEntity) {
        viewModelScope.launch {
            repository.updateCustomerProfile(updated)
            _feedbackMessage.value = "Profile & hospital bed details saved."
        }
    }

    fun placePatientOrder(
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
    ) {
        val currentUser = user.value ?: return
        val items = cartItems.value
        viewModelScope.launch {
            val result = repository.placeOrder(
                user = currentUser,
                cartItems = items,
                hospitalName = hospitalName,
                ward = ward,
                roomNumber = roomNumber,
                bedNumber = bedNumber,
                deliveryAddress = deliveryAddress,
                city = city,
                state = state,
                pinCode = pinCode,
                deliveryTimeSlot = deliveryTimeSlot,
                deliveryInstructions = deliveryInstructions,
                promoCode = promoCode,
                paymentMethod = paymentMethod,
                gatewayConfirmed = gatewayConfirmed,
                gatewayTxnRef = gatewayTxnRef
            )
            result.fold(
                onSuccess = { order ->
                    _lastPlacedOrder.value = order
                    _feedbackMessage.value = "Order ${order.orderCode} confirmed!"
                },
                onFailure = { err ->
                    _feedbackMessage.value = err.message ?: "Unable to place order."
                }
            )
        }
    }

    fun registerHospital(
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
    ) {
        viewModelScope.launch {
            val result = repository.registerHospitalAccount(
                userId = userId,
                hospitalName = hospitalName,
                registrationCode = registrationCode,
                contactPerson = contactPerson,
                mobileTenDigits = mobileTenDigits,
                email = email,
                address = address,
                city = city,
                state = state,
                pinCode = pinCode,
                activeBeds = activeBeds
            )
            _feedbackMessage.value = result.fold(
                onSuccess = { "Hospital ${it.hospitalName} registered." },
                onFailure = { it.message ?: "Hospital registration failed." }
            )
        }
    }

    fun placeHospitalBulkOrder(
        hospital: HospitalAccountEntity,
        patientRows: List<NutriCloudRepository.PatientMealRow>,
        mealSchedule: String,
        deliveryInstructions: String,
        paymentMethod: PaymentMethod,
        gatewayConfirmed: Boolean,
        gatewayTxnRef: String,
        onComplete: (OrderEntity?) -> Unit
    ) {
        val currentUser = user.value ?: return
        viewModelScope.launch {
            val result = repository.placeHospitalBulkOrder(
                user = currentUser,
                hospital = hospital,
                patientRows = patientRows,
                mealSchedule = mealSchedule,
                deliveryInstructions = deliveryInstructions,
                paymentMethod = paymentMethod,
                gatewayConfirmed = gatewayConfirmed,
                gatewayTxnRef = gatewayTxnRef
            )
            result.fold(
                onSuccess = {
                    _feedbackMessage.value = "Bulk order ${it.orderCode} placed for ${patientRows.size} patients."
                    onComplete(it)
                },
                onFailure = {
                    _feedbackMessage.value = it.message ?: "Bulk order failed."
                    onComplete(null)
                }
            )
        }
    }

    class Factory(
        private val repository: NutriCloudRepository,
        private val userId: Long
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CustomerViewModel(repository, userId) as T
        }
    }
}
