package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.DownloadTaskStatus
import com.example.data.local.NoirLocalDatabase
import com.example.data.local.NoirSettingsRepository
import com.example.data.model.InstalledStatus
import com.example.data.model.ResolvedAppState
import com.example.data.model.UiState
import com.example.data.remote.CatalogRepository
import com.example.data.remote.UserRepository
import com.example.engine.ApkInspector
import com.example.engine.DownloadEngine
import com.example.engine.PackageStatusChecker
import com.example.ui.components.FloatingMiniDownloadBar
import com.example.ui.components.InstallPermissionDialog
import com.example.ui.components.MainNavTab
import com.example.ui.components.NoirFloatingCapsuleNav
import com.example.ui.components.NoirNavigationRail
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AppDetailsScreen
import com.example.ui.screens.DownloadsScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.UpdatesScreen
import com.example.ui.theme.NoirAppStoreTheme
import com.example.viewmodel.NoirStoreViewModel
import com.google.firebase.firestore.FirebaseFirestore

object NoirRoutes {
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val UPDATES = "updates"
    const val DOWNLOADS = "downloads"
    const val PROFILE = "profile"
    const val NOTIFICATIONS = "notifications"
    const val ADMIN = "admin"
    const val APP_DETAILS = "app_details/{appId}"

    fun appDetails(appId: String) = "app_details/$appId"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NoirAppStoreRoot()
        }
    }
}

