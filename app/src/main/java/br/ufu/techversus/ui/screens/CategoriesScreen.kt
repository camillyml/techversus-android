package br.ufu.techversus.ui.screens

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.ufu.techversus.model.Catalog
import br.ufu.techversus.model.Category
import br.ufu.techversus.model.DataOrigin
import br.ufu.techversus.ui.components.IconTile
import br.ufu.techversus.ui.components.Pill
import br.ufu.techversus.ui.components.PrimaryButton
import br.ufu.techversus.ui.components.TvCard
import br.ufu.techversus.ui.components.categoryIcon
import br.ufu.techversus.ui.theme.TvColors
import br.ufu.techversus.ui.theme.TvDimens
import br.ufu.techversus.viewmodel.CatalogUiState

/** Tela 2 — Categorias: cards com ícone, nome, descrição e etiqueta do domínio. */
@Composable
fun CategoriesScreen(
    state: CatalogUiState,
    onCategoryClick: (String) -> Unit,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        Column(Modifier.padding(start = TvDimens.ScreenPadding, end = TvDimens.ScreenPadding, top = 40.dp, bottom = 20.dp)) {
            Text(
                text = "Selecione a categoria",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Escolha o tipo de produto que você quer comparar.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        when (state) {
            CatalogUiState.Loading -> LoadingContent("Carregando categorias…")
            is CatalogUiState.Error -> ErrorContent(state.message, onRetry)
            is CatalogUiState.Success -> CategoryList(state.catalog, onCategoryClick)
        }
    }
}

@Composable
private fun CategoryList(catalog: Catalog, onCategoryClick: (String) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(start = TvDimens.ScreenPadding, end = TvDimens.ScreenPadding, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(TvDimens.CardSpacing),
        modifier = Modifier.navigationBarsPadding(),
    ) {
        items(catalog.categories, key = { it.id }) { category ->
            CategoryCard(category, onClick = { onCategoryClick(category.id) })
        }
        item { DataOriginNote(catalog) }
    }
}

@Composable
private fun CategoryCard(category: Category, onClick: () -> Unit) {
    TvCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconTile(categoryIcon(category.icon), size = 44.dp, iconSize = 22.dp, circle = true)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(category.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                if (category.description.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        category.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (category.tag.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Pill(category.tag, containerColor = TvColors.PrimaryContainer, contentColor = TvColors.Primary)
                }
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Abrir ${category.name}",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Mostra de onde vieram os dados (útil na demonstração da integração com a base remota). */
@Composable
private fun DataOriginNote(catalog: Catalog) {
    val remote = catalog.origin == DataOrigin.FIREBASE
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = if (remote) Icons.Outlined.CloudDone else Icons.Outlined.CloudOff,
            contentDescription = null,
            tint = if (remote) TvColors.Success else TvColors.TextTertiary,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                text = if (remote) "Dados carregados do Firebase (Cloud Firestore)" else "Usando os dados locais do app",
                style = MaterialTheme.typography.labelMedium,
                color = TvColors.TextTertiary,
            )
            if (!remote && catalog.fallbackReason != null) {
                Text(
                    text = catalog.fallbackReason,
                    style = MaterialTheme.typography.labelSmall,
                    color = TvColors.TextTertiary,
                    maxLines = 2,
                )
            }
        }
    }
}

@Composable
internal fun LoadingContent(message: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(16.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
internal fun ErrorContent(message: String, onRetry: (() -> Unit)?, modifier: Modifier = Modifier, actionText: String = "Tentar novamente") {
    Box(
        modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (onRetry != null) {
                Spacer(Modifier.height(20.dp))
                PrimaryButton(actionText, onClick = onRetry)
            }
        }
    }
}
