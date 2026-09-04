package com.example.beautystock.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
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

        prepararDadosIniciais()
        configurarEventos()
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