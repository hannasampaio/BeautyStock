package com.example.beautystock.ui

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import com.example.beautystock.R
import com.example.beautystock.activities.CategoriesActivity
import com.example.beautystock.activities.MainActivity
import com.example.beautystock.activities.ProductsActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

/**
 * Liga a barra de navegação inferior partilhada pelos três ecrãs
 * principais: Início, Produtos e Categorias.
 *
 * Ao mudar de separador, o ecrã atual é fechado para que a pilha
 * de navegação não cresça sempre que se alterna entre eles.
 */
object BottomNav {

    fun setup(activity: AppCompatActivity, view: BottomNavigationView, selectedId: Int) {

        view.selectedItemId = selectedId

        view.setOnItemSelectedListener { item ->

            if (item.itemId == selectedId) {
                return@setOnItemSelectedListener true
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
}
