package com.example.data.storage

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.data.model.AudioFormatPreset
import com.example.data.model.CallDirection
import com.example.data.model.CallRecording
import com.example.data.preferences.AppSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SavedRecordingFile(
    val fileName: String,
    val contentUri: Uri,
    val folderPath: String,
    val fileSizeBytes: Long
)

class RecordingStorageManager(private val context: Context) {

    fun createTempRecordingFile(extension: String): File {
        val dir = File(context.cacheDir, "active_recordings").apply { mkdirs() }
        return File(dir, "tmp_${System.currentTimeMillis()}.$extension")
    }

    fun getRelativeMediaStorePath(folderName: String): String {
        val baseDir = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Environment.DIRECTORY_RECORDINGS
        } else {
            Environment.DIRECTORY_MUSIC
        }
        return "$baseDir/$folderName"
    }

    fun buildFileName(
        settings: AppSettings,
        direction: CallDirection,
        contactName: String,
        phoneNumber: String,
        timestampMillis: Long,
        preset: AudioFormatPreset
    ): String {
        val datePart = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US).format(Date(timestampMillis))
        val rawParty = when {
            settings.includeContactInFileName && contactName.isNotBlank() -> contactName
            phoneNumber.isNotBlank() -> phoneNumber
            direction == CallDirection.MEMO -> "Memo"
            else -> "Unknown"
        }
        val safeParty = rawParty
            .trim()
            .replace(Regex("[\\\\/:*?\"<>|\\s]+"), "_")
            .take(28)
            .trim('_')
            .ifBlank { "Call" }
        return "${datePart}_${direction.code}_${safeParty}.${preset.extension}"
    }

    /**
     * Automatically ensures the default folder exists in the user's File Manager
     * (Recordings/RecordCall on Android 12+, Music/RecordCall on Android 10-11).
     */
    fun ensureDefaultFolderExists(folderName: String): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val baseDir = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Environment.DIRECTORY_RECORDINGS
            } else {
                Environment.DIRECTORY_MUSIC
            }
            val dir = File(Environment.getExternalStoragePublicDirectory(baseDir), folderName)
            runCatching { dir.mkdirs() }
            "$baseDir/$folderName"
        } else {
            val dir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC),
                folderName
            ).apply { mkdirs() }
            dir.absolutePath
        }
    }

    /**
     * Commits a finished temporary audio file into the user's visible File Manager folder.
     * Supports custom SAF folder if configured, otherwise MediaStore Recordings/<folderName>.
     */
    suspend fun saveRecordingToFolder(
        tempFile: File,
        fileName: String,
        mimeType: String,
        settings: AppSettings
    ): SavedRecordingFile? = withContext(Dispatchers.IO) {
        if (!tempFile.exists() || tempFile.length() == 0L) return@withContext null

        // 1. Try custom SAF folder if user selected one
        val customUriStr = settings.customFolderTreeUri
        if (!customUriStr.isNullOrBlank()) {
            val savedCustom = runCatching {
                saveToCustomSafFolder(tempFile, fileName, mimeType, Uri.parse(customUriStr), settings.activeFolderDisplayPath)
            }.getOrNull()
            if (savedCustom != null) {
                runCatching { tempFile.delete() }
                return@withContext savedCustom
            }
        }

        // 2. Default MediaStore folder (visible automatically in Xiaomi File Manager!)
        val savedMediaStore = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching {
                saveToMediaStore(tempFile, fileName, mimeType, settings.folderName)
            }.getOrNull()
        } else {
            runCatching {
                saveToLegacyPublicFolder(tempFile, fileName, settings.folderName)
            }.getOrNull()
        }

        if (savedMediaStore != null) {
            runCatching { tempFile.delete() }
            return@withContext savedMediaStore
        }

        // 3. Guaranteed safe fallback inside app-specific external Recordings folder
        val appDir = File(context.getExternalFilesDir(Environment.DIRECTORY_MUSIC), settings.folderName).apply { mkdirs() }
        val destFile = File(appDir, fileName)
        tempFile.copyTo(destFile, overwrite = true)
        tempFile.delete()
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", destFile)
        SavedRecordingFile(
            fileName = fileName,
            contentUri = uri,
            folderPath = destFile.parent ?: appDir.absolutePath,
            fileSizeBytes = destFile.length()
        )
    }

    private fun saveToCustomSafFolder(
        tempFile: File,
        fileName: String,
        mimeType: String,
        treeUri: Uri,
        displayPath: String
    ): SavedRecordingFile? {
        val docId = DocumentsContract.getTreeDocumentId(treeUri)
        val parentDocUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
        val createdUri = DocumentsContract.createDocument(
            context.contentResolver,
            parentDocUri,
            mimeType,
            fileName
        ) ?: return null

        context.contentResolver.openOutputStream(createdUri)?.use { out ->
            FileInputStream(tempFile).use { input ->
                input.copyTo(out)
            }
        } ?: return null

        return SavedRecordingFile(
            fileName = fileName,
            contentUri = createdUri,
            folderPath = displayPath,
            fileSizeBytes = tempFile.length()
        )
    }

    private fun saveToMediaStore(
        tempFile: File,
        fileName: String,
        mimeType: String,
        folderName: String
    ): SavedRecordingFile? {
        val relativePath = getRelativeMediaStorePath(folderName)
        val values = ContentValues().apply {
            put(MediaStore.Audio.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Audio.Media.MIME_TYPE, mimeType)
            put(MediaStore.Audio.Media.RELATIVE_PATH, "$relativePath/")
            put(MediaStore.Audio.Media.IS_PENDING, 1)
            put(MediaStore.Audio.Media.DATE_ADDED, System.currentTimeMillis() / 1000L)
        }

        val collection = MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val itemUri = context.contentResolver.insert(collection, values) ?: return null

        try {
            context.contentResolver.openOutputStream(itemUri)?.use { out ->
                FileInputStream(tempFile).use { input ->
                    input.copyTo(out)
                }
            } ?: throw IllegalStateException("Cannot open MediaStore output stream")

            val publishValues = ContentValues().apply {
                put(MediaStore.Audio.Media.IS_PENDING, 0)
            }
            context.contentResolver.update(itemUri, publishValues, null, null)

            return SavedRecordingFile(
                fileName = fileName,
                contentUri = itemUri,
                folderPath = relativePath,
                fileSizeBytes = tempFile.length()
            )
        } catch (ex: Exception) {
            runCatching { context.contentResolver.delete(itemUri, null, null) }
            throw ex
        }
    }

    private fun saveToLegacyPublicFolder(
        tempFile: File,
        fileName: String,
        folderName: String
    ): SavedRecordingFile {
        val dir = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC),
            folderName
        ).apply { mkdirs() }
        val destFile = File(dir, fileName)
        tempFile.copyTo(destFile, overwrite = true)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", destFile)
        return SavedRecordingFile(
            fileName = fileName,
            contentUri = uri,
            folderPath = dir.absolutePath,
            fileSizeBytes = destFile.length()
        )
    }

    /**
     * Scans the default MediaStore folder and discovers audio files created there that aren't indexed yet.
     */
    suspend fun scanFolderForMissingRecordings(
        folderName: String,
        existingUris: Set<String>
    ): List<CallRecording> = withContext(Dispatchers.IO) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return@withContext emptyList()
        val found = mutableListOf<CallRecording>()
        val relativePath = getRelativeMediaStorePath(folderName)
        val collection = MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.SIZE,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.MIME_TYPE,
            MediaStore.Audio.Media.RELATIVE_PATH
        )
        val selection = "${MediaStore.Audio.Media.RELATIVE_PATH} = ? OR ${MediaStore.Audio.Media.RELATIVE_PATH} LIKE ?"
        val selectionArgs = arrayOf("$relativePath/", "$relativePath/%")

        runCatching {
            context.contentResolver.query(
                collection,
                projection,
                selection,
                selectionArgs,
                "${MediaStore.Audio.Media.DATE_ADDED} DESC"
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
                val durCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
                val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
                val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val uri = ContentUris.withAppendedId(collection, id).toString()
                    if (uri in existingUris) continue
                    val name = cursor.getString(nameCol) ?: continue
                    val size = cursor.getLong(sizeCol)
                    if (size <= 0L) continue
                    val duration = cursor.getLong(durCol).takeIf { it > 0L }
                        ?: extractDurationMillis(Uri.parse(uri))
                    val dateMillis = cursor.getLong(dateCol) * 1000L
                    val mime = cursor.getString(mimeCol) ?: "audio/mp4"
                    val direction = when {
                        name.contains("_IN_") -> CallDirection.INCOMING
                        name.contains("_OUT_") -> CallDirection.OUTGOING
                        else -> CallDirection.MEMO
                    }
                    found.add(
                        CallRecording(
                            title = name.substringBeforeLast('.').replace('_', ' '),
                            direction = direction.code,
                            timestampMillis = if (dateMillis > 0) dateMillis else System.currentTimeMillis(),
                            durationMillis = duration,
                            fileSizeBytes = size,
                            fileName = name,
                            contentUri = uri,
                            folderPath = relativePath,
                            mimeType = mime,
                            formatLabel = if (name.endsWith(".3gp", true)) "3GP · AMR" else "M4A · AAC"
                        )
                    )
                }
            }
        }
        found
    }

    fun deletePhysicalFile(contentUriStr: String): Boolean {
        return runCatching {
            val uri = Uri.parse(contentUriStr)
            if (uri.authority == "${context.packageName}.fileprovider") {
                val segments = uri.pathSegments
                if (segments.size < 2) return false
                val relativePath = segments.drop(1).joinToString("/")
                val candidates = listOfNotNull(
                    context.getExternalFilesDir(Environment.DIRECTORY_MUSIC)?.let { File(it, relativePath) },
                    File(context.filesDir, "recordings/$relativePath"),
                    context.getExternalFilesDir(Environment.DIRECTORY_MUSIC)?.let { File(it, segments.last()) }
                )
                candidates.any { it.exists() && it.delete() }
            } else {
                val deletedRows = context.contentResolver.delete(uri, null, null)
                deletedRows > 0
            }
        }.getOrDefault(false)
    }

    fun renamePhysicalFile(contentUriStr: String, newDisplayName: String): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
        return runCatching {
            val uri = Uri.parse(contentUriStr)
            val values = ContentValues().apply {
                put(MediaStore.Audio.Media.DISPLAY_NAME, newDisplayName)
            }
            context.contentResolver.update(uri, values, null, null) > 0
        }.getOrDefault(false)
    }

    private fun extractDurationMillis(uri: Uri): Long {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
        } catch (_: Exception) {
            0L
        } finally {
            runCatching { retriever.release() }
        }
    }
}
