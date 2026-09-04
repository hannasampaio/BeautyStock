package com.example.beautystock.util

import androidx.annotation.DrawableRes
import com.example.beautystock.R

/**
 * Fotografia que representa cada categoria nos cartões do ecrã
 * inicial.
 *
 * São imagens de produtos já incluídas na aplicação: não há
 * ficheiros novos nem nomes inventados. Quando uma categoria não
 * tiver fotografia, fica o ícone da categoria.
 */
object CategoryImages {

    /** Fotografia representativa, ou 0 quando não existe. */
    @DrawableRes
    fun imageFor(category: String): Int = when (category) {
        "Cabelo" -> R.drawable.shampoo
        "Maquilhagem" -> R.drawable.batom
        "Perfumes" -> R.drawable.perfumefeminino
        "Cuidados de rosto" -> R.drawable.serum
        "Cuidados de corpo" -> R.drawable.cremehidratante
        "Acessórios" -> R.drawable.escovacabelo
        else -> 0
    }

    /** Categorias destacadas no ecrã inicial. */
    val DESTAQUES = listOf("Cabelo", "Maquilhagem", "Perfumes")
}
