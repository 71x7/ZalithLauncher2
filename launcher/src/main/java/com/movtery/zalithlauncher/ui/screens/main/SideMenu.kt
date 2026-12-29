// Modificado por 71x7 (2026). GPL-3.0
package com.movtery.zalithlauncher.ui.screens.main

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey

@Composable
internal fun TopNav(
    mainScreenKey: Any?,
    onHome: () -> Unit,
    onInstances: () -> Unit,
    onDownload: () -> Unit,
    onMultiplayer: () -> Unit,
    onControls: () -> Unit,
    onFiles: () -> Unit,
    onSettings: () -> Unit,
    taskButton: @Composable () -> Unit
) {
    var panel by remember { mutableStateOf(0) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.9f))
            .padding(horizontal = 12.dp)
            .height(48.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("71x7", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp)
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SideButton(R.drawable.ic_home_filled, "Inicio",
                mainScreenKey == null || mainScreenKey is NormalNavKey.LauncherMain, onClick = onHome)
            SideButton(R.drawable.ic_assignment_filled, "Instancias",
                mainScreenKey is NormalNavKey.VersionsManager, onClick = onInstances)
            SideButton(R.drawable.ic_download_2_filled, stringResource(R.string.generic_download),
                mainScreenKey is NestedNavKey.Download, onClick = onDownload)
            SideButton(R.drawable.ic_videogame_asset_outlined, "Controles", false, onClick = onControls)
            SideButton(R.drawable.ic_group_filled, "Social",
                mainScreenKey is NormalNavKey.Multiplayer, onClick = onMultiplayer)
            SideButton(R.drawable.ic_folder_filled, "Archivos", false, onClick = onFiles)
            SideButton(R.drawable.ic_star_filled, "Favoritos", false) { panel = 1 }
            MusicButton()
        }
        taskButton()
        SideButton(R.drawable.ic_settings_filled, stringResource(R.string.generic_setting),
            mainScreenKey is NestedNavKey.Settings, onClick = onSettings)
    }
    if (panel == 1) FavoritesDialog { panel = 0 }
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
            modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(painterResource(icon), contentDescription = null, tint = content,
                modifier = Modifier.size(20.dp))
            Text(text, color = content, maxLines = 1, overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelLarge)
        }
        Box(
            Modifier.fillMaxWidth().height(3.dp)
                .background(if (selected) content else Color.Transparent)
        )
    }
}
