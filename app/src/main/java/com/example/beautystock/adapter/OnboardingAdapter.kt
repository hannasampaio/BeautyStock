package com.example.beautystock.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.beautystock.databinding.ItemOnboardingPageBinding
import com.example.beautystock.model.OnboardingPage

/**
 * Adapter do ViewPager2 que apresenta as páginas da apresentação
 * inicial. Cada página é apenas uma imagem a toda a largura.
 */
class OnboardingAdapter(
    private val pages: List<OnboardingPage>
) : RecyclerView.Adapter<OnboardingAdapter.PageViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): PageViewHolder {

        val binding = ItemOnboardingPageBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return PageViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PageViewHolder, position: Int) {
        holder.bind(pages[position])
    }

    override fun getItemCount(): Int = pages.size

    class PageViewHolder(
        private val binding: ItemOnboardingPageBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(page: OnboardingPage) {

            binding.imgPage.setImageResource(page.imageRes)

            binding.imgPage.contentDescription =
                binding.root.context.getString(page.descriptionRes)
        }
    }
}
