// Modificado por 71x7 (2026). GPL-3.0
package com.movtery.zalithlauncher.ui.screens.main

import android.view.HapticFeedbackConstants
import android.view.SoundEffectConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

private class Ripple(val center: Offset) {
    val progress = Animatable(0f)
}

/** Onda, sonido y vibración al tocar, sin consumir el toque. */
internal fun Modifier.touchEffects(): Modifier = composed {
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val ripples = remember { mutableStateListOf<Ripple>() }
    pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val ripple = Ripple(down.position)
            ripples.add(ripple)
            view.playSoundEffect(SoundEffectConstants.CLICK)
            view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            scope.launch {
                ripple.progress.animateTo(1f, tween(450))
                ripples.remove(ripple)
            }
        }
    }.drawWithContent {
        drawContent()
        ripples.forEach {
            val p = it.progress.value
            drawCircle(
                color = Color(0xFF4ADE80).copy(alpha = 1f - p),
                radius = 8.dp.toPx() + 40.dp.toPx() * p,
                center = it.center,
                style = Stroke(3.dp.toPx())
            )
        }
    }
}
