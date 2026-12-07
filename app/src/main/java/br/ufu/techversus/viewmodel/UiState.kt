package br.ufu.techversus.viewmodel

import br.ufu.techversus.model.AhpResult
import br.ufu.techversus.model.Catalog
import br.ufu.techversus.model.Category
import br.ufu.techversus.model.TopsisResult

/** Estado da carga das categorias (Firebase ou dados locais). */
sealed interface CatalogUiState {
    data object Loading : CatalogUiState
    data class Success(val catalog: Catalog) : CatalogUiState
    data class Error(val message: String) : CatalogUiState
}

/** Estado do processamento do ranking (Idle, Success, Error, como no enunciado). */
sealed interface RankingState {
    data object Idle : RankingState
    data object Processing : RankingState
    data class Success(val result: TopsisResult) : RankingState
    data class Error(val message: String) : RankingState
}

/** Uma comparação par a par entre dois critérios (índices em category.criteria). */
data class PairwiseComparison(
    val leftIndex: Int,
    val rightIndex: Int,
    /** Posição do controle, de −8 a +8 (ver SaatyScale). */
    val position: Int,
)

/** Estado da avaliação em andamento (do AHP até o ranking). */
data class EvaluationUiState(
    val category: Category? = null,
    val comparisons: List<PairwiseComparison> = emptyList(),
    val ahp: AhpResult? = null,
    /** Valores informados: [produto][critério]. null = campo vazio ou inválido. */
    val values: List<List<Double?>> = emptyList(),
    val ranking: RankingState = RankingState.Idle,
) {
    val isConsistent: Boolean get() = ahp?.isConsistent == true

    /** Todos os valores de um critério são válidos? */
    fun isCriterionValid(criterionIndex: Int): Boolean =
        values.isNotEmpty() && values.all { row -> row.getOrNull(criterionIndex) != null }

    val allValuesValid: Boolean
        get() = values.isNotEmpty() && values.all { row -> row.all { it != null } }
}
