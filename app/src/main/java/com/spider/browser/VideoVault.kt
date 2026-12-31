package com.spider.browser

import android.content.ContentValues
import android.content.Context
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

@Immutable
internal data class VaultVideoItem(
    val id: String,
    val title: String,
    val originalName: String,
    val mime: String,
    val sizeBytes: Long,
    val durationMs: Long,
    val width: Int,
    val height: Int,
    val hiddenAtMs: Long,
    val vaultFileName: String
)

/**
 * Videos hidden with version 1.0 (`filesDir/video_vault/`). Hiding went away together with the player library;
 * this is only here to put those videos back into the shared Movies folder.
 */
internal object VideoVault {
    private const val DIR_NAME = "video_vault"
    private const val INDEX_FILE = "vault_index.json"
    private val lock = Any()

    private fun vaultDir(ctx: Context): File = File(ctx.applicationContext.filesDir, DIR_NAME)

    fun fileOf(ctx: Context, item: VaultVideoItem): File =
        File(vaultDir(ctx), item.vaultFileName)

    fun list(ctx: Context): List<VaultVideoItem> = synchronized(lock) {
        readIndexLocked(ctx)
            .filter { File(vaultDir(ctx), it.vaultFileName).let { f -> f.isFile && f.length() > 0L } }
            .sortedByDescending { it.hiddenAtMs }
    }

    fun count(ctx: Context): Int = list(ctx).size

    private fun readIndexLocked(ctx: Context): MutableList<VaultVideoItem> {
        val f = File(vaultDir(ctx), INDEX_FILE)
        if (!f.isFile) return ArrayList()
        val raw = runCatching { f.readText() }.getOrNull() ?: return ArrayList()
        val out = ArrayList<VaultVideoItem>()
        runCatching {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val id = o.optString("id")
                val vfn = o.optString("vfn")
                if (id.isBlank() || vfn.isBlank()) continue
                out.add(
                    VaultVideoItem(
                        id = id,
                        title = o.optString("title", "Hidden video"),
                        originalName = o.optString("origName", "video.mp4"),
                        mime = o.optString("mime", "video/mp4").ifBlank { "video/mp4" },
                        sizeBytes = o.optLong("size", 0L),
                        durationMs = o.optLong("dur", 0L),
                        width = o.optInt("w", 0),
                        height = o.optInt("h", 0),
                        hiddenAtMs = o.optLong("at", 0L),
                        vaultFileName = vfn
                    )
                )
            }
        }
        return out
    }

    private fun writeIndexLocked(ctx: Context, items: List<VaultVideoItem>) {
        val dir = vaultDir(ctx)
        val arr = JSONArray()
        for (it in items) {
            arr.put(
                JSONObject()
                    .put("id", it.id)
                    .put("title", it.title)
                    .put("origName", it.originalName)
                    .put("mime", it.mime)
                    .put("size", it.sizeBytes)
                    .put("dur", it.durationMs)
                    .put("w", it.width)
                    .put("h", it.height)
                    .put("at", it.hiddenAtMs)
                    .put("vfn", it.vaultFileName)
            )
        }
        val tmp = File(dir, "$INDEX_FILE.tmp")
        val dst = File(dir, INDEX_FILE)
        runCatching {
            tmp.writeText(arr.toString())
            if (!tmp.renameTo(dst)) {
                dst.writeText(arr.toString())
                tmp.delete()
            }
        }
    }

    /** Restores hidden video(s) back to public `Movies/Spider` so they reappear in Gallery. */
    suspend fun unhideItems(ctx: Context, items: List<VaultVideoItem>): Int = withContext(Dispatchers.IO) {
        val app = ctx.applicationContext
        var restored = 0
        val restoredIds = HashSet<String>()
        for (item in items) {
            val srcFile = fileOf(app, item)
            if (!srcFile.isFile) {
                restoredIds.add(item.id)
                continue
            }
            val ok = restoreToPublicMovies(app, srcFile, item)
            if (ok) {
                runCatching { srcFile.delete() }
                restoredIds.add(item.id)
                restored++
            }
        }
        if (restoredIds.isNotEmpty()) {
            synchronized(lock) {
                val next = readIndexLocked(app).filterNot { it.id in restoredIds }
                writeIndexLocked(app, next)
            }
        }
        restored
    }

    private fun restoreToPublicMovies(ctx: Context, srcFile: File, item: VaultVideoItem): Boolean = runCatching {
        val fileName = item.originalName.ifBlank { "${item.title}.mp4" }
        val mime = item.mime.ifBlank { "video/mp4" }
        if (Build.VERSION.SDK_INT >= 29) {
            val cv = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Video.Media.MIME_TYPE, mime)
                put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/Spider")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
            val uri = ctx.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, cv)
                ?: return@runCatching false
            val wrote = runCatching {
                ctx.contentResolver.openOutputStream(uri)?.use { out ->
                    FileInputStream(srcFile).use { ins ->
                        val buf = ByteArray(64 * 1024)
                        while (true) {
                            val n = ins.read(buf)
                            if (n <= 0) break
                            out.write(buf, 0, n)
                        }
                        out.flush()
                    }
                } ?: return@runCatching false
                true
            }.getOrDefault(false)
            if (!wrote) {
                runCatching { ctx.contentResolver.delete(uri, null, null) }
                return@runCatching false
            }
            val doneCv = ContentValues().apply { put(MediaStore.Video.Media.IS_PENDING, 0) }
            ctx.contentResolver.update(uri, doneCv, null, null)
            true
        } else {
            @Suppress("DEPRECATION")
            val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES), "Spider")
            if (!dir.exists()) dir.mkdirs()
            val base = fileName.substringBeforeLast('.', fileName)
            val ext = fileName.substringAfterLast('.', "mp4")
            var dst = File(dir, fileName)
            var n = 1
            while (dst.exists()) {
                dst = File(dir, "${base}_$n.$ext")
                n++
            }
            FileInputStream(srcFile).use { ins ->
                FileOutputStream(dst).use { out ->
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        val r = ins.read(buf)
                        if (r <= 0) break
                        out.write(buf, 0, r)
                    }
                    out.flush()
                }
            }
            runCatching { MediaScannerConnection.scanFile(ctx, arrayOf(dst.absolutePath), arrayOf(mime), null) }
            dst.isFile && dst.length() > 0L
        }
    }.getOrDefault(false)

    /** Deletes temporary share copies from app cache so zero hidden video residue remains. */
    fun clearShareCache(ctx: Context) {
        runCatching {
            val dir = File(ctx.applicationContext.cacheDir, "vault_share")
            if (dir.isDirectory) dir.deleteRecursively()
        }
    }
}
