package com.example

import com.example.data.model.InitialNoirCatalog
import com.example.data.model.InstalledPackageInfo
import com.example.data.model.InstalledStatus
import com.example.data.model.PublicationStatus
import com.example.data.model.StoreApplication
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun initialCatalogEntriesAreStrictlyUnpublished() {
    val entries = InitialNoirCatalog.entries
    assertEquals(6, entries.size)
    val expectedNames = listOf(
      "NØIR MUSIC",
      "NØIR NEXUS",
      "NØIR ATLAS",
      "NØIR VAULT",
      "NØIR DESIGN STUDIO",
      "NØIR APP STUDIO"
    )
    assertEquals(expectedNames, entries.map { it.appName })
    entries.forEach { entry ->
      assertEquals(PublicationStatus.UNPUBLISHED.name, entry.publicationStatus)
      assertFalse("${entry.appName} must not be downloadable before a real APK release", entry.isPublishedAndDownloadable)
      assertEquals(0L, entry.currentVersionCode)
      assertEquals(0L, entry.apkFileSize)
    }
  }

  @Test
  fun publishedAppRequiresUrlSizeAndChecksumToBeDownloadable() {
    val incomplete = StoreApplication(
      id = "test_app",
      appName = "Test App",
      packageName = "com.noir.test",
      publicationStatus = PublicationStatus.PUBLISHED.name,
      apkDownloadUrl = "https://cdn.noir.tech/app.apk",
      apkFileSize = 0L,
      sha256Checksum = "abc"
    )
    assertFalse(incomplete.isPublishedAndDownloadable)

    val complete = incomplete.copy(apkFileSize = 1024L, sha256Checksum = "a".repeat(64))
    assertTrue(complete.isPublishedAndDownloadable)
  }

  @Test
  fun installedPackageDefaultsToNotInstalled() {
    val info = InstalledPackageInfo(packageName = "com.noir.music", installed = false)
    assertFalse(info.installed)
    assertEquals(0L, info.versionCode)
    assertEquals(InstalledStatus.NOT_INSTALLED.name, "NOT_INSTALLED")
  }
}
