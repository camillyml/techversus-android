package br.ufu.techversus.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.ufu.techversus.model.Criterion
import br.ufu.techversus.model.Product
import br.ufu.techversus.model.TipoCriterio
import br.ufu.techversus.ui.components.BottomActions
import br.ufu.techversus.ui.components.Formatters
import br.ufu.techversus.ui.components.ListContentPadding
import br.ufu.techversus.ui.components.Pill
import br.ufu.techversus.ui.components.PrimaryButton
import br.ufu.techversus.ui.components.ScreenHeader
import br.ufu.techversus.ui.components.TvCard
import br.ufu.techversus.ui.components.ValueBar
import br.ufu.techversus.ui.theme.TvColors
import br.ufu.techversus.ui.theme.TvDimens
import br.ufu.techversus.viewmodel.EvaluationUiState

/**
 * Tela 6 — Valores dos produtos, um critério por vez ("Critério 1 de 5" … "5 de 5").
 * Os valores vêm da base de dados e podem ser conferidos ou alterados (campo ou botões − / +).
 */
@Composable
fun ProductValuesScreen(
    state: EvaluationUiState,
    criterionIndex: Int,
    onBack: () -> Unit,
    onValueChange: (productIndex: Int, criterionIndex: Int, value: Double?) -> Unit,
    onStep: (productIndex: Int, criterionIndex: Int, direction: Int) -> Unit,
    onNext: () -> Unit,
) {
    val category = state.category ?: return
    val criterion = category.criteria.getOrNull(criterionIndex) ?: return
    val total = category.criteria.size
    val isLast = criterionIndex == total - 1
    val title = if (criterion.unit.isBlank()) criterion.name else "${criterion.name} (${criterion.unit})"

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column(Modifier.background(MaterialTheme.colorScheme.background)) {
                ScreenHeader(title = title, subtitle = criterion.description, onBack = onBack)
                Column(Modifier.padding(start = TvDimens.ScreenPadding, end = TvDimens.ScreenPadding, bottom = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Critério ${criterionIndex + 1} de $total",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        CriterionTypeTag(criterion.type)
                    }
                    Spacer(Modifier.height(10.dp))
                    ValueBar(
                        fraction = (criterionIndex + 1f) / total,
                        color = MaterialTheme.colorScheme.primary,
                        height = 6.dp,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        },
        bottomBar = {
            BottomActions {
                PrimaryButton(
                    text = if (isLast) "Ver resumo" else "Próximo critério",
                    onClick = onNext,
                    enabled = state.isCriterionValid(criterionIndex),
                )
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = ListContentPadding,
            verticalArrangement = Arrangement.spacedBy(TvDimens.CardSpacing),
        ) {
            itemsIndexed(category.products, key = { _, p -> "${criterion.id}-${p.id}" }) { productIndex, product ->
                ProductValueCard(
                    product = product,
                    criterion = criterion,
                    value = state.values.getOrNull(productIndex)?.getOrNull(criterionIndex),
                    onValueChange = { onValueChange(productIndex, criterionIndex, it) },
                    onMinus = { onStep(productIndex, criterionIndex, -1) },
                    onPlus = { onStep(productIndex, criterionIndex, +1) },
                )
            }
        }
    }
}

/** Etiqueta azul (custo, menor é melhor) ou laranja (benefício, maior é melhor). */
@Composable
fun CriterionTypeTag(type: TipoCriterio, modifier: Modifier = Modifier) {
    if (type == TipoCriterio.CUSTO) {
        Pill(
            "Custo · menor é melhor",
            containerColor = TvColors.SecondaryContainer,
            contentColor = TvColors.OnSecondaryContainer,
            icon = Icons.Filled.ArrowDownward,
            modifier = modifier,
        )
    } else {
        Pill(
            "Benefício · maior é melhor",
            containerColor = TvColors.PrimaryContainer,
            contentColor = TvColors.Primary,
            icon = Icons.Filled.ArrowUpward,
            modifier = modifier,
        )
    }
}

@Composable
private fun ProductValueCard(
    product: Product,
    criterion: Criterion,
    value: Double?,
    onValueChange: (Double?) -> Unit,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
) {
    TvCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(product.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                if (product.subtitle.isNotBlank()) {
                    Text(product.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            StepButton(Icons.Filled.Remove, "Diminuir ${criterion.name} de ${product.name}", onMinus)
            Spacer(Modifier.width(8.dp))
            ValueField(criterion = criterion, value = value, onValueChange = onValueChange, productName = product.name)
            Spacer(Modifier.width(8.dp))
            StepButton(Icons.Filled.Add, "Aumentar ${criterion.name} de ${product.name}", onPlus)
        }
    }
}

@Composable
private fun StepButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    FilledTonalIconButton(
        onClick = onClick,
        modifier = Modifier.size(TvDimens.MinTouch),
        shape = RoundedCornerShape(TvDimens.ControlRadius),
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        Icon(icon, contentDescription = description)
    }
}

/**
 * Campo numérico. Guarda o texto digitado localmente e só o reescreve quando o valor
 * muda por fora (botões − / +), para não atrapalhar a digitação.
 */
@Composable
private fun ValueField(
    criterion: Criterion,
    value: Double?,
    onValueChange: (Double?) -> Unit,
    productName: String,
) {
    var text by remember { mutableStateOf(Formatters.inputValue(criterion, value)) }
    LaunchedEffect(value) {
        if (Formatters.parseInput(text, criterion.decimals) != value) {
            text = Formatters.inputValue(criterion, value)
        }
    }
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val invalid = value == null
    val borderColor = when {
        invalid -> TvColors.Error
        focused -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outline
    }
    val shape = RoundedCornerShape(TvDimens.ControlRadius)
    BasicTextField(
        value = text,
        onValueChange = { newText ->
            text = newText
            onValueChange(Formatters.parseInput(newText, criterion.decimals))
        },
        singleLine = true,
        textStyle = MaterialTheme.typography.titleMedium.copy(
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        ),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = KeyboardOptions(
            keyboardType = if (criterion.decimals > 0) KeyboardType.Decimal else KeyboardType.Number,
            imeAction = ImeAction.Done,
        ),
        interactionSource = interaction,
        modifier = Modifier
            .width(92.dp)
            .height(TvDimens.MinTouch)
            .semantics { contentDescription = "${criterion.name} de $productName" },
        decorationBox = { inner ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .background(MaterialTheme.colorScheme.background)
                    .border(1.dp, borderColor, shape)
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) { inner() }
        },
    )
}
