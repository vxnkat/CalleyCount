package com.vxnkat.calleycount.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/** Every animation in the app runs at 0.5x duration, so it feels quick. */
object Motion {
    const val SPEED = 0.5f
    fun ms(base: Int): Int = (base * SPEED).toInt().coerceAtLeast(60)
}

fun <T> mtween(base: Int): TweenSpec<T> = tween(durationMillis = Motion.ms(base), easing = FastOutSlowInEasing)

/** Fades and slides a screen up when it first appears. */
@Composable
fun Modifier.popIn(): Modifier {
    val p = remember { Animatable(0f) }
    LaunchedEffect(Unit) { p.animateTo(1f, mtween(300)) }
    return this.graphicsLayer {
        alpha = p.value
        translationY = (1f - p.value) * 48.dp.toPx()
    }
}
