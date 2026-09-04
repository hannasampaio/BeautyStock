package com.example.beautystock.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.beautystock.R
import com.example.beautystock.database.AppDatabase
import com.example.beautystock.ui.AppMessage
import com.example.beautystock.ui.SystemBars
import com.example.beautystock.databinding.ActivityMainBinding
import com.example.beautystock.databinding.ItemLowStockBinding
import com.example.beautystock.model.ProductModel
import com.example.beautystock.ui.BottomNav
import com.example.beautystock.util.Categories
import com.example.beautystock.util.ProductImage
import com.example.beautystock.util.StockLevel
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Ecrã inicial da aplicação.
 *
 * Resume o estado do stock — total de produtos, categorias, produtos
 * em alerta e esgotados — e dá acesso rápido às ações mais usadas.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var database: AppDatabase

    /** Nome do utilizador que iniciou sessão. */
    private var displayName: String = "Administrador"

    /** Produtos que precisam de reposição ou já esgotaram. */
    private var atencao: List<ProductModel> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        SystemBars.apply(binding.rootMain)

        database = AppDatabase.getDatabase(this)

        BottomNav.setup(this, binding.bottomNav, R.id.nav_inicio)

        mostrarBoasVindas()
        configurarEventos()
        mostrarMensagemDeContaCriada()
    }

    override fun onResume() {
        super.onResume()

        // O resumo é recalculado sempre que se regressa a este ecrã.
        atualizarResumo()

        // Mensagem que tenha ficado do ecrã anterior.
        AppMessage.mostrarPendente(this)
    }

    /** Mensagem de boas-vindas com o nome do utilizador autenticado. */
    private fun mostrarBoasVindas() {

        val nome = intent.getStringExtra(EXTRA_USER_DISPLAY_NAME).orEmpty()

        if (nome.isNotBlank()) {
            displayName = nome
        }

        binding.txtWelcome.text = getString(R.string.boas_vindas, displayName)

        binding.txtGreetingMessage.text =
            getString(R.string.saudacao_completa, saudacaoDoDia())
    }

    /**
     * Dá as boas-vindas a quem acabou de criar conta.
     *
     * O aviso é consumido do intent depois de mostrado, para não
     * voltar a aparecer ao rodar o ecrã nem ao regressar a este.
     */
    private fun mostrarMensagemDeContaCriada() {

        if (!intent.getBooleanExtra(EXTRA_CONTA_CRIADA, false)) {
            return
        }

        intent.removeExtra(EXTRA_CONTA_CRIADA)

        val primeiroNome = displayName.trim().substringBefore(' ')

        AppMessage.sucesso(
            activity = this,
            titulo = getString(R.string.msg_conta_criada_titulo),
            detalhe = getString(R.string.msg_conta_criada_nome, primeiroNome)
        )
    }

    /** Devolve "Bom dia", "Boa tarde" ou "Boa noite" conforme a hora. */
    private fun saudacaoDoDia(): String {

        val hora = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

        return when {
            hora < 12 -> getString(R.string.saudacao_manha)
            hora < 20 -> getString(R.string.saudacao_tarde)
            else -> getString(R.string.saudacao_noite)
        }
    }

    /** Atualiza os quatro contadores e a lista de alertas. */
    private fun atualizarResumo() {

        lifecycleScope.launch {

            val dao = database.productDao()

            val esgotados = dao.getOutOfStock()
            val stockBaixo = dao.getLowStock()

            binding.txtProductCount.text = dao.countProducts().toString()
            binding.txtCategoryCount.text = Categories.LIST.size.toString()
            binding.txtLowCount.text = stockBaixo.size.toString()
            binding.txtOutCount.text = esgotados.size.toString()

            // Os esgotados aparecem primeiro por serem mais urgentes.
            atencao = esgotados + stockBaixo

            mostrarListaDeAlertas()
        }
    }

    /**
     * Preenche a lista "A precisar de atenção" com, no máximo, os
     * primeiros produtos. O resto vê-se no ecrã de produtos.
     */
    private fun mostrarListaDeAlertas() {

        binding.containerLowStock.removeAllViews()

        val vazio = atencao.isEmpty()

        binding.txtEmptyLowStock.visibility =
            if (vazio) View.VISIBLE else View.GONE

        binding.btnVerTodos.visibility =
            if (vazio) View.GONE else View.VISIBLE

        atencao.take(MAX_ALERTAS).forEach { produto ->

            val linha = ItemLowStockBinding.inflate(
                layoutInflater,
                binding.containerLowStock,
                false
            )

            val nivel = StockLevel.levelOf(produto)

            linha.txtName.text = produto.name
            linha.txtCategory.text = produto.category

            linha.txtQuantity.text = getString(
                R.string.formato_unidades_curto,
                produto.quantity
            )

            linha.txtQuantity.setBackgroundResource(nivel.pillRes)
            linha.txtQuantity.setTextColor(getColor(nivel.textColorRes))
            linha.viewEdge.setBackgroundResource(nivel.edgeRes)

            ProductImage.load(linha.imgProduct, produto.imageUri)

            linha.root.setOnClickListener {
                abrirDetalhe(produto.id)
            }

            binding.containerLowStock.addView(linha.root)
        }
    }

    private fun configurarEventos() {

        binding.layoutSearch.setOnClickListener { abrirProdutos() }

        binding.cardProdutos.setOnClickListener { abrirProdutos() }
        binding.cardCategorias.setOnClickListener { abrirCategorias() }

        binding.cardLowStock.setOnClickListener {
            abrirProdutos(ProductsActivity.FILTRO_STOCK_BAIXO)
        }

        binding.cardOutOfStock.setOnClickListener {
            abrirProdutos(ProductsActivity.FILTRO_ESGOTADOS)
        }

        binding.btnNovoProduto.setOnClickListener {
            startActivity(Intent(this, AddProductActivity::class.java))
        }

        binding.btnVerStock.setOnClickListener { abrirProdutos() }
        binding.btnCategorias.setOnClickListener { abrirCategorias() }

        binding.btnVerTodos.setOnClickListener {
            abrirProdutos(ProductsActivity.FILTRO_STOCK_BAIXO)
        }

        binding.btnNotifications.setOnClickListener { mostrarAlertasDeStock() }

        binding.btnProfile.setOnClickListener { mostrarMenu() }
    }

    private fun abrirProdutos(filtro: String? = null) {

        val intent = Intent(this, ProductsActivity::class.java)

        if (filtro != null) {
            intent.putExtra(ProductsActivity.EXTRA_FILTRO_ESTADO, filtro)
        }

        startActivity(intent)
    }

    private fun abrirCategorias() {
        startActivity(Intent(this, CategoriesActivity::class.java))
    }

    private fun abrirDetalhe(productId: Int) {

        val intent = Intent(this, ProductDetailsActivity::class.java)

        intent.putExtra(ProductDetailsActivity.EXTRA_PRODUCT_ID, productId)

        startActivity(intent)
    }

    /** Menu do utilizador, com o logout. */
    private fun mostrarMenu() {

        val opcoes = arrayOf(
            getString(R.string.menu_registar),
            getString(R.string.menu_consultar),
            getString(R.string.menu_terminar_sessao)
        )

        AlertDialog.Builder(this)
            .setTitle(displayName)
            .setItems(opcoes) { _, opcaoSelecionada ->

                when (opcaoSelecionada) {
                    0 -> startActivity(
                        Intent(this, AddProductActivity::class.java)
                    )

                    1 -> abrirProdutos()

                    2 -> mostrarDialogoLogout()
                }
            }
            .show()
    }

    /** Lista, em detalhe, os produtos que precisam de reposição. */
    private fun mostrarAlertasDeStock() {

        val mensagem = if (atencao.isEmpty()) {
            getString(R.string.msg_stock_suficiente)
        } else {
            atencao.joinToString("\n") { produto ->
                "• ${produto.name} — ${produto.quantity} un."
            }
        }

        AlertDialog.Builder(this)
            .setTitle(R.string.titulo_stock_baixo)
            .setMessage(mensagem)
            .setPositiveButton(R.string.acao_ver_produtos) { _, _ ->
                abrirProdutos(ProductsActivity.FILTRO_STOCK_BAIXO)
            }
            .setNegativeButton(R.string.acao_fechar, null)
            .show()
    }

    private fun mostrarDialogoLogout() {

        AlertDialog.Builder(this)
            .setTitle(R.string.titulo_logout)
            .setMessage(R.string.msg_logout)
            .setNegativeButton(R.string.acao_cancelar, null)
            .setPositiveButton(R.string.acao_sair) { _, _ -> terminarSessao() }
            .show()
    }

    /** Fecha a sessão e regressa ao ecrã de login. */
    private fun terminarSessao() {

        val intent = Intent(this, LoginActivity::class.java)

        // Limpa o histórico para que o botão "voltar" não regresse
        // ao interior da aplicação depois do logout.
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }

    companion object {

        const val EXTRA_USER_DISPLAY_NAME = "USER_DISPLAY_NAME"

        /** Assinala que o utilizador acabou de criar a conta. */
        const val EXTRA_CONTA_CRIADA = "extra_conta_criada"

        /** Número de produtos mostrados no resumo do ecrã inicial. */
        private const val MAX_ALERTAS = 4
    }
}
