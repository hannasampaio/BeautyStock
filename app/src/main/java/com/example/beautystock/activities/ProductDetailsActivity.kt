package com.example.beautystock.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.beautystock.database.AppDatabase
import com.example.beautystock.databinding.ActivityProductDetailsBinding
import com.example.beautystock.model.ProductModel
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class ProductDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductDetailsBinding
    private lateinit var database: AppDatabase

    private var productId: Int = 0
    private var currentProduct: ProductModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityProductDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = AppDatabase.getDatabase(this)

        productId = intent.getIntExtra(EXTRA_PRODUCT_ID, 0)

        if (productId == 0) {
            Toast.makeText(
                this,
                "Não foi possível abrir o produto.",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        configurarEventos()
    }

    override fun onResume() {
        super.onResume()
        carregarProduto()
    }

    private fun configurarEventos() {

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnEditProduct.setOnClickListener {
            Toast.makeText(
                this,
                "A edição será criada no próximo passo.",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.btnDeleteProduct.setOnClickListener {
            mostrarConfirmacaoEliminar()
        }
    }

    private fun carregarProduto() {
        lifecycleScope.launch {

            val product = database
                .productDao()
                .getProductById(productId)

            if (product == null) {
                Toast.makeText(
                    this@ProductDetailsActivity,
                    "Produto não encontrado.",
                    Toast.LENGTH_SHORT
                ).show()

                finish()
                return@launch
            }

            currentProduct = product
            mostrarProduto(product)
        }
    }

    private fun mostrarProduto(product: ProductModel) {

        binding.txtProductName.text = product.name
        binding.txtProductCategoryTop.text = product.category

        binding.txtCategoryValue.text = product.category

        binding.txtQuantityValue.text =
            "${product.quantity} unidades"

        binding.txtStockBadge.text =
            "Stock: ${product.quantity} unidades"

        val formatter = NumberFormat.getCurrencyInstance(
            Locale("pt", "PT")
        )

        val formattedPrice = formatter.format(product.price)

        binding.txtProductPrice.text = formattedPrice
        binding.txtPriceValue.text = formattedPrice

        binding.txtBrandValue.text = "Não registada"

        binding.txtDescriptionValue.text =
            "Ainda não existe uma descrição registada para este produto."

        atualizarEstadoStock(product.quantity)
    }

    private fun atualizarEstadoStock(quantity: Int) {

        val background = when {
            quantity <= 5 ->
                com.example.beautystock.R.drawable.bg_stock_low

            quantity <= 15 ->
                com.example.beautystock.R.drawable.bg_stock_medium

            else ->
                com.example.beautystock.R.drawable.bg_stock_available
        }

        val textColor = when {
            quantity <= 5 ->
                com.example.beautystock.R.color.stock_low_text

            quantity <= 15 ->
                com.example.beautystock.R.color.stock_medium_text

            else ->
                com.example.beautystock.R.color.stock_available_text
        }

        binding.txtStockBadge.setBackgroundResource(background)

        binding.txtStockBadge.setTextColor(
            getColor(textColor)
        )
    }

    private fun mostrarConfirmacaoEliminar() {

        val product = currentProduct ?: return

        AlertDialog.Builder(this)
            .setTitle("Eliminar produto")
            .setMessage(
                "Tem a certeza de que pretende eliminar ${product.name}?"
            )
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Eliminar") { _, _ ->
                eliminarProduto(product)
            }
            .show()
    }

    private fun eliminarProduto(product: ProductModel) {

        lifecycleScope.launch {

            database
                .productDao()
                .deleteProduct(product)

            Toast.makeText(
                this@ProductDetailsActivity,
                "Produto eliminado com sucesso.",
                Toast.LENGTH_SHORT
            ).show()

            finish()
        }
    }

    companion object {
        const val EXTRA_PRODUCT_ID = "extra_product_id"
    }
}