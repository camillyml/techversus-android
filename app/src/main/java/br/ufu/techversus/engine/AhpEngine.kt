package br.ufu.techversus.engine

import br.ufu.techversus.model.AhpResult
import kotlin.math.abs
import kotlin.math.pow

/**
 * Motor do AHP (Analytic Hierarchy Process).
 *
 * Recebe a matriz de comparação pareada dos critérios (escala de Saaty, 1 a 9),
 * calcula o vetor de pesos e valida a coerência dos julgamentos:
 *
 * 1. pesos w pela normalização das colunas e média das linhas (método do enunciado);
 * 2. λmax = (1/n) · Σ (A·w)ᵢ / wᵢ;
 * 3. IC = (λmax − n) / (n − 1);
 * 4. RC = IC / IR (Índice Aleatório de Saaty).
 *
 * Se RC > 0,10 os julgamentos são inconsistentes e o app bloqueia o avanço.
 *
 * Funções puras, sem dependência do Android: são testadas em `AhpEngineTest`.
 */
object AhpEngine {

    /** Índice Aleatório (IR) de Saaty, indexado pelo tamanho da matriz (n). */
    val RANDOM_INDEX: Map<Int, Double> = mapOf(
        1 to 0.0, 2 to 0.0, 3 to 0.58, 4 to 0.90, 5 to 1.12,
        6 to 1.24, 7 to 1.32, 8 to 1.41, 9 to 1.45, 10 to 1.49,
    )

    /** Forma de obter o vetor de pesos a partir da matriz. */
    enum class WeightMethod {
        /**
         * Normaliza cada coluna (divide pela soma) e tira a média de cada linha.
         * Método pedido no enunciado do projeto. Padrão do app.
         */
        COLUMN_NORMALIZATION,

        /** GMᵢ = (Π aᵢⱼ)^(1/n); wᵢ = GMᵢ / ΣGM (método do código de exemplo do material de apoio). */
        GEOMETRIC_MEAN,
    }

    /**
     * Calcula pesos e consistência.
     *
     * @param matrix matriz quadrada n × n, recíproca (aⱼᵢ = 1 / aᵢⱼ) e com diagonal 1.
     * @throws IllegalArgumentException se a matriz não for quadrada, recíproca ou tiver n > 10.
     */
    fun calculate(
        matrix: List<List<Double>>,
        method: WeightMethod = WeightMethod.COLUMN_NORMALIZATION,
    ): AhpResult {
        val n = matrix.size
        require(n > 0) { "A matriz de comparação não pode ser vazia." }
        require(matrix.all { it.size == n }) { "A matriz de comparação deve ser quadrada." }
        require(matrix.all { row -> row.all { it > 0.0 } }) { "Os valores da matriz devem ser positivos." }
        validateReciprocity(matrix)
        val randomIndex = RANDOM_INDEX[n]
            ?: throw IllegalArgumentException("Não há Índice Aleatório (IR) tabelado para n = $n (máximo 10).")

        val weights = when (method) {
            WeightMethod.GEOMETRIC_MEAN -> geometricMeanWeights(matrix)
            WeightMethod.COLUMN_NORMALIZATION -> columnNormalizationWeights(matrix)
        }

        // A · w
        val aw = DoubleArray(n) { i -> (0 until n).sumOf { j -> matrix[i][j] * weights[j] } }
        val lambdaMax = (0 until n).sumOf { i -> aw[i] / weights[i] } / n
        val ci = if (n > 1) (lambdaMax - n) / (n - 1) else 0.0
        val rc = if (randomIndex == 0.0) 0.0 else ci / randomIndex

        return AhpResult(
            weights = weights.toList(),
            lambdaMax = lambdaMax,
            consistencyIndex = ci,
            randomIndex = randomIndex,
            consistencyRatio = rc,
        )
    }

    /**
     * Monta a matriz completa a partir dos valores acima da diagonal, lidos linha a linha:
     * (0,1), (0,2), …, (0,n−1), (1,2), … Para 5 critérios são 10 valores.
     */
    fun matrixFromUpperTriangle(n: Int, upper: List<Double>): List<List<Double>> {
        require(upper.size == n * (n - 1) / 2) {
            "Para $n critérios são necessárias ${n * (n - 1) / 2} comparações (recebidas ${upper.size})."
        }
        val m = Array(n) { DoubleArray(n) { 1.0 } }
        var k = 0
        for (i in 0 until n) {
            for (j in i + 1 until n) {
                m[i][j] = upper[k]
                m[j][i] = 1.0 / upper[k]
                k++
            }
        }
        return m.map { it.toList() }
    }

    /** Pares (i, j), com i < j, na ordem em que aparecem na tela de importância. */
    fun comparisonPairs(n: Int): List<Pair<Int, Int>> =
        (0 until n).flatMap { i -> (i + 1 until n).map { j -> i to j } }

    private fun geometricMeanWeights(matrix: List<List<Double>>): DoubleArray {
        val n = matrix.size
        val gm = DoubleArray(n) { i -> matrix[i].fold(1.0) { acc, v -> acc * v }.pow(1.0 / n) }
        val sum = gm.sum()
        return DoubleArray(n) { gm[it] / sum }
    }

    private fun columnNormalizationWeights(matrix: List<List<Double>>): DoubleArray {
        val n = matrix.size
        val colSums = DoubleArray(n) { j -> (0 until n).sumOf { i -> matrix[i][j] } }
        return DoubleArray(n) { i -> (0 until n).sumOf { j -> matrix[i][j] / colSums[j] } / n }
    }

    private fun validateReciprocity(matrix: List<List<Double>>, tolerance: Double = 1e-6) {
        val n = matrix.size
        for (i in 0 until n) {
            require(abs(matrix[i][i] - 1.0) < tolerance) { "A diagonal da matriz deve ser 1 (posição [$i][$i])." }
            for (j in i + 1 until n) {
                val expected = 1.0 / matrix[j][i]
                require(abs(matrix[i][j] - expected) < tolerance) {
                    "Matriz não recíproca na posição [$i][$j]: esperado $expected, encontrado ${matrix[i][j]}."
                }
            }
        }
    }
}
