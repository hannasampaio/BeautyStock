package com.example.beautystock.ui

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import com.example.beautystock.util.AppLanguage
import com.example.beautystock.util.LocaleWrapper

/**
 * Base de todos os ecrãs.
 *
 * Trata de uma única coisa: garantir que o ecrã é desenhado no
 * idioma escolhido pelo utilizador, e não no do telemóvel.
 */
abstract class BaseActivity : AppCompatActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleWrapper.aplicar(newBase))
    }

    override fun onResume() {
        super.onResume()

        // Um ecrã que já estava aberto quando o idioma mudou é
        // recriado ao voltar a ele, para não ficar meio traduzido.
        if (LocaleWrapper.idiomaEmUso(this) != AppLanguage.atual(this)) {
            recreate()
        }
    }
}
