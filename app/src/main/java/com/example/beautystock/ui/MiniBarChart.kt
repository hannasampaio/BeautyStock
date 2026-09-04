package com.example.beautystock.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.example.beautystock.R

/**
 * Gráfico de barras simples, desenhado à mão.
 *
 * Evita acrescentar uma biblioteca de gráficos ao projeto só para
 * mostrar meia dúzia de valores. Recebe os dados por [definirDados]
 * e desenha uma barra por valor, com a escala à esquerda.
 */
class MiniBarChart @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    estilo: Int = 0
) : View(context, attrs, estilo) {

    private val tintaBarra = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.beauty_primary)
    }

    private val tintaEixo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.beauty_border)
        strokeWidth = densidade(1f)
    }

    private val tintaTexto = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.beauty_text_muted)
        textSize = densidade(9f)
        textAlign = Paint.Align.RIGHT
    }

    private var valores: List<Int> = emptyList()

    /** Substitui os dados do gráfico e volta a desenhar. */
    fun definirDados(novos: List<Int>) {
        valores = novos
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (valores.isEmpty()) {
            return
        }

        val maximo = arredondarParaCima(valores.maxOrNull() ?: 0)

        val larguraEscala = densidade(22f)
        val margemBase = densidade(12f)
        val topo = densidade(4f)

        val esquerda = larguraEscala + densidade(4f)
        val base = height - margemBase
        val alturaUtil = base - topo

        desenharEscala(canvas, maximo, larguraEscala, topo, base)

        // Linha do eixo horizontal.
        canvas.drawLine(esquerda, base, width.toFloat(), base, tintaEixo)

        val espaco = (width - esquerda) / valores.size
        val largura = espaco * LARGURA_RELATIVA
        val raio = densidade(3f)

        valores.forEachIndexed { indice, valor ->

            val altura = if (maximo == 0) 0f else alturaUtil * valor / maximo
            val x = esquerda + espaco * indice + (espaco - largura) / 2

            canvas.drawRoundRect(
                RectF(x, base - altura, x + largura, base),
                raio,
                raio,
                tintaBarra
            )
        }
    }

    /** Escreve 0, 5, 10... à esquerda, com linhas de referência. */
    private fun desenharEscala(
        canvas: Canvas,
        maximo: Int,
        larguraEscala: Float,
        topo: Float,
        base: Float
    ) {

        if (maximo == 0) {
            return
        }

        val passo = passoDaEscala(maximo)

        var valor = 0

        while (valor <= maximo) {

            val y = base - (base - topo) * valor / maximo

            canvas.drawText(
                valor.toString(),
                larguraEscala,
                y + tintaTexto.textSize / 3,
                tintaTexto
            )

            valor += passo
        }
    }

    /** Arredonda o máximo para um número redondo, para a escala. */
    private fun arredondarParaCima(valor: Int): Int {

        if (valor <= 0) {
            return 0
        }

        val passo = passoDaEscala(valor)

        return ((valor + passo - 1) / passo) * passo
    }

    private fun passoDaEscala(maximo: Int): Int = when {
        maximo <= 10 -> 2
        maximo <= 25 -> 5
        maximo <= 60 -> 10
        else -> 25
    }

    private fun densidade(valor: Float): Float =
        valor * resources.displayMetrics.density

    companion object {
        /** Fração do espaço de cada barra que a barra ocupa. */
        private const val LARGURA_RELATIVA = 0.52f
    }
}
