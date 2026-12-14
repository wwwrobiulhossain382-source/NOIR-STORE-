package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class ThemeMode(val label: String) {
    DARK("Dark (Obsidian)"),
    LIGHT("Light"),
    SYSTEM("System Default")
}

enum class TextScaleOption(val label: String, val multiplier: Float) {
    COMPACT("Compact", 0.92f),
    STANDARD("Standard", 1.0f),
    LARGE("Large", 1.12f),
    EXTRA_LARGE("Extra Large", 1.24f)
}

enum class GraphicsMode(val label: String) {
    LOW("Low (Flat)"),
    MEDIUM("Medium (Balanced)"),
    HIGH("High (Glass & Depth)")
}

enum class AppCategory(val label: String) {
    MUSIC_AUDIO("Music & Audio"),
    PRODUCTIVITY("Productivity"),
    PERSONALIZATION("Personalization"),
    SECURITY_PRIVACY("Security & Privacy"),
    TOOLS_UTILITIES("Tools & Utilities"),
    DESIGN_CREATIVITY("Design & Creativity"),
    OTHER_NOIR("Other NØIR Products");

    companion object {
        fun fromLabel(label: String): AppCategory =
            entries.firstOrNull { it.label.equals(label, ignoreCase = true) } ?: OTHER_NOIR
    }
}

enum class PublicationStatus {
    PUBLISHED,
    UNPUBLISHED,
    ARCHIVED;

    companion object {
        fun safeValueOf(raw: String): PublicationStatus =
            entries.firstOrNull { it.name == raw } ?: UNPUBLISHED
    }
}

enum class ReleaseStatus {
    PUBLISHED,
    DEPRECATED,
    WITHDRAWN,
    UNPUBLISHED;

    companion object {
        fun safeValueOf(raw: String): ReleaseStatus =
            entries.firstOrNull { it.name == raw } ?: UNPUBLISHED
    }
}

enum class UpdatePolicy(val label: String) {
    OPTIONAL("Optional"),
    RECOMMENDED("Recommended"),
    CRITICAL("Critical");

    companion object {
        fun safeValueOf(raw: String): UpdatePolicy =
            entries.firstOrNull { it.name == raw } ?: OPTIONAL
    }
}

enum class AdminRole(val label: String) {
    SUPER_ADMIN("Super Admin"),
    APP_PUBLISHER("App Publisher"),
    CONTENT_MANAGER("Content Manager");

    companion object {
        fun safeValueOf(raw: String): AdminRole =
            entries.firstOrNull { it.name == raw } ?: CONTENT_MANAGER
    }
}

enum class NotificationType(val label: String) {
    NEW_APP("New Application"),
    NEW_VERSION("New Version"),
    IMPORTANT_NOTICE("Important Notice"),
    UNAVAILABLE("Unavailable"),
    MAINTENANCE("Maintenance");

    companion object {
        fun safeValueOf(raw: String): NotificationType =
            entries.firstOrNull { it.name == raw } ?: IMPORTANT_NOTICE
    }
}

enum class SupportCategory(val label: String) {
    DOWNLOAD("Download Issue"),
    INSTALL("Installation Help"),
    UPDATE("Update Failure"),
    INVALID_APK("Report Invalid APK"),
    GENERAL("General Support");

    companion object {
        fun safeValueOf(raw: String): SupportCategory =
            entries.firstOrNull { it.name == raw } ?: GENERAL
    }
}

enum class InstalledStatus {
    UP_TO_DATE,
    UPDATE_AVAILABLE,
    NOT_INSTALLED,
    INCOMPATIBLE,
    UNPUBLISHED,
    SIGNATURE_MISMATCH,
    UNKNOWN
}

data class InstalledPackageInfo(
    val packageName: String,
    val installed: Boolean,
    val versionName: String? = null,
    val versionCode: Long = 0L,
    val signingCertSha256: String? = null
)

data class ResolvedAppState(
    val app: StoreApplication,
    val installedInfo: InstalledPackageInfo,
    val status: InstalledStatus,
    val isSaved: Boolean = false
)

