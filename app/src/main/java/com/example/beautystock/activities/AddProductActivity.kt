package com.example.beautystock.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.lifecycleScope
import com.example.beautystock.ui.BaseActivity
import com.example.beautystock.R
import com.example.beautystock.database.AppDatabase
import com.example.beautystock.ui.AppMessage
import com.example.beautystock.ui.SystemBars
import com.example.beautystock.databinding.ActivityAddProductBinding
import com.example.beautystock.model.ProductModel
import com.example.beautystock.util.Categories
import com.example.beautystock.util.Dates
import com.example.beautystock.util.Money
import com.example.beautystock.util.ProductImage
import com.example.beautystock.util.ProductValidator
import com.example.beautystock.util.StockLevel
import com.example.beautystock.util.Units
import com.example.beautystock.util.Vat
import com.google.android.material.datepicker.MaterialDatePicker
import kotlinx.coroutines.launch

/**
 * Ecrã de registo de um novo produto.
 *
 * A mesma activity é reutilizada para editar um produto existente:
 * basta enviar o identificador do produto no extra [EXTRA_PRODUCT_ID].
 */
class AddProductActivity : BaseActivity() {

    private lateinit var binding: ActivityAddProductBinding
    private lateinit var database: AppDatabase

    /** Identificador do produto a editar. Zero significa "novo produto". */
    private var productId: Int = 0

    /** Imagem associada ao produto (URI da galeria ou imagem da app). */
    private var imagemAtual: String = ""

    /** Data de validade escolhida, em milissegundos. Zero se não houver. */
    private var validadeAtual: Long = 0L

    private val selecionarImagem = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->

        if (uri != null) {

            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (erro: SecurityException) {
                // Algumas galerias não permitem permissões permanentes.
            }

            imagemAtual = uri.toString()
            mostrarImagemGuardada(imagemAtual)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAddProductBinding.inflate(layoutInflater)
        setContentView(binding.root)

        SystemBars.apply(binding.rootAddProduct)

        database = AppDatabase.getDatabase(this)

        productId = intent.getIntExtra(EXTRA_PRODUCT_ID, 0)

        configurarListas()
        configurarEventos()
        configurarBotaoVoltarDoSistema()

        if (productId != 0) {
            prepararModoEdicao()
        } else {
            prepararNovoProduto()
        }
    }

    override fun onPause() {
        super.onPause()

        // Quando se sai sem gravar, os dados já introduzidos ficam
        // guardados para estarem lá quando o utilizador voltar.
        if (productId == 0) {
            guardarRascunho()
        }
    }

    /** Preenche as três listas pendentes do formulário. */
    private fun configurarListas() {

        binding.autoCategory.setAdapter(criarAdapter(Categories.LIST))
        binding.autoVat.setAdapter(criarAdapter(Vat.LABELS))
        binding.autoUnit.setAdapter(criarAdapter(Units.LIST))

        binding.autoCategory.setOnClickListener {
            binding.autoCategory.showDropDown()
        }
    }

    private fun criarAdapter(valores: List<String>) = ArrayAdapter(
        this,
        android.R.layout.simple_dropdown_item_1line,
        valores
    )

    private fun configurarEventos() {

        val sair = View.OnClickListener { sairDoFormulario() }

        binding.btnBack.setOnClickListener(sair)
        binding.wrapperBack.setOnClickListener(sair)
        binding.btnCancel.setOnClickListener(sair)

        binding.btnHome.setOnClickListener {
            sairDoFormulario(paraOMenuPrincipal = true)
        }

        binding.cardProductImage.setOnClickListener {
            selecionarImagem.launch(arrayOf("image/*"))
        }

        binding.btnSaveProduct.setOnClickListener { validarEGuardar() }

        binding.btnExpiryDate.setOnClickListener { escolherValidade() }

        // Passos de mais e menos nas quantidades.
        binding.btnQuantityPlus.setOnClickListener {
            ajustar(binding.edtQuantity.text?.toString(), +1) {
                binding.edtQuantity.setText(it)
            }
        }

        binding.btnQuantityMinus.setOnClickListener {
            ajustar(binding.edtQuantity.text?.toString(), -1) {
                binding.edtQuantity.setText(it)
            }
        }

        binding.btnMinStockPlus.setOnClickListener {
            ajustar(binding.edtMinStock.text?.toString(), +1) {
                binding.edtMinStock.setText(it)
            }
        }

        binding.btnMinStockMinus.setOnClickListener {
            ajustar(binding.edtMinStock.text?.toString(), -1) {
                binding.edtMinStock.setText(it)
            }
        }

        // A margem e o aviso de stock acompanham o que se vai escrevendo.
        binding.edtPrice.addTextChangedListener { atualizarMargem() }
        binding.edtCost.addTextChangedListener { atualizarMargem() }
        binding.edtQuantity.addTextChangedListener { atualizarAvisoDeStock() }
        binding.edtMinStock.addTextChangedListener { atualizarAvisoDeStock() }
    }

