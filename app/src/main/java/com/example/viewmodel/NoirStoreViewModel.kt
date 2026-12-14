package com.example.viewmodel

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.DismissedUpdateEntity
import com.example.data.local.DownloadTaskStatus
import com.example.data.local.LocalDownloadEntity
import com.example.data.local.NoirSettingsRepository
import com.example.data.local.NoirUserSettings
import com.example.data.local.NotificationReadDao
import com.example.data.local.ReadNotificationEntity
import com.example.data.local.UpdatePrefDao
import com.example.data.model.AdminAuditLog
import com.example.data.model.AdminRole
import com.example.data.model.AdminUser
import com.example.data.model.AppRelease
import com.example.data.model.DownloadHistoryRecord
import com.example.data.model.GraphicsMode
import com.example.data.model.InitialNoirCatalog
import com.example.data.model.InstalledPackageInfo
import com.example.data.model.InstalledStatus
import com.example.data.model.PlatformSettings
import com.example.data.model.PublicationStatus
import com.example.data.model.ReleaseStatus
import com.example.data.model.ResolvedAppState
import com.example.data.model.SavedApp
import com.example.data.model.StoreApplication
import com.example.data.model.StoreNotification
import com.example.data.model.SupportRequest
import com.example.data.model.TextScaleOption
import com.example.data.model.ThemeMode
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.remote.CatalogRepository
import com.example.data.remote.UserRepository
import com.example.engine.ApkInspector
import com.example.engine.DownloadEngine
import com.example.engine.InspectedApkMetadata
import com.example.engine.InstallHandoffResult
import com.example.engine.PackageStatusChecker
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class ExploreFilter {
    ALL,
    PUBLISHED_ONLY,
    INSTALLED,
    UPDATES_AVAILABLE
}

enum class ExploreSort(val label: String) {
    RECENTLY_UPDATED("Recently Updated"),
    RECENTLY_ADDED("Recently Added"),
    POPULARITY("Most Popular"),
    NAME("Name (A–Z)")
}

