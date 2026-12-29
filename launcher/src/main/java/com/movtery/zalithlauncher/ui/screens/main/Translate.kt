// Modificado por 71x7 (2026). GPL-3.0
package com.movtery.zalithlauncher.ui.screens.main

import android.content.Context
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

private val limit = Semaphore(3)

/** Traduce con MyMemory (gratis, con cupo diario). Si falla, deja el original. */
@Composable
internal fun translated(text: String): String {
    val context = LocalContext.current
    var result by remember(text) { mutableStateOf(text) }
    LaunchedEffect(text) {
        if (Locale.getDefault().language != "es" || text.isBlank()) return@LaunchedEffect
        val cache = context.getSharedPreferences("71x7_traducciones", Context.MODE_PRIVATE)
        cache.getString(text, null)?.let {
            result = it
            return@LaunchedEffect
        }
        limit.withPermit {
            withContext(Dispatchers.IO) { runCatching { translate(text) }.getOrNull() }
        }?.let {
            cache.edit().putString(text, it).apply()
            result = it
        }
    }
    return result
}

private fun translate(text: String): String =
    Regex("""(?s).{1,400}(?:\s+|$)|.{1,400}""").findAll(text).map { it.value }.joinToString("") { part ->
        if (part.isBlank()) return@joinToString part
        val query = URLEncoder.encode(part, "UTF-8")
        val connection = URL("https://api.mymemory.translated.net/get?langpair=en|es&q=$query")
            .openConnection().apply {
                connectTimeout = 8_000
                readTimeout = 8_000
            }
        val json = JSONObject(connection.getInputStream().bufferedReader().use { it.readText() })
        check(json.getInt("responseStatus") == 200)
        json.getJSONObject("responseData").getString("translatedText") + " "
    }.trim()
