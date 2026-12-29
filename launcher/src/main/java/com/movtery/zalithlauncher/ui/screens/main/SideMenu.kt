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
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey

@Composable
internal fun SideMenu(
    mainScreenKey: Any?,
    onHome: () -> Unit,
    onDownload: () -> Unit,
    onMultiplayer: () -> Unit,
    onFiles: () -> Unit,
    onSettings: () -> Unit
) {
    Row(
        modifier = Modifier
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .horizontalScroll(rememberScrollState())
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SideButton(R.drawable.ic_home_filled, "Inicio",
            mainScreenKey == null || mainScreenKey is NormalNavKey.LauncherMain, onClick = onHome)
        SideButton(R.drawable.ic_download_2_filled, stringResource(R.string.generic_download),
            mainScreenKey is NestedNavKey.Download, onClick = onDownload)
        SideButton(R.drawable.ic_group_filled, stringResource(R.string.terracotta),
            mainScreenKey is NormalNavKey.Multiplayer, onClick = onMultiplayer)
        SideButton(R.drawable.ic_folder_filled, "Archivos", false, onClick = onFiles)
        SideButton(R.drawable.ic_settings_filled, stringResource(R.string.generic_setting),
            mainScreenKey is NestedNavKey.Settings, onClick = onSettings)
        var panel by remember { mutableStateOf(0) }
        SideButton(R.drawable.ic_info_outlined, "Noticias", false) { panel = 1 }
        SideButton(R.drawable.ic_star_filled, "Favoritos", false) { panel = 2 }
        MusicButton()
        if (panel == 1) NewsDialog { panel = 0 }
        if (panel == 2) FavoritesDialog { panel = 0 }
        //Aviso exigido por las condiciones adicionales de la licencia
        Text("Versión modificada no oficial", style = MaterialTheme.typography.labelSmall)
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
    val scale by animateFloatAsState(
        if (selected) 1f else 0.92f,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "escala"
    )
    val content = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
    val background = if (selected) listOf(Color(0xFFB91C1C), Color(0xFF15803D))
    else listOf(Color.Transparent, Color.Transparent)
    Column(
        modifier = Modifier
            .width(80.dp)
            .scale(scale)
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(background))
            .combinedClickable(onLongClick = onLongClick) {
                if (!selected || alwaysClickable) onClick()
            }
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = content)
        Text(text, color = content, maxLines = 1, overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelSmall)
    }
}
