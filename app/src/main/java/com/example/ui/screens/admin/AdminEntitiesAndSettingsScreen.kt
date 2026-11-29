package com.example.ui.screens.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.HospitalAccountEntity
import com.example.data.model.KitchenSettingsEntity
import com.example.data.model.OrderEntity
import com.example.data.model.UserEntity
import com.example.ui.components.formatInr
import com.example.ui.theme.NutriBlueContainer
import com.example.ui.theme.NutriBlueSecondary
import com.example.ui.theme.NutriError
import com.example.ui.theme.NutriGreenContainer
import com.example.ui.theme.NutriGreenPrimary
import com.example.ui.theme.NutriOnBlueContainer
import com.example.ui.theme.NutriOnGreenContainer

@Composable
fun AdminCustomerManagementScreen(
    customers: List<UserEntity>,
    orders: List<OrderEntity>,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Registered Customers & Patients (${customers.size})", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
        if (customers.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                    Text(
                        text = "No customer accounts registered yet. Customers who register via the Patient Portal appear here automatically.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(customers, key = { it.id }) { cust ->
                val custOrders = orders.filter { it.userId == cust.id }
                val totalSpent = custOrders.sumOf { it.totalInr }
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(cust.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(formatInr(totalSpent), color = NutriGreenPrimary, fontWeight = FontWeight.Bold)
                        }
                        Text("${cust.mobile} • ${cust.email}", style = MaterialTheme.typography.bodySmall, color = NutriBlueSecondary)
                        Text("Preferred Diet: ${cust.dietPreference} • Orders: ${custOrders.size}", style = MaterialTheme.typography.bodySmall)
                        if (cust.hospitalName.isNotBlank()) {
                            Text("Hospital: ${cust.hospitalName} (Ward ${cust.ward}, Bed ${cust.bedNumber})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminHospitalManagementScreen(
    hospitals: List<HospitalAccountEntity>,
    orders: List<OrderEntity>,
    onToggleVerification: (Long, Boolean) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Partner Hospitals (${hospitals.size})", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
        if (hospitals.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                    Text(
                        text = "No hospitals registered yet. Hospitals registered in the Customer Hospital Services section appear here.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(hospitals, key = { it.id }) { h ->
                val hospOrders = orders.filter { it.orderType == "HOSPITAL_BULK" && it.hospitalName.equals(h.hospitalName, ignoreCase = true) }
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(h.hospitalName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("Reg: ${h.registrationCode} • ${h.activeBeds} Beds", style = MaterialTheme.typography.bodySmall, color = NutriBlueSecondary)
                            }
                            Surface(color = if (h.isVerified) NutriGreenContainer else NutriBlueContainer, shape = RoundedCornerShape(50)) {
                                Text(
                                    text = if (h.isVerified) "Verified" else "Paused",
                                    color = if (h.isVerified) NutriOnGreenContainer else NutriOnBlueContainer,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text("${h.contactPerson} • ${h.mobile} • ${h.email}", style = MaterialTheme.typography.bodySmall)
                        Text("${h.address}, ${h.city}, ${h.state} - ${h.pinCode}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Bulk Orders: ${hospOrders.size} (${formatInr(hospOrders.sumOf { it.totalInr })})", fontWeight = FontWeight.SemiBold, color = NutriGreenPrimary)
                            Switch(checked = h.isVerified, onCheckedChange = { onToggleVerification(h.id, it) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminSettingsScreen(
    settings: KitchenSettingsEntity,
    onSaveSettings: (KitchenSettingsEntity) -> Unit,
    onLogout: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var deliveryCharge by remember(settings) { mutableStateOf(settings.deliveryChargeInr.toInt().toString()) }
    var freeAbove by remember(settings) { mutableStateOf(settings.freeDeliveryAboveInr.toInt().toString()) }
    var offerCode by remember(settings) { mutableStateOf(settings.activeOfferCode) }
    var offerPercent by remember(settings) { mutableStateOf(settings.activeOfferDiscountPercent.toString()) }
    var offerTitle by remember(settings) { mutableStateOf(settings.activeOfferTitle) }
    var helpline by remember(settings) { mutableStateOf(settings.kitchenHelpline) }
    var email by remember(settings) { mutableStateOf(settings.kitchenEmail) }
    var address by remember(settings) { mutableStateOf(settings.kitchenAddress) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Kitchen Settings, Delivery & Offers", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Delivery Charges & Discounts (INR ₹)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = deliveryCharge,
                        onValueChange = { deliveryCharge = it.filter { c -> c.isDigit() } },
                        label = { Text("Delivery Fee (₹)") },
                        prefix = { Text("₹ ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = freeAbove,
                        onValueChange = { freeAbove = it.filter { c -> c.isDigit() } },
                        label = { Text("Free Above (₹)") },
                        prefix = { Text("₹ ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = offerCode,
                        onValueChange = { offerCode = it.uppercase() },
                        label = { Text("Promo Code") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = offerPercent,
                        onValueChange = { offerPercent = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Discount %") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = offerTitle,
                    onValueChange = { offerTitle = it },
                    label = { Text("Offer Banner Title") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Contact Desk Info", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = helpline, onValueChange = { helpline = it }, label = { Text("Helpline (+91)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Support Email") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Central Kitchen Address") }, modifier = Modifier.fillMaxWidth())

                Button(
                    onClick = {
                        onSaveSettings(
                            settings.copy(
                                id = 1,
                                deliveryChargeInr = deliveryCharge.toDoubleOrNull() ?: 30.0,
                                freeDeliveryAboveInr = freeAbove.toDoubleOrNull() ?: 399.0,
                                activeOfferCode = offerCode.trim(),
                                activeOfferDiscountPercent = offerPercent.toIntOrNull()?.coerceIn(0, 80) ?: 0,
                                activeOfferTitle = offerTitle.trim(),
                                kitchenHelpline = helpline.trim(),
                                kitchenEmail = email.trim(),
                                kitchenAddress = address.trim()
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NutriGreenPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_save_settings_button")
                ) {
                    Text("Save Kitchen Configuration", fontWeight = FontWeight.Bold)
                }
            }
        }

        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("admin_settings_logout_button")
        ) {
            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = NutriError)
            Spacer(Modifier.width(8.dp))
            Text("Logout from Admin Account", color = NutriError)
        }
    }
}
