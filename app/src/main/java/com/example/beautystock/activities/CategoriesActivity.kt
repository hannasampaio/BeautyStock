package com.example.beautystock.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.beautystock.R
import com.example.beautystock.database.AppDatabase
import com.example.beautystock.ui.AppMessage
import com.example.beautystock.ui.SystemBars
import com.example.beautystock.databinding.ActivityCategoriesBinding
import com.example.beautystock.databinding.ItemCategoryBinding
import com.example.beautystock.ui.BottomNav
import com.example.beautystock.util.Categories
import com.example.beautystock.util.CategoryIcons
import kotlinx.coroutines.launch

/**
 * Lista as categorias de produtos com o número de artigos de cada
 * uma. Tocar numa categoria abre a lista de produtos já filtrada.
 */
class CategoriesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCategoriesBinding
    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityCategoriesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        SystemBars.apply(binding.rootCategories)

        database = AppDatabase.getDatabase(this)

        BottomNav.setup(this, binding.bottomNav, R.id.nav_categorias)
    }

    override fun onResume() {
        super.onResume()
        mostrarCategorias()

        // Mensagem que tenha ficado do ecrã anterior.
        AppMessage.mostrarPendente(this)
    }

    private fun mostrarCategorias() {

        lifecycleScope.launch {

            val dao = database.productDao()

            binding.containerCategories.removeAllViews()

            Categories.LIST.forEach { categoria ->

                val total = dao.countByCategory(categoria)

                val linha = ItemCategoryBinding.inflate(
                    layoutInflater,
                    binding.containerCategories,
                    false
                )

                linha.txtCategoryName.text = categoria

                linha.txtCategoryCount.text = when (total) {
                    0 -> getString(R.string.categoria_sem_produtos)
                    1 -> getString(R.string.categoria_contagem_singular)
                    else -> getString(R.string.categoria_contagem, total)
                }

                linha.imgIcon.setImageResource(
                    CategoryIcons.iconFor(categoria)
                )

                linha.root.setOnClickListener {
                    abrirProdutosDaCategoria(categoria)
                }

                binding.containerCategories.addView(linha.root)
            }
        }
    }

    private fun abrirProdutosDaCategoria(categoria: String) {

        val intent = Intent(this, ProductsActivity::class.java)

        intent.putExtra(ProductsActivity.EXTRA_CATEGORIA, categoria)

        startActivity(intent)
    }
}