    /** Soma [passo] ao valor do campo, sem descer abaixo de zero. */
    private fun ajustar(valor: String?, passo: Int, aplicar: (String) -> Unit) {

        val atual = valor?.trim()?.toIntOrNull() ?: 0

        aplicar((atual + passo).coerceAtLeast(0).toString())
    }

    private fun configurarBotaoVoltarDoSistema() {

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    sairDoFormulario()
                }
            }
        )
    }

    /** Valores iniciais sensatos para um produto novo. */
    private fun prepararNovoProduto() {

        binding.autoVat.setText(Vat.label(Vat.DEFAULT), false)
        binding.autoUnit.setText(Units.DEFAULT, false)
        binding.edtMinStock.setText(StockLevel.DEFAULT_MIN.toString())

        restaurarRascunho()
    }

    /** Ajusta os textos e carrega os dados quando estamos a editar. */
    private fun prepararModoEdicao() {

        binding.txtScreenTitle.setText(R.string.titulo_editar_produto)
        binding.btnSaveProduct.setText(R.string.acao_guardar_alteracoes)

        lifecycleScope.launch {

            val product = database.productDao().getProductById(productId)

            if (product == null) {
                mostrarMensagem(getString(R.string.msg_produto_nao_encontrado), erro = true)
                finish()
                return@launch
            }

            preencherFormulario(product)
        }
    }

    private fun preencherFormulario(product: ProductModel) {

        binding.edtProductName.setText(product.name)
        binding.autoCategory.setText(product.category, false)
        binding.edtSku.setText(product.sku)
        binding.edtBarcode.setText(product.barcode)

        binding.edtPrice.setText(product.price.toString())

        if (product.costPrice > 0.0) {
            binding.edtCost.setText(product.costPrice.toString())
        }

        binding.autoVat.setText(Vat.label(product.vatRate), false)

        binding.edtQuantity.setText(product.quantity.toString())
        binding.edtMinStock.setText(product.minStock.toString())
        binding.autoUnit.setText(product.unit, false)

        binding.edtBatch.setText(product.batchNumber)
        binding.edtSupplier.setText(product.supplier)
        binding.edtLocation.setText(product.location)
        binding.edtDescription.setText(product.description)

        validadeAtual = product.expiryDate
        mostrarValidade()

        if (product.imageUri.isNotBlank()) {
            imagemAtual = product.imageUri
            mostrarImagemGuardada(product.imageUri)
        }
    }

    // ------------------------------------------------------------------
    // Ajudas visuais enquanto se preenche o formulário
    // ------------------------------------------------------------------

    /** Mostra a margem estimada assim que há preço e custo. */
    private fun atualizarMargem() {

        val venda = binding.edtPrice.text?.toString()
            ?.replace(",", ".")?.toDoubleOrNull() ?: 0.0

        val custo = binding.edtCost.text?.toString()
            ?.replace(",", ".")?.toDoubleOrNull() ?: 0.0

        if (venda <= 0.0 || custo <= 0.0 || custo > venda) {
            binding.txtMarginInfo.setText(R.string.form_margem_sem_custo)
            return
        }

        val lucro = venda - custo

        binding.txtMarginInfo.text = getString(
            R.string.form_margem_estimada,
            Money.percent(lucro / venda * 100),
            Money.format(lucro)
        )
    }

    /** Avisa quando a quantidade indicada já fica em alerta. */
    private fun atualizarAvisoDeStock() {

        val quantidade = binding.edtQuantity.text?.toString()
            ?.trim()?.toIntOrNull()

        val minimo = binding.edtMinStock.text?.toString()
            ?.trim()?.toIntOrNull() ?: StockLevel.DEFAULT_MIN

        val emAlerta = quantidade != null && quantidade <= minimo

        binding.txtStockWarning.visibility =
            if (emAlerta) View.VISIBLE else View.GONE
    }

    private fun escolherValidade() {

        val seletor = MaterialDatePicker.Builder.datePicker()
            .setTitleText(getString(R.string.form_validade))
            .apply {
                if (validadeAtual > 0L) setSelection(validadeAtual)
            }
            .build()

        seletor.addOnPositiveButtonClickListener { escolhida ->
            validadeAtual = escolhida
            mostrarValidade()
        }

        seletor.show(supportFragmentManager, "validade")
    }

    private fun mostrarValidade() {

        val texto = Dates.format(validadeAtual)

        if (texto == null) {
            binding.btnExpiryDate.setText(R.string.form_escolher_data)
            binding.btnExpiryDate.setTextColor(getColor(R.color.beauty_text_muted))
        } else {
            binding.btnExpiryDate.text = texto
            binding.btnExpiryDate.setTextColor(getColor(R.color.beauty_text_primary))
        }
    }

    private fun mostrarImagemGuardada(imagem: String) {

        ProductImage.load(binding.imgProduct, imagem)

        binding.imgProduct.visibility = View.VISIBLE
        binding.layoutImagePlaceholder.visibility = View.GONE
    }

    // ------------------------------------------------------------------
    // Validação e gravação
    // ------------------------------------------------------------------

    private fun validarEGuardar() {

        limparErros()

        val resultado = ProductValidator.validate(
            name = binding.edtProductName.text?.toString().orEmpty(),
            category = binding.autoCategory.text?.toString().orEmpty(),
            price = binding.edtPrice.text?.toString().orEmpty(),
            cost = binding.edtCost.text?.toString().orEmpty(),
            quantity = binding.edtQuantity.text?.toString().orEmpty(),
            minStock = binding.edtMinStock.text?.toString().orEmpty()
        )

        when (resultado) {

            is ProductValidator.Result.Invalid ->
                mostrarErro(resultado.field, getString(resultado.messageRes))

            is ProductValidator.Result.Valid ->
                verificarNomeEGravar(resultado)
        }
    }

    private fun verificarNomeEGravar(dados: ProductValidator.Result.Valid) {

        lifecycleScope.launch {

            val repetidos = database.productDao().countByName(
                name = dados.name,
                ignoreId = productId
            )

            if (repetidos > 0) {
                mostrarErro(
                    ProductValidator.Field.NAME,
                    getString(R.string.erro_nome_duplicado)
                )
                return@launch
            }

            gravarProduto(construirProduto(dados))
        }
    }

    private fun construirProduto(
        dados: ProductValidator.Result.Valid
    ) = ProductModel(
        id = productId,
        name = dados.name,
        category = dados.category,
        sku = texto(binding.edtSku.text?.toString()),
        barcode = texto(binding.edtBarcode.text?.toString()),
        price = dados.price,
        costPrice = dados.costPrice,
        vatRate = Vat.rateFrom(binding.autoVat.text?.toString().orEmpty()),
        quantity = dados.quantity,
        minStock = dados.minStock,
        unit = binding.autoUnit.text?.toString()?.trim()
            ?.ifBlank { Units.DEFAULT } ?: Units.DEFAULT,
        batchNumber = texto(binding.edtBatch.text?.toString()),
        expiryDate = validadeAtual,
        supplier = texto(binding.edtSupplier.text?.toString()),
        location = texto(binding.edtLocation.text?.toString()),
        description = texto(binding.edtDescription.text?.toString()),
        imageUri = imagemAtual
    )

    private fun texto(valor: String?): String = valor?.trim().orEmpty()

    private suspend fun gravarProduto(product: ProductModel) {

        val dao = database.productDao()
        val novoProduto = productId == 0

        val mensagem = if (novoProduto) {
            dao.insertProduct(product)
            getString(R.string.msg_produto_registado, product.name)
        } else {
            dao.updateProduct(product)
            getString(R.string.msg_produto_atualizado, product.name)
        }

        limparRascunho()
        mostrarMensagem(mensagem)

        if (novoProduto) {
            // Depois de registar um produto novo regressa-se ao menu
            // principal, onde o resumo já reflete a alteração.
            voltarAoMenuPrincipal()
        } else {
            // Ao editar, regressa-se ao detalhe do produto alterado.
            finish()
        }
    }

    /** Volta ao menu principal, fechando os ecrãs que estão por cima. */
    private fun voltarAoMenuPrincipal() {

        val intent = Intent(this, MainActivity::class.java)

        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP

        startActivity(intent)
        finish()
    }

    /** Assinala o erro no campo respetivo e coloca-lhe o cursor. */
    private fun mostrarErro(field: ProductValidator.Field, mensagem: String) {

        when (field) {

            ProductValidator.Field.NAME -> {
                binding.layoutName.error = mensagem
                binding.edtProductName.requestFocus()
            }

            ProductValidator.Field.CATEGORY ->
                binding.layoutCategory.error = mensagem

            ProductValidator.Field.PRICE -> {
                binding.layoutPrice.error = mensagem
                binding.edtPrice.requestFocus()
            }

            ProductValidator.Field.COST -> {
                binding.layoutCost.error = mensagem
                binding.edtCost.requestFocus()
            }

            ProductValidator.Field.QUANTITY -> {
                binding.layoutQuantity.error = mensagem
                binding.edtQuantity.requestFocus()
            }

            ProductValidator.Field.MIN_STOCK -> {
                binding.layoutMinStock.error = mensagem
                binding.edtMinStock.requestFocus()
            }
        }

        binding.scrollAddProduct.post {
            binding.scrollAddProduct.smoothScrollTo(0, 0)
        }
    }

    private fun limparErros() {
        binding.layoutName.error = null
        binding.layoutCategory.error = null
        binding.layoutPrice.error = null
        binding.layoutCost.error = null
        binding.layoutQuantity.error = null
        binding.layoutMinStock.error = null
    }

    /**
     * Mensagem mostrada no ecrã seguinte, porque o formulário fecha
     * logo a seguir a gravar.
     */
    private fun mostrarMensagem(texto: String, erro: Boolean = false) {
        AppMessage.guardarPendente(
            tipo = if (erro) AppMessage.Tipo.ERRO else AppMessage.Tipo.SUCESSO,
            titulo = texto
        )
    }

    /**
     * Sai do formulário. Se houver dados por gravar, pede confirmação
     * para que não se perca trabalho por engano.
     *
     * O rascunho não é apagado ao sair: quem retroceder e voltar a
     * entrar encontra os dados que já tinha introduzido.
     */
    private fun sairDoFormulario(paraOMenuPrincipal: Boolean = false) {

        val sair = {
            if (paraOMenuPrincipal) voltarAoMenuPrincipal() else finish()
        }

        if (productId != 0 || !temDadosPorGravar()) {
            sair()
            return
        }

        AlertDialog.Builder(this)
            .setTitle(R.string.titulo_descartar)
            .setMessage(R.string.msg_descartar)
            .setNegativeButton(R.string.acao_continuar_a_editar, null)
            .setPositiveButton(R.string.acao_sair) { _, _ -> sair() }
            .show()
    }

    private fun temDadosPorGravar(): Boolean {

        val campos = listOf(
            binding.edtProductName.text?.toString(),
            binding.autoCategory.text?.toString(),
            binding.edtSku.text?.toString(),
            binding.edtBarcode.text?.toString(),
            binding.edtPrice.text?.toString(),
            binding.edtCost.text?.toString(),
            binding.edtQuantity.text?.toString(),
            binding.edtBatch.text?.toString(),
            binding.edtSupplier.text?.toString(),
            binding.edtLocation.text?.toString(),
            binding.edtDescription.text?.toString()
        )

        return campos.any { !it.isNullOrBlank() } ||
                imagemAtual.isNotBlank() ||
                validadeAtual > 0L
    }


    // ------------------------------------------------------------------
    // Rascunho: mantém os dados introduzidos quando o utilizador
    // retrocede sem gravar o produto.
    // ------------------------------------------------------------------

    /** Campos guardados no rascunho, associados ao respetivo editor. */
    private fun camposDoRascunho(): Map<String, android.widget.TextView> = mapOf(
        "name" to binding.edtProductName,
        "category" to binding.autoCategory,
        "sku" to binding.edtSku,
        "barcode" to binding.edtBarcode,
        "price" to binding.edtPrice,
        "cost" to binding.edtCost,
        "vat" to binding.autoVat,
        "quantity" to binding.edtQuantity,
        "minStock" to binding.edtMinStock,
        "unit" to binding.autoUnit,
        "batch" to binding.edtBatch,
        "supplier" to binding.edtSupplier,
        "location" to binding.edtLocation,
        "description" to binding.edtDescription
    )

    private fun guardarRascunho() {

        val editor = getSharedPreferences(DRAFT_PREFS, MODE_PRIVATE).edit()

        camposDoRascunho().forEach { (chave, campo) ->
            editor.putString(chave, campo.text?.toString())
        }

        editor.putString("image", imagemAtual)
        editor.putLong("expiry", validadeAtual)
        editor.apply()
    }

    private fun restaurarRascunho() {

        val preferences = getSharedPreferences(DRAFT_PREFS, MODE_PRIVATE)

        if (preferences.all.isEmpty()) {
            return
        }

        camposDoRascunho().forEach { (chave, campo) ->

            val valor = preferences.getString(chave, "").orEmpty()

            if (valor.isBlank()) {
                return@forEach
            }

            // As listas pendentes não devem filtrar ao repor o texto.
            if (campo is android.widget.AutoCompleteTextView) {
                campo.setText(valor, false)
            } else {
                campo.text = valor
            }
        }

        validadeAtual = preferences.getLong("expiry", 0L)
        mostrarValidade()

        val imagem = preferences.getString("image", "").orEmpty()

        if (imagem.isNotBlank()) {
            imagemAtual = imagem
            mostrarImagemGuardada(imagem)
        }

        atualizarMargem()
        atualizarAvisoDeStock()
    }

    private fun limparRascunho() {
        getSharedPreferences(DRAFT_PREFS, MODE_PRIVATE).edit().clear().apply()
    }

    companion object {
        const val EXTRA_PRODUCT_ID = "extra_product_id"

        private const val DRAFT_PREFS = "beautystock_rascunho_produto"
    }
}
