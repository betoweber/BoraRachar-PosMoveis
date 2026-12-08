package br.edu.uftpr.racha_conta.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.edu.uftpr.racha_conta.model.AppDatabase
import br.edu.uftpr.racha_conta.model.ItemRateio
import br.edu.uftpr.racha_conta.model.entity.Despesa
import br.edu.uftpr.racha_conta.model.entity.PessoaHistorico
import br.edu.uftpr.racha_conta.model.entity.PessoasRateio
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RachaContaViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val pessoaDao = db.pessoaDao()
    private val despesaDao = db.despesaDao()

    val historicoPessoas: StateFlow<List<PessoaHistorico>> = pessoaDao.listarHistorico()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val pessoaRateio: StateFlow<List<PessoasRateio>> = pessoaDao.listarPessoaRateio()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val despesas: StateFlow<List<Despesa>> = despesaDao.listarTodas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val rateio: StateFlow<List<ItemRateio>> =
        combine(pessoaRateio, despesas) { pessoas, listaDespesas ->
            if (pessoas.isEmpty()) return@combine emptyList()

            val totalCompatilhado = listaDespesas.filter { it.compartilhada }.sumOf { it.valor }
            val cotaCompartilhada = totalCompatilhado / pessoas.size

            pessoas.map { pessoa ->
                val individual =
                    listaDespesas.filter { !it.compartilhada && it.pagadorId == pessoa.id }
                        .sumOf { it.valor }

                ItemRateio(
                    pessoa = pessoa,
                    valorCompartilhado = cotaCompartilhada,
                    valorIndividual = individual
                )
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun cadastrarPessoa(nome: String) {
        viewModelScope.launch {
            pessoaDao.cadastrarPessoa(nome)
        }
    }

    fun removerPessoa(pessoa: PessoasRateio) {
        viewModelScope.launch {
            pessoaDao.removerDoRateio(pessoa)
        }
    }

    fun limparPessoasRateio() {
        viewModelScope.launch {
            pessoaDao.limparRateio()
        }
    }

    fun adicionarDespesa(valor: Double, compartilhada: Boolean, pagadorId: Int?) {
        viewModelScope.launch {
            despesaDao.inserir(
                Despesa(
                    valor = valor,
                    compartilhada = compartilhada,
                    pagadorId = if (compartilhada) null else pagadorId
                )
            )
        }
    }

    fun removerDespesa(despesa: Despesa) {
        viewModelScope.launch {
            despesaDao.remover(despesa)
        }
    }

    fun novoRateio() {
        viewModelScope.launch {
            despesaDao.limparTodas()
            pessoaDao.limparRateio()
        }
    }
}