package com.example.beautystock.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.beautystock.R
import com.example.beautystock.adapter.OnboardingAdapter
import com.example.beautystock.ui.SystemBars
import com.example.beautystock.databinding.ActivityOnboardingBinding
import com.example.beautystock.model.OnboardingPage

/**
 * Apresentação inicial da aplicação, mostrada antes do login.
 *
 * Três páginas que se deslizam para os lados, com os botões
 * "Entrar" e "Criar conta" sempre visíveis, indicadores clicáveis
 * e a opção "Pular" no canto superior direito.
 */
class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding

    /** As três páginas, pela ordem em que aparecem. */
    private val pages = listOf(
        OnboardingPage(
            R.drawable.onboarding_cabelo,
            R.string.onboarding_cabelo_desc
        ),
        OnboardingPage(
            R.drawable.onboarding_categorias,
            R.string.onboarding_categorias_desc
        ),
        OnboardingPage(
            R.drawable.onboarding_perfumes,
            R.string.onboarding_perfumes_desc
        )
    )

    /** Os círculos visíveis, um por página. */
    private val indicators = mutableListOf<View>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        SystemBars.apply(binding.rootOnboarding)
        configurarPaginas()
        criarIndicadores()
        configurarEventos()
    }

    private fun configurarPaginas() {

        binding.pagerOnboarding.adapter = OnboardingAdapter(pages)

        binding.pagerOnboarding.registerOnPageChangeCallback(
            object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    atualizarIndicadores(position)
                }
            }
        )
    }

    /**
     * Cria um indicador por página.
     *
     * Cada um é uma área de toque larga com o círculo pequeno ao
     * centro: assim é fácil de acertar sem alterar o desenho. As
     * áreas sobrepõem-se um pouco para que os círculos fiquem à
     * mesma distância uns dos outros.
     */
    private fun criarIndicadores() {

        val toque = resources.getDimensionPixelSize(R.dimen.onboarding_dot_touch)
        val circulo = resources.getDimensionPixelSize(R.dimen.onboarding_dot)
        val sobreposicao = resources.getDimensionPixelSize(R.dimen.onboarding_dot_overlap)

        pages.indices.forEach { indice ->

            val area = FrameLayout(this)

            val parametros = LinearLayout.LayoutParams(toque, toque)
            parametros.marginStart = if (indice == 0) 0 else sobreposicao
            area.layoutParams = parametros

            area.isClickable = true
            area.isFocusable = true
            area.contentDescription = getString(
                R.string.onboarding_pagina,
                indice + 1,
                pages.size
            )

            area.setOnClickListener {
                // Muda de página com a mesma animação do deslizar.
                binding.pagerOnboarding.setCurrentItem(indice, true)
            }

            val ponto = View(this)

            val parametrosPonto = FrameLayout.LayoutParams(circulo, circulo)
            parametrosPonto.gravity = android.view.Gravity.CENTER
            ponto.layoutParams = parametrosPonto

            area.addView(ponto)

            binding.layoutIndicators.addView(area)
            indicators.add(ponto)
        }

        atualizarIndicadores(0)
    }

    /** Deixa roxo o círculo da página atual e lilás os restantes. */
    private fun atualizarIndicadores(paginaAtual: Int) {

        indicators.forEachIndexed { indice, ponto ->

            ponto.setBackgroundResource(
                if (indice == paginaAtual) {
                    R.drawable.bg_onboarding_dot_active
                } else {
                    R.drawable.bg_onboarding_dot
                }
            )
        }
    }

    private fun configurarEventos() {

        binding.btnEntrar.setOnClickListener {
            abrir(LoginActivity::class.java)
        }

        binding.btnCriarConta.setOnClickListener {
            abrir(RegisterActivity::class.java)
        }

        binding.btnPular.setOnClickListener {
            // A apresentação fica por baixo: ao voltar do login, o
            // carrossel reaparece na página em que estava.
            abrir(LoginActivity::class.java)
        }
    }

    private fun abrir(destino: Class<*>) {
        startActivity(Intent(this, destino))
    }
}
