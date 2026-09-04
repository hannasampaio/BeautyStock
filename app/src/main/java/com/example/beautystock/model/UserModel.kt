package com.example.beautystock.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Conta de utilizador.
 *
 * A palavra-passe e a resposta de segurança nunca são guardadas em
 * texto simples: fica apenas o resumo de cada uma, calculado com o
 * sal desta conta.
 */
@Entity(tableName = "users")
data class UserModel(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val username: String,

    val displayName: String,

    /** Sal aleatório desta conta. */
    val salt: String,

    /** Resumo da palavra-passe. */
    val passwordHash: String,

    /** Índice da pergunta de segurança escolhida no registo. */
    val securityQuestion: Int,

    /** Resumo da resposta de segurança, já normalizada. */
    val answerHash: String
)
