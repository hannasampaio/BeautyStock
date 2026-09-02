package com.example.beautystock.util

import com.example.beautystock.model.ProductModel

/**
 * Produtos de demonstração criados no primeiro arranque da aplicação.
 *
 * Servem para que a lista, a pesquisa, a ordenação por stock e o
 * filtro por categoria possam ser testados de imediato. As imagens
 * estão incluídas na pasta "drawable" da aplicação.
 */
object DemoData {

    private fun produto(
        name: String,
        category: String,
        brand: String,
        price: Double,
        quantity: Int,
        image: String,
        description: String
    ) = ProductModel(
        name = name,
        category = category,
        brand = brand,
        price = price,
        quantity = quantity,
        imageUri = ProductImage.fromResource(image),
        description = description
    )

    val PRODUCTS: List<ProductModel> = listOf(

        // --- Maquilhagem ---
        produto(
            "Batom Matte", "Maquilhagem", "Ruby Rose", 6.90, 18, "batom",
            "Batom matte de longa duração com alta pigmentação."
        ),
        produto(
            "Paleta de Sombras Nude", "Maquilhagem", "Nude", 18.50, 7, "paletasombra",
            "Paleta com doze tons neutros para o dia e para a noite."
        ),
        produto(
            "Base Líquida", "Maquilhagem", "Vizzela", 22.90, 12, "base",
            "Base de cobertura média com acabamento natural."
        ),
        produto(
            "Pó Compacto", "Maquilhagem", "Dailus", 16.50, 9, "pocompacto",
            "Pó compacto que controla o brilho durante todo o dia."
        ),

        // --- Perfumes ---
        produto(
            "Perfume Floral", "Perfumes", "Bloom", 45.00, 6, "perfumefeminino",
            "Eau de parfum floral com notas de jasmim e baunilha."
        ),
        produto(
            "Perfume Amadeirado", "Perfumes", "Nord", 49.90, 4, "perfumehomem",
            "Fragrância amadeirada intensa, ideal para a noite."
        ),
        produto(
            "Perfume Infantil", "Perfumes", "Little", 19.90, 11, "perfumekids",
            "Colónia suave e sem álcool, indicada para crianças."
        ),

        // --- Cuidados de rosto ---
        produto(
            "Sérum Facial", "Cuidados de rosto", "GlowLab", 32.00, 8, "serum",
            "Sérum com vitamina C que uniformiza o tom da pele."
        ),
        produto(
            "Creme Hidratante Facial", "Cuidados de rosto", "GlowLab", 24.50, 14, "cremehidratante",
            "Hidratação diária para peles normais a secas."
        ),
        produto(
            "Protetor Solar SPF50", "Cuidados de rosto", "SunCare", 21.90, 20, "protetorsolar",
            "Proteção solar alta com textura leve, sem oleosidade."
        ),

        // --- Cuidados de corpo ---
        produto(
            "Hidratante Corporal", "Cuidados de corpo", "Aloe", 15.90, 16, "hidratantecorporal",
            "Leite corporal de rápida absorção com aloé vera."
        ),
        produto(
            "Óleo Corporal", "Cuidados de corpo", "Aloe", 18.90, 5, "oleocorporal",
            "Óleo nutritivo que deixa a pele macia e luminosa."
        ),
        produto(
            "Sabonete Líquido", "Cuidados de corpo", "Pure", 7.50, 25, "saboneteliquido",
            "Sabonete líquido suave para uso diário."
        ),

        // --- Cabelo ---
        produto(
            "Shampoo Nutritivo", "Cabelo", "Silk", 12.90, 22, "shampoo",
            "Shampoo sem sulfatos para cabelos secos."
        ),
        produto(
            "Condicionador", "Cabelo", "Silk", 12.90, 19, "condicionador",
            "Condicionador que facilita o desembaraçar."
        ),
        produto(
            "Máscara Capilar", "Cabelo", "Silk", 16.90, 3, "mascaracapilar",
            "Tratamento intensivo semanal para cabelos danificados."
        ),

        // --- Acessórios ---
        produto(
            "Escova de Cabelo", "Acessórios", "Style", 9.90, 13, "escovacabelo",
            "Escova almofadada que reduz a quebra do cabelo."
        ),
        produto(
            "Prendedor de Cabelo", "Acessórios", "Style", 4.50, 30, "prendedorcabelo",
            "Conjunto de prendedores resistentes."
        ),
        produto(
            "Arco de Cabelo", "Acessórios", "Style", 5.90, 2, "arcocabelo",
            "Arco acolchoado, confortável para uso prolongado."
        )
    )
}
