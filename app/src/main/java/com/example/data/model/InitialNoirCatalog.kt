package com.example.data.model

/**
 * Official initial NØIR Technology Company catalog entries.
 * These entries remain marked UNPUBLISHED / unavailable until an authorized
 * administrator uploads and publishes a verified APK release.
 */
object InitialNoirCatalog {

    val entries: List<StoreApplication> = listOf(
        StoreApplication(
            id = "noir_music",
            appName = "NØIR MUSIC",
            packageName = "com.noir.music",
            developerName = "NØIR Technology Company",
            iconKey = "noir_music",
            shortDescription = "Lossless acoustic architecture with offline spatial mastering.",
            fullDescription = "NØIR MUSIC delivers bit-perfect FLAC and Hi-Res playback inside a minimal obsidian acoustic stage. Built for zero-latency local libraries, custom parametric EQ, and private offline listening without telemetry.",
            category = AppCategory.MUSIC_AUDIO.label,
            features = listOf(
                "24-bit/192kHz lossless playback engine",
                "10-band studio parametric equalizer",
                "Gapless local & encrypted vault playback",
                "Zero behavioral audio tracking"
            ),
            currentVersionName = "Pending Release",
            currentVersionCode = 0L,
            apkFileSize = 0L,
            minSdkVersion = 26,
            supportedAbis = listOf("arm64-v8a"),
            releaseNotes = "Catalog reserved. Awaiting verified signed APK upload from NØIR Audio Engineering.",
            permissions = listOf("INTERNET", "FOREGROUND_SERVICE_MEDIA_PLAYBACK"),
            publicationStatus = PublicationStatus.UNPUBLISHED.name,
            visibility = "public",
            featured = true,
            downloadCount = 0L
        ),
        StoreApplication(
            id = "noir_nexus",
            appName = "NØIR NEXUS",
            packageName = "com.noir.nexus",
            developerName = "NØIR Technology Company",
            iconKey = "noir_nexus",
            shortDescription = "Unified ecosystem hub, cross-device clipboard, and hardware bridge.",
            fullDescription = "NØIR NEXUS connects your Android phone, tablet, and desktop workstation over encrypted peer-to-peer tunnels. Share files, synchronize workspace focus states, and inspect connected NØIR hardware from one surface.",
            category = AppCategory.PRODUCTIVITY.label,
            features = listOf(
                "End-to-end encrypted device handoff",
                "Instant LAN & relay file transfer",
                "Adaptive multi-device focus modes",
                "NØIR Connect protocol readiness"
            ),
            currentVersionName = "Pending Release",
            currentVersionCode = 0L,
            apkFileSize = 0L,
            minSdkVersion = 26,
            supportedAbis = listOf("arm64-v8a", "armeabi-v7a"),
            releaseNotes = "Catalog reserved. Awaiting verified signed APK upload.",
            permissions = listOf("INTERNET", "ACCESS_NETWORK_STATE"),
            publicationStatus = PublicationStatus.UNPUBLISHED.name,
            visibility = "public",
            featured = true,
            downloadCount = 0L
        ),
        StoreApplication(
            id = "noir_atlas",
            appName = "NØIR ATLAS",
            packageName = "com.noir.atlas",
            developerName = "NØIR Technology Company",
            iconKey = "noir_atlas",
            shortDescription = "Offline-first vector cartography and private route intelligence.",
            fullDescription = "NØIR ATLAS pairs precision dark vector terrain rendering with offline regional map packs. Plan routes, bookmark coordinates locally, and navigate without uploading location history.",
            category = AppCategory.TOOLS_UTILITIES.label,
            features = listOf(
                "Offline vector map rendering",
                "Zero location history logging",
                "Night-contrast OLED terrain themes",
                "GPX & Waypoint import/export"
            ),
            currentVersionName = "Pending Release",
            currentVersionCode = 0L,
            apkFileSize = 0L,
            minSdkVersion = 26,
            supportedAbis = listOf("arm64-v8a"),
            releaseNotes = "Catalog reserved. Awaiting verified signed APK upload.",
            permissions = listOf("ACCESS_COARSE_LOCATION", "INTERNET"),
            publicationStatus = PublicationStatus.UNPUBLISHED.name,
            visibility = "public",
            featured = false,
            downloadCount = 0L
        ),
        StoreApplication(
            id = "noir_vault",
            appName = "NØIR VAULT",
            packageName = "com.noir.vault",
            developerName = "NØIR Technology Company",
            iconKey = "noir_vault",
            shortDescription = "Zero-knowledge credential manager, passkeys, and hardware TOTP.",
            fullDescription = "NØIR VAULT secures secrets, recovery phrases, and FIDO2 passkeys inside hardware-backed Android Keystore enclaves with Argon2id key derivation and zero cloud plaintext exposure.",
            category = AppCategory.SECURITY_PRIVACY.label,
            features = listOf(
                "Hardware-backed Keystore encryption",
                "Passkey & TOTP 2FA authenticator",
                "Encrypted offline vault snapshots",
                "Biometric lock & clipboard auto-clear"
            ),
            currentVersionName = "Pending Release",
            currentVersionCode = 0L,
            apkFileSize = 0L,
            minSdkVersion = 28,
            supportedAbis = listOf("arm64-v8a"),
            releaseNotes = "Catalog reserved. Awaiting verified signed APK upload.",
            permissions = listOf("USE_BIOMETRIC"),
            publicationStatus = PublicationStatus.UNPUBLISHED.name,
            visibility = "public",
            featured = true,
            downloadCount = 0L
        ),
        StoreApplication(
            id = "noir_design_studio",
            appName = "NØIR DESIGN STUDIO",
            packageName = "com.noir.designstudio",
            developerName = "NØIR Technology Company",
            iconKey = "noir_design_studio",
            shortDescription = "Vector geometry, token palettes, and adaptive UI prototyping.",
            fullDescription = "NØIR DESIGN STUDIO brings precision vector grids, Material & NØIR design token inspection, and high-DPI asset export directly to tablets and mobile workstations.",
            category = AppCategory.DESIGN_CREATIVITY.label,
            features = listOf(
                "Non-destructive vector boolean layers",
                "Live color contrast & WCAG auditing",
                "SVG, PNG & Compose token export",
                "Stylus pressure & tilt support"
            ),
            currentVersionName = "Pending Release",
            currentVersionCode = 0L,
            apkFileSize = 0L,
            minSdkVersion = 26,
            supportedAbis = listOf("arm64-v8a"),
            releaseNotes = "Catalog reserved. Awaiting verified signed APK upload.",
            permissions = listOf("INTERNET"),
            publicationStatus = PublicationStatus.UNPUBLISHED.name,
            visibility = "public",
            featured = false,
            downloadCount = 0L
        ),
        StoreApplication(
            id = "noir_app_studio",
            appName = "NØIR APP STUDIO",
            packageName = "com.noir.appstudio",
            developerName = "NØIR Technology Company",
            iconKey = "noir_app_studio",
            shortDescription = "Developer toolkit for APK inspection, signing audit, and release prep.",
            fullDescription = "NØIR APP STUDIO equips NØIR engineers with on-device APK manifest inspection, SHA-256 verification, permission diffing, and release bundle validation prior to store publication.",
            category = AppCategory.OTHER_NOIR.label,
            features = listOf(
                "APK manifest & ABI compatibility audit",
                "Signing certificate fingerprint verifier",
                "Release diff & permission inspector",
                "Direct NØIR App Store publisher bridge"
            ),
            currentVersionName = "Pending Release",
            currentVersionCode = 0L,
            apkFileSize = 0L,
            minSdkVersion = 26,
            supportedAbis = listOf("arm64-v8a"),
            releaseNotes = "Catalog reserved. Awaiting verified signed APK upload.",
            permissions = listOf("INTERNET"),
            publicationStatus = PublicationStatus.UNPUBLISHED.name,
            visibility = "public",
            featured = false,
            downloadCount = 0L
        )
    )
}
