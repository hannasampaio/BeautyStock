package com.example.beautystock.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.beautystock.adapter.ProductAdapter
import com.example.beautystock.database.AppDatabase
import com.example.beautystock.databinding.ActivityProductsBinding
import com.example.beautystock.model.ProductModel
import kotlinx.coroutines.launch

class ProductsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductsBinding
    private lateinit var database: AppDatabase
    private lateinit var productAdapter: ProductAdapter

    private var allProducts: List<ProductModel> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityProductsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = AppDatabase.getDatabase(this)

        configurarRecyclerView()
        configurarEventos()
    }

    override fun onResume() {
        super.onResume()
        carregarProdutos()
    }

    private fun configurarRecyclerView() {

        productAdapter = ProductAdapter { product ->

            val intent = Intent(
                this,
                ProductDetailsActivity::class.java
            )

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
            startActivity(
                Intent(
                    this,
                    AddProductActivity::class.java
                )
            )
        }

        binding.edtSearch.setOnEditorActionListener { _, _, _ ->
            pesquisarProdutos()
            true
        }

        binding.layoutSearch.setEndIconOnClickListener {
            pesquisarProdutos()
        }

        binding.btnFilter.setOnClickListener {
            mostrarOpcoesOrdenacao()
        }
    }

    private fun carregarProdutos() {

        lifecycleScope.launch {

            allProducts = database
                .productDao()
                .getAllProducts()

            mostrarProdutos(allProducts)
        }
    }

    private fun pesquisarProdutos() {

        val search = binding.edtSearch.text
            ?.toString()
            ?.trim()
            .orEmpty()

        val filteredProducts = if (search.isBlank()) {
            allProducts
        } else {
            allProducts.filter { product ->

                product.name.contains(
                    search,
                    ignoreCase = true
                ) || product.category.contains(
                    search,
                    ignoreCase = true
                )
            }
        }

        mostrarProdutos(filteredProducts)
    }

    private fun mostrarProdutos(
        products: List<ProductModel>
    ) {

        productAdapter.submitList(products)

        binding.txtEmpty.visibility =
            if (products.isEmpty()) {
                View.VISIBLE
            } else {
                View.GONE
            }

        binding.recyclerProducts.visibility =
            if (products.isEmpty()) {
                View.GONE
            } else {
                View.VISIBLE
            }
    }

    private fun mostrarOpcoesOrdenacao() {

        val options = arrayOf(
            "Quantidade crescente",
            "Quantidade decrescente",
            "Nome A–Z"
        )

        AlertDialog.Builder(this)
            .setTitle("Ordenar produtos")
            .setItems(options) { _, position ->

                val orderedProducts = when (position) {

                    0 -> {
                        allProducts.sortedBy {
                            it.quantity
                        }
                    }

                    1 -> {
                        allProducts.sortedByDescending {
                            it.quantity
                        }
                    }

                    else -> {
                        allProducts.sortedBy {
                            it.name.lowercase()
                        }
                    }
                }

                mostrarProdutos(orderedProducts)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}