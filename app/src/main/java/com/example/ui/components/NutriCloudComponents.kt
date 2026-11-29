package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.ui.theme.NutriBlueContainer
import com.example.ui.theme.NutriBlueSecondary
import com.example.ui.theme.NutriError
import com.example.ui.theme.NutriErrorContainer
import com.example.ui.theme.NutriGreenContainer
import com.example.ui.theme.NutriGreenPrimary
import com.example.ui.theme.NutriNonVegBrown
import com.example.ui.theme.NutriOnBlueContainer
import com.example.ui.theme.NutriOnGreenContainer
import com.example.ui.theme.NutriVegGreen
import com.example.ui.theme.NutriWarningContainer
import java.io.File

@Composable
fun rememberSvgImageLoader(): ImageLoader {
    val context = LocalContext.current.applicationContext
    return remember(context) {
        ImageLoader.Builder(context)
            .components { add(SvgDecoder.Factory()) }
            .build()
    }
}

@Composable
fun DynamicAppLogo(
    logoUri: String = "res:default_logo",
    modifier: Modifier = Modifier,
    contentDescription: String = "NUTRICLOUD Logo",
    contentScale: ContentScale = ContentScale.Fit
) {
    if (logoUri.isBlank() || logoUri == "res:default_logo") {
        Image(
            painter = painterResource(id = R.drawable.ic_nutricloud_logo),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    } else {
        val context = LocalContext.current
        val imageLoader = rememberSvgImageLoader()
        val data: Any = if (logoUri.startsWith("/")) File(logoUri) else logoUri
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(data)
                .crossfade(true)
                .build(),
            imageLoader = imageLoader,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale,
            error = painterResource(id = R.drawable.ic_nutricloud_logo),
            placeholder = painterResource(id = R.drawable.ic_nutricloud_logo)
        )
    }
}

@Composable
fun NutriCloudBrandHeader(
    logoUri: String = "res:default_logo",
    subtitle: String = "HEALTHY FOOD • SMART NUTRITION",
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color.White,
            border = BorderStroke(1.dp, NutriBlueContainer),
            shadowElevation = 1.dp,
            modifier = Modifier.size(48.dp)
        ) {
            DynamicAppLogo(
                logoUri = logoUri,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
                    .clip(RoundedCornerShape(10.dp)),
                contentScale = ContentScale.Fit
            )
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = "NUTRICLOUD",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = NutriGreenPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = NutriBlueSecondary,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun DietarySafetyDisclaimerCard(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = NutriWarningContainer.copy(alpha = 0.55f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Filled.HealthAndSafety,
                contentDescription = "Clinical Nutrition Notice",
                tint = Color(0xFF92400E),
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Clinical Diet & Nutrition Disclaimer",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF78350F),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Calorie and macro figures are estimated per standard portion. Individual medical needs vary—therapeutic meal plans must be reviewed and approved by a qualified dietitian or physician.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF78350F)
                )
            }
        }
    }
}

@Composable
fun FoodImage(
    imageUri: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val drawableRes = when (imageUri) {
        "res:khichdi" -> R.drawable.img_food_khichdi_1795827699888
        "res:diabetic_thali" -> R.drawable.img_food_diabetic_thali_1795827699890
        "res:juice_bowl" -> R.drawable.img_food_juice_bowl_1795827700069
        "res:hero_kitchen" -> R.drawable.img_hero_kitchen_1795827699757
        else -> null
    }
    if (drawableRes != null) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    } else if (imageUri.isNotBlank()) {
        val model: Any = if (imageUri.startsWith("/")) File(imageUri) else imageUri
        AsyncImage(
            model = model,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale,
            error = painterResource(id = R.drawable.img_food_khichdi_1795827699888),
            placeholder = painterResource(id = R.drawable.img_hero_kitchen_1795827699757)
        )
    } else {
        Box(
            modifier = modifier.background(NutriBlueContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.RestaurantMenu,
                contentDescription = contentDescription,
                tint = NutriBlueSecondary
            )
        }
    }
}

