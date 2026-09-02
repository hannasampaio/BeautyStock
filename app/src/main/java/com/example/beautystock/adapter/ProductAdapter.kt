package com.example.beautystock.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.beautystock.R
import com.example.beautystock.databinding.ItemProductBinding
import com.example.beautystock.model.ProductModel
import java.text.NumberFormat
import java.util.Locale

/**
 * Adapter do RecyclerView que apresenta a lista de produtos.
 *
 * Usa ListAdapter com DiffUtil para atualizar apenas os elementos
 * que mudaram, evitando redesenhar toda a lista.
 */
class ProductAdapter(
    private val onProductClick: (ProductModel) -> Unit
) : ListAdapter<ProductModel, ProductAdapter.ProductViewHolder>(
    ProductDiffCallback()
) {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ProductViewHolder {

        val binding = ItemProductBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return ProductViewHolder(binding, onProductClick)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ProductViewHolder(
        private val binding: ItemProductBinding,
        private val onProductClick: (ProductModel) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(product: ProductModel) {

            binding.txtProductName.text = product.name

            // Por baixo do nome mostramos a marca; quando não existe
            // marca registada mostramos a categoria.
            binding.txtProductCategory.text = product.brand.ifBlank {
                product.category
            }

            binding.txtProductQuantity.text = "Stock: ${product.quantity} un."

            val currencyFormatter = NumberFormat.getCurrencyInstance(
                Locale("pt", "PT")
            )

            binding.txtProductPrice.text = currencyFormatter.format(product.price)

            mostrarImagem(product)
            mostrarEstadoStock(product.quantity)

            binding.root.setOnClickListener {
                onProductClick(product)
            }
        }

        /** Mostra a fotografia do produto ou um ícone por omissão. */
        private fun mostrarImagem(product: ProductModel) {

            if (product.imageUri.isBlank()) {
                binding.imgProduct.setImageResource(R.drawable.shopping_bag_24px)
                return
            }

            try {
                binding.imgProduct.setImageURI(product.imageUri.toUri())
            } catch (erro: SecurityException) {
                binding.imgProduct.setImageResource(R.drawable.shopping_bag_24px)
            }
        }

        /**
         * A cor da etiqueta de stock indica o nível de existências:
         * vermelho até 5 unidades, laranja até 15 e verde acima disso.
         */
        private fun mostrarEstadoStock(quantity: Int) {

            val background = when {
                quantity <= 5 -> R.drawable.bg_stock_low
                quantity <= 15 -> R.drawable.bg_stock_medium
                else -> R.drawable.bg_stock_available
            }

            val textColor = when {
                quantity <= 5 -> R.color.stock_low_text
                quantity <= 15 -> R.color.stock_medium_text
                else -> R.color.stock_available_text
            }

            binding.txtProductQuantity.setBackgroundResource(background)

            binding.txtProductQuantity.setTextColor(
                ContextCompat.getColor(binding.root.context, textColor)
            )
        }
    }

    class ProductDiffCallback : DiffUtil.ItemCallback<ProductModel>() {

        override fun areItemsTheSame(
            oldItem: ProductModel,
            newItem: ProductModel
        ): Boolean = oldItem.id == newItem.id

        override fun areContentsTheSame(
            oldItem: ProductModel,
            newItem: ProductModel
        ): Boolean = oldItem == newItem
    }
}
