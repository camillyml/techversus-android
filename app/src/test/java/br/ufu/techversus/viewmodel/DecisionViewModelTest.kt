package br.ufu.techversus.viewmodel

import br.ufu.techversus.data.CatalogJsonParser
import br.ufu.techversus.data.CatalogRepository
import br.ufu.techversus.model.Catalog
import br.ufu.techversus.model.DataOrigin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class DecisionViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private lateinit var vm: DecisionViewModel

    private val categories = CatalogJsonParser.parse(
        listOf(File("src/main/assets/dados-categorias-ahp-topsis.json"), File("app/src/main/assets/dados-categorias-ahp-topsis.json"))
            .first { it.exists() }.readText(),
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        val repo = object : CatalogRepository {
            override suspend fun loadCatalog() = Catalog(categories, DataOrigin.LOCAL)
        }
        vm = DecisionViewModel(repo, computeDispatcher = dispatcher)
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `carrega o catalogo ao iniciar`() {
        val state = vm.catalog.value
        assertTrue(state is CatalogUiState.Success)
        assertEquals(2, (state as CatalogUiState.Success).catalog.categories.size)
    }

    @Test
    fun `iniciar avaliacao usa a matriz padrao e os valores da base`() {
        assertTrue(vm.startEvaluation("notebooks_corporativos"))
        val s = vm.evaluation.value
        assertEquals(10, s.comparisons.size)
        assertEquals(-1, s.comparisons[0].position) // Preço 2× Desempenho (esquerda)
        assertEquals(0, s.comparisons[1].position) // Preço = Bateria
        assertTrue(s.isConsistent)
        assertEquals(15000.0, s.values[0][0]!!, 0.0)
        assertTrue(s.allValuesValid)
    }

    @Test
    fun `comparacoes contraditorias bloqueiam o avanco`() {
        vm.startEvaluation("notebooks_corporativos")
        // Preço muito menos importante que Desempenho, mas muito mais que Bateria e Peso,
        // enquanto Desempenho perde para Bateria e Peso: contradição
        vm.updateComparison(0, 8) // Desempenho 9× Preço
        vm.updateComparison(1, -8) // Preço 9× Bateria
        vm.updateComparison(2, -8) // Preço 9× Peso
        vm.updateComparison(4, 8) // Bateria 9× Desempenho
        vm.updateComparison(5, 8) // Peso 9× Desempenho
        val s = vm.evaluation.value
        assertFalse(s.isConsistent)
        vm.processRanking()
        assertTrue(vm.evaluation.value.ranking is RankingState.Error)
    }

    @Test
    fun `processa o ranking com o Notebook C em primeiro`() {
        vm.startEvaluation("notebooks_corporativos")
        vm.processRanking()
        val ranking = vm.evaluation.value.ranking
        assertTrue(ranking is RankingState.Success)
        val first = (ranking as RankingState.Success).result.ranking.first()
        assertEquals("Notebook C", first.product.name)
        assertEquals(1, first.rankPosition)
    }

    @Test
    fun `botoes mais e menos respeitam passo e limites`() {
        vm.startEvaluation("notebooks_corporativos")
        vm.stepValue(0, 0, +1) // preço 15.000 + 500
        assertEquals(15500.0, vm.evaluation.value.values[0][0]!!, 0.0)
        vm.stepValue(0, 3, -1) // peso 2,4 − 0,1
        assertEquals(2.3, vm.evaluation.value.values[0][3]!!, 1e-9)
        repeat(5) { vm.stepValue(0, 4, +1) } // qualidade 9 → máximo 10
        assertEquals(10.0, vm.evaluation.value.values[0][4]!!, 0.0)
    }

    @Test
    fun `valor invalido bloqueia o criterio`() {
        vm.startEvaluation("notebooks_corporativos")
        vm.updateValue(1, 4, 11.0) // qualidade acima de 10
        assertNull(vm.evaluation.value.values[1][4])
        assertFalse(vm.evaluation.value.isCriterionValid(4))
        vm.updateValue(1, 4, 8.0)
        assertTrue(vm.evaluation.value.isCriterionValid(4))
    }

    @Test
    fun `nova avaliacao limpa o estado`() {
        vm.startEvaluation("smartphones_premium")
        vm.newEvaluation()
        assertNull(vm.evaluation.value.category)
        assertFalse(vm.startEvaluation("inexistente"))
    }
}
