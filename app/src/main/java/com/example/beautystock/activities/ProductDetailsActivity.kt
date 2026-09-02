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
import com.example.beautystock.util.Money
import com.example.beautystock.util.ProductImage
import com.example.beautystock.util.StockLevel
import kotlinx.coroutines.launch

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
                R.string.msg_produto_nao_aberto,
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        configurarEventos()
    }

    override fun onResume() {
        super.onResume()

        // Recarrega os dados para refletir alterações feitas na edição.
        carregarProduto()
    }

    private fun configurarEventos() {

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
                    R.string.msg_produto_nao_encontrado,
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

        binding.txtProductPrice.text = Money.format(product.price)
        binding.txtPriceValue.text = Money.format(product.price)

        binding.txtQuantityValue.text =
            getString(R.string.formato_unidades, product.quantity)

        binding.txtStockBadge.text =
            getString(R.string.formato_stock_badge, product.quantity)

        // Quanto vale, no total, o stock existente deste produto.
        binding.txtStockValue.text =
            Money.format(product.price * product.quantity)

        binding.txtDescriptionValue.text = product.description.ifBlank {
            getString(R.string.detalhe_sem_descricao)
        }

        ProductImage.load(binding.imgProduct, product.imageUri)
        StockLevel.apply(binding.txtStockBadge, product.quantity)
    }

    private fun mostrarConfirmacaoEliminar() {

        val product = currentProduct ?: return

        AlertDialog.Builder(this)
            .setTitle(R.string.titulo_eliminar_produto)
            .setMessage(
                getString(R.string.msg_eliminar_produto, product.name)
            )
            .setNegativeButton(R.string.acao_cancelar, null)
            .setPositiveButton(R.string.acao_eliminar) { _, _ ->
                eliminarProduto(product)
            }
            .show()
    }

    private fun eliminarProduto(product: ProductModel) {

        lifecycleScope.launch {

            database.productDao().deleteProduct(product)

            Toast.makeText(
                this@ProductDetailsActivity,
                R.string.msg_produto_eliminado,
                Toast.LENGTH_SHORT
            ).show()

            finish()
        }
    }

    companion object {
        const val EXTRA_PRODUCT_ID = "extra_product_id"
    }
}
