package br.ufu.techversus.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.ufu.techversus.model.Category
import br.ufu.techversus.model.TipoCriterio
import br.ufu.techversus.ui.components.BottomActions
import br.ufu.techversus.ui.components.CardTitle
import br.ufu.techversus.ui.components.ConsistencyBadge
import br.ufu.techversus.ui.components.Formatters
import br.ufu.techversus.ui.components.PrimaryButton
import br.ufu.techversus.ui.components.ScreenHeader
import br.ufu.techversus.ui.components.TableRow
import br.ufu.techversus.ui.components.TvCard
import br.ufu.techversus.ui.components.WeightsCard
import br.ufu.techversus.ui.theme.TvColors
import br.ufu.techversus.ui.theme.TvDimens
import br.ufu.techversus.viewmodel.EvaluationUiState

/** Peso da coluna com o nome do produto nas tabelas (as demais têm peso 1). */
internal const val NAME_COLUMN_WEIGHT = 1.45f

/** Tela 7 — Resumo: pesos dos critérios, matriz de decisão e botão "Processar ranking". */
@Composable
fun SummaryScreen(
    state: EvaluationUiState,
    onBack: () -> Unit,
    onProcess: () -> Unit,
) {
    val category = state.category ?: return
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { ScreenHeader("Resumo da avaliação", subtitle = "Confira os dados antes de processar", onBack = onBack) },
        bottomBar = {
            BottomActions {
                PrimaryButton(
                    "Processar ranking",
                    onClick = onProcess,
                    enabled = state.isConsistent && state.allValuesValid,
                )
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = TvDimens.ScreenPadding, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(TvDimens.CardSpacing),
        ) {
            WeightsCard(
                title = "Pesos dos critérios",
                criteria = category.criteria,
                ahp = state.ahp,
                trailing = { ConsistencyBadge(state.ahp, compact = true) },
            )
            DecisionMatrixCard(category, state.values)
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun DecisionMatrixCard(category: Category, values: List<List<Double?>>) {
    TvCard {
        CardTitle("Matriz de decisão")
        Spacer(Modifier.height(10.dp))
        // Cabeçalho: nome curto, unidade e seta (↑ benefício, ↓ custo)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Spacer(Modifier.weight(NAME_COLUMN_WEIGHT))
            category.criteria.forEach { c ->
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(c.shortName, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                    Text(c.unitShort, style = MaterialTheme.typography.labelSmall, color = TvColors.TextTertiary, maxLines = 1)
                    TypeArrow(c.type)
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        category.products.forEachIndexed { pi, product ->
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            TableRow {
                NameCell(product.name)
                category.criteria.forEachIndexed { ci, c ->
                    ValueCell(
                        text = values.getOrNull(pi)?.getOrNull(ci)?.let { Formatters.number(it, c.decimals) } ?: "—",
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            LegendItem(Icons.Filled.ArrowUpward, TvColors.Primary, "Benefício: maior é melhor")
            Spacer(Modifier.width(14.dp))
            LegendItem(Icons.Filled.ArrowDownward, TvColors.Secondary, "Custo: menor é melhor")
        }
    }
}

@Composable
internal fun TypeArrow(type: TipoCriterio) {
    val benefit = type == TipoCriterio.BENEFICIO
    Icon(
        imageVector = if (benefit) Icons.Filled.ArrowUpward else Icons.Filled.ArrowDownward,
        contentDescription = if (benefit) "Benefício" else "Custo",
        tint = if (benefit) TvColors.Primary else TvColors.Secondary,
        modifier = Modifier
            .padding(top = 2.dp)
            .size(12.dp),
    )
}

@Composable
private fun LegendItem(icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(12.dp))
        Spacer(Modifier.width(4.dp))
        Text(text, style = MaterialTheme.typography.labelSmall, color = TvColors.TextTertiary)
    }
}

@Composable
internal fun RowScope.NameCell(text: String, color: Color = MaterialTheme.colorScheme.onSurface) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(NAME_COLUMN_WEIGHT),
    )
}

@Composable
internal fun RowScope.ValueCell(text: String, color: Color = MaterialTheme.colorScheme.onSurface) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = color,
        textAlign = TextAlign.Center,
        maxLines = 1,
        modifier = Modifier.weight(1f),
    )
}
