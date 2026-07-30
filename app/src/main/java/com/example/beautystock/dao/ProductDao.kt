package com.example.beautystock.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.beautystock.model.ProductModel

@Dao
interface ProductDao {

    @Insert
    suspend fun insertProduct(
        product: ProductModel
    )

    @Query("SELECT * FROM products")
    suspend fun getAllProducts(): List<ProductModel>

    @Query(
        """
        SELECT * FROM products
        WHERE id = :productId
        LIMIT 1
        """
    )
    suspend fun getProductById(
        productId: Int
    ): ProductModel?

    @Query(
        """
        SELECT * FROM products
        ORDER BY quantity ASC
        """
    )
    suspend fun getProductsByQuantityAscending():
            List<ProductModel>

    @Query(
        """
        SELECT * FROM products
        ORDER BY quantity DESC
        """
    )
    suspend fun getProductsByQuantityDescending():
            List<ProductModel>

    @Query(
        """
        SELECT * FROM products
        WHERE category = :category
        """
    )
    suspend fun getProductsByCategory(
        category: String
    ): List<ProductModel>

    @Delete
    suspend fun deleteProduct(
        product: ProductModel
    )

    @Query("SELECT COUNT(*) FROM products")
    suspend fun countProducts(): Int
}