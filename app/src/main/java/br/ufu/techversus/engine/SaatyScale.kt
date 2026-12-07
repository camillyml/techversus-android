package br.ufu.techversus.engine

import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Conversão entre a posição do controle deslizante da tela de importância e a escala de Saaty.
 *
 * O controle vai de −8 a +8 (17 posições), com marcas 9 7 5 3 1 3 5 7 9:
 * - posição 0 → intensidade 1 (igual importância);
 * - posição negativa → o critério da ESQUERDA é mais importante (aᵢⱼ = intensidade);
 * - posição positiva → o critério da DIREITA é mais importante (aᵢⱼ = 1 / intensidade).
 */
object SaatyScale {
    const val MIN_POSITION = -8
    const val MAX_POSITION = 8

    /** Rótulos das marcas exibidas abaixo do controle. */
    val TICK_LABELS = listOf(9, 7, 5, 3, 1, 3, 5, 7, 9)

    /** Intensidade de Saaty (1 a 9) de uma posição. */
    fun intensity(position: Int): Int = abs(position.coerceIn(MIN_POSITION, MAX_POSITION)) + 1

    /** Valor aᵢⱼ da matriz (critério da esquerda i sobre o da direita j). */
    fun toMatrixValue(position: Int): Double {
        val p = position.coerceIn(MIN_POSITION, MAX_POSITION)
        val intensity = intensity(p).toDouble()
        return if (p <= 0) intensity else 1.0 / intensity
    }

    /** Posição do controle para um valor aᵢⱼ (arredonda para a intensidade inteira mais próxima). */
    fun fromMatrixValue(value: Double): Int {
        if (value <= 0.0) return 0
        return if (value >= 1.0) {
            -((value.roundToInt().coerceIn(1, 9)) - 1)
        } else {
            ((1.0 / value).roundToInt().coerceIn(1, 9)) - 1
        }
    }

    /** Significado de cada intensidade, em linguagem simples. */
    fun description(intensity: Int): String = when (intensity) {
        1 -> "Igual importância"
        2 -> "Entre igual e um pouco mais"
        3 -> "Um pouco mais importante"
        4 -> "Entre um pouco mais e bem mais"
        5 -> "Bem mais importante"
        6 -> "Entre bem mais e muito mais"
        7 -> "Muito mais importante"
        8 -> "Entre muito mais e extremamente mais"
        9 -> "Extremamente mais importante"
        else -> ""
    }

    /** Texto exibido abaixo do controle, ex.: "3: Um pouco mais importante". */
    fun label(position: Int): String {
        val i = intensity(position)
        return "$i: ${description(i)}"
    }
}
