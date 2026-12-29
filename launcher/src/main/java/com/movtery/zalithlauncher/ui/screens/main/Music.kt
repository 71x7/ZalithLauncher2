// Modificado por 71x7 (2026). GPL-3.0
package com.movtery.zalithlauncher.ui.screens.main

import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.movtery.zalithlauncher.R

/** Música de fondo con un audio elegido por el usuario. */
@Composable
internal fun MusicButton() {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val prefs = remember { context.getSharedPreferences("71x7_musica", Context.MODE_PRIVATE) }
    var track by remember { mutableStateOf(prefs.getString("track", null)) }
    var playing by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            track = uri.toString()
            prefs.edit().putString("track", track).apply()
            playing = true
        }
    }
    DisposableEffect(track, playing, owner) {
        val player = track?.takeIf { playing }?.let { MediaPlayer.create(context, Uri.parse(it)) }
        player?.isLooping = true
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START) player?.start()
            if (event == Lifecycle.Event.ON_STOP) player?.pause()
        }
        owner.lifecycle.addObserver(observer)
        onDispose {
            owner.lifecycle.removeObserver(observer)
            player?.release()
        }
    }
    SideButton(
        R.drawable.ic_music_note, if (playing) "Pausar" else "Música", playing,
        alwaysClickable = true,
        onLongClick = { picker.launch(arrayOf("audio/*")) }
    ) {
        if (track == null) picker.launch(arrayOf("audio/*")) else playing = !playing
    }
}
