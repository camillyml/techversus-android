package br.ufu.techversus.ui.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import br.ufu.techversus.ui.screens.AnalysisScreen
import br.ufu.techversus.ui.screens.CategoriesScreen
import br.ufu.techversus.ui.screens.CriteriaImportanceScreen
import br.ufu.techversus.ui.screens.ProductDetailScreen
import br.ufu.techversus.ui.screens.ProductValuesScreen
import br.ufu.techversus.ui.screens.ProductsScreen
import br.ufu.techversus.ui.screens.RankingScreen
import br.ufu.techversus.ui.screens.SplashScreen
import br.ufu.techversus.ui.screens.SummaryScreen
import br.ufu.techversus.ui.theme.TechVersusTheme
import br.ufu.techversus.viewmodel.CatalogUiState

/*
 * Pré-visualizações das 9 telas no Android Studio (aba "Split" ou "Design").
 * Tamanho do protótipo: 360 × 800 dp.
 */

@Composable
private fun PreviewBox(content: @Composable () -> Unit) = TechVersusTheme {
    androidx.compose.material3.Surface(color = androidx.compose.material3.MaterialTheme.colorScheme.background) { content() }
}

@Preview(name = "1 Abertura", widthDp = 360, heightDp = 800)
@Composable
private fun SplashPreview() = PreviewBox { SplashScreen(onFinished = {}) }

@Preview(name = "2 Categorias", widthDp = 360, heightDp = 800)
@Composable
private fun CategoriesPreview() = PreviewBox {
    CategoriesScreen(CatalogUiState.Success(SampleData.catalog), onCategoryClick = {}, onRetry = {})
}

@Preview(name = "3 Produtos", widthDp = 360, heightDp = 800)
@Composable
private fun ProductsPreview() = PreviewBox {
    ProductsScreen(SampleData.notebooks, onBack = {}, onProductClick = {}, onStartEvaluation = {})
}

@Preview(name = "4 Detalhes", widthDp = 360, heightDp = 800)
@Composable
private fun DetailPreview() = PreviewBox {
    ProductDetailScreen(SampleData.notebooks, SampleData.notebooks.products.first(), onBack = {})
}

@Preview(name = "5 Importância (RC ok)", widthDp = 360, heightDp = 800)
@Composable
private fun AhpPreview() = PreviewBox {
    CriteriaImportanceScreen(SampleData.evaluation(), onBack = {}, onComparisonChange = { _, _ -> }, onNext = {})
}

@Preview(name = "5b Importância (RC > 0,10)", widthDp = 360, heightDp = 800)
@Composable
private fun AhpErrorPreview() = PreviewBox {
    CriteriaImportanceScreen(SampleData.evaluation(inconsistent = true), onBack = {}, onComparisonChange = { _, _ -> }, onNext = {})
}

@Preview(name = "6 Valores", widthDp = 360, heightDp = 800)
@Composable
private fun ValuesPreview() = PreviewBox {
    ProductValuesScreen(SampleData.evaluation(), 0, onBack = {}, onValueChange = { _, _, _ -> }, onStep = { _, _, _ -> }, onNext = {})
}

@Preview(name = "7 Resumo", widthDp = 360, heightDp = 800)
@Composable
private fun SummaryPreview() = PreviewBox {
    SummaryScreen(SampleData.evaluation(), onBack = {}, onProcess = {})
}

@Preview(name = "8 Ranking", widthDp = 360, heightDp = 800)
@Composable
private fun RankingPreview() = PreviewBox {
    RankingScreen(SampleData.evaluation(withRanking = true).ranking, onBack = {}, onShowAnalysis = {}, onNewEvaluation = {})
}

@Preview(name = "9 Análise", widthDp = 360, heightDp = 800)
@Composable
private fun AnalysisPreview() = PreviewBox {
    val state = SampleData.evaluation(withRanking = true)
    AnalysisScreen(state.category!!, state.ahp, state.ranking, onBack = {}, onNewEvaluation = {})
}
