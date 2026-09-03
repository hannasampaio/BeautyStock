package com.example.beautystock.util

import java.text.NumberFormat
import java.util.Locale

/**
 * Formatação de valores monetários e percentagens, em português.
 */
object Money {

    private val LOCALE = Locale("pt", "PT")

    private val CURRENCY: NumberFormat =
        NumberFormat.getCurrencyInstance(LOCALE)

    private val PERCENT: NumberFormat =
        NumberFormat.getNumberInstance(LOCALE).apply {
            minimumFractionDigits = 1
            maximumFractionDigits = 1
        }

    fun format(value: Double): String = CURRENCY.format(value)

    /** Formata uma margem, por exemplo "53,8 %". */
    fun percent(value: Double): String = "${PERCENT.format(value)} %"
}
