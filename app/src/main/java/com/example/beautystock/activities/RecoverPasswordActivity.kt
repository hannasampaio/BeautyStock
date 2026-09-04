package com.example.beautystock.activities

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.beautystock.R
import com.example.beautystock.database.AppDatabase
import com.example.beautystock.model.UserModel
import com.example.beautystock.ui.AppMessage
import com.example.beautystock.ui.SystemBars
import com.example.beautystock.util.Security
import com.example.beautystock.util.SecurityQuestions
import com.example.beautystock.databinding.ActivityRecoverPasswordBinding
import kotlinx.coroutines.launch

/**
 * Redefinição da palavra-passe de um utilizador.
 *
 * A aplicação guarda os utilizadores localmente e não envia correio
 * eletrónico, por isso a recuperação é feita aqui mesmo. Para não
 * bastar saber o nome de utilizador, é feita em dois passos:
 *
 *  1. identifica-se a conta;
 *  2. responde-se à pergunta de segurança escolhida no registo.
 *
 * A resposta errada três vezes cancela a recuperação, para não se
 * poder adivinhar à força. Nem a palavra-passe nem a resposta são
 * lidas da base de dados: comparam-se resumos.
 */
class RecoverPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRecoverPasswordBinding
    private lateinit var database: AppDatabase

    /** Conta identificada no primeiro passo. */
    private var conta: UserModel? = null

    /** Tentativas de resposta já falhadas. */
    private var tentativas = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRecoverPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        SystemBars.apply(binding.rootRecover)

        database = AppDatabase.getDatabase(this)

        configurarEventos()
    }

    private fun configurarEventos() {

        binding.btnContinue.setOnClickListener { identificarConta() }

        binding.btnSavePassword.setOnClickListener { guardarNovaPassword() }

        binding.btnBackToLogin.setOnClickListener { finish() }
    }

    // ---------- Primeiro passo: identificar a conta ----------

    private fun identificarConta() {

        limparErros()

        val username = binding.edtUsername.text?.toString()?.trim().orEmpty()

        if (username.isEmpty()) {
            binding.layoutUsername.error = getString(R.string.erro_utilizador_vazio)
            binding.edtUsername.requestFocus()
            return
        }

        lifecycleScope.launch {

            val encontrada = database.userDao().findByUsername(username)

            if (encontrada == null) {
                binding.layoutUsername.error =
                    getString(R.string.erro_utilizador_inexistente)
                binding.edtUsername.requestFocus()
                return@launch
            }

            conta = encontrada
            tentativas = 0

            binding.txtQuestion.setText(
                SecurityQuestions.textoDe(encontrada.securityQuestion)
            )

            binding.blocoSeguranca.visibility = View.VISIBLE
            binding.edtAnswer.requestFocus()
        }
    }

    // ---------- Segundo passo: confirmar e gravar ----------

    private fun guardarNovaPassword() {

        limparErros()

        val utilizador = conta ?: return

        val resposta = binding.edtAnswer.text?.toString()?.trim().orEmpty()
        val nova = binding.edtNewPassword.text?.toString()?.trim().orEmpty()
        val confirmacao = binding.edtConfirmPassword.text
            ?.toString()
            ?.trim()
            .orEmpty()

        if (resposta.isEmpty()) {
            binding.layoutAnswer.error = getString(R.string.erro_resposta_vazia)
            binding.edtAnswer.requestFocus()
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

        val respostaCerta = Security.confere(
            texto = Security.normalizar(resposta),
            sal = utilizador.salt,
            resumoGuardado = utilizador.answerHash
        )

        if (!respostaCerta) {
            registarTentativaFalhada()
            return
        }

        if (Security.confere(nova, utilizador.salt, utilizador.passwordHash)) {
            binding.layoutNewPassword.error =
                getString(R.string.erro_password_igual)
            binding.edtNewPassword.requestFocus()
            return
        }

        gravar(utilizador, nova)
    }

    /**
     * Conta uma resposta errada e, ao fim de [MAX_TENTATIVAS],
     * cancela a recuperação e volta ao login.
     */
    private fun registarTentativaFalhada() {

        tentativas++

        if (tentativas >= MAX_TENTATIVAS) {

            AppMessage.guardarPendente(
                tipo = AppMessage.Tipo.ERRO,
                titulo = getString(R.string.msg_conta_bloqueada_titulo),
                detalhe = getString(R.string.msg_conta_bloqueada)
            )

            finish()
            return
        }

        binding.layoutAnswer.error = getString(R.string.erro_resposta_errada)
        binding.edtAnswer.requestFocus()
    }

    private fun gravar(utilizador: UserModel, nova: String) {

        lifecycleScope.launch {

            database.userDao().updatePassword(
                userId = utilizador.id,
                passwordHash = Security.resumir(nova, utilizador.salt)
            )

            // O ecrã fecha a seguir: a mensagem aparece já no login.
            AppMessage.guardarPendente(
                tipo = AppMessage.Tipo.SUCESSO,
                titulo = getString(R.string.msg_password_alterada_titulo),
                detalhe = getString(R.string.msg_password_alterada)
            )

            finish()
        }
    }

    private fun limparErros() {
        binding.layoutUsername.error = null
        binding.layoutAnswer.error = null
        binding.layoutNewPassword.error = null
        binding.layoutConfirmPassword.error = null
    }

    companion object {
        /** Comprimento mínimo aceite para uma palavra-passe. */
        private const val MIN_PASSWORD = 4

        /** Respostas erradas antes de a recuperação ser cancelada. */
        private const val MAX_TENTATIVAS = 3
    }
}
