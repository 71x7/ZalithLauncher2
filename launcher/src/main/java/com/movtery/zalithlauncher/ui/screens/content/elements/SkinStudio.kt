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

package com.movtery.zalithlauncher.ui.screens.content.elements

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Button
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.os.Build
import android.provider.MediaStore
import android.view.TextureView
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.movtery.petlib.PetPose
import com.movtery.zalithlauncher.BuildKeys
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.account.Account
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.account.wardrobe.toArmModel
import com.movtery.zalithlauncher.ui.components.PetModelView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** 背景：自上而下的渐变；null 表示透明 */
private val BACKGROUNDS: List<List<Color>?> = listOf(
    listOf(Color(0xFFF6B5C8), Color(0xFF6E8B5A)),
    listOf(Color(0xFF7FD6F5), Color(0xFF0B2B45)),
    listOf(Color(0xFF2E4A2B), Color(0xFF0F1A12)),
    listOf(Color(0xFF8FA8F0), Color(0xFFF2B880)),
    listOf(Color(0xFFB79CE8), Color(0xFF2C3E66)),
    null
)

private val FORMATS = listOf("1:1" to 1f, "16:9" to 16f / 9f, "9:16" to 9f / 16f)

private fun radians(degrees: Float) = Math.toRadians(degrees.toDouble()).toFloat()

