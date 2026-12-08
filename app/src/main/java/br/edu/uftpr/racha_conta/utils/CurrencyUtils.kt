package br.edu.uftpr.racha_conta.utils

import java.text.NumberFormat
import java.util.Locale

fun Double.toBrl(): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"))
    return formatter.format(this)
}

fun converterBrl(texto: String): String {
    val digitos = texto.filter { it.isDigit() }.trimStart('0').take(9)
    val cents = digitos.toLongOrNull() ?: 0L
    val reais = cents / 100
    val centavos = cents % 100
    val reaisFormatado = reais.toString().reversed().chunked(3).joinToString(".").reversed()
    return "$reaisFormatado,${centavos.toString().padStart(2, '0')}"
}
