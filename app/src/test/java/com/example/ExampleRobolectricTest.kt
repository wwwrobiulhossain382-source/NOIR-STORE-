package com.example

import android.content.Context
import android.os.Build
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.InitialNoirCatalog
import com.example.data.model.InstalledPackageInfo
import com.example.data.model.InstalledStatus
import com.example.data.model.PublicationStatus
import com.example.data.model.ResolvedAppState
import com.example.data.model.StoreApplication
import com.example.data.model.ThemeMode
import com.example.data.model.UiState
import com.example.engine.ApkInspector
import com.example.engine.InspectedApkMetadata
import com.example.engine.PackageStatusChecker
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.NoirAppStoreTheme
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeRule = createComposeRule()

  private fun appContext(): Context = ApplicationProvider.getApplicationContext()

  @Test
  fun `app name matches Noir Store`() {
    assertEquals("Noir Store", appContext().getString(R.string.app_name))
  }

  @Test
  fun `package status checker resolves update, signature mismatch, and unpublished states`() {
    val checker = PackageStatusChecker(appContext())

    val unpublished = InitialNoirCatalog.entries.first()
    assertEquals(
      InstalledStatus.UNPUBLISHED,
      checker.resolveAppStatus(unpublished, InstalledPackageInfo(unpublished.packageName, installed = false))
    )

    val publishedApp = StoreApplication(
      id = "noir_music",
      appName = "NØIR MUSIC",
      packageName = "com.noir.music",
      apkDownloadUrl = "https://cdn.noir.tech/noir-music-v2.apk",
      apkFileSize = 15_000_000L,
      sha256Checksum = "a".repeat(64),
      signingCertSha256 = "11".repeat(32),
      currentVersionCode = 20L,
      currentVersionName = "2.0.0",
      minSdkVersion = 24,
      publicationStatus = PublicationStatus.PUBLISHED.name
    )

    assertEquals(
      InstalledStatus.NOT_INSTALLED,
      checker.resolveAppStatus(publishedApp, InstalledPackageInfo("com.noir.music", installed = false))
    )

    assertEquals(
      InstalledStatus.UPDATE_AVAILABLE,
      checker.resolveAppStatus(
        publishedApp,
        InstalledPackageInfo("com.noir.music", installed = true, versionCode = 10L, signingCertSha256 = "11".repeat(32))
      )
    )

    assertEquals(
      InstalledStatus.UP_TO_DATE,
      checker.resolveAppStatus(
        publishedApp,
        InstalledPackageInfo("com.noir.music", installed = true, versionCode = 20L, signingCertSha256 = "11".repeat(32))
      )
    )

    assertEquals(
      InstalledStatus.SIGNATURE_MISMATCH,
      checker.resolveAppStatus(
        publishedApp,
        InstalledPackageInfo("com.noir.music", installed = true, versionCode = 10L, signingCertSha256 = "ff".repeat(32))
      )
    )

    val futureSdkApp = publishedApp.copy(minSdkVersion = Build.VERSION.SDK_INT + 10)
    assertEquals(
      InstalledStatus.INCOMPATIBLE,
      checker.resolveAppStatus(futureSdkApp, InstalledPackageInfo("com.noir.music", installed = false))
    )
  }

  @Test
  fun `apk inspector enforces sandbox path confinement, checksum, and compatibility checks`() {
    val context = appContext()
    val inspector = ApkInspector(context)

    val invalidFile = File(context.cacheDir, "fake.apk").apply {
      writeText("NOT_A_VALID_APK_PAYLOAD_PADDING_1234567890")
    }
    val inspectInvalid = inspector.inspectLocalApkFile(invalidFile)
    assertTrue(inspectInvalid.isFailure)
    invalidFile.delete()

    val payloadFile = File(context.cacheDir, "sample.bin").apply {
      writeBytes("noir-sha-test".toByteArray())
    }
    val digest = inspector.computeSha256(payloadFile)
    assertEquals(64, digest.length)
    payloadFile.delete()

    val safe = inspector.safeResolveInDir(context.filesDir, "../../escape.apk")
    assertTrue(safe.canonicalPath.startsWith(context.filesDir.canonicalPath))

    val baseApp = StoreApplication(
      id = "noir_vault",
      appName = "NØIR VAULT",
      packageName = "com.noir.vault",
      currentVersionCode = 5L,
      signingCertSha256 = "aa".repeat(32)
    )
    val badPkg = InspectedApkMetadata(
      stagedFilePath = "/tmp/test.apk",
      fileName = "test.apk",
      fileSize = 1024L,
      sha256Checksum = "bb".repeat(32),
      packageName = "com.other.app",
      versionName = "1.0.6",
      versionCode = 6L,
      minSdkVersion = 24,
      permissions = emptyList(),
      signingCertSha256 = "aa".repeat(32),
      appLabel = "Other"
    )
    assertNotNull(inspector.validateReleaseCompatibility(baseApp, badPkg))

    val validUpdate = badPkg.copy(packageName = "com.noir.vault")
    assertNull(inspector.validateReleaseCompatibility(baseApp, validUpdate))
  }

  @Test
  fun `home screen renders NOIR branding and initial collection`() {
    val resolved = InitialNoirCatalog.entries.map {
      ResolvedAppState(
        app = it,
        installedInfo = InstalledPackageInfo(it.packageName, installed = false),
        status = InstalledStatus.UNPUBLISHED
      )
    }

    composeRule.setContent {
      NoirAppStoreTheme(themeMode = ThemeMode.DARK) {
        HomeScreen(
          appsState = UiState.Success(resolved),
          downloads = emptyList(),
          unreadNotificationCount = 1,
          platformSettings = null,
          isSignedIn = false,
          listState = rememberLazyListState(),
          bottomContentPadding = 24.dp,
          onOpenSearch = {},
          onOpenNotifications = {},
          onOpenProfile = {},
          onOpenExploreCategory = {},
          onOpenExploreAll = {},
          onAppClick = {},
          onAppPrimaryAction = {}
        )
      }
    }

    composeRule.onNodeWithText("NØIR APP STORE").assertIsDisplayed()
    composeRule.onNodeWithText("YOUR APPS. ONE ECOSYSTEM.").assertIsDisplayed()
    composeRule.onNodeWithTag("home_search_button").assertIsDisplayed()
    composeRule.onAllNodes(hasScrollAction())[0].performScrollToNode(hasText("NØIR Collection"))
    composeRule.onNodeWithText("NØIR Collection").assertIsDisplayed()
  }

  @Test
  fun `explore screen searches live catalog records and shows empty state`() {
    val resolved = InitialNoirCatalog.entries.map {
      ResolvedAppState(
        app = it,
        installedInfo = InstalledPackageInfo(it.packageName, installed = false),
        status = InstalledStatus.UNPUBLISHED
      )
    }

    composeRule.setContent {
      NoirAppStoreTheme(themeMode = ThemeMode.DARK) {
        ExploreScreen(
          appsState = UiState.Success(resolved),
          downloads = emptyList(),
          initialCategoryFilter = null,
          listState = rememberLazyListState(),
          bottomContentPadding = 24.dp,
          onAppClick = {},
          onAppPrimaryAction = {}
        )
      }
    }

    composeRule.onNodeWithTag("explore_search_input").performTextInput("VAULT")
    composeRule.onNodeWithText("NØIR VAULT").assertIsDisplayed()

    composeRule.onNodeWithTag("explore_search_input").performTextReplacement("NONEXISTENT_XYZ")
    composeRule.onAllNodes(hasScrollAction())[0].performScrollToNode(hasText("No Matching Applications"))
    composeRule.onNodeWithText("No Matching Applications").assertIsDisplayed()
  }
}
