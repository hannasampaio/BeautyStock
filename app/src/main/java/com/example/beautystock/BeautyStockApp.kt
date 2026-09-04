package com.example.beautystock

import android.app.Application
import com.example.beautystock.util.AppLanguage

/**
 * Arranque da aplicação.
 *
 * Serve para fixar o idioma antes de o primeiro ecrã aparecer: sem
 * isto, a aplicação abriria no idioma do telemóvel.
 */
class BeautyStockApp : Application() {

    override fun onCreate() {
        super.onCreate()

        AppLanguage.aplicarGuardado(this)
    }
}
