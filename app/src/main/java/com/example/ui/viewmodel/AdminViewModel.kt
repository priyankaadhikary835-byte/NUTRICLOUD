package com.example.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.CategoryEntity
import com.example.data.model.FoodItemEntity
import com.example.data.model.HospitalAccountEntity
import com.example.data.model.KitchenSettingsEntity
import com.example.data.model.OrderEntity
import com.example.data.model.OrderStatus
import com.example.data.model.UserEntity
import com.example.data.repository.NutriCloudRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminViewModel(
    private val repository: NutriCloudRepository,
    private val adminUserId: Long
) : ViewModel() {

    val adminUser: StateFlow<UserEntity?> = repository.observeUser(adminUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allFoods: StateFlow<List<FoodItemEntity>> = repository.allFoodsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categories: StateFlow<List<CategoryEntity>> = repository.categoriesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOrders: StateFlow<List<OrderEntity>> = repository.allOrdersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customers: StateFlow<List<UserEntity>> = repository.allCustomersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hospitals: StateFlow<List<HospitalAccountEntity>> = repository.allHospitalsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val kitchenSettings: StateFlow<KitchenSettingsEntity> = repository.kitchenSettingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), KitchenSettingsEntity())

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    suspend fun persistPickedImage(uri: Uri): String? {
        return repository.copyPickedImageToInternalStorage(uri, "food_images").getOrNull()
    }

    suspend fun persistPickedLogo(uri: Uri): String? {
        return repository.copyPickedImageToInternalStorage(uri, "branding").getOrNull()
    }

    fun updateAppLogo(logoUri: String) {
        viewModelScope.launch {
            val result = repository.updateAppLogo(adminUserId, logoUri)
            _feedbackMessage.value = result.fold(
                onSuccess = { "NUTRICLOUD brand logo updated globally." },
                onFailure = { it.message ?: "Failed to update brand logo." }
            )
        }
    }

    fun resetAppLogo() {
        viewModelScope.launch {
            val result = repository.resetAppLogo(adminUserId)
            _feedbackMessage.value = result.fold(
                onSuccess = { "Logo reset to default NUTRICLOUD emblem." },
                onFailure = { it.message ?: "Failed to reset logo." }
            )
        }
    }

    fun saveFoodItem(food: FoodItemEntity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.saveFoodItem(adminUserId, food)
            result.fold(
                onSuccess = {
                    _feedbackMessage.value = if (food.id == 0L) "Food item added to menu." else "Food item updated."
                    onDone()
                },
                onFailure = {
                    _feedbackMessage.value = it.message ?: "Failed to save food item."
                }
            )
        }
    }

    fun toggleFoodAvailability(foodId: Long, available: Boolean) {
        viewModelScope.launch {
            val result = repository.toggleFoodAvailability(adminUserId, foodId, available)
            result.onFailure { _feedbackMessage.value = it.message ?: "Failed to update availability." }
        }
    }

    fun deleteFoodItem(foodId: Long) {
        viewModelScope.launch {
            val result = repository.deleteFoodItem(adminUserId, foodId)
            _feedbackMessage.value = result.fold(
                onSuccess = { "Food item deleted." },
                onFailure = { it.message ?: "Failed to delete food item." }
            )
        }
    }

    fun saveCategory(category: CategoryEntity) {
        viewModelScope.launch {
            val result = repository.saveCategory(adminUserId, category)
            _feedbackMessage.value = result.fold(
                onSuccess = { "Category saved." },
                onFailure = { it.message ?: "Failed to save category." }
            )
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            val result = repository.deleteCategory(adminUserId, category)
            _feedbackMessage.value = result.fold(
                onSuccess = { "Category removed." },
                onFailure = { it.message ?: "Failed to delete category." }
            )
        }
    }

    fun updateOrderStatus(orderId: Long, newStatus: OrderStatus) {
        viewModelScope.launch {
            val result = repository.updateOrderStatus(adminUserId, orderId, newStatus)
            _feedbackMessage.value = result.fold(
                onSuccess = { "Order status updated to ${newStatus.label}." },
                onFailure = { it.message ?: "Status update failed." }
            )
        }
    }

    fun toggleHospitalVerification(hospitalId: Long, verified: Boolean) {
        viewModelScope.launch {
            repository.toggleHospitalVerification(adminUserId, hospitalId, verified)
            _feedbackMessage.value = if (verified) "Hospital verified." else "Hospital verification paused."
        }
    }

    fun saveKitchenSettings(settings: KitchenSettingsEntity) {
        viewModelScope.launch {
            val result = repository.saveKitchenSettings(adminUserId, settings)
            _feedbackMessage.value = result.fold(
                onSuccess = { "Delivery charges, offers & settings saved." },
                onFailure = { it.message ?: "Failed to save settings." }
            )
        }
    }

    class Factory(
        private val repository: NutriCloudRepository,
        private val adminUserId: Long
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AdminViewModel(repository, adminUserId) as T
        }
    }
}
