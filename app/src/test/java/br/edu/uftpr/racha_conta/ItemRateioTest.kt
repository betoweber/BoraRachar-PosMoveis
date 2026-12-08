package br.edu.uftpr.racha_conta

import br.edu.uftpr.racha_conta.model.ItemRateio
import br.edu.uftpr.racha_conta.model.entity.PessoasRateio
import org.junit.Assert.assertEquals
import org.junit.Test

class ItemRateioTest {

    @Test
    fun total_somaCompartilhadoEIndividualPorPadrao() {
        val pessoa = PessoasRateio(id = 1, nome = "José Pereira")
        val item = ItemRateio(
            pessoa = pessoa,
            valorCompartilhado = 20.0,
            valorIndividual = 10.0
        )

        assertEquals(30.0, item.total, 0.001)
    }

    @Test
    fun total_quandoApenasCompartilhado_igualAoCompartilhado() {
        val pessoa = PessoasRateio(id = 2, nome = "Ana")
        val item = ItemRateio(
            pessoa = pessoa,
            valorCompartilhado = 20.0,
            valorIndividual = 0.0
        )

        assertEquals(20.0, item.total, 0.001)
    }

    @Test
    fun total_quandoApenasIndividual_igualAoIndividual() {
        val pessoa = PessoasRateio(id = 3, nome = "Bruno")
        val item = ItemRateio(
            pessoa = pessoa,
            valorCompartilhado = 0.0,
            valorIndividual = 17.75
        )

        assertEquals(17.75, item.total, 0.001)
    }
}
