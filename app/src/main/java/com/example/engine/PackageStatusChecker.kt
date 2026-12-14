package com.example.engine

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import com.example.data.model.InstalledPackageInfo
import com.example.data.model.InstalledStatus
import com.example.data.model.StoreApplication
import java.security.MessageDigest

class PackageStatusChecker(private val context: Context) {

    private val pm: PackageManager = context.packageManager

    fun inspectInstalledPackage(packageName: String): InstalledPackageInfo {
        if (packageName.isBlank()) {
            return InstalledPackageInfo(packageName = packageName, installed = false)
        }
        return try {
            val info = getPackageInfoCompat(packageName)
            val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                info.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                info.versionCode.toLong()
            }
            val certSha256 = extractSigningCertSha256(info)
            InstalledPackageInfo(
                packageName = packageName,
                installed = true,
                versionName = info.versionName,
                versionCode = versionCode,
                signingCertSha256 = certSha256
            )
        } catch (_: PackageManager.NameNotFoundException) {
            InstalledPackageInfo(packageName = packageName, installed = false)
        } catch (_: Exception) {
            InstalledPackageInfo(packageName = packageName, installed = false)
        }
    }

    fun resolveAppStatus(app: StoreApplication, installed: InstalledPackageInfo): InstalledStatus {
        if (!app.isPublishedAndDownloadable) {
            return InstalledStatus.UNPUBLISHED
        }
        if (Build.VERSION.SDK_INT < app.minSdkVersion) {
            return InstalledStatus.INCOMPATIBLE
        }
        if (!installed.installed) {
            return InstalledStatus.NOT_INSTALLED
        }
        val expectedCert = app.signingCertSha256?.trim().orEmpty()
        val actualCert = installed.signingCertSha256?.trim().orEmpty()
        if (expectedCert.isNotBlank() && actualCert.isNotBlank() &&
            !expectedCert.equals(actualCert, ignoreCase = true)
        ) {
            return InstalledStatus.SIGNATURE_MISMATCH
        }
        return if (app.currentVersionCode > installed.versionCode) {
            InstalledStatus.UPDATE_AVAILABLE
        } else {
            InstalledStatus.UP_TO_DATE
        }
    }

    fun launchInstalledApp(packageName: String): Boolean {
        return try {
            val intent = pm.getLaunchIntentForPackage(packageName) ?: return false
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    @Suppress("DEPRECATION")
    private fun getPackageInfoCompat(packageName: String): PackageInfo {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            pm.getPackageInfo(
                packageName,
                PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong())
            )
        } else {
            pm.getPackageInfo(packageName, PackageManager.GET_SIGNATURES)
        }
    }

    @Suppress("DEPRECATION")
    private fun extractSigningCertSha256(info: PackageInfo): String? {
        val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = info.signingInfo ?: return null
            if (signingInfo.hasMultipleSigners()) signingInfo.apkContentsSigners
            else signingInfo.signingCertificateHistory
        } else {
            info.signatures
        } ?: return null

        val firstSig = signatures.firstOrNull() ?: return null
        val digest = MessageDigest.getInstance("SHA-256").digest(firstSig.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }
}
