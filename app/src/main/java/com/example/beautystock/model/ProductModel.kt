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

    // --- Identificação ---

    val name: String,

    val category: String,

    /** Referência interna da loja. */
    val sku: String = "",

    /** Código de barras EAN-13. */
    val barcode: String = "",

    // --- Preços ---

    /** Preço de venda ao público. */
    val price: Double,

    /** Preço de compra, usado para calcular a margem. */
    val costPrice: Double = 0.0,

    /** Taxa de IVA aplicável, em percentagem. */
    val vatRate: Int = 23,

    // --- Inventário ---

    val quantity: Int,

    /** Abaixo desta quantidade o produto entra em alerta. */
    val minStock: Int = 5,

    /** Unidade de medida (unidade, caixa, mililitros...). */
    val unit: String = "Unidade (un.)",

    // --- Lote e logística ---

    val batchNumber: String = "",

    /** Data de validade em milissegundos. Zero quando não existe. */
    val expiryDate: Long = 0L,

    val supplier: String = "",

    /** Localização física em armazém. */
    val location: String = "",

    // --- Restante ---

    val description: String = "",

    /** Imagem do produto: um URI da galeria ou uma imagem da aplicação. */
    val imageUri: String = ""
) {

    /** Valor total das existências deste produto. */
    val stockValue: Double
        get() = price * quantity

    /** Lucro por unidade vendida. */
    val unitProfit: Double
        get() = price - costPrice

    /**
     * Margem de lucro bruta, em percentagem do preço de venda.
     * Devolve zero quando o preço de custo não foi registado.
     */
    val marginPercent: Double
        get() = if (costPrice <= 0.0 || price <= 0.0) {
            0.0
        } else {
            unitProfit / price * 100
        }
}
