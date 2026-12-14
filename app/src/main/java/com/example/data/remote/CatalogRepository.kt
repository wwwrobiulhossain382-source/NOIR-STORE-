package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.model.AdminAuditLog
import com.example.data.model.AdminUser
import com.example.data.model.AppRelease
import com.example.data.model.InitialNoirCatalog
import com.example.data.model.PlatformSettings
import com.example.data.model.PublicationStatus
import com.example.data.model.ReleaseStatus
import com.example.data.model.StoreApplication
import com.example.data.model.StoreNotification
import com.example.data.model.SupportRequest
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CatalogRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireAdminActor(): Pair<String, String> {
        val user = auth.currentUser
            ?: throw IllegalStateException("Administrator sign-in is required.")
        return user.uid to (user.email ?: "admin@noir.tech")
    }

    fun observePublicApplications(): Flow<List<StoreApplication>> =
        db.collection("applications")
            .whereEqualTo("visibility", "public")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    StoreApplication::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                handleFirestoreError(fsError ?: error, OperationType.LIST, "applications")
                throw error
            }

    fun observeAllApplicationsForAdmin(): Flow<List<StoreApplication>> =
        db.collection("applications")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    StoreApplication::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                handleFirestoreError(fsError ?: error, OperationType.LIST, "applications")
                throw error
            }

    fun observePublicReleasesForApp(appId: String): Flow<List<AppRelease>> =
        db.collection("app_releases")
            .whereEqualTo("appId", appId)
            .whereEqualTo("visibility", "public")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    AppRelease::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.versionCode }
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                handleFirestoreError(fsError ?: error, OperationType.LIST, "app_releases")
                throw error
            }

    fun observeAllReleasesForAdmin(): Flow<List<AppRelease>> =
        db.collection("app_releases")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    AppRelease::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.publishedAt?.seconds ?: 0L }
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                handleFirestoreError(fsError ?: error, OperationType.LIST, "app_releases")
                throw error
            }

    fun observePublicNotifications(): Flow<List<StoreNotification>> =
        db.collection("notifications")
            .whereEqualTo("visibility", "public")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    StoreNotification::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                handleFirestoreError(fsError ?: error, OperationType.LIST, "notifications")
                throw error
            }

    fun observePlatformSettings(): Flow<PlatformSettings?> =
        db.collection("platform_settings")
            .whereEqualTo("visibility", "public")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    PlatformSettings::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).firstOrNull()
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                handleFirestoreError(fsError ?: error, OperationType.LIST, "platform_settings")
                throw error
            }

    fun observeAuditLogsForAdmin(): Flow<List<AdminAuditLog>> =
        db.collection("admin_audit_logs")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    AdminAuditLog::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    fun observeAdmins(): Flow<List<AdminUser>> =
        db.collection("admins")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    AdminUser::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }

    fun observeAllUsersForSuperAdmin(): Flow<List<UserProfile>> =
        db.collection("users")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }

    fun observeAllSupportRequestsForAdmin(): Flow<List<SupportRequest>> =
        db.collection("support_requests")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    SupportRequest::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    suspend fun incrementDownloadCount(appId: String): Result<Unit> {
        val docPath = "applications/$appId"
        return try {
            if (auth.currentUser == null) return Result.success(Unit)
            db.document(docPath).update(
                mapOf(
                    "downloadCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun seedInitialNoirCatalog(): Result<Int> {
        return try {
            val (uid, email) = requireAdminActor()
            var seeded = 0
            for (entry in InitialNoirCatalog.entries) {
                val docRef = db.collection("applications").document(entry.id)
                val existing = docRef.get().await()
                if (!existing.exists()) {
                    docRef.set(applicationCreatePayload(entry)).await()
                    seeded++
                }
            }
            val settingsRef = db.collection("platform_settings").document("global")
            if (!settingsRef.get().await().exists()) {
                val settingsMap = mapOf(
                    "storeVersion" to "1.0.0",
                    "maintenanceMode" to false,
                    "maintenanceNotice" to "",
                    "storageProviderLabel" to "NØIR Verified Storage",
                    "noirIdEndpoint" to "https://id.noir.tech",
                    "noirCloudEndpoint" to "https://cloud.noir.tech",
                    "visibility" to "public",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                settingsRef.set(settingsMap).await()
            }
            recordAuditLog(
                actorUid = uid,
                actorEmail = email,
                action = "SEED_INITIAL_CATALOG",
                targetType = "applications",
                targetId = "noir_collection",
                summary = "Seeded $seeded official NØIR catalog entries (initially unpublished)."
            )
            Result.success(seeded)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "applications")
            Result.failure(e)
        }
    }

    suspend fun saveApplication(app: StoreApplication, isNew: Boolean): Result<String> {
        val safeId = app.id.ifBlank {
            app.packageName.replace(".", "_").lowercase().take(64)
        }.replace(Regex("[^a-zA-Z0-9_.\\-]"), "_")
        val docPath = "applications/$safeId"
        return try {
            val (uid, email) = requireAdminActor()
            require(app.appName.isNotBlank() && app.appName.length <= 80) { "App name must be 1–80 characters." }
            require(app.packageName.length >= 3 && app.packageName.length <= 150) { "Package name is invalid." }
            require(app.shortDescription.isNotBlank() && app.shortDescription.length <= 240) { "Short description is required (max 240 chars)." }
            require(app.fullDescription.isNotBlank() && app.fullDescription.length <= 4000) { "Full description is required." }

            val docRef = db.collection("applications").document(safeId)
            if (isNew || !docRef.get().await().exists()) {
                docRef.set(applicationCreatePayload(app.copy(id = safeId))).await()
                recordAuditLog(uid, email, "CREATE_APPLICATION", "application", safeId, "Created listing ${app.appName} (${app.packageName})")
            } else {
                docRef.update(applicationUpdatePayload(app)).await()
                recordAuditLog(uid, email, "UPDATE_APPLICATION", "application", safeId, "Updated listing ${app.appName}")
            }
            Result.success(safeId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun publishApkRelease(
        app: StoreApplication,
        release: AppRelease,
        notifyUsers: Boolean
    ): Result<String> {
        val releaseId = "${app.id}_v${release.versionCode}"
        val releasePath = "app_releases/$releaseId"
        return try {
            val (uid, email) = requireAdminActor()
            require(release.packageName == app.packageName) {
                "APK package name (${release.packageName}) does not match application (${app.packageName})."
            }
            require(release.versionCode > app.currentVersionCode) {
                "New version code (${release.versionCode}) must exceed current published version (${app.currentVersionCode})."
            }
            require(release.apkDownloadUrl.isNotBlank()) { "APK download URL or staged reference is required." }
            require(release.apkFileSize > 0L) { "APK file size must be greater than 0 bytes." }
            require(release.sha256Checksum.length >= 32) { "Valid SHA-256 checksum is required." }

            val appRef = db.collection("applications").document(app.id)
            val releaseRef = db.collection("app_releases").document(releaseId)

            val releasePayload = mapOf(
                "appId" to app.id,
                "packageName" to release.packageName,
                "versionName" to release.versionName.take(40),
                "versionCode" to release.versionCode,
                "apkDownloadUrl" to release.apkDownloadUrl.take(1000),
                "apkFileSize" to release.apkFileSize,
                "sha256Checksum" to release.sha256Checksum.take(128),
                "signingCertSha256" to release.signingCertSha256.take(128),
                "minSdkVersion" to release.minSdkVersion.coerceIn(16, 45),
                "supportedAbis" to release.supportedAbis.take(6),
                "releaseNotes" to release.releaseNotes.take(2000),
                "releaseStatus" to ReleaseStatus.PUBLISHED.name,
                "updatePolicy" to release.updatePolicy,
                "visibility" to "public",
                "publishedByUid" to uid,
                "publishedAt" to FieldValue.serverTimestamp(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val appUpdatePayload = mapOf(
                "currentVersionName" to release.versionName.take(40),
                "currentVersionCode" to release.versionCode,
                "currentReleaseId" to releaseId,
                "apkDownloadUrl" to release.apkDownloadUrl.take(1000),
                "apkFileSize" to release.apkFileSize,
                "sha256Checksum" to release.sha256Checksum.take(128),
                "signingCertSha256" to release.signingCertSha256.take(128),
                "minSdkVersion" to release.minSdkVersion.coerceIn(16, 45),
                "supportedAbis" to release.supportedAbis.take(6),
                "releaseNotes" to release.releaseNotes.take(2000),
                "publicationStatus" to PublicationStatus.PUBLISHED.name,
                "visibility" to "public",
                "updatePolicy" to release.updatePolicy,
                "releaseDate" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            db.runBatch { batch ->
                batch.set(releaseRef, releasePayload)
                batch.update(appRef, appUpdatePayload)
            }.await()

            recordAuditLog(
                actorUid = uid,
                actorEmail = email,
                action = "PUBLISH_APK_RELEASE",
                targetType = "app_release",
                targetId = releaseId,
                summary = "Published ${app.appName} v${release.versionName} (${release.versionCode}), SHA-256 ${release.sha256Checksum.take(12)}..."
            )

            if (notifyUsers) {
                val isFirst = app.currentVersionCode == 0L
                val notifRef = db.collection("notifications").document()
                val notifPayload = mapOf(
                    "title" to if (isFirst) "${app.appName} Now Available" else "${app.appName} v${release.versionName} Released",
                    "body" to release.releaseNotes.ifBlank { "A new verified release is ready for download." }.take(1000),
                    "type" to if (isFirst) "NEW_APP" else "NEW_VERSION",
                    "targetAppId" to app.id,
                    "visibility" to "public",
                    "createdByUid" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                notifRef.set(notifPayload).await()
            }

            Result.success(releaseId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, releasePath)
            Result.failure(e)
        }
    }

    suspend fun updateReleaseStatus(
        release: AppRelease,
        newStatus: ReleaseStatus,
        newVisibility: String
    ): Result<Unit> {
        val path = "app_releases/${release.id}"
        return try {
            val (uid, email) = requireAdminActor()
            db.document(path).update(
                mapOf(
                    "releaseStatus" to newStatus.name,
                    "visibility" to newVisibility,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            recordAuditLog(
                actorUid = uid,
                actorEmail = email,
                action = "UPDATE_RELEASE_STATUS",
                targetType = "app_release",
                targetId = release.id,
                summary = "Set release ${release.versionName} (${release.versionCode}) status to ${newStatus.name}"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setApplicationPublicationStatus(
        app: StoreApplication,
        status: PublicationStatus,
        visibility: String
    ): Result<Unit> {
        val path = "applications/${app.id}"
        return try {
            val (uid, email) = requireAdminActor()
            db.document(path).update(
                mapOf(
                    "publicationStatus" to status.name,
                    "visibility" to visibility,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            recordAuditLog(
                uid,
                email,
                "SET_APP_STATUS",
                "application",
                app.id,
                "Changed ${app.appName} status to ${status.name} ($visibility)"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteApplication(appId: String, appName: String): Result<Unit> {
        val path = "applications/$appId"
        return try {
            val (uid, email) = requireAdminActor()
            db.document(path).delete().await()
            recordAuditLog(uid, email, "DELETE_APPLICATION", "application", appId, "Deleted application $appName")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun publishNotification(
        title: String,
        body: String,
        type: String,
        targetAppId: String?
    ): Result<Unit> {
        return try {
            val (uid, email) = requireAdminActor()
            val ref = db.collection("notifications").document()
            val payload = mapOf(
                "title" to title.trim().take(120),
                "body" to body.trim().take(1000),
                "type" to type,
                "targetAppId" to targetAppId?.takeIf { it.isNotBlank() },
                "visibility" to "public",
                "createdByUid" to uid,
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>
            ref.set(payload).await()
            recordAuditLog(uid, email, "PUBLISH_NOTIFICATION", "notification", ref.id, "Published notice: ${title.take(60)}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "notifications")
            Result.failure(e)
        }
    }

    suspend fun upsertAdminUser(
        userId: String,
        email: String,
        displayName: String,
        role: String,
        active: Boolean
    ): Result<Unit> {
        val path = "admins/$userId"
        return try {
            val (uid, actorEmail) = requireAdminActor()
            val docRef = db.document(path)
            if (docRef.get().await().exists()) {
                docRef.update(
                    mapOf(
                        "email" to email.trim().take(200),
                        "displayName" to displayName.trim().take(100),
                        "role" to role,
                        "active" to active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to userId.trim().take(128),
                        "email" to email.trim().take(200),
                        "displayName" to displayName.trim().take(100),
                        "role" to role,
                        "active" to active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            recordAuditLog(uid, actorEmail, "UPSERT_ADMIN_ROLE", "admin", userId, "Assigned $role (active=$active) to $email")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun setUserAccountStatus(targetUserId: String, status: String): Result<Unit> {
        val path = "users/$targetUserId"
        return try {
            val (uid, actorEmail) = requireAdminActor()
            db.document(path).update(
                mapOf(
                    "accountStatus" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            recordAuditLog(uid, actorEmail, "SET_USER_STATUS", "user", targetUserId, "Updated user status to $status")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateSupportRequestStatus(requestId: String, status: String): Result<Unit> {
        val path = "support_requests/$requestId"
        return try {
            val (uid, actorEmail) = requireAdminActor()
            db.document(path).update(
                mapOf(
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            recordAuditLog(uid, actorEmail, "UPDATE_SUPPORT_TICKET", "support_request", requestId, "Set ticket status to $status")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePlatformSettings(
        maintenanceMode: Boolean,
        maintenanceNotice: String,
        storageProviderLabel: String
    ): Result<Unit> {
        val path = "platform_settings/global"
        return try {
            val (uid, actorEmail) = requireAdminActor()
            val ref = db.document(path)
            val payload = mapOf(
                "storeVersion" to "1.0.0",
                "maintenanceMode" to maintenanceMode,
                "maintenanceNotice" to maintenanceNotice.take(500),
                "storageProviderLabel" to storageProviderLabel.ifBlank { "NØIR Verified Storage" }.take(100),
                "noirIdEndpoint" to "https://id.noir.tech",
                "noirCloudEndpoint" to "https://cloud.noir.tech",
                "visibility" to "public",
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (ref.get().await().exists()) {
                ref.update(payload).await()
            } else {
                ref.set(payload).await()
            }
            recordAuditLog(uid, actorEmail, "UPDATE_PLATFORM_SETTINGS", "platform_settings", "global", "Maintenance=$maintenanceMode")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private suspend fun recordAuditLog(
        actorUid: String,
        actorEmail: String,
        action: String,
        targetType: String,
        targetId: String,
        summary: String
    ) {
        val logRef = db.collection("admin_audit_logs").document()
        logRef.set(
            mapOf(
                "actorUid" to actorUid.take(128),
                "actorEmail" to actorEmail.take(200),
                "action" to action.take(80),
                "targetType" to targetType.take(60),
                "targetId" to targetId.take(128),
                "summary" to summary.take(500),
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    @Suppress("UNCHECKED_CAST")
    private fun applicationCreatePayload(app: StoreApplication): Map<String, Any> = mapOf(
        "appName" to app.appName.take(80),
        "packageName" to app.packageName.take(150),
        "developerName" to app.developerName.take(100),
        "iconKey" to app.iconKey.take(80),
        "iconUrl" to app.iconUrl?.takeIf { it.isNotBlank() }?.take(500),
        "shortDescription" to app.shortDescription.take(240),
        "fullDescription" to app.fullDescription.take(4000),
        "category" to app.category,
        "screenshots" to app.screenshots.take(8),
        "features" to app.features.take(12),
        "currentVersionName" to app.currentVersionName.take(40),
        "currentVersionCode" to app.currentVersionCode,
        "currentReleaseId" to app.currentReleaseId?.takeIf { it.isNotBlank() }?.take(128),
        "apkDownloadUrl" to app.apkDownloadUrl?.takeIf { it.isNotBlank() }?.take(1000),
        "apkFileSize" to app.apkFileSize.coerceAtLeast(0L),
        "sha256Checksum" to app.sha256Checksum?.takeIf { it.isNotBlank() }?.take(128),
        "signingCertSha256" to app.signingCertSha256?.takeIf { it.isNotBlank() }?.take(128),
        "minSdkVersion" to app.minSdkVersion.coerceIn(16, 45),
        "supportedAbis" to app.supportedAbis.take(6),
        "releaseNotes" to app.releaseNotes.take(2000),
        "permissions" to app.permissions.take(20),
        "privacyPolicyUrl" to app.privacyPolicyUrl.take(500),
        "developerWebsite" to app.developerWebsite.take(500),
        "publicationStatus" to app.publicationStatus,
        "visibility" to app.visibility,
        "featured" to app.featured,
        "downloadCount" to app.downloadCount.coerceAtLeast(0L),
        "updatePolicy" to app.updatePolicy,
        "minSupportedVersionCode" to app.minSupportedVersionCode.coerceAtLeast(0L),
        "releaseDate" to app.releaseDate,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null } as Map<String, Any>

    @Suppress("UNCHECKED_CAST")
    private fun applicationUpdatePayload(app: StoreApplication): Map<String, Any> = mapOf(
        "appName" to app.appName.take(80),
        "packageName" to app.packageName.take(150),
        "developerName" to app.developerName.take(100),
        "iconKey" to app.iconKey.take(80),
        "iconUrl" to app.iconUrl?.takeIf { it.isNotBlank() }?.take(500),
        "shortDescription" to app.shortDescription.take(240),
        "fullDescription" to app.fullDescription.take(4000),
        "category" to app.category,
        "screenshots" to app.screenshots.take(8),
        "features" to app.features.take(12),
        "privacyPolicyUrl" to app.privacyPolicyUrl.take(500),
        "developerWebsite" to app.developerWebsite.take(500),
        "publicationStatus" to app.publicationStatus,
        "visibility" to app.visibility,
        "featured" to app.featured,
        "updatePolicy" to app.updatePolicy,
        "minSupportedVersionCode" to app.minSupportedVersionCode.coerceAtLeast(0L),
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null } as Map<String, Any>
}
