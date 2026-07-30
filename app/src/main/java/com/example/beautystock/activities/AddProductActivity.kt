package com.example.beautystock.activities

import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.beautystock.databinding.ActivityAddProductBinding

class AddProductActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddProductBinding

    private val categories = listOf(
        "Maquilhagem",
        "Perfumes",
        "Cuidados de rosto",
        "Cuidados de corpo",
        "Cabelo",
        "Acessórios"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAddProductBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarCategorias()
        configurarEventos()
    }

    private fun configurarCategorias() {

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            categories
        )

        binding.autoCategory.setAdapter(adapter)
    }

    private fun configurarEventos() {

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnCancel.setOnClickListener {
            finish()
        }

        binding.cardProductImage.setOnClickListener {
            // A seleção da imagem será implementada depois.
        }

        binding.btnSaveProduct.setOnClickListener {
            // A validação e o Room serão implementados no próximo passo.
        }
    }
}