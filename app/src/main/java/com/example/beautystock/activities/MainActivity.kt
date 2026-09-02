package com.example.beautystock.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.beautystock.R
import com.example.beautystock.database.AppDatabase
import com.example.beautystock.databinding.ActivityMainBinding
import com.example.beautystock.model.ProductModel
import com.example.beautystock.util.Categories
import com.example.beautystock.util.StockLevel
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Menu principal da aplicação.
 *
 * Dá acesso ao registo de produtos, à consulta de produtos e ao
 * logout, e resume o estado do stock num relance.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var database: AppDatabase

    /** Nome do utilizador que iniciou sessão. */
    private var displayName: String = "Administrador"

    /** Produtos que precisam de reposição. */
    private var lowStockProducts: List<ProductModel> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = AppDatabase.getDatabase(this)

        mostrarBoasVindas()
        configurarEventos()
    }

    override fun onResume() {
        super.onResume()

        // O resumo é recalculado sempre que se regressa a este ecrã.
        atualizarResumo()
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

    /** Devolve "Bom dia", "Boa tarde" ou "Boa noite" conforme a hora. */
    private fun saudacaoDoDia(): String {

        val hora = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

        return when {
            hora < 12 -> getString(R.string.saudacao_manha)
            hora < 20 -> getString(R.string.saudacao_tarde)
            else -> getString(R.string.saudacao_noite)
        }
    }

    /** Atualiza os contadores e o aviso de stock baixo. */
    private fun atualizarResumo() {

        lifecycleScope.launch {

            val dao = database.productDao()

            binding.txtProductCount.text = dao.countProducts().toString()
            binding.txtCategoryCount.text = Categories.LIST.size.toString()

            lowStockProducts = dao.getProductsByQuantityAscending()
                .filter { it.quantity <= StockLevel.LOW }

            mostrarAvisoStockBaixo()
        }
    }

    /**
     * Mostra, no topo do ecrã, quais os produtos que estão a ficar
     * sem stock. O cartão fica escondido quando não há nenhum.
     */
    private fun mostrarAvisoStockBaixo() {

        if (lowStockProducts.isEmpty()) {
            binding.cardLowStock.visibility = View.GONE
            return
        }

        binding.cardLowStock.visibility = View.VISIBLE

        binding.txtLowStockTitle.text = resources.getQuantityString(
            R.plurals.contagem_stock_baixo,
            lowStockProducts.size,
            lowStockProducts.size
        )

        binding.txtLowStockNames.text =
            lowStockProducts.joinToString(", ") { produto ->
                "${produto.name} (${produto.quantity})"
            }
    }

    private fun configurarEventos() {

        binding.cardAddProduct.setOnClickListener {
            startActivity(Intent(this, AddProductActivity::class.java))
        }

        binding.cardViewProducts.setOnClickListener {
            abrirProdutos()
        }

        binding.cardCategories.setOnClickListener {
            abrirProdutos()
        }

        binding.cardLowStock.setOnClickListener {
            mostrarAlertasDeStock()
        }

        binding.btnMenu.setOnClickListener {
            mostrarMenu()
        }

        binding.btnNotifications.setOnClickListener {
            mostrarAlertasDeStock()
        }
    }

    private fun abrirProdutos() {
        startActivity(Intent(this, ProductsActivity::class.java))
    }

    /** Menu com as funcionalidades principais da aplicação. */
    private fun mostrarMenu() {

        val opcoes = arrayOf(
            getString(R.string.menu_registar),
            getString(R.string.menu_consultar),
            getString(R.string.menu_terminar_sessao)
        )

        AlertDialog.Builder(this)
            .setTitle(R.string.titulo_menu)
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

    /** Lista, em detalhe, os produtos em nível crítico. */
    private fun mostrarAlertasDeStock() {

        val mensagem = if (lowStockProducts.isEmpty()) {
            getString(R.string.msg_stock_suficiente)
        } else {
            lowStockProducts.joinToString("\n") { produto ->
                "• ${produto.name} — ${produto.quantity} un."
            }
        }

        AlertDialog.Builder(this)
            .setTitle(R.string.titulo_stock_baixo)
            .setMessage(mensagem)
            .setPositiveButton(R.string.acao_ver_produtos) { _, _ -> abrirProdutos() }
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
    }
}
