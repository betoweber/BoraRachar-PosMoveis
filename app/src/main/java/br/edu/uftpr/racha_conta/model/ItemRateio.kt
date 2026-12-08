package br.edu.uftpr.racha_conta.model

import br.edu.uftpr.racha_conta.model.entity.PessoasRateio

data class ItemRateio(
    val pessoa: PessoasRateio,
    val valorCompartilhado: Double,
    val valorIndividual: Double,
    val total: Double = valorCompartilhado + valorIndividual
)
