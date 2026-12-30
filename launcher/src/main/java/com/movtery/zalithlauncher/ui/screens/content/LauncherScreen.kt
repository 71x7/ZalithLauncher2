/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

// Modificado por 71x7 (2026). GPL-3.0
package com.movtery.zalithlauncher.ui.screens.content

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import com.movtery.zalithlauncher.game.account.wardrobe.toArmModel
import com.movtery.zalithlauncher.ui.components.PetModelView
import com.movtery.zalithlauncher.ui.screens.main.summaryText
import androidx.compose.foundation.layout.width
import androidx.compose.material3.TextButton
import androidx.compose.ui.layout.ContentScale
import com.movtery.zalithlauncher.ui.screens.content.elements.SkinStudioDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.guide.GuideKeys
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.main.NewsDialog
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.movtery.zalithlauncher.ui.screens.main.SkinHead
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LauncherScreen(
    backStackViewModel: ScreenBackStackViewModel,
    navigateToVersions: (Version) -> Unit,
    onLaunchGame: (Version?) -> Unit,
    onQuickPlayServer: (Version?, String) -> Unit,
    onOpenLink: (String) -> Unit,
    startGuideOnce: (GuideKeys.Keys) -> Unit,
) {
    BaseScreen(
        screenKey = NormalNavKey.LauncherMain,
        currentKey = backStackViewModel.mainScreen.currentKey
    ) { _ ->
        val version by VersionsManager.currentVersion.collectAsStateWithLifecycle()
        val versions by VersionsManager.versions.collectAsStateWithLifecycle()
        val account by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
        var showVersions by remember { mutableStateOf(false) }
        var showNews by remember { mutableStateOf(false) }
        var showStudio by remember { mutableStateOf(false) }

        val mods by produceState(0, version) {
            value = withContext(Dispatchers.IO) {
                version?.let { current ->
                    File(current.getGameDir(), "mods").listFiles { file -> file.extension == "jar" }?.size
                } ?: 0
            }
        }
        //La fecha de la última partida sale del registro más reciente del juego
        val lastPlayed by produceState<Long?>(null, version) {
            value = withContext(Dispatchers.IO) {
                version?.getLatestLog()?.takeIf { it.exists() }?.lastModified()
            }
        }
        val toAccount = {
            backStackViewModel.mainScreen.navigateTo(NormalNavKey.AccountManager(FirstLoginMenu.NONE))
        }
        val openStudio: () -> Unit = {
            if (account != null) showStudio = true else toAccount()
        }
        val toDownload = { backStackViewModel.navigateToDownload() }

        val skin by produceState<ByteArray?>(null, account) {
            value = withContext(Dispatchers.IO) {
                account?.getSkinFile()?.takeIf { it.exists() }?.readBytes()
            }
        }
        val toSocial = {
            backStackViewModel.mainScreen.removeAndNavigateTo(
                removes = backStackViewModel.clearBeforeNavKeys,
                screenKey = NormalNavKey.Multiplayer
            )
        }
        val line = Color.White.copy(alpha = 0.3f)
        val card = Color.Black.copy(alpha = 0.7f)
        val shape = RoundedCornerShape(12.dp)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                val heroH = maxHeight
                //Velo oscuro a la izquierda para que el texto se lea sobre el fondo
                Box(
                    Modifier
                        .align(Alignment.CenterStart)
                        .fillMaxHeight()
                        .fillMaxWidth(0.62f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.horizontalGradient(listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent))
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .fillMaxHeight()
                        .fillMaxWidth(0.55f)
                        .padding(start = 12.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically)
                ) {
                    lastPlayed?.let { stamp ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(painterResource(R.drawable.ic_history), null, Modifier.size(20.dp), tint = Color.White)
                            Text(
                                SimpleDateFormat("d MMM yyyy", Locale("es")).format(Date(stamp)),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                        }
                    }
                    Text(
                        text = version?.getVersionName() ?: "Sin instancias",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Image(painterResource(R.drawable.img_minecraft), null, Modifier.size(22.dp))
                        Text(
                            version?.let { current ->
                                val info = current.getVersionInfo()
                                listOfNotNull(
                                    info?.let { "Minecraft ${it.minecraftVersion}" } ?: "Minecraft",
                                    info?.primaryLoader?.loader?.displayName ?: "Vanilla",
                                    "$mods Mods"
                                ).joinToString("  ·  ")
                            } ?: "Pulsa Versiones para instalar una",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        //Botón dividido: jugar + selector de instancia
                        Surface(
                            modifier = Modifier.weight(1.25f),
                            shape = shape,
                            color = Color(0xFFE6E6E6),
                            contentColor = Color.Black
                        ) {
                            Row(Modifier.fillMaxWidth().height(52.dp), verticalAlignment = Alignment.CenterVertically) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clickable { if (version == null) toDownload() else onLaunchGame(null) },
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
                                ) {
                                    Icon(painterResource(R.drawable.ic_play_arrow_filled), null, Modifier.size(30.dp))
                                    Text("Jugar", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                }
                                Box(Modifier.width(1.dp).height(28.dp).background(Color.Black.copy(alpha = 0.4f)))
                                Box {
                                    Box(
                                        modifier = Modifier
                                            .clickable { if (versions.isEmpty()) toDownload() else showVersions = true }
                                            .fillMaxHeight()
                                            .padding(horizontal = 16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(painterResource(R.drawable.ic_keyboard_arrow_down), "Elegir instancia")
                                    }
                                    DropdownMenu(expanded = showVersions, onDismissRequest = { showVersions = false }) {
                                        versions.forEach { item ->
                                            DropdownMenuItem(
                                                text = { Text(item.getVersionName()) },
                                                onClick = {
                                                    VersionsManager.saveVersion(item)
                                                    showVersions = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Surface(
                            onClick = toDownload,
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = shape,
                            color = card,
                            contentColor = Color.White,
                            border = BorderStroke(1.dp, line)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                            ) {
                                Icon(painterResource(R.drawable.ic_download), null, Modifier.size(22.dp))
                                Text("Versiones", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    TextButton(onClick = { if (version == null) toDownload() else onLaunchGame(null) }) {
                        Icon(painterResource(R.drawable.ic_history), null, Modifier.size(20.dp), tint = Color.White)
                        Spacer(Modifier.width(10.dp))
                        Text("Recordar última partida", color = Color.White)
                    }
                }
                //Personaje grande a la derecha, recortado por el borde inferior.
                //Sin skin (cuenta no premium) se muestra Steve por defecto.
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .width(340.dp)
                        .fillMaxHeight()
                        .clipToBounds()
                ) {
                    PetModelView(
                        modifier = Modifier
                            .requiredSize(heroH * 2.5f, heroH * 2.6f)
                            .offset(y = heroH * 0.6f),
                        skin = skin,
                        arm = if (skin != null) account?.skinModelType?.toArmModel() else null,
                        yaw = -0.35f
                    )
                }
                Surface(
                    onClick = openStudio,
                    modifier = Modifier.align(Alignment.BottomEnd).size(48.dp),
                    shape = shape,
                    color = card,
                    contentColor = Color.White,
                    border = BorderStroke(1.dp, line)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(painterResource(R.drawable.ic_edit_outlined), contentDescription = "Editar apariencia")
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().height(100.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                HomeTile(R.drawable.ic_group_filled, R.drawable.tile_addons, "Multijugador", "Juega con amigos") { toSocial() }
                HomeTile(R.drawable.ic_checkroom, R.drawable.tile_style, "Apariencia", "Skins y capas") { openStudio() }
                HomeTile(R.drawable.ic_star_filled, R.drawable.tile_news, "Novedades", "Últimas actualizaciones") { showNews = true }
            }
        }
        if (showNews) NewsDialog { showNews = false }
        val studioAccount = account
        if (showStudio && studioAccount != null) {
            SkinStudioDialog(
                account = studioAccount,
                onManageAccount = {
                    showStudio = false
                    toAccount()
                },
                onDismissRequest = { showStudio = false }
            )
        }
    }
}

@Composable
private fun RowScope.HomeTile(icon: Int, art: Int, title: String, subtitle: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.weight(1f).fillMaxHeight(),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xE6141414),
        contentColor = Color.White,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
    ) {
        Box {
            Image(
                painterResource(art), null,
                modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight().fillMaxWidth(0.4f),
                contentScale = ContentScale.Crop
            )
            Column(
                modifier = Modifier.fillMaxHeight().fillMaxWidth(0.62f).padding(start = 16.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(24.dp))
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                Text(subtitle, style = MaterialTheme.typography.bodySmall, maxLines = 2)
            }
            Icon(
                painterResource(R.drawable.ic_keyboard_arrow_right), null,
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 8.dp)
            )
        }
    }
}
