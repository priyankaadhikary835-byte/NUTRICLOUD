package com.example.ui.screens.customer

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.CategoryEntity
import com.example.data.model.KitchenSettingsEntity
import com.example.data.model.UserEntity
import com.example.ui.components.INDIAN_STATES
import com.example.ui.components.NutriCloudBrandHeader
import com.example.ui.theme.NutriBlueContainer
import com.example.ui.theme.NutriBlueSecondary
import com.example.ui.theme.NutriError
import com.example.ui.theme.NutriGreenContainer
import com.example.ui.theme.NutriGreenPrimary
import com.example.ui.theme.NutriOnBlueContainer
import com.example.ui.theme.NutriOnGreenContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerProfileScreen(
    user: UserEntity?,
    categories: List<CategoryEntity>,
    onSaveProfile: (UserEntity) -> Unit,
    onOpenContactUs: () -> Unit,
    onLogout: () -> Unit
) {
    if (user == null) return

    var name by rememberSaveable(user.id) { mutableStateOf(user.name) }
    var hospitalName by rememberSaveable(user.id) { mutableStateOf(user.hospitalName) }
    var ward by rememberSaveable(user.id) { mutableStateOf(user.ward) }
    var roomNumber by rememberSaveable(user.id) { mutableStateOf(user.roomNumber) }
    var bedNumber by rememberSaveable(user.id) { mutableStateOf(user.bedNumber) }
    var address by rememberSaveable(user.id) { mutableStateOf(user.address) }
    var city by rememberSaveable(user.id) { mutableStateOf(user.city) }
    var state by rememberSaveable(user.id) { mutableStateOf(user.state) }
    var pinCode by rememberSaveable(user.id) { mutableStateOf(user.pinCode) }
    var dietPreference by rememberSaveable(user.id) { mutableStateOf(user.dietPreference) }

    var stateExpanded by remember { mutableStateOf(false) }
    var dietExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(18.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = NutriGreenContainer, shape = RoundedCornerShape(14.dp), modifier = Modifier.size(52.dp)) {
                    Icon(Icons.Filled.Person, contentDescription = null, tint = NutriOnGreenContainer, modifier = Modifier.padding(12.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(user.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${user.mobile} • ${user.email}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Patient & Default Delivery Profile", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())

                ExposedDropdownMenuBox(expanded = dietExpanded, onExpandedChange = { dietExpanded = !dietExpanded }) {
                    OutlinedTextField(
                        value = dietPreference,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Preferred Diet Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dietExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = dietExpanded, onDismissRequest = { dietExpanded = false }) {
                        categories.forEach { cat ->
                            DropdownMenuItem(text = { Text(cat.name) }, onClick = { dietPreference = cat.name; dietExpanded = false })
                        }
                    }
                }

                OutlinedTextField(value = hospitalName, onValueChange = { hospitalName = it }, label = { Text("Default Hospital Name") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = ward, onValueChange = { ward = it }, label = { Text("Ward") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = roomNumber, onValueChange = { roomNumber = it }, label = { Text("Room") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = bedNumber, onValueChange = { bedNumber = it }, label = { Text("Bed") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Street Address") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(
                        value = pinCode,
                        onValueChange = { pinCode = it.filter { c -> c.isDigit() }.take(6) },
                        label = { Text("PIN Code") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                ExposedDropdownMenuBox(expanded = stateExpanded, onExpandedChange = { stateExpanded = !stateExpanded }) {
                    OutlinedTextField(
                        value = state,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("State") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = stateExpanded, onDismissRequest = { stateExpanded = false }) {
                        INDIAN_STATES.forEach { st ->
                            DropdownMenuItem(text = { Text(st) }, onClick = { state = st; stateExpanded = false })
                        }
                    }
                }

                Button(
                    onClick = {
                        onSaveProfile(
                            user.copy(
                                name = name.trim().ifBlank { user.name },
                                hospitalName = hospitalName.trim(),
                                ward = ward.trim(),
                                roomNumber = roomNumber.trim(),
                                bedNumber = bedNumber.trim(),
                                address = address.trim(),
                                city = city.trim(),
                                state = state,
                                pinCode = pinCode.trim(),
                                dietPreference = dietPreference
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NutriGreenPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_profile_button")
                ) {
                    Text("Save Profile Details", fontWeight = FontWeight.Bold)
                }
            }
        }

        OutlinedButton(
            onClick = onOpenContactUs,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("profile_contact_us_button")
        ) {
            Icon(Icons.Filled.SupportAgent, contentDescription = null, tint = NutriBlueSecondary)
            Spacer(Modifier.width(8.dp))
            Text("Contact NUTRICLOUD Nutrition Desk", color = NutriBlueSecondary)
        }

        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("customer_logout_button")
        ) {
            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = NutriError)
            Spacer(Modifier.width(8.dp))
            Text("Sign Out", color = NutriError)
        }
    }
}

@Composable
fun ContactUsScreen(
    kitchenSettings: KitchenSettingsEntity,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        NutriCloudBrandHeader(
            logoUri = kitchenSettings.logoUri,
            subtitle = "24x7 Indian Healthcare Cloud Kitchen"
        )

        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Central Clinical Kitchen & Dietitian Support", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = NutriGreenPrimary)
                    Spacer(Modifier.width(10.dp))
                    Text(kitchenSettings.kitchenAddress, style = MaterialTheme.typography.bodyMedium)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Call, contentDescription = null, tint = NutriBlueSecondary)
                    Spacer(Modifier.width(10.dp))
                    Text("Helpline: ${kitchenSettings.kitchenHelpline}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Email, contentDescription = null, tint = NutriGreenPrimary)
                    Spacer(Modifier.width(10.dp))
                    Text("Email: ${kitchenSettings.kitchenEmail}", style = MaterialTheme.typography.bodyMedium)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            try {
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${kitchenSettings.kitchenHelpline}")))
                            } catch (_: Exception) {
                                Toast.makeText(context, "Dialer unavailable", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NutriGreenPrimary),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Call Kitchen")
                    }
                    OutlinedButton(
                        onClick = {
                            try {
                                context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${kitchenSettings.kitchenEmail}")))
                            } catch (_: Exception) {
                                Toast.makeText(context, "Email client unavailable", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Email Desk")
                    }
                }
            }
        }

        Surface(color = NutriBlueContainer, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Hospital Kitchen Operating Hours", style = MaterialTheme.typography.titleSmall, color = NutriOnBlueContainer, fontWeight = FontWeight.Bold)
                Text("• Breakfast Dispatch: 06:30 AM – 10:00 AM\n• Lunch & Diabetic Thali: 11:30 AM – 03:00 PM\n• Evening Recovery Juices: 03:30 PM – 06:00 PM\n• Dinner & Soft Meals: 06:30 PM – 10:30 PM", style = MaterialTheme.typography.bodySmall, color = NutriOnBlueContainer)
            }
        }
    }
}
