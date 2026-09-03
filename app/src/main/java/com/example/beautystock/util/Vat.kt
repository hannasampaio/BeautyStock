package com.example.beautystock.util

/**
 * Taxas de IVA aplicáveis aos produtos, em Portugal continental.
 */
object Vat {

    val RATES = listOf(23, 13, 6)

    const val DEFAULT = 23

    /** Texto apresentado na lista pendente, por exemplo "Normal (23 %)". */
    fun label(rate: Int): String = when (rate) {
        23 -> "Normal (23 %)"
        13 -> "Intermédia (13 %)"
        6 -> "Reduzida (6 %)"
        else -> "$rate %"
    }

    val LABELS: List<String> = RATES.map { label(it) }

    /** Converte o texto escolhido de volta para a percentagem. */
    fun rateFrom(label: String): Int =
        RATES.firstOrNull { Vat.label(it) == label } ?: DEFAULT
}
