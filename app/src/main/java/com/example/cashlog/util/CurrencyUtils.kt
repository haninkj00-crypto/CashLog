package com.example.cashlog.util

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

fun formatEuroCents(value: Long): String =
    NumberFormat.getCurrencyInstance(Locale.GERMANY).format(BigDecimal.valueOf(value, 2))
