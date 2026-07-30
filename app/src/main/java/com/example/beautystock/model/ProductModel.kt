package com.example.beautystock.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductModel(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String,

    val category: String,

    val quantity: Int,

    val price: Double
)