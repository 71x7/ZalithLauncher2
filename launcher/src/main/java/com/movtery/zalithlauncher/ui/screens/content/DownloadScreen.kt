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

package com.movtery.zalithlauncher.ui.screens.content

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformClasses
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.ui.screens.content.versions.ModsManagerScreen
import com.movtery.zalithlauncher.ui.screens.content.versions.ResourcePackManageScreen
import com.movtery.zalithlauncher.ui.screens.content.versions.SavesManagerScreen
import com.movtery.zalithlauncher.ui.screens.content.versions.ShadersManagerScreen
import com.movtery.zalithlauncher.ui.screens.main.InstancesDialog
import com.movtery.zalithlauncher.ui.screens.main.summaryText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.material3.NavigationRailItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.entryProvider
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.download.addon.favorites.FavoriteProjectsRepository
import com.movtery.zalithlauncher.game.download.addon.platform.Platform
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.AnimatedDirection
import com.movtery.zalithlauncher.ui.components.MarqueeText
import com.movtery.zalithlauncher.ui.components.animated
import com.movtery.zalithlauncher.ui.components.fadeEdge
import com.movtery.zalithlauncher.ui.components.rememberAnimatedContext
import com.movtery.zalithlauncher.ui.screens.NestedNavDisplay
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.TitledNavKey
import com.movtery.zalithlauncher.ui.screens.content.download.DownloadFavoritesScreen
import com.movtery.zalithlauncher.ui.screens.content.download.DownloadGameScreen
import com.movtery.zalithlauncher.ui.screens.content.download.DownloadModPackScreen
import com.movtery.zalithlauncher.ui.screens.content.download.DownloadModScreen
import com.movtery.zalithlauncher.ui.screens.content.download.DownloadResourcePackScreen
import com.movtery.zalithlauncher.ui.screens.content.download.DownloadSavesScreen
import com.movtery.zalithlauncher.ui.screens.content.download.DownloadShadersScreen
import com.movtery.zalithlauncher.ui.screens.content.download.addon.search.SearchIdScreen
import com.movtery.zalithlauncher.ui.screens.content.elements.CategoryIcon
import com.movtery.zalithlauncher.ui.screens.content.elements.CategoryItem
import com.movtery.zalithlauncher.ui.screens.navigateOnce
import com.movtery.zalithlauncher.ui.screens.onBack
import com.movtery.zalithlauncher.ui.screens.rememberTransitionSpec
import com.movtery.zalithlauncher.viewmodel.ErrorViewModel
import com.movtery.zalithlauncher.viewmodel.EventViewModel
import com.movtery.zalithlauncher.viewmodel.ModpackImportViewModel
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel

/**
 * 导航至DownloadScreen
 */
fun ScreenBackStackViewModel.navigateToDownload(targetScreen: TitledNavKey? = null) {
    downloadScreen.clearWith(targetScreen ?: downloadGameScreen)
    mainScreen.removeAndNavigateTo(
        removes = clearBeforeNavKeys,
        screenKey = downloadScreen,
        useClassEquality = true
    )
}

/**
 * 跳转到资源类型对应的下载分类屏幕，并进入项目详情页
 */
private fun ScreenBackStackViewModel.swapToCategoryAddon(
    platform: Platform,
    classes: PlatformClasses,
    projectId: String,
    iconUrl: String?
) {
    val targetScreen = when (classes) {
        PlatformClasses.MOD -> downloadModScreen
        PlatformClasses.MOD_PACK -> downloadModPackScreen
        PlatformClasses.RESOURCE_PACK -> downloadResourcePackScreen
        PlatformClasses.SAVES -> downloadSavesScreen
        PlatformClasses.SHADERS -> downloadShadersScreen
    }
    navigateToDownload(
        targetScreen = targetScreen.apply {
            navigateTo(
                NormalNavKey.DownloadAddon(
                    platform = platform,
                    projectId = projectId,
                    classes = classes,
                    iconUrl = iconUrl
                )
            )
        }
    )
}

