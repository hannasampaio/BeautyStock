package com.example.beautystock.ui

import android.app.Activity
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import com.example.beautystock.R
import com.example.beautystock.databinding.ViewAppMessageBinding
import com.google.android.material.snackbar.Snackbar

/**
 * Mensagens da aplicação, com a identidade do BeautyStock em vez da
 * pastilha branca do sistema.
 *
 * Assenta na Snackbar do Material, já usada no projeto: substitui-se
 * o conteúdo por um layout próprio e, quando existe barra de
 * navegação inferior, a mensagem fica ancorada por cima dela.
 *
 * Para as mensagens que acontecem mesmo antes de um ecrã fechar há
 * [guardarPendente]: a mensagem fica à espera e é mostrada no ecrã
 * seguinte, que a apanha em [mostrarPendente].
 */
object AppMessage {

    /** Margem lateral da mensagem, em dp. */
    private const val MARGEM = 16

    /** Aspeto da mensagem conforme o que se quer comunicar. */
    enum class Tipo(val fundo: Int, val icone: Int) {
        SUCESSO(R.drawable.bg_message_success, R.drawable.check_circle_24px),
        ERRO(R.drawable.bg_message_error, R.drawable.block_24px),
        AVISO(R.drawable.bg_message_warning, R.drawable.warning_24px)
    }

    /** Mensagem à espera de ecrã onde ser mostrada. */
    private data class Pendente(
        val tipo: Tipo,
        val titulo: String,
        val detalhe: String?
    )

    private var pendente: Pendente? = null

    /** Mensagem de sucesso: roxo, com sinal de confirmação. */
    fun sucesso(activity: Activity, titulo: String, detalhe: String? = null) =
        mostrar(activity, Tipo.SUCESSO, titulo, detalhe)

    /** Mensagem de erro: vermelho. */
    fun erro(activity: Activity, titulo: String, detalhe: String? = null) =
        mostrar(activity, Tipo.ERRO, titulo, detalhe)

    /** Mensagem de aviso: âmbar. */
    fun aviso(activity: Activity, titulo: String, detalhe: String? = null) =
        mostrar(activity, Tipo.AVISO, titulo, detalhe)

    /**
     * Guarda uma mensagem para o ecrã seguinte.
     *
     * Serve para os casos em que o ecrã atual fecha logo a seguir: a
     * mensagem desapareceria com ele.
     */
    fun guardarPendente(tipo: Tipo, titulo: String, detalhe: String? = null) {
        pendente = Pendente(tipo, titulo, detalhe)
    }

    /**
     * Mostra a mensagem que tenha ficado à espera, se existir.
     *
     * A mensagem é consumida, para não voltar a aparecer.
     */
    fun mostrarPendente(activity: Activity) {

        if (activity.isFinishing) {
            return
        }

        val mensagem = pendente ?: return

        pendente = null

        mostrar(activity, mensagem.tipo, mensagem.titulo, mensagem.detalhe)
    }

    private fun mostrar(
        activity: Activity,
        tipo: Tipo,
        titulo: String,
        detalhe: String?
    ) {

        if (activity.isFinishing) {
            return
        }

        val raiz = activity.findViewById<View>(android.R.id.content) ?: return

        val snackbar = Snackbar.make(raiz, "", Snackbar.LENGTH_LONG)

        // Se o ecrã tiver barra de navegação inferior, a mensagem
        // fica por cima dela em vez de a tapar.
        activity.findViewById<View>(R.id.bottomNav)?.let { barra ->
            snackbar.anchorView = barra
        }

        val conteudo = ViewAppMessageBinding.inflate(activity.layoutInflater)

        conteudo.caixaMensagem.setBackgroundResource(tipo.fundo)
        conteudo.imgMensagem.setImageResource(tipo.icone)
        conteudo.txtMensagemTitulo.text = titulo

        if (detalhe.isNullOrBlank()) {
            conteudo.txtMensagemDetalhe.visibility = View.GONE
        } else {
            conteudo.txtMensagemDetalhe.text = detalhe
        }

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
