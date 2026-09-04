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
import com.example.beautystock.databinding.ActivityProductDetailsBinding
import com.example.beautystock.model.ProductModel
import com.example.beautystock.util.Dates
import com.example.beautystock.util.Money
import com.example.beautystock.util.ProductImage
import com.example.beautystock.util.StockLevel
import kotlinx.coroutines.launch
import kotlin.math.min

/**
 * Ecrã com os detalhes de um produto: identificação, preços e
 * margem, nível de existências, movimentos de stock e logística.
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

        SystemBars.apply(binding.rootDetails)

        database = AppDatabase.getDatabase(this)

        productId = intent.getIntExtra(EXTRA_PRODUCT_ID, 0)

        if (productId == 0) {
            AppMessage.guardarPendente(
                tipo = AppMessage.Tipo.ERRO,
                titulo = getString(R.string.msg_produto_nao_aberto)
            )

            finish()
            return
        }

        preencherRotulosFixos()
        configurarEventos()
    }

    override fun onResume() {
        super.onResume()

        // Recarrega os dados para refletir alterações feitas na edição.
        carregarProduto()

        // Mensagem que tenha ficado do ecrã anterior.
        AppMessage.mostrarPendente(this)
    }

    /** Os rótulos da tabela de logística não mudam com o produto. */
    private fun preencherRotulosFixos() {
        binding.rowBatch.txtInfoLabel.setText(R.string.detalhe_lote)
        binding.rowExpiry.txtInfoLabel.setText(R.string.detalhe_validade)
        binding.rowSupplier.txtInfoLabel.setText(R.string.detalhe_fornecedor)
        binding.rowLocation.txtInfoLabel.setText(R.string.detalhe_localizacao)
        binding.rowUnit.txtInfoLabel.setText(R.string.detalhe_unidade)
    }

    private fun configurarEventos() {

        val voltar = View.OnClickListener { finish() }

        binding.btnBack.setOnClickListener(voltar)
        binding.wrapperBack.setOnClickListener(voltar)

        binding.btnHome.setOnClickListener { voltarAoInicio() }

        binding.btnEditProduct.setOnClickListener {

            val intent = Intent(this, AddProductActivity::class.java)

            intent.putExtra(AddProductActivity.EXTRA_PRODUCT_ID, productId)

            startActivity(intent)
        }

        binding.btnDeleteProduct.setOnClickListener {
            mostrarConfirmacaoEliminar()
        }

        binding.btnEntrada.setOnClickListener { mostrarDialogoMovimento(true) }
        binding.btnSaida.setOnClickListener { mostrarDialogoMovimento(false) }
    }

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
                AppMessage.guardarPendente(
                    tipo = AppMessage.Tipo.ERRO,
                    titulo = getString(R.string.msg_produto_nao_encontrado)
                )

                finish()
                return@launch
            }

            currentProduct = product
            mostrarProduto(product)
        }
    }

    private fun mostrarProduto(product: ProductModel) {

        mostrarIdentificacao(product)
        mostrarPrecos(product)
        mostrarNivelDeStock(product)
        mostrarLogistica(product)

        binding.txtDescriptionValue.text = product.description.ifBlank {
            getString(R.string.detalhe_sem_descricao)
        }

        ProductImage.load(binding.imgProduct, product.imageUri)
    }

    private fun mostrarIdentificacao(product: ProductModel) {

        binding.txtProductName.text = product.name
        binding.txtCategoryPill.text = product.category

        binding.txtSku.text = if (product.sku.isBlank()) {
            getString(R.string.detalhe_por_registar)
        } else {
            getString(R.string.detalhe_referencia, product.sku)
        }

        binding.txtBarcode.text = if (product.barcode.isBlank()) {
            ""
        } else {
            getString(R.string.detalhe_codigo_barras) + ": " + product.barcode
        }

        StockLevel.applyPill(binding.txtStatus, product)
    }

    private fun mostrarPrecos(product: ProductModel) {

        binding.txtProductPrice.text = Money.format(product.price)

        binding.txtVat.text =
            getString(R.string.detalhe_iva_valor, product.vatRate)

        if (product.costPrice <= 0.0) {

            binding.txtCostPrice.visibility = View.GONE
            binding.txtMargin.visibility = View.GONE

        } else {

            binding.txtCostPrice.visibility = View.VISIBLE
            binding.txtMargin.visibility = View.VISIBLE

            binding.txtCostPrice.text = getString(
                R.string.detalhe_preco_custo
            ) + ": " + Money.format(product.costPrice)

            binding.txtMargin.text = getString(
                R.string.detalhe_margem,
                Money.percent(product.marginPercent)
            )
        }

        binding.txtStockValue.text = Money.format(product.stockValue)
    }

    private fun mostrarNivelDeStock(product: ProductModel) {

        binding.txtQuantityValue.text =
            getString(R.string.formato_unidades, product.quantity)

        binding.txtMinStock.text =
            getString(R.string.detalhe_minimo, product.minStock)

        // A barra usa o dobro do mínimo como referência de "cheio",
        // para que o alerta seja visível bem antes de esgotar.
        val referencia = (product.minStock * 2).coerceAtLeast(1)
        val percentagem = min(100, product.quantity * 100 / referencia)

        binding.progressStock.progress = percentagem

        val aviso = when (StockLevel.levelOf(product)) {

            StockLevel.Level.OUT ->
                getString(R.string.detalhe_sem_existencias)

            StockLevel.Level.LOW ->
                getString(R.string.detalhe_abaixo_minimo, product.minStock)

            StockLevel.Level.OK -> null
        }

        binding.txtStockWarning.text = aviso.orEmpty()

        binding.txtStockWarning.visibility =
            if (aviso == null) View.GONE else View.VISIBLE
    }

    private fun mostrarLogistica(product: ProductModel) {

        val porRegistar = getString(R.string.detalhe_por_registar)

        binding.rowBatch.txtInfoValue.text =
            product.batchNumber.ifBlank { porRegistar }

        binding.rowExpiry.txtInfoValue.text =
            Dates.format(product.expiryDate) ?: porRegistar

        binding.rowSupplier.txtInfoValue.text =
            product.supplier.ifBlank { porRegistar }

        binding.rowLocation.txtInfoValue.text =
            product.location.ifBlank { porRegistar }

        binding.rowUnit.txtInfoValue.text = product.unit

        mostrarEstadoDaValidade(product)
    }

    private fun mostrarEstadoDaValidade(product: ProductModel) {

        if (product.expiryDate <= 0L) {
            binding.txtExpiryStatus.visibility = View.GONE
            return
        }

        binding.txtExpiryStatus.visibility = View.VISIBLE

        val expirado = Dates.isExpired(product.expiryDate)

        binding.txtExpiryStatus.setText(
            if (expirado) R.string.detalhe_validade_expirada
            else R.string.detalhe_validade_valida
        )

        binding.txtExpiryStatus.setBackgroundResource(
            if (expirado) R.drawable.bg_pill_out else R.drawable.bg_pill_ok
        )

        binding.txtExpiryStatus.setTextColor(
            getColor(
                if (expirado) R.color.stock_out_text else R.color.stock_ok_text
            )
        )
    }

    /**
     * Diálogo para dar entrada ou registar saída de stock.
     * O utilizador indica quantas unidades quer movimentar.
     */
    private fun mostrarDialogoMovimento(entrada: Boolean) {

        val product = currentProduct ?: return

        if (!entrada && product.quantity <= 0) {
            AppMessage.aviso(
                activity = this,
                titulo = getString(R.string.msg_sem_stock_para_saida)
            )
            return
        }

        val campo = android.widget.EditText(this).apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            hint = getString(R.string.label_quantidade_movimento)
            setText("1")
            setPadding(56, 40, 56, 24)
        }

        AlertDialog.Builder(this)
            .setTitle(
                if (entrada) R.string.titulo_entrada
                else R.string.titulo_saida
            )
            .setView(campo)
            .setNegativeButton(R.string.acao_cancelar, null)
            .setPositiveButton(R.string.acao_confirmar) { _, _ ->

                val unidades = campo.text?.toString()?.trim()?.toIntOrNull()

                if (unidades != null && unidades > 0) {
                    movimentarStock(product, unidades, entrada)
                }
            }
            .show()
    }

    private fun movimentarStock(
        product: ProductModel,
        unidades: Int,
        entrada: Boolean
    ) {

        lifecycleScope.launch {

            val nova = if (entrada) {
                product.quantity + unidades
            } else {
                // Nunca deixa o stock ficar negativo.
                (product.quantity - unidades).coerceAtLeast(0)
            }

            database.productDao().updateQuantity(product.id, nova)

            AppMessage.sucesso(
                activity = this@ProductDetailsActivity,
                titulo = getString(
                    if (entrada) R.string.msg_entrada_titulo
                    else R.string.msg_saida_titulo
                ),
                detalhe = getString(R.string.msg_stock_atual, nova)
            )

            carregarProduto()
        }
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

            // O detalhe fecha a seguir: a mensagem aparece na lista.
            AppMessage.guardarPendente(
                tipo = AppMessage.Tipo.SUCESSO,
                titulo = getString(R.string.msg_produto_eliminado)
            )

            finish()
        }
    }

    companion object {
        const val EXTRA_PRODUCT_ID = "extra_product_id"
    }
}
