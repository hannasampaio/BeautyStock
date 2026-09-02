package com.example.beautystock.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.beautystock.dao.ProductDao
import com.example.beautystock.dao.UserDao
import com.example.beautystock.model.ProductModel
import com.example.beautystock.model.UserModel

/**
 * Base de dados local (SQLite através do Room).
 *
 * Usa o padrão singleton para que exista apenas uma instância
 * partilhada por toda a aplicação.
 */
@Database(
    entities = [UserModel::class, ProductModel::class],
    version = 2,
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
                )
                    // Ao mudar a versão da base de dados os dados de teste
                    // anteriores são recriados de raiz.
                    .fallbackToDestructiveMigration(true)
                    .build()

                INSTANCE = instance

                instance
            }
        }
    }
}
