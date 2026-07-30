package com.example.beautystock.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserModel(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val username: String,

    val password: String,

    val displayName: String
)