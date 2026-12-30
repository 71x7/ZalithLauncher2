// Modificado por 71x7 (2026). GPL-3.0
package com.movtery.zalithlauncher.ui.screens.maquetas

import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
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
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.TimeUnit

private fun Version.loaderName(): String = getVersionInfo()?.primaryLoader?.loader?.displayName ?: "Vanilla"

private fun lastText(time: Long): String {
    if (time == 0L) return "Sin jugar"
    val days = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - time)
    return "Última vez: " + when {
        days < 1 -> "Hoy"
        days < 2 -> "Ayer"
        days < 7 -> "Hace $days días"
        else -> "Hace ${days / 7} sem."
    }
}

/** Pantalla Instancias: filtros por cargador, búsqueda, orden y tarjetas. */
@Composable
internal fun InstancesScreen(
    onPlay: (Version) -> Unit,
    onEdit: (Version) -> Unit,
    onFolder: (Version) -> Unit,
    onCreate: () -> Unit
) {
    val versions by VersionsManager.versions.collectAsStateWithLifecycle()
    var filter by remember { mutableStateOf<String?>(null) }
    var query by remember { mutableStateOf("") }
    var byName by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<Version?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var copying by remember { mutableStateOf(false) }
    val copy: (Version) -> Unit = { source ->
        if (!copying) {
            copying = true
            val base = source.getVersionName() + " copia"
            var name = base
            var number = 2
            while (versions.any { it.getVersionName().equals(name, ignoreCase = true) } ||
                File(source.getVersionsFolder(), name).exists()) {
                name = "$base ${number++}"
            }
            Toast.makeText(context, "Duplicando instancia…", Toast.LENGTH_SHORT).show()
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching { VersionsManager.copyVersion(source, name, true) }
                }
                copying = false
                val text = result.fold({ "Creada: $name" }, { "No se pudo duplicar: ${it.message}" })
                Toast.makeText(context, text, Toast.LENGTH_LONG).show()
            }
        }
    }

    val played by produceState(emptyMap<String, Long>(), versions) {
        value = withContext(Dispatchers.IO) {
            versions.associate { it.getVersionName() to it.getLatestLog().lastModified() }
        }
    }
    val shown = versions
        .filter { filter == null || it.loaderName() == filter }
        .filter { it.getVersionName().contains(query, ignoreCase = true) }
        .let { list ->
            if (byName) list.sortedBy { it.getVersionName().lowercase() }
            else list.sortedByDescending { played[it.getVersionName()] ?: 0L }
        }

    Row(Modifier.fillMaxSize().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.width(180.dp).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PanelBox(Modifier.weight(1f, fill = false).fillMaxWidth()) {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    SideRow(R.drawable.ic_dashboard_filled, "Todas", versions.size, filter == null) { filter = null }
                    versions.groupBy { it.loaderName() }.toSortedMap().forEach { (name, list) ->
                        SideRow(R.drawable.ic_extension_outlined, name, list.size, filter == name) { filter = name }
                    }
                }
            }
            Spacer(Modifier.weight(0.01f))
            OutlinedButton(onClick = onCreate, shape = PanelShape, modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = Panel, contentColor = Color.White)) {
                Icon(painterResource(R.drawable.ic_add), null)
                Text("Nueva Instancia", Modifier.padding(start = 8.dp), maxLines = 1)
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SearchField(query, "Buscar instancias...", Modifier.weight(1f)) { query = it }
                Choice("Ordenar por: " + if (byName) "Nombre" else "Fecha", listOf("Fecha", "Nombre")) { byName = it == 1 }
            }
            LazyVerticalGrid(
                columns = GridCells.Adaptive(200.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(shown, key = { it.getVersionName() }) { item ->
                    InstanceTile(item, played[item.getVersionName()] ?: 0L,
                        onPlay = { VersionsManager.saveVersion(item); onPlay(item) },
                        onEdit = { onEdit(item) },
                        onFolder = { onFolder(item) },
                        onCopy = { copy(item) },
                        onDelete = { toDelete = item })
                }
            }
        }
    }

    toDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Eliminar instancia") },
            text = { Text("Se borrará \"${target.getVersionName()}\" con todos sus archivos. No se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    toDelete = null
                    scope.launch(Dispatchers.IO) { VersionsManager.deleteVersion(target) }
                }) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun InstanceTile(
    version: Version,
    lastPlayed: Long,
    onPlay: () -> Unit,
    onEdit: () -> Unit,
    onFolder: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit
) {
    var menu by remember { mutableStateOf(false) }
    val mods by produceState(0, version) {
        value = withContext(Dispatchers.IO) {
            File(version.getGameDir(), "mods").listFiles { f -> f.extension == "jar" }?.size ?: 0
        }
    }
    PanelBox {
        Box(Modifier.fillMaxWidth().height(96.dp)) {
            Image(painterResource(R.drawable.bg_71x7), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black))))
            Text(lastText(lastPlayed), style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)
                    .background(Panel, PanelShape).padding(horizontal = 8.dp, vertical = 4.dp))
            Column(Modifier.align(Alignment.BottomStart).padding(horizontal = 12.dp, vertical = 4.dp)) {
                Text(version.getVersionName(), fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                val game = version.getVersionInfo()?.minecraftVersion ?: ""
                Text(listOf(game, version.loaderName()).filter { it.isNotEmpty() }.joinToString("  •  ") +
                    if (mods > 0) "  •  $mods Mods" else "",
                    style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = onPlay, shape = PanelShape,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE6E6E6), contentColor = Color.Black)) {
                Icon(painterResource(R.drawable.ic_play_arrow_filled), "Jugar")
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onEdit) { Icon(painterResource(R.drawable.ic_edit_outlined), "Editar") }
            IconButton(onClick = onCopy) { Icon(painterResource(R.drawable.ic_copy_all_outlined), "Duplicar") }
            Box {
                IconButton(onClick = { menu = true }) { Icon(painterResource(R.drawable.ic_more_vert), "Más") }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(text = { Text("Abrir carpeta") }, onClick = { menu = false; onFolder() })
                    DropdownMenuItem(text = { Text("Eliminar") }, onClick = { menu = false; onDelete() })
                }
            }
        }
    }
}