/** Categorías del Workspace: descargas (Explorar) y su gestor de instalados. */
private enum class WorkspaceCategory(val title: String, val icon: Int, val hasInstalled: Boolean) {
    MODS("Mods", R.drawable.ic_extension_outlined, true),
    MODPACKS("Modpacks", R.drawable.ic_package_2_outlined, false),
    SHADERS("Shaders", R.drawable.ic_lightbulb, true),
    TEXTURES("Texturas", R.drawable.ic_format_paint_outlined, true),
    WORLDS("Mundos", R.drawable.ic_public, true)
}

private fun ScreenBackStackViewModel.keyOf(category: WorkspaceCategory): TitledNavKey = when (category) {
    WorkspaceCategory.MODS -> downloadModScreen
    WorkspaceCategory.MODPACKS -> downloadModPackScreen
    WorkspaceCategory.SHADERS -> downloadShadersScreen
    WorkspaceCategory.TEXTURES -> downloadResourcePackScreen
    WorkspaceCategory.WORLDS -> downloadSavesScreen
}

@Composable
fun DownloadScreen(
    key: NestedNavKey.Download,
    backScreenViewModel: ScreenBackStackViewModel,
    modpackImportViewModel: ModpackImportViewModel,
    eventViewModel: EventViewModel,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit
) {
    //进入下载屏幕时确保收藏仓库完成初始化
    LaunchedEffect(Unit) {
        FavoriteProjectsRepository.ensureLoaded()
    }

    BaseScreen(
        screenKey = key,
        currentKey = backScreenViewModel.mainScreen.currentKey,
        useClassEquality = true
    ) { isVisible: Boolean ->
        val version by VersionsManager.currentVersion.collectAsStateWithLifecycle()
        val currentKey = backScreenViewModel.downloadScreen.currentKey
        val category = WorkspaceCategory.entries.firstOrNull { backScreenViewModel.keyOf(it) === currentKey }
        var installed by rememberSaveable { mutableStateOf(false) }
        LaunchedEffect(category) { installed = false }
        val showInstalled = installed && category?.hasInstalled == true && version != null

        val installedCount by produceState<Int?>(null, version, category) {
            value = withContext(Dispatchers.IO) {
                val current = version
                if (category == WorkspaceCategory.MODS && current != null) {
                    File(current.getGameDir(), "mods").listFiles { f -> f.extension == "jar" }?.size ?: 0
                } else null
            }
        }

        Row(modifier = Modifier.fillMaxSize()) {
            WorkspaceSidebar(
                modifier = Modifier.fillMaxHeight(),
                isVisible = isVisible,
                backStack = key.backStack,
                backScreenViewModel = backScreenViewModel,
                currentKey = currentKey,
                category = category,
                version = version,
                onFiles = {
                    version?.let {
                        eventViewModel.sendEvent(
                            EventViewModel.Event.OpenFileManager(rootPath = it.getGameDir().absolutePath)
                        )
                    }
                },
                onAppearance = {
                    backScreenViewModel.mainScreen.navigateTo(NormalNavKey.AccountManager(FirstLoginMenu.NONE))
                }
            )
            Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                if (category != null) {
                    WorkspaceHeader(
                        title = category.title,
                        showToggle = category.hasInstalled,
                        installed = showInstalled,
                        installedCount = installedCount,
                        onChange = { installed = it }
                    )
                }
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    val current = version
                    if (showInstalled && current != null && category != null) {
                        InstalledContent(
                            category = category,
                            version = current,
                            backScreenViewModel = backScreenViewModel,
                            eventViewModel = eventViewModel,
                            onExplore = { installed = false },
                            submitError = submitError
                        )
                    } else {
                        NavigationUI(
                            key = key,
                            backScreenViewModel = backScreenViewModel,
                            eventViewModel = eventViewModel,
                            modpackImportViewModel = modpackImportViewModel,
                            submitError = submitError,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkspaceHeader(
    title: String,
    showToggle: Boolean,
    installed: Boolean,
    installedCount: Int?,
    onChange: (Boolean) -> Unit
) {
    val line = MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Column {
            Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
            Text(
                "Explora, instala y administra tus ${title.lowercase()}",
                style = MaterialTheme.typography.bodySmall,
                color = line.copy(alpha = 0.65f)
            )
        }
        if (showToggle) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, line.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(false to "Explorar", true to (if (installedCount != null) "Instalados  $installedCount" else "Instalados"))
                    .forEach { (isInstalled, label) ->
                        val selected = installed == isInstalled
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) line.copy(alpha = 0.18f) else Color.Transparent)
                                .clickable { onChange(isInstalled) }
                                .padding(horizontal = 18.dp, vertical = 9.dp)
                        ) {
                            Text(
                                label,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
            }
        }
    }
}

/** Gestores de contenido instalado, reutilizados dentro del Workspace. */
@Composable
private fun InstalledContent(
    category: WorkspaceCategory,
    version: Version,
    backScreenViewModel: ScreenBackStackViewModel,
    eventViewModel: EventViewModel,
    onExplore: () -> Unit,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit
) {
    //Las pantallas de gestión comprueban que la pantalla principal sea VersionSettings (solo por clase)
    val hostKey = remember(version) { NestedNavKey.VersionSettings(version) }
    val toMain = { backScreenViewModel.mainScreen.clearWith(NormalNavKey.LauncherMain) }
    when (category) {
        WorkspaceCategory.MODS -> ModsManagerScreen(
            mainScreenKey = hostKey,
            versionsScreenKey = NormalNavKey.Versions.ModsManager,
            version = version,
            backToMainScreen = toMain,
            swapToDownload = onExplore,
            onSwapMoreInfo = { projectId, platform ->
                backScreenViewModel.mainScreen.removeAndNavigateTo(
                    NestedNavKey.AddonInfo::class,
                    NestedNavKey.AddonInfo(platform, projectId, PlatformClasses.MOD)
                )
            },
            onSwapModifyVersion = {
                backScreenViewModel.mainScreen.navigateTo(
                    screenKey = NestedNavKey.VersionSettings(version),
                    useClassEquality = true
                )
            },
            eventViewModel = eventViewModel,
            submitError = submitError
        )
        WorkspaceCategory.SHADERS -> ShadersManagerScreen(
            mainScreenKey = hostKey,
            versionsScreenKey = NormalNavKey.Versions.ShadersManager,
            version = version,
            backToMainScreen = toMain,
            swapToDownload = onExplore,
            submitError = submitError
        )
        WorkspaceCategory.TEXTURES -> ResourcePackManageScreen(
            mainScreenKey = hostKey,
            versionsScreenKey = NormalNavKey.Versions.ResourcePackManager,
            version = version,
            backToMainScreen = toMain,
            swapToDownload = onExplore,
            submitError = submitError
        )
        WorkspaceCategory.WORLDS -> SavesManagerScreen(
            mainScreenKey = hostKey,
            versionsScreenKey = NormalNavKey.Versions.SavesManager,
            version = version,
            backToMainScreen = toMain,
            swapToDownload = onExplore,
            onQuickPlay = { target, saveName ->
                eventViewModel.sendEvent(
                    EventViewModel.Event.Launch.PlaySave(version = target, saveName = saveName)
                )
            },
            submitError = submitError
        )
        WorkspaceCategory.MODPACKS -> Unit
    }
}

@Composable
private fun WorkspaceSidebar(
    modifier: Modifier = Modifier,
    isVisible: Boolean,
    backStack: NavBackStack<TitledNavKey>,
    backScreenViewModel: ScreenBackStackViewModel,
    currentKey: TitledNavKey?,
    category: WorkspaceCategory?,
    version: Version?,
    onFiles: () -> Unit,
    onAppearance: () -> Unit
) {
    val ctx = rememberAnimatedContext(isVisible = isVisible)
    val line = MaterialTheme.colorScheme.onSurface
    var showInstances by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .width(236.dp)
            .animated(ctx, from = AnimatedDirection.Left)
            .verticalScroll(scrollState)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        //Tarjeta de la instancia activa: abre el selector
        Surface(
            onClick = { showInstances = true },
            modifier = Modifier.fillMaxWidth().height(76.dp),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, line.copy(alpha = 0.3f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        version?.getVersionName() ?: "Sin instancias",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        version?.summaryText() ?: "Pulsa para crear una",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(painterResource(R.drawable.ic_keyboard_arrow_down), null)
            }
        }
        Spacer(Modifier.height(8.dp))
        WorkspaceCategory.entries.forEach { item ->
            SidebarItem(item.icon, item.title, category == item) {
                backStack.navigateOnce(backScreenViewModel.keyOf(item))
            }
        }
        SidebarItem(R.drawable.ic_folder_filled, "Archivos", false, onClick = onFiles)
        SidebarItem(R.drawable.ic_checkroom, "Apariencia", false, onClick = onAppearance)
        HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp).alpha(0.4f),
            color = line
        )
        SidebarItem(R.drawable.ic_sports_esports_outlined, "Juego", currentKey === backScreenViewModel.downloadGameScreen) {
            backStack.navigateOnce(backScreenViewModel.downloadGameScreen)
        }
        SidebarItem(R.drawable.ic_card, "Por ID", currentKey == NormalNavKey.SearchId) {
            backStack.navigateOnce(NormalNavKey.SearchId)
        }
        SidebarItem(R.drawable.ic_favorite_outlined, "Favoritos", currentKey === backScreenViewModel.downloadFavoritesScreen) {
            backStack.navigateOnce(backScreenViewModel.downloadFavoritesScreen)
        }
        if (version != null) {
            Spacer(Modifier.height(8.dp))
            Surface(
                modifier = Modifier.fillMaxWidth().height(44.dp),
                shape = RoundedCornerShape(12.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, line.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(line))
                    Text("Listo para jugar", style = MaterialTheme.typography.titleSmall)
                }
            }
        }
    }

    if (showInstances) {
        InstancesDialog(
            onClose = { showInstances = false },
            onCreate = { backStack.navigateOnce(backScreenViewModel.downloadGameScreen) },
            onEdit = { target ->
                backScreenViewModel.mainScreen.navigateTo(
                    screenKey = NestedNavKey.VersionSettings(target),
                    useClassEquality = true
                )
            }
        )
    }
}

