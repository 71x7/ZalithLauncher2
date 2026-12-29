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

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import java.io.File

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

        val mods by produceState(0, version) {
            value = withContext(Dispatchers.IO) {
                version?.let { current ->
                    File(current.getGameDir(), "mods").listFiles { file -> file.extension == "jar" }?.size
                } ?: 0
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
        val toVersions = {
            backStackViewModel.mainScreen.navigateTo(NormalNavKey.VersionsManager)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                Column(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically)
                ) {
                    Text(
                        text = version?.getVersionName() ?: "Sin instancias",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    version?.let { current ->
                        val info = current.getVersionInfo()
                        val summary = listOfNotNull(
                            info?.let { "Minecraft ${it.minecraftVersion}" },
                            info?.loaderInfos?.firstOrNull()?.loader?.displayName,
                            "$mods Mods"
                        ).joinToString("  ·  ")
                        Text(summary, style = MaterialTheme.typography.titleSmall)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            modifier = Modifier.height(52.dp).widthIn(min = 160.dp),
                            shape = RoundedCornerShape(10.dp),
                            onClick = { if (version == null) toVersions() else onLaunchGame(null) }
                        ) {
                            Icon(painterResource(R.drawable.ic_play_arrow_filled), contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Jugar", style = MaterialTheme.typography.titleMedium)
                        }
                        Box {
                            OutlinedButton(
                                modifier = Modifier.height(52.dp),
                                shape = RoundedCornerShape(10.dp),
                                onClick = { if (versions.isEmpty()) toVersions() else showVersions = true }
                            ) {
                                Text("Versiones")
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
                        version?.let { current ->
                            IconButton(
                                modifier = Modifier.size(52.dp),
                                onClick = { navigateToVersions(current) }
                            ) {
                                Icon(painterResource(R.drawable.ic_settings_filled), contentDescription = "Editar instancia")
                            }
                        }
                    }
                    TextButton(onClick = toAccount) {
                        Text(account?.username ?: "Iniciar sesión")
                    }
                }
                PetModelView(
                    modifier = Modifier.width(220.dp).fillMaxHeight(),
                    skin = skin,
                    arm = account?.skinModelType?.toArmModel(),
                    yaw = -0.5f,
                    animation = PetAnimation.Idle
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HomeTile(R.drawable.ic_group_filled, "Multijugador", "Juega con amigos") {
                    backStackViewModel.mainScreen.navigateTo(NormalNavKey.Multiplayer)
                }
                HomeTile(R.drawable.ic_star_filled, "Apariencia", "Skins y capas") { toAccount() }
                HomeTile(R.drawable.ic_info_outlined, "Novedades", "Noticias de Minecraft") { showNews = true }
            }
            //Aviso exigido por las condiciones adicionales de la licencia
            Text("71x7 Launcher · Versión modificada no oficial", style = MaterialTheme.typography.labelSmall)
        }
        if (showNews) NewsDialog { showNews = false }
    }
}

@Composable
private fun RowScope.HomeTile(icon: Int, title: String, subtitle: String, onClick: () -> Unit) {
    OutlinedCard(
        onClick = onClick,
        modifier = Modifier.weight(1f).height(84.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(20.dp))
                Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
            }
            Text(subtitle, style = MaterialTheme.typography.bodySmall, maxLines = 1)
        }
    }
}
