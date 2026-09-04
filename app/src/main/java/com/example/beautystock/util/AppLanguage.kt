package com.example.beautystock.util

import android.content.Context

/**
 * Idioma da aplicação.
 *
 * A aplicação abre sempre em português, mesmo que o telemóvel
 * esteja noutro idioma; só passa a inglês se o utilizador o
 * escolher na página "Mais".
 *
 * Guarda apenas a preferência: quem a aplica aos ecrãs é o
 * [LocaleWrapper], a partir da BaseActivity.
 */
object AppLanguage {

    /** Idioma usado enquanto o utilizador não escolher outro. */
    const val POR_OMISSAO = "pt"

    private const val FICHEIRO = "beautystock_preferencias"
    private const val CHAVE = "idioma"

    /** Etiqueta do idioma em uso ("pt" ou "en"). */
    fun atual(context: Context): String =
        preferencias(context).getString(CHAVE, POR_OMISSAO) ?: POR_OMISSAO

    /**
     * Guarda um idioma novo.
     *
     * Os ecrãs aplicam-no ao serem criados, através da BaseActivity.
     */
    fun definir(context: Context, etiqueta: String) {

        preferencias(context)
            .edit()
            .putString(CHAVE, etiqueta)
            .apply()
    }

    // Usa o contexto tal como vem: durante o arranque da aplicação
    // ainda não existe applicationContext.
    private fun preferencias(context: Context) =
        context.getSharedPreferences(FICHEIRO, Context.MODE_PRIVATE)
}
