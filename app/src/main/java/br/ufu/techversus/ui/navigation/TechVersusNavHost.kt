package br.ufu.techversus.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.ufu.techversus.ui.screens.AnalysisScreen
import br.ufu.techversus.ui.screens.CategoriesScreen
import br.ufu.techversus.ui.screens.CriteriaImportanceScreen
import br.ufu.techversus.ui.screens.ProductDetailScreen
import br.ufu.techversus.ui.screens.ProductValuesScreen
import br.ufu.techversus.ui.screens.ProductsScreen
import br.ufu.techversus.ui.screens.RankingScreen
import br.ufu.techversus.ui.screens.SplashScreen
import br.ufu.techversus.ui.screens.SummaryScreen
import br.ufu.techversus.viewmodel.CatalogUiState
import br.ufu.techversus.viewmodel.DecisionViewModel

/**
 * Navegação do app (NavHost). Abertura → Categorias → Produtos (↔ Detalhes) → Importância (AHP)
 * → Valores (1 tela por critério) → Resumo → Ranking → Análise. "Nova avaliação" volta às Categorias.
 *
 * As telas recebem apenas estado e callbacks; quem fala com o ViewModel é este arquivo.
 */
@Composable
fun TechVersusNavHost(
    viewModel: DecisionViewModel,
    navController: NavHostController = rememberNavController(),
) {
    val catalog by viewModel.catalog.collectAsStateWithLifecycle()
    val evaluation by viewModel.evaluation.collectAsStateWithLifecycle()

    val newEvaluation: () -> Unit = {
        viewModel.newEvaluation()
        if (!navController.popBackStack(Routes.CATEGORIES, inclusive = false)) {
            navController.navigate(Routes.CATEGORIES) { popUpTo(0) }
        }
    }
    // Se o processo for recriado no meio do fluxo, a avaliação some: volta para as categorias.
    val requireEvaluation: @Composable () -> Boolean = {
        val ok = evaluation.category != null
        if (!ok) LaunchedEffect(Unit) { newEvaluation() }
        ok
    }

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
        enterTransition = { fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 8 } },
        exitTransition = { fadeOut(tween(160)) },
        popEnterTransition = { fadeIn(tween(220)) },
        popExitTransition = { fadeOut(tween(160)) + slideOutHorizontally(tween(220)) { it / 8 } },
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(onFinished = {
                navController.navigate(Routes.CATEGORIES) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            })
        }

        composable(Routes.CATEGORIES) {
            CategoriesScreen(
                state = catalog,
                onCategoryClick = { navController.navigate(Routes.products(it)) },
                onRetry = viewModel::loadCatalog,
            )
        }

        composable(
            Routes.PRODUCTS,
            arguments = listOf(navArgument(Routes.ARG_CATEGORY_ID) { type = NavType.StringType }),
        ) { entry ->
            val categoryId = entry.arguments?.getString(Routes.ARG_CATEGORY_ID).orEmpty()
            val category = (catalog as? CatalogUiState.Success)?.catalog?.categories?.firstOrNull { it.id == categoryId }
            if (category == null) {
                LaunchedEffect(Unit) { navController.popBackStack() }
            } else {
                ProductsScreen(
                    category = category,
                    onBack = { navController.popBackStack() },
                    onProductClick = { productId -> navController.navigate(Routes.productDetail(categoryId, productId)) },
                    onStartEvaluation = {
                        if (viewModel.startEvaluation(categoryId)) navController.navigate(Routes.AHP)
                    },
                )
            }
        }

        composable(
            Routes.PRODUCT_DETAIL,
            arguments = listOf(
                navArgument(Routes.ARG_CATEGORY_ID) { type = NavType.StringType },
                navArgument(Routes.ARG_PRODUCT_ID) { type = NavType.StringType },
            ),
        ) { entry ->
            val categoryId = entry.arguments?.getString(Routes.ARG_CATEGORY_ID).orEmpty()
            val productId = entry.arguments?.getString(Routes.ARG_PRODUCT_ID).orEmpty()
            val category = viewModel.findCategory(categoryId)
            val product = viewModel.findProduct(categoryId, productId)
            if (category == null || product == null) {
                LaunchedEffect(Unit) { navController.popBackStack() }
            } else {
                ProductDetailScreen(category, product, onBack = { navController.popBackStack() })
            }
        }

        composable(Routes.AHP) {
            if (requireEvaluation()) {
                CriteriaImportanceScreen(
                    state = evaluation,
                    onBack = { navController.popBackStack() },
                    onComparisonChange = viewModel::updateComparison,
                    onNext = { navController.navigate(Routes.values(0)) },
                )
            }
        }

        composable(
            Routes.VALUES,
            arguments = listOf(navArgument(Routes.ARG_INDEX) { type = NavType.IntType }),
        ) { entry ->
            val index = entry.arguments?.getInt(Routes.ARG_INDEX) ?: 0
            if (requireEvaluation()) {
                val total = evaluation.category?.criteria?.size ?: 0
                ProductValuesScreen(
                    state = evaluation,
                    criterionIndex = index,
                    onBack = { navController.popBackStack() },
                    onValueChange = viewModel::updateValue,
                    onStep = viewModel::stepValue,
                    onNext = {
                        if (index + 1 < total) navController.navigate(Routes.values(index + 1))
                        else navController.navigate(Routes.SUMMARY)
                    },
                )
            }
        }

        composable(Routes.SUMMARY) {
            if (requireEvaluation()) {
                SummaryScreen(
                    state = evaluation,
                    onBack = { navController.popBackStack() },
                    onProcess = {
                        viewModel.processRanking()
                        navController.navigate(Routes.RANKING)
                    },
                )
            }
        }

        composable(Routes.RANKING) {
            if (requireEvaluation()) {
                RankingScreen(
                    ranking = evaluation.ranking,
                    onBack = { navController.popBackStack() },
                    onShowAnalysis = { navController.navigate(Routes.ANALYSIS) },
                    onNewEvaluation = newEvaluation,
                )
            }
        }

        composable(Routes.ANALYSIS) {
            if (requireEvaluation()) {
                AnalysisScreen(
                    category = evaluation.category!!,
                    ahp = evaluation.ahp,
                    ranking = evaluation.ranking,
                    onBack = { navController.popBackStack() },
                    onNewEvaluation = newEvaluation,
                )
            }
        }
    }
}