@OptIn(ExperimentalCoroutinesApi::class)
class NoirStoreViewModel(
    val catalogRepository: CatalogRepository,
    val userRepository: UserRepository,
    val settingsRepository: NoirSettingsRepository,
    val downloadEngine: DownloadEngine,
    val packageStatusChecker: PackageStatusChecker,
    val apkInspector: ApkInspector,
    private val updatePrefDao: UpdatePrefDao,
    private val notificationReadDao: NotificationReadDao
) : ViewModel() {

    private val _packageRefreshTick = MutableStateFlow(0L)
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _installPermissionRequiredPath = MutableStateFlow<String?>(null)
    val installPermissionRequiredPath: StateFlow<String?> = _installPermissionRequiredPath.asStateFlow()

    private val _inspectedApkState = MutableStateFlow<UiState<InspectedApkMetadata>?>(null)
    val inspectedApkState: StateFlow<UiState<InspectedApkMetadata>?> = _inspectedApkState.asStateFlow()

    val currentUser: StateFlow<FirebaseUser?> = userRepository.observeAuthUser()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val adminRole: StateFlow<AdminRole?> = currentUser
        .flatMapLatest { user -> userRepository.observeAdminRole(user) }
        .catch { error ->
            if (error is CancellationException) throw error
            emit(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val settings: StateFlow<NoirUserSettings> = settingsRepository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), NoirUserSettings())

    val platformSettings: StateFlow<PlatformSettings?> = catalogRepository.observePlatformSettings()
        .catch { error ->
            unwrapFirestoreOrRethrow(error)
            emit(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    private val publicCatalogRaw: StateFlow<UiState<List<StoreApplication>>> =
        catalogRepository.observePublicApplications()
            .map<List<StoreApplication>, UiState<List<StoreApplication>>> { apps ->
                val effective = if (apps.isEmpty()) InitialNoirCatalog.entries else apps
                UiState.Success(effective)
            }
            .catch { error ->
                val root = unwrapFirestoreOrRethrow(error)
                Log.w("NoirStoreVM", "Public catalog observation fallback", root)
                emit(UiState.Success(InitialNoirCatalog.entries))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val savedApps: StateFlow<List<SavedApp>> = currentUser
        .flatMapLatest { user ->
            val uid = user?.uid
            if (uid.isNullOrBlank()) flowOf(emptyList())
            else userRepository.observeSavedApps(uid)
        }
        .catch { error ->
            unwrapFirestoreOrRethrow(error)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val resolvedAppsState: StateFlow<UiState<List<ResolvedAppState>>> = combine(
        publicCatalogRaw,
        savedApps,
        _packageRefreshTick
    ) { catalogState, savedList, _ ->
        when (catalogState) {
            is UiState.Loading -> UiState.Loading
            is UiState.Error -> UiState.Error(catalogState.message)
            is UiState.Success -> {
                val savedIds = savedList.map { it.appId }.toSet()
                val resolved = catalogState.data.map { app ->
                    val pkgInfo = packageStatusChecker.inspectInstalledPackage(app.packageName)
                    val status = packageStatusChecker.resolveAppStatus(app, pkgInfo)
                    ResolvedAppState(
                        app = app,
                        installedInfo = pkgInfo,
                        status = status,
                        isSaved = savedIds.contains(app.id)
                    )
                }
                UiState.Success(resolved)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val downloads: StateFlow<List<LocalDownloadEntity>> = downloadEngine.downloadsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeDownloadBanner: StateFlow<LocalDownloadEntity?> = downloads
        .map { list ->
            list.firstOrNull {
                it.taskStatus == DownloadTaskStatus.DOWNLOADING ||
                    it.taskStatus == DownloadTaskStatus.VERIFYING ||
                    it.taskStatus == DownloadTaskStatus.QUEUED
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val pendingInstallQueue: StateFlow<List<String>> = downloadEngine.pendingInstallQueue

    val dismissedUpdates: StateFlow<List<DismissedUpdateEntity>> = updatePrefDao.observeDismissedUpdates()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val publicNotifications: StateFlow<List<StoreNotification>> = catalogRepository.observePublicNotifications()
        .catch { error ->
            unwrapFirestoreOrRethrow(error)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val readNotificationIds: StateFlow<Set<String>> = notificationReadDao.observeReadIds()
        .map { it.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val userProfile: StateFlow<UserProfile?> = currentUser
        .flatMapLatest { user ->
            val uid = user?.uid
            if (uid.isNullOrBlank()) flowOf(null)
            else userRepository.observeUserProfile(uid)
        }
        .catch { error ->
            unwrapFirestoreOrRethrow(error)
            emit(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val syncedDownloadHistory: StateFlow<List<DownloadHistoryRecord>> = currentUser
        .flatMapLatest { user ->
            val uid = user?.uid
            if (uid.isNullOrBlank()) flowOf(emptyList())
            else userRepository.observeSyncedDownloadHistory(uid)
        }
        .catch { error ->
            unwrapFirestoreOrRethrow(error)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val mySupportRequests: StateFlow<List<SupportRequest>> = currentUser
        .flatMapLatest { user ->
            val uid = user?.uid
            if (uid.isNullOrBlank()) flowOf(emptyList())
            else userRepository.observeMySupportRequests(uid)
        }
        .catch { error ->
            unwrapFirestoreOrRethrow(error)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // --- ADMIN FLOWS (GATED BY adminRole != null) ---
    val adminAllApplications: StateFlow<List<StoreApplication>> = adminRole
        .flatMapLatest { role ->
            if (role == null) flowOf(emptyList())
            else catalogRepository.observeAllApplicationsForAdmin()
        }
        .catch { error ->
            unwrapFirestoreOrRethrow(error)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminAllReleases: StateFlow<List<AppRelease>> = adminRole
        .flatMapLatest { role ->
            if (role == null) flowOf(emptyList())
            else catalogRepository.observeAllReleasesForAdmin()
        }
        .catch { error ->
            unwrapFirestoreOrRethrow(error)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminAuditLogs: StateFlow<List<AdminAuditLog>> = adminRole
        .flatMapLatest { role ->
            if (role == null) flowOf(emptyList())
            else catalogRepository.observeAuditLogsForAdmin()
        }
        .catch { error ->
            unwrapFirestoreOrRethrow(error)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminSupportRequests: StateFlow<List<SupportRequest>> = adminRole
        .flatMapLatest { role ->
            if (role == null) flowOf(emptyList())
            else catalogRepository.observeAllSupportRequestsForAdmin()
        }
        .catch { error ->
            unwrapFirestoreOrRethrow(error)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val superAdminUsers: StateFlow<List<UserProfile>> = adminRole
        .flatMapLatest { role ->
            if (role != AdminRole.SUPER_ADMIN) flowOf(emptyList())
            else catalogRepository.observeAllUsersForSuperAdmin()
        }
        .catch { error ->
            unwrapFirestoreOrRethrow(error)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val superAdminTeam: StateFlow<List<AdminUser>> = adminRole
        .flatMapLatest { role ->
            if (role != AdminRole.SUPER_ADMIN) flowOf(emptyList())
            else catalogRepository.observeAdmins()
        }
        .catch { error ->
            unwrapFirestoreOrRethrow(error)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun observeReleasesForApp(appId: String): Flow<List<AppRelease>> =
        catalogRepository.observePublicReleasesForApp(appId)
            .catch { error ->
                unwrapFirestoreOrRethrow(error)
                emit(emptyList())
            }

    fun refreshInstalledPackages() {
        _packageRefreshTick.value = System.currentTimeMillis()
    }

    fun showMessage(message: String) {
        _toastMessage.value = message
    }

    fun clearMessage() {
        _toastMessage.value = null
    }

    fun clearInstallPermissionPrompt() {
        _installPermissionRequiredPath.value = null
    }

    fun startOrResumeDownload(app: StoreApplication) {
        if (!app.isPublishedAndDownloadable) {
            showMessage("${app.appName} is not yet published for download.")
            return
        }
        downloadEngine.startDownload(app)
    }

    fun pauseDownload(downloadId: String) = downloadEngine.pauseDownload(downloadId)

    fun cancelDownload(downloadId: String) = downloadEngine.cancelDownload(downloadId)

    fun triggerInstallHandoff(filePath: String) {
        when (val res = downloadEngine.launchApkInstaller(filePath)) {
            InstallHandoffResult.LaunchedInstaller -> {
                _installPermissionRequiredPath.value = null
            }
            InstallHandoffResult.RequiresInstallPermission -> {
                _installPermissionRequiredPath.value = filePath
            }
            is InstallHandoffResult.Failed -> {
                showMessage(res.message)
            }
        }
    }

    fun launchInstalledApp(packageName: String, appName: String) {
        if (!packageStatusChecker.launchInstalledApp(packageName)) {
            showMessage("$appName does not expose a launchable activity on this device.")
        }
    }

    fun toggleSavedApp(app: StoreApplication, currentlySaved: Boolean) {
        viewModelScope.launch {
            val res = userRepository.toggleSavedApp(app, currentlySaved)
            res.onSuccess {
                showMessage(if (currentlySaved) "Removed ${app.appName} from saved apps." else "Saved ${app.appName} to library.")
            }.onFailure { err ->
                showMessage(err.localizedMessage ?: "Sign in with Google to save apps.")
            }
        }
    }

    fun dismissOptionalUpdate(appId: String, versionCode: Long) {
        viewModelScope.launch {
            updatePrefDao.dismissUpdate(
                DismissedUpdateEntity(appId, versionCode, System.currentTimeMillis())
            )
            showMessage("Update reminder dismissed for v$versionCode.")
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            notificationReadDao.markRead(
                ReadNotificationEntity(notificationId, System.currentTimeMillis())
            )
        }
    }

    fun queueSequentialUpdates(appsToUpdate: List<ResolvedAppState>, completedDownloads: List<LocalDownloadEntity>) {
        val readyPaths = mutableListOf<String>()
        val needDownload = mutableListOf<StoreApplication>()
        appsToUpdate.forEach { resolved ->
            val matching = completedDownloads.firstOrNull {
                it.appId == resolved.app.id &&
                    it.versionCode == resolved.app.currentVersionCode &&
                    it.taskStatus == DownloadTaskStatus.COMPLETED &&
                    !it.localFilePath.isNullOrBlank()
            }
            if (matching?.localFilePath != null) {
                readyPaths.add(matching.localFilePath)
            } else {
                needDownload.add(resolved.app)
            }
        }
        needDownload.forEach { downloadEngine.startDownload(it) }
        if (readyPaths.isNotEmpty()) {
            downloadEngine.enqueueSequentialUpdateInstall(readyPaths)
            val first = downloadEngine.popNextQueuedInstall()
            if (first != null) {
                triggerInstallHandoff(first)
            }
        } else if (needDownload.isNotEmpty()) {
            showMessage("Downloading ${needDownload.size} update(s). Android requires confirmation for each install once verified.")
        }
    }

    fun launchNextQueuedUpdate() {
        val next = downloadEngine.popNextQueuedInstall()
        if (next != null) {
            triggerInstallHandoff(next)
        }
    }

    // --- SETTINGS ACTIONS ---
    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    fun setLanguage(lang: String) = viewModelScope.launch { settingsRepository.setLanguage(lang) }
    fun setTextScale(scale: TextScaleOption) = viewModelScope.launch { settingsRepository.setTextScale(scale) }
    fun setGraphicsMode(mode: GraphicsMode) = viewModelScope.launch { settingsRepository.setGraphicsMode(mode) }
    fun setReducedAnimations(v: Boolean) = viewModelScope.launch { settingsRepository.setReducedAnimations(v) }
    fun setBatteryConscious(v: Boolean) = viewModelScope.launch { settingsRepository.setBatteryConsciousMode(v) }
    fun setWifiOnly(v: Boolean) = viewModelScope.launch { settingsRepository.setWifiOnlyDownloads(v) }
    fun setAutoCheckUpdates(v: Boolean) = viewModelScope.launch { settingsRepository.setAutoCheckUpdates(v) }
    fun setNotifyNewApps(v: Boolean) = viewModelScope.launch { settingsRepository.setNotifyNewApps(v) }
    fun setNotifyUpdates(v: Boolean) = viewModelScope.launch { settingsRepository.setNotifyUpdates(v) }
    fun setNotifyImportant(v: Boolean) = viewModelScope.launch { settingsRepository.setNotifyImportantNotices(v) }
    fun setNotifyMaintenance(v: Boolean) = viewModelScope.launch { settingsRepository.setNotifyMaintenance(v) }
    fun setScreenReaderHints(v: Boolean) = viewModelScope.launch { settingsRepository.setScreenReaderHints(v) }
    fun setPrivacyMinimal(v: Boolean) = viewModelScope.launch { settingsRepository.setPrivacyMinimalTelemetry(v) }

    fun clearLocalApkCache() {
        viewModelScope.launch {
            val freed = withContext(Dispatchers.IO) { downloadEngine.clearAllLocalApks() }
            downloadEngine.clearHistory()
            showMessage("Cleared local APK cache (${com.example.engine.formatBytes(freed)} freed).")
        }
    }

    fun clearDownloadHistory() = downloadEngine.clearHistory()

    fun toggleNoirIdLink(linked: Boolean) {
        viewModelScope.launch {
            userRepository.setNoirIdLinked(linked)
                .onSuccess { showMessage(if (linked) "NØIR ID integration marked ready." else "NØIR ID integration unlinked.") }
                .onFailure { showMessage(it.localizedMessage ?: "Failed to update NØIR ID status.") }
        }
    }

    fun submitSupportRequest(category: String, subject: String, message: String, appId: String?) {
        viewModelScope.launch {
            userRepository.submitSupportRequest(category, subject, message, appId)
                .onSuccess { showMessage("Support request submitted. NØIR Support will review it.") }
                .onFailure { showMessage(it.localizedMessage ?: "Failed to submit support request.") }
        }
    }

    // --- ADMIN ACTIONS ---
    fun inspectAdminPickedApk(uri: Uri) {
        _inspectedApkState.value = UiState.Loading
        viewModelScope.launch(Dispatchers.IO) {
            val result = apkInspector.inspectPickedApk(uri)
            _inspectedApkState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.localizedMessage ?: "Invalid APK file.") }
            )
        }
    }

    fun clearInspectedApk() {
        _inspectedApkState.value = null
    }

    fun seedInitialCatalog() {
        viewModelScope.launch {
            catalogRepository.seedInitialNoirCatalog()
                .onSuccess { count -> showMessage(if (count > 0) "Seeded $count official NØIR catalog listings." else "Official NØIR catalog is already initialized.") }
                .onFailure { showMessage(it.localizedMessage ?: "Catalog seed failed.") }
        }
    }

    fun saveApplication(app: StoreApplication, isNew: Boolean, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            catalogRepository.saveApplication(app, isNew)
                .onSuccess {
                    showMessage("Saved ${app.appName} to central catalog.")
                    onDone()
                }
                .onFailure { showMessage(it.localizedMessage ?: "Failed to save application.") }
        }
    }

    fun publishApkRelease(
        app: StoreApplication,
        release: AppRelease,
        notifyUsers: Boolean,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            catalogRepository.publishApkRelease(app, release, notifyUsers)
                .onSuccess {
                    showMessage("Published ${app.appName} v${release.versionName} (${release.versionCode}).")
                    _inspectedApkState.value = null
                    onDone()
                }
                .onFailure { showMessage(it.localizedMessage ?: "Release publishing failed.") }
        }
    }

    fun setAppPublicationStatus(app: StoreApplication, status: PublicationStatus, visibility: String) {
        viewModelScope.launch {
            catalogRepository.setApplicationPublicationStatus(app, status, visibility)
                .onSuccess { showMessage("${app.appName} updated to ${status.name}.") }
                .onFailure { showMessage(it.localizedMessage ?: "Status change failed.") }
        }
    }

    fun updateReleaseStatus(release: AppRelease, status: ReleaseStatus, visibility: String) {
        viewModelScope.launch {
            catalogRepository.updateReleaseStatus(release, status, visibility)
                .onSuccess { showMessage("Release v${release.versionName} marked ${status.name}.") }
                .onFailure { showMessage(it.localizedMessage ?: "Release update failed.") }
        }
    }

    fun deleteApplication(app: StoreApplication) {
        viewModelScope.launch {
            catalogRepository.deleteApplication(app.id, app.appName)
                .onSuccess { showMessage("Deleted ${app.appName}.") }
                .onFailure { showMessage(it.localizedMessage ?: "Delete failed (Super Admin required).") }
        }
    }

    fun publishAdminNotification(title: String, body: String, type: String, targetAppId: String?) {
        viewModelScope.launch {
            catalogRepository.publishNotification(title, body, type, targetAppId)
                .onSuccess { showMessage("Notification published.") }
                .onFailure { showMessage(it.localizedMessage ?: "Notification publish failed.") }
        }
    }

    fun upsertAdminMember(userId: String, email: String, displayName: String, role: String, active: Boolean) {
        viewModelScope.launch {
            catalogRepository.upsertAdminUser(userId, email, displayName, role, active)
                .onSuccess { showMessage("Administrator permissions updated.") }
                .onFailure { showMessage(it.localizedMessage ?: "Failed to update admin.") }
        }
    }

    fun setUserAccountStatus(targetUserId: String, status: String) {
        viewModelScope.launch {
            catalogRepository.setUserAccountStatus(targetUserId, status)
                .onSuccess { showMessage("Account status set to $status.") }
                .onFailure { showMessage(it.localizedMessage ?: "Failed to update account.") }
        }
    }

    fun updateSupportRequestStatus(requestId: String, status: String) {
        viewModelScope.launch {
            catalogRepository.updateSupportRequestStatus(requestId, status)
                .onSuccess { showMessage("Ticket updated to $status.") }
                .onFailure { showMessage(it.localizedMessage ?: "Failed to update ticket.") }
        }
    }

    fun updatePlatformSettings(maintenanceMode: Boolean, maintenanceNotice: String, storageLabel: String) {
        viewModelScope.launch {
            catalogRepository.updatePlatformSettings(maintenanceMode, maintenanceNotice, storageLabel)
                .onSuccess { showMessage("Platform configuration saved.") }
                .onFailure { showMessage(it.localizedMessage ?: "Failed to save platform settings.") }
        }
    }

    private fun unwrapFirestoreOrRethrow(error: Throwable): Throwable {
        val fsError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsError == null && error is CancellationException) throw error
        return fsError ?: error
    }
}
