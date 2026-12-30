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
import androidx.compose.foundation.lazy.items
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

internal enum class WorkspaceFolder(val title: String, val dir: String, val icon: Int) {
    MODS("Mods", "mods", R.drawable.ic_extension_outlined),
    PACKS("Resource Packs", "resourcepacks", R.drawable.ic_format_paint_outlined),
    SHADERS("Shaders", "shaderpacks", R.drawable.ic_lightbulb),
    CONFIGS("Configs", "config", R.drawable.ic_settings_filled)
}

/** Pantalla Workspace con el contenido real de la instancia activa. */
@Composable
internal fun WorkspaceScreen(
    onExplore: (WorkspaceFolder) -> Unit,
    onOpenFolder: (String) -> Unit
) {
    val version by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    var selected by remember { mutableStateOf(WorkspaceFolder.MODS) }
    var query by remember { mutableStateOf("") }
    var byName by remember { mutableStateOf(false) }

    val content by produceState(emptyMap<WorkspaceFolder, List<File>>(), version) {
        value = withContext(Dispatchers.IO) {
            val game = version?.getGameDir() ?: return@withContext emptyMap()
            WorkspaceFolder.entries.associateWith { File(game, it.dir).listFiles()?.toList().orEmpty() }
        }
    }
    val files = content[selected].orEmpty()
        .filter { it.name.contains(query, ignoreCase = true) }
        .let { list -> if (byName) list.sortedBy { it.name.lowercase() } else list.sortedByDescending { it.lastModified() } }
    val open: (WorkspaceFolder) -> Unit = { folder ->
        version?.let { onOpenFolder(File(it.getGameDir(), folder.dir).apply { mkdirs() }.absolutePath) }
    }

    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PanelBox(Modifier.width(190.dp)) {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    WorkspaceFolder.entries.forEach {
                        SideRow(it.icon, it.title, content[it]?.size ?: 0, selected == it) { selected = it }
                    }
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SearchField(query, "Buscar en el workspace...", Modifier.weight(1f)) { query = it }
                    Choice("Ordenar por: " + if (byName) "Nombre" else "Recientes", listOf("Recientes", "Nombre")) { byName = it == 1 }
                }
                PanelBox(Modifier.weight(1f).fillMaxWidth()) {
                    if (files.isEmpty()) {
                        Column(
                            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(painterResource(R.drawable.ic_description_outlined), null, Modifier.size(32.dp))
                            Text("No hay ${selected.title.lowercase()} instalados", fontWeight = FontWeight.Bold)
                            Text("Explora y añade desde la tienda o archivos locales.", style = MaterialTheme.typography.bodySmall)
                            OutlinedButton(onClick = { onExplore(selected) }, shape = PanelShape) {
                                Text("Explorar ${selected.title}", color = Color.White)
                            }
                        }
                    } else {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { onExplore(selected) }) { Text("Explorar ${selected.title}", color = Color.White) }
                        }
                        LazyColumn {
                            items(files, key = { it.path }) { file ->
                                Text(file.name, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.fillMaxWidth().clickable { open(selected) }
                                        .padding(horizontal = 16.dp, vertical = 10.dp))
                            }
                        }
                    }
                }
            }
        }
        PanelBox(Modifier.fillMaxWidth()) {
            Row(Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(R.drawable.ic_folder_filled), null)
                Text("Carpetas del workspace", Modifier.weight(1f).padding(start = 10.dp))
                TextButton(onClick = { version?.let { onOpenFolder(it.getGameDir().absolutePath) } }) {
                    Text("Gestionar carpetas  →", color = Color.White)
                }
            }
            Row(Modifier.padding(start = 8.dp, end = 8.dp, bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WorkspaceFolder.entries.forEach { folder ->
                    Surface(onClick = { open(folder) }, modifier = Modifier.weight(1f), shape = PanelShape,
                        color = Color.Transparent, contentColor = Color.White, border = BorderStroke(1.dp, Line)) {
                        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(painterResource(R.drawable.ic_folder_filled), null)
                            Column(Modifier.weight(1f).padding(start = 8.dp)) {
                                Text(folder.title, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${content[folder]?.size ?: 0} elementos", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            }
                            Icon(painterResource(R.drawable.ic_more_vert), null, Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}