@Composable
fun NoirAppStoreRoot() {
    val context = LocalContext.current
    val viewModel: NoirStoreViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                val firestore = FirebaseFirestore.getInstance(dbId)
                val catalogRepo = CatalogRepository(firestore)
                val userRepo = UserRepository(firestore)
                val localDb = NoirLocalDatabase.getInstance(app)
                val settingsRepo = NoirSettingsRepository(app)
                val apkInspector = ApkInspector(app)
                val packageChecker = PackageStatusChecker(app)
                val downloadEngine = DownloadEngine(
                    context = app,
                    downloadDao = localDb.downloadDao(),
                    settingsRepository = settingsRepo,
                    apkInspector = apkInspector,
                    catalogRepository = catalogRepo,
                    userRepository = userRepo
                )
                NoirStoreViewModel(
                    catalogRepository = catalogRepo,
                    userRepository = userRepo,
                    settingsRepository = settingsRepo,
                    downloadEngine = downloadEngine,
                    packageStatusChecker = packageChecker,
                    apkInspector = apkInspector,
                    updatePrefDao = localDb.updatePrefDao(),
                    notificationReadDao = localDb.notificationReadDao()
                )
            }
        }
    )

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val adminRole by viewModel.adminRole.collectAsStateWithLifecycle()
    val appsState by viewModel.resolvedAppsState.collectAsStateWithLifecycle()
    val downloads by viewModel.downloads.collectAsStateWithLifecycle()
    val activeDownloadBanner by viewModel.activeDownloadBanner.collectAsStateWithLifecycle()
    val pendingQueue by viewModel.pendingInstallQueue.collectAsStateWithLifecycle()
    val dismissedUpdates by viewModel.dismissedUpdates.collectAsStateWithLifecycle()
    val notifications by viewModel.publicNotifications.collectAsStateWithLifecycle()
    val readNotificationIds by viewModel.readNotificationIds.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val savedApps by viewModel.savedApps.collectAsStateWithLifecycle()
    val syncedHistory by viewModel.syncedDownloadHistory.collectAsStateWithLifecycle()
    val mySupportRequests by viewModel.mySupportRequests.collectAsStateWithLifecycle()
    val platformSettings by viewModel.platformSettings.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val installPermissionPath by viewModel.installPermissionRequiredPath.collectAsStateWithLifecycle()
    val inspectedApkState by viewModel.inspectedApkState.collectAsStateWithLifecycle()

    // Admin flows
    val adminApps by viewModel.adminAllApplications.collectAsStateWithLifecycle()
    val adminReleases by viewModel.adminAllReleases.collectAsStateWithLifecycle()
    val adminAuditLogs by viewModel.adminAuditLogs.collectAsStateWithLifecycle()
    val adminSupportTickets by viewModel.adminSupportRequests.collectAsStateWithLifecycle()
    val superAdminUsers by viewModel.superAdminUsers.collectAsStateWithLifecycle()
    val superAdminTeam by viewModel.superAdminTeam.collectAsStateWithLifecycle()

    // Refresh installed package statuses whenever user returns from Android Package Installer or Settings
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshInstalledPackages()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Silent Credential Manager Google Auto Sign-In attempt on cold start (non-blocking for guest users)
    LaunchedEffect(Unit) {
        val cm = CredentialManager.create(context)
        viewModel.userRepository.attemptAutoSignIn(
            context = context,
            credentialManager = cm,
            onAuthSuccess = {},
            onUnauthenticated = {},
            scope = this
        )
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        val msg = toastMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearMessage()
    }

    NoirAppStoreTheme(
        themeMode = settings.themeMode,
        textScale = settings.textScale
    ) {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route ?: NoirRoutes.HOME

        var initialExploreCategory by rememberSaveable { mutableStateOf<String?>(null) }

        val homeListState = rememberLazyListState()
        val exploreListState = rememberLazyListState()
        val updatesListState = rememberLazyListState()
        val downloadsListState = rememberLazyListState()
        val profileListState = rememberLazyListState()

        val activeListState = when (currentRoute) {
            NoirRoutes.HOME -> homeListState
            NoirRoutes.EXPLORE -> exploreListState
            NoirRoutes.UPDATES -> updatesListState
            NoirRoutes.DOWNLOADS -> downloadsListState
            NoirRoutes.PROFILE -> profileListState
            else -> homeListState
        }

        // Scroll-aware capsule navigation auto-collapse
        var isBottomBarVisible by remember { mutableStateOf(true) }
        var previousIndex by remember { mutableIntStateOf(0) }
        var previousOffset by remember { mutableIntStateOf(0) }
        LaunchedEffect(activeListState, currentRoute) {
            isBottomBarVisible = true
            previousIndex = activeListState.firstVisibleItemIndex
            previousOffset = activeListState.firstVisibleItemScrollOffset
            snapshotFlow {
                activeListState.firstVisibleItemIndex to activeListState.firstVisibleItemScrollOffset
            }.collect { (idx, off) ->
                if (idx == 0 && off < 40) {
                    isBottomBarVisible = true
                } else if (idx > previousIndex || (idx == previousIndex && off > previousOffset + 24)) {
                    isBottomBarVisible = false
                } else if (idx < previousIndex || (idx == previousIndex && off < previousOffset - 24)) {
                    isBottomBarVisible = true
                }
                previousIndex = idx
                previousOffset = off
            }
        }

        val resolvedApps = (appsState as? UiState.Success)?.data ?: emptyList()
        val updateCount = remember(resolvedApps, dismissedUpdates) {
            val dismissedMap = dismissedUpdates.associate { it.appId to it.dismissedVersionCode }
            resolvedApps.count {
                it.status == InstalledStatus.UPDATE_AVAILABLE &&
                    dismissedMap[it.app.id] != it.app.currentVersionCode
            }
        }
        val unreadNotifCount = remember(notifications, readNotificationIds) {
            notifications.count { !readNotificationIds.contains(it.id) }
        }

        val showMainChrome = currentRoute in setOf(
            NoirRoutes.HOME,
            NoirRoutes.EXPLORE,
            NoirRoutes.UPDATES,
            NoirRoutes.DOWNLOADS,
            NoirRoutes.PROFILE
        )

        val selectedTab = when (currentRoute) {
            NoirRoutes.EXPLORE -> MainNavTab.EXPLORE
            NoirRoutes.UPDATES -> MainNavTab.UPDATES
            NoirRoutes.DOWNLOADS -> MainNavTab.DOWNLOADS
            NoirRoutes.PROFILE -> MainNavTab.PROFILE
            else -> MainNavTab.HOME
        }

        val handleAppPrimaryAction: (ResolvedAppState) -> Unit = { resolved ->
            val app = resolved.app
            val existingDl = downloads.firstOrNull {
                it.appId == app.id && it.versionCode == app.currentVersionCode
            }
            when {
                existingDl?.taskStatus == DownloadTaskStatus.COMPLETED &&
                    !existingDl.localFilePath.isNullOrBlank() &&
                    (resolved.status == InstalledStatus.NOT_INSTALLED || resolved.status == InstalledStatus.UPDATE_AVAILABLE) -> {
                    viewModel.triggerInstallHandoff(existingDl.localFilePath)
                }
                resolved.status == InstalledStatus.UP_TO_DATE -> {
                    viewModel.launchInstalledApp(app.packageName, app.appName)
                }
                resolved.status == InstalledStatus.NOT_INSTALLED || resolved.status == InstalledStatus.UPDATE_AVAILABLE -> {
                    viewModel.startOrResumeDownload(app)
                }
                else -> {
                    navController.navigate(NoirRoutes.appDetails(app.id))
                }
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            val isWideScreen = maxWidth >= 720.dp
            val bottomPadding = when {
                isWideScreen && activeDownloadBanner != null -> 96.dp
                isWideScreen -> 28.dp
                activeDownloadBanner != null -> 176.dp
                showMainChrome -> 108.dp
                else -> 32.dp
            }

            Scaffold(
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(bottom = if (showMainChrome && !isWideScreen) 90.dp else 16.dp)
                    )
                },
                containerColor = MaterialTheme.colorScheme.background
            ) { _ ->
                Row(modifier = Modifier.fillMaxSize()) {
                    if (isWideScreen && showMainChrome) {
                        NoirNavigationRail(
                            selectedTab = selectedTab,
                            updateCount = updateCount,
                            hasActiveDownload = activeDownloadBanner != null,
                            onSelectTab = { tab ->
                                navController.navigate(tab.route) {
                                    popUpTo(NoirRoutes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        NavHost(
                            navController = navController,
                            startDestination = NoirRoutes.HOME
                        ) {
                            composable(NoirRoutes.HOME) {
                                HomeScreen(
                                    appsState = appsState,
                                    downloads = downloads,
                                    unreadNotificationCount = unreadNotifCount,
                                    platformSettings = platformSettings,
                                    isSignedIn = currentUser != null,
                                    listState = homeListState,
                                    bottomContentPadding = bottomPadding,
                                    onOpenSearch = {
                                        initialExploreCategory = null
                                        navController.navigate(NoirRoutes.EXPLORE)
                                    },
                                    onOpenNotifications = { navController.navigate(NoirRoutes.NOTIFICATIONS) },
                                    onOpenProfile = { navController.navigate(NoirRoutes.PROFILE) },
                                    onOpenExploreCategory = { category ->
                                        initialExploreCategory = category
                                        navController.navigate(NoirRoutes.EXPLORE)
                                    },
                                    onOpenExploreAll = {
                                        initialExploreCategory = null
                                        navController.navigate(NoirRoutes.EXPLORE)
                                    },
                                    onAppClick = { appId -> navController.navigate(NoirRoutes.appDetails(appId)) },
                                    onAppPrimaryAction = handleAppPrimaryAction
                                )
                            }

                            composable(NoirRoutes.EXPLORE) {
                                ExploreScreen(
                                    appsState = appsState,
                                    downloads = downloads,
                                    initialCategoryFilter = initialExploreCategory,
                                    listState = exploreListState,
                                    bottomContentPadding = bottomPadding,
                                    onAppClick = { appId -> navController.navigate(NoirRoutes.appDetails(appId)) },
                                    onAppPrimaryAction = handleAppPrimaryAction
                                )
                            }

                            composable(NoirRoutes.UPDATES) {
                                UpdatesScreen(
                                    appsState = appsState,
                                    downloads = downloads,
                                    dismissedUpdates = dismissedUpdates,
                                    pendingQueueCount = pendingQueue.size,
                                    listState = updatesListState,
                                    bottomContentPadding = bottomPadding,
                                    onRefreshUpdates = { viewModel.refreshInstalledPackages() },
                                    onUpdateSingle = handleAppPrimaryAction,
                                    onQueueSelectedUpdates = { list ->
                                        viewModel.queueSequentialUpdates(list, downloads)
                                    },
                                    onContinueQueuedUpdate = { viewModel.launchNextQueuedUpdate() },
                                    onDismissReminder = { id, code -> viewModel.dismissOptionalUpdate(id, code) },
                                    onOpenDetails = { id -> navController.navigate(NoirRoutes.appDetails(id)) }
                                )
                            }

                            composable(NoirRoutes.DOWNLOADS) {
                                DownloadsScreen(
                                    downloads = downloads,
                                    syncedHistory = syncedHistory,
                                    catalogApps = resolvedApps.map { it.app },
                                    localCacheSizeBytes = viewModel.downloadEngine.calculateLocalCacheSizeBytes(),
                                    listState = downloadsListState,
                                    bottomContentPadding = bottomPadding,
                                    onPause = { id -> viewModel.pauseDownload(id) },
                                    onResumeOrRetry = { app -> viewModel.startOrResumeDownload(app) },
                                    onCancel = { id -> viewModel.cancelDownload(id) },
                                    onInstallApk = { path -> viewModel.triggerInstallHandoff(path) },
                                    onClearHistory = { viewModel.clearDownloadHistory() },
                                    onClearApkCache = { viewModel.clearLocalApkCache() }
                                )
                            }

                            composable(NoirRoutes.PROFILE) {
                                ProfileSettingsScreen(
                                    currentUser = currentUser,
                                    userProfile = userProfile,
                                    adminRole = adminRole,
                                    savedApps = savedApps,
                                    installedApps = resolvedApps.filter { it.installedInfo.installed },
                                    supportRequests = mySupportRequests,
                                    settings = settings,
                                    localCacheBytes = viewModel.downloadEngine.calculateLocalCacheSizeBytes(),
                                    userRepository = viewModel.userRepository,
                                    listState = profileListState,
                                    bottomContentPadding = bottomPadding,
                                    onOpenAdminDashboard = { navController.navigate(NoirRoutes.ADMIN) },
                                    onOpenAppDetails = { id -> navController.navigate(NoirRoutes.appDetails(id)) },
                                    onOpenDownloads = { navController.navigate(NoirRoutes.DOWNLOADS) },
                                    onThemeChange = viewModel::setThemeMode,
                                    onLanguageChange = viewModel::setLanguage,
                                    onTextScaleChange = viewModel::setTextScale,
                                    onGraphicsModeChange = viewModel::setGraphicsMode,
                                    onReducedAnimChange = viewModel::setReducedAnimations,
                                    onBatteryConsciousChange = viewModel::setBatteryConscious,
                                    onWifiOnlyChange = viewModel::setWifiOnly,
                                    onAutoCheckUpdatesChange = viewModel::setAutoCheckUpdates,
                                    onNotifyNewAppsChange = viewModel::setNotifyNewApps,
                                    onNotifyUpdatesChange = viewModel::setNotifyUpdates,
                                    onNotifyImportantChange = viewModel::setNotifyImportant,
                                    onNotifyMaintenanceChange = viewModel::setNotifyMaintenance,
                                    onScreenReaderChange = viewModel::setScreenReaderHints,
                                    onPrivacyChange = viewModel::setPrivacyMinimal,
                                    onToggleNoirId = viewModel::toggleNoirIdLink,
                                    onClearCache = viewModel::clearLocalApkCache,
                                    onSubmitSupport = viewModel::submitSupportRequest,
                                    onShowMessage = viewModel::showMessage
                                )
                            }

                            composable(NoirRoutes.NOTIFICATIONS) {
                                NotificationsScreen(
                                    notifications = notifications,
                                    readIds = readNotificationIds,
                                    bottomContentPadding = bottomPadding,
                                    onBack = { navController.popBackStack() },
                                    onNotificationClick = { notif ->
                                        viewModel.markNotificationRead(notif.id)
                                        notif.targetAppId?.takeIf { it.isNotBlank() }?.let { id ->
                                            navController.navigate(NoirRoutes.appDetails(id))
                                        }
                                    }
                                )
                            }

                            composable(
                                route = NoirRoutes.APP_DETAILS,
                                arguments = listOf(navArgument("appId") { type = NavType.StringType })
                            ) { entry ->
                                val appId = entry.arguments?.getString("appId") ?: ""
                                val resolved = resolvedApps.firstOrNull { it.app.id == appId }
                                val releasesFlow = remember(appId) { viewModel.observeReleasesForApp(appId) }
                                AppDetailsScreen(
                                    resolved = resolved,
                                    releasesFlow = releasesFlow,
                                    downloads = downloads,
                                    bottomContentPadding = bottomPadding,
                                    onBack = { navController.popBackStack() },
                                    onPrimaryAction = handleAppPrimaryAction,
                                    onToggleSave = { item ->
                                        viewModel.toggleSavedApp(item.app, item.isSaved)
                                    },
                                    onReportIssue = { id ->
                                        navController.navigate(NoirRoutes.PROFILE)
                                        viewModel.showMessage("Open Contact Support in Profile to report an issue for $id.")
                                    }
                                )
                            }

                            composable(NoirRoutes.ADMIN) {
                                AdminDashboardScreen(
                                    adminRole = adminRole,
                                    applications = adminApps,
                                    releases = adminReleases,
                                    auditLogs = adminAuditLogs,
                                    users = superAdminUsers,
                                    admins = superAdminTeam,
                                    supportRequests = adminSupportTickets,
                                    platformSettings = platformSettings,
                                    localStagingBytes = viewModel.downloadEngine.calculateLocalCacheSizeBytes(),
                                    inspectedApkState = inspectedApkState,
                                    apkInspector = viewModel.apkInspector,
                                    bottomContentPadding = 32.dp,
                                    onBack = { navController.popBackStack() },
                                    onSeedCatalog = viewModel::seedInitialCatalog,
                                    onSaveApplication = viewModel::saveApplication,
                                    onSetAppStatus = viewModel::setAppPublicationStatus,
                                    onDeleteApplication = viewModel::deleteApplication,
                                    onPickApkUri = viewModel::inspectAdminPickedApk,
                                    onClearInspectedApk = viewModel::clearInspectedApk,
                                    onPublishRelease = viewModel::publishApkRelease,
                                    onUpdateReleaseStatus = viewModel::updateReleaseStatus,
                                    onPublishNotice = viewModel::publishAdminNotification,
                                    onUpsertAdmin = viewModel::upsertAdminMember,
                                    onSetUserStatus = viewModel::setUserAccountStatus,
                                    onUpdateTicketStatus = viewModel::updateSupportRequestStatus,
                                    onUpdatePlatformSettings = viewModel::updatePlatformSettings
                                )
                            }
                        }

                        // Floating Mini Download Capsule (never overlaps bottom nav capsule!)
                        val miniDl = activeDownloadBanner
                        if (miniDl != null) {
                            val navOffset = if (!isWideScreen && showMainChrome && isBottomBarVisible) 92.dp else 14.dp
                            FloatingMiniDownloadBar(
                                download = miniDl,
                                graphicsMode = settings.graphicsMode,
                                onPauseResume = {
                                    if (miniDl.taskStatus == DownloadTaskStatus.PAUSED) {
                                        resolvedApps.firstOrNull { it.app.id == miniDl.appId }?.app?.let {
                                            viewModel.startOrResumeDownload(it)
                                        }
                                    } else {
                                        viewModel.pauseDownload(miniDl.downloadId)
                                    }
                                },
                                onOpenDownloads = {
                                    navController.navigate(NoirRoutes.DOWNLOADS) {
                                        launchSingleTop = true
                                    }
                                },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .navigationBarsPadding()
                                    .padding(horizontal = 16.dp)
                                    .padding(bottom = navOffset)
                            )
                        }

                        // Floating Capsule Bottom Navigation (Phones & Compact screens)
                        if (!isWideScreen && showMainChrome) {
                            NoirFloatingCapsuleNav(
                                selectedTab = selectedTab,
                                updateCount = updateCount,
                                hasActiveDownload = activeDownloadBanner != null,
                                visible = isBottomBarVisible,
                                graphicsMode = settings.graphicsMode,
                                reducedAnimations = settings.reducedAnimations,
                                onSelectTab = { tab ->
                                    navController.navigate(tab.route) {
                                        popUpTo(NoirRoutes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                modifier = Modifier.align(Alignment.BottomCenter)
                            )
                        }
                    }
                }
            }
        }

        if (installPermissionPath != null) {
            InstallPermissionDialog(
                onOpenSettings = {
                    viewModel.clearInstallPermissionPrompt()
                    viewModel.downloadEngine.openInstallUnknownAppsSettings()
                },
                onDismiss = { viewModel.clearInstallPermissionPrompt() }
            )
        }
    }
}
