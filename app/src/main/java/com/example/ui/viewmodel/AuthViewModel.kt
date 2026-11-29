package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.SessionState
import com.example.data.model.KitchenSettingsEntity
import com.example.data.model.UserEntity
import com.example.data.repository.NutriCloudRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AuthViewModel(
    private val repository: NutriCloudRepository
) : ViewModel() {

    val session: StateFlow<SessionState> = repository.sessionFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SessionState())

    val kitchenSettings: StateFlow<KitchenSettingsEntity> = repository.kitchenSettingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), KitchenSettingsEntity())

    val adminExists: StateFlow<Boolean> = repository.adminCountFlow
        .let { flow ->
            kotlinx.coroutines.flow.flow {
                flow.collect { count -> emit(count > 0) }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    @OptIn(ExperimentalCoroutinesApi::class)
    val currentUser: StateFlow<UserEntity?> = session
        .flatMapLatest { state ->
            val uid = state.userId
            if (uid != null) repository.observeUser(uid) else flowOf(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeedData()
        }
    }

    fun clearMessages() {
        _uiState.value = AuthUiState()
    }

    fun registerCustomer(name: String, mobileTenDigits: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            val result = repository.registerCustomer(name, mobileTenDigits, email, password)
            _uiState.value = result.fold(
                onSuccess = { AuthUiState(successMessage = "Welcome to NUTRICLOUD, ${it.name}!") },
                onFailure = { AuthUiState(errorMessage = it.message ?: "Registration failed.") }
            )
        }
    }

    fun loginCustomer(emailOrMobile: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            val result = repository.loginCustomer(emailOrMobile, password)
            _uiState.value = result.fold(
                onSuccess = { AuthUiState(successMessage = "Signed in as ${it.name}") },
                onFailure = { AuthUiState(errorMessage = it.message ?: "Sign in failed.") }
            )
        }
    }

    fun setupInitialAdmin(name: String, mobileTenDigits: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            val result = repository.setupInitialAdmin(name, mobileTenDigits, email, password)
            _uiState.value = result.fold(
                onSuccess = { AuthUiState(successMessage = "Administrator account initialized.") },
                onFailure = { AuthUiState(errorMessage = it.message ?: "Admin setup failed.") }
            )
        }
    }

    fun loginAdmin(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            val result = repository.loginAdmin(email, password)
            _uiState.value = result.fold(
                onSuccess = { AuthUiState(successMessage = "Admin authenticated.") },
                onFailure = { AuthUiState(errorMessage = it.message ?: "Unauthorized admin credentials.") }
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _uiState.value = AuthUiState()
        }
    }

    class Factory(private val repository: NutriCloudRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AuthViewModel(repository) as T
        }
    }
}
