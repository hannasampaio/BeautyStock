package com.example.beautystock.activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.beautystock.R
import com.example.beautystock.database.AppDatabase
import com.example.beautystock.ui.AppMessage
import com.example.beautystock.ui.SystemBars
import com.example.beautystock.databinding.ActivityLoginBinding
import com.example.beautystock.model.UserModel
import com.example.beautystock.util.Security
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

        SystemBars.apply(binding.rootLogin)
        prepararDadosIniciais()
        configurarEventos()
        configurarBotaoVoltar()
    }

    override fun onResume() {
        super.onResume()

        // Mensagem que tenha ficado do ecrã anterior, por exemplo a
        // confirmação de que a palavra-passe foi alterada.
        AppMessage.mostrarPendente(this)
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
                        contaDemonstracao("admin", "password123", "Administrador"),
                        contaDemonstracao("cesae", "cesae", "CESAE"),
                        contaDemonstracao("hanna", "beauty123", "Hanna")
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

    /**
     * Conta de demonstração criada na primeira abertura.
     *
     * A pergunta de segurança é a primeira da lista e a resposta é
     * sempre "beauty", para se poder experimentar a recuperação.
     */
    private fun contaDemonstracao(
        username: String,
        password: String,
        displayName: String
    ): UserModel {

        val sal = Security.gerarSal()

        return UserModel(
            username = username,
            displayName = displayName,
            salt = sal,
            passwordHash = Security.resumir(password, sal),
            securityQuestion = 0,
            answerHash = Security.resumir(
                Security.normalizar(RESPOSTA_DEMONSTRACAO),
                sal
            )
        )
    }

    private fun fazerLogin(
        username: String,
        password: String
    ) {

        lifecycleScope.launch {

            // A palavra-passe não é procurada na base de dados: o
            // que está gravado é um resumo, por isso compara-se o
            // resumo do que foi escrito com o que está guardado.
            val conta = database.userDao().findByUsername(username)

            val user = conta?.takeIf {
                Security.confere(password, it.salt, it.passwordHash)
            }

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

                AppMessage.erro(
                    activity = this@LoginActivity,
                    titulo = getString(R.string.msg_credenciais_invalidas),
                    detalhe = getString(R.string.msg_credenciais_invalidas_ajuda)
                )
            }
        }
    }

    companion object {
        /** Resposta de segurança das contas de demonstração. */
        private const val RESPOSTA_DEMONSTRACAO = "beauty"
    }
}
