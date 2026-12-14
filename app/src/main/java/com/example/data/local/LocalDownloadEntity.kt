package com.example.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

enum class DownloadTaskStatus {
    QUEUED,
    DOWNLOADING,
    PAUSED,
    VERIFYING,
    COMPLETED,
    FAILED,
    CANCELLED
}

@Entity(tableName = "local_downloads")
data class LocalDownloadEntity(
    @PrimaryKey val downloadId: String,
    val appId: String,
    val releaseId: String,
    val appName: String,
    val packageName: String,
    val versionName: String,
    val versionCode: Long,
    val downloadUrl: String,
    val expectedSha256: String,
    val expectedSigningCertSha256: String,
    val totalBytes: Long,
    val downloadedBytes: Long,
    val speedBytesPerSec: Long,
    val status: String,
    val localFilePath: String?,
    val errorMessage: String?,
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    val taskStatus: DownloadTaskStatus
        get() = DownloadTaskStatus.entries.firstOrNull { it.name == status } ?: DownloadTaskStatus.FAILED

    val progressFraction: Float
        get() = if (totalBytes > 0L) (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
}

@Entity(tableName = "dismissed_updates")
data class DismissedUpdateEntity(
    @PrimaryKey val appId: String,
    val dismissedVersionCode: Long,
    val dismissedAtMs: Long
)

@Entity(tableName = "read_notifications")
data class ReadNotificationEntity(
    @PrimaryKey val notificationId: String,
    val readAtMs: Long
)

@Dao
interface DownloadDao {
    @Query("SELECT * FROM local_downloads ORDER BY updatedAtMs DESC")
    fun observeAllDownloads(): Flow<List<LocalDownloadEntity>>

    @Query("SELECT * FROM local_downloads WHERE releaseId = :releaseId LIMIT 1")
    suspend fun getByReleaseId(releaseId: String): LocalDownloadEntity?

    @Query("SELECT * FROM local_downloads WHERE downloadId = :downloadId LIMIT 1")
    suspend fun getById(downloadId: String): LocalDownloadEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: LocalDownloadEntity)

    @Query("DELETE FROM local_downloads WHERE downloadId = :downloadId")
    suspend fun deleteById(downloadId: String)

    @Query("DELETE FROM local_downloads WHERE status IN ('COMPLETED', 'FAILED', 'CANCELLED')")
    suspend fun clearCompletedHistory()
}

@Dao
interface UpdatePrefDao {
    @Query("SELECT * FROM dismissed_updates")
    fun observeDismissedUpdates(): Flow<List<DismissedUpdateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun dismissUpdate(entity: DismissedUpdateEntity)

    @Query("DELETE FROM dismissed_updates WHERE appId = :appId")
    suspend fun clearDismissal(appId: String)
}

@Dao
interface NotificationReadDao {
    @Query("SELECT notificationId FROM read_notifications")
    fun observeReadIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markRead(entity: ReadNotificationEntity)
}
