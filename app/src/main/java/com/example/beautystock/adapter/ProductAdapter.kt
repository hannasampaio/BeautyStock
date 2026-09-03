package com.example.beautystock.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.beautystock.R
import com.example.beautystock.databinding.ItemProductBinding
import com.example.beautystock.model.ProductModel
import com.example.beautystock.util.Money
import com.example.beautystock.util.ProductImage
import com.example.beautystock.util.StockLevel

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

            val contexto = binding.root.context

            binding.txtProductName.text = product.name
            binding.txtProductCategory.text = product.category
            binding.txtProductPrice.text = Money.format(product.price)

            binding.txtProductQuantity.text = contexto.getString(
                R.string.formato_unidades_curto,
                product.quantity
            )

            ProductImage.load(binding.imgProduct, product.imageUri)

            StockLevel.applyPill(binding.txtProductStatus, product)

            binding.viewEdge.setBackgroundResource(
                StockLevel.levelOf(product).edgeRes
            )

            binding.root.setOnClickListener {
                onProductClick(product)
            }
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
