package br.ufu.techversus.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import br.ufu.techversus.model.DecisionResult
import br.ufu.techversus.ui.components.BottomActions
import br.ufu.techversus.ui.components.Formatters
import br.ufu.techversus.ui.components.Pill
import br.ufu.techversus.ui.components.PositionBadge
import br.ufu.techversus.ui.components.PrimaryButton
import br.ufu.techversus.ui.components.ScreenHeader
import br.ufu.techversus.ui.components.SecondaryButton
import br.ufu.techversus.ui.components.TvCard
import br.ufu.techversus.ui.theme.TvColors
import br.ufu.techversus.ui.theme.TvDimens
import br.ufu.techversus.viewmodel.RankingState

/**
 * Tela 8 — Ranking TOPSIS: cartão laranja de destaque para a melhor opção (troféu, CCi, d+ e d−)
 * e a lista das demais posições.
 */
@Composable
fun RankingScreen(
    ranking: RankingState,
    onBack: () -> Unit,
    onShowAnalysis: () -> Unit,
    onNewEvaluation: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { ScreenHeader("Ranking", subtitle = "Solução ideal vs. anti-ideal", onBack = onBack) },
        bottomBar = {
            if (ranking is RankingState.Success) {
                BottomActions {
                    PrimaryButton("Ver análise detalhada", onClick = onShowAnalysis)
                    SecondaryButton("Nova avaliação", onClick = onNewEvaluation)
                }
            }
        },
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when (ranking) {
                RankingState.Idle, RankingState.Processing -> LoadingContent("Calculando o ranking…")
                is RankingState.Error -> ErrorContent(ranking.message, onRetry = onBack, actionText = "Voltar")
                is RankingState.Success -> RankingList(ranking.result.ranking)
            }
        }
    }
}

@Composable
private fun RankingList(ranking: List<DecisionResult>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = TvDimens.ScreenPadding, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(TvDimens.CardSpacing),
    ) {
        ranking.firstOrNull()?.let { WinnerCard(it) }
        ranking.drop(1).forEach { RankingRow(it) }
        Spacer(Modifier.height(8.dp))
    }
}

/** Destaque gráfico da melhor opção. */
@Composable
private fun WinnerCard(result: DecisionResult) {
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val shape = RoundedCornerShape(TvDimens.CardRadius)
    Surface(
        color = MaterialTheme.colorScheme.primary,
        contentColor = onPrimary,
        shape = shape,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 18.dp, shape = shape, ambientColor = TvColors.Primary, spotColor = TvColors.Primary)
            .semantics(mergeDescendants = true) {
                contentDescription = "Melhor opção: ${result.product.name}, CCi ${Formatters.fixed(result.closenessCoefficient)}"
            },
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(onPrimary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.EmojiEvents, contentDescription = null, tint = TvColors.Primary, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(10.dp))
                Pill("Melhor opção", containerColor = onPrimary, contentColor = TvColors.Primary)
            }
            Spacer(Modifier.height(14.dp))
            Text(result.product.name, style = MaterialTheme.typography.titleLarge.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold))
            if (result.product.subtitle.isNotBlank()) {
                Text(result.product.subtitle, style = MaterialTheme.typography.bodySmall, color = onPrimary.copy(alpha = 0.8f))
            }
            Spacer(Modifier.height(12.dp))
            Text("CCi", style = MaterialTheme.typography.labelMedium, color = onPrimary.copy(alpha = 0.8f))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    Formatters.fixed(result.closenessCoefficient),
                    style = MaterialTheme.typography.displayMedium,
                    modifier = Modifier.weight(1f),
                )
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    DistanceChip("d+ ${Formatters.fixed(result.distanceToIdeal)}")
                    DistanceChip("d− ${Formatters.fixed(result.distanceToAntiIdeal)}")
                }
            }
        }
    }
}

@Composable
private fun DistanceChip(text: String) {
    Pill(text, containerColor = Color.Black.copy(alpha = 0.10f), contentColor = MaterialTheme.colorScheme.onPrimary)
}

@Composable
private fun RankingRow(result: DecisionResult) {
    TvCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PositionBadge(result.rankPosition)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(result.product.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    "d+ ${Formatters.fixed(result.distanceToIdeal)} · d− ${Formatters.fixed(result.distanceToAntiIdeal)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    Formatters.fixed(result.closenessCoefficient),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text("CCi", style = MaterialTheme.typography.labelSmall, color = TvColors.TextTertiary)
            }
        }
    }
}
