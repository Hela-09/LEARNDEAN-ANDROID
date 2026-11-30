package com.example.ui.notes

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import java.io.File
import java.util.UUID

data class ImportedNoteFile(
    val noteId: String,
    val fileName: String,
    val mimeType: String,
    val extension: String,
    val sizeBytes: Long,
    val localFile: File
)

object NotesFileHelper {

    val supportedMimeTypes: Array<String> = arrayOf(
        "application/pdf",
        "application/msword",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "application/vnd.ms-powerpoint",
        "application/vnd.openxmlformats-officedocument.presentationml.presentation",
        "text/plain",
        "image/jpeg",
        "image/png"
    )

    fun createCameraCaptureUri(context: Context): Pair<Uri, File> {
        val capturesDir = File(context.cacheDir, "captures").apply { mkdirs() }
        val photoFile = File(capturesDir, "note_photo_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            photoFile
        )
        return uri to photoFile
    }

    fun copyUriToNotesStorage(context: Context, uri: Uri): Result<ImportedNoteFile> {
        return runCatching {
            val resolver = context.contentResolver
            var displayName = "study_note_${System.currentTimeMillis()}"
            var sizeBytes = 0L

            resolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (cursor.moveToFirst()) {
                    if (nameIndex >= 0) {
                        cursor.getString(nameIndex)?.takeIf { it.isNotBlank() }?.let {
                            displayName = it
                        }
                    }
                    if (sizeIndex >= 0) {
                        sizeBytes = cursor.getLong(sizeIndex)
                    }
                }
            }

            val detectedMime = resolver.getType(uri) ?: "application/octet-stream"
            val extFromName = displayName.substringAfterLast('.', "").lowercase()
            val extFromMime = MimeTypeMap.getSingleton().getExtensionFromMimeType(detectedMime)?.lowercase().orEmpty()
            val finalExt = extFromName.ifBlank { extFromMime }.ifBlank { "bin" }

            val noteId = "note_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
            val notesDir = File(context.filesDir, "notes").apply { mkdirs() }
            val safeFileName = displayName.replace(Regex("[^a-zA-Z0-9._\\- ]"), "_")
            val destFile = File(notesDir, "${noteId}_$safeFileName")

            resolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: error("Unable to open selected file stream.")

            val actualSize = if (sizeBytes > 0L) sizeBytes else destFile.length()

            ImportedNoteFile(
                noteId = noteId,
                fileName = safeFileName,
                mimeType = detectedMime,
                extension = finalExt,
                sizeBytes = actualSize,
                localFile = destFile
            )
        }
    }

    fun importLocalFile(context: Context, sourceFile: File, displayName: String): Result<ImportedNoteFile> {
        return runCatching {
            val noteId = "note_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
            val notesDir = File(context.filesDir, "notes").apply { mkdirs() }
            val destFile = File(notesDir, "${noteId}_$displayName")
            sourceFile.copyTo(destFile, overwrite = true)
            ImportedNoteFile(
                noteId = noteId,
                fileName = displayName,
                mimeType = "image/jpeg",
                extension = "jpg",
                sizeBytes = destFile.length(),
                localFile = destFile
            )
        }
    }

    fun extractTextIfPlainText(file: File, extension: String): String? {
        if (!file.exists()) return null
        if (extension.lowercase() in setOf("txt", "md", "csv", "json")) {
            return runCatching { file.readText().take(15000) }.getOrNull()
        }
        return null
    }

    fun decodeSampledBitmapIfImage(file: File, extension: String): Bitmap? {
        if (!file.exists()) return null
        if (extension.lowercase() !in setOf("jpg", "jpeg", "png", "webp")) return null
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            var sampleSize = 1
            while (bounds.outWidth / sampleSize > 1600 || bounds.outHeight / sampleSize > 1600) {
                sampleSize *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            BitmapFactory.decodeFile(file.absolutePath, opts)
        }.getOrNull()
    }

    fun openFileWithSystemViewer(context: Context, localPath: String, mimeType: String): Result<Unit> {
        return runCatching {
            val file = File(localPath)
            require(file.exists()) { "Local cached file is no longer present on device." }
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, mimeType)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Open study note"))
        }
    }
}
