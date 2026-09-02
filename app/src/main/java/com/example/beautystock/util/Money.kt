package com.example.beautystock.util

import java.text.NumberFormat
import java.util.Locale

/**
 * Formatação de valores monetários em euros, no formato português.
 */
object Money {

    private val FORMATTER: NumberFormat =
        NumberFormat.getCurrencyInstance(Locale("pt", "PT"))

    fun format(value: Double): String = FORMATTER.format(value)
}
