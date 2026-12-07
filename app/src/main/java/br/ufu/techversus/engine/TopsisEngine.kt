package br.ufu.techversus.engine

import br.ufu.techversus.model.Criterion
import br.ufu.techversus.model.DecisionResult
import br.ufu.techversus.model.Product
import br.ufu.techversus.model.TipoCriterio
import br.ufu.techversus.model.TopsisResult
import kotlin.math.sqrt

/**
 * Motor do TOPSIS (Technique for Order of Preference by Similarity to Ideal Solution).
 *
 * 1. Normalização vetorial: rᵢⱼ = xᵢⱼ / √(Σₖ xₖⱼ²)
 * 2. Matriz ponderada: vᵢⱼ = wⱼ · rᵢⱼ (pesos vindos do AHP)
 * 3. Soluções ideais: benefício → A+ = max, A− = min; custo → A+ = min, A− = max
 * 4. Distâncias euclidianas d+ e d−
 * 5. Coeficiente de proximidade CCi = d− / (d+ + d−), ranking em ordem decrescente
 *
 * Funções puras, testadas em `TopsisEngineTest`.
 */
object TopsisEngine {

    /**
     * Executa o TOPSIS sobre uma matriz de decisão.
     *
     * @param decisionMatrix m × n (m alternativas, n critérios)
     * @param weights n pesos (normalmente somam 1)
     * @param types n tipos de critério
     * @param products m produtos, na mesma ordem das linhas da matriz
     */
    fun calculate(
        decisionMatrix: List<List<Double>>,
        weights: List<Double>,
        types: List<TipoCriterio>,
        products: List<Product>,
    ): TopsisResult {
        val m = decisionMatrix.size
        require(m > 0) { "A matriz de decisão não pode ser vazia." }
        val n = decisionMatrix[0].size
        require(decisionMatrix.all { it.size == n }) { "Todas as linhas da matriz de decisão devem ter $n valores." }
        require(weights.size == n) { "Nº de pesos (${weights.size}) deve ser igual ao nº de critérios ($n)." }
        require(types.size == n) { "Nº de tipos (${types.size}) deve ser igual ao nº de critérios ($n)." }
        require(products.size == m) { "Nº de produtos (${products.size}) deve ser igual ao nº de linhas ($m)." }

        // Passo 1: normalização vetorial de cada coluna
        val norms = DoubleArray(n) { j -> sqrt((0 until m).sumOf { i -> decisionMatrix[i][j] * decisionMatrix[i][j] }) }
        val normalized = List(m) { i ->
            List(n) { j -> if (norms[j] == 0.0) 0.0 else decisionMatrix[i][j] / norms[j] }
        }

        // Passo 2: matriz normalizada ponderada
        val weighted = List(m) { i -> List(n) { j -> normalized[i][j] * weights[j] } }

        // Passo 3: soluções ideal positiva (A+) e negativa (A−)
        val idealPositive = List(n) { j ->
            val column = weighted.map { it[j] }
            if (types[j] == TipoCriterio.BENEFICIO) column.max() else column.min()
        }
        val idealNegative = List(n) { j ->
            val column = weighted.map { it[j] }
            if (types[j] == TipoCriterio.BENEFICIO) column.min() else column.max()
        }

        // Passo 4: distâncias euclidianas
        val dPlus = DoubleArray(m) { i -> euclidean(weighted[i], idealPositive) }
        val dMinus = DoubleArray(m) { i -> euclidean(weighted[i], idealNegative) }

        // Passo 5: coeficiente de proximidade e ranking (CCi decrescente)
        val cc = DoubleArray(m) { i ->
            val sum = dPlus[i] + dMinus[i]
            if (sum == 0.0) 0.0 else dMinus[i] / sum
        }
        val order = (0 until m).sortedByDescending { cc[it] }
        val positionOf = IntArray(m).also { pos -> order.forEachIndexed { rank, i -> pos[i] = rank + 1 } }

        val results = List(m) { i ->
            DecisionResult(
                product = products[i],
                distanceToIdeal = dPlus[i],
                distanceToAntiIdeal = dMinus[i],
                closenessCoefficient = cc[i],
                rankPosition = positionOf[i],
            )
        }
        return TopsisResult(normalized, weighted, idealPositive, idealNegative, results)
    }

    /** Versão de conveniência que extrai a matriz de decisão dos valores dos produtos. */
    fun calculate(
        products: List<Product>,
        criteria: List<Criterion>,
        weights: List<Double>,
    ): TopsisResult {
        val matrix = products.map { p -> criteria.map { c -> p.values[c.id] ?: 0.0 } }
        return calculate(matrix, weights, criteria.map { it.type }, products)
    }

    private fun euclidean(a: List<Double>, b: List<Double>): Double =
        sqrt(a.indices.sumOf { j -> (a[j] - b[j]) * (a[j] - b[j]) })
}
