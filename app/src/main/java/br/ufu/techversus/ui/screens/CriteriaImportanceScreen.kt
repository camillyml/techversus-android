package br.ufu.techversus.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.ufu.techversus.engine.SaatyScale
import br.ufu.techversus.model.AhpResult
import br.ufu.techversus.ui.components.ConsistencyBadge
import br.ufu.techversus.ui.components.Formatters
import br.ufu.techversus.ui.components.ListContentPadding
import br.ufu.techversus.ui.components.PrimaryButton
import br.ufu.techversus.ui.components.ScreenHeader
import br.ufu.techversus.ui.components.TvCard
import br.ufu.techversus.ui.components.WeightsCard
import br.ufu.techversus.ui.theme.TvColors
import br.ufu.techversus.ui.theme.TvDimens
import br.ufu.techversus.viewmodel.EvaluationUiState
import kotlin.math.roundToInt

private val ThumbSize = 22.dp
private val TickLabelWidth = 20.dp

/**
 * Tela 5 — Importância dos critérios (AHP).
 *
 * As 10 comparações par a par usam um controle de −8 a +8 (escala de Saaty 9…1…9).
 * Pesos e RC são recalculados a cada movimento. Com RC > 0,10 aparece o alerta vermelho
 * e o botão de avançar fica desativado.
 */
@Composable
fun CriteriaImportanceScreen(
    state: EvaluationUiState,
    onBack: () -> Unit,
    onComparisonChange: (index: Int, position: Int) -> Unit,
    onNext: () -> Unit,
) {
    val category = state.category ?: return
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column(Modifier.background(MaterialTheme.colorScheme.background)) {
                ScreenHeader(title = "Importância dos critérios", onBack = onBack)
                Text(
                    text = "Compare os critérios dois a dois. Escala de 1 a 9: 1 = igual importância, " +
                        "9 = extremamente mais importante.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = TvDimens.ScreenPadding, end = TvDimens.ScreenPadding, bottom = 12.dp),
                )
            }
        },
        bottomBar = { ConsistencyPanel(state.ahp, onNext) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = ListContentPadding,
            verticalArrangement = Arrangement.spacedBy(TvDimens.CardSpacing),
        ) {
            itemsIndexed(state.comparisons, key = { _, c -> "${c.leftIndex}-${c.rightIndex}" }) { index, comparison ->
                ComparisonCard(
                    left = category.criteria[comparison.leftIndex].name,
                    right = category.criteria[comparison.rightIndex].name,
                    position = comparison.position,
                    onChange = { onComparisonChange(index, it) },
                )
            }
            item(key = "weights") {
                WeightsCard(
                    title = "Pesos calculados",
                    criteria = category.criteria,
                    ahp = state.ahp,
                    showConsistencyDetails = true,
                )
            }
        }
    }
}

@Composable
private fun ComparisonCard(
    left: String,
    right: String,
    position: Int,
    onChange: (Int) -> Unit,
) {
    val primary = MaterialTheme.colorScheme.primary
    val normal = MaterialTheme.colorScheme.onSurface
    TvCard(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 12.dp)) {
        Row(Modifier.fillMaxWidth()) {
            Text(
                left,
                style = MaterialTheme.typography.titleSmall,
                color = if (position < 0) primary else normal,
                modifier = Modifier.weight(1f),
            )
            Text(
                right,
                style = MaterialTheme.typography.titleSmall,
                color = if (position > 0) primary else normal,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f),
            )
        }
        SaatySlider(
            position = position,
            onChange = onChange,
            accessibilityLabel = "$left versus $right",
        )
        TickLabels()
        Spacer(Modifier.height(6.dp))
        Text(
            text = SaatyScale.label(position),
            style = MaterialTheme.typography.labelMedium,
            color = primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SaatySlider(
    position: Int,
    onChange: (Int) -> Unit,
    accessibilityLabel: String,
) {
    val active = MaterialTheme.colorScheme.primary
    val inactive = MaterialTheme.colorScheme.outline
    val min = SaatyScale.MIN_POSITION.toFloat()
    val max = SaatyScale.MAX_POSITION.toFloat()
    Slider(
        value = position.toFloat(),
        onValueChange = { onChange(it.roundToInt()) },
        valueRange = min..max,
        steps = SaatyScale.MAX_POSITION - SaatyScale.MIN_POSITION - 1,
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = accessibilityLabel
                stateDescription = SaatyScale.label(position)
            },
        thumb = {
            Box(
                Modifier
                    .size(ThumbSize)
                    .clip(CircleShape)
                    .background(active),
            )
        },
        track = { sliderState ->
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(4.dp),
            ) {
                val y = size.height / 2
                val stroke = size.height
                drawLine(inactive, Offset(0f, y), Offset(size.width, y), strokeWidth = stroke, cap = StrokeCap.Round)
                val range = sliderState.valueRange
                val fraction = (sliderState.value - range.start) / (range.endInclusive - range.start)
                val centerX = size.width / 2
                val thumbX = size.width * fraction
                drawLine(active, Offset(centerX, y), Offset(thumbX, y), strokeWidth = stroke, cap = StrokeCap.Round)
            }
        },
    )
}

/** Marcas 9 7 5 3 1 3 5 7 9 alinhadas às posições do controle. */
@Composable
private fun TickLabels() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = (ThumbSize - TickLabelWidth) / 2),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        SaatyScale.TICK_LABELS.forEach { label ->
            Text(
                "$label",
                style = MaterialTheme.typography.labelSmall,
                color = TvColors.TextTertiary,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(TickLabelWidth),
            )
        }
    }
}

/** Painel fixo na base: RC, selo de consistência e botão de avançar. */
@Composable
private fun ConsistencyPanel(ahp: AhpResult?, onNext: () -> Unit) {
    val ok = ahp?.isConsistent == true
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        shadowElevation = 8.dp,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = TvDimens.ScreenPadding, vertical = 14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Razão de Consistência (RC)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = ahp?.let { Formatters.fixed(it.consistencyRatio) } ?: "—",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (ok) MaterialTheme.colorScheme.onSurface else TvColors.Error,
                    )
                }
                ConsistencyBadge(ahp)
            }
            if (!ok) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "Suas comparações se contradizem. Revise os valores.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TvColors.Error,
                )
            }
            Spacer(Modifier.height(12.dp))
            PrimaryButton("Próximo: avaliar produtos", onClick = onNext, enabled = ok)
        }
    }
}
