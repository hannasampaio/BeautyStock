package com.example.beautystock.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.beautystock.R
import com.example.beautystock.database.AppDatabase
import com.example.beautystock.ui.SystemBars
import com.example.beautystock.databinding.ActivityRegisterBinding
import com.example.beautystock.model.UserModel
import com.example.beautystock.util.Security
import com.example.beautystock.util.SecurityQuestions
import kotlinx.coroutines.launch

/**
 * Criação de uma conta nova.
 *
 * O utilizador fica guardado na base de dados local, ao lado das
 * contas de demonstração, e pode entrar logo a seguir.
 */
class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        SystemBars.apply(binding.rootRegister)

        database = AppDatabase.getDatabase(this)

        configurarEventos()
        configurarPerguntas()
    }

    private fun configurarEventos() {

        binding.btnCreateAccount.setOnClickListener { criarConta() }

        binding.btnBackToLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    /** Índice da pergunta escolhida; -1 enquanto não escolher. */
    private var perguntaEscolhida = -1

    /** Enche a lista de perguntas de segurança. */
    private fun configurarPerguntas() {

        val textos = SecurityQuestions.PERGUNTAS.map { getString(it) }

        binding.edtQuestion.setSimpleItems(textos.toTypedArray())

        binding.edtQuestion.setOnItemClickListener { _, _, posicao, _ ->
            perguntaEscolhida = posicao
            binding.layoutQuestion.error = null
        }
    }

    private fun criarConta() {

        limparErros()

        val displayName = binding.edtDisplayName.text?.toString()?.trim().orEmpty()
        val username = binding.edtUsername.text?.toString()?.trim().orEmpty()
        val password = binding.edtPassword.text?.toString()?.trim().orEmpty()
        val confirmacao = binding.edtConfirmPassword.text
            ?.toString()
            ?.trim()
            .orEmpty()

        val resposta = binding.edtAnswer.text?.toString()?.trim().orEmpty()

        if (displayName.isEmpty()) {
            binding.layoutDisplayName.error =
                getString(R.string.erro_nome_apresentacao)
            binding.edtDisplayName.requestFocus()
            return
        }

        if (username.length < MIN_USERNAME) {
            binding.layoutUsername.error =
                getString(R.string.erro_utilizador_curto)
            binding.edtUsername.requestFocus()
            return
        }

        if (password.length < MIN_PASSWORD) {
            binding.layoutPassword.error =
                getString(R.string.erro_password_curta)
            binding.edtPassword.requestFocus()
            return
        }

        if (password != confirmacao) {
            binding.layoutConfirmPassword.error =
                getString(R.string.erro_passwords_diferentes)
            binding.edtConfirmPassword.requestFocus()
            return
        }

        if (perguntaEscolhida < 0) {
            binding.layoutQuestion.error =
                getString(R.string.erro_pergunta_por_escolher)
            return
        }

        if (resposta.isEmpty()) {
            binding.layoutAnswer.error = getString(R.string.erro_resposta_vazia)
            binding.edtAnswer.requestFocus()
            return
        }

        if (resposta.length < MIN_RESPOSTA) {
            binding.layoutAnswer.error = getString(R.string.erro_resposta_curta)
            binding.edtAnswer.requestFocus()
            return
        }

        guardarConta(displayName, username, password, resposta)
    }

    /** Confirma que o nome de utilizador está livre antes de gravar. */
    private fun guardarConta(
        displayName: String,
        username: String,
        password: String,
        resposta: String
    ) {

        lifecycleScope.launch {

            val userDao = database.userDao()

            if (userDao.findByUsername(username) != null) {
                binding.layoutUsername.error =
                    getString(R.string.erro_utilizador_ocupado)
                binding.edtUsername.requestFocus()
                return@launch
            }

            // Nada é gravado em texto simples: só o resumo da
            // palavra-passe e da resposta, com o sal desta conta.
            val sal = Security.gerarSal()

            userDao.insertUser(
                UserModel(
                    username = username,
                    displayName = displayName,
                    salt = sal,
                    passwordHash = Security.resumir(password, sal),
                    securityQuestion = perguntaEscolhida,
                    answerHash = Security.resumir(
                        Security.normalizar(resposta),
                        sal
                    )
                )
            )

            // Entra diretamente com a conta acabada de criar. A
            // mensagem de sucesso é dada já no ecrã inicial, para
            // poder ficar por cima da barra de navegação.
            val intent = Intent(this@RegisterActivity, MainActivity::class.java)

            intent.putExtra(MainActivity.EXTRA_USER_DISPLAY_NAME, displayName)
            intent.putExtra(MainActivity.EXTRA_CONTA_CRIADA, true)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)
            finish()
        }
    }

    private fun limparErros() {
        binding.layoutDisplayName.error = null
        binding.layoutUsername.error = null
        binding.layoutPassword.error = null
        binding.layoutConfirmPassword.error = null
        binding.layoutQuestion.error = null
        binding.layoutAnswer.error = null
    }

    companion object {
        private const val MIN_USERNAME = 3
        /** Comprimento mínimo aceite para a resposta de segurança. */
        private const val MIN_RESPOSTA = 2

        private const val MIN_PASSWORD = 4
    }
}
