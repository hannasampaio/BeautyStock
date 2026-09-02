package com.example.beautystock.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.beautystock.adapter.ProductAdapter
import com.example.beautystock.database.AppDatabase
import com.example.beautystock.databinding.ActivityProductsBinding
import com.example.beautystock.model.ProductModel
import com.example.beautystock.util.Categories
import kotlinx.coroutines.launch

/**
 * Ecrã de consulta de produtos.
 *
 * Permite pesquisar por texto, filtrar por categoria e ordenar
 * os produtos pela quantidade em stock.
 */
class ProductsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductsBinding
    private lateinit var database: AppDatabase
    private lateinit var productAdapter: ProductAdapter

    /** Todos os produtos existentes na base de dados. */
    private var allProducts: List<ProductModel> = emptyList()

    /** Categoria atualmente selecionada ("Todas" quando não há filtro). */
    private var selectedCategory: String = Categories.ALL

    /** Ordenação atualmente aplicada. */
    private var selectedOrder: Order = Order.NAME

    /** Tipos de ordenação disponíveis. */
    private enum class Order { NAME, QUANTITY_ASC, QUANTITY_DESC }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityProductsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = AppDatabase.getDatabase(this)

        configurarRecyclerView()
        configurarEventos()

        // O ecrã inicial pode pedir para abrir logo o filtro de categorias.
        if (intent.getBooleanExtra(EXTRA_OPEN_CATEGORY_FILTER, false)) {
            binding.root.post { mostrarFiltroCategorias() }
        }
    }

    override fun onResume() {
        super.onResume()
        carregarProdutos()
    }

    private fun configurarRecyclerView() {

        productAdapter = ProductAdapter { product ->

            val intent = Intent(this, ProductDetailsActivity::class.java)

            intent.putExtra(
                ProductDetailsActivity.EXTRA_PRODUCT_ID,
                product.id
            )

            startActivity(intent)
        }

        binding.recyclerProducts.apply {
            layoutManager = LinearLayoutManager(this@ProductsActivity)
            adapter = productAdapter
            setHasFixedSize(true)
        }
    }

    private fun configurarEventos() {

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnAddProduct.setOnClickListener {
            startActivity(Intent(this, AddProductActivity::class.java))
        }

        // Pesquisa em tempo real enquanto o utilizador escreve.
        binding.edtSearch.addTextChangedListener(
            onTextChanged = { _, _, _, _ -> aplicarFiltros() }
        )

        binding.edtSearch.setOnEditorActionListener { _, _, _ ->
            aplicarFiltros()
            true
        }

        binding.layoutSearch.setEndIconOnClickListener {
            aplicarFiltros()
        }

        binding.btnFilter.setOnClickListener {
            mostrarMenuFiltros()
        }
    }

    /** Lê os produtos guardados e aplica os filtros ativos. */
    private fun carregarProdutos() {

        lifecycleScope.launch {

            val dao = database.productDao()

            // Quando existe uma categoria selecionada, o filtro é feito
            // na própria consulta à base de dados.
            allProducts = if (selectedCategory == Categories.ALL) {
                dao.getAllProducts()
            } else {
                dao.getProductsByCategory(selectedCategory)
            }

            aplicarFiltros()
        }
    }

    /** Aplica a pesquisa por texto e a ordenação escolhida. */
    private fun aplicarFiltros() {

        val search = binding.edtSearch.text?.toString()?.trim().orEmpty()

        val filtered = if (search.isBlank()) {
            allProducts
        } else {
            allProducts.filter { product ->
                product.name.contains(search, ignoreCase = true) ||
                        product.brand.contains(search, ignoreCase = true) ||
                        product.category.contains(search, ignoreCase = true)
            }
        }

        val ordered = when (selectedOrder) {
            Order.QUANTITY_ASC -> filtered.sortedBy { it.quantity }
            Order.QUANTITY_DESC -> filtered.sortedByDescending { it.quantity }
            Order.NAME -> filtered.sortedBy { it.name.lowercase() }
        }

        mostrarProdutos(ordered)
    }

    private fun mostrarProdutos(products: List<ProductModel>) {

        productAdapter.submitList(products)

        val vazio = products.isEmpty()

        binding.txtEmpty.text = when {
            !vazio -> ""
            selectedCategory != Categories.ALL ->
                "Não existem produtos na categoria \"$selectedCategory\"."
            else ->
                "Ainda não existem produtos registados."
        }

        binding.txtEmpty.visibility = if (vazio) View.VISIBLE else View.GONE

        binding.recyclerProducts.visibility =
            if (vazio) View.GONE else View.VISIBLE

        // O título mostra qual o filtro ativo.
        binding.txtTitle.text = if (selectedCategory == Categories.ALL) {
            "Produtos"
        } else {
            selectedCategory
        }
    }

    /** Menu com as duas opções pedidas: filtrar e ordenar. */
    private fun mostrarMenuFiltros() {

        val opcoes = arrayOf(
            "Filtrar por categoria",
            "Ordenar por stock"
        )

        AlertDialog.Builder(this)
            .setTitle("Opções")
            .setItems(opcoes) { _, posicao ->
                when (posicao) {
                    0 -> mostrarFiltroCategorias()
                    1 -> mostrarOpcoesOrdenacao()
                }
            }
            .show()
    }

    /**
     * Diálogo de filtragem por categoria.
     *
     * A primeira opção é "Todas", que remove o filtro aplicado e
     * volta a mostrar todos os produtos.
     */
    private fun mostrarFiltroCategorias() {

        val categorias = Categories.LIST_WITH_ALL.toTypedArray()

        val selecionada = categorias.indexOf(selectedCategory)

        AlertDialog.Builder(this)
            .setTitle("Filtrar por categoria")
            .setSingleChoiceItems(categorias, selecionada) { dialog, posicao ->

                selectedCategory = categorias[posicao]

                dialog.dismiss()
                carregarProdutos()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    /** Diálogo de ordenação pela quantidade em stock. */
    private fun mostrarOpcoesOrdenacao() {

        val opcoes = arrayOf(
            "Nome (A–Z)",
            "Stock: menor primeiro",
            "Stock: maior primeiro"
        )

        val selecionada = when (selectedOrder) {
            Order.NAME -> 0
            Order.QUANTITY_ASC -> 1
            Order.QUANTITY_DESC -> 2
        }

        AlertDialog.Builder(this)
            .setTitle("Ordenar produtos")
            .setSingleChoiceItems(opcoes, selecionada) { dialog, posicao ->

                selectedOrder = when (posicao) {
                    1 -> Order.QUANTITY_ASC
                    2 -> Order.QUANTITY_DESC
                    else -> Order.NAME
                }

                dialog.dismiss()
                aplicarFiltros()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    companion object {
        const val EXTRA_OPEN_CATEGORY_FILTER = "extra_open_category_filter"
    }
}
