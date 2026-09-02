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

    /** Até esta quantidade o stock é crítico e deve ser reposto. */
    const val LOW = 5

    /** Até esta quantidade o stock é reduzido. */
    const val MEDIUM = 10

    /** Níveis possíveis de existências. */
    enum class Level { LOW, MEDIUM, AVAILABLE }

    /** Classifica uma quantidade. Separado da vista para ser testável. */
    fun levelOf(quantity: Int): Level = when {
        quantity <= LOW -> Level.LOW
        quantity <= MEDIUM -> Level.MEDIUM
        else -> Level.AVAILABLE
    }

    /** Pinta uma etiqueta de acordo com o nível de stock indicado. */
    fun apply(label: TextView, quantity: Int) {

        val level = levelOf(quantity)

        val background = when (level) {
            Level.LOW -> R.drawable.bg_stock_low
            Level.MEDIUM -> R.drawable.bg_stock_medium
            Level.AVAILABLE -> R.drawable.bg_stock_available
        }

        val textColor = when (level) {
            Level.LOW -> R.color.stock_low_text
            Level.MEDIUM -> R.color.stock_medium_text
            Level.AVAILABLE -> R.color.stock_available_text
        }

        label.setBackgroundResource(background)

        label.setTextColor(
            ContextCompat.getColor(label.context, textColor)
        )
    }
}
