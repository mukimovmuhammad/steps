package com.steps.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import kotlin.math.roundToInt

@Composable
fun AnimatedCounter(
    target: Int,
    modifier: Modifier = Modifier,
    style: TextStyle
) {
    val current = remember { Animatable(0f) }

    LaunchedEffect(target) {
        current.animateTo(
            targetValue = target.toFloat(),
            animationSpec = tween(
                durationMillis = 900,
                easing = FastOutSlowInEasing
            )
        )
    }

    Text(
        text = current.value.roundToInt().toString(),
        style = style,
        textAlign = TextAlign.Center,
        modifier = modifier
    )
}
