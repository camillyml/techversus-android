package br.ufu.techversus.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.ufu.techversus.model.Category
import br.ufu.techversus.model.Product
import br.ufu.techversus.ui.components.BottomActions
import br.ufu.techversus.ui.components.ListContentPadding
import br.ufu.techversus.ui.components.PrimaryButton
import br.ufu.techversus.ui.components.ProductThumb
import br.ufu.techversus.ui.components.ScreenHeader
import br.ufu.techversus.ui.components.TvCard
import br.ufu.techversus.ui.theme.TvColors
import br.ufu.techversus.ui.theme.TvDimens

/** Tela 3 — Produtos da categoria, com o botão fixo "Iniciar avaliação". */
@Composable
fun ProductsScreen(
    category: Category,
    onBack: () -> Unit,
    onProductClick: (String) -> Unit,
    onStartEvaluation: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ScreenHeader(title = category.name, subtitle = "Escolha um produto para ver os detalhes", onBack = onBack)
        },
        bottomBar = {
            BottomActions { PrimaryButton("Iniciar avaliação", onClick = onStartEvaluation) }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = ListContentPadding,
            verticalArrangement = Arrangement.spacedBy(TvDimens.CardSpacing),
        ) {
            items(category.products, key = { it.id }) { product ->
                ProductCard(product, category.icon, onClick = { onProductClick(product.id) })
            }
        }
    }
}

@Composable
private fun ProductCard(product: Product, categoryIconKey: String, onClick: () -> Unit) {
    TvCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProductThumb(product, categoryIconKey)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(product.displayName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                if (product.summary.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(product.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (product.highlights.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(product.highlights, style = MaterialTheme.typography.labelSmall, color = TvColors.TextTertiary)
                }
            }
        }
    }
}
