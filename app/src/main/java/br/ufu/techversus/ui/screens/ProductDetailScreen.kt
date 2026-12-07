package br.ufu.techversus.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.ufu.techversus.model.Category
import br.ufu.techversus.model.Product
import br.ufu.techversus.ui.components.Formatters
import br.ufu.techversus.ui.components.ProductPhoto
import br.ufu.techversus.ui.components.ScreenHeader
import br.ufu.techversus.ui.components.TvCard
import br.ufu.techversus.ui.components.criterionIcon
import br.ufu.techversus.ui.theme.TvColors
import br.ufu.techversus.ui.theme.TvDimens

/** Tela 4 — Detalhes do produto: foto, nome, modelo, fabricante, valores nos critérios e descrição. */
@Composable
fun ProductDetailScreen(
    category: Category,
    product: Product,
    onBack: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { ScreenHeader(title = product.name, onBack = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = TvDimens.ScreenPadding, vertical = 4.dp),
        ) {
            ProductPhoto(product, category.icon)
            Spacer(Modifier.height(20.dp))
            Text(product.displayName, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                if (product.model.isNotBlank()) LabeledValue("Modelo", product.model)
                if (product.manufacturer.isNotBlank()) LabeledValue("Fabricante", product.manufacturer)
            }
            Spacer(Modifier.height(20.dp))
            TvCard {
                Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    category.criteria.forEach { criterion ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                criterionIcon(criterion.icon),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                criterion.fullName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                Formatters.criterionValue(criterion, product.values[criterion.id]),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
            if (product.description.isNotBlank()) {
                Spacer(Modifier.height(20.dp))
                Text(product.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun LabeledValue(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TvColors.TextTertiary)
        Spacer(Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}
