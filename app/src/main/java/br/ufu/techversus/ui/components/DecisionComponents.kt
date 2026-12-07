package br.ufu.techversus.ui.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.ufu.techversus.model.AhpResult
import br.ufu.techversus.model.Criterion
import br.ufu.techversus.model.Product
import br.ufu.techversus.ui.theme.TvColors
import br.ufu.techversus.ui.theme.TvDimens

/** Selo de consistência do AHP: verde (RC ≤ 0,10) ou vermelho (RC > 0,10). */
@Composable
fun ConsistencyBadge(
    ahp: AhpResult?,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val ok = ahp?.isConsistent == true
    val rc = ahp?.let { Formatters.fixed(it.consistencyRatio) } ?: "—"
    val text = when {
        compact && ok -> "RC $rc · OK"
        compact -> "RC $rc · revisar"
        ok -> "OK, RC ≤ 0,10"
        else -> "Inconsistente, RC > 0,10"
    }
    Pill(
        text = text,
        containerColor = if (ok) TvColors.SuccessContainer else TvColors.ErrorContainer,
        contentColor = if (ok) TvColors.Success else TvColors.Error,
        icon = if (ok) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline,
        modifier = modifier,
    )
}

/**
 * Cartão com os pesos dos critérios em barras (o maior em laranja).
 * Usado na tela de importância (AHP) e no resumo.
 */
@Composable
fun WeightsCard(
    title: String,
    criteria: List<Criterion>,
    ahp: AhpResult?,
    modifier: Modifier = Modifier,
    trailing: @Composable (() -> Unit)? = null,
    showConsistencyDetails: Boolean = false,
) {
    TvCard(modifier = modifier) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            CardTitle(title, Modifier.weight(1f))
            trailing?.invoke()
        }
        Spacer(Modifier.height(14.dp))
        val weights = ahp?.weights.orEmpty()
        val maxIndex = weights.indices.maxByOrNull { weights[it] } ?: -1
        val maxWeight = weights.maxOrNull() ?: 1.0
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            criteria.forEachIndexed { i, c ->
                val w = weights.getOrNull(i) ?: 0.0
                LabeledBar(
                    label = c.name,
                    // A barra do maior peso ocupa ~45% da largura, como no protótipo.
                    fraction = if (maxWeight > 0) (w / maxWeight * 0.45).toFloat() else 0f,
                    valueText = Formatters.percent(w),
                    highlight = i == maxIndex,
                )
            }
        }
        if (showConsistencyDetails && ahp != null) {
            Spacer(Modifier.height(14.dp))
            Text(
                text = "λmax = ${Formatters.fixed(ahp.lambdaMax, 3)} · IC = ${Formatters.fixed(ahp.consistencyIndex, 3)} · " +
                    "IR = ${Formatters.fixed(ahp.randomIndex, 2)}",
                style = MaterialTheme.typography.labelSmall,
                color = TvColors.TextTertiary,
            )
        }
    }
}

/** Foto do produto ou ilustração padrão ("Foto do produto") quando não há imageUrl. */
@Composable
fun ProductPhoto(
    product: Product,
    categoryIconKey: String,
    modifier: Modifier = Modifier,
    height: Dp = 180.dp,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(TvDimens.CardRadius))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        if (product.imageUrl.isNotBlank()) {
            RemoteImage(product.imageUrl, contentDescription = "Foto de ${product.name}", modifier = Modifier.fillMaxSize())
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = categoryIcon(categoryIconKey),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(56.dp),
                )
                Spacer(Modifier.height(8.dp))
                Text("Foto do produto", style = MaterialTheme.typography.labelSmall, color = TvColors.TextTertiary)
            }
        }
    }
}

/** Miniatura do produto na lista: foto (se houver) ou ícone da categoria. */
@Composable
fun ProductThumb(product: Product, categoryIconKey: String, modifier: Modifier = Modifier) {
    if (product.imageUrl.isNotBlank()) {
        RemoteImage(
            url = product.imageUrl,
            contentDescription = null,
            modifier = modifier
                .size(48.dp)
                .clip(RoundedCornerShape(TvDimens.ControlRadius)),
        )
    } else {
        IconTile(categoryIcon(categoryIconKey), modifier = modifier)
    }
}

/** Número da posição no ranking dentro de um círculo. */
@Composable
fun PositionBadge(position: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        Text("$position", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
    }
}

/**
 * Logotipo: círculo com contorno laranja e um "V" de dois traços (laranja e azul).
 * [progress] de 0 a 1 desenha os traços aos poucos (animação da abertura).
 */
@Composable
fun AppLogo(modifier: Modifier = Modifier, progress: Float = 1f) {
    val ring = MaterialTheme.colorScheme.primary
    val left = MaterialTheme.colorScheme.primary
    val right = MaterialTheme.colorScheme.secondary
    val fill = MaterialTheme.colorScheme.surface
    Canvas(modifier.semantics { contentDescription = "Logotipo TechVersus" }) {
        val d = size.minDimension
        val center = Offset(size.width / 2, size.height / 2)
        val ringWidth = d * 0.028f
        drawCircle(color = fill, radius = d / 2 - ringWidth / 2, center = center)
        drawCircle(color = ring, radius = d / 2 - ringWidth / 2, center = center, style = Stroke(width = ringWidth))

        val origin = Offset(center.x - d / 2, center.y - d / 2)
        val topLeft = origin + Offset(d * 0.27f, d * 0.31f)
        val bottom = origin + Offset(d * 0.5f, d * 0.70f)
        val topRight = origin + Offset(d * 0.73f, d * 0.31f)
        val stroke = d * 0.085f

        val leftProgress = (progress * 2f).coerceIn(0f, 1f)
        val rightProgress = (progress * 2f - 1f).coerceIn(0f, 1f)
        if (leftProgress > 0f) {
            drawLine(left, topLeft, lerp(topLeft, bottom, leftProgress), strokeWidth = stroke, cap = StrokeCap.Round)
        }
        if (rightProgress > 0f) {
            drawLine(right, bottom, lerp(bottom, topRight, rightProgress), strokeWidth = stroke, cap = StrokeCap.Round)
        }
    }
}

private fun lerp(a: Offset, b: Offset, t: Float) = Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)

/** Espaçamento vertical padrão entre o conteúdo e as bordas da lista. */
val ListContentPadding = androidx.compose.foundation.layout.PaddingValues(
    start = TvDimens.ScreenPadding,
    end = TvDimens.ScreenPadding,
    top = 4.dp,
    bottom = 16.dp,
)

/** Linha de tabela com colunas de pesos definidos. */
@Composable
fun TableRow(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}
