package com.example.beautystock.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.beautystock.dao.ProductDao
import com.example.beautystock.dao.UserDao
import com.example.beautystock.model.ProductModel
import com.example.beautystock.model.UserModel

@Database(
    entities = [UserModel::class, ProductModel::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao

    abstract fun productDao(): ProductDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "beautystock_database"
                ).build()

                INSTANCE = instance

                instance
            }
        }
    }
}