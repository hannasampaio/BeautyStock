package com.example.beautystock.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.beautystock.model.UserModel

/**
 * Operações de acesso à tabela de utilizadores.
 */
@Dao
interface UserDao {

    @Insert
    suspend fun insertUser(user: UserModel)

    @Insert
    suspend fun insertUsers(users: List<UserModel>)

    /** Devolve o utilizador quando as credenciais estão corretas. */
    @Query(
        """
        SELECT * FROM users
        WHERE username = :username
        AND password = :password
        LIMIT 1
        """
    )
    suspend fun login(username: String, password: String): UserModel?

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
    @Query("UPDATE users SET password = :password WHERE id = :userId")
    suspend fun updatePassword(userId: Int, password: String)

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int
}