@Composable
private fun SidebarItem(icon: Int, label: String, selected: Boolean, onClick: () -> Unit) {
    val line = MaterialTheme.colorScheme.onSurface
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(46.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) line.copy(alpha = 0.16f) else Color.Transparent
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(painterResource(icon), null, Modifier.size(24.dp))
            Text(
                label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun NavigationUI(
    key: NestedNavKey.Download,
    backScreenViewModel: ScreenBackStackViewModel,
    eventViewModel: EventViewModel,
    modpackImportViewModel: ModpackImportViewModel,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit,
    modifier: Modifier = Modifier
) {
    val backStack = key.backStack
    val stackTopKey = backStack.lastOrNull()
    LaunchedEffect(stackTopKey) {
        backScreenViewModel.downloadScreen.currentKey = stackTopKey
    }

    if (backStack.isNotEmpty()) {
        NestedNavDisplay(
            ownerKey = key,
            backStack = backStack,
            modifier = modifier,
            onBack = {
                onBack(backStack)
            },
            transitionSpec = rememberTransitionSpec(),
            popTransitionSpec = rememberTransitionSpec(),
            entryProvider = entryProvider {
                entry<NestedNavKey.DownloadGame> { key ->
                    DownloadGameScreen(
                        key = key,
                        mainScreenKey = backScreenViewModel.mainScreen.currentKey,
                        downloadScreenKey = backScreenViewModel.downloadScreen.currentKey,
                        downloadGameScreenKey = backScreenViewModel.downloadGameScreen.currentKey,
                        onCurrentKeyChange = { newKey ->
                            backScreenViewModel.downloadGameScreen.currentKey = newKey
                        },
                        eventViewModel = eventViewModel
                    )
                }
                entry<NestedNavKey.DownloadModPack> { key ->
                    DownloadModPackScreen(
                        key = key,
                        mainScreenKey = backScreenViewModel.mainScreen.currentKey,
                        downloadScreenKey = backScreenViewModel.downloadScreen.currentKey,
                        downloadModPackScreenKey = backScreenViewModel.downloadModPackScreen.currentKey,
                        onCurrentKeyChange = { newKey ->
                            backScreenViewModel.downloadModPackScreen.currentKey = newKey
                        },
                        eventViewModel = eventViewModel,
                        importerViewModel = modpackImportViewModel
                    )
                }
                entry<NestedNavKey.DownloadMod> { key ->
                    DownloadModScreen(
                        key = key,
                        mainScreenKey = backScreenViewModel.mainScreen.currentKey,
                        downloadScreenKey = backScreenViewModel.downloadScreen.currentKey,
                        downloadModScreenKey = backScreenViewModel.downloadModScreen.currentKey,
                        onCurrentKeyChange = { newKey ->
                            backScreenViewModel.downloadModScreen.currentKey = newKey
                        },
                        submitError = submitError,
                        eventViewModel = eventViewModel
                    )
                }
                entry<NestedNavKey.DownloadResourcePack> { key ->
                    DownloadResourcePackScreen(
                        key = key,
                        mainScreenKey = backScreenViewModel.mainScreen.currentKey,
                        downloadScreenKey = backScreenViewModel.downloadScreen.currentKey,
                        downloadResourcePackScreenKey = backScreenViewModel.downloadResourcePackScreen.currentKey,
                        onCurrentKeyChange = { newKey ->
                            backScreenViewModel.downloadResourcePackScreen.currentKey = newKey
                        },
                        submitError = submitError,
                        eventViewModel = eventViewModel
                    )
                }
                entry<NestedNavKey.DownloadSaves> { key ->
                    DownloadSavesScreen(
                        key = key,
                        mainScreenKey = backScreenViewModel.mainScreen.currentKey,
                        downloadScreenKey = backScreenViewModel.downloadScreen.currentKey,
                        downloadSavesScreenKey = backScreenViewModel.downloadSavesScreen.currentKey,
                        onCurrentKeyChange = { newKey ->
                            backScreenViewModel.downloadSavesScreen.currentKey = newKey
                        },
                        submitError = submitError,
                        eventViewModel = eventViewModel
                    )
                }
                entry<NestedNavKey.DownloadShaders> { key ->
                    DownloadShadersScreen(
                        key = key,
                        mainScreenKey = backScreenViewModel.mainScreen.currentKey,
                        downloadScreenKey = backScreenViewModel.downloadScreen.currentKey,
                        downloadShadersScreenKey = backScreenViewModel.downloadShadersScreen.currentKey,
                        onCurrentKeyChange = { newKey ->
                            backScreenViewModel.downloadShadersScreen.currentKey = newKey
                        },
                        submitError = submitError,
                        eventViewModel = eventViewModel
                    )
                }
                entry<NormalNavKey.SearchId> {
                    SearchIdScreen(
                        mainScreenKey = backScreenViewModel.mainScreen.currentKey,
                        downloadScreenKey = backScreenViewModel.downloadScreen.currentKey,
                        swapToDownload = { platform, classes, projectId, iconUrl ->
                            backScreenViewModel.swapToCategoryAddon(platform, classes, projectId, iconUrl)
                        },
                        openLink = { link ->
                            eventViewModel.sendEvent(EventViewModel.Event.OpenLink(link))
                        }
                    )
                }
                entry<NestedNavKey.DownloadFavorites> { key ->
                    DownloadFavoritesScreen(
                        key = key,
                        mainScreenKey = backScreenViewModel.mainScreen.currentKey,
                        downloadScreenKey = backScreenViewModel.downloadScreen.currentKey,
                        downloadFavoritesScreenKey = backScreenViewModel.downloadFavoritesScreen.currentKey,
                        onCurrentKeyChange = { newKey ->
                            backScreenViewModel.downloadFavoritesScreen.currentKey = newKey
                        },
                        swapToDownload = { platform, classes, projectId, iconUrl ->
                            backScreenViewModel.swapToCategoryAddon(platform, classes, projectId, iconUrl)
                        }
                    )
                }
            }
        )
    } else {
        Box(modifier)
    }
}