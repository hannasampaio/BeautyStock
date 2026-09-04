package com.example.beautystock.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.beautystock.R
import com.example.beautystock.database.AppDatabase
import com.example.beautystock.ui.AppMessage
import com.example.beautystock.ui.SystemBars
import com.example.beautystock.databinding.ActivityRecoverPasswordBinding
import kotlinx.coroutines.launch

/**
 * Redefinição da palavra-passe de um utilizador.
 *
 * A aplicação guarda os utilizadores localmente e não envia correio
 * eletrónico, por isso a recuperação é feita aqui mesmo: confirma-se
 * o nome de utilizador e define-se uma nova palavra-passe.
 */
class RecoverPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRecoverPasswordBinding
    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRecoverPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        SystemBars.apply(binding.rootRecover)

        database = AppDatabase.getDatabase(this)

        configurarEventos()
    }

    private fun configurarEventos() {

        binding.btnSavePassword.setOnClickListener { guardarNovaPassword() }

        binding.btnBackToLogin.setOnClickListener { finish() }
    }

    private fun guardarNovaPassword() {

        limparErros()

        val username = binding.edtUsername.text?.toString()?.trim().orEmpty()
        val nova = binding.edtNewPassword.text?.toString()?.trim().orEmpty()
        val confirmacao = binding.edtConfirmPassword.text
            ?.toString()
            ?.trim()
            .orEmpty()

        if (username.isEmpty()) {
            binding.layoutUsername.error = getString(R.string.erro_utilizador_vazio)
            binding.edtUsername.requestFocus()
            return
        }

        if (nova.length < MIN_PASSWORD) {
            binding.layoutNewPassword.error = getString(R.string.erro_password_curta)
            binding.edtNewPassword.requestFocus()
            return
        }

        if (nova != confirmacao) {
            binding.layoutConfirmPassword.error =
                getString(R.string.erro_passwords_diferentes)
            binding.edtConfirmPassword.requestFocus()
            return
        }

        procurarUtilizadorEGuardar(username, nova)
    }

    /**
     * Confirma que o utilizador existe antes de gravar. A verificação
     * é feita na base de dados para não expor a palavra-passe atual.
     */
    private fun procurarUtilizadorEGuardar(username: String, nova: String) {

        lifecycleScope.launch {

            val userDao = database.userDao()
            val utilizador = userDao.findByUsername(username)

            if (utilizador == null) {
                binding.layoutUsername.error =
                    getString(R.string.erro_utilizador_inexistente)
                binding.edtUsername.requestFocus()
                return@launch
            }

            if (utilizador.password == nova) {
                binding.layoutNewPassword.error =
                    getString(R.string.erro_password_igual)
                binding.edtNewPassword.requestFocus()
                return@launch
            }

            userDao.updatePassword(utilizador.id, nova)

            // O ecrã fecha a seguir: a mensagem aparece já no login.
            AppMessage.guardarPendente(
                tipo = AppMessage.Tipo.SUCESSO,
                titulo = getString(R.string.msg_password_alterada_titulo),
                detalhe = getString(R.string.msg_password_alterada)
            )

            // Regressa ao login para a nova palavra-passe ser usada já.
            finish()
        }
    }

    private fun limparErros() {
        binding.layoutUsername.error = null
        binding.layoutNewPassword.error = null
        binding.layoutConfirmPassword.error = null
    }

    companion object {
        /** Comprimento mínimo aceite para uma palavra-passe. */
        private const val MIN_PASSWORD = 4
    }
}
