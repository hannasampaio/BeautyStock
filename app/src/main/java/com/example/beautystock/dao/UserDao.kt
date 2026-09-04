package com.example.beautystock.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.beautystock.model.UserModel

/**
 * Operações de acesso à tabela de utilizadores.
 *
 * Não existe consulta que receba a palavra-passe: como o que está
 * gravado é um resumo, a verificação é feita em código, comparando
 * resumos.
 */
@Dao
interface UserDao {

    @Insert
    suspend fun insertUser(user: UserModel)

    @Insert
    suspend fun insertUsers(users: List<UserModel>)

    /** Procura um utilizador pelo nome, ignorando maiúsculas. */
    @Query(
        """
        SELECT * FROM users
        WHERE username = :username COLLATE NOCASE
        LIMIT 1
        """
    )
    suspend fun findByUsername(username: String): UserModel?

    /** Define uma nova palavra-passe para o utilizador indicado. */
    @Query("UPDATE users SET passwordHash = :passwordHash WHERE id = :userId")
    suspend fun updatePassword(userId: Int, passwordHash: String)

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int
}
