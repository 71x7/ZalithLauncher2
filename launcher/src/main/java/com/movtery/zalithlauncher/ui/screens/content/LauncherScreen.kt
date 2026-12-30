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

import com.movtery.zalithlauncher.ui.screens.content.elements.SkinStudioDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.petlib.PetAnimation
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.account.wardrobe.toArmModel
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.PetModelView
import com.movtery.zalithlauncher.ui.guide.GuideKeys
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.main.NewsDialog
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.movtery.zalithlauncher.ui.screens.main.SkinHead
import com.movtery.zalithlauncher.ui.screens.main.summaryText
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
        val skin by produceState<ByteArray?>(null, account) {
            value = withContext(Dispatchers.IO) {
                account?.getSkinFile()?.takeIf { it.exists() }?.readBytes()
            }
        }
        val toAccount = {
            backStackViewModel.mainScreen.navigateTo(NormalNavKey.AccountManager(FirstLoginMenu.NONE))
        }
        val openStudio: () -> Unit = {
            if (account != null) showStudio = true else toAccount()
        }
        val toDownload = { backStackViewModel.navigateToDownload() }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                Column(
                    modifier = Modifier.fillMaxHeight().fillMaxWidth(0.6f),
                    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
                ) {
                    lastPlayed?.let {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(painterResource(R.drawable.ic_history), null, Modifier.size(20.dp))
                            Text(
                                SimpleDateFormat("d MMM yyyy", Locale("es")).format(Date(it)),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                    Text(
                        text = version?.getVersionName() ?: "Sin instancias",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    version?.let { current ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Image(painterResource(R.drawable.img_minecraft), null, Modifier.size(24.dp))
                            Text(
                                "${current.summaryText()}  ·  $mods Mods",
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        //Botón dividido: jugar + selector de instancia
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ) {
                            Row(Modifier.height(56.dp), verticalAlignment = Alignment.CenterVertically) {
                                Row(
                                    modifier = Modifier
                                        .clickable { if (version == null) toDownload() else onLaunchGame(null) }
                                        .fillMaxHeight()
                                        .padding(horizontal = 24.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(painterResource(R.drawable.ic_play_arrow_filled), null, Modifier.size(28.dp))
                                    Text("Jugar", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                }
                                Box(Modifier.width(1.dp).height(28.dp).background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.4f)))
                                Box {
                                    Box(
                                        modifier = Modifier
                                            .clickable { if (versions.isEmpty()) toDownload() else showVersions = true }
                                            .fillMaxHeight()
                                            .padding(horizontal = 14.dp),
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
                        OutlinedButton(
                            modifier = Modifier.height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)),
                            onClick = toDownload
                        ) {
                            Icon(painterResource(R.drawable.ic_download), null, Modifier.size(22.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Versiones", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                    version?.let { current ->
                        TextButton(onClick = { navigateToVersions(current) }) {
                            Icon(painterResource(R.drawable.ic_settings_filled), null, Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Ajustes de la instancia")
                        }
                    }
                }
                //Personaje grande a la derecha y lápiz para cambiarlo
                PetModelView(
                    modifier = Modifier.align(Alignment.CenterEnd).width(300.dp).fillMaxHeight(),
                    skin = skin,
                    arm = account?.skinModelType?.toArmModel(),
                    yaw = -0.5f,
                    animation = PetAnimation.Idle
                )
                Surface(
                    onClick = openStudio,
                    modifier = Modifier.align(Alignment.BottomEnd).size(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(painterResource(R.drawable.ic_edit_outlined), contentDescription = "Cambiar apariencia")
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().height(96.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                HomeTile(R.drawable.ic_group_filled, "Multijugador", "Juega con amigos", 0.10f) {
                    backStackViewModel.mainScreen.navigateTo(NormalNavKey.Multiplayer)
                }
                HomeTile(R.drawable.ic_checkroom, "Apariencia", "Skins y capas", 0.16f) { openStudio() }
                HomeTile(R.drawable.ic_notifications, "Novedades", "Noticias de Minecraft", 0.22f) { showNews = true }
            }
            //Aviso exigido por las condiciones adicionales de la licencia
            Text("71x7 Launcher · Versión modificada no oficial", style = MaterialTheme.typography.labelSmall)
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
private fun RowScope.HomeTile(icon: Int, title: String, subtitle: String, shade: Float, onClick: () -> Unit) {
    val line = MaterialTheme.colorScheme.onSurface
    Surface(
        onClick = onClick,
        modifier = Modifier.weight(1f).fillMaxHeight(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, line.copy(alpha = 0.3f))
    ) {
        Box(
            Modifier.background(Brush.horizontalGradient(listOf(Color.Transparent, line.copy(alpha = shade))))
        ) {
            Icon(
                painterResource(icon), null,
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 18.dp).size(56.dp).alpha(0.25f)
            )
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(24.dp))
                    Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
            }
        }
    }
}
