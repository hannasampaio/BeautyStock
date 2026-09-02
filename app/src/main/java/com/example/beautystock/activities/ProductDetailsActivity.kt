package com.example.beautystock.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.beautystock.R
import com.example.beautystock.database.AppDatabase
import com.example.beautystock.databinding.ActivityProductDetailsBinding
import com.example.beautystock.model.ProductModel
import com.example.beautystock.util.ProductImage
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

/**
 * Ecrã com os detalhes de um produto, com opções para
 * editar ou eliminar o registo.
 */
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

        // Recarrega sempre os dados para refletir edições feitas
        // no ecrã de edição.
        carregarProduto()
    }

    private fun configurarEventos() {

        // O clique é registado no botão e no círculo que o rodeia,
        // para que qualquer toque na área funcione.
        val voltar = View.OnClickListener { voltarAoInicio() }

        binding.btnBack.setOnClickListener(voltar)
        binding.wrapperBack.setOnClickListener(voltar)

        binding.btnEditProduct.setOnClickListener {

            val intent = Intent(this, AddProductActivity::class.java)

            intent.putExtra(AddProductActivity.EXTRA_PRODUCT_ID, productId)

            startActivity(intent)
        }

        binding.btnDeleteProduct.setOnClickListener {
            mostrarConfirmacaoEliminar()
        }
    }

    /**
     * Regressa ao menu principal (o ícone da casa no cabeçalho).
     *
     * Reutiliza a MainActivity que já está aberta e fecha os ecrãs
     * que ficaram por cima dela, em vez de criar um menu novo.
     */
    private fun voltarAoInicio() {

        val intent = Intent(this, MainActivity::class.java)

        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP

        startActivity(intent)
        finish()
    }

    private fun carregarProduto() {

        lifecycleScope.launch {

            val product = database.productDao().getProductById(productId)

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

        binding.txtProductCategoryTop.text = product.brand.ifBlank {
            product.category
        }

        binding.txtCategoryValue.text = product.category

        binding.txtBrandValue.text = product.brand.ifBlank { "Não registada" }

        binding.txtQuantityValue.text = "${product.quantity} unidades"

        binding.txtStockBadge.text = "Stock: ${product.quantity} unidades"

        binding.txtDescriptionValue.text = product.description.ifBlank {
            "Sem descrição registada."
        }

        val formatter = NumberFormat.getCurrencyInstance(Locale("pt", "PT"))
        val formattedPrice = formatter.format(product.price)

        binding.txtProductPrice.text = formattedPrice
        binding.txtPriceValue.text = formattedPrice

        mostrarImagem(product)
        atualizarEstadoStock(product.quantity)
    }

    private fun mostrarImagem(product: ProductModel) {
        ProductImage.load(binding.imgProduct, product.imageUri)
    }

    /** Colore a etiqueta de stock consoante o nível de existências. */
    private fun atualizarEstadoStock(quantity: Int) {

        val background = when {
            quantity <= 5 -> R.drawable.bg_stock_low
            quantity <= 15 -> R.drawable.bg_stock_medium
            else -> R.drawable.bg_stock_available
        }

        val textColor = when {
            quantity <= 5 -> R.color.stock_low_text
            quantity <= 15 -> R.color.stock_medium_text
            else -> R.color.stock_available_text
        }

        binding.txtStockBadge.setBackgroundResource(background)
        binding.txtStockBadge.setTextColor(getColor(textColor))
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

            database.productDao().deleteProduct(product)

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
