// Modificado por 71x7 (2026). GPL-3.0
package com.movtery.zalithlauncher.upgrade

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.movtery.zalithlauncher.utils.network.downloadFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.commons.compress.compressors.bzip2.BZip2CompressorInputStream
import java.io.BufferedInputStream
import java.io.DataInputStream
import java.io.File
import java.io.FileInputStream
import java.io.InputStream
import java.io.RandomAccessFile
import java.security.MessageDigest

/**
 * Actualización diferencial: descarga solo un parche (bsdiff) con lo que cambió entre
 * el APK instalado y el nuevo, reconstruye el APK nuevo y lo instala.
 */
object DeltaUpdater {
    /** El parche solo es válido si el APK instalado es exactamente aquel sobre el que se creó. */
    fun canUse(context: Context, file: RemoteData.RemoteFile): Boolean {
        val from = file.patchFromSha256 ?: return false
        if (file.patchUri == null || file.sha256 == null) return false
        return runCatching { sha256(File(context.applicationInfo.sourceDir)).equals(from, true) }.getOrDefault(false)
    }

    /**
     * @param progress 0f..1f
     * @return true si se pudo preparar e iniciar la instalación
     */
    suspend fun update(context: Context, file: RemoteData.RemoteFile, progress: (Float, String) -> Unit): Boolean =
        withContext(Dispatchers.IO) {
            val dir = File(context.cacheDir, "update").apply { deleteRecursively(); mkdirs() }
            val patch = File(dir, "update.patch")
            val out = File(dir, "update.apk")
            try {
                val total = file.patchSize.coerceAtLeast(1L)
                progress(0f, "Descargando cambios")
                var downloaded = 0L
                downloadFile(file.patchUri!!, patch) { delta ->
                    downloaded += delta
                    progress((0.5f * downloaded / total).coerceIn(0f, 0.5f), "Descargando cambios")
                }
                progress(0.5f, "Aplicando cambios")
                BsPatch.apply(File(context.applicationInfo.sourceDir), patch, out) { progress(0.5f + 0.4f * it, "Aplicando cambios") }
                progress(0.92f, "Verificando")
                if (!sha256(out).equals(file.sha256, true)) { dir.deleteRecursively(); return@withContext false }
                progress(1f, "Listo")
                install(context, out)
                true
            } catch (e: Throwable) {
                dir.deleteRecursively()
                false
            }
        }

    private fun install(context: Context, apk: File) {
        val uri = FileProvider.getUriForFile(context, context.packageName + ".provider", apk)
        context.startActivity(
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    private fun sha256(file: File): String {
        val md = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { input ->
            val buf = ByteArray(1 shl 16)
            while (true) { val n = input.read(buf); if (n < 0) break; md.update(buf, 0, n) }
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }
}

/** Implementación de bspatch (formato BSDIFF40) en streaming. */
internal object BsPatch {
    private fun offtin(b: ByteArray, o: Int): Long {
        var y = (b[o + 7].toLong() and 0x7F)
        for (i in 6 downTo 0) y = y * 256 + (b[o + i].toLong() and 0xFF)
        return if (b[o + 7].toInt() and 0x80 != 0) -y else y
    }

    private fun bz(patch: File, start: Long): InputStream {
        val fis = FileInputStream(patch)
        var left = start
        while (left > 0) { val s = fis.skip(left); if (s <= 0) throw IllegalStateException("parche corto"); left -= s }
        return BZip2CompressorInputStream(BufferedInputStream(fis, 1 shl 16))
    }

    fun apply(oldFile: File, patch: File, out: File, onProgress: (Float) -> Unit) {
        val hdr = ByteArray(32)
        FileInputStream(patch).use { DataInputStream(it).readFully(hdr) }
        require(String(hdr, 0, 8, Charsets.US_ASCII) == "BSDIFF40") { "Parche no válido" }
        val ctrlLen = offtin(hdr, 8)
        val diffLen = offtin(hdr, 16)
        val newSize = offtin(hdr, 24)
        require(ctrlLen >= 0 && diffLen >= 0 && newSize >= 0)

        val ctrl = DataInputStream(bz(patch, 32))
        val diff = DataInputStream(bz(patch, 32 + ctrlLen))
        val extra = DataInputStream(bz(patch, 32 + ctrlLen + diffLen))
        val c = ByteArray(24)
        val buf = ByteArray(1 shl 16)
        val oldBuf = ByteArray(1 shl 16)
        try {
            RandomAccessFile(oldFile, "r").use { old ->
                val oldSize = old.length()
                out.outputStream().buffered(1 shl 16).use { os ->
                    var oldPos = 0L
                    var newPos = 0L
                    while (newPos < newSize) {
                        ctrl.readFully(c)
                        val x = offtin(c, 0)
                        val y = offtin(c, 8)
                        val z = offtin(c, 16)
                        require(x >= 0 && y >= 0 && newPos + x <= newSize) { "Parche dañado" }
                        var left = x
                        while (left > 0) {
                            val n = minOf(left, buf.size.toLong()).toInt()
                            diff.readFully(buf, 0, n)
                            //leer del APK antiguo (lo que quede fuera del archivo cuenta como 0)
                            java.util.Arrays.fill(oldBuf, 0, n, 0)
                            val from = maxOf(oldPos, 0L)
                            if (from < oldSize && oldPos + n > 0) {
                                old.seek(from)
                                val skip = (from - oldPos).toInt()
                                val want = minOf((n - skip).toLong(), oldSize - from).toInt()
                                old.readFully(oldBuf, skip, want)
                            }
                            for (i in 0 until n) buf[i] = (buf[i] + oldBuf[i]).toByte()
                            os.write(buf, 0, n)
                            oldPos += n; newPos += n; left -= n
                        }
                        left = y
                        while (left > 0) {
                            val n = minOf(left, buf.size.toLong()).toInt()
                            extra.readFully(buf, 0, n)
                            os.write(buf, 0, n)
                            newPos += n; left -= n
                        }
                        oldPos += z
                        onProgress(newPos.toFloat() / newSize.coerceAtLeast(1))
                    }
                }
            }
        } finally {
            runCatching { ctrl.close(); diff.close(); extra.close() }
        }
    }
}
