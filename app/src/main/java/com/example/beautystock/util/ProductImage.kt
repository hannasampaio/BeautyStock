package com.example.beautystock.util

import android.widget.ImageView
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.example.beautystock.R

/**
 * Utilitário para mostrar a imagem de um produto.
 *
 * O campo "imageUri" do produto pode conter dois tipos de valor:
 *  - "res:nome"  -> imagem incluída na aplicação (pasta drawable);
 *  - um URI      -> fotografia escolhida pelo utilizador na galeria.
 */
object ProductImage {

    private const val RESOURCE_PREFIX = "res:"

    /** Constrói o valor a guardar para uma imagem da pasta drawable. */
    fun fromResource(name: String): String = "$RESOURCE_PREFIX$name"

    /**
     * Coloca a imagem do produto no [imageView].
     * Se não existir imagem válida, mostra um ícone genérico.
     */
    fun load(imageView: ImageView, imageUri: String) {

        if (imageUri.isBlank()) {
            mostrarIconePorOmissao(imageView)
            return
        }

        if (imageUri.startsWith(RESOURCE_PREFIX)) {
            mostrarDrawable(imageView, imageUri.removePrefix(RESOURCE_PREFIX))
            return
        }

        try {
            // Fotografias reais são mostradas com as suas cores originais.
            imageView.imageTintList = null
            imageView.setImageURI(imageUri.toUri())

            // setImageURI devolve silenciosamente sem imagem quando o
            // ficheiro já não existe; nesse caso usamos o ícone genérico.
            if (imageView.drawable == null) {
                mostrarIconePorOmissao(imageView)
            }
        } catch (erro: SecurityException) {
            mostrarIconePorOmissao(imageView)
        }
    }

    private fun mostrarDrawable(imageView: ImageView, name: String) {

        val resourceId = imageView.context.resources.getIdentifier(
            name,
            "drawable",
            imageView.context.packageName
        )

        if (resourceId != 0) {
            // As fotografias dos produtos não podem levar cor por cima.
            imageView.imageTintList = null
            imageView.setImageResource(resourceId)
        } else {
            mostrarIconePorOmissao(imageView)
        }
    }

    /**
     * Ícone genérico usado quando o produto não tem imagem.
     * Ao contrário das fotografias, este é pintado com a cor da marca.
     */
    private fun mostrarIconePorOmissao(imageView: ImageView) {

        imageView.setImageResource(R.drawable.shopping_bag_24px)

        imageView.imageTintList = ContextCompat.getColorStateList(
            imageView.context,
            R.color.beauty_primary
        )
    }
}
