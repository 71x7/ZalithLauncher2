// Modificado por 71x7 (2026). GPL-3.0
package com.movtery.zalithlauncher.ui.screens.maquetas

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.game.launch.MCOptions
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.setting.GameSettings
import com.movtery.zalithlauncher.setting.LauncherSettings
import kotlinx.coroutines.launch

private val SECTIONS = listOf(
    "General" to R.drawable.ic_settings_filled,
    "Rendimiento" to R.drawable.ic_lightbulb,
    "Gráficos" to R.drawable.ic_videogame_asset_outlined,
    "Sonido" to R.drawable.ic_music_note,
    "Controles" to R.drawable.ic_videogame_asset_outlined,
    "Idioma" to R.drawable.ic_public
)

/**
 * Ajustes rápidos. Memoria y pantalla completa son del launcher; el resto
 * se guarda en el options.txt de la instancia activa.
 */
@Composable
internal fun ControlsScreen(onControlManager: () -> Unit) {
    val context = LocalContext.current
    val version by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var section by remember { mutableIntStateOf(0) }
    var change by remember { mutableIntStateOf(0) }

    val ready = remember(version) {
        version?.let { runCatching { MCOptions.setup(context, it) }.isSuccess } ?: false
    }
    fun read(key: String, default: String): String {
        change //recompone al guardar
        return if (ready) MCOptions.get(key) ?: default else default
    }
    fun write(key: String, value: String) {
        if (!ready) return
        MCOptions.set(key, value)
        MCOptions.save()
        change++
    }

    Row(Modifier.fillMaxSize().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        PanelBox(Modifier.width(180.dp)) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                SECTIONS.forEachIndexed { index, (title, icon) ->
                    SideRow(icon, title, selected = section == index) {
                        section = index
                        scope.launch { listState.animateScrollToItem(index) }
                    }
                }
            }
        }
        LazyColumn(state = listState, modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Card(0) {
                    Toggle("Ejecutar en pantalla completa", "Usa toda la pantalla, incluido el notch.",
                        LauncherSettings.launcherFullScreen.state) { LauncherSettings.launcherFullScreen.save(it) }
                    val ram = GameSettings.ramAllocation.state ?: 0
                    val sizes = listOf(1024, 2048, 3072, 4096, 6144, 8192)
                    Option("Asignar memoria", "Demasiada RAM puede cerrar el juego.") {
                        Choice("$ram MB", sizes.map { "$it MB" }) { GameSettings.ramAllocation.save(sizes[it]) }
                    }
                }
            }
            item {
                Card(1) {
                    val fps = listOf("30", "60", "90", "120", "260")
                    val current = read("maxFps", "120")
                    Option("FPS objetivo", "Límite de FPS de la instancia activa.") {
                        Choice(if (current == "260") "Ilimitado" else current,
                            fps.map { if (it == "260") "Ilimitado" else it }) { write("maxFps", fps[it]) }
                    }
                    Toggle("VSync", "Sincroniza los FPS con la pantalla.", read("enableVsync", "false") == "true") {
                        write("enableVsync", it.toString())
                    }
                }
            }
            item {
                Card(2) {
                    val chunks = listOf(4, 6, 8, 10, 12, 16, 24, 32)
                    Option("Renderizado de chunks", "Define la distancia de renderizado.") {
                        Choice("${read("renderDistance", "12")} Chunks", chunks.map { "$it Chunks" }) {
                            write("renderDistance", chunks[it].toString())
                        }
                    }
                }
            }
            item {
                Card(3) {
                    Volume("Volumen general", read("soundCategory_master", "1.0")) { write("soundCategory_master", it) }
                    Volume("Música", read("soundCategory_music", "1.0")) { write("soundCategory_music", it) }
                }
            }
            item {
                Card(4) {
                    Option("Controles táctiles", "Edita los botones en pantalla.") {
                        OutlinedButton(onClick = onControlManager, shape = PanelShape) { Text("Abrir", color = Color.White) }
                    }
                }
            }
            item {
                Card(5) {
                    val codes = listOf("es_es", "es_mx", "en_us", "pt_br")
                    val names = listOf("Español (España)", "Español (México)", "English", "Português")
                    val current = read("lang", "en_us")
                    Option("Idioma del juego", "Idioma de la instancia activa.") {
                        Choice(names.getOrElse(codes.indexOf(current)) { current }, names) { write("lang", codes[it]) }
                    }
                }
            }
        }
    }
}

@Composable
private fun Card(index: Int, content: @Composable ColumnScope.() -> Unit) {
    PanelBox(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(SECTIONS[index].second), null)
            Text(SECTIONS[index].first, Modifier.padding(start = 10.dp),
                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        HorizontalDivider(color = Line)
        content()
    }
}

@Composable
private fun Option(title: String, detail: String, control: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.6f))
        }
        control()
    }
}

@Composable
private fun Toggle(title: String, detail: String, value: Boolean, onChange: (Boolean) -> Unit) {
    Option(title, detail) { Switch(checked = value, onCheckedChange = onChange) }
}

@Composable
private fun Volume(title: String, raw: String, onSave: (String) -> Unit) {
    var value by remember(raw) { mutableFloatStateOf(raw.toFloatOrNull() ?: 1f) }
    Option(title, "${(value * 100).toInt()} %") {
        Slider(value = value, onValueChange = { value = it }, onValueChangeFinished = { onSave(value.toString()) },
            modifier = Modifier.width(180.dp))
    }
}
