package com.example.beautystock.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.beautystock.model.ProductModel

/**
 * Operações de acesso à tabela de produtos.
 */
@Dao
interface ProductDao {

    @Insert
    suspend fun insertProduct(product: ProductModel)

    @Insert
    suspend fun insertProducts(products: List<ProductModel>)

    @Update
    suspend fun updateProduct(product: ProductModel)

    @Delete
    suspend fun deleteProduct(product: ProductModel)

    @Query("SELECT * FROM products ORDER BY name COLLATE NOCASE ASC")
    suspend fun getAllProducts(): List<ProductModel>

    @Query("SELECT * FROM products WHERE id = :productId LIMIT 1")
    suspend fun getProductById(productId: Int): ProductModel?

    /** Produtos ordenados do menor para o maior stock. */
    @Query("SELECT * FROM products ORDER BY quantity ASC")
    suspend fun getProductsByQuantityAscending(): List<ProductModel>

    /** Produtos ordenados do maior para o menor stock. */
    @Query("SELECT * FROM products ORDER BY quantity DESC")
    suspend fun getProductsByQuantityDescending(): List<ProductModel>

    /** Produtos de uma categoria específica. */
    @Query(
        """
        SELECT * FROM products
        WHERE category = :category
        ORDER BY name COLLATE NOCASE ASC
        """
    )
    suspend fun getProductsByCategory(category: String): List<ProductModel>

    /** Produtos que já não têm existências. */
    @Query("SELECT * FROM products WHERE quantity <= 0")
    suspend fun getOutOfStock(): List<ProductModel>

    /** Produtos que atingiram o stock mínimo definido. */
    @Query(
        """
        SELECT * FROM products
        WHERE quantity > 0 AND quantity <= minStock
        ORDER BY quantity ASC
        """
    )
    suspend fun getLowStock(): List<ProductModel>

    /** Altera apenas a quantidade, usado nas entradas e saídas. */
    @Query("UPDATE products SET quantity = :quantity WHERE id = :productId")
    suspend fun updateQuantity(productId: Int, quantity: Int)

    @Query("SELECT COUNT(*) FROM products")
    suspend fun countProducts(): Int

    @Query("SELECT COUNT(*) FROM products WHERE category = :category")
    suspend fun countByCategory(category: String): Int

    /**
     * Conta os produtos com o mesmo nome, ignorando maiúsculas.
     * O identificador recebido é excluído para que, ao editar,
     * o próprio produto não seja considerado duplicado.
     */
    @Query(
        """
        SELECT COUNT(*) FROM products
        WHERE name = :name COLLATE NOCASE
        AND id <> :ignoreId
        """
    )
    suspend fun countByName(name: String, ignoreId: Int): Int
}
