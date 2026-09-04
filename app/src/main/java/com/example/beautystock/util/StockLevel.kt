package com.example.beautystock.util

import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import com.example.beautystock.R
import com.example.beautystock.model.ProductModel

/**
 * Classifica as existências de um produto e aplica a cor
 * correspondente às etiquetas apresentadas na aplicação.
 *
 * Ter esta lógica num único sítio garante que a lista, os detalhes,
 * os filtros e os alertas usam sempre os mesmos critérios.
 */
object StockLevel {

    /** Stock mínimo assumido quando o produto não define um. */
    const val DEFAULT_MIN = 5

    /**
     * Estados possíveis das existências.
     *
     * Cada estado conhece as cores e os textos que lhe correspondem,
     * evitando repetir `when` por todos os ecrãs.
     */
    enum class Level(
        @param:StringRes val labelRes: Int,
        @param:DrawableRes val pillRes: Int,
        @param:DrawableRes val edgeRes: Int,
        @param:ColorRes val textColorRes: Int,
        @param:DrawableRes val iconRes: Int
    ) {
        OUT(
            R.string.estado_esgotado,
            R.drawable.bg_pill_out,
            R.drawable.bg_edge_out,
            R.color.stock_out_text,
            R.drawable.delete_forever_24px
        ),
        LOW(
            R.string.estado_stock_baixo,
            R.drawable.bg_pill_low,
            R.drawable.bg_edge_low,
            R.color.stock_low_text,
            R.drawable.notifications_active_24px
        ),
        OK(
            R.string.estado_em_stock,
            R.drawable.bg_pill_ok,
            R.drawable.bg_edge_ok,
            R.color.stock_ok_text,
            R.drawable.check_box_24px
        )
    }

    /** Classifica uma quantidade. Separado da vista para ser testável. */
    fun levelOf(quantity: Int, minStock: Int = DEFAULT_MIN): Level = when {
        quantity <= 0 -> Level.OUT
        quantity <= minStock -> Level.LOW
        else -> Level.OK
    }

    fun levelOf(product: ProductModel): Level =
        levelOf(product.quantity, product.minStock)

    /**
     * Preenche uma etiqueta com o estado do produto: fundo, cor do
     * texto, ícone e legenda.
     */
    fun applyPill(label: TextView, product: ProductModel) {

        val level = levelOf(product)
        val context = label.context

        label.setText(level.labelRes)
        label.setBackgroundResource(level.pillRes)

        val color = ContextCompat.getColor(context, level.textColorRes)

        label.setTextColor(color)
        label.setCompoundDrawablesRelativeWithIntrinsicBounds(
            level.iconRes, 0, 0, 0
        )
        label.compoundDrawableTintList =
            ContextCompat.getColorStateList(context, level.textColorRes)
    }
}
