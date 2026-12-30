// Modificado por 71x7 (2026). GPL-3.0
package com.movtery.zalithlauncher.ui.screens.main

import androidx.compose.material3.IconButton
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import androidx.compose.foundation.shape.CircleShape
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun TopNav(
    mainScreenKey: Any?,
    onHome: () -> Unit,
    onWorkspace: () -> Unit,
    onControls: () -> Unit,
    onSocial: () -> Unit,
    onFiles: () -> Unit,
    onSettings: () -> Unit,
    onAccount: () -> Unit,
    onCreateInstance: () -> Unit,
    onEditInstance: (Version) -> Unit,
    taskButton: @Composable () -> Unit
) {
    var panel by remember { mutableIntStateOf(0) }
    val account by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
    val skin by produceState<ByteArray?>(null, account) {
        value = withContext(Dispatchers.IO) {
            account?.getSkinFile()?.takeIf { it.exists() }?.readBytes()
        }
    }
    var menu by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = 0.88f))
            .padding(horizontal = 14.dp)
            .height(52.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(painterResource(R.drawable.logo_71x7), contentDescription = null, modifier = Modifier.size(28.dp, 32.dp))
        TopDivider()
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("71x7", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
            Text("LAUNCHER", style = MaterialTheme.typography.labelSmall)
        }
        TopDivider()
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SideButton(R.drawable.ic_home_filled, "Inicio",
                mainScreenKey == null || mainScreenKey is NormalNavKey.LauncherMain, onClick = onHome)
            SideButton(R.drawable.ic_assignment_filled, "Instancias", panel == 1,
                alwaysClickable = true) { panel = 1 }
            SideButton(R.drawable.ic_add_box_outlined, "Workspace",
                mainScreenKey is NestedNavKey.Download, onClick = onWorkspace)
            SideButton(R.drawable.ic_videogame_asset_outlined, "Controles", false, onClick = onControls)
            SideButton(R.drawable.ic_group_filled, "Social",
                mainScreenKey is NormalNavKey.Multiplayer, onClick = onSocial)
        }
        MusicButton()
        taskButton()
        TopDivider()
        IconNavButton(R.drawable.ic_notifications, "Notificaciones", panel == 3) { panel = 3 }
        IconNavButton(R.drawable.ic_settings_filled, "Ajustes",
            mainScreenKey is NestedNavKey.Settings, onSettings)
        TopDivider()
        SkinHead(skin, account?.username, Modifier.size(32.dp).clip(CircleShape).clickable(onClick = onAccount))
        Box {
            IconButton(onClick = { menu = true }) {
                Icon(painterResource(R.drawable.ic_keyboard_arrow_down), contentDescription = "Más")
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(text = { Text(account?.username ?: "Iniciar sesión") },
                    onClick = { menu = false; onAccount() })
                DropdownMenuItem(text = { Text("Archivos") }, onClick = { menu = false; onFiles() })
                DropdownMenuItem(text = { Text("Favoritos") }, onClick = { menu = false; panel = 2 })
            }
        }
    }
    when (panel) {
        1 -> InstancesDialog(onClose = { panel = 0 }, onCreate = onCreateInstance, onEdit = onEditInstance)
        2 -> FavoritesDialog { panel = 0 }
        3 -> NewsDialog { panel = 0 }
    }
}

@Composable
private fun TopDivider() {
    Box(
        Modifier.padding(horizontal = 10.dp).width(1.dp).height(28.dp)
            .background(Color.White.copy(alpha = 0.25f))
    )
}

/** Cabeza de la skin (8x8 en la capa base) ampliada sin suavizar. */
@Composable
internal fun SkinHead(skin: ByteArray?, name: String?, modifier: Modifier = Modifier) {
    val head = remember(skin) {
        skin?.let {
            runCatching {
                val full = BitmapFactory.decodeByteArray(it, 0, it.size)
                Bitmap.createBitmap(full, 8, 8, 8, 8).asImageBitmap()
            }.getOrNull()
        }
    }
    if (head != null) {
        Image(
            bitmap = head,
            contentDescription = null,
            filterQuality = FilterQuality.None,
            modifier = modifier.clip(RoundedCornerShape(6.dp))
        )
    } else {
        Box(
            modifier.clip(RoundedCornerShape(6.dp)).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Text((name?.firstOrNull() ?: '?').uppercase(), fontWeight = FontWeight.Bold)
        }
    }
}

/** Botón solo con icono (campana, ajustes…), con la misma barra inferior que los demás. */
@Composable
internal fun IconNavButton(icon: Int, description: String, selected: Boolean, onClick: () -> Unit) {
    val content = MaterialTheme.colorScheme.onSurface.copy(alpha = if (selected) 1f else 0.7f)
    Column(
        modifier = Modifier.clickable(onClick = onClick).width(44.dp).fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Icon(painterResource(icon), contentDescription = description, tint = content, modifier = Modifier.size(22.dp))
        }
        Box(Modifier.fillMaxWidth().height(3.dp).background(if (selected) content else Color.Transparent))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SideButton(
    icon: Int,
    text: String,
    selected: Boolean,
    alwaysClickable: Boolean = false,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val content = MaterialTheme.colorScheme.onSurface.copy(alpha = if (selected) 1f else 0.6f)
    Column(
        modifier = Modifier
            .combinedClickable(onLongClick = onLongClick) {
                if (!selected || alwaysClickable) onClick()
            }
            .width(IntrinsicSize.Max)
            .fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(painterResource(icon), contentDescription = null, tint = content,
                modifier = Modifier.size(22.dp))
            Text(text, color = content, maxLines = 1, overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleSmall)
        }
        Box(
            Modifier.fillMaxWidth().height(3.dp)
                .background(if (selected) content else Color.Transparent)
        )
    }
}
