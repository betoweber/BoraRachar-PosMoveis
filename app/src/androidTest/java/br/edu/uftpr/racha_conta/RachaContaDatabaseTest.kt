package br.edu.uftpr.racha_conta

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import br.edu.uftpr.racha_conta.model.AppDatabase
import br.edu.uftpr.racha_conta.model.dao.DespesaDao
import br.edu.uftpr.racha_conta.model.dao.PessoaDao
import br.edu.uftpr.racha_conta.model.entity.Despesa
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RachaContaDatabaseTest {

    private lateinit var db: AppDatabase
    private lateinit var pessoaDao: PessoaDao
    private lateinit var despesaDao: DespesaDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        pessoaDao = db.pessoaDao()
        despesaDao = db.despesaDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun cadastrarPessoa_persisteEmHistoricoERateioComTrim() = runBlocking {
        pessoaDao.cadastrarPessoa("  José Pereira  ")

        val historico = pessoaDao.listarHistorico().first()
        val rateio = pessoaDao.listarPessoaRateio().first()

        assertEquals(listOf("José Pereira"), historico.map { it.nome })
        assertEquals(listOf("José Pereira"), rateio.map { it.nome })
    }

    @Test
    fun cadastrarPessoa_ignoraNomeEmBrancoEDuplicado() = runBlocking {
        pessoaDao.cadastrarPessoa("   ")
        pessoaDao.cadastrarPessoa("Ana")
        pessoaDao.cadastrarPessoa("Ana")

        val historico = pessoaDao.listarHistorico().first()
        val rateio = pessoaDao.listarPessoaRateio().first()

        assertEquals(1, historico.size)
        assertEquals(1, rateio.size)
        assertEquals("Ana", rateio.first().nome)
    }

    @Test
    fun removerPessoaDoRateio_mantemHistoricoEApagaDespesaIndividualEmCascade() = runBlocking {
        pessoaDao.cadastrarPessoa("José Pereira")
        pessoaDao.cadastrarPessoa("Ana")

        val jose = pessoaDao.listarPessoaRateio().first().first { it.nome == "José Pereira" }

        despesaDao.inserir(Despesa(valor = 45.0, compartilhada = true, pagadorId = null))
        despesaDao.inserir(Despesa(valor = 10.0, compartilhada = false, pagadorId = jose.id))

        pessoaDao.removerDoRateio(jose)

        val historico = pessoaDao.listarHistorico().first().map { it.nome }
        val rateio = pessoaDao.listarPessoaRateio().first().map { it.nome }
        val despesasRestantes = despesaDao.listarTodas().first()

        assertTrue("Histórico deve manter José Pereira", "José Pereira" in historico)
        assertEquals(listOf("Ana"), rateio)
        assertEquals(1, despesasRestantes.size)
        assertTrue(despesasRestantes.first().compartilhada)
        assertEquals(45.0, despesasRestantes.first().valor, 0.001)
    }

    @Test
    fun limparRateioEDespesas_zeraContaAtualEMantemHistorico() = runBlocking {
        pessoaDao.cadastrarPessoa("Ana")
        pessoaDao.cadastrarPessoa("Bruno")
        despesaDao.inserir(Despesa(valor = 60.0, compartilhada = true, pagadorId = null))

        despesaDao.limparTodas()
        pessoaDao.limparRateio()

        assertTrue(despesaDao.listarTodas().first().isEmpty())
        assertTrue(pessoaDao.listarPessoaRateio().first().isEmpty())
        assertEquals(listOf("Ana", "Bruno"), pessoaDao.listarHistorico().first().map { it.nome })
    }

    @Test
    fun listarDespesas_retornaEmOrdemDecrescenteDeInsercaoERemoveEspecifica() = runBlocking {
        despesaDao.inserir(Despesa(valor = 45.0, compartilhada = true, pagadorId = null))
        despesaDao.inserir(Despesa(valor = 15.0, compartilhada = true, pagadorId = null))

        val lista = despesaDao.listarTodas().first()
        assertEquals(listOf(15.0, 45.0), lista.map { it.valor })

        despesaDao.remover(lista.first())
        val aposRemocao = despesaDao.listarTodas().first()
        assertEquals(listOf(45.0), aposRemocao.map { it.valor })
    }
}
