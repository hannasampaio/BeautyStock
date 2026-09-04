package com.example.beautystock.activities

import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.beautystock.R
import com.example.beautystock.databinding.ActivitySplashBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Ecrã de apresentação mostrado no arranque da aplicação.
 *
 * Apresenta a identidade da BeautyStock durante alguns instantes
 * e encaminha depois o utilizador para o ecrã de login.
 */
class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        animarEntrada()
        avancarParaApresentacao()
    }

    /** Pequena animação de entrada do logótipo e dos textos. */
    private fun animarEntrada() {

        val animacao = AnimationUtils.loadAnimation(this, R.anim.splash_fade_in)

        binding.imgSplashLogo.startAnimation(animacao)
        binding.txtSplashTitle.startAnimation(animacao)
        binding.txtSplashSubtitle.startAnimation(animacao)
    }

    /** Aguarda o tempo definido e abre a apresentação inicial. */
    private fun avancarParaApresentacao() {

        lifecycleScope.launch {

            delay(DURACAO_MS)

            startActivity(Intent(this@SplashActivity, OnboardingActivity::class.java))

            // Impede o regresso ao splash através do botão "voltar".
            finish()
        }
    }

    companion object {
        private const val DURACAO_MS = 2000L
    }
}
