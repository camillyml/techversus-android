package br.ufu.techversus.ui.components

import br.ufu.techversus.model.Criterion
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

/** Formatação numérica no padrão brasileiro (vírgula decimal, ponto de milhar). */
object Formatters {
    private val ptBr: Locale = Locale.forLanguageTag("pt-BR")

    /** Número com até [decimals] casas (sem zeros desnecessários): 15000 → "15.000", 2.4 → "2,4". */
    fun number(value: Double, decimals: Int = 0): String {
        val f = NumberFormat.getNumberInstance(ptBr)
        f.minimumFractionDigits = 0
        f.maximumFractionDigits = decimals.coerceAtLeast(0)
        f.isGroupingUsed = true
        return f.format(value)
    }

    /** Número com casas fixas: 0.6177 → "0,62". */
    fun fixed(value: Double, decimals: Int = 2): String {
        val f = NumberFormat.getNumberInstance(ptBr)
        f.minimumFractionDigits = decimals
        f.maximumFractionDigits = decimals
        f.isGroupingUsed = true
        return f.format(value)
    }

    /** Peso como porcentagem inteira: 0.354 → "35%". */
    fun percent(weight: Double): String = "${(weight * 100).roundToInt()}%"

    /** Valor de um produto em um critério: "R$ 15.000", "2,4 kg", "9/10". */
    fun criterionValue(criterion: Criterion, value: Double?): String =
        if (value == null) "—" else "${criterion.prefix}${number(value, criterion.decimals)}${criterion.suffix}"

    /** Valor para o campo de digitação (sem prefixo/sufixo). */
    fun inputValue(criterion: Criterion, value: Double?): String =
        if (value == null) "" else number(value, criterion.decimals)

    /**
     * Interpreta o texto digitado. Aceita "15.000", "15000", "2,4" e "2.4".
     * Para critérios sem casas decimais, pontos e vírgulas são tratados como separador de milhar.
     */
    fun parseInput(text: String, decimals: Int): Double? {
        val cleaned = text.trim().replace(" ", "")
        if (cleaned.isEmpty()) return null
        if (decimals <= 0) {
            val digits = cleaned.filter { it.isDigit() }
            return digits.takeIf { it.isNotEmpty() }?.toDoubleOrNull()
        }
        // Com casas decimais: vírgula é decimal; se só houver ponto, ele também vale como decimal.
        val normalized = if (cleaned.contains(',')) {
            cleaned.replace(".", "").replace(',', '.')
        } else {
            val parts = cleaned.split('.')
            if (parts.size > 2) parts.dropLast(1).joinToString("") + "." + parts.last() else cleaned
        }
        if (normalized.count { it == '.' } > 1) return null
        return normalized.toDoubleOrNull()
    }
}
