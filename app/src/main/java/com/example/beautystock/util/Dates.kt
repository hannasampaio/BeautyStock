package com.example.beautystock.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Formatação das datas de validade dos produtos.
 */
object Dates {

    private val FORMAT = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "PT"))

    /** Devolve a data formatada, ou null quando não está definida. */
    fun format(millis: Long): String? =
        if (millis <= 0L) null else FORMAT.format(Date(millis))

    /** Indica se a data de validade já passou. */
    fun isExpired(millis: Long): Boolean =
        millis > 0L && millis < System.currentTimeMillis()
}
