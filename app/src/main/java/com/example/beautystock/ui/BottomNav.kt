package com.example.beautystock.ui

import android.content.Intent
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.beautystock.R
import com.example.beautystock.activities.AddProductActivity
import com.example.beautystock.activities.CategoriesActivity
import com.example.beautystock.activities.MainActivity
import com.example.beautystock.activities.ProductsActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

/**
 * Liga a barra de navegação inferior partilhada pelos ecrãs
 * principais: Início, Produtos, Categorias e Mais.
 *
 * Ao mudar de separador, o ecrã atual é fechado para que a pilha
 * de navegação não cresça sempre que se alterna entre eles. O
 * separador "Mais" não muda de ecrã: abre o menu do utilizador,
 * através de [aoAbrirMais].
 */
object BottomNav {

    fun setup(
        activity: AppCompatActivity,
        view: BottomNavigationView,
        selectedId: Int,
        aoAbrirMais: (() -> Unit)? = null
    ) {

        view.selectedItemId = selectedId

        view.setOnItemSelectedListener { item ->

            if (item.itemId == selectedId) {
                return@setOnItemSelectedListener true
            }

            // "Mais" abre o menu do utilizador e mantém o separador
            // atual selecionado.
            if (item.itemId == R.id.nav_mais) {

                if (aoAbrirMais != null) {
                    aoAbrirMais()
                } else {
                    menuPadrao(activity)
                }

                return@setOnItemSelectedListener false
            }

            val destino = when (item.itemId) {
                R.id.nav_produtos -> ProductsActivity::class.java
                R.id.nav_categorias -> CategoriesActivity::class.java
                else -> MainActivity::class.java
            }

            val intent = Intent(activity, destino)

            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP

            activity.startActivity(intent)

            // O ecrã inicial é a raiz da aplicação e mantém-se aberto.
            if (selectedId != R.id.nav_inicio) {
                activity.finish()
            }

            activity.overridePendingTransition(0, 0)

            true
        }
    }

    /**
     * Menu do separador "Mais" nos ecrãs que não têm um próprio:
     * dá acesso às mesmas ações do ecrã inicial.
     */
    private fun menuPadrao(activity: AppCompatActivity) {

        val opcoes = arrayOf(
            activity.getString(R.string.menu_registar),
            activity.getString(R.string.menu_consultar),
            activity.getString(R.string.menu_categorias)
        )

        AlertDialog.Builder(activity)
            .setTitle(R.string.nav_mais)
            .setItems(opcoes) { _, escolhida ->

                val destino = when (escolhida) {
                    0 -> AddProductActivity::class.java
                    1 -> ProductsActivity::class.java
                    else -> CategoriesActivity::class.java
                }

                activity.startActivity(Intent(activity, destino))
            }
            .show()
    }
}
