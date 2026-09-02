package com.example.beautystock.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.beautystock.database.AppDatabase
import com.example.beautystock.databinding.ActivityMainBinding
import com.example.beautystock.util.Categories
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Menu principal da aplicação.
 *
 * Dá acesso ao registo de produtos, à consulta de produtos,
 * à filtragem por categoria e ao logout.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var database: AppDatabase

    /** Nome do utilizador que iniciou sessão. */
    private var displayName: String = "Administrador"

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

        binding.txtWelcome.text = "Olá, $displayName! 👋"
        binding.txtGreetingMessage.text = "${saudacaoDoDia()} Que bom vê-la novamente."
    }

    /** Devolve "Bom dia", "Boa tarde" ou "Boa noite" conforme a hora. */
    private fun saudacaoDoDia(): String {

        val hora = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

        return when {
            hora < 12 -> "Bom dia!"
            hora < 20 -> "Boa tarde!"
            else -> "Boa noite!"
        }
    }

    /** Atualiza os contadores de produtos e categorias. */
    private fun atualizarResumo() {

        lifecycleScope.launch {

            val totalProdutos = database.productDao().countProducts()

            binding.txtProductCount.text = totalProdutos.toString()
            binding.txtCategoryCount.text = Categories.LIST.size.toString()
        }
    }

    private fun configurarEventos() {

        binding.cardAddProduct.setOnClickListener {
            startActivity(Intent(this, AddProductActivity::class.java))
        }

        binding.cardViewProducts.setOnClickListener {
            startActivity(Intent(this, ProductsActivity::class.java))
        }

        binding.cardCategories.setOnClickListener {
            abrirProdutosPorCategoria()
        }

        binding.btnMenu.setOnClickListener {
            mostrarMenu()
        }

        binding.btnNotifications.setOnClickListener {
            mostrarAlertasDeStock()
        }
    }

    /** Abre a lista de produtos já com o filtro de categorias visível. */
    private fun abrirProdutosPorCategoria() {

        val intent = Intent(this, ProductsActivity::class.java)

        intent.putExtra(ProductsActivity.EXTRA_OPEN_CATEGORY_FILTER, true)

        startActivity(intent)
    }

    /** Menu lateral com as funcionalidades principais. */
    private fun mostrarMenu() {

        val opcoes = arrayOf(
            "Registar novo produto",
            "Consultar produtos",
            "Filtrar por categoria",
            "Terminar sessão"
        )

        AlertDialog.Builder(this)
            .setTitle("Menu")
            .setItems(opcoes) { _, opcaoSelecionada ->

                when (opcaoSelecionada) {
                    0 -> startActivity(
                        Intent(this, AddProductActivity::class.java)
                    )

                    1 -> startActivity(
                        Intent(this, ProductsActivity::class.java)
                    )

                    2 -> abrirProdutosPorCategoria()

                    3 -> mostrarDialogoLogout()
                }
            }
            .show()
    }

    /** Lista os produtos cujo stock está em nível crítico (5 ou menos). */
    private fun mostrarAlertasDeStock() {

        lifecycleScope.launch {

            val emFalta = database.productDao()
                .getProductsByQuantityAscending()
                .filter { it.quantity <= LIMITE_STOCK_BAIXO }

            val mensagem = if (emFalta.isEmpty()) {
                "Todos os produtos têm stock suficiente."
            } else {
                emFalta.joinToString("\n") { produto ->
                    "• ${produto.name} — ${produto.quantity} un."
                }
            }

            AlertDialog.Builder(this@MainActivity)
                .setTitle("Produtos com stock baixo")
                .setMessage(mensagem)
                .setPositiveButton("OK", null)
                .show()
        }
    }

    private fun mostrarDialogoLogout() {

        AlertDialog.Builder(this)
            .setTitle("Terminar sessão?")
            .setMessage("Tem a certeza de que deseja sair da aplicação?")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Sair") { _, _ -> terminarSessao() }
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

        private const val LIMITE_STOCK_BAIXO = 5
    }
}
