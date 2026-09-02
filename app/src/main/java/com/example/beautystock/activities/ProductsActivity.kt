package com.example.beautystock.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.beautystock.R
import com.example.beautystock.adapter.ProductAdapter
import com.example.beautystock.database.AppDatabase
import com.example.beautystock.databinding.ActivityProductsBinding
import com.example.beautystock.model.ProductModel
import com.example.beautystock.util.Categories
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch

/**
 * Ecrã de consulta de produtos.
 *
 * Permite pesquisar por texto, filtrar por categoria através da
 * barra de chips e ordenar os produtos pela quantidade em stock.
 */
class ProductsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductsBinding
    private lateinit var database: AppDatabase
    private lateinit var productAdapter: ProductAdapter

    /** Produtos devolvidos pela base de dados para o filtro atual. */
    private var loadedProducts: List<ProductModel> = emptyList()

    /** Categoria selecionada ("Todas" quando não há filtro). */
    private var selectedCategory: String = Categories.ALL

    /** Ordenação atualmente aplicada. */
    private var selectedOrder: Order = Order.NAME

    /** Tipos de ordenação disponíveis. */
    private enum class Order(val label: String) {
        NAME("Nome (A–Z)"),
        QUANTITY_ASC("Stock: menor primeiro"),
        QUANTITY_DESC("Stock: maior primeiro")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityProductsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = AppDatabase.getDatabase(this)

        configurarRecyclerView()
        configurarCategorias()
        configurarEventos()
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

    /**
     * Cria a barra de categorias. A primeira opção é "Todas", que
     * remove o filtro e volta a mostrar todos os produtos.
     */
    private fun configurarCategorias() {

        Categories.LIST_WITH_ALL.forEach { category ->

            val chip = layoutInflater.inflate(
                R.layout.item_chip_category,
                binding.chipGroupCategories,
                false
            ) as Chip

            chip.text = category
            chip.isChecked = category == selectedCategory

            chip.setOnClickListener {
                selectedCategory = category
                carregarProdutos()
            }

            binding.chipGroupCategories.addView(chip)
        }
    }

    private fun configurarEventos() {

        binding.btnBack.setOnClickListener {
            voltarAoInicio()
        }

        binding.btnAddProduct.setOnClickListener {
            startActivity(Intent(this, AddProductActivity::class.java))
        }

        // A pesquisa reage a cada letra escrita.
        binding.edtSearch.addTextChangedListener(
            onTextChanged = { _, _, _, _ -> aplicarPesquisaEOrdenacao() }
        )

        binding.btnFilter.setOnClickListener { mostrarOpcoesOrdenacao() }
        binding.btnSort.setOnClickListener { mostrarOpcoesOrdenacao() }

        binding.btnSort.text = selectedOrder.label
    }

    private fun voltarAoInicio() {

        val intent = Intent(this, MainActivity::class.java)

        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP

        startActivity(intent)
        finish()
    }

    /**
     * Lê os produtos da base de dados. Quando existe uma categoria
     * selecionada, a filtragem é feita na própria consulta SQL.
     */
    private fun carregarProdutos() {

        lifecycleScope.launch {

            val dao = database.productDao()

            loadedProducts = if (selectedCategory == Categories.ALL) {
                dao.getAllProducts()
            } else {
                dao.getProductsByCategory(selectedCategory)
            }

            aplicarPesquisaEOrdenacao()
        }
    }

    /** Aplica o texto pesquisado e a ordenação escolhida. */
    private fun aplicarPesquisaEOrdenacao() {

        val search = binding.edtSearch.text?.toString()?.trim().orEmpty()

        val filtered = if (search.isBlank()) {
            loadedProducts
        } else {
            loadedProducts.filter { product ->
                product.name.contains(search, ignoreCase = true) ||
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

        binding.txtResultCount.text = when (products.size) {
            1 -> "1 produto"
            else -> "${products.size} produtos"
        }

        binding.txtEmpty.text = when {
            selectedCategory != Categories.ALL ->
                "Não existem produtos em \"$selectedCategory\"."

            binding.edtSearch.text?.isNotBlank() == true ->
                "Nenhum produto corresponde à pesquisa."

            else ->
                "Ainda não existem produtos registados."
        }

        binding.txtEmpty.visibility = if (vazio) View.VISIBLE else View.GONE

        binding.recyclerProducts.visibility =
            if (vazio) View.GONE else View.VISIBLE
    }

    /** Diálogo de ordenação pela quantidade em stock. */
    private fun mostrarOpcoesOrdenacao() {

        val opcoes = Order.entries.map { it.label }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Ordenar produtos")
            .setSingleChoiceItems(opcoes, selectedOrder.ordinal) { dialog, posicao ->

                selectedOrder = Order.entries[posicao]
                binding.btnSort.text = selectedOrder.label

                dialog.dismiss()
                aplicarPesquisaEOrdenacao()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
