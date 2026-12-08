package br.edu.uftpr.racha_conta

import br.edu.uftpr.racha_conta.utils.converterBrl
import br.edu.uftpr.racha_conta.utils.toBrl
import org.junit.Assert.assertEquals
import org.junit.Test

class CurrencyUtilsTest {

    private fun String.normalizarEspacos(): String = replace('\u00A0', ' ')

    @Test
    fun converterBrl_textoVazioOuZeros_retornaZeroFormatado() {
        assertEquals("0,00", converterBrl(""))
        assertEquals("0,00", converterBrl("0"))
        assertEquals("0,00", converterBrl("0000"))
        assertEquals("0,00", converterBrl("abc!@#"))
    }

    @Test
    fun converterBrl_centavosEReais_formataCorretamente() {
        assertEquals("0,05", converterBrl("5"))
        assertEquals("0,50", converterBrl("50"))
        assertEquals("1,00", converterBrl("100"))
        assertEquals("45,00", converterBrl("4500"))
        assertEquals("123,45", converterBrl("12345"))
    }

    @Test
    fun converterBrl_milharesEMilhoes_adicionaSeparadorDeMilhar() {
        assertEquals("1.000,00", converterBrl("100000"))
        assertEquals("12.345,67", converterBrl("1234567"))
        assertEquals("1.234.567,89", converterBrl("123456789"))
    }

    @Test
    fun converterBrl_ignoraCaracteresNaoNumericosELimitaNoveDigitos() {
        assertEquals("15,90", converterBrl("R$ 15,90abc"))
        assertEquals("1.234.567,89", converterBrl("123456789999"))
    }

    @Test
    fun toBrl_formataValoresEmReais() {
        assertEquals("R$ 0,00", 0.0.toBrl().normalizarEspacos())
        assertEquals("R$ 10,00", 10.0.toBrl().normalizarEspacos())
        assertEquals("R$ 45,50", 45.5.toBrl().normalizarEspacos())
        assertEquals("R$ 1.234,56", 1234.56.toBrl().normalizarEspacos())
    }
}
