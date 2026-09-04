package com.example.beautystock.ui

import android.app.Activity
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import com.example.beautystock.databinding.SnackbarSuccessBinding
import com.google.android.material.snackbar.Snackbar

/**
 * Mensagem de sucesso com o aspeto da aplicação, em vez da
 * pastilha branca do sistema.
 *
 * Assenta na Snackbar do Material já usada no projeto: substitui-se
 * apenas o conteúdo por um layout próprio e ancora-se a mensagem à
 * barra de navegação inferior, para não tapar nada.
 */
object SuccessSnackbar {

    /** Margem lateral da mensagem, em dp. */
    private const val MARGEM = 16

    /**
     * @param activity ecrã onde a mensagem aparece.
     * @param anchor vista sobre a qual a mensagem fica, tipicamente
     *               a barra de navegação inferior.
     * @param titulo primeira linha, a negrito.
     * @param mensagem segunda linha.
     */
    fun show(
        activity: Activity,
        anchor: View?,
        titulo: String,
        mensagem: String
    ) {

        val raiz = activity.findViewById<View>(android.R.id.content)

        val snackbar = Snackbar.make(raiz, "", Snackbar.LENGTH_LONG)

        if (anchor != null) {
            snackbar.anchorView = anchor
        }

        val conteudo = SnackbarSuccessBinding.inflate(activity.layoutInflater)

        conteudo.txtSnackTitle.text = titulo
        conteudo.txtSnackMessage.text = mensagem

        val caixa = snackbar.view as ViewGroup

        // A caixa por omissão desaparece: fica só o nosso layout.
        caixa.setBackgroundColor(Color.TRANSPARENT)
        caixa.setPadding(0, 0, 0, 0)
        caixa.removeAllViews()
        caixa.addView(conteudo.root)

        val margem = (MARGEM * activity.resources.displayMetrics.density).toInt()

        (caixa.layoutParams as? ViewGroup.MarginLayoutParams)?.let { parametros ->
            parametros.setMargins(margem, margem, margem, margem)
            caixa.layoutParams = parametros
        }

        snackbar.show()
    }
}
