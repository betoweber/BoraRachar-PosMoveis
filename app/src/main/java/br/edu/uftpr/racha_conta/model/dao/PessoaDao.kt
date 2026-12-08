package br.edu.uftpr.racha_conta.model.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import br.edu.uftpr.racha_conta.model.entity.PessoaHistorico
import br.edu.uftpr.racha_conta.model.entity.PessoasRateio
import kotlinx.coroutines.flow.Flow

@Dao
interface PessoaDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun inserirHistorico(pessoa: PessoaHistorico)

    @Query("SELECT * FROM todasAsPessoas ORDER BY nome ASC")
    fun listarHistorico(): Flow<List<PessoaHistorico>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun inserirNoRateio(pessoa: PessoasRateio)

    @Query("SELECT * FROM pessoaParaRatear ORDER BY nome ASC")
    fun listarPessoaRateio(): Flow<List<PessoasRateio>>

    @Delete
    suspend fun removerDoRateio(pessoa: PessoasRateio)

    @Query("DELETE FROM pessoaParaRatear")
    suspend fun limparRateio()

    @Transaction
    suspend fun cadastrarPessoa(nome: String) {
        val nomeLimpo = nome.trim()
        if (nomeLimpo.isNotEmpty()) {
            inserirHistorico(PessoaHistorico(nome = nomeLimpo))
            inserirNoRateio(PessoasRateio(nome = nomeLimpo))
        }
    }
}