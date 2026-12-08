package br.edu.uftpr.racha_conta.model

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import br.edu.uftpr.racha_conta.model.dao.DespesaDao
import br.edu.uftpr.racha_conta.model.dao.PessoaDao
import br.edu.uftpr.racha_conta.model.entity.Despesa
import br.edu.uftpr.racha_conta.model.entity.PessoaHistorico
import br.edu.uftpr.racha_conta.model.entity.PessoasRateio

@Database(
    entities = [PessoaHistorico::class, PessoasRateio::class, Despesa::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun pessoaDao(): PessoaDao
    abstract fun despesaDao(): DespesaDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext, AppDatabase::class.java, "racha_conta.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}