package com.example.beautystock.util

import com.example.beautystock.R

/**
 * Perguntas de segurança oferecidas no registo.
 *
 * A conta guarda apenas o índice da pergunta escolhida, para os
 * textos poderem ser traduzidos sem alterar os dados gravados.
 */
object SecurityQuestions {

    /** Textos das perguntas, pela ordem em que aparecem na lista. */
    val PERGUNTAS = listOf(
        R.string.pergunta_animal,
        R.string.pergunta_cidade,
        R.string.pergunta_escola,
        R.string.pergunta_professor,
        R.string.pergunta_cor
    )

    /** Índice válido, mesmo que a lista encolha numa versão futura. */
    fun indiceValido(indice: Int): Int =
        if (indice in PERGUNTAS.indices) indice else 0

    /** Texto da pergunta guardada numa conta. */
    fun textoDe(indice: Int): Int = PERGUNTAS[indiceValido(indice)]
}
