package br.ufu.techversus.model

/** Resultado da etapa AHP: pesos dos critérios e indicadores de consistência. */
data class AhpResult(
    /** Vetor de pesos w (soma = 1), na ordem dos critérios. */
    val weights: List<Double>,
    /** Autovalor máximo λmax. */
    val lambdaMax: Double,
    /** Índice de Consistência IC = (λmax − n) / (n − 1). */
    val consistencyIndex: Double,
    /** Índice Aleatório de Saaty IR para o tamanho n. */
    val randomIndex: Double,
    /** Razão de Consistência RC = IC / IR. */
    val consistencyRatio: Double,
) {
    /** RC ≤ 0,10: julgamentos aceitos. */
    val isConsistent: Boolean get() = consistencyRatio <= AHP_CONSISTENCY_LIMIT

    companion object {
        const val AHP_CONSISTENCY_LIMIT = 0.10
    }
}

/** Resultado do TOPSIS para uma alternativa (estrutura do enunciado: DecisionResult). */
data class DecisionResult(
    val product: Product,
    /** d+ : distância euclidiana à solução ideal positiva. */
    val distanceToIdeal: Double,
    /** d− : distância euclidiana à solução ideal negativa. */
    val distanceToAntiIdeal: Double,
    /** CCi = d− / (d+ + d−). */
    val closenessCoefficient: Double,
    /** 1 = melhor opção. */
    val rankPosition: Int,
)

/** Resultado completo do TOPSIS, com as matrizes intermediárias para a análise detalhada. */
data class TopsisResult(
    /** Matriz normalizada r (produtos × critérios). */
    val normalizedMatrix: List<List<Double>>,
    /** Matriz normalizada ponderada v (produtos × critérios). */
    val weightedMatrix: List<List<Double>>,
    /** Solução ideal positiva A+. */
    val idealPositive: List<Double>,
    /** Solução ideal negativa A−. */
    val idealNegative: List<Double>,
    /** Resultado por produto, na ordem original dos produtos. */
    val results: List<DecisionResult>,
) {
    /** Resultados ordenados pela posição no ranking (CCi decrescente). */
    val ranking: List<DecisionResult> get() = results.sortedBy { it.rankPosition }
}
