package br.ufu.techversus.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp

private val TechVersusColorScheme = darkColorScheme(
    primary = TvColors.Primary,
    onPrimary = TvColors.OnPrimary,
    primaryContainer = TvColors.PrimaryContainer,
    onPrimaryContainer = TvColors.Primary,
    secondary = TvColors.Secondary,
    onSecondary = TvColors.Background,
    secondaryContainer = TvColors.SecondaryContainer,
    onSecondaryContainer = TvColors.OnSecondaryContainer,
    tertiary = TvColors.Success,
    background = TvColors.Background,
    onBackground = TvColors.OnSurface,
    surface = TvColors.Surface,
    onSurface = TvColors.OnSurface,
    surfaceVariant = TvColors.SurfaceVariant,
    onSurfaceVariant = TvColors.OnSurfaceVariant,
    surfaceContainerLowest = TvColors.Background,
    surfaceContainerLow = TvColors.Surface,
    surfaceContainer = TvColors.Surface,
    surfaceContainerHigh = TvColors.SurfaceVariant,
    surfaceContainerHighest = TvColors.SurfaceVariant,
    outline = TvColors.Outline,
    outlineVariant = TvColors.SurfaceVariant,
    error = TvColors.Error,
    errorContainer = TvColors.ErrorContainer,
    onError = TvColors.Background,
    onErrorContainer = TvColors.Error,
)

/** Medidas do guia de estilos (dp). */
object TvDimens {
    val ScreenPadding = 16.dp
    val CardSpacing = 12.dp
    val CardRadius = 20.dp
    val ButtonHeight = 56.dp
    val ControlRadius = 14.dp
    val MinTouch = 44.dp
}

private val TechVersusShapes = Shapes(
    small = RoundedCornerShape(TvDimens.ControlRadius),
    medium = RoundedCornerShape(TvDimens.CardRadius),
    large = RoundedCornerShape(24.dp),
)

/** Tema do app (somente escuro, como no protótipo). */
@Composable
fun TechVersusTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TechVersusColorScheme,
        typography = remember { techVersusTypography() },
        shapes = TechVersusShapes,
        content = content,
    )
}
