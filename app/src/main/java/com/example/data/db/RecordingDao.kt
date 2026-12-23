package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.CallRecording
import kotlinx.coroutines.flow.Flow

@Dao
interface RecordingDao {
    @Query("SELECT * FROM call_recordings ORDER BY timestampMillis DESC")
    fun getAllRecordings(): Flow<List<CallRecording>>

    @Query("SELECT * FROM call_recordings WHERE id = :id LIMIT 1")
    suspend fun getRecordingById(id: Long): CallRecording?

    @Query("SELECT * FROM call_recordings WHERE contentUri = :uri LIMIT 1")
    suspend fun getByContentUri(uri: String): CallRecording?

    @Query("SELECT COUNT(*) FROM call_recordings")
    fun getCount(): Flow<Int>

    @Query("SELECT COALESCE(SUM(fileSizeBytes), 0) FROM call_recordings")
    fun getTotalSizeBytes(): Flow<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(recording: CallRecording): Long

    @Update
    suspend fun update(recording: CallRecording)

    @Delete
    suspend fun delete(recording: CallRecording)

    @Query("DELETE FROM call_recordings WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE call_recordings SET isStarred = :starred WHERE id = :id")
    suspend fun setStarred(id: Long, starred: Boolean)

    @Query("UPDATE call_recordings SET title = :title WHERE id = :id")
    suspend fun rename(id: Long, title: String)

    @Query("UPDATE call_recordings SET note = :note WHERE id = :id")
    suspend fun updateNote(id: Long, note: String)

    @Query("SELECT * FROM call_recordings WHERE isStarred = 0 AND timestampMillis < :cutoffMillis")
    suspend fun getExpiredNonStarred(cutoffMillis: Long): List<CallRecording>
}
