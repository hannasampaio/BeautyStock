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
    }

    private fun configurarEventos() {

        binding.btnCreateAccount.setOnClickListener { criarConta() }

        binding.btnBackToLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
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

        guardarConta(displayName, username, password)
    }

    /** Confirma que o nome de utilizador está livre antes de gravar. */
    private fun guardarConta(
        displayName: String,
        username: String,
        password: String
    ) {

        lifecycleScope.launch {

            val userDao = database.userDao()

            if (userDao.findByUsername(username) != null) {
                binding.layoutUsername.error =
                    getString(R.string.erro_utilizador_ocupado)
                binding.edtUsername.requestFocus()
                return@launch
            }

            userDao.insertUser(
                UserModel(
                    username = username,
                    password = password,
                    displayName = displayName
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
    }

    companion object {
        private const val MIN_USERNAME = 3
        private const val MIN_PASSWORD = 4
    }
}
