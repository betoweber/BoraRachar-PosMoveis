package br.edu.uftpr.racha_conta.model.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import br.edu.uftpr.racha_conta.model.entity.Despesa
import kotlinx.coroutines.flow.Flow

@Dao
interface DespesaDao {
    @Insert
    suspend fun inserir(despesa: Despesa)

    @Query("SELECT * FROM despesas ORDER BY id DESC")
    fun listarTodas(): Flow<List<Despesa>>

    @Delete
    suspend fun remover(despesa: Despesa)

    @Query("DELETE FROM despesas")
    suspend fun limparTodas()
}