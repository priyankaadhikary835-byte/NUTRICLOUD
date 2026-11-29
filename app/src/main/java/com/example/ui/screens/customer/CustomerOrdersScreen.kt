package com.example.ui.screens.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.OrderEntity
import com.example.data.model.OrderStatus
import com.example.ui.components.OrderStatusChip
import com.example.ui.components.formatIndianDateTime
import com.example.ui.components.formatInr
import com.example.ui.theme.NutriBlueContainer
import com.example.ui.theme.NutriBlueSecondary
import com.example.ui.theme.NutriError
import com.example.ui.theme.NutriGreenPrimary
import com.example.ui.theme.NutriOnBlueContainer
import com.example.ui.theme.NutriOutlineVariant

@Composable
fun CustomerOrdersScreen(
    orders: List<OrderEntity>,
    onBrowseMenu: () -> Unit
) {
    if (orders.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(64.dp), tint = NutriBlueSecondary)
            Spacer(Modifier.height(12.dp))
            Text("No Orders Yet", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Your active patient meals and order invoices will appear here.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onBrowseMenu,
                colors = ButtonDefaults.buttonColors(containerColor = NutriGreenPrimary)
            ) {
                Text("Order Healthy Meals")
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
            Text("My Orders & Live Tracking", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }

        items(orders, key = { it.id }) { order ->
            val currentStatus = OrderStatus.fromLabel(order.status)
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(order.orderCode, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(formatIndianDateTime(order.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        OrderStatusChip(order.status)
                    }

                    if (currentStatus != OrderStatus.CANCELLED) {
                        OrderTrackingStepper(currentStatus)
                    } else {
                        Text(
                            text = "This order was cancelled.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NutriError,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    HorizontalDivider(color = NutriOutlineVariant)

                    Text(order.itemsSummary, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)

                    if (order.hospitalName.isNotBlank()) {
                        Surface(color = NutriBlueContainer.copy(alpha = 0.6f), shape = RoundedCornerShape(10.dp)) {
                            Text(
                                text = "Hospital: ${order.hospitalName} • Ward ${order.ward.ifBlank { "-" }}, Room ${order.roomNumber.ifBlank { "-" }}, Bed ${order.bedNumber.ifBlank { "-" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = NutriOnBlueContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                    if (order.deliveryAddress.isNotBlank()) {
                        Text(
                            text = "${order.deliveryAddress}, ${order.city}, ${order.state} - ${order.pinCode}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("${order.paymentMethod} • ${order.paymentStatus}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (order.gatewayTxnRef.isNotBlank()) {
                                Text("Ref: ${order.gatewayTxnRef}", style = MaterialTheme.typography.labelSmall, color = NutriBlueSecondary)
                            }
                        }
                        Text(
                            text = formatInr(order.totalInr),
                            style = MaterialTheme.typography.titleLarge,
                            color = NutriGreenPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderTrackingStepper(currentStatus: OrderStatus) {
    val steps = listOf(
        OrderStatus.NEW,
        OrderStatus.ACCEPTED,
        OrderStatus.PREPARING,
        OrderStatus.READY_FOR_DELIVERY,
        OrderStatus.OUT_FOR_DELIVERY,
        OrderStatus.DELIVERED
    )
    val activeIdx = steps.indexOf(currentStatus).coerceAtLeast(0)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            steps.forEachIndexed { index, _ ->
                val done = index <= activeIdx
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(if (done) NutriGreenPrimary else NutriOutlineVariant)
                )
                if (index < steps.lastIndex) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .background(if (index < activeIdx) NutriGreenPrimary else NutriOutlineVariant)
                    )
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Received", style = MaterialTheme.typography.labelSmall, color = NutriGreenPrimary)
            Text("Kitchen Prep", style = MaterialTheme.typography.labelSmall, color = if (activeIdx >= 2) NutriGreenPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Dispatched", style = MaterialTheme.typography.labelSmall, color = if (activeIdx >= 4) NutriGreenPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Delivered", style = MaterialTheme.typography.labelSmall, color = if (activeIdx >= 5) NutriGreenPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
