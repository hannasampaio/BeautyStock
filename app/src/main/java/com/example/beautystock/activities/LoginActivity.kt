package com.example.beautystock.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.beautystock.R
import com.example.beautystock.database.AppDatabase
import com.example.beautystock.databinding.ActivityLoginBinding
import com.example.beautystock.model.UserModel
import com.example.beautystock.util.DemoData
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = AppDatabase.getDatabase(this)

        aplicarMargensDoSistema()
        prepararDadosIniciais()
        configurarEventos()
        configurarBotaoVoltar()
    }

    /**
     * Afasta o conteúdo da barra de estado e do recorte da câmara,
     * para que a seta de voltar não fique escondida.
     */
    private fun aplicarMargensDoSistema() {

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootLogin) { view, insets ->

            val zonas = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.displayCutout()
            )

            view.setPadding(zonas.left, zonas.top, zonas.right, zonas.bottom)

            insets
        }
    }

    /**
     * Liga a seta do canto superior esquerdo e o botão "voltar" do
     * telemóvel ao mesmo comportamento.
     */
    private fun configurarBotaoVoltar() {

        binding.btnBackToOnboarding.setOnClickListener {
            regressarAApresentacao()
        }

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    regressarAApresentacao()
                }
            }
        )
    }

    /**
     * Regressa ao carrossel de apresentação.
     *
     * Quando o login foi aberto por cima da apresentação, basta
     * fechar este ecrã: o carrossel reaparece na página em que
     * estava. Quando o login é o primeiro ecrã da aplicação — por
     * exemplo depois de terminar sessão — é preciso abrir a
     * apresentação e fechar o login, para não ficarem dois ecrãs
     * iguais empilhados.
     */
    private fun regressarAApresentacao() {

        if (isTaskRoot) {
            startActivity(Intent(this, OnboardingActivity::class.java))
        }

        finish()
    }

    /**
     * Cria os utilizadores de acesso e alguns produtos de exemplo
     * na primeira vez que a aplicação é aberta.
     */
    private fun prepararDadosIniciais() {

        lifecycleScope.launch {

            val userDao = database.userDao()

            if (userDao.countUsers() == 0) {

                userDao.insertUsers(
                    listOf(
                        UserModel(
                            username = "admin",
                            password = "password123",
                            displayName = "Administrador"
                        ),
                        UserModel(
                            username = "cesae",
                            password = "cesae",
                            displayName = "CESAE"
                        ),
                        UserModel(
                            username = "hanna",
                            password = "beauty123",
                            displayName = "Hanna"
                        )
                    )
                )
            }

            val productDao = database.productDao()

            if (productDao.countProducts() == 0) {
                productDao.insertProducts(DemoData.PRODUCTS)
            }
        }
    }

    private fun configurarEventos() {

        binding.btnForgotPassword.setOnClickListener {
            startActivity(
                Intent(this, RecoverPasswordActivity::class.java)
            )
        }

        binding.btnLogin.setOnClickListener {

            val username = binding.edtUsername.text
                ?.toString()
                ?.trim()
                .orEmpty()

            val password = binding.edtPassword.text
                ?.toString()
                ?.trim()
                .orEmpty()

            if (validarCampos(username, password)) {
                fazerLogin(username, password)
            }
        }
    }

    private fun validarCampos(
        username: String,
        password: String
    ): Boolean {

        binding.layoutUsername.error = null
        binding.layoutPassword.error = null

        if (username.isEmpty()) {
            binding.layoutUsername.error =
                getString(R.string.erro_utilizador_vazio)
            binding.edtUsername.requestFocus()
            return false
        }

        if (password.isEmpty()) {
            binding.layoutPassword.error =
                getString(R.string.erro_password_vazia)
            binding.edtPassword.requestFocus()
            return false
        }

        return true
    }

    private fun fazerLogin(
        username: String,
        password: String
    ) {

        lifecycleScope.launch {

            val user = database.userDao().login(
                username = username,
                password = password
            )

            if (user != null) {

                val intent = Intent(
                    this@LoginActivity,
                    MainActivity::class.java
                )

                intent.putExtra(
                    MainActivity.EXTRA_USER_DISPLAY_NAME,
                    user.displayName
                )

                // Só depois de a autenticação correr bem é que o
                // login e a apresentação saem da pilha, para o botão
                // "voltar" não regressar a nenhum dos dois.
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK

                startActivity(intent)
                finish()

            } else {

                Toast.makeText(
                    this@LoginActivity,
                    R.string.msg_credenciais_invalidas,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}