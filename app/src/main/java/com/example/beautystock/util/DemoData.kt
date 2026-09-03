package com.example.beautystock.util

import com.example.beautystock.model.ProductModel
import java.util.Calendar

/**
 * Produtos de demonstração criados no primeiro arranque da aplicação.
 *
 * Servem para que a lista, a pesquisa, a ordenação, os filtros por
 * estado de stock e os alertas possam ser testados de imediato.
 * As imagens estão incluídas na pasta "drawable" da aplicação.
 */
object DemoData {

    /** Devolve uma data de validade daqui a [meses] meses. */
    private fun validadeEm(meses: Int): Long {

        val calendario = Calendar.getInstance()
        calendario.add(Calendar.MONTH, meses)

        return calendario.timeInMillis
    }

    private var contador = 0

    private fun produto(
        name: String,
        category: String,
        price: Double,
        cost: Double,
        quantity: Int,
        minStock: Int,
        image: String,
        supplier: String,
        location: String,
        meses: Int,
        description: String,
        unit: String = "Unidade (un.)"
    ): ProductModel {

        contador++

        return ProductModel(
            name = name,
            category = category,
            sku = "BST-%05d".format(89200 + contador),
            barcode = "560%010d".format(1234567 + contador * 37),
            price = price,
            costPrice = cost,
            vatRate = 23,
            quantity = quantity,
            minStock = minStock,
            unit = unit,
            batchNumber = "LOT-2026-%c%02d".format('A' + (contador % 5), contador),
            expiryDate = validadeEm(meses),
            supplier = supplier,
            location = location,
            description = description,
            imageUri = ProductImage.fromResource(image)
        )
    }

    private const val LUXE = "Luxe Derm Cosmetics Lda."
    private const val BELLA = "Bella Distribuição"
    private const val NORD = "NordPerfumes Lda."
    private const val SILK = "Silk Hair Portugal"
    private const val ALOE = "Aloe Natural"

    val PRODUCTS: List<ProductModel> by lazy {
        listOf(

            // --- Maquilhagem ---
            produto(
                "Batom Matte", "Maquilhagem", 6.90, 3.10, 18, 6, "batom",
                BELLA, "Prat. A-01 / Gaveta 1", 24,
                "Batom matte de longa duração com alta pigmentação."
            ),
            produto(
                "Paleta de Sombras Nude", "Maquilhagem", 18.50, 9.20, 7, 8,
                "paletasombra", BELLA, "Prat. A-01 / Gaveta 2", 30,
                "Paleta com doze tons neutros para o dia e para a noite."
            ),
            produto(
                "Base Líquida", "Maquilhagem", 22.90, 11.40, 12, 5, "base",
                BELLA, "Prat. A-02 / Gaveta 1", 18,
                "Base de cobertura média com acabamento natural."
            ),
            produto(
                "Pó Compacto", "Maquilhagem", 16.50, 7.80, 9, 5, "pocompacto",
                BELLA, "Prat. A-02 / Gaveta 2", 20,
                "Pó compacto que controla o brilho durante todo o dia."
            ),

            // --- Perfumes ---
            produto(
                "Perfume Floral", "Perfumes", 45.00, 21.00, 6, 4,
                "perfumefeminino", NORD, "Prat. B-01 / Vitrina", 48,
                "Eau de parfum floral com notas de jasmim e baunilha."
            ),
            produto(
                "Perfume Amadeirado", "Perfumes", 49.90, 23.50, 4, 4,
                "perfumehomem", NORD, "Prat. B-01 / Vitrina", 48,
                "Fragrância amadeirada intensa, ideal para a noite."
            ),
            produto(
                "Perfume Infantil", "Perfumes", 19.90, 8.60, 11, 5,
                "perfumekids", NORD, "Prat. B-02 / Gaveta 1", 36,
                "Colónia suave e sem álcool, indicada para crianças."
            ),

            // --- Cuidados de rosto ---
            produto(
                "Sérum Facial", "Cuidados de rosto", 32.00, 14.80, 8, 5,
                "serum", LUXE, "Prat. C-01 / Gaveta 1", 12,
                "Sérum com vitamina C que uniformiza o tom da pele.",
                unit = "Mililitros (ml)"
            ),
            produto(
                "Creme Hidratante Facial", "Cuidados de rosto", 24.50, 10.90, 14,
                6, "cremehidratante", LUXE, "Prat. C-01 / Gaveta 2", 15,
                "Hidratação diária para peles normais a secas."
            ),
            produto(
                "Protetor Solar SPF50", "Cuidados de rosto", 21.90, 9.40, 20, 8,
                "protetorsolar", LUXE, "Prat. C-02 / Gaveta 1", 10,
                "Proteção solar alta com textura leve, sem oleosidade."
            ),

            // --- Cuidados de corpo ---
            produto(
                "Hidratante Corporal", "Cuidados de corpo", 15.90, 6.70, 16, 6,
                "hidratantecorporal", ALOE, "Prat. D-01 / Gaveta 1", 22,
                "Leite corporal de rápida absorção com aloé vera."
            ),
            produto(
                "Óleo Corporal", "Cuidados de corpo", 18.90, 8.10, 5, 5,
                "oleocorporal", ALOE, "Prat. D-01 / Gaveta 2", 20,
                "Óleo nutritivo que deixa a pele macia e luminosa.",
                unit = "Mililitros (ml)"
            ),
            produto(
                "Sabonete Líquido", "Cuidados de corpo", 7.50, 2.90, 25, 10,
                "saboneteliquido", ALOE, "Prat. D-02 / Gaveta 1", 28,
                "Sabonete líquido suave para uso diário."
            ),

            // --- Cabelo ---
            produto(
                "Shampoo Nutritivo", "Cabelo", 12.90, 5.40, 22, 8, "shampoo",
                SILK, "Prat. E-01 / Gaveta 1", 26,
                "Shampoo sem sulfatos para cabelos secos."
            ),
            produto(
                "Condicionador", "Cabelo", 12.90, 5.40, 19, 8, "condicionador",
                SILK, "Prat. E-01 / Gaveta 2", 26,
                "Condicionador que facilita o desembaraçar."
            ),
            produto(
                "Máscara Capilar", "Cabelo", 16.90, 7.20, 0, 5,
                "mascaracapilar", SILK, "Prat. E-02 / Gaveta 1", 24,
                "Tratamento intensivo semanal para cabelos danificados."
            ),

            // --- Acessórios ---
            produto(
                "Escova de Cabelo", "Acessórios", 9.90, 3.80, 13, 5,
                "escovacabelo", SILK, "Prat. F-01 / Cesto 1", 60,
                "Escova almofadada que reduz a quebra do cabelo."
            ),
            produto(
                "Prendedor de Cabelo", "Acessórios", 4.50, 1.30, 30, 12,
                "prendedorcabelo", SILK, "Prat. F-01 / Cesto 2", 60,
                "Conjunto de prendedores resistentes.",
                unit = "Kit promocional"
            ),
            produto(
                "Arco de Cabelo", "Acessórios", 5.90, 2.10, 2, 5, "arcocabelo",
                SILK, "Prat. F-02 / Cesto 1", 60,
                "Arco acolchoado, confortável para uso prolongado."
            )
        )
    }
}
