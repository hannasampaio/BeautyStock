package com.example.beautystock.activities

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.beautystock.database.AppDatabase
import com.example.beautystock.databinding.ActivityAddProductBinding
import com.example.beautystock.model.ProductModel
import com.example.beautystock.util.Categories
import com.example.beautystock.util.ProductImage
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

    /** Produto original, guardado para manter os campos não editados. */
    private var currentProduct: ProductModel? = null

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

        if (productId != 0) {
            prepararModoEdicao()
        } else {
            restaurarRascunho()
        }
    }

    override fun onPause() {
        super.onPause()

        // Quando o utilizador retrocede sem gravar, os dados já
        // introduzidos ficam guardados para quando voltar a entrar.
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

        // Impede a escrita livre: a categoria é sempre escolhida da lista.
        binding.autoCategory.setOnClickListener {
            binding.autoCategory.showDropDown()
        }
    }

    private fun configurarEventos() {

        // O clique é registado no botão e no círculo que o rodeia,
        // para que qualquer toque na área funcione.
        val voltar = View.OnClickListener { voltarAoInicio() }

        binding.btnBack.setOnClickListener(voltar)
        binding.wrapperBack.setOnClickListener(voltar)

        binding.btnCancel.setOnClickListener {
            limparRascunho()
            finish()
        }

        binding.cardProductImage.setOnClickListener {
            selecionarImagem.launch(arrayOf("image/*"))
        }

        binding.btnSaveProduct.setOnClickListener {
            validarEGuardar()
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

    /** Ajusta os textos e carrega os dados quando estamos a editar. */
    private fun prepararModoEdicao() {

        binding.txtScreenTitle.text = "Editar Produto"
        binding.btnSaveProduct.text = "Guardar Alterações"

        lifecycleScope.launch {

            val product = database.productDao().getProductById(productId)

            if (product == null) {
                Toast.makeText(
                    this@AddProductActivity,
                    "Produto não encontrado.",
                    Toast.LENGTH_SHORT
                ).show()

                finish()
                return@launch
            }

            currentProduct = product

            binding.edtProductName.setText(product.name)
            binding.autoCategory.setText(product.category, false)
            binding.edtBrand.setText(product.brand)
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
     * Valida os campos obrigatórios e, se estiverem corretos,
     * grava o produto na base de dados.
     */
    private fun validarEGuardar() {

        val name = binding.edtProductName.text?.toString()?.trim().orEmpty()
        val category = binding.autoCategory.text?.toString()?.trim().orEmpty()
        val brand = binding.edtBrand.text?.toString()?.trim().orEmpty()
        val priceText = binding.edtPrice.text?.toString()?.trim()
            .orEmpty()
            .replace(",", ".")
        val quantityText = binding.edtQuantity.text?.toString()?.trim().orEmpty()
        val description = binding.edtDescription.text?.toString()?.trim().orEmpty()

        limparErros()

        if (name.isEmpty()) {
            binding.layoutName.error = "Indique o nome do produto."
            binding.edtProductName.requestFocus()
            return
        }

        if (category.isEmpty()) {
            binding.layoutCategory.error = "Selecione uma categoria."
            return
        }

        if (category !in Categories.LIST) {
            binding.layoutCategory.error = "Escolha uma categoria da lista."
            return
        }

        if (priceText.isEmpty()) {
            binding.layoutPrice.error = "Indique o preço."
            binding.edtPrice.requestFocus()
            return
        }

        val price = priceText.toDoubleOrNull()

        if (price == null || price < 0) {
            binding.layoutPrice.error = "Preço inválido."
            binding.edtPrice.requestFocus()
            return
        }

        if (quantityText.isEmpty()) {
            binding.layoutQuantity.error = "Indique a quantidade."
            binding.edtQuantity.requestFocus()
            return
        }

        val quantity = quantityText.toIntOrNull()

        if (quantity == null || quantity < 0) {
            binding.layoutQuantity.error = "Quantidade inválida."
            binding.edtQuantity.requestFocus()
            return
        }

        val product = ProductModel(
            id = productId,
            name = name,
            category = category,
            quantity = quantity,
            price = price,
            brand = brand,
            description = description,
            imageUri = imagemAtual
        )

        gravarProduto(product)
    }

    private fun limparErros() {
        binding.layoutName.error = null
        binding.layoutCategory.error = null
        binding.layoutPrice.error = null
        binding.layoutQuantity.error = null
    }

    /** Insere ou atualiza o produto e regressa ao ecrã anterior. */
    private fun gravarProduto(product: ProductModel) {

        lifecycleScope.launch {

            val dao = database.productDao()

            val mensagem = if (productId == 0) {
                dao.insertProduct(product)
                "Produto \"${product.name}\" registado com sucesso!"
            } else {
                dao.updateProduct(product)
                "Produto \"${product.name}\" atualizado com sucesso!"
            }

            limparRascunho()

            Toast.makeText(
                this@AddProductActivity,
                mensagem,
                Toast.LENGTH_LONG
            ).show()

            finish()
        }
    }

    // ------------------------------------------------------------------
    // Rascunho: mantém os dados introduzidos quando o utilizador
    // retrocede sem gravar o produto.
    // ------------------------------------------------------------------

    private fun guardarRascunho() {

        val preferences = getSharedPreferences(DRAFT_PREFS, MODE_PRIVATE)

        preferences.edit()
            .putString("name", binding.edtProductName.text?.toString())
            .putString("category", binding.autoCategory.text?.toString())
            .putString("brand", binding.edtBrand.text?.toString())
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
        binding.edtBrand.setText(preferences.getString("brand", ""))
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
