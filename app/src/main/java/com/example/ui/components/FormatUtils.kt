package com.example.ui.components

import java.text.NumberFormat
import java.util.Locale

private val indianNumberFormat: NumberFormat = NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN"))

fun formatIndianNumber(amount: Int): String = indianNumberFormat.format(amount)

fun formatRupees(amount: Int): String = "₹${indianNumberFormat.format(amount)}"
