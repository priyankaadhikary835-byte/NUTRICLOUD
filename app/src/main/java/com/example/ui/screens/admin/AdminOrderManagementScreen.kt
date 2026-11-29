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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.ui.theme.NutriGreenPrimary
import com.example.ui.theme.NutriOnBlueContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminOrderManagementScreen(
    orders: List<OrderEntity>,
    onUpdateOrderStatus: (Long, OrderStatus) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var selectedFilter by remember { mutableStateOf("All") }

    val filterOptions = listOf("All") + OrderStatus.entries.map { it.label }
    val filteredOrders = orders.filter {
        selectedFilter == "All" || it.status.equals(selectedFilter, ignoreCase = true)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filterOptions) { statusLabel ->
                val count = if (statusLabel == "All") orders.size else orders.count { it.status == statusLabel }
                FilterChip(
                    selected = selectedFilter == statusLabel,
                    onClick = { selectedFilter = statusLabel },
                    label = { Text("$statusLabel ($count)") }
                )
            }
        }

        if (filteredOrders.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("No orders in '$selectedFilter'", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Orders placed by patients or hospitals will appear here in real time.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredOrders, key = { it.id }) { order ->
                    var statusExpanded by remember(order.id) { mutableStateOf(false) }
                    val currentStatus = OrderStatus.fromLabel(order.status)
                    val nextStatus = when (currentStatus) {
                        OrderStatus.NEW -> OrderStatus.ACCEPTED
                        OrderStatus.ACCEPTED -> OrderStatus.PREPARING
                        OrderStatus.PREPARING -> OrderStatus.READY_FOR_DELIVERY
                        OrderStatus.READY_FOR_DELIVERY -> OrderStatus.OUT_FOR_DELIVERY
                        OrderStatus.OUT_FOR_DELIVERY -> OrderStatus.DELIVERED
                        else -> null
                    }

                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text("${order.orderCode} • ${order.orderType}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("${order.customerName} (${order.customerMobile})", style = MaterialTheme.typography.bodySmall, color = NutriBlueSecondary)
                                    Text(formatIndianDateTime(order.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                OrderStatusChip(order.status)
                            }

                            if (order.hospitalName.isNotBlank()) {
                                Surface(color = NutriBlueContainer.copy(alpha = 0.6f), shape = RoundedCornerShape(8.dp)) {
                                    Text(
                                        text = "${order.hospitalName} • Ward ${order.ward} / Bed ${order.bedNumber}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NutriOnBlueContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Text(order.itemsSummary, style = MaterialTheme.typography.bodyMedium)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${order.paymentMethod} • ${order.paymentStatus}", style = MaterialTheme.typography.labelMedium)
                                Text(formatInr(order.totalInr), style = MaterialTheme.typography.titleMedium, color = NutriGreenPrimary, fontWeight = FontWeight.Bold)
                            }

                            HorizontalDivider()

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ExposedDropdownMenuBox(
                                    expanded = statusExpanded,
                                    onExpandedChange = { statusExpanded = !statusExpanded },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    OutlinedTextField(
                                        value = currentStatus.label,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Change Status") },
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                                        modifier = Modifier
                                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                            .fillMaxWidth()
                                    )
                                    ExposedDropdownMenu(expanded = statusExpanded, onDismissRequest = { statusExpanded = false }) {
                                        OrderStatus.entries.forEach { st ->
                                            DropdownMenuItem(
                                                text = { Text(st.label) },
                                                onClick = {
                                                    onUpdateOrderStatus(order.id, st)
                                                    statusExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }

                                if (nextStatus != null) {
                                    Button(
                                        onClick = { onUpdateOrderStatus(order.id, nextStatus) },
                                        colors = ButtonDefaults.buttonColors(containerColor = NutriGreenPrimary),
                                        modifier = Modifier.height(54.dp)
                                    ) {
                                        Text("Mark ${nextStatus.label}", maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
