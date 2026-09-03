package com.example.beautystock.util

import androidx.annotation.DrawableRes
import com.example.beautystock.R

/**
 * Ícone associado a cada categoria, usado na lista de categorias.
 */
object CategoryIcons {

    @DrawableRes
    fun iconFor(category: String): Int = when (category) {
        "Maquilhagem" -> R.drawable.shoppingmode_24px
        "Perfumes" -> R.drawable.fragrance_24px
        "Cuidados de rosto" -> R.drawable.check_box_24px
        "Cuidados de corpo" -> R.drawable.local_mall_24px
        "Cabelo" -> R.drawable.shopping_bag_24px
        "Acessórios" -> R.drawable.folder_24px
        else -> R.drawable.category_24px
    }
}
