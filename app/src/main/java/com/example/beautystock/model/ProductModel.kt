package com.example.beautystock.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidade que representa um produto de cosmética guardado na
 * base de dados local (tabela "products").
 */
@Entity(tableName = "products")
data class ProductModel(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String,

    val category: String,

    val quantity: Int,

    val price: Double,

    /** Marca do produto. Campo opcional. */
    val brand: String = "",

    /** Descrição livre do produto. Campo opcional. */
    val description: String = "",

    /** URI da imagem escolhida pelo utilizador. Vazio quando não existe. */
    val imageUri: String = ""
)
