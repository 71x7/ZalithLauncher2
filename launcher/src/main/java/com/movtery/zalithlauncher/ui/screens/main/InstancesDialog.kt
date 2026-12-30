// Modificado por 71x7 (2026). GPL-3.0
package com.movtery.zalithlauncher.ui.screens.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.ui.screens.content.elements.VersionIconImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Texto secundario de una instancia: Minecraft + cargador. */
internal fun Version.summaryText(): String {
    val info = getVersionInfo() ?: return "Vanilla"
    val loader = info.primaryLoader
    return listOfNotNull(
        "Minecraft ${info.minecraftVersion}",
        loader?.let { "${it.loader.displayName} ${it.version}" }
    ).joinToString(" · ")
}

/** Diálogo de instancias: tarjetas con marcar, editar y borrar. */
@Composable
internal fun InstancesDialog(
    onClose: () -> Unit,
    onCreate: () -> Unit,
    onEdit: (Version) -> Unit
) {
    val versions by VersionsManager.versions.collectAsStateWithLifecycle()
    val current by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    var toDelete by remember { mutableStateOf<Version?>(null) }
    val scope = rememberCoroutineScope()

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.9f).heightIn(max = 340.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f))
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(R.drawable.ic_assignment_filled), null, Modifier.size(26.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("Instancias", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Button(
                        shape = RoundedCornerShape(12.dp),
                        onClick = { onClose(); onCreate() }
                    ) {
                        Icon(painterResource(R.drawable.ic_add), null, Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Crear")
                    }
                    IconButton(onClick = onClose) {
                        Icon(painterResource(R.drawable.ic_close), contentDescription = "Cerrar")
                    }
                }
                if (versions.isEmpty()) {
                    Text("Aún no tienes instancias. Pulsa Crear para instalar una.")
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(versions, key = { it.getVersionName() }) { item ->
                            val selected = item.getVersionName() == current?.getVersionName()
                            InstanceCard(
                                version = item,
                                selected = selected,
                                onSelect = { VersionsManager.saveVersion(item) },
                                onEdit = { onClose(); onEdit(item) },
                                onDelete = { toDelete = item }
                            )
                        }
                    }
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
private fun InstanceCard(
    version: Version,
    selected: Boolean,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val line = MaterialTheme.colorScheme.onSurface
    Surface(
        onClick = onSelect,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) line.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, line.copy(alpha = if (selected) 0.9f else 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            VersionIconImage(version, Modifier.size(40.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    version.getVersionName(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    version.summaryText(),
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (selected) {
                Icon(painterResource(R.drawable.ic_check), null, Modifier.size(22.dp))
                IconButton(onClick = onEdit) {
                    Icon(painterResource(R.drawable.ic_edit_outlined), contentDescription = "Editar")
                }
            }
            IconButton(onClick = onDelete) {
                Icon(painterResource(R.drawable.ic_delete_outlined), contentDescription = "Eliminar")
            }
        }
    }
}
