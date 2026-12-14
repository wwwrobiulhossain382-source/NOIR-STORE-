package com.example.engine

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import com.example.data.model.StoreApplication
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest

data class InspectedApkMetadata(
    val stagedFilePath: String,
    val fileName: String,
    val fileSize: Long,
    val sha256Checksum: String,
    val packageName: String,
    val versionName: String,
    val versionCode: Long,
    val minSdkVersion: Int,
    val permissions: List<String>,
    val signingCertSha256: String,
    val appLabel: String
)

class ApkInspector(private val context: Context) {

    private val stagingDir: File
        get() = File(context.filesDir, "admin_staging").apply { mkdirs() }

    fun inspectPickedApk(uri: Uri): Result<InspectedApkMetadata> {
        return try {
            val resolver = context.contentResolver
            val rawName = "staged_${System.currentTimeMillis()}.apk"
            val destFile = safeResolveInDir(stagingDir, rawName)

            resolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    val buffer = ByteArray(64 * 1024)
                    var total = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        total += read
                        if (total > MAX_APK_BYTES) {
                            destFile.delete()
                            return Result.failure(IllegalArgumentException("APK exceeds maximum allowed size (500 MB)."))
                        }
                        output.write(buffer, 0, read)
                    }
                }
            } ?: return Result.failure(IllegalStateException("Unable to read selected APK file."))

            val inspection = inspectLocalApkFile(destFile)
            if (inspection.isFailure) {
                destFile.delete()
            }
            inspection
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun inspectLocalApkFile(file: File): Result<InspectedApkMetadata> {
        return try {
            if (!file.exists() || file.length() < 32L) {
                return Result.failure(IllegalArgumentException("File is missing or empty."))
            }
            // Verify ZIP / APK magic header (PK\x03\x04)
            FileInputStream(file).use { fis ->
                val header = ByteArray(4)
                if (fis.read(header) != 4 ||
                    header[0] != 0x50.toByte() ||
                    header[1] != 0x4B.toByte() ||
                    header[2] != 0x03.toByte() ||
                    header[3] != 0x04.toByte()
                ) {
                    return Result.failure(IllegalArgumentException("Invalid APK archive header. File is not a valid Android APK."))
                }
            }

            val sha256 = computeSha256(file)
            val pm = context.packageManager
            val pkgInfo = getArchiveInfoCompat(pm, file.absolutePath)
                ?: return Result.failure(IllegalArgumentException("Android PackageManager could not parse APK manifest. File may be corrupted."))

            val appInfo = pkgInfo.applicationInfo
                ?: return Result.failure(IllegalArgumentException("APK lacks a valid <application> manifest entry."))

            val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pkgInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                pkgInfo.versionCode.toLong()
            }
            if (pkgInfo.packageName.isNullOrBlank() || versionCode <= 0L) {
                return Result.failure(IllegalArgumentException("APK has invalid package name or versionCode."))
            }

            val minSdk = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                appInfo.minSdkVersion.coerceAtLeast(16)
            } else {
                24
            }

            val certSha256 = extractArchiveCertSha256(pkgInfo)
                ?: return Result.failure(IllegalArgumentException("APK is unsigned or missing signing certificate metadata."))

            val perms = pkgInfo.requestedPermissions?.toList()?.take(20) ?: emptyList()
            val label = appInfo.loadLabel(pm).toString().takeIf { it.isNotBlank() } ?: pkgInfo.packageName

            Result.success(
                InspectedApkMetadata(
                    stagedFilePath = file.absolutePath,
                    fileName = file.name,
                    fileSize = file.length(),
                    sha256Checksum = sha256,
                    packageName = pkgInfo.packageName,
                    versionName = pkgInfo.versionName?.takeIf { it.isNotBlank() } ?: versionCode.toString(),
                    versionCode = versionCode,
                    minSdkVersion = minSdk,
                    permissions = perms,
                    signingCertSha256 = certSha256,
                    appLabel = label
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun validateReleaseCompatibility(
        app: StoreApplication,
        apk: InspectedApkMetadata
    ): String? {
        if (!apk.packageName.equals(app.packageName, ignoreCase = false)) {
            return "Package name mismatch: APK is '${apk.packageName}', expected '${app.packageName}'."
        }
        if (apk.versionCode <= app.currentVersionCode) {
            return "Version code must increase: APK has versionCode ${apk.versionCode}, current published versionCode is ${app.currentVersionCode}."
        }
        val existingCert = app.signingCertSha256?.trim().orEmpty()
        if (existingCert.isNotBlank() && !existingCert.equals(apk.signingCertSha256, ignoreCase = true)) {
            return "Signing certificate mismatch! Installing this APK over the existing release would fail on Android devices."
        }
        return null
    }

    fun computeSha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { fis ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val read = fis.read(buffer)
                if (read <= 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    fun safeResolveInDir(baseDir: File, childName: String): File {
        val cleanName = childName.replace(Regex("[^a-zA-Z0-9._\\-]"), "_")
        val candidate = File(baseDir, cleanName)
        val baseCanonical = baseDir.canonicalPath + File.separator
        val candidateCanonical = candidate.canonicalPath
        require(candidateCanonical.startsWith(baseCanonical)) {
            "Unsafe file path outside sandbox directory."
        }
        return candidate
    }

    @Suppress("DEPRECATION")
    private fun getArchiveInfoCompat(pm: PackageManager, path: String): PackageInfo? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageArchiveInfo(
                path,
                PackageManager.PackageInfoFlags.of(
                    (PackageManager.GET_SIGNING_CERTIFICATES or PackageManager.GET_PERMISSIONS).toLong()
                )
            )
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            pm.getPackageArchiveInfo(
                path,
                PackageManager.GET_SIGNING_CERTIFICATES or PackageManager.GET_PERMISSIONS
            )
        } else {
            pm.getPackageArchiveInfo(
                path,
                PackageManager.GET_SIGNATURES or PackageManager.GET_PERMISSIONS
            )
        }
    }

    @Suppress("DEPRECATION")
    private fun extractArchiveCertSha256(info: PackageInfo): String? {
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

    companion object {
        private const val MAX_APK_BYTES = 500L * 1024L * 1024L
    }
}
