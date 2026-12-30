// Modificado por 71x7 (2026). GPL-3.0
package com.movtery.zalithlauncher.ui.screens.main

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.movtery.zalithlauncher.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Panel bajo la campana: bienvenida y noticias oficiales de Minecraft. */
@Composable
internal fun NotificationsPanel(onClose: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("71x7_avisos", Context.MODE_PRIVATE) }
    var read by remember { mutableStateOf(prefs.getStringSet("read", emptySet()).orEmpty().toSet()) }
    val items by produceState(listOf("Bienvenido" to "Gracias por usar 71x7 Launcher.")) {
        val news = withContext(Dispatchers.IO) { runCatching { loadNews() }.getOrDefault(emptyList()) }
        value = news.take(5) + value
    }
    val top = with(LocalDensity.current) { 46.dp.roundToPx() }
    Popup(
        alignment = Alignment.TopEnd,
        offset = IntOffset(0, top),
        onDismissRequest = onClose,
        properties = PopupProperties(focusable = true)
    ) {
        Surface(
            modifier = Modifier.width(340.dp).heightIn(max = 290.dp),
            shape = RoundedCornerShape(14.dp),
            color = Color(0xF2111111),
            contentColor = Color.White,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
        ) {
            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(R.drawable.ic_notifications), null)
                    Text("Notificaciones", Modifier.weight(1f).padding(start = 10.dp), fontWeight = FontWeight.Bold)
                    IconButton(onClick = onClose) { Icon(painterResource(R.drawable.ic_close), "Cerrar") }
                }
                LazyColumn(Modifier.weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(items) { (title, summary) ->
                        Surface(shape = RoundedCornerShape(10.dp), color = Color.White.copy(alpha = 0.07f)) {
                            Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(painterResource(R.drawable.ic_star_filled), null)
                                Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                                    Text(translated(title), style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(translated(summary), style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                                if (title !in read) Text("●")
                            }
                        }
                    }
                }
                OutlinedButton(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    onClick = {
                        read = items.map { it.first }.toSet()
                        prefs.edit().putStringSet("read", read).apply()
                    }
                ) { Text("Marcar todas como leídas", color = Color.White) }
            }
        }
    }
}
