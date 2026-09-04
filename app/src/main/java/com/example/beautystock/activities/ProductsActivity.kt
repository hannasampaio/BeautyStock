package com.example.beautystock.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.getSystemService
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.beautystock.R
import com.example.beautystock.adapter.ProductAdapter
import com.example.beautystock.database.AppDatabase
import com.example.beautystock.ui.AppMessage
import com.example.beautystock.ui.SystemBars
import com.example.beautystock.databinding.ActivityProductsBinding
import com.example.beautystock.model.ProductModel
import com.example.beautystock.ui.BottomNav
import com.example.beautystock.util.Categories
import com.example.beautystock.util.StockLevel
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch

/**
 * Ecrã de consulta de produtos.
 *
 * Permite pesquisar por texto, filtrar por estado do stock e por
 * categoria, e ordenar os produtos pela quantidade existente.
 */
class ProductsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductsBinding
    private lateinit var database: AppDatabase
    private lateinit var productAdapter: ProductAdapter

    /** Todos os produtos guardados, antes de aplicar os filtros. */
    private var allProducts: List<ProductModel> = emptyList()

    private var selectedCategory: String = Categories.ALL
    private var selectedStatus: String = FILTRO_TODOS
    private var selectedOrder: Order = Order.NAME

    /** Critérios de ordenação disponíveis. */
    private enum class Order(@param:StringRes val labelRes: Int) {
        NAME(R.string.ordem_nome),
        QUANTITY_ASC(R.string.ordem_stock_asc),
        QUANTITY_DESC(R.string.ordem_stock_desc)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityProductsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        SystemBars.apply(binding.rootProducts)

        database = AppDatabase.getDatabase(this)

        // O ecrã inicial pode pedir para abrir já num estado concreto.
        selectedStatus = intent.getStringExtra(EXTRA_FILTRO_ESTADO)
            ?: FILTRO_TODOS

        // O ecrã de categorias pode abrir esta lista já filtrada.
        selectedCategory = intent.getStringExtra(EXTRA_CATEGORIA)
            ?: Categories.ALL

        BottomNav.setup(this, binding.bottomNav, R.id.nav_produtos)

        configurarRecyclerView()
        configurarCategorias()
        configurarEventos()
    }

    override fun onResume() {
        super.onResume()
        carregarProdutos()

        // Mensagem que tenha ficado do ecrã anterior.
        AppMessage.mostrarPendente(this)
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

    /** Cria a barra de categorias, com "Todas" em primeiro lugar. */
    private fun configurarCategorias() {

        Categories.LIST_WITH_ALL.forEach { category ->

            val chip = criarChip(category, category == selectedCategory)

            chip.setOnClickListener {
                selectedCategory = category
                aplicarFiltros()
            }

            binding.chipGroupCategories.addView(chip)
        }
    }

    /**
     * Cria a barra de estados do stock. As contagens só são
     * conhecidas depois de ler a base de dados, por isso os chips
     * são refeitos sempre que a lista muda.
     */
    private fun construirChipsDeEstado() {

        binding.chipGroupStatus.removeAllViews()

        val contagens = linkedMapOf(
            FILTRO_TODOS to allProducts.size,
            FILTRO_EM_STOCK to allProducts.count {
                StockLevel.levelOf(it) == StockLevel.Level.OK
            },
            FILTRO_STOCK_BAIXO to allProducts.count {
                StockLevel.levelOf(it) == StockLevel.Level.LOW
            },
            FILTRO_ESGOTADOS to allProducts.count {
                StockLevel.levelOf(it) == StockLevel.Level.OUT
            }
        )

        contagens.forEach { (estado, total) ->

            val texto = getString(
                R.string.filtro_com_contagem,
                etiquetaDoEstado(estado),
                total
            )

            val chip = criarChip(texto, estado == selectedStatus)

            chip.setOnClickListener {
                selectedStatus = estado
                aplicarFiltros()
            }

            binding.chipGroupStatus.addView(chip)
        }
    }

    private fun etiquetaDoEstado(estado: String): String = when (estado) {
        FILTRO_EM_STOCK -> getString(R.string.estado_em_stock)
        FILTRO_STOCK_BAIXO -> getString(R.string.estado_stock_baixo)
        FILTRO_ESGOTADOS -> getString(R.string.estado_esgotado)
        else -> getString(R.string.filtro_todos)
    }

    private fun criarChip(texto: String, selecionado: Boolean): Chip {

        val chip = layoutInflater.inflate(
            R.layout.item_chip_category,
            binding.chipGroupStatus,
            false
        ) as Chip

        chip.text = texto
        chip.isChecked = selecionado

        return chip
    }

    private fun configurarEventos() {

        binding.btnAddProduct.setOnClickListener {
            startActivity(Intent(this, AddProductActivity::class.java))
        }

        // A pesquisa reage a cada letra escrita.
        binding.edtSearch.addTextChangedListener(
            onTextChanged = { _, _, _, _ -> aplicarFiltros() }
        )

        binding.edtSearch.setOnEditorActionListener { _, actionId, _ ->

            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                esconderTeclado()
                true
            } else {
                false
            }
        }

        binding.btnSort.setOnClickListener { mostrarOpcoesOrdenacao() }
        binding.btnFilter.setOnClickListener { mostrarFiltroCategorias() }
    }

    private fun esconderTeclado() {

        binding.edtSearch.clearFocus()

        getSystemService<InputMethodManager>()
            ?.hideSoftInputFromWindow(binding.edtSearch.windowToken, 0)
    }

    private fun carregarProdutos() {

        lifecycleScope.launch {

            allProducts = database.productDao().getAllProducts()

            construirChipsDeEstado()
            aplicarFiltros()
        }
    }

    /** Aplica categoria, estado, pesquisa e ordenação, por esta ordem. */
    private fun aplicarFiltros() {

        val procura = binding.edtSearch.text?.toString()?.trim().orEmpty()

        val filtrados = allProducts
            .filter { produto ->
                selectedCategory == Categories.ALL ||
                        produto.category == selectedCategory
            }
            .filter { produto -> correspondeAoEstado(produto) }
            .filter { produto ->
                procura.isBlank() ||
                        produto.name.contains(procura, ignoreCase = true) ||
                        produto.category.contains(procura, ignoreCase = true) ||
                        produto.sku.contains(procura, ignoreCase = true) ||
                        produto.barcode.contains(procura, ignoreCase = true)
            }

        val ordenados = when (selectedOrder) {
            Order.QUANTITY_ASC -> filtrados.sortedBy { it.quantity }
            Order.QUANTITY_DESC -> filtrados.sortedByDescending { it.quantity }
            Order.NAME -> filtrados.sortedBy { it.name.lowercase() }
        }

        mostrarProdutos(ordenados)
    }

    private fun correspondeAoEstado(produto: ProductModel): Boolean =
        when (selectedStatus) {
            FILTRO_EM_STOCK ->
                StockLevel.levelOf(produto) == StockLevel.Level.OK

            FILTRO_STOCK_BAIXO ->
                StockLevel.levelOf(produto) == StockLevel.Level.LOW

            FILTRO_ESGOTADOS ->
                StockLevel.levelOf(produto) == StockLevel.Level.OUT

            else -> true
        }

    private fun mostrarProdutos(products: List<ProductModel>) {

        // A lista volta ao topo sempre que o conteúdo muda.
        productAdapter.submitList(products) {
            binding.recyclerProducts.scrollToPosition(0)
        }

        val vazio = products.isEmpty()

        binding.txtResultCount.text =
            getString(R.string.produtos_subtitulo, products.size)

        binding.txtTitle.text = if (selectedCategory == Categories.ALL) {
            getString(R.string.nav_produtos)
        } else {
            selectedCategory
        }

        binding.txtEmpty.text = when {
            selectedStatus != FILTRO_TODOS ->
                getString(R.string.lista_vazia_estado, etiquetaDoEstado(selectedStatus))

            selectedCategory != Categories.ALL ->
                getString(R.string.lista_vazia_categoria, selectedCategory)

            binding.edtSearch.text?.isNotBlank() == true ->
                getString(R.string.lista_vazia_pesquisa)

            else ->
                getString(R.string.lista_vazia)
        }

        binding.txtEmpty.visibility = if (vazio) View.VISIBLE else View.GONE

        binding.recyclerProducts.visibility =
            if (vazio) View.GONE else View.VISIBLE
    }

    /** Diálogo de filtragem por categoria. */
    private fun mostrarFiltroCategorias() {

        val categorias = Categories.LIST_WITH_ALL.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle(R.string.acao_filtrar_categoria)
            .setSingleChoiceItems(
                categorias,
                categorias.indexOf(selectedCategory)
            ) { dialog, posicao ->

                selectedCategory = categorias[posicao]
                sincronizarChipsDeCategoria()

                dialog.dismiss()
                aplicarFiltros()
            }
            .setNegativeButton(R.string.acao_cancelar, null)
            .show()
    }

    /** Mantém os chips a refletir a categoria escolhida no diálogo. */
    private fun sincronizarChipsDeCategoria() {

        val grupo = binding.chipGroupCategories

        for (indice in 0 until grupo.childCount) {

            val chip = grupo.getChildAt(indice) as Chip

            chip.isChecked = chip.text.toString() == selectedCategory
        }
    }

    /** Diálogo de ordenação pela quantidade em stock. */
    private fun mostrarOpcoesOrdenacao() {

        val opcoes = Order.entries
            .map { getString(it.labelRes) }
            .toTypedArray()

        AlertDialog.Builder(this)
            .setTitle(R.string.titulo_ordenar)
            .setSingleChoiceItems(opcoes, selectedOrder.ordinal) { dialog, posicao ->

                selectedOrder = Order.entries[posicao]

                dialog.dismiss()
                aplicarFiltros()
            }
            .setNegativeButton(R.string.acao_cancelar, null)
            .show()
    }

    companion object {

        const val EXTRA_FILTRO_ESTADO = "extra_filtro_estado"
        const val EXTRA_CATEGORIA = "extra_categoria"

        const val FILTRO_TODOS = "todos"
        const val FILTRO_EM_STOCK = "em_stock"
        const val FILTRO_STOCK_BAIXO = "stock_baixo"
        const val FILTRO_ESGOTADOS = "esgotados"
    }
}
