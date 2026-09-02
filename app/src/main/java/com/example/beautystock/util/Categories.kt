package com.example.beautystock.util

/**
 * Lista central das categorias da aplicação.
 *
 * Fica num único sítio para que o formulário de registo, o filtro
 * da lista e o resumo do ecrã inicial usem sempre os mesmos valores.
 */
object Categories {

    const val ALL = "Todas"

    val LIST = listOf(
        "Maquilhagem",
        "Perfumes",
        "Cuidados de rosto",
        "Cuidados de corpo",
        "Cabelo",
        "Acessórios"
    )

    /** Categorias precedidas da opção "Todas", usada para limpar o filtro. */
    val LIST_WITH_ALL = listOf(ALL) + LIST
}
