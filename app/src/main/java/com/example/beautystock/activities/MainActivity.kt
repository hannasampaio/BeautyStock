package com.example.beautystock.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.beautystock.database.AppDatabase
import com.example.beautystock.databinding.ActivityMainBinding
import kotlinx.coroutines.launch
import com.example.beautystock.activities.ProductsActivity

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = AppDatabase.getDatabase(this)

        mostrarNomeUtilizador()
        configurarEventos()
    }

    override fun onResume() {
        super.onResume()
        atualizarResumo()
    }

    private fun mostrarNomeUtilizador() {

        val displayName = intent.getStringExtra(
            "USER_DISPLAY_NAME"
        ).orEmpty()

        val nomeApresentado = if (displayName.isNotBlank()) {
            displayName
        } else {
            "Administrador"
        }

        binding.txtWelcome.text = "Olá, $nomeApresentado! 👋"
    }

    private fun atualizarResumo() {

        lifecycleScope.launch {

            val totalProdutos =
                database.productDao().countProducts()

            binding.txtProductCount.text =
                totalProdutos.toString()

            // As categorias são fixas nesta fase.
            binding.txtCategoryCount.text = "6"
        }
    }

    private fun configurarEventos() {

        binding.cardAddProduct.setOnClickListener {

            val intent = Intent(
                this,
                AddProductActivity::class.java
            )

            startActivity(intent)
        }

        binding.cardViewProducts.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    ProductsActivity::class.java
                )
            )
        }


        binding.cardCategories.setOnClickListener {

            // Depois iremos abrir a página de categorias aqui.
        }

        binding.btnMenu.setOnClickListener {
            mostrarMenu()
        }

        binding.btnNotifications.setOnClickListener {
            mostrarDialogoNotificacoes()
        }
    }

    private fun mostrarMenu() {

        val opcoes = arrayOf(
            "Início",
            "Categorias",
            "Terminar sessão"
        )

        AlertDialog.Builder(this)
            .setTitle("Menu")
            .setItems(opcoes) { _, opcaoSelecionada ->

                when (opcaoSelecionada) {

                    0 -> {
                        // Já estamos no ecrã inicial.
                    }

                    1 -> {
                        // Depois iremos abrir Categorias.
                    }

                    2 -> {
                        mostrarDialogoLogout()
                    }
                }
            }
            .show()
    }

    private fun mostrarDialogoNotificacoes() {

        AlertDialog.Builder(this)
            .setTitle("Notificações")
            .setMessage("Não existem notificações novas.")
            .setPositiveButton("OK", null)
            .show()
    }

    private fun mostrarDialogoLogout() {

        AlertDialog.Builder(this)
            .setTitle("Terminar sessão?")
            .setMessage(
                "Tem a certeza de que deseja sair da aplicação?"
            )
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Sair") { _, _ ->
                terminarSessao()
            }
            .show()
    }

    private fun terminarSessao() {

        val intent = Intent(
            this,
            LoginActivity::class.java
        )

        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }
}