package com.example.beautystock.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.beautystock.R
import com.example.beautystock.database.AppDatabase
import com.example.beautystock.databinding.ActivityAddProductBinding
import com.example.beautystock.model.ProductModel
import com.example.beautystock.util.Categories
import com.example.beautystock.util.ProductImage
import com.example.beautystock.util.ProductValidator
import kotlinx.coroutines.launch

/**
 * Ecrã de registo de um novo produto.
 *
 * A mesma activity é reutilizada para editar um produto existente:
 * basta enviar o identificador do produto no extra [EXTRA_PRODUCT_ID].
 */
class AddProductActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddProductBinding
    private lateinit var database: AppDatabase

    /** Identificador do produto a editar. Zero significa "novo produto". */
    private var productId: Int = 0

    /**
     * Imagem associada ao produto. Pode ser um URI da galeria ou uma
     * imagem incluída na aplicação (ver [ProductImage]).
     */
    private var imagemAtual: String = ""

    /**
     * Abre o seletor de imagens do sistema. É pedida a permissão
     * permanente para que a imagem continue acessível em sessões futuras.
     */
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
                // Nesse caso a imagem é usada apenas nesta sessão.
            }

            imagemAtual = uri.toString()
            mostrarImagemGuardada(imagemAtual)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAddProductBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = AppDatabase.getDatabase(this)

        productId = intent.getIntExtra(EXTRA_PRODUCT_ID, 0)

        configurarCategorias()
        configurarEventos()
        configurarBotaoVoltarDoSistema()

        if (productId != 0) {
            prepararModoEdicao()
        } else {
            restaurarRascunho()
        }
    }

    override fun onPause() {
        super.onPause()

        // Quando o utilizador sai sem gravar, os dados já introduzidos
        // ficam guardados para quando voltar a entrar.
        if (productId == 0) {
            guardarRascunho()
        }
    }

    /** Preenche a lista pendente de categorias. */
    private fun configurarCategorias() {

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            Categories.LIST
        )

        binding.autoCategory.setAdapter(adapter)

        binding.autoCategory.setOnClickListener {
            binding.autoCategory.showDropDown()
        }
    }

    private fun configurarEventos() {

        val sair = View.OnClickListener { sairDoFormulario() }

        binding.btnBack.setOnClickListener(sair)
        binding.wrapperBack.setOnClickListener(sair)
        binding.btnCancel.setOnClickListener(sair)

        binding.cardProductImage.setOnClickListener {
            selecionarImagem.launch(arrayOf("image/*"))
        }

        binding.btnSaveProduct.setOnClickListener {
            validarEGuardar()
        }
    }

    /** O botão "voltar" do telemóvel segue o mesmo caminho do ecrã. */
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

    /** Ajusta os textos e carrega os dados quando estamos a editar. */
    private fun prepararModoEdicao() {

        binding.txtScreenTitle.setText(R.string.titulo_editar_produto)
        binding.btnSaveProduct.setText(R.string.acao_guardar_alteracoes)

        lifecycleScope.launch {

            val product = database.productDao().getProductById(productId)

            if (product == null) {
                mostrarMensagem(getString(R.string.msg_produto_nao_encontrado))
                finish()
                return@launch
            }

            binding.edtProductName.setText(product.name)
            binding.autoCategory.setText(product.category, false)
            binding.edtPrice.setText(product.price.toString())
            binding.edtQuantity.setText(product.quantity.toString())
            binding.edtDescription.setText(product.description)

            if (product.imageUri.isNotBlank()) {
                imagemAtual = product.imageUri
                mostrarImagemGuardada(product.imageUri)
            }
        }
    }

    /** Mostra a imagem escolhida e esconde o texto de ajuda. */
    private fun mostrarImagemGuardada(imagem: String) {

        ProductImage.load(binding.imgProduct, imagem)

        binding.imgProduct.visibility = View.VISIBLE
        binding.layoutImagePlaceholder.visibility = View.GONE
    }

    /**
     * Valida os campos e, se estiverem corretos, verifica se já
     * existe outro produto com o mesmo nome antes de gravar.
     */
    private fun validarEGuardar() {

        limparErros()

        val resultado = ProductValidator.validate(
            name = binding.edtProductName.text?.toString().orEmpty(),
            category = binding.autoCategory.text?.toString().orEmpty(),
            price = binding.edtPrice.text?.toString().orEmpty(),
            quantity = binding.edtQuantity.text?.toString().orEmpty()
        )

        when (resultado) {

            is ProductValidator.Result.Invalid -> {
                mostrarErro(resultado.field, getString(resultado.messageRes))
            }

            is ProductValidator.Result.Valid -> {
                verificarNomeEGravar(resultado)
            }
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

            val product = ProductModel(
                id = productId,
                name = dados.name,
                category = dados.category,
                quantity = dados.quantity,
                price = dados.price,
                description = binding.edtDescription.text
                    ?.toString()
                    ?.trim()
                    .orEmpty(),
                imageUri = imagemAtual
            )

            gravarProduto(product)
        }
    }

    /** Insere ou atualiza o produto e regressa ao ecrã anterior. */
    private suspend fun gravarProduto(product: ProductModel) {

        val dao = database.productDao()

        val mensagem = if (productId == 0) {
            dao.insertProduct(product)
            getString(R.string.msg_produto_registado, product.name)
        } else {
            dao.updateProduct(product)
            getString(R.string.msg_produto_atualizado, product.name)
        }

        limparRascunho()
        mostrarMensagem(mensagem)
        finish()
    }

    /** Assinala o erro no campo respetivo e coloca-lhe o cursor. */
    private fun mostrarErro(field: ProductValidator.Field, mensagem: String) {

        when (field) {

            ProductValidator.Field.NAME -> {
                binding.layoutName.error = mensagem
                binding.edtProductName.requestFocus()
            }

            ProductValidator.Field.CATEGORY -> {
                binding.layoutCategory.error = mensagem
            }

            ProductValidator.Field.PRICE -> {
                binding.layoutPrice.error = mensagem
                binding.edtPrice.requestFocus()
            }

            ProductValidator.Field.QUANTITY -> {
                binding.layoutQuantity.error = mensagem
                binding.edtQuantity.requestFocus()
            }
        }
    }

    private fun limparErros() {
        binding.layoutName.error = null
        binding.layoutCategory.error = null
        binding.layoutPrice.error = null
        binding.layoutQuantity.error = null
    }

    private fun mostrarMensagem(texto: String) {
        Toast.makeText(this, texto, Toast.LENGTH_LONG).show()
    }

    /**
     * Sai do formulário. Se houver dados por gravar, pede confirmação
     * para que não se perca trabalho por engano.
     */
    private fun sairDoFormulario() {

        if (!temDadosPorGravar()) {
            limparRascunho()
            finish()
            return
        }

        AlertDialog.Builder(this)
            .setTitle(R.string.titulo_descartar)
            .setMessage(R.string.msg_descartar)
            .setNegativeButton(R.string.acao_continuar_a_editar, null)
            .setPositiveButton(R.string.acao_sair) { _, _ ->
                limparRascunho()
                finish()
            }
            .show()
    }

    private fun temDadosPorGravar(): Boolean {

        val campos = listOf(
            binding.edtProductName.text?.toString(),
            binding.autoCategory.text?.toString(),
            binding.edtPrice.text?.toString(),
            binding.edtQuantity.text?.toString(),
            binding.edtDescription.text?.toString()
        )

        return campos.any { !it.isNullOrBlank() } || imagemAtual.isNotBlank()
    }

    // ------------------------------------------------------------------
    // Rascunho: mantém os dados introduzidos quando o utilizador
    // retrocede sem gravar o produto.
    // ------------------------------------------------------------------

    private fun guardarRascunho() {

        getSharedPreferences(DRAFT_PREFS, MODE_PRIVATE)
            .edit()
            .putString("name", binding.edtProductName.text?.toString())
            .putString("category", binding.autoCategory.text?.toString())
            .putString("price", binding.edtPrice.text?.toString())
            .putString("quantity", binding.edtQuantity.text?.toString())
            .putString("description", binding.edtDescription.text?.toString())
            .putString("image", imagemAtual)
            .apply()
    }

    private fun restaurarRascunho() {

        val preferences = getSharedPreferences(DRAFT_PREFS, MODE_PRIVATE)

        binding.edtProductName.setText(preferences.getString("name", ""))
        binding.autoCategory.setText(preferences.getString("category", ""), false)
        binding.edtPrice.setText(preferences.getString("price", ""))
        binding.edtQuantity.setText(preferences.getString("quantity", ""))
        binding.edtDescription.setText(preferences.getString("description", ""))

        val image = preferences.getString("image", "").orEmpty()

        if (image.isNotBlank()) {
            imagemAtual = image
            mostrarImagemGuardada(image)
        }
    }

    private fun limparRascunho() {
        getSharedPreferences(DRAFT_PREFS, MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
    }

    companion object {

        const val EXTRA_PRODUCT_ID = "extra_product_id"

        private const val DRAFT_PREFS = "beautystock_rascunho_produto"
    }
}