/** 皮肤工作室：摆姿势、选背景并导出图片 */
@Composable
fun SkinStudioDialog(
    account: Account,
    onManageAccount: () -> Unit,
    onDismissRequest: () -> Unit
) {
    val context = LocalContext.current

    var background by remember { mutableIntStateOf(0) }
    var format by remember { mutableIntStateOf(0) }
    var selfie by remember { mutableStateOf(false) }
    var duo by remember { mutableStateOf(false) }
    var turn by remember { mutableFloatStateOf(-10f) }
    var tilt by remember { mutableFloatStateOf(0f) }
    var rightArm by remember { mutableFloatStateOf(6f) }
    var leftArm by remember { mutableFloatStateOf(9f) }

    val partner = remember(account) {
        AccountsManager.accountsFlow.value.firstOrNull { it != account } ?: account
    }
    val views = remember { arrayOfNulls<TextureView>(2) }
    val ratio = FORMATS[format].second
    val pose = PetPose(
        headPitch = radians(tilt),
        abductLeft = radians(leftArm),
        abductRight = radians(rightArm),
        raiseRight = if (selfie) radians(-95f) else 0f
    )

    fun export(share: Boolean) {
        runCatching {
            val models = views.take(if (duo) 2 else 1).map { it?.bitmap ?: error("Vista no disponible") }
            val image = composeImage(BACKGROUNDS[background], ratio, models)
            if (share) shareImage(context, image) else saveImage(context, image)
        }.onSuccess {
            if (!share) Toast.makeText(context, R.string.skin_studio_saved, Toast.LENGTH_SHORT).show()
        }.onFailure {
            Toast.makeText(context, it.message ?: it.toString(), Toast.LENGTH_LONG).show()
        }
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            shape = MaterialTheme.shapes.extraLarge
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    val colors = BACKGROUNDS[background]
                    Row(
                        modifier = Modifier
                            .aspectRatio(ratio)
                            .clip(MaterialTheme.shapes.large)
                            .background(
                                if (colors != null) Brush.verticalGradient(colors)
                                else Brush.verticalGradient(listOf(Color.DarkGray, Color.DarkGray))
                            )
                    ) {
                        StudioModel(
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            account = account,
                            yaw = radians(turn),
                            pose = pose,
                            onTextureView = { views[0] = it }
                        )
                        if (duo) {
                            StudioModel(
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                account = partner,
                                yaw = radians(-turn),
                                pose = pose,
                                onTextureView = { views[1] = it }
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    //Cabecera: volver, título en una línea y atajo para cambiar skin
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(onClick = onDismissRequest) {
                            Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = stringResource(R.string.generic_close))
                        }
                        Text(
                            modifier = Modifier.weight(1f),
                            text = stringResource(R.string.skin_studio_title, BuildKeys.LAUNCHER_NAME),
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        IconButton(onClick = onManageAccount) {
                            Icon(painterResource(R.drawable.ic_checkroom), contentDescription = stringResource(R.string.skin_studio_change_skin))
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        //Formato: tres segmentos del mismo ancho
                        StudioSegments(
                            labels = FORMATS.map { it.first },
                            selected = format
                        ) { format = it }
                        //Fondos: seis casillas repartidas de forma simétrica
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BACKGROUNDS.forEachIndexed { index, colors ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(MaterialTheme.shapes.small)
                                        .background(
                                            Brush.verticalGradient(colors ?: listOf(Color.Gray, Color.LightGray))
                                        )
                                        .border(
                                            width = if (background == index) 3.dp else 1.dp,
                                            color = if (background == index) MaterialTheme.colorScheme.onSurface
                                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f),
                                            shape = MaterialTheme.shapes.small
                                        )
                                        .clickable { background = index }
                                )
                            }
                        }
                        //Foto en dúo, a todo el ancho
                        Surface(
                            onClick = { duo = !duo },
                            modifier = Modifier.fillMaxWidth().height(46.dp),
                            shape = MaterialTheme.shapes.medium,
                            color = if (duo) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f) else Color.Transparent,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                            ) {
                                Icon(painterResource(R.drawable.ic_group_filled), null, Modifier.size(20.dp))
                                Text(stringResource(R.string.skin_studio_duo), fontWeight = FontWeight.Medium)
                            }
                        }
                        //Libre / Selfi
                        StudioSegments(
                            labels = listOf(
                                stringResource(R.string.skin_studio_free),
                                stringResource(R.string.skin_studio_selfie)
                            ),
                            selected = if (selfie) 1 else 0
                        ) { selfie = it == 1 }
                        Text("Editar pose", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        PoseSlider(R.string.skin_studio_turn, turn, -180f..180f) { turn = it }
                        PoseSlider(R.string.skin_studio_tilt, tilt, -30f..30f) { tilt = it }
                        PoseSlider(R.string.skin_studio_right_arm, rightArm, 0f..160f) { rightArm = it }
                        PoseSlider(R.string.skin_studio_left_arm, leftArm, 0f..160f) { leftArm = it }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            modifier = Modifier.size(52.dp),
                            contentPadding = PaddingValues(0.dp),
                            shape = MaterialTheme.shapes.medium,
                            onClick = { export(share = true) }
                        ) {
                            Icon(painterResource(R.drawable.ic_share_filled), contentDescription = stringResource(R.string.generic_share))
                        }
                        Button(
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = MaterialTheme.shapes.medium,
                            onClick = { export(share = false) }
                        ) {
                            Text(stringResource(R.string.generic_save), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

/** Selector segmentado con segmentos del mismo ancho. */
@Composable
private fun StudioSegments(labels: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val line = MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .border(1.dp, line.copy(alpha = 0.3f), MaterialTheme.shapes.medium)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        labels.forEachIndexed { index, label ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(if (index == selected) line.copy(alpha = 0.18f) else Color.Transparent)
                    .clickable { onSelect(index) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    fontWeight = if (index == selected) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun StudioModel(
    modifier: Modifier,
    account: Account,
    yaw: Float,
    pose: PetPose,
    onTextureView: (TextureView) -> Unit
) {
    val skin by produceState<ByteArray?>(null, account) {
        value = withContext(Dispatchers.IO) {
            account.getSkinFile().takeIf { it.exists() }?.readBytes()
        }
    }
    val cape by produceState<ByteArray?>(null, account) {
        value = withContext(Dispatchers.IO) {
            account.getCapeFile().takeIf { it.exists() }?.readBytes()
        }
    }
    PetModelView(
        modifier = modifier,
        skin = skin,
        cape = cape,
        arm = account.skinModelType.toArmModel(),
        yaw = yaw,
        pose = pose,
        dragYaw = false,
        gazeEnabled = false,
        onTextureView = onTextureView
    )
}

@Composable
private fun PoseSlider(
    label: Int,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            modifier = Modifier.weight(1f),
            text = stringResource(label),
            style = MaterialTheme.typography.bodyMedium
        )
        Slider(
            modifier = Modifier.weight(1.6f),
            value = value,
            onValueChange = onChange,
            valueRange = range
        )
        Text(text = " ${value.toInt()}°", style = MaterialTheme.typography.bodySmall)
    }
}

/** 将背景与各模型画面合成为一张图片，模型按显示时的布局等分横向排列 */
private fun composeImage(colors: List<Color>?, ratio: Float, models: List<Bitmap>): Bitmap {
    val width = if (ratio >= 1f) (1080 * ratio).toInt() else 1080
    val height = if (ratio >= 1f) 1080 else (1080 / ratio).toInt()
    val result = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(result)
    if (colors != null) {
        val paint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                colors[0].toArgb(), colors[1].toArgb(), Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    }
    val slot = width.toFloat() / models.size
    val filter = Paint(Paint.FILTER_BITMAP_FLAG)
    models.forEachIndexed { index, model ->
        canvas.drawBitmap(model, null, RectF(slot * index, 0f, slot * (index + 1), height.toFloat()), filter)
    }
    return result
}

private fun Bitmap.writeTo(file: File) {
    file.outputStream().use { compress(Bitmap.CompressFormat.PNG, 100, it) }
}

private fun saveImage(context: Context, image: Bitmap) {
    val name = "skin_${System.currentTimeMillis()}.png"
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
        //旧系统写入应用外部目录，无需存储权限
        image.writeTo(File(context.getExternalFilesDir(null), name))
        return
    }
    val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, name)
        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
        put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/${BuildKeys.LAUNCHER_IDENTIFIER}")
    }
    val resolver = context.contentResolver
    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        ?: error("No se pudo crear la imagen")
    resolver.openOutputStream(uri)?.use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
        ?: error("No se pudo escribir la imagen")
}

private fun shareImage(context: Context, image: Bitmap) {
    val file = File(context.cacheDir, "skin_studio.png")
    image.writeTo(file)
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, null))
}