@Composable
fun VegMark(isVeg: Boolean, modifier: Modifier = Modifier) {
    val color = if (isVeg) NutriVegGreen else NutriNonVegBrown
    Box(
        modifier = modifier
            .size(16.dp)
            .border(1.5.dp, color, RoundedCornerShape(3.dp)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
    }
}

fun formatMacroGrams(value: Double): String {
    return if (value % 1.0 == 0.0) "${value.toInt()}g" else String.format("%.1fg", value)
}

@Composable
fun NutritionBadgeRow(
    calories: Int,
    proteinGrams: Double,
    carbsGrams: Double,
    fatGrams: Double,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MacroChip("${calories} kcal", "Energy", NutriGreenContainer, NutriOnGreenContainer, Modifier.weight(1f))
        MacroChip(formatMacroGrams(proteinGrams), "Protein", NutriBlueContainer, NutriOnBlueContainer, Modifier.weight(1f))
        MacroChip(formatMacroGrams(carbsGrams), "Carbs", Color(0xFFF1F5F9), Color(0xFF334155), Modifier.weight(1f))
        MacroChip(formatMacroGrams(fatGrams), "Fat", Color(0xFFFEF3C7), Color(0xFF92400E), Modifier.weight(1f))
    }
}

@Composable
private fun MacroChip(
    value: String,
    label: String,
    bgColor: Color,
    fgColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = bgColor,
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.labelLarge, color = fgColor, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = fgColor.copy(alpha = 0.85f))
        }
    }
}

@Composable
fun OrderStatusChip(statusLabel: String, modifier: Modifier = Modifier) {
    val status = OrderStatus.fromLabel(statusLabel)
    val (bg, fg) = when (status) {
        OrderStatus.NEW -> NutriBlueContainer to NutriOnBlueContainer
        OrderStatus.ACCEPTED -> Color(0xFFE0E7FF) to Color(0xFF3730A3)
        OrderStatus.PREPARING -> NutriWarningContainer to Color(0xFF92400E)
        OrderStatus.READY_FOR_DELIVERY -> Color(0xFFCCFBF1) to Color(0xFF115E59)
        OrderStatus.OUT_FOR_DELIVERY -> NutriBlueContainer to NutriBlueSecondary
        OrderStatus.DELIVERED -> NutriGreenContainer to NutriOnGreenContainer
        OrderStatus.CANCELLED -> NutriErrorContainer to NutriError
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

/**
 * Explicit Indian UPI / Payment Gateway verification dialog.
 * Never marks payment as successful unless the user/gateway explicitly confirms the transaction.
 */
@Composable
fun PaymentGatewayDialog(
    amountInr: Double,
    paymentMethod: PaymentMethod,
    onLaunchUpiApp: () -> Unit,
    onGatewayConfirmed: (txnRef: String) -> Unit,
    onGatewayCancelled: () -> Unit
) {
    var utrInput by remember { mutableStateOf("") }
    var isVerifying by remember { mutableStateOf(false) }
    var gatewayError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onGatewayCancelled,
        icon = {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = "Secure Indian Payment Gateway",
                tint = NutriGreenPrimary
            )
        },
        title = {
            Text(
                text = "${paymentMethod.label} Gateway",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = NutriBlueContainer),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("NUTRICLOUD Kitchen Pay", style = MaterialTheme.typography.labelMedium, color = NutriOnBlueContainer)
                            Text("UPI ID: nutricloud.care@icici", style = MaterialTheme.typography.bodySmall, color = NutriOnBlueContainer)
                        }
                        Text(
                            text = formatInr(amountInr),
                            style = MaterialTheme.typography.titleLarge,
                            color = NutriGreenPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (paymentMethod != PaymentMethod.INDIAN_GATEWAY) {
                    OutlinedButton(
                        onClick = onLaunchUpiApp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Open ${paymentMethod.label} / UPI App")
                    }
                }

                Text(
                    text = "Enter the 12-digit UPI UTR / Gateway Reference ID returned after completing payment to verify and confirm your order.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = utrInput,
                    onValueChange = {
                        utrInput = it
                        gatewayError = null
                    },
                    label = { Text("UPI UTR / Gateway Ref ID") },
                    placeholder = { Text("e.g. 432981204512") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (gatewayError != null) {
                    Text(
                        text = gatewayError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = NutriError
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = utrInput.trim()
                    if (trimmed.length < 8) {
                        gatewayError = "Payment not confirmed: enter a valid 8+ character UPI UTR or Gateway Reference from your payment app."
                    } else {
                        isVerifying = true
                        onGatewayConfirmed(trimmed.uppercase())
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NutriGreenPrimary)
            ) {
                if (isVerifying) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Verify & Confirm Pay")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onGatewayCancelled) {
                Text("Cancel Payment")
            }
        }
    )
}
