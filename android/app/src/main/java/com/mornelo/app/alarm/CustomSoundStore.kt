package com.mornelo.app.alarm

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import com.mornelo.app.bridge.MorneloState
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class ImportedSound(
    val uri: String,
    val displayName: String
)

object CustomSoundStore {
    private const val DIR_NAME = "custom_sounds"
    private const val MAX_FILE_BYTES = 25L * 1024L * 1024L
    private const val MAX_DISPLAY_NAME_LEN = 48

    private fun managedDir(context: Context): File {
        val dir = File(context.filesDir, DIR_NAME)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    fun isManagedUri(context: Context, uriString: String?): Boolean {
        if (uriString.isNullOrBlank()) return false
        val uri = runCatching { Uri.parse(uriString) }.getOrNull() ?: return false
        if (uri.scheme != "file") return false
        val path = uri.path ?: return false
        return runCatching {
            val dirPath = managedDir(context).canonicalPath + File.separator
            File(path).canonicalPath.startsWith(dirPath)
        }.getOrDefault(false)
    }

    fun importFromDocumentUri(context: Context, sourceUri: Uri): Result<ImportedSound> = runCatching {
        val resolver = context.contentResolver
        val reportedSize = querySize(context, sourceUri)
        if (reportedSize != null && reportedSize > MAX_FILE_BYTES) {
            throw IllegalArgumentException("Audio file is larger than 25 MB.")
        }

        val rawName = queryDisplayName(context, sourceUri)
        val ext = resolveExtension(context, sourceUri, rawName)
        val destFile = File(managedDir(context), "sound_${UUID.randomUUID()}.$ext")

        try {
            val input = resolver.openInputStream(sourceUri)
                ?: throw IllegalStateException("Couldn't open the selected audio file.")
            input.use { stream ->
                FileOutputStream(destFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    var total = 0L
                    while (true) {
                        val read = stream.read(buffer)
                        if (read <= 0) break
                        total += read
                        if (total > MAX_FILE_BYTES) {
                            throw IllegalArgumentException("Audio file is larger than 25 MB.")
                        }
                        output.write(buffer, 0, read)
                    }
                    if (total == 0L) {
                        throw IllegalArgumentException("Selected audio file is empty.")
                    }
                }
            }

            // Validate that Android's MediaPlayer can decode this file before saving it.
            val playable = isPlayable(context, Uri.fromFile(destFile))
            if (!playable) {
                throw IllegalArgumentException("This audio format isn't supported on your device.")
            }

            val cleanName = formatDisplayName(rawName)
            ImportedSound(uri = Uri.fromFile(destFile).toString(), displayName = cleanName)
        } catch (e: Exception) {
            destFile.delete()
            throw e
        }
    }

    fun resolveRingtoneTitle(context: Context, uri: Uri): String {
        val title = runCatching {
            RingtoneManager.getRingtone(context, uri)?.getTitle(context)?.trim()
        }.getOrNull()
        return title?.takeIf { it.isNotBlank() }?.take(MAX_DISPLAY_NAME_LEN) ?: "System alarm"
    }

    fun deleteIfManaged(context: Context, uriString: String?) {
        if (!isManagedUri(context, uriString)) return
        val path = Uri.parse(uriString).path ?: return
        runCatching { File(path).delete() }
    }

    fun cleanupUnused(context: Context, state: MorneloState, keepUri: String? = null) {
        val referenced = buildSet {
            state.alarms.forEach { alarm ->
                alarm.customSoundUri?.let { uriStr ->
                    if (isManagedUri(context, uriStr)) {
                        Uri.parse(uriStr).path?.let { add(File(it).canonicalPath) }
                    }
                }
            }
            if (isManagedUri(context, keepUri)) {
                Uri.parse(keepUri).path?.let { add(File(it).canonicalPath) }
            }
        }
        runCatching {
            managedDir(context).listFiles()?.forEach { file ->
                if (file.isFile && file.canonicalPath !in referenced) {
                    file.delete()
                }
            }
        }
    }

    private fun isPlayable(context: Context, uri: Uri): Boolean {
        val player = MediaPlayer()
        return try {
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            player.setDataSource(context, uri)
            player.prepare()
            true
        } catch (_: Exception) {
            false
        } finally {
            runCatching { player.release() }
        }
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }.getOrNull()

    private fun querySize(context: Context, uri: Uri): Long? = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst() && !cursor.isNull(0)) cursor.getLong(0) else null
        }
    }.getOrNull()

    private fun resolveExtension(context: Context, uri: Uri, rawName: String?): String {
        val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull()
        val fromMime = mime?.let { MimeTypeMap.getSingleton().getExtensionFromMimeType(it) }
        val fromName = rawName?.substringAfterLast('.', "")?.lowercase()?.takeIf {
            it.isNotBlank() && it.length <= 5 && it.all(Char::isLetterOrDigit)
        }
        val candidate = (fromMime ?: fromName ?: "mp3").lowercase()
        val allowed = setOf("mp3", "wav", "m4a", "ogg", "flac", "aac", "opus", "3gp", "amr", "oga", "webm")
        return if (candidate in allowed) candidate else "audio"
    }

    private fun formatDisplayName(rawName: String?): String {
        val stripped = rawName
            ?.substringBeforeLast('.')
            ?.trim()
            ?.replace('_', ' ')
            ?.replace(Regex("\\s+"), " ")
            .orEmpty()
        return if (stripped.isNotBlank()) stripped.take(MAX_DISPLAY_NAME_LEN) else "Custom sound"
    }
}
