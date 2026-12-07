package br.ufu.techversus.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufu.techversus.ui.components.AppLogo
import br.ufu.techversus.ui.components.ValueBar
import kotlinx.coroutines.launch

/**
 * Tela 1 — Abertura: o logotipo cresce e o "V" é desenhado, o nome aparece e a barra
 * da base enche em ~2 s. Ao terminar, segue para as categorias.
 */
@Composable
fun SplashScreen(
    onFinished: () -> Unit,
    durationMillis: Int = 2_000,
) {
    val currentOnFinished = rememberUpdatedState(onFinished)
    val scale = remember { Animatable(0.7f) }
    val draw = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { scale.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessLow)) }
        launch { draw.animateTo(1f, tween(durationMillis = 900, easing = FastOutSlowInEasing)) }
        launch { textAlpha.animateTo(1f, tween(durationMillis = 500, delayMillis = 450)) }
        progress.animateTo(1f, tween(durationMillis = durationMillis, easing = LinearEasing))
        currentOnFinished.value()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AppLogo(
                modifier = Modifier
                    .size(108.dp)
                    .scale(scale.value),
                progress = draw.value,
            )
            Spacer(Modifier.height(28.dp))
            Text(
                text = "TechVersus",
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold, fontSize = 34.sp),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.alpha(textAlpha.value),
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Avaliação Multicritério AHP-TOPSIS",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.alpha(textAlpha.value),
            )
        }
        ValueBar(
            fraction = progress.value,
            color = MaterialTheme.colorScheme.primary,
            height = 3.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 48.dp)
                .width(120.dp),
        )
    }
}
