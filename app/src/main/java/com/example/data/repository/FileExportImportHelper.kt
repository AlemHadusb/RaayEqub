package com.example.data.repository

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File

data class SavedExportResult(
    val fileName: String,
    val mimeType: String,
    val locationLabel: String,
    val cacheFile: File,
    val savedToDownloads: Boolean
)

data class LocalBackupEntry(
    val fileName: String,
    val sourceLabel: String,
    val modifiedMs: Long,
    val sizeBytes: Long,
    val readContent: () -> String?
)

object FileExportImportHelper {
    private const val DOWNLOADS_SUBFOLDER = "RaayEqub"
    private const val MAX_IMPORT_BYTES = 20L * 1024L * 1024L

    fun saveExportFile(
        context: Context,
        fileName: String,
        mimeType: String,
        content: String,
        alsoSaveInternalBackup: Boolean = false
    ): SavedExportResult? {
        return runCatching {
            val bytes = content.toByteArray(Charsets.UTF_8)

            val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val cacheFile = File(exportsDir, fileName)
            cacheFile.writeBytes(bytes)

            if (alsoSaveInternalBackup) {
                runCatching {
                    val backupDir = File(context.filesDir, "backups").apply { mkdirs() }
                    File(backupDir, fileName).writeBytes(bytes)
                }
            }

            var savedToDownloads = false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                savedToDownloads = saveToMediaStoreDownloads(
                    context = context,
                    fileName = fileName,
                    mimeType = mimeType,
                    bytes = bytes
                )
            }

            val locationLabel = if (savedToDownloads) {
                "Downloads/$DOWNLOADS_SUBFOLDER/$fileName"
            } else if (alsoSaveInternalBackup) {
                "ውሽጣዊ መዝገብ ($fileName)"
            } else {
                fileName
            }

            SavedExportResult(
                fileName = fileName,
                mimeType = mimeType,
                locationLabel = locationLabel,
                cacheFile = cacheFile,
                savedToDownloads = savedToDownloads
            )
        }.getOrNull()
    }

    private fun saveToMediaStoreDownloads(
        context: Context,
        fileName: String,
        mimeType: String,
        bytes: ByteArray
    ): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, mimeType)
            put(
                MediaStore.Downloads.RELATIVE_PATH,
                "${Environment.DIRECTORY_DOWNLOADS}/$DOWNLOADS_SUBFOLDER"
            )
            put(MediaStore.Downloads.IS_PENDING, 1)
        }

        val uri = runCatching {
            resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
        }.getOrNull() ?: return false

        return runCatching {
            resolver.openOutputStream(uri, "w")?.use { out ->
                out.write(bytes)
                out.flush()
            } ?: error("Failed to open Downloads output stream")

            val publishValues = ContentValues().apply {
                put(MediaStore.Downloads.IS_PENDING, 0)
            }
            resolver.update(uri, publishValues, null, null)
            true
        }.getOrElse {
            runCatching { resolver.delete(uri, null, null) }
            false
        }
    }

    fun listLocalBackups(context: Context): List<LocalBackupEntry> {
        val entries = mutableListOf<LocalBackupEntry>()
        val seenNames = mutableSetOf<String>()

        // 1. Internal backups directory (works across all Android versions)
        runCatching {
            val backupDir = File(context.filesDir, "backups")
            if (backupDir.exists()) {
                backupDir.listFiles { f -> f.isFile && f.name.endsWith(".json", ignoreCase = true) }
                    ?.forEach { file ->
                        seenNames.add(file.name)
                        entries.add(
                            LocalBackupEntry(
                                fileName = file.name,
                                sourceLabel = "ናይ ኣፕ Backup",
                                modifiedMs = file.lastModified(),
                                sizeBytes = file.length(),
                                readContent = {
                                    runCatching { file.readText(Charsets.UTF_8) }.getOrNull()
                                }
                            )
                        )
                    }
            }
        }

        // 2. Downloads/RaayEqub JSON files created by this app (Android 10+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching {
                val resolver = context.contentResolver
                val projection = arrayOf(
                    MediaStore.Downloads._ID,
                    MediaStore.Downloads.DISPLAY_NAME,
                    MediaStore.Downloads.DATE_MODIFIED,
                    MediaStore.Downloads.SIZE
                )
                val selection = "${MediaStore.Downloads.DISPLAY_NAME} LIKE ?"
                val selectionArgs = arrayOf("%.json")
                resolver.query(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                    projection,
                    selection,
                    selectionArgs,
                    "${MediaStore.Downloads.DATE_MODIFIED} DESC"
                )?.use { cursor ->
                    val idCol = cursor.getColumnIndexOrThrow(MediaStore.Downloads._ID)
                    val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Downloads.DISPLAY_NAME)
                    val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Downloads.DATE_MODIFIED)
                    val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Downloads.SIZE)
                    while (cursor.moveToNext()) {
                        val name = cursor.getString(nameCol) ?: continue
                        if (!seenNames.add(name)) continue
                        val id = cursor.getLong(idCol)
                        val modifiedSec = cursor.getLong(dateCol)
                        val size = cursor.getLong(sizeCol)
                        val uri = Uri.withAppendedPath(
                            MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                            id.toString()
                        )
                        entries.add(
                            LocalBackupEntry(
                                fileName = name,
                                sourceLabel = "Downloads/$DOWNLOADS_SUBFOLDER",
                                modifiedMs = modifiedSec * 1000L,
                                sizeBytes = size,
                                readContent = { readTextFromUri(context, uri) }
                            )
                        )
                    }
                }
            }
        }

        return entries.sortedByDescending { it.modifiedMs }
    }

    fun writeTextToUri(context: Context, uri: Uri, content: String): Boolean {
        return runCatching {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(content.toByteArray(Charsets.UTF_8))
                out.flush()
            } ?: error("Cannot open output stream for $uri")
            true
        }.getOrDefault(false)
    }

    fun readTextFromUri(context: Context, uri: Uri): String? {
        return runCatching {
            context.contentResolver.openInputStream(uri)?.use { input ->
                val buffer = ByteArray(8192)
                val out = java.io.ByteArrayOutputStream()
                var total = 0L
                while (true) {
                    val read = input.read(buffer)
                    if (read <= 0) break
                    total += read
                    if (total > MAX_IMPORT_BYTES) {
                        error("File too large")
                    }
                    out.write(buffer, 0, read)
                }
                out.toString(Charsets.UTF_8.name())
            }
        }.getOrNull()
    }

    fun shareExportFile(
        context: Context,
        file: File,
        mimeType: String,
        chooserTitle: String,
        subject: String = file.name
    ): Boolean {
        return runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, subject)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, chooserTitle).apply {
                if (context !is android.app.Activity) {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }
}
