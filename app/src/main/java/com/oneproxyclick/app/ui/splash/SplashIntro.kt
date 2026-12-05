package com.oneproxyclick.app.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.oneproxyclick.app.R
import com.oneproxyclick.app.ui.theme.OpcColors

/** Overlay only: AppRoot is already composed and the tunnel can initialize underneath. */
@Composable
fun SplashIntro(playAnimation: Boolean, onFinished: () -> Unit) {
    val finished = rememberUpdatedState(onFinished)
    val arrival = remember { Animatable(0f) }
    val pulse = remember { Animatable(1f) }
    val opacity = remember { Animatable(1f) }
    val ring = remember {
        PathParser().parsePathString("M54,30a24,24 0,1 1,0 48a24,24 0,1 1,0 -48z").toPath()
    }
    val request = remember {
        PathParser().parsePathString("M42,47h18v-6l10,9 -10,9v-6H42z").toPath()
    }
    val response = remember {
        PathParser().parsePathString("M66,61H48v6l-10,-9 10,-9v6h18z").toPath()
    }
    val appName = stringResource(R.string.app_name)

    LaunchedEffect(playAnimation) {
        // Keep the initial ring still until the Android 12+ system splash is removed.
        if (!playAnimation) return@LaunchedEffect
        // 830 ms of motion + 250 ms fade at the default system animation scale.
        arrival.animateTo(1f, tween(550, easing = FastOutSlowInEasing))
        pulse.animateTo(1.06f, tween(120))
        pulse.animateTo(1f, tween(160))
        opacity.animateTo(0f, tween(250))
        finished.value()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = opacity.value }
            .background(OpcColors.Background)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClickLabel = stringResource(R.string.splash_skip),
                onClick = { finished.value() },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(288.dp).semantics { contentDescription = appName }) {
            scale(size.width / 108f, size.height / 108f, pivot = Offset.Zero) {
                scale(pulse.value, pivot = Offset(54f, 54f)) {
                    drawPath(ring, OpcColors.Orange, style = Stroke(width = 5f))
                }
                val offset = 70f * (1f - arrival.value)
                translate(left = -offset) {
                    drawPath(request, OpcColors.Text, alpha = arrival.value)
                }
                translate(left = offset) {
                    drawPath(response, OpcColors.Green, alpha = arrival.value)
                }
            }
        }
    }
}