@Keep
@IgnoreExtraProperties
data class StoreApplication(
    @DocumentId val id: String = "",
    val appName: String = "",
    val packageName: String = "",
    val developerName: String = "NØIR Technology Company",
    val iconKey: String = "noir_default",
    val iconUrl: String? = null,
    val shortDescription: String = "",
    val fullDescription: String = "",
    val category: String = AppCategory.OTHER_NOIR.label,
    val screenshots: List<String> = emptyList(),
    val features: List<String> = emptyList(),
    val currentVersionName: String = "0.0.0",
    val currentVersionCode: Long = 0L,
    val currentReleaseId: String? = null,
    val apkDownloadUrl: String? = null,
    val apkFileSize: Long = 0L,
    val sha256Checksum: String? = null,
    val signingCertSha256: String? = null,
    val minSdkVersion: Int = 24,
    val supportedAbis: List<String> = listOf("arm64-v8a", "armeabi-v7a"),
    val releaseNotes: String = "",
    val permissions: List<String> = emptyList(),
    val privacyPolicyUrl: String = "https://noir.tech/privacy",
    val developerWebsite: String = "https://noir.tech",
    val publicationStatus: String = PublicationStatus.UNPUBLISHED.name,
    val visibility: String = "public",
    val featured: Boolean = false,
    val downloadCount: Long = 0L,
    val updatePolicy: String = UpdatePolicy.OPTIONAL.name,
    val minSupportedVersionCode: Long = 0L,
    @ServerTimestamp val releaseDate: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val isPublishedAndDownloadable: Boolean
        get() = publicationStatus == PublicationStatus.PUBLISHED.name &&
            !apkDownloadUrl.isNullOrBlank() &&
            apkFileSize > 0L &&
            !sha256Checksum.isNullOrBlank()
}

@Keep
@IgnoreExtraProperties
data class AppRelease(
    @DocumentId val id: String = "",
    val appId: String = "",
    val packageName: String = "",
    val versionName: String = "",
    val versionCode: Long = 0L,
    val apkDownloadUrl: String = "",
    val apkFileSize: Long = 0L,
    val sha256Checksum: String = "",
    val signingCertSha256: String = "",
    val minSdkVersion: Int = 24,
    val supportedAbis: List<String> = listOf("arm64-v8a"),
    val releaseNotes: String = "",
    val releaseStatus: String = ReleaseStatus.PUBLISHED.name,
    val updatePolicy: String = UpdatePolicy.OPTIONAL.name,
    val visibility: String = "public",
    val publishedByUid: String = "",
    @ServerTimestamp val publishedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminUser(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val role: String = AdminRole.CONTENT_MANAGER.name,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val accountStatus: String = "ACTIVE",
    val noirIdLinked: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedApp(
    @DocumentId val id: String = "",
    val appId: String = "",
    val appName: String = "",
    val packageName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StoreNotification(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val type: String = NotificationType.IMPORTANT_NOTICE.name,
    val targetAppId: String? = null,
    val visibility: String = "public",
    val createdByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupportRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val appId: String? = null,
    val category: String = SupportCategory.GENERAL.name,
    val subject: String = "",
    val message: String = "",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminAuditLog(
    @DocumentId val id: String = "",
    val actorUid: String = "",
    val actorEmail: String = "",
    val action: String = "",
    val targetType: String = "",
    val targetId: String = "",
    val summary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PlatformSettings(
    @DocumentId val id: String = "",
    val storeVersion: String = "1.0.0",
    val maintenanceMode: Boolean = false,
    val maintenanceNotice: String = "",
    val storageProviderLabel: String = "NØIR Verified CDN + Local Sandbox Staging",
    val noirIdEndpoint: String? = "https://id.noir.tech (Ready)",
    val noirCloudEndpoint: String? = "https://cloud.noir.tech (Ready)",
    val visibility: String = "public",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DownloadHistoryRecord(
    @DocumentId val id: String = "",
    val appId: String = "",
    val releaseId: String = "",
    val appName: String = "",
    val packageName: String = "",
    val versionName: String = "",
    val versionCode: Long = 0L,
    val fileSize: Long = 0L,
    val sha256Checksum: String = "",
    val status: String = "COMPLETED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
