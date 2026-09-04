package com.example.beautystock.util

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/**
 * Envolve o contexto de um ecrã no idioma escolhido.
 *
 * É este o mecanismo que garante que a aplicação abre em português
 * mesmo num telemóvel configurado noutro idioma: sem isto, o
 * Android escolheria sozinho a pasta de textos que corresponde ao
 * idioma do sistema.
 */
object LocaleWrapper {

    /** Contexto com os textos do idioma guardado. */
    fun aplicar(base: Context): Context {

        val idioma = Locale.forLanguageTag(AppLanguage.atual(base))

        Locale.setDefault(idioma)

        val configuracao = Configuration(base.resources.configuration)

        configuracao.setLocale(idioma)
        configuracao.setLayoutDirection(idioma)

        return base.createConfigurationContext(configuracao)
    }

    /** Idioma que um ecrã está mesmo a mostrar. */
    fun idiomaEmUso(context: Context): String =
        context.resources.configuration.locales[0].language
}
