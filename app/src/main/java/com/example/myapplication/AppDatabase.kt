package com.example.myapplication

import android.content.Context
import androidx.room.Database
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// --- DEFINIÇÕES DO CRUD DE CARTÃO ---
@Entity(tableName = "tabela_de_cartoes")
data class Cartao(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nome: String,
    val ultimosDigitos: String,
    val bandeira: String,
    val corHex: String
)

@Dao
interface CartaoDao {
    @Insert suspend fun inserirCartao(cartao: Cartao)
    @Update suspend fun atualizarCartao(cartao: Cartao)
    @Delete suspend fun deletarCartao(cartao: Cartao)
    @Query("SELECT * FROM tabela_de_cartoes ORDER BY id DESC")
    fun buscarTodosOsCartoes(): Flow<List<Cartao>>
}

// --- DEFINIÇÕES DO CRUD DE TRANSAÇÃO ---
@Entity(tableName = "tabela_de_transacoes")
data class Transacao(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titulo: String,
    val descricao: String,
    val quantia: String,
    val date: String,
    val isDebito: Boolean
)

@Dao
interface TransacaoDao {
    @Insert suspend fun inserirTransacao(transacao: Transacao)
    @Query("SELECT * FROM tabela_de_transacoes ORDER BY id DESC")
    fun buscarTodasAsTransacoes(): Flow<List<Transacao>>
}


// --- CÉREBRO DO BANCO DE DADOS ---
@Database(entities = [Cartao::class, Transacao::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cartaoDao(): CartaoDao
    abstract fun transacaoDao(): TransacaoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "meu_app_banco")
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}