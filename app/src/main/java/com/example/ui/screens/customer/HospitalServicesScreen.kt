package com.example.ui.screens.customer

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.CategoryEntity
import com.example.data.model.FoodItemEntity
import com.example.data.model.HospitalAccountEntity
import com.example.data.model.OrderEntity
import com.example.data.model.PaymentMethod
import com.example.data.repository.NutriCloudRepository
import com.example.ui.components.INDIAN_STATES
import com.example.ui.components.OrderStatusChip
import com.example.ui.components.PaymentGatewayDialog
import com.example.ui.components.formatIndianDateTime
import com.example.ui.components.formatInr
import com.example.ui.theme.NutriBlueContainer
import com.example.ui.theme.NutriBlueSecondary
import com.example.ui.theme.NutriGreenContainer
import com.example.ui.theme.NutriGreenPrimary
import com.example.ui.theme.NutriOnBlueContainer
import com.example.ui.theme.NutriOnGreenContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HospitalServicesScreen(
    hospitals: List<HospitalAccountEntity>,
    hospitalOrders: List<OrderEntity>,
    categories: List<CategoryEntity>,
    foods: List<FoodItemEntity>,
    onRegisterHospital: (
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
    ) -> Unit,
    onPlaceBulkOrder: (
        hospital: HospitalAccountEntity,
        patientRows: List<NutriCloudRepository.PatientMealRow>,
        mealSchedule: String,
        deliveryInstructions: String,
        paymentMethod: PaymentMethod,
        gatewayConfirmed: Boolean,
        gatewayTxnRef: String,
        onComplete: (OrderEntity?) -> Unit
    ) -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(if (hospitals.isEmpty()) 1 else 0) }
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text("Hospital & Bulk Patient Ordering", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Dedicated multi-patient diet scheduling & hospital invoicing", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = NutriBlueContainer.copy(alpha = 0.5f),
                contentColor = NutriBlueSecondary,
                modifier = Modifier.clip(RoundedCornerShape(12.dp))
            ) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Bulk Order") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Hospitals (${hospitals.size})") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Invoices (${hospitalOrders.size})") })
            }
        }

        when (selectedTab) {
            0 -> BulkPatientOrderTab(
                hospitals = hospitals,
                categories = categories,
                foods = foods,
                onSwitchToRegisterHospital = { selectedTab = 1 },
                onPlaceBulkOrder = { hospital, rows, schedule, notes, method, confirmed, ref ->
                    onPlaceBulkOrder(hospital, rows, schedule, notes, method, confirmed, ref) { created ->
                        if (created != null) {
                            selectedTab = 2
                        }
                    }
                },
                onLaunchUpi = { amount ->
                    val upiUri = Uri.parse(
                        "upi://pay?pa=nutricloud.care@icici&pn=NUTRICLOUD%20Hospital%20Billing&tn=Bulk%20Patient%20Meals&am=${amount.toInt()}&cu=INR"
                    )
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, upiUri))
                    } catch (_: Exception) {
                        Toast.makeText(context, "No UPI app installed; enter UTR from gateway.", Toast.LENGTH_SHORT).show()
                    }
                }
            )
            1 -> HospitalAccountsTab(
                hospitals = hospitals,
                onRegisterHospital = { hName, regCode, contact, mob, email, addr, city, state, pin, beds ->
                    onRegisterHospital(hName, regCode, contact, mob, email, addr, city, state, pin, beds)
                    selectedTab = 0
                }
            )
            else -> HospitalInvoicesTab(hospitalOrders = hospitalOrders)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BulkPatientOrderTab(
    hospitals: List<HospitalAccountEntity>,
    categories: List<CategoryEntity>,
    foods: List<FoodItemEntity>,
    onSwitchToRegisterHospital: () -> Unit,
    onPlaceBulkOrder: (
        hospital: HospitalAccountEntity,
        patientRows: List<NutriCloudRepository.PatientMealRow>,
        mealSchedule: String,
        deliveryInstructions: String,
        paymentMethod: PaymentMethod,
        gatewayConfirmed: Boolean,
        gatewayTxnRef: String
    ) -> Unit,
    onLaunchUpi: (Double) -> Unit
) {
    if (hospitals.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Filled.LocalHospital, contentDescription = null, modifier = Modifier.size(56.dp), tint = NutriBlueSecondary)
            Spacer(Modifier.height(10.dp))
            Text("Register a Hospital Account First", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Add your hospital's ward details and Indian GST/registration ID to unlock bulk patient meal scheduling.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(14.dp))
            Button(onClick = onSwitchToRegisterHospital, colors = ButtonDefaults.buttonColors(containerColor = NutriBlueSecondary)) {
                Text("Register Hospital Account")
            }
        }
        return
    }

    var selectedHospital by remember(hospitals) { mutableStateOf(hospitals.first()) }
    var hospitalDropdownExpanded by remember { mutableStateOf(false) }
    var mealSchedule by rememberSaveable { mutableStateOf("Lunch") }

    // Draft row fields
    var patientName by remember { mutableStateOf("") }
    var ward by remember { mutableStateOf("ICU-2") }
    var bedNumber by remember { mutableStateOf("B-12") }
    var selectedDiet by remember(categories) { mutableStateOf(categories.firstOrNull()?.name ?: "Diabetic Diet") }
    var dietExpanded by remember { mutableStateOf(false) }
    var selectedFood by remember(foods) { mutableStateOf(foods.firstOrNull()) }
    var foodExpanded by remember { mutableStateOf(false) }
    var qtyText by remember { mutableStateOf("1") }

    val patientRows = remember { mutableStateListOf<NutriCloudRepository.PatientMealRow>() }
    var instructions by remember { mutableStateOf("") }
    var selectedPayment by remember { mutableStateOf(PaymentMethod.UPI) }
    var showGatewayDialog by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val bulkTotal = patientRows.sumOf { it.food.priceInr * it.quantity }

    if (showGatewayDialog) {
        PaymentGatewayDialog(
            amountInr = bulkTotal,
            paymentMethod = selectedPayment,
            onLaunchUpiApp = { onLaunchUpi(bulkTotal) },
            onGatewayConfirmed = { ref ->
                showGatewayDialog = false
                onPlaceBulkOrder(selectedHospital, patientRows.toList(), mealSchedule, instructions, selectedPayment, true, ref)
                patientRows.clear()
            },
            onGatewayCancelled = {
                showGatewayDialog = false
                errorMsg = "Payment gateway did not confirm transaction."
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("1. Hospital & Meal Schedule", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    ExposedDropdownMenuBox(
                        expanded = hospitalDropdownExpanded,
                        onExpandedChange = { hospitalDropdownExpanded = !hospitalDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedHospital.hospitalName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Select Registered Hospital") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = hospitalDropdownExpanded) },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = hospitalDropdownExpanded, onDismissRequest = { hospitalDropdownExpanded = false }) {
                            hospitals.forEach { h ->
                                DropdownMenuItem(
                                    text = { Text("${h.hospitalName} (${h.city})") },
                                    onClick = {
                                        selectedHospital = h
                                        hospitalDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Breakfast", "Lunch", "Dinner").forEach { slot ->
                            FilterChip(
                                selected = mealSchedule == slot,
                                onClick = { mealSchedule = slot },
                                label = { Text(slot) }
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("2. Add Patient Meal Entry", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = patientName,
                        onValueChange = { patientName = it },
                        label = { Text("Patient Full Name") },
                        placeholder = { Text("e.g. Ramesh Kulkarni") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hospital_patient_name_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = ward,
                            onValueChange = { ward = it },
                            label = { Text("Ward") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = bedNumber,
                            onValueChange = { bedNumber = it },
                            label = { Text("Bed No.") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = qtyText,
                            onValueChange = { qtyText = it.filter { ch -> ch.isDigit() }.take(2) },
                            label = { Text("Qty") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.7f)
                        )
                    }

                    ExposedDropdownMenuBox(expanded = dietExpanded, onExpandedChange = { dietExpanded = !dietExpanded }) {
                        OutlinedTextField(
                            value = selectedDiet,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Patient Diet Requirement") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dietExpanded) },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = dietExpanded, onDismissRequest = { dietExpanded = false }) {
                            categories.forEach { c ->
                                DropdownMenuItem(
                                    text = { Text(c.name) },
                                    onClick = {
                                        selectedDiet = c.name
                                        dietExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    ExposedDropdownMenuBox(expanded = foodExpanded, onExpandedChange = { foodExpanded = !foodExpanded }) {
                        OutlinedTextField(
                            value = selectedFood?.let { "${it.name} (${formatInr(it.priceInr)})" } ?: "No menu items available",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Select Meal Item") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = foodExpanded) },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = foodExpanded, onDismissRequest = { foodExpanded = false }) {
                            foods.forEach { f ->
                                DropdownMenuItem(
                                    text = { Text("${f.name} — ${formatInr(f.priceInr)}") },
                                    onClick = {
                                        selectedFood = f
                                        foodExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            val food = selectedFood
                            if (patientName.isBlank()) {
                                errorMsg = "Enter patient name before adding to bulk tray."
                                return@OutlinedButton
                            }
                            if (food == null) {
                                errorMsg = "Select a meal item."
                                return@OutlinedButton
                            }
                            errorMsg = null
                            patientRows.add(
                                NutriCloudRepository.PatientMealRow(
                                    patientName = patientName.trim(),
                                    ward = ward.trim(),
                                    bedNumber = bedNumber.trim(),
                                    dietCategory = selectedDiet,
                                    food = food,
                                    quantity = qtyText.toIntOrNull()?.coerceAtLeast(1) ?: 1
                                )
                            )
                            patientName = ""
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_patient_row_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Add Patient to Bulk Order")
                    }
                }
            }
        }

        if (patientRows.isNotEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("3. Patient Meal Roster (${patientRows.size} patients)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        patientRows.forEachIndexed { idx, row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${row.patientName} • ${row.ward} / Bed ${row.bedNumber}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text("${row.food.name} x${row.quantity} (${row.dietCategory})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(formatInr(row.food.priceInr * row.quantity), fontWeight = FontWeight.Bold, color = NutriGreenPrimary)
                                IconButton(onClick = { patientRows.removeAt(idx) }) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove patient", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                            if (idx < patientRows.lastIndex) HorizontalDivider()
                        }

                        HorizontalDivider()
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Bulk Order Total", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(formatInr(bulkTotal), style = MaterialTheme.typography.titleLarge, color = NutriGreenPrimary, fontWeight = FontWeight.Bold)
                        }

                        OutlinedTextField(
                            value = instructions,
                            onValueChange = { instructions = it },
                            label = { Text("Nursing Station / Kitchen Notes") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text("Payment Method", style = MaterialTheme.typography.labelLarge)
                        PaymentMethod.entries.forEach { method ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = selectedPayment == method, onClick = { selectedPayment = method })
                                Text(method.label, style = MaterialTheme.typography.bodyMedium)
                            }
                        }

                        if (errorMsg != null) {
                            Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }

                        Button(
                            onClick = {
                                if (selectedPayment.isOnlineGateway) {
                                    showGatewayDialog = true
                                } else {
                                    onPlaceBulkOrder(selectedHospital, patientRows.toList(), mealSchedule, instructions, selectedPayment, false, "")
                                    patientRows.clear()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NutriGreenPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("place_bulk_hospital_order_button")
                        ) {
                            Text("Place Bulk Order (${formatInr(bulkTotal)})", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else if (errorMsg != null) {
            item {
                Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HospitalAccountsTab(
    hospitals: List<HospitalAccountEntity>,
    onRegisterHospital: (String, String, String, String, String, String, String, String, String, Int) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var regCode by rememberSaveable { mutableStateOf("") }
    var contact by rememberSaveable { mutableStateOf("") }
    var mobile by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf("") }
    var city by rememberSaveable { mutableStateOf("Bengaluru") }
    var state by rememberSaveable { mutableStateOf("Karnataka") }
    var pinCode by rememberSaveable { mutableStateOf("") }
    var beds by rememberSaveable { mutableStateOf("50") }
    var stateExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (hospitals.isNotEmpty()) {
            item {
                Text("Registered Hospitals", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            items(hospitals, key = { it.id }) { h ->
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(h.hospitalName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Surface(color = NutriGreenContainer, shape = RoundedCornerShape(50)) {
                                Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Verified, contentDescription = null, modifier = Modifier.size(14.dp), tint = NutriGreenPrimary)
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (h.isVerified) "Active" else "Pending", style = MaterialTheme.typography.labelSmall, color = NutriOnGreenContainer)
                                }
                            }
                        }
                        Text("Reg: ${h.registrationCode} • ${h.activeBeds} Beds", style = MaterialTheme.typography.bodySmall, color = NutriBlueSecondary)
                        Text("${h.contactPerson} • ${h.mobile}", style = MaterialTheme.typography.bodySmall)
                        Text("${h.address}, ${h.city}, ${h.state} - ${h.pinCode}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Register New Hospital Account", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Hospital Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = regCode, onValueChange = { regCode = it }, label = { Text("Hospital Registration / NABH ID") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = contact, onValueChange = { contact = it }, label = { Text("Dietitian / Coordinator Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        value = mobile,
                        onValueChange = { mobile = it.filter { c -> c.isDigit() }.take(10) },
                        label = { Text("Hospital Contact Number") },
                        prefix = { Text("+91 ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Official Email") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Hospital Street Address") }, modifier = Modifier.fillMaxWidth())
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
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ExposedDropdownMenuBox(
                            expanded = stateExpanded,
                            onExpandedChange = { stateExpanded = !stateExpanded },
                            modifier = Modifier.weight(1.4f)
                        ) {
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
                        OutlinedTextField(
                            value = beds,
                            onValueChange = { beds = it.filter { c -> c.isDigit() }.take(4) },
                            label = { Text("Beds") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(0.8f)
                        )
                    }

                    Button(
                        onClick = {
                            onRegisterHospital(
                                name, regCode, contact, mobile, email, address, city, state, pinCode,
                                beds.toIntOrNull() ?: 50
                            )
                            name = ""; regCode = ""; contact = ""; mobile = ""; email = ""; address = ""; pinCode = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NutriBlueSecondary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("register_hospital_submit_button")
                    ) {
                        Text("Register Hospital Account", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun HospitalInvoicesTab(hospitalOrders: List<OrderEntity>) {
    if (hospitalOrders.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Filled.Receipt, contentDescription = null, modifier = Modifier.size(56.dp), tint = NutriBlueSecondary)
            Spacer(Modifier.height(10.dp))
            Text("No Hospital Invoices Yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Placed bulk patient meal orders and GST-ready INR invoices appear here.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(hospitalOrders, key = { it.id }) { order ->
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Invoice #${order.orderCode}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        OrderStatusChip(order.status)
                    }
                    Text("${order.hospitalName} • ${order.mealSchedule} Batch", style = MaterialTheme.typography.bodyMedium, color = NutriBlueSecondary, fontWeight = FontWeight.SemiBold)
                    Text(formatIndianDateTime(order.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    HorizontalDivider()
                    if (order.patientNames.isNotBlank()) {
                        Text("Patients: ${order.patientNames}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("Meals: ${order.itemsSummary}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${order.paymentMethod} (${order.paymentStatus})", style = MaterialTheme.typography.labelMedium)
                        Text(formatInr(order.totalInr), style = MaterialTheme.typography.titleMedium, color = NutriGreenPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
