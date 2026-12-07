package br.ufu.techversus.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.ufu.techversus.model.AhpResult
import br.ufu.techversus.model.Category
import br.ufu.techversus.model.TopsisResult
import br.ufu.techversus.ui.components.BottomActions
import br.ufu.techversus.ui.components.CardTitle
import br.ufu.techversus.ui.components.ConsistencyBadge
import br.ufu.techversus.ui.components.Formatters
import br.ufu.techversus.ui.components.LabeledBar
import br.ufu.techversus.ui.components.PrimaryButton
import br.ufu.techversus.ui.components.ScreenHeader
import br.ufu.techversus.ui.components.TableRow
import br.ufu.techversus.ui.components.TvCard
import br.ufu.techversus.ui.components.WeightsCard
import br.ufu.techversus.ui.theme.TvColors
import br.ufu.techversus.ui.theme.TvDimens
import br.ufu.techversus.viewmodel.RankingState

/**
 * Tela 9 — Análise detalhada: matriz normalizada (r) e ponderada (v) com as soluções ideais A+ e A−,
 * CCi por produto e o resumo do AHP (pesos, λmax, IC, IR e RC).
 */
@Composable
fun AnalysisScreen(
    category: Category,
    ahp: AhpResult?,
    ranking: RankingState,
    onBack: () -> Unit,
    onNewEvaluation: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { ScreenHeader("Análise detalhada", subtitle = "Cálculos finais do TOPSIS", onBack = onBack) },
        bottomBar = { BottomActions { PrimaryButton("Nova avaliação", onClick = onNewEvaluation) } },
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when (ranking) {
                is RankingState.Success -> AnalysisContent(category, ahp, ranking.result)
                is RankingState.Error -> ErrorContent(ranking.message, onRetry = onBack, actionText = "Voltar")
                else -> LoadingContent("Calculando…")
            }
        }
    }
}

@Composable
private fun AnalysisContent(category: Category, ahp: AhpResult?, result: TopsisResult) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = TvDimens.ScreenPadding, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(TvDimens.CardSpacing),
    ) {
        MatrixCard(category, result)
        ClosenessCard(result)
        if (ahp != null) {
            WeightsCard(
                title = "Pesos do AHP",
                criteria = category.criteria,
                ahp = ahp,
                trailing = { ConsistencyBadge(ahp, compact = true) },
            )
            ConsistencyCard(ahp)
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun MatrixCard(category: Category, result: TopsisResult) {
    var weighted by rememberSaveable { mutableStateOf(true) }
    val matrix = if (weighted) result.weightedMatrix else result.normalizedMatrix
    TvCard {
        CardTitle(if (weighted) "Matriz normalizada ponderada" else "Matriz normalizada")
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MatrixToggle("Ponderada (v)", selected = weighted) { weighted = true }
            MatrixToggle("Normalizada (r)", selected = !weighted) { weighted = false }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.weight(NAME_COLUMN_WEIGHT))
            category.criteria.forEach { c ->
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(c.shortName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    TypeArrow(c.type)
                }
            }
        }
        result.results.forEachIndexed { i, r ->
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            TableRow {
                NameCell(r.product.name)
                matrix[i].forEach { ValueCell(Formatters.fixed(it)) }
            }
        }
        if (weighted) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            TableRow {
                NameCell("A+ (ideal)", color = TvColors.Primary)
                result.idealPositive.forEach { ValueCell(Formatters.fixed(it), color = TvColors.Primary) }
            }
            TableRow {
                NameCell("A− (anti-ideal)", color = TvColors.Secondary)
                result.idealNegative.forEach { ValueCell(Formatters.fixed(it), color = TvColors.Secondary) }
            }
        }
    }
}

@Composable
private fun MatrixToggle(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            selectedContainerColor = TvColors.PrimaryContainer,
            selectedLabelColor = TvColors.Primary,
        ),
        border = null,
    )
}

@Composable
private fun ClosenessCard(result: TopsisResult) {
    TvCard {
        CardTitle("CCi por produto")
        Spacer(Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            result.ranking.forEach { r ->
                LabeledBar(
                    label = r.product.name,
                    fraction = r.closenessCoefficient.toFloat(),
                    valueText = Formatters.fixed(r.closenessCoefficient),
                    highlight = r.rankPosition == 1,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "CCi = d− / (d+ + d−). Quanto mais perto de 1, mais perto da solução ideal.",
            style = MaterialTheme.typography.labelSmall,
            color = TvColors.TextTertiary,
        )
    }
}

@Composable
private fun ConsistencyCard(ahp: AhpResult) {
    TvCard {
        CardTitle("Consistência do AHP")
        Spacer(Modifier.height(6.dp))
        ConsistencyLine("Autovalor máximo (λmax)", Formatters.fixed(ahp.lambdaMax, 3))
        ConsistencyLine("Índice de Consistência (IC)", Formatters.fixed(ahp.consistencyIndex, 3))
        ConsistencyLine("Índice Aleatório (IR)", Formatters.fixed(ahp.randomIndex, 2))
        ConsistencyLine("Razão de Consistência (RC)", Formatters.fixed(ahp.consistencyRatio, 3))
    }
}

@Composable
private fun ConsistencyLine(label: String, value: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
    }
}
