package br.ufu.techversus.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.ufu.techversus.data.CatalogRepository
import br.ufu.techversus.engine.AhpEngine
import br.ufu.techversus.engine.SaatyScale
import br.ufu.techversus.engine.TopsisEngine
import br.ufu.techversus.model.AhpResult
import br.ufu.techversus.model.Category
import br.ufu.techversus.model.Criterion
import br.ufu.techversus.model.Product
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.pow
import kotlin.math.roundToLong

/**
 * ViewModel único do fluxo de decisão (MVVM).
 *
 * - Expõe o estado em [StateFlow]; as telas apenas observam e chamam ações.
 * - Chama o repositório (dados) e os motores AHP/TOPSIS (cálculos). As telas nunca acessam esses módulos.
 * - O processamento do ranking roda em [computeDispatcher], fora da Main Thread.
 */
class DecisionViewModel(
    private val repository: CatalogRepository,
    private val computeDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {

    private val _catalog = MutableStateFlow<CatalogUiState>(CatalogUiState.Loading)
    val catalog: StateFlow<CatalogUiState> = _catalog.asStateFlow()

    private val _evaluation = MutableStateFlow(EvaluationUiState())
    val evaluation: StateFlow<EvaluationUiState> = _evaluation.asStateFlow()

    init {
        loadCatalog()
    }

    /** Carrega (ou recarrega) as categorias. */
    fun loadCatalog() {
        _catalog.value = CatalogUiState.Loading
        viewModelScope.launch {
            _catalog.value = try {
                val catalog = repository.loadCatalog()
                if (catalog.categories.isEmpty()) {
                    CatalogUiState.Error("Nenhuma categoria encontrada.")
                } else {
                    CatalogUiState.Success(catalog)
                }
            } catch (e: Exception) {
                CatalogUiState.Error("Erro ao carregar os dados: ${e.message ?: e::class.simpleName}")
            }
        }
    }

    fun findCategory(categoryId: String): Category? =
        (catalog.value as? CatalogUiState.Success)?.catalog?.categories?.firstOrNull { it.id == categoryId }

    fun findProduct(categoryId: String, productId: String): Product? =
        findCategory(categoryId)?.products?.firstOrNull { it.id == productId }

    /**
     * Inicia a avaliação de uma categoria. Se ela já estiver em andamento, mantém o que o usuário preencheu.
     * @return false se a categoria não existir.
     */
    fun startEvaluation(categoryId: String): Boolean {
        val category = findCategory(categoryId) ?: return false
        if (_evaluation.value.category?.id == category.id) return true

        val n = category.criteria.size
        val defaultMatrix = category.pairwiseMatrix.takeIf { m -> m.size == n && m.all { it.size == n } }
        val comparisons = AhpEngine.comparisonPairs(n).map { (i, j) ->
            PairwiseComparison(
                leftIndex = i,
                rightIndex = j,
                position = defaultMatrix?.let { SaatyScale.fromMatrixValue(it[i][j]) } ?: 0,
            )
        }
        val values = category.products.map { p -> category.criteria.map { c -> p.values[c.id] } }
        _evaluation.value = EvaluationUiState(
            category = category,
            comparisons = comparisons,
            ahp = computeAhp(n, comparisons),
            values = values,
        )
        return true
    }

    /** Move o controle de uma comparação e recalcula pesos e RC na hora. */
    fun updateComparison(index: Int, position: Int) {
        _evaluation.update { state ->
            val n = state.category?.criteria?.size ?: return@update state
            if (index !in state.comparisons.indices) return@update state
            val clamped = position.coerceIn(SaatyScale.MIN_POSITION, SaatyScale.MAX_POSITION)
            if (state.comparisons[index].position == clamped) return@update state
            val comparisons = state.comparisons.toMutableList().also { it[index] = it[index].copy(position = clamped) }
            state.copy(comparisons = comparisons, ahp = computeAhp(n, comparisons), ranking = RankingState.Idle)
        }
    }

    /** Define o valor de um produto em um critério (null = campo vazio/inválido). */
    fun updateValue(productIndex: Int, criterionIndex: Int, value: Double?) {
        _evaluation.update { state ->
            val criterion = state.category?.criteria?.getOrNull(criterionIndex) ?: return@update state
            if (productIndex !in state.values.indices) return@update state
            val accepted = value?.takeIf { isWithinLimits(criterion, it) }
            val row = state.values[productIndex].toMutableList().also { it[criterionIndex] = accepted }
            val values = state.values.toMutableList().also { it[productIndex] = row }
            state.copy(values = values, ranking = RankingState.Idle)
        }
    }

    /** Botões − (direction = −1) e + (direction = +1) da tela de valores. */
    fun stepValue(productIndex: Int, criterionIndex: Int, direction: Int) {
        val state = _evaluation.value
        val criterion = state.category?.criteria?.getOrNull(criterionIndex) ?: return
        val current = state.values.getOrNull(productIndex)?.getOrNull(criterionIndex) ?: (criterion.minValue ?: 0.0)
        val next = roundTo(current + direction * criterion.step, criterion.decimals)
        val min = criterion.minValue ?: 0.0
        val max = criterion.maxValue ?: Double.MAX_VALUE
        updateValue(productIndex, criterionIndex, next.coerceIn(min, max))
    }

    /** Executa o TOPSIS com os pesos do AHP (bloqueado se RC > 0,10). */
    fun processRanking() {
        val state = _evaluation.value
        val category = state.category ?: return
        val ahp = state.ahp
        if (ahp == null || !ahp.isConsistent) {
            _evaluation.update { it.copy(ranking = RankingState.Error("Revise as comparações: RC acima de 0,10.")) }
            return
        }
        if (!state.allValuesValid) {
            _evaluation.update { it.copy(ranking = RankingState.Error("Preencha todos os valores dos produtos.")) }
            return
        }
        _evaluation.update { it.copy(ranking = RankingState.Processing) }
        viewModelScope.launch {
            val ranking = try {
                val result = withContext(computeDispatcher) {
                    val matrix = state.values.map { row -> row.map { it ?: 0.0 } }
                    TopsisEngine.calculate(matrix, ahp.weights, category.criteria.map { it.type }, category.products)
                }
                RankingState.Success(result)
            } catch (e: Exception) {
                RankingState.Error("Erro no cálculo: ${e.message ?: e::class.simpleName}")
            }
            _evaluation.update { it.copy(ranking = ranking) }
        }
    }

    /** "Nova avaliação": limpa tudo e volta para a escolha da categoria. */
    fun newEvaluation() {
        _evaluation.value = EvaluationUiState()
    }

    private fun computeAhp(n: Int, comparisons: List<PairwiseComparison>): AhpResult? = try {
        val upper = comparisons.map { SaatyScale.toMatrixValue(it.position) }
        AhpEngine.calculate(AhpEngine.matrixFromUpperTriangle(n, upper))
    } catch (e: IllegalArgumentException) {
        null
    }

    private fun isWithinLimits(criterion: Criterion, value: Double): Boolean {
        if (value.isNaN() || value.isInfinite()) return false
        val min = criterion.minValue ?: 0.0
        val max = criterion.maxValue ?: Double.MAX_VALUE
        return value in min..max
    }

    private fun roundTo(value: Double, decimals: Int): Double {
        val factor = 10.0.pow(decimals)
        return (value * factor).roundToLong() / factor
    }
}
