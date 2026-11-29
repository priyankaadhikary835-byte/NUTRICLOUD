package com.example.ui.screens.customer

import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.model.CartItemWithFood
import com.example.data.model.KitchenSettingsEntity
import com.example.data.model.OrderEntity
import com.example.data.model.PaymentMethod
import com.example.data.model.UserEntity
import com.example.ui.components.DELIVERY_TIME_SLOTS
import com.example.ui.components.FoodImage
import com.example.ui.components.INDIAN_STATES
import com.example.ui.components.PaymentGatewayDialog
import com.example.ui.components.formatInr
import com.example.ui.theme.NutriBlueContainer
import com.example.ui.theme.NutriBlueSecondary
import com.example.ui.theme.NutriGreenContainer
import com.example.ui.theme.NutriGreenPrimary
import com.example.ui.theme.NutriOnBlueContainer
import com.example.ui.theme.NutriOnGreenContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerCartAndCheckoutScreen(
    user: UserEntity?,
    cartItems: List<CartItemWithFood>,
    kitchenSettings: KitchenSettingsEntity,
    lastPlacedOrder: OrderEntity?,
    onUpdateQty: (Long, Int) -> Unit,
    onRemoveItem: (Long) -> Unit,
    onPlaceOrder: (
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
    ) -> Unit,
    onDismissConfirmation: () -> Unit,
    onGoToOrders: () -> Unit,
    onBrowseMenu: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current

    var hospitalName by rememberSaveable(user?.id) { mutableStateOf(user?.hospitalName ?: "") }
    var ward by rememberSaveable(user?.id) { mutableStateOf(user?.ward ?: "") }
    var roomNumber by rememberSaveable(user?.id) { mutableStateOf(user?.roomNumber ?: "") }
    var bedNumber by rememberSaveable(user?.id) { mutableStateOf(user?.bedNumber ?: "") }
    var address by rememberSaveable(user?.id) { mutableStateOf(user?.address ?: "") }
    var city by rememberSaveable(user?.id) { mutableStateOf(user?.city?.ifBlank { "Bengaluru" } ?: "Bengaluru") }
    var state by rememberSaveable(user?.id) { mutableStateOf(user?.state?.ifBlank { "Karnataka" } ?: "Karnataka") }
    var pinCode by rememberSaveable(user?.id) { mutableStateOf(user?.pinCode ?: "") }
    var selectedSlot by rememberSaveable { mutableStateOf(DELIVERY_TIME_SLOTS.first()) }
    var instructions by rememberSaveable { mutableStateOf("") }
    var promoCode by rememberSaveable { mutableStateOf("") }
    var selectedPayment by remember { mutableStateOf(PaymentMethod.UPI) }
    var showGatewayDialog by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    var stateExpanded by remember { mutableStateOf(false) }
    var slotExpanded by remember { mutableStateOf(false) }

    val subtotal = cartItems.sumOf { it.food.priceInr * it.cartItem.quantity }
    val deliveryFee = if (subtotal == 0.0 || subtotal >= kitchenSettings.freeDeliveryAboveInr) 0.0 else kitchenSettings.deliveryChargeInr
    val discount = if (promoCode.isNotBlank() &&
        promoCode.equals(kitchenSettings.activeOfferCode, ignoreCase = true) &&
        kitchenSettings.activeOfferDiscountPercent > 0
    ) {
        (subtotal * kitchenSettings.activeOfferDiscountPercent) / 100.0
    } else 0.0
    val grandTotal = (subtotal + deliveryFee - discount).coerceAtLeast(0.0)

    if (lastPlacedOrder != null) {
        AlertDialog(
            onDismissRequest = onDismissConfirmation,
            icon = { Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = NutriGreenPrimary, modifier = Modifier.size(40.dp)) },
            title = { Text("Order Confirmed!") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Order ID: ${lastPlacedOrder.orderCode}", fontWeight = FontWeight.Bold)
                    Text("Amount: ${formatInr(lastPlacedOrder.totalInr)}")
                    Text("Payment: ${lastPlacedOrder.paymentMethod} (${lastPlacedOrder.paymentStatus})")
                    if (lastPlacedOrder.gatewayTxnRef.isNotBlank()) {
                        Text("Gateway Ref: ${lastPlacedOrder.gatewayTxnRef}")
                    }
                    Text("Delivery Slot: ${lastPlacedOrder.deliveryTimeSlot}")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDismissConfirmation()
                        onGoToOrders()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NutriGreenPrimary)
                ) {
                    Text("Track Order")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissConfirmation) {
                    Text("Done")
                }
            }
        )
    }

    if (showGatewayDialog) {
        PaymentGatewayDialog(
            amountInr = grandTotal,
            paymentMethod = selectedPayment,
            onLaunchUpiApp = {
                val upiUri = Uri.parse(
                    "upi://pay?pa=nutricloud.care@icici&pn=NUTRICLOUD%20Kitchen&tn=Patient%20Meal%20Order&am=${grandTotal.toInt()}&cu=INR"
                )
                val intent = Intent(Intent.ACTION_VIEW, upiUri)
                try {
                    context.startActivity(intent)
                } catch (_: Exception) {
                    Toast.makeText(context, "No UPI app installed on this emulator/device; enter UTR from gateway.", Toast.LENGTH_SHORT).show()
                }
            },
            onGatewayConfirmed = { txnRef ->
                showGatewayDialog = false
                onPlaceOrder(
                    hospitalName, ward, roomNumber, bedNumber,
                    address, city, state, pinCode,
                    selectedSlot, instructions, promoCode,
                    selectedPayment, true, txnRef
                )
            },
            onGatewayCancelled = {
                showGatewayDialog = false
                validationError = "Payment was not confirmed. Order was not placed."
            }
        )
    }

    if (cartItems.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Filled.ShoppingCart, contentDescription = null, modifier = Modifier.size(64.dp), tint = NutriBlueSecondary)
            Spacer(Modifier.height(12.dp))
            Text("Your NUTRICLOUD Cart is Empty", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("Add therapeutic Indian meals or patient recovery trays from the menu.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onBrowseMenu,
                colors = ButtonDefaults.buttonColors(containerColor = NutriGreenPrimary)
            ) {
                Text("Browse Patient Menu")
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("My Cart (${cartItems.sumOf { it.cartItem.quantity }} items)", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }

        items(cartItems, key = { it.cartItem.id }) { item ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FoodImage(
                        imageUri = item.food.imageUri,
                        contentDescription = item.food.name,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.food.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${formatInr(item.food.priceInr)} each", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = formatInr(item.food.priceInr * item.cartItem.quantity),
                            style = MaterialTheme.typography.titleSmall,
                            color = NutriGreenPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onUpdateQty(item.food.id, -1) }) {
                            Icon(Icons.Filled.Remove, contentDescription = "Decrease")
                        }
                        Text("${item.cartItem.quantity}", fontWeight = FontWeight.Bold)
                        IconButton(onClick = { onUpdateQty(item.food.id, 1) }) {
                            Icon(Icons.Filled.Add, contentDescription = "Increase")
                        }
                        IconButton(onClick = { onRemoveItem(item.cartItem.id) }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove item", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

        // Patient Hospital / Ward / Bed & Delivery Details
        item {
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.LocalHospital, contentDescription = null, tint = NutriBlueSecondary)
                        Spacer(Modifier.width(8.dp))
                        Text("Hospital Ward & Indian Delivery Address", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }

                    OutlinedTextField(
                        value = hospitalName,
                        onValueChange = { hospitalName = it },
                        label = { Text("Hospital Name (optional for home delivery)") },
                        placeholder = { Text("e.g. Manipal Hospital / Apollo Clinic") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = ward,
                            onValueChange = { ward = it },
                            label = { Text("Ward") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = roomNumber,
                            onValueChange = { roomNumber = it },
                            label = { Text("Room No.") },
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
                    }

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Delivery Address / Hospital Street") },
                        placeholder = { Text("e.g. 98 HAL Old Airport Road") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = city,
                            onValueChange = { city = it },
                            label = { Text("City") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = pinCode,
                            onValueChange = { input -> pinCode = input.filter { it.isDigit() }.take(6) },
                            label = { Text("PIN Code (6 digits)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("checkout_pincode_input")
                        )
                    }

                    ExposedDropdownMenuBox(
                        expanded = stateExpanded,
                        onExpandedChange = { stateExpanded = !stateExpanded }
                    ) {
                        OutlinedTextField(
                            value = state,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Indian State") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateExpanded) },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = stateExpanded, onDismissRequest = { stateExpanded = false }) {
                            INDIAN_STATES.forEach { st ->
                                DropdownMenuItem(
                                    text = { Text(st) },
                                    onClick = {
                                        state = st
                                        stateExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    ExposedDropdownMenuBox(
                        expanded = slotExpanded,
                        onExpandedChange = { slotExpanded = !slotExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedSlot,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Delivery Time Slot") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = slotExpanded) },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = slotExpanded, onDismissRequest = { slotExpanded = false }) {
                            DELIVERY_TIME_SLOTS.forEach { slot ->
                                DropdownMenuItem(
                                    text = { Text(slot) },
                                    onClick = {
                                        selectedSlot = slot
                                        slotExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = instructions,
                        onValueChange = { instructions = it },
                        label = { Text("Diet / Delivery Instructions") },
                        placeholder = { Text("e.g. Zero chilli, call nurse desk on arrival") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Promo Code & Order Summary in INR
        item {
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
                    Text("Order Summary (INR ₹)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = promoCode,
                            onValueChange = { promoCode = it.uppercase() },
                            label = { Text("Offer Code") },
                            placeholder = { Text(kitchenSettings.activeOfferCode) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        if (kitchenSettings.activeOfferCode.isNotBlank()) {
                            OutlinedButton(onClick = { promoCode = kitchenSettings.activeOfferCode }) {
                                Text("Apply ${kitchenSettings.activeOfferCode}")
                            }
                        }
                    }

                    SummaryLine("Item Subtotal", formatInr(subtotal))
                    SummaryLine("Delivery Charge", if (deliveryFee == 0.0) "FREE" else formatInr(deliveryFee))
                    if (discount > 0) {
                        SummaryLine("Offer Discount (${kitchenSettings.activeOfferDiscountPercent}%)", "-${formatInr(discount)}", NutriGreenPrimary)
                    }
                    HorizontalDivider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Payable", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(formatInr(grandTotal), style = MaterialTheme.typography.titleLarge, color = NutriGreenPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Indian Payment Methods
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Select Indian Payment Mode", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    PaymentMethod.entries.forEach { method ->
                        Surface(
                            onClick = { selectedPayment = method },
                            color = if (selectedPayment == method) NutriGreenContainer.copy(alpha = 0.45f) else Color.Transparent,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = selectedPayment == method, onClick = { selectedPayment = method })
                                Column {
                                    Text(method.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = if (method.isOnlineGateway) "Verified via Gateway / UPI UTR confirmation" else "Pay cash at ward/doorstep",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    if (validationError != null) {
                        Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = validationError!!,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    Button(
                        onClick = {
                            validationError = null
                            if (address.isBlank() && hospitalName.isBlank()) {
                                validationError = "Enter either a Hospital Name or a Delivery Address."
                                return@Button
                            }
                            if (pinCode.filter { it.isDigit() }.length != 6) {
                                validationError = "Enter a valid 6-digit Indian PIN code."
                                return@Button
                            }
                            if (selectedPayment.isOnlineGateway) {
                                showGatewayDialog = true
                            } else {
                                onPlaceOrder(
                                    hospitalName, ward, roomNumber, bedNumber,
                                    address, city, state, pinCode,
                                    selectedSlot, instructions, promoCode,
                                    selectedPayment, false, ""
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NutriGreenPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("checkout_place_order_button")
                    ) {
                        Text(
                            text = if (selectedPayment.isOnlineGateway) "Proceed to ${selectedPayment.label} (${formatInr(grandTotal)})" else "Place COD Order (${formatInr(grandTotal)})",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryLine(label: String, value: String, valueColor: Color = Color.Unspecified) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = valueColor)
    }
}
