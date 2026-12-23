package com.example.data.repository

import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import androidx.core.content.ContextCompat
import com.example.data.db.RecordingDao
import com.example.data.model.AutoDeletePolicy
import com.example.data.model.CallRecording
import com.example.data.storage.RecordingStorageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class RecordingRepository(
    private val context: Context,
    private val dao: RecordingDao,
    private val storageManager: RecordingStorageManager
) {
    val allRecordings: Flow<List<CallRecording>> = dao.getAllRecordings()
    val recordingCount: Flow<Int> = dao.getCount()
    val totalSizeBytes: Flow<Long> = dao.getTotalSizeBytes()

    suspend fun insert(recording: CallRecording): Long = dao.insert(recording)

    suspend fun getById(id: Long): CallRecording? = dao.getRecordingById(id)

    suspend fun setStarred(id: Long, starred: Boolean) = dao.setStarred(id, starred)

    suspend fun rename(recording: CallRecording, newTitle: String) {
        val trimmed = newTitle.trim()
        if (trimmed.isEmpty()) return
        dao.rename(recording.id, trimmed)
    }

    suspend fun updateNote(id: Long, note: String) {
        dao.updateNote(id, note.trim())
    }

    suspend fun delete(recording: CallRecording) = withContext(Dispatchers.IO) {
        storageManager.deletePhysicalFile(recording.contentUri)
        dao.delete(recording)
    }

    suspend fun deleteById(id: Long) = withContext(Dispatchers.IO) {
        val item = dao.getRecordingById(id) ?: return@withContext
        storageManager.deletePhysicalFile(item.contentUri)
        dao.delete(item)
    }

    suspend fun syncFolder(folderName: String): Int = withContext(Dispatchers.IO) {
        storageManager.ensureDefaultFolderExists(folderName)
        val existing = dao.getAllRecordings().first()
        val existingUris = existing.map { it.contentUri }.toSet()
        val missing = storageManager.scanFolderForMissingRecordings(folderName, existingUris)
        var addedCount = 0
        missing.forEach { rec ->
            if (dao.getByContentUri(rec.contentUri) == null) {
                dao.insert(rec)
                addedCount++
            }
        }
        addedCount
    }

    suspend fun applyAutoDelete(policy: AutoDeletePolicy): Int = withContext(Dispatchers.IO) {
        if (policy == AutoDeletePolicy.NEVER || policy.days <= 0) return@withContext 0
        val cutoffMillis = System.currentTimeMillis() - policy.days.toLong() * 24L * 60L * 60L * 1000L
        val expired = dao.getExpiredNonStarred(cutoffMillis)
        expired.forEach { rec ->
            storageManager.deletePhysicalFile(rec.contentUri)
            dao.delete(rec)
        }
        expired.size
    }

    fun lookupContactName(phoneNumber: String): String {
        if (phoneNumber.isBlank()) return ""
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasPerm) return ""

        return runCatching {
            val uri = Uri.withAppendedPath(
                ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
                Uri.encode(phoneNumber)
            )
            context.contentResolver.query(
                uri,
                arrayOf(ContactsContract.PhoneLookup.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0).orEmpty() else ""
            }.orEmpty()
        }.getOrDefault("")
    }
}
