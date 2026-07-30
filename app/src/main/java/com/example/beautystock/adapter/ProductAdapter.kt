package com.example.beautystock.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.beautystock.R
import com.example.beautystock.databinding.ItemProductBinding
import com.example.beautystock.model.ProductModel
import java.text.NumberFormat
import java.util.Locale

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

        return ProductViewHolder(
            binding = binding,
            onProductClick = onProductClick
        )
    }

    override fun onBindViewHolder(
        holder: ProductViewHolder,
        position: Int
    ) {
        holder.bind(getItem(position))
    }

    class ProductViewHolder(
        private val binding: ItemProductBinding,
        private val onProductClick: (ProductModel) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(product: ProductModel) {

            binding.txtProductName.text = product.name
            binding.txtProductCategory.text = product.category

            binding.txtProductQuantity.text =
                "Stock: ${product.quantity} un."

            val currencyFormatter = NumberFormat.getCurrencyInstance(
                Locale("pt", "PT")
            )

            binding.txtProductPrice.text =
                currencyFormatter.format(product.price)

            val stockBackground = when {
                product.quantity <= 5 -> {
                    R.drawable.bg_stock_low
                }

                product.quantity <= 15 -> {
                    R.drawable.bg_stock_medium
                }

                else -> {
                    R.drawable.bg_stock_available
                }
            }

            val stockTextColor = when {
                product.quantity <= 5 -> {
                    R.color.stock_low_text
                }

                product.quantity <= 15 -> {
                    R.color.stock_medium_text
                }

                else -> {
                    R.color.stock_available_text
                }
            }

            binding.txtProductQuantity.setBackgroundResource(
                stockBackground
            )

            binding.txtProductQuantity.setTextColor(
                ContextCompat.getColor(
                    binding.root.context,
                    stockTextColor
                )
            )

            binding.root.setOnClickListener {
                onProductClick(product)
            }
        }
    }

    class ProductDiffCallback :
        DiffUtil.ItemCallback<ProductModel>() {

        override fun areItemsTheSame(
            oldItem: ProductModel,
            newItem: ProductModel
        ): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(
            oldItem: ProductModel,
            newItem: ProductModel
        ): Boolean {
            return oldItem == newItem
        }
    }
}