// Modificado por 71x7 (2026). GPL-3.0
package com.movtery.zalithlauncher.ui.screens.main

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.luminance
import kotlin.math.sin

/** Taiga nevada animada, dibujada por código. */
@Composable
internal fun BiomeBackground() {
    var time by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        while (true) withFrameNanos { time = (it - start) / 1_000_000_000f }
    }
    val night = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val veil = MaterialTheme.colorScheme.background.copy(alpha = 0.3f)
    Canvas(Modifier.fillMaxSize()) {
        val block = size.height / 24f
        val sky = if (night) listOf(Color(0xFF111111), Color(0xFF3D3D3D))
        else listOf(Color(0xFFADADAD), Color(0xFFE8E8E8))
        drawRect(Brush.verticalGradient(sky))
        if (night) repeat(40) {
            val alpha = 0.4f + 0.4f * sin(time * 2f + it)
            drawRect(Color.White.copy(alpha = alpha),
                Offset((it * 137 % 100) / 100f * size.width, (it * 53 % 50) / 100f * size.height),
                Size(block / 6, block / 6))
        }
        drawRect(if (night) Color(0xFFE5E5E5) else Color(0xFFDBDBDB),
            Offset(size.width * 0.82f, block * 3), Size(block * 2.5f, block * 2.5f))
        repeat(4) {
            val span = size.width + block * 8
            val x = (it * span / 4 + time * block * 0.4f) % span - block * 8
            val y = block * (3 + it % 3 * 2)
            val cloud = Color.White.copy(alpha = if (night) 0.12f else 0.8f)
            drawRect(cloud, Offset(x, y), Size(block * 6, block))
            drawRect(cloud, Offset(x + block, y - block), Size(block * 3, block))
        }
        hills(block, 14f, 3f, 0.35f, if (night) Color(0xFF2E2E2E) else Color(0xFFABABAB))
        hills(block, 18f, 2f, 0.55f, if (night) Color(0xFFB0B0B0) else Color(0xFFF8F8F8))
        repeat(9) {
            val x = size.width * (it + 0.3f) / 9f
            pine(x, block * (19 + it % 3), block, if (night) Color(0xFF2E2E2E) else Color(0xFF505050))
        }
        drawRect(if (night) Color(0xFFC6C6C6) else Color.White,
            Offset(0f, block * 21), Size(size.width, size.height - block * 21))
        drawRect(veil)
    }
}

private fun DrawScope.hills(block: Float, base: Float, height: Float, wave: Float, color: Color) {
    var column = 0
    while (column * block < size.width) {
        val top = (base + (sin(column * wave) + sin(column * wave * 0.4f)) * height / 2).toInt() * block
        drawRect(color, Offset(column * block, top), Size(block + 1, size.height - top))
        column++
    }
}

private fun DrawScope.pine(x: Float, bottom: Float, block: Float, color: Color) {
    drawRect(Color(0xFF353535), Offset(x - block / 4, bottom), Size(block / 2, block * 2))
    repeat(4) {
        val width = block * (4 - it)
        val y = bottom - block * (it + 1)
        drawRect(color, Offset(x - width / 2, y), Size(width, block))
        drawRect(Color.White.copy(alpha = 0.7f), Offset(x - width / 2, y), Size(width, block / 5))
    }
}
