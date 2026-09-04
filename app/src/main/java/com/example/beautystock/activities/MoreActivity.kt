package com.example.beautystock.activities

import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.example.beautystock.R
import com.example.beautystock.databinding.ActivityMoreBinding
import com.example.beautystock.databinding.ItemMoreOptionBinding
import com.example.beautystock.ui.AppMessage
import com.example.beautystock.ui.BottomNav
import com.example.beautystock.ui.SystemBars

/**
 * Página "Mais": reúne o que não cabe nos outros três separadores.
 *
 * As opções são declaradas em [Opcao] e desenhadas a partir do
 * mesmo layout, agrupadas em três cartões. As que ainda não têm
 * ecrã continuam visíveis, mas avisam que estão para breve — não
 * há ecrãs vazios.
 */
class MoreActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMoreBinding

    /** Nome do utilizador, recebido do ecrã anterior. */
    private var displayName: String = ""

    /**
     * Uma linha da página.
     *
     * @param destino ecrã a abrir; nulo quando ainda não existe.
     * @param acao alternativa ao ecrã, para opções que se resolvem
     *             ali mesmo, como a escolha do idioma.
     */
    private data class Opcao(
        @DrawableRes val icone: Int,
        @StringRes val titulo: Int,
        @StringRes val descricao: Int,
        val destino: Class<out AppCompatActivity>? = null,
        val acao: (() -> Unit)? = null
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMoreBinding.inflate(layoutInflater)
        setContentView(binding.root)

        SystemBars.apply(binding.rootMore)

        displayName = intent.getStringExtra(
            MainActivity.EXTRA_USER_DISPLAY_NAME
        ).orEmpty()

        BottomNav.setup(this, binding.bottomNav, R.id.nav_mais)

        mostrarOpcoes()

        binding.txtVersao.text = getString(R.string.mais_versao, versaoInstalada())

        binding.btnTerminarSessao.setOnClickListener { confirmarLogout() }

        binding.btnProfile.setOnClickListener {
            abrirOuAvisar(
                Opcao(
                    icone = R.drawable.outline_account_circle_24,
                    titulo = R.string.mais_perfil,
                    descricao = R.string.mais_perfil_descricao
                )
            )
        }
    }

    override fun onResume() {
        super.onResume()

        AppMessage.mostrarPendente(this)
    }

    /** Versão declarada no manifesto, sem depender do BuildConfig. */
    private fun versaoInstalada(): String = try {
        packageManager.getPackageInfo(packageName, 0).versionName.orEmpty()
    } catch (erro: android.content.pm.PackageManager.NameNotFoundException) {
        ""
    }

    private fun mostrarOpcoes() {

        val gestao = listOf(
            Opcao(
                R.drawable.category_24px,
                R.string.mais_categorias,
                R.string.mais_categorias_descricao,
                CategoriesActivity::class.java
            ),
            Opcao(
                R.drawable.trending_up_24px,
                R.string.mais_relatorios,
                R.string.mais_relatorios_descricao
            ),
            Opcao(
                R.drawable.dashboard_24px,
                R.string.mais_estatisticas,
                R.string.mais_estatisticas_descricao,
                MainActivity::class.java
            ),
            Opcao(
                R.drawable.swap_vert_24px,
                R.string.mais_movimentos,
                R.string.mais_movimentos_descricao
            )
        )

        val conta = listOf(
            Opcao(
                R.drawable.outline_account_circle_24,
                R.string.mais_perfil,
                R.string.mais_perfil_descricao
            ),
            Opcao(
                R.drawable.notifications_24px,
                R.string.mais_notificacoes,
                R.string.mais_notificacoes_descricao
            ),
            Opcao(
                icone = R.drawable.language_24px,
                titulo = R.string.mais_idioma,
                descricao = R.string.mais_idioma_descricao,
                acao = { escolherIdioma() }
            ),
            Opcao(
                R.drawable.list_alt_24px,
                R.string.mais_definicoes,
                R.string.mais_definicoes_descricao
            )
        )

        val ajuda = listOf(
            Opcao(
                R.drawable.check_circle_24px,
                R.string.mais_ajuda,
                R.string.mais_ajuda_descricao
            ),
            Opcao(
                R.drawable.shopping_bag_24px,
                R.string.mais_sobre,
                R.string.mais_sobre_descricao
            )
        )

        encherGrupo(binding.grupoGestao, gestao)
        encherGrupo(binding.grupoConta, conta)
        encherGrupo(binding.grupoAjuda, ajuda)
    }

    private fun encherGrupo(grupo: ViewGroup, opcoes: List<Opcao>) {

        grupo.removeAllViews()

        opcoes.forEach { opcao ->

            val linha = ItemMoreOptionBinding.inflate(
                layoutInflater,
                grupo,
                false
            )

            linha.imgOpcao.setImageResource(opcao.icone)
            linha.txtOpcaoTitulo.setText(opcao.titulo)
            linha.txtOpcaoDescricao.setText(opcao.descricao)

            linha.root.setOnClickListener { abrirOuAvisar(opcao) }

            grupo.addView(linha.root)
        }
    }

    /**
     * Abre o ecrã da opção. Quando ainda não existe, avisa com a
     * mensagem da aplicação em vez de abrir um ecrã vazio.
     */
    private fun abrirOuAvisar(opcao: Opcao) {

        val acao = opcao.acao

        if (acao != null) {
            acao()
            return
        }

        val destino = opcao.destino

        if (destino == null) {
            AppMessage.aviso(
                activity = this,
                titulo = getString(R.string.msg_em_breve_titulo),
                detalhe = getString(
                    R.string.msg_em_breve,
                    getString(opcao.titulo)
                )
            )
            return
        }

        val intent = Intent(this, destino)

        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP

        startActivity(intent)
    }

    /**
     * Escolha do idioma da aplicação.
     *
     * Usa as "per-app languages" do AppCompat: o idioma fica
     * guardado pela própria biblioteca e os ecrãs são recriados
     * já traduzidos, sem reiniciar a aplicação.
     */
    private fun escolherIdioma() {

        val idiomas = arrayOf(
            getString(R.string.idioma_portugues),
            getString(R.string.idioma_ingles)
        )

        val etiquetas = listOf("pt", "en")

        val atual = AppCompatDelegate.getApplicationLocales()
            .toLanguageTags()
            .take(2)

        val selecionado = etiquetas.indexOf(atual).coerceAtLeast(0)

        AlertDialog.Builder(this)
            .setTitle(R.string.titulo_idioma)
            .setSingleChoiceItems(idiomas, selecionado) { dialogo, escolhido ->

                dialogo.dismiss()

                AppCompatDelegate.setApplicationLocales(
                    LocaleListCompat.forLanguageTags(etiquetas[escolhido])
                )

                // O ecrã é recriado no idioma novo, por isso a
                // confirmação é escrita já nesse idioma e fica
                // pendente para aparecer depois.
                val traduzido = contextoDoIdioma(etiquetas[escolhido])

                AppMessage.guardarPendente(
                    tipo = AppMessage.Tipo.SUCESSO,
                    titulo = traduzido.getString(R.string.msg_idioma_titulo),
                    detalhe = traduzido.getString(R.string.msg_idioma)
                )
            }
            .setNegativeButton(R.string.acao_cancelar, null)
            .show()
    }

    /** Contexto com os textos de um idioma, sem mudar o da aplicação. */
    private fun contextoDoIdioma(etiqueta: String): android.content.Context {

        val configuracao = android.content.res.Configuration(
            resources.configuration
        )

        configuracao.setLocale(java.util.Locale.forLanguageTag(etiqueta))

        return createConfigurationContext(configuracao)
    }

    private fun confirmarLogout() {

        AlertDialog.Builder(this)
            .setTitle(R.string.titulo_terminar_sessao)
            .setMessage(R.string.msg_logout)
            .setNegativeButton(R.string.acao_cancelar, null)
            .setPositiveButton(R.string.menu_terminar_sessao) { _, _ ->
                terminarSessao()
            }
            .show()
    }

    /** Fecha a sessão e regressa ao login, sem deixar histórico. */
    private fun terminarSessao() {

        val intent = Intent(this, LoginActivity::class.java)

        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }
}
