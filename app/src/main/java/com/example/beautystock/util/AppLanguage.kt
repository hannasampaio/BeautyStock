package com.example.beautystock.util

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

/**
 * Idioma da aplicação.
 *
 * A aplicação abre sempre em português, mesmo que o telemóvel
 * esteja noutro idioma; só passa a inglês se o utilizador o
 * escolher na página "Mais". A escolha é guardada aqui, e não no
 * armazenamento automático do AppCompat, para se saber com certeza
 * se já houve uma escolha ou se é a primeira abertura.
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
     * Aplica o idioma guardado. Deve ser chamado no arranque, antes
     * de qualquer ecrã ser desenhado.
     */
    fun aplicarGuardado(context: Context) {
        aplicar(atual(context))
    }

    /** Guarda e aplica um idioma novo. */
    fun definir(context: Context, etiqueta: String) {

        preferencias(context)
            .edit()
            .putString(CHAVE, etiqueta)
            .apply()

        aplicar(etiqueta)
    }

    private fun aplicar(etiqueta: String) {

        val atualNoSistema = AppCompatDelegate.getApplicationLocales()
            .toLanguageTags()
            .take(2)

        // Só mexe quando é mesmo preciso: mudar o idioma recria os
        // ecrãs, e não vale a pena fazê-lo a cada arranque.
        if (atualNoSistema == etiqueta) {
            return
        }

        AppCompatDelegate.setApplicationLocales(
            LocaleListCompat.forLanguageTags(etiqueta)
        )
    }

    private fun preferencias(context: Context) =
        context.applicationContext.getSharedPreferences(
            FICHEIRO,
            Context.MODE_PRIVATE
        )
}
