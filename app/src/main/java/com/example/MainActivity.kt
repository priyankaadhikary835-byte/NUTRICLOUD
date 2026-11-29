package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.NutriCloudDatabase
import com.example.data.local.SessionPreferences
import com.example.data.model.UserRole
import com.example.data.repository.NutriCloudRepository
import com.example.ui.screens.admin.AdminShell
import com.example.ui.screens.auth.AdminLoginScreen
import com.example.ui.screens.auth.CustomerAuthScreen
import com.example.ui.screens.customer.CustomerShell
import com.example.ui.theme.NutriCloudTheme
import com.example.ui.viewmodel.AdminViewModel
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.CustomerViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NutriCloudTheme {
                NutriCloudAppRoot()
            }
        }
    }
}

@Composable
fun NutriCloudAppRoot() {
    val context = LocalContext.current.applicationContext
    val repository = remember(context) {
        val db = NutriCloudDatabase.getInstance(context)
        val prefs = SessionPreferences(context)
        NutriCloudRepository(context, db.dao(), prefs)
    }

    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.Factory(repository)
    )

    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
    val adminExists by authViewModel.adminExists.collectAsStateWithLifecycle()
    val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()
    val kitchenSettings by authViewModel.kitchenSettings.collectAsStateWithLifecycle()
    var showAdminLogin by rememberSaveable { mutableStateOf(false) }

    val activeUser = currentUser
    if (activeUser == null) {
        if (showAdminLogin) {
            AdminLoginScreen(
                logoUri = kitchenSettings.logoUri,
                adminExists = adminExists,
                uiState = authUiState,
                onAdminLogin = authViewModel::loginAdmin,
                onSetupInitialAdmin = authViewModel::setupInitialAdmin,
                onBackToCustomerPortal = {
                    authViewModel.clearMessages()
                    showAdminLogin = false
                }
            )
        } else {
            CustomerAuthScreen(
                logoUri = kitchenSettings.logoUri,
                uiState = authUiState,
                onLogin = authViewModel::loginCustomer,
                onRegister = authViewModel::registerCustomer,
                onOpenAdminPortal = {
                    authViewModel.clearMessages()
                    showAdminLogin = true
                },
                onClearMessages = authViewModel::clearMessages
            )
        }
    } else {
        key(activeUser.id, activeUser.role) {
            if (activeUser.role == UserRole.ADMIN.name) {
                val adminViewModel: AdminViewModel = viewModel(
                    key = "admin_${activeUser.id}",
                    factory = AdminViewModel.Factory(repository, activeUser.id)
                )
                AdminShell(
                    viewModel = adminViewModel,
                    onLogout = {
                        showAdminLogin = false
                        authViewModel.logout()
                    }
                )
            } else {
                val customerViewModel: CustomerViewModel = viewModel(
                    key = "customer_${activeUser.id}",
                    factory = CustomerViewModel.Factory(repository, activeUser.id)
                )
                CustomerShell(
                    viewModel = customerViewModel,
                    onLogout = {
                        showAdminLogin = false
                        authViewModel.logout()
                    }
                )
            }
        }
    }
}
