package com.example.beautystock.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.beautystock.model.UserModel

@Dao
interface UserDao {

    @Insert
    suspend fun insertUser(user: UserModel)

    @Insert
    suspend fun insertUsers(users: List<UserModel>)

    @Query(
        """
        SELECT * FROM users
        WHERE username = :username
        AND password = :password
        LIMIT 1
        """
    )
    suspend fun login(
        username: String,
        password: String
    ): UserModel?

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int
}