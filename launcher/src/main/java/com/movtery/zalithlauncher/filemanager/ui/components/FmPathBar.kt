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

package com.movtery.zalithlauncher.filemanager.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R

/** 路径栏：后退、根目录、当前路径、视图切换、外部打开、刷新 */
@Composable
fun FmPathBar(
    path: String,
    canBack: Boolean,
    gridView: Boolean,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onJump: () -> Unit,
    onToggleView: () -> Unit,
    onBrowseExternal: () -> Unit,
    onRefresh: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PathBarButton(R.drawable.ic_arrow_back, R.string.fm_path_back, onBack, enabled = canBack)
        PathBarButton(R.drawable.ic_home_filled, R.string.fm_path_root, onHome)
        Surface(
            onClick = onJump,
            modifier = Modifier.weight(1f),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainer
        ) {
            Text(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                text = path,
                maxLines = 1,
                overflow = TextOverflow.StartEllipsis,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        PathBarButton(
            if (gridView) R.drawable.ic_list_down else R.drawable.ic_dashboard_filled,
            R.string.fm_path_toggle_view,
            onToggleView
        )
        PathBarButton(R.drawable.ic_exit_to_app, R.string.fm_browse_external, onBrowseExternal)
        PathBarButton(R.drawable.ic_refresh, R.string.generic_refresh, onRefresh)
    }
}

@Composable
private fun PathBarButton(
    icon: Int,
    description: Int,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    FilledTonalIconButton(onClick = onClick, enabled = enabled, shape = MaterialTheme.shapes.medium) {
        Icon(
            painter = painterResource(icon),
            contentDescription = stringResource(description)
        )
    }
}
