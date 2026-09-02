package com.example.beautystock.util

import android.widget.TextView
import androidx.core.content.ContextCompat
import com.example.beautystock.R

/**
 * Classifica a quantidade em stock de um produto e aplica a cor
 * correspondente às etiquetas apresentadas na aplicação.
 *
 * Ter os limites num único sítio garante que a lista, os detalhes
 * e os alertas do ecrã inicial usam sempre os mesmos critérios.
 */
object StockLevel {

    /** Até esta quantidade o stock é considerado crítico. */
    const val LOW = 5

    /** Até esta quantidade o stock é considerado reduzido. */
    const val MEDIUM = 10

    /** Pinta uma etiqueta de acordo com o nível de stock indicado. */
    fun apply(label: TextView, quantity: Int) {

        val background = when {
            quantity <= LOW -> R.drawable.bg_stock_low
            quantity <= MEDIUM -> R.drawable.bg_stock_medium
            else -> R.drawable.bg_stock_available
        }

        val textColor = when {
            quantity <= LOW -> R.color.stock_low_text
            quantity <= MEDIUM -> R.color.stock_medium_text
            else -> R.color.stock_available_text
        }

        label.setBackgroundResource(background)

        label.setTextColor(
            ContextCompat.getColor(label.context, textColor)
        )
    }
}
