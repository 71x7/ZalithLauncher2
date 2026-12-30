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

package com.movtery.zalithlauncher

import com.movtery.zalithlauncher.path.GLOBAL_CLIENT
import com.movtery.zalithlauncher.utils.network.NamedTextSource
import com.movtery.zalithlauncher.utils.network.safeBodyAsText
import io.ktor.client.request.get

fun launcherName(): String = BuildKeys.LAUNCHER_NAME

private const val UPDATE_INFO_URL =
    "https://github.com/71x7/ZalithLauncher2/releases/download/navidad-latest/latest.json"

/**
 * Fuentes remotas de información del proyecto.
 * Solo se consulta la información de actualización publicada en el repositorio de 71x7.
 */
@Suppress("UNUSED_PARAMETER")
fun projectInfoSources(
    path: String,
    mainland: Boolean = false
): List<NamedTextSource> =
    if (path == "v2/latest_version_md.json") {
        listOf(NamedTextSource("GitHub 71x7") { GLOBAL_CLIENT.get(UPDATE_INFO_URL).safeBodyAsText() })
    } else {
        emptyList()
    }
