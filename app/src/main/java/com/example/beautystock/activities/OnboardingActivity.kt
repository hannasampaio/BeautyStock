package com.example.beautystock.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.viewpager2.widget.ViewPager2
import com.example.beautystock.R
import com.example.beautystock.adapter.OnboardingAdapter
import com.example.beautystock.databinding.ActivityOnboardingBinding
import com.example.beautystock.model.OnboardingPage

/**
 * Apresentação inicial da aplicação, mostrada antes do login.
 *
 * Três páginas que se deslizam para os lados, com os botões
 * "Entrar" e "Criar conta" sempre visíveis e os indicadores a
 * acompanhar a página atual.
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

    /** Círculos indicadores criados por baixo dos botões. */
    private val indicators = mutableListOf<View>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        aplicarMargensDoSistema()
        configurarPaginas()
        criarIndicadores()
        configurarEventos()
    }

    /**
     * A imagem sobe até por baixo da barra de estado, mas os botões
     * ficam sempre acima da barra de navegação do telemóvel.
     */
    private fun aplicarMargensDoSistema() {

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootOnboarding) { view, insets ->

            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            view.setPadding(0, 0, 0, barras.bottom)

            insets
        }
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

    /** Cria um círculo por página e marca o primeiro como ativo. */
    private fun criarIndicadores() {

        val tamanho = resources.getDimensionPixelSize(R.dimen.onboarding_dot)
        val espaco = resources.getDimensionPixelSize(R.dimen.onboarding_dot_space)

        pages.indices.forEach { indice ->

            val circulo = View(this)

            val parametros = LinearLayout.LayoutParams(tamanho, tamanho)

            parametros.marginStart = if (indice == 0) 0 else espaco

            circulo.layoutParams = parametros
            circulo.contentDescription = getString(
                R.string.onboarding_pagina,
                indice + 1,
                pages.size
            )

            binding.layoutIndicators.addView(circulo)
            indicators.add(circulo)
        }

        atualizarIndicadores(0)
    }

    private fun atualizarIndicadores(paginaAtual: Int) {

        indicators.forEachIndexed { indice, circulo ->

            circulo.setBackgroundResource(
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
    }

    private fun abrir(destino: Class<*>) {
        startActivity(Intent(this, destino))
    }
}
