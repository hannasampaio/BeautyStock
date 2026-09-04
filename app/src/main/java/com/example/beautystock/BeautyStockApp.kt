package com.example.beautystock

import android.app.Application
import android.content.Context
import com.example.beautystock.util.LocaleWrapper

/**
 * Arranque da aplicação.
 *
 * Fixa o idioma escolhido também fora dos ecrãs — em textos lidos
 * a partir do contexto da aplicação, como os das mensagens.
 */
class BeautyStockApp : Application() {

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(LocaleWrapper.aplicar(base))
    }
}
