package com.example.ui.components

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val indianLocale = Locale("en", "IN")

fun formatInr(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(indianLocale)
    formatter.maximumFractionDigits = if (amount % 1.0 == 0.0) 0 else 2
    val formatted = formatter.format(amount)
    return if (formatted.startsWith("₹")) formatted else "₹${String.format(indianLocale, "%.0f", amount)}"
}

fun formatIndianDateTime(millis: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", indianLocale)
    return sdf.format(Date(millis))
}

val INDIAN_STATES = listOf(
    "Karnataka",
    "Maharashtra",
    "Delhi",
    "Tamil Nadu",
    "Telangana",
    "Kerala",
    "West Bengal",
    "Gujarat",
    "Rajasthan",
    "Uttar Pradesh",
    "Punjab",
    "Haryana"
)

val DELIVERY_TIME_SLOTS = listOf(
    "07:30 AM - 08:30 AM (Breakfast)",
    "10:30 AM - 11:30 AM (Mid-Morning)",
    "12:30 PM - 01:30 PM (Lunch)",
    "04:00 PM - 05:00 PM (Evening Juice/Snack)",
    "07:30 PM - 08:30 PM (Dinner)",
    "Express Clinical Dispatch (45 mins)"
)
