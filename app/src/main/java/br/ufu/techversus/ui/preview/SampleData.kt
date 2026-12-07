package br.ufu.techversus.ui.preview

import br.ufu.techversus.engine.AhpEngine
import br.ufu.techversus.engine.SaatyScale
import br.ufu.techversus.engine.TopsisEngine
import br.ufu.techversus.model.Catalog
import br.ufu.techversus.model.Category
import br.ufu.techversus.model.Criterion
import br.ufu.techversus.model.DataOrigin
import br.ufu.techversus.model.Product
import br.ufu.techversus.model.TipoCriterio
import br.ufu.techversus.viewmodel.EvaluationUiState
import br.ufu.techversus.viewmodel.PairwiseComparison
import br.ufu.techversus.viewmodel.RankingState

/** Dados de exemplo para os @Preview do Android Studio (mesmos números do protótipo). */
object SampleData {
    private val criteria = listOf(
        Criterion("price", "Preço", "Preço", "Preço", "Valor de compra em reais", TipoCriterio.CUSTO, "R$", "R$", "R$ ", "", "price", 0, 500.0, 0.0),
        Criterion("performance", "Desempenho", "Desempenho (CPU/RAM)", "Desemp.", "CPU e RAM, em pontos", TipoCriterio.BENEFICIO, "pts", "pts", "", " pts", "performance", 0, 1.0, 0.0),
        Criterion("battery", "Bateria", "Bateria", "Bateria", "Autonomia em horas de uso", TipoCriterio.BENEFICIO, "horas", "h", "", " h", "battery", 1, 0.5, 0.0),
        Criterion("weight", "Peso", "Peso", "Peso", "Peso do equipamento em quilos", TipoCriterio.CUSTO, "kg", "kg", "", " kg", "weight", 1, 0.1, 0.0),
        Criterion("quality", "Qualidade", "Qualidade de construção", "Qualid.", "Qualidade de construção", TipoCriterio.BENEFICIO, "nota 1-10", "1-10", "", "/10", "quality", 0, 1.0, 1.0, 10.0),
    )

    private fun product(id: String, letter: String, subtitle: String, summary: String, highlights: String, v: List<Double>) = Product(
        id = id,
        name = "Notebook $letter",
        subtitle = subtitle,
        model = "NT-WS95",
        manufacturer = "Nordtec",
        summary = summary,
        description = "Pensado para modelagem 3D e renderização, com foco em desempenho e em qualidade de construção.",
        highlights = highlights,
        values = criteria.map { it.id }.zip(v).toMap(),
    )

    val notebooks = Category(
        id = "notebooks_corporativos",
        name = "Notebooks Corporativos",
        description = "Hardware para frotas corporativas de TI.",
        tag = "TI / Hardware",
        icon = "laptop",
        criteria = criteria,
        products = listOf(
            product("a", "A", "Workstation", "Desempenho máximo para modelagem e renderização.", "16 núcleos · 64 GB RAM", listOf(15000.0, 95.0, 8.0, 2.4, 9.0)),
            product("b", "B", "Ultrabook", "Bateria longa e alta portabilidade.", "10 núcleos · 24 GB RAM", listOf(12000.0, 82.0, 15.0, 1.2, 8.0)),
            product("c", "C", "Intermediário", "Bom custo-benefício para o dia a dia.", "8 núcleos · 16 GB RAM", listOf(6000.0, 70.0, 7.0, 1.8, 7.0)),
            product("d", "D", "Robustez", "Resistente a quedas, água e poeira.", "6 núcleos · 16 GB RAM", listOf(9000.0, 55.0, 9.0, 3.1, 9.0)),
        ),
        pairwiseMatrix = AhpEngine.matrixFromUpperTriangle(5, listOf(2.0, 1.0, 4.0, 5.0, 3.0, 2.0, 3.0, 3.0, 2.0, 2.0)),
    )

    val smartphones = notebooks.copy(
        id = "smartphones_premium",
        name = "Smartphones Premium",
        description = "Aparelhos de ponta: custo e desempenho.",
        tag = "Tecnologia / Consumo",
        icon = "smartphone",
    )

    val catalog = Catalog(listOf(notebooks, smartphones), DataOrigin.FIREBASE)

    /** Avaliação preenchida. [inconsistent] = true gera a variante de erro (RC > 0,10). */
    fun evaluation(inconsistent: Boolean = false, withRanking: Boolean = false): EvaluationUiState {
        val upper = if (inconsistent) {
            listOf(1.0 / 5, 9.0, 1.0 / 7, 9.0, 9.0, 1.0 / 9, 9.0, 9.0, 1.0 / 9, 9.0)
        } else {
            listOf(2.0, 1.0, 4.0, 5.0, 3.0, 2.0, 3.0, 3.0, 2.0, 2.0)
        }
        val comparisons = AhpEngine.comparisonPairs(5).mapIndexed { k, (i, j) ->
            PairwiseComparison(i, j, SaatyScale.fromMatrixValue(upper[k]))
        }
        val ahp = AhpEngine.calculate(AhpEngine.matrixFromUpperTriangle(5, comparisons.map { SaatyScale.toMatrixValue(it.position) }))
        val values = notebooks.products.map { p -> criteria.map { c -> p.values[c.id] } }
        val ranking = if (withRanking) {
            RankingState.Success(TopsisEngine.calculate(notebooks.products, criteria, ahp.weights))
        } else {
            RankingState.Idle
        }
        return EvaluationUiState(notebooks, comparisons, ahp, values, ranking)
    }
}
