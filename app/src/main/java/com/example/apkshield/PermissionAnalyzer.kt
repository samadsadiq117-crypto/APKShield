package com.example.apkshield

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.PermissionInfo
import android.content.pm.Signature
import android.graphics.Bitmap
import android.os.Build
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.drawable.toBitmap
import java.io.ByteArrayInputStream
import java.io.File
import java.security.MessageDigest
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.util.zip.ZipFile

enum class PermLevel {
    NORMAL,
    DANGEROUS,
    HIGH_RISK,
    CONTEXTUALLY_UNNECESSARY
}

enum class AppCategory(val label: BilingualText) {
    UTILITY(BilingualText("Utility / Calculator / Notes", "ಉಪಯುಕ್ತತೆ / ಕ್ಯಾಲ್ಕುಲೇಟರ್ / ನೋಟ್ಸ್")),
    MEDIA_CAMERA(BilingualText("Camera / Photo / Music", "ಕ್ಯಾಮೆರಾ / ಫೋಟೋ / ಸಂಗೀತ")),
    LOCATION_TRAVEL(BilingualText("Weather / Maps / Fitness", "ಹವಾಮಾನ / ನಕ್ಷೆ / ಫಿಟ್‌ನೆಸ್")),
    COMMUNICATION(BilingualText("Messaging / Calls / Social", "ಸಂದೇಶ / ಕರೆ / ಸಂಪರ್ಕ")),
    FINANCE(BilingualText("Banking / UPI / Finance", "ಬ್ಯಾಂಕಿಂಗ್ / ಯುಪಿಐ / ಹಣಕಾಸು")),
    GENERAL(BilingualText("General App", "ಸಾಮಾನ್ಯ ಆ್ಯಪ್"))
}

enum class RiskTier { LOW, MODERATE, HIGH, CRITICAL }

enum class RecommendationPriority { ACTION_REQUIRED, BE_CAREFUL, ALL_GOOD }

data class OsPermissionMeta(
    val label: String? = null,
    val description: String? = null,
    val isDangerous: Boolean = false,
    val protectionLevel: BilingualText? = null
)

data class PermissionFinding(
    val fullName: String,
    val shortName: String,
    val level: PermLevel,
    val baseLevel: PermLevel = level,
    val riskPoints: Int = 0,
    val title: BilingualText?,
    val category: BilingualText?,
    val simpleMeaning: BilingualText?,
    val possibleDamage: BilingualText?,
    val unnecessaryReason: BilingualText? = null,
    val osDescription: String? = null,
    val protectionLevel: BilingualText? = null
)

data class SecurityWarning(
    val title: BilingualText,
    val whatItMeans: BilingualText,
    val possibleDamage: BilingualText,
    val isSevere: Boolean,
)

data class RiskScoreBreakdown(
    val permissionRiskPoints: Int,
    val dexRiskPoints: Int,
    val securityAndComboPoints: Int,
    val totalScore: Int,
    val triggeredCombos: List<BilingualText>,
)

data class DiagnosisRecommendation(
    val priority: RecommendationPriority,
    val title: BilingualText,
    val detail: BilingualText,
)

data class DiagnosisReport(
    val riskScore: Int,
    val riskTier: RiskTier,
    val breakdown: RiskScoreBreakdown,
    val summaryText: BilingualText,
    val recommendations: List<DiagnosisRecommendation>,
)

data class ApkSummary(
    val appName: String?,
    val packageName: String,
    val appCategory: AppCategory,
    val versionName: String?,
    val versionCode: Long,
    val minSdk: Int,
    val targetSdk: Int,
    val appIcon: Bitmap?,
    val riskScore: Int,
    val riskTier: RiskTier,
    val diagnosis: DiagnosisReport,
    val warnings: List<SecurityWarning>,
    val dexAnalysis: DexAnalysisResult,
    val manifestSignals: List<String>,
    val totalActivities: Int,
    val totalServices: Int,
    val totalReceivers: Int,
    val totalProviders: Int,
    val exportedComponentsCount: Int,
    val permissions: List<PermissionFinding>,
    val isDebuggable: Boolean = false,
    val usesCleartextTraffic: Boolean = false,
    val allowBackup: Boolean = false,
    val signedWithDebugKey: Boolean = false,
    val sha256: String = ""
)

data class AnalyzedSignalsResult(
    val riskScore: Int,
    val riskTier: RiskTier,
    val diagnosis: DiagnosisReport,
    val warnings: List<SecurityWarning>,
    val dexAnalysis: DexAnalysisResult,
    val permissions: List<PermissionFinding>,
)

object PermissionAnalyzer {

    private const val PREFIX = "android.permission."
    private const val MAX_MANIFEST_BYTES = 4 * 1024 * 1024

    private val CRITICAL_DANGEROUS_PERMS = setOf(
        "READ_SMS",
        "RECEIVE_SMS",
        "SEND_SMS",
        "RECEIVE_MMS",
        "READ_CALL_LOG",
        "WRITE_CALL_LOG",
        "PROCESS_OUTGOING_CALLS",
        "ACCESS_BACKGROUND_LOCATION",
        "CALL_PHONE",
        "ANSWER_PHONE_CALLS"
    )

    private val MANIFEST_SIGNAL_PATTERNS = listOf(
        "android.provider.Telephony.SMS_RECEIVED",
        "android.intent.action.BOOT_COMPLETED",
        "android.intent.action.NEW_OUTGOING_CALL",
        "android.app.action.DEVICE_ADMIN_ENABLED",
        "android.accessibilityservice.AccessibilityService"
    )

    fun inferAppCategory(appName: String?, packageName: String?): AppCategory {
        val text = "${appName.orEmpty()} ${packageName.orEmpty()}".lowercase()
        return when {
            containsAny(
                text,
                "qr", "barcode", "camera", "photo", "gallery", "music",
                "audio", "player", "mp3", "video", "editor", "sound"
            ) -> AppCategory.MEDIA_CAMERA

            containsAny(
                text,
                "calc", "flashlight", "torch", "notepad", "notes", "note",
                "clock", "alarm", "timer", "stopwatch", "converter", "pdf",
                "reader", "calendar", "compass", "ruler", "locker", "cleaner"
            ) -> AppCategory.UTILITY

            containsAny(
                text,
                "weather", "forecast", "map", "gps", "nav", "travel",
                "fitness", "step", "pedometer", "tracker", "delivery", "ride"
            ) -> AppCategory.LOCATION_TRAVEL

            containsAny(
                text,
                "bank", "upi", "wallet", "pay", "finance", "loan", "emi", "cash"
            ) -> AppCategory.FINANCE

            containsAny(
                text,
                "sms", "message", "msg", "chat", "dialer", "phone", "call",
                "contacts", "mail", "email", "messenger"
            ) -> AppCategory.COMMUNICATION

            else -> AppCategory.GENERAL
        }
    }

    @Suppress("DEPRECATION")
    fun analyze(context: Context, apkPath: String): ApkSummary? {
        val pm = context.packageManager
        val signingFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            PackageManager.GET_SIGNATURES
        }

        val flags = PackageManager.GET_PERMISSIONS or
            PackageManager.GET_ACTIVITIES or
            PackageManager.GET_SERVICES or
            PackageManager.GET_RECEIVERS or
            PackageManager.GET_PROVIDERS or
            signingFlag

        val info: PackageInfo = pm.getPackageArchiveInfo(apkPath, flags) ?: return null

        val appInfo = info.applicationInfo
        appInfo?.sourceDir = apkPath
        appInfo?.publicSourceDir = apkPath

        val appName = appInfo?.let {
            runCatching { pm.getApplicationLabel(it).toString() }.getOrNull()
        } ?: info.packageName

        val iconBitmap = try {
            appInfo?.takeIf { it.icon != 0 }?.let {
                val drawable = runCatching {
                    val apkRes = pm.getResourcesForApplication(it)
                    ResourcesCompat.getDrawable(apkRes, it.icon, null)
                }.getOrNull() ?: pm.getApplicationIcon(it)
                drawable.toBitmap(width = 128, height = 128)
            }
        } catch (_: Exception) {
            null
        }

        val versionCode: Long = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            info.longVersionCode
        } else {
            info.versionCode.toLong()
        }

        val minSdk = appInfo?.minSdkVersion ?: 0
        val targetSdk = appInfo?.targetSdkVersion ?: 0

        val isDebuggable = appInfo != null && (appInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        val usesCleartext = appInfo != null && (appInfo.flags and ApplicationInfo.FLAG_USES_CLEARTEXT_TRAFFIC) != 0
        val allowBackup = appInfo != null && (appInfo.flags and ApplicationInfo.FLAG_ALLOW_BACKUP) != 0
        val signedWithDebugKey = isSignedWithDebugKey(info)

        val activities = info.activities ?: emptyArray()
        val services = info.services ?: emptyArray()
        val receivers = info.receivers ?: emptyArray()
        val providers = info.providers ?: emptyArray()

        var exportedCount = 0
        activities.forEach { if (it.exported) exportedCount++ }
        services.forEach { if (it.exported) exportedCount++ }
        receivers.forEach { if (it.exported) exportedCount++ }
        providers.forEach { if (it.exported) exportedCount++ }

        val requested = info.requestedPermissions?.toList() ?: emptyList()
        val osMetaByPerm = buildOsPermissionMeta(pm, requested)
        val appCategory = inferAppCategory(appName, info.packageName)
        val manifestSignals = extractManifestIntentSignals(apkPath)
        val dexAnalysis = DexBytecodeAnalyzer.analyzeApk(apkPath)
        val sha256 = computeSha256(apkPath)

        val signals = analyzeSignals(
            requestedPermissions = requested,
            appCategory = appCategory,
            isDebuggable = isDebuggable,
            usesCleartextTraffic = usesCleartext,
            allowBackup = allowBackup,
            signedWithDebugKey = signedWithDebugKey,
            targetSdk = targetSdk,
            exportedComponentsCount = exportedCount,
            manifestSignals = manifestSignals,
            dexAnalysis = dexAnalysis,
            osPermissionMeta = osMetaByPerm
        )

        return ApkSummary(
            appName = appName,
            packageName = info.packageName,
            appCategory = appCategory,
            versionName = info.versionName,
            versionCode = versionCode,
            minSdk = minSdk,
            targetSdk = targetSdk,
            appIcon = iconBitmap,
            riskScore = signals.riskScore,
            riskTier = signals.riskTier,
            diagnosis = signals.diagnosis,
            warnings = signals.warnings,
            dexAnalysis = signals.dexAnalysis,
            manifestSignals = manifestSignals,
            totalActivities = activities.size,
            totalServices = services.size,
            totalReceivers = receivers.size,
            totalProviders = providers.size,
            exportedComponentsCount = exportedCount,
            permissions = signals.permissions,
            isDebuggable = isDebuggable,
            usesCleartextTraffic = usesCleartext,
            allowBackup = allowBackup,
            signedWithDebugKey = signedWithDebugKey,
            sha256 = sha256
        )
    }

    fun reclassifyAppCategory(summary: ApkSummary, newCategory: AppCategory): ApkSummary {
        val osMeta = summary.permissions.associate { perm ->
            perm.fullName to OsPermissionMeta(
                label = perm.title?.en,
                description = perm.osDescription,
                isDangerous = perm.baseLevel == PermLevel.DANGEROUS || perm.baseLevel == PermLevel.HIGH_RISK,
                protectionLevel = perm.protectionLevel
            )
        }
        val signals = analyzeSignals(
            requestedPermissions = summary.permissions.map { it.fullName },
            appCategory = newCategory,
            isDebuggable = summary.isDebuggable,
            usesCleartextTraffic = summary.usesCleartextTraffic,
            allowBackup = summary.allowBackup,
            signedWithDebugKey = summary.signedWithDebugKey,
            targetSdk = summary.targetSdk,
            exportedComponentsCount = summary.exportedComponentsCount,
            manifestSignals = summary.manifestSignals,
            dexAnalysis = summary.dexAnalysis,
            osPermissionMeta = osMeta
        )
        return summary.copy(
            appCategory = newCategory,
            riskScore = signals.riskScore,
            riskTier = signals.riskTier,
            diagnosis = signals.diagnosis,
            warnings = signals.warnings,
            permissions = signals.permissions
        )
    }

    fun analyzeSignals(
        requestedPermissions: List<String>,
        appCategory: AppCategory = AppCategory.GENERAL,
        isDebuggable: Boolean = false,
        usesCleartextTraffic: Boolean = false,
        allowBackup: Boolean = false,
        signedWithDebugKey: Boolean = false,
        targetSdk: Int = 34,
        exportedComponentsCount: Int = 0,
        manifestSignals: List<String> = emptyList(),
        dexAnalysis: DexAnalysisResult = DexAnalysisResult(0, 0, 0, 0, 0f, emptyList()),
        osPermissionMeta: Map<String, OsPermissionMeta> = emptyMap()
    ): AnalyzedSignalsResult {
        val warnings = mutableListOf<SecurityWarning>()

        if (isDebuggable) {
            warnings.add(
                SecurityWarning(
                    title = BilingualText(
                        "App Built in Debug Mode",
                        "ಆ್ಯಪ್ ಡೀಬಗ್ (Debug) ಮೋಡ್‌ನಲ್ಲಿ ತಯಾರಾಗಿದೆ"
                    ),
                    whatItMeans = BilingualText(
                        "Developers left testing/debugging mode turned on inside this APK's code.",
                        "ಆ್ಯಪ್ ಬಿಡುಗಡೆ ಮಾಡುವ ಮುನ್ನ ಡೆವಲಪರ್‌ಗಳು ಟೆಸ್ಟಿಂಗ್ (Debug) ಮೋಡ್ ಆಫ್ ಮಾಡಿಲ್ಲ."
                    ),
                    possibleDamage = BilingualText(
                        "Attackers can inspect app memory, bypass login locks, and steal passwords or private data.",
                        "ಹ್ಯಾಕರ್‌ಗಳು ಆ್ಯಪ್ ಮೆಮೊರಿ ಪರಿಶೀಲಿಸಿ, ಲಾಗಿನ್ ಲಾಕ್ ತಪ್ಪಿಸಿ, ನಿಮ್ಮ ಪಾಸ್‌ವರ್ಡ್ ಮತ್ತು ಖಾಸಗಿ ಮಾಹಿತಿ ಕದಿಯಬಹುದು."
                    ),
                    isSevere = true
                )
            )
        }

        if (usesCleartextTraffic) {
            warnings.add(
                SecurityWarning(
                    title = BilingualText(
                        "Unencrypted Internet Traffic (HTTP)",
                        "ಅಸುರಕ್ಷಿತ ಇಂಟರ್ನೆಟ್ ಸಂಪರ್ಕ (HTTP)"
                    ),
                    whatItMeans = BilingualText(
                        "The app allows sending data over plain HTTP instead of secure encrypted HTTPS.",
                        "ಈ ಆ್ಯಪ್ ಸುರಕ್ಷಿತ HTTPS ಬದಲು ಗೂಢಲಿಪೀಕರಣವಿಲ್ಲದ HTTP ಮೂಲಕ ಮಾಹಿತಿ ಕಳುಹಿಸಲು ಅನುಮತಿಸುತ್ತದೆ."
                    ),
                    possibleDamage = BilingualText(
                        "Anyone on the same Wi-Fi (cafes, colleges, public networks) can spy on your logins and messages.",
                        "ಅದೇ ವೈ-ಫೈ ಬಳಸುವ ಯಾರಾದರೂ ನಿಮ್ಮ ಲಾಗಿನ್ ವಿವರ, ಸಂದೇಶ ಮತ್ತು ಪಾವತಿ ಮಾಹಿತಿಯನ್ನು ಕದಿಯಬಹುದು."
                    ),
                    isSevere = true
                )
            )
        }

        if (allowBackup) {
            warnings.add(
                SecurityWarning(
                    title = BilingualText(
                        "Unprotected Data Backup Allowed",
                        "ಅಸುರಕ್ಷಿತ ಡೇಟಾ ಬ್ಯಾಕಪ್ ಅನುಮತಿ"
                    ),
                    whatItMeans = BilingualText(
                        "App settings allow copying its private data using a USB cable and computer.",
                        "ಯುಎಸ್‌ಬಿ ಕೇಬಲ್ ಮತ್ತು ಕಂಪ್ಯೂಟರ್ ಮೂಲಕ ಈ ಆ್ಯಪ್‌ನ ಒಳಗಿನ ಡೇಟಾವನ್ನು ಕಾಪಿ ಮಾಡಲು ಅವಕಾಶವಿದೆ."
                    ),
                    possibleDamage = BilingualText(
                        "If someone gets physical access to your unlocked phone, saved login tokens and private files can be extracted.",
                        "ಬೇರೆಯವರ ಕೈಗೆ ನಿಮ್ಮ ಫೋನ್ ಸಿಕ್ಕರೆ ಆ್ಯಪ್ ಒಳಗಿನ ಖಾಸಗಿ ಫೈಲ್ ಮತ್ತು ಲಾಗಿನ್ ಮಾಹಿತಿ ಹೊರಗೆ ಹೋಗಬಹುದು."
                    ),
                    isSevere = false
                )
            )
        }

        if (signedWithDebugKey) {
            warnings.add(
                SecurityWarning(
                    title = BilingualText(
                        "Signed With a Test/Debug Key",
                        "ಟೆಸ್ಟ್ ಅಥವಾ ನಕಲಿ ಕೀ ಮೂಲಕ ಸಹಿ ಮಾಡಲಾಗಿದೆ"
                    ),
                    whatItMeans = BilingualText(
                        "This APK is signed with a generic Android test key instead of a real developer's official key.",
                        "ಈ ಆ್ಯಪ್ ಅಧಿಕೃತ ಡೆವಲಪರ್ ಕೀ ಬದಲು ಸಾಮಾನ್ಯ ಟೆಸ್ಟಿಂಗ್ ಕೀ ಬಳಸಿ ಸಹಿ ಮಾಡಲ್ಪಟ್ಟಿದೆ."
                    ),
                    possibleDamage = BilingualText(
                        "Strong sign of a modified, pirated, or tampered APK that may contain hidden malware code.",
                        "ಇದು ತಿದ್ದಲಾದ ಅಥವಾ ನಕಲಿ ಆ್ಯಪ್ ಆಗಿರುವ ಸಾಧ್ಯತೆ ಹೆಚ್ಚು; ಇದರಲ್ಲಿ ಗುಪ್ತ ವೈರಸ್ ಕೋಡ್ ಇರಬಹುದು."
                    ),
                    isSevere = true
                )
            )
        }

        if (targetSdk in 1 until 31) {
            warnings.add(
                SecurityWarning(
                    title = BilingualText(
                        "Built for Outdated Android Rules (API $targetSdk)",
                        "ಹಳೆಯ ಆಂಡ್ರಾಯ್ಡ್ ನಿಯಮಗಳಿಗಾಗಿ ತಯಾರಾಗಿದೆ (API $targetSdk)"
                    ),
                    whatItMeans = BilingualText(
                        "The app targets an older Android version, skipping modern security and privacy protections.",
                        "ಈ ಆ್ಯಪ್ ಹಳೆಯ ಆಂಡ್ರಾಯ್ಡ್ ಆವೃತ್ತಿಯನ್ನು ಗುರಿಯಾಗಿಸಿದ್ದು, ಆಧುನಿಕ ಸುರಕ್ಷತಾ ನಿಯಮಗಳನ್ನು ಪಾಲಿಸುವುದಿಲ್ಲ."
                    ),
                    possibleDamage = BilingualText(
                        "Can bypass newer Android limits on storage access, background tracking, and silent pop-ups.",
                        "ನಿಮ್ಮ ಫೈಲ್‌ಗಳು ಮತ್ತು ಹಿನ್ನೆಲೆ ಚಟುವಟಿಕೆಯನ್ನು ರಕ್ಷಿಸುವ ಹೊಸ ಆಂಡ್ರಾಯ್ಡ್ ಸುರಕ್ಷತಾ ಗೋಡೆಗಳನ್ನು ಇದು ತಪ್ಪಿಸಬಹುದು."
                    ),
                    isSevere = true
                )
            )
        }

        if (exportedComponentsCount > 5) {
            warnings.add(
                SecurityWarning(
                    title = BilingualText(
                        "$exportedComponentsCount Open App Entry Points",
                        "ಆ್ಯಪ್‌ನಲ್ಲಿ $exportedComponentsCount ತೆರೆದ ಪ್ರವೇಶ ದ್ವಾರಗಳಿವೆ"
                    ),
                    whatItMeans = BilingualText(
                        "Several screens and background tasks inside this app are left open for other apps to trigger.",
                        "ಈ ಆ್ಯಪ್‌ನ ಹಲವು ಪರದೆಗಳು ಮತ್ತು ಹಿನ್ನೆಲೆ ಸೇವೆಗಳು ಇತರ ಆ್ಯಪ್‌ಗಳಿಗೆ ತೆರೆದಿವೆ."
                    ),
                    possibleDamage = BilingualText(
                        "Another malicious app on your phone could exploit these open doors to steal data or run hidden actions.",
                        "ಫೋನ್‌ನಲ್ಲಿರುವ ಇತರ ಕೆಟ್ಟ ಆ್ಯಪ್‌ಗಳು ಈ ತೆರೆದ ದ್ವಾರಗಳನ್ನು ಬಳಸಿ ಮಾಹಿತಿ ಕದಿಯಬಹುದು ಅಥವಾ ತೊಂದರೆ ಕೊಡಬಹುದು."
                    ),
                    isSevere = false
                )
            )
        }

        if ("android.provider.Telephony.SMS_RECEIVED" in manifestSignals &&
            appCategory != AppCategory.COMMUNICATION
        ) {
            warnings.add(
                SecurityWarning(
                    title = BilingualText(
                        "Hidden Incoming SMS Listener in Manifest",
                        "ಮ್ಯಾನಿಫೆಸ್ಟ್‌ನಲ್ಲಿ ರಹಸ್ಯ ಎಸ್‌ಎಂಎಸ್ ರಿಸೀವರ್ ಇದೆ"
                    ),
                    whatItMeans = BilingualText(
                        "AndroidManifest.xml registers a background receiver for incoming SMS messages.",
                        "AndroidManifest.xml ಒಳಗೆ ಒಳಬರುವ ಎಸ್‌ಎಂಎಸ್ ಸಂದೇಶಗಳನ್ನು ಹಿನ್ನೆಲೆಯಲ್ಲಿ ಕೇಳುವ ರಿಸೀವರ್ ಇದೆ."
                    ),
                    possibleDamage = BilingualText(
                        "Non-messaging apps can silently intercept incoming OTPs and verification codes.",
                        "ಮೆಸೇಜ್ ಆ್ಯಪ್ ಅಲ್ಲದಿದ್ದರೂ ಒಳಬರುವ ಓಟಿಪಿ ಸಂದೇಶಗಳನ್ನು ರಹಸ್ಯವಾಗಿ ಹಿಡಿಯಬಹುದು."
                    ),
                    isSevere = true
                )
            )
        }

        if ("android.app.action.DEVICE_ADMIN_ENABLED" in manifestSignals) {
            warnings.add(
                SecurityWarning(
                    title = BilingualText(
                        "Manifest Declares Device Admin Receiver",
                        "ಮ್ಯಾನಿಫೆಸ್ಟ್‌ನಲ್ಲಿ Device Admin ರಿಸೀವರ್ ಇದೆ"
                    ),
                    whatItMeans = BilingualText(
                        "AndroidManifest.xml declares an administrator receiver that requests deep device control.",
                        "AndroidManifest.xml ಫೋನ್‌ನ ಆಡಳಿತಾತ್ಮಕ ನಿಯಂತ್ರಣ ಪಡೆಯುವ ರಿಸೀವರ್ ಹೊಂದಿದೆ."
                    ),
                    possibleDamage = BilingualText(
                        "Makes the app very hard to uninstall and lets it lock or wipe the screen if granted.",
                        "ಆ್ಯಪ್ ಅನ್ನು ಅನ್‌ಇನ್‌ಸ್ಟಾಲ್ ಮಾಡುವುದನ್ನು ತಡೆಯಬಹುದು ಮತ್ತು ಪರದೆ ಲಾಕ್ ಮಾಡಬಹುದು."
                    ),
                    isSevere = true
                )
            )
        }

        val sortedWarnings = warnings.sortedWith(
            compareByDescending<SecurityWarning> { it.isSevere }
                .thenBy { it.title.en }
        )

        val findings = requestedPermissions
            .asSequence()
            .distinct()
            .map { classify(it, appCategory, osPermissionMeta[it]) }
            .sortedWith(
                compareByDescending<PermissionFinding> { permSortWeight(it.level) }
                    .thenByDescending { it.riskPoints }
                    .thenBy { it.title?.en ?: it.shortName }
            )
            .toList()

        val sortedDexFindings = dexAnalysis.findings.sortedWith(
            compareByDescending<DexApiFinding> { it.isSevere }
                .thenByDescending { it.weight }
                .thenBy { it.category.ordinal }
        )
        val sortedDexAnalysis = dexAnalysis.copy(findings = sortedDexFindings)

        val shortSet = findings.map { it.shortName }.toSet()

        // 1. Weighted Permissions & Context Mismatch Score (Max 35 / 100)
        val permissionRiskPoints = findings.sumOf { it.riskPoints }.coerceIn(0, 35)

        // 2. Weighted DEX Bytecode Suspicious Pattern Score (Max 35 / 100)
        val dexRiskPoints = sortedDexAnalysis.findings.sumOf { it.weight }.coerceIn(0, 35)

        // 3. Weighted Build Flaws & Risky Cross-Signal Combos (Max 30 / 100)
        val rawFlawPoints = sortedWarnings.sumOf { w -> if (w.isSevere) 9 else 4 }
        var rawComboPoints = 0
        val triggeredCombos = mutableListOf<BilingualText>()

        val hasInternet = "INTERNET" in shortSet
        val hasSms = "READ_SMS" in shortSet || "RECEIVE_SMS" in shortSet || "SEND_SMS" in shortSet
        if (hasInternet && hasSms) {
            rawComboPoints += 9
            triggeredCombos.add(
                BilingualText(
                    "Can read/send SMS messages and use the Internet (OTP theft risk)",
                    "ಎಸ್‌ಎಂಎಸ್ ಓದುವ/ಕಳುಹಿಸುವ ಜೊತೆಗೆ ಇಂಟರ್ನೆಟ್ ಬಳಸಬಲ್ಲದು (ಓಟಿಪಿ ಕಳ್ಳತನದ ಅಪಾಯ)"
                )
            )
        }

        if ("SYSTEM_ALERT_WINDOW" in shortSet &&
            ("BIND_ACCESSIBILITY_SERVICE" in shortSet || "PACKAGE_USAGE_STATS" in shortSet)
        ) {
            rawComboPoints += 9
            triggeredCombos.add(
                BilingualText(
                    "Can watch which app you open and show fake screens over it",
                    "ನೀವು ತೆರೆದ ಆ್ಯಪ್ ಗಮನಿಸಿ ಅದರ ಮೇಲೆ ನಕಲಿ ಪರದೆ ತೋರಿಸಬಲ್ಲದು"
                )
            )
        }

        if ("RECEIVE_BOOT_COMPLETED" in shortSet &&
            ("RECORD_AUDIO" in shortSet || "CAMERA" in shortSet || "ACCESS_BACKGROUND_LOCATION" in shortSet)
        ) {
            rawComboPoints += 8
            triggeredCombos.add(
                BilingualText(
                    "Starts automatically on phone boot with mic, camera, or 24/7 location access",
                    "ಫೋನ್ ಆನ್ ಆದ ತಕ್ಷಣ ತಾನಾಗಿಯೇ ಶುರುವಾಗಿ ಮೈಕ್, ಕ್ಯಾಮೆರಾ ಅಥವಾ ಸ್ಥಳವನ್ನು ಗಮನಿಸಬಲ್ಲದು"
                )
            )
        }

        if ("REQUEST_INSTALL_PACKAGES" in shortSet &&
            ("MANAGE_EXTERNAL_STORAGE" in shortSet || "WRITE_EXTERNAL_STORAGE" in shortSet)
        ) {
            rawComboPoints += 7
            triggeredCombos.add(
                BilingualText(
                    "Can access phone files and ask to install extra unknown apps",
                    "ಫೋನ್ ಫೈಲ್‌ಗಳನ್ನು ನೋಡಿ ಬೇರೆ ಅಪರಿಚಿತ ಆ್ಯಪ್‌ಗಳನ್ನು ಇನ್‌ಸ್ಟಾಲ್ ಮಾಡಲು ಕೇಳಬಲ್ಲದು"
                )
            )
        }

        val hasDexExfil = sortedDexAnalysis.findings.any { it.category == DexPatternCategory.DATA_EXFILTRATION }
        if (hasDexExfil && hasInternet) {
            rawComboPoints += 8
            triggeredCombos.add(
                BilingualText(
                    "DEX code matches data-exfiltration APIs combined with Internet permission",
                    "DEX ಕೋಡ್‌ನಲ್ಲಿ ಮಾಹಿತಿ ಕದಿಯುವ API ಜೊತೆಗೆ ಇಂಟರ್ನೆಟ್ ಅನುಮತಿ ಇದೆ"
                )
            )
        }

        val hasDexEvasion = sortedDexAnalysis.findings.any { it.category == DexPatternCategory.OBFUSCATION }
        val hasHighOrUnnecessary = findings.any {
            it.level == PermLevel.HIGH_RISK || it.level == PermLevel.CONTEXTUALLY_UNNECESSARY
        }
        if (hasDexEvasion && hasHighOrUnnecessary) {
            rawComboPoints += 7
            triggeredCombos.add(
                BilingualText(
                    "Combines hidden/dynamic DEX code loading with high-risk or unnecessary permissions",
                    "ಗುಪ್ತವಾಗಿ ಕೋಡ್ ಲೋಡ್ ಮಾಡುವ ಜೊತೆಗೆ ಅಪಾಯಕಾರಿ ಅಥವಾ ಅನಗತ್ಯ ಅನುಮತಿ ಕೇಳುತ್ತದೆ"
                )
            )
        }

        if (exportedComponentsCount > 10) {
            rawComboPoints += 4
        }

        val securityAndComboPoints = (rawFlawPoints + rawComboPoints).coerceIn(0, 30)

        val totalScore = (permissionRiskPoints + dexRiskPoints + securityAndComboPoints).coerceIn(0, 100)
        val riskTier = when {
            totalScore >= 75 -> RiskTier.CRITICAL
            totalScore >= 45 -> RiskTier.HIGH
            totalScore >= 20 -> RiskTier.MODERATE
            else -> RiskTier.LOW
        }

        val breakdown = RiskScoreBreakdown(
            permissionRiskPoints = permissionRiskPoints,
            dexRiskPoints = dexRiskPoints,
            securityAndComboPoints = securityAndComboPoints,
            totalScore = totalScore,
            triggeredCombos = triggeredCombos
        )

        val diagnosis = buildDiagnosisReport(
            riskScore = totalScore,
            riskTier = riskTier,
            breakdown = breakdown,
            findings = findings,
            shortSet = shortSet,
            warnings = sortedWarnings,
            dexAnalysis = sortedDexAnalysis,
            isDebuggable = isDebuggable,
            usesCleartextTraffic = usesCleartextTraffic,
            signedWithDebugKey = signedWithDebugKey
        )

        return AnalyzedSignalsResult(
            riskScore = totalScore,
            riskTier = riskTier,
            diagnosis = diagnosis,
            warnings = sortedWarnings,
            dexAnalysis = sortedDexAnalysis,
            permissions = findings
        )
    }

    private fun permSortWeight(level: PermLevel): Int = when (level) {
        PermLevel.CONTEXTUALLY_UNNECESSARY -> 4
        PermLevel.HIGH_RISK -> 3
        PermLevel.DANGEROUS -> 2
        PermLevel.NORMAL -> 1
    }

    private fun buildDiagnosisReport(
        riskScore: Int,
        riskTier: RiskTier,
        breakdown: RiskScoreBreakdown,
        findings: List<PermissionFinding>,
        shortSet: Set<String>,
        warnings: List<SecurityWarning>,
        dexAnalysis: DexAnalysisResult,
        isDebuggable: Boolean,
        usesCleartextTraffic: Boolean,
        signedWithDebugKey: Boolean
    ): DiagnosisReport {
        val unnecessaryCount = findings.count { it.level == PermLevel.CONTEXTUALLY_UNNECESSARY }
        val highRiskCount = findings.count { it.level == PermLevel.HIGH_RISK }
        val dangerousCount = findings.count { it.level == PermLevel.DANGEROUS }
        val dexCount = dexAnalysis.findings.size

        val summaryText = when (riskTier) {
            RiskTier.LOW -> BilingualText(
                "This app looks safe. Its permissions match its purpose and no suspicious DEX code behavior was found.",
                "ಈ ಆ್ಯಪ್ ಸುರಕ್ಷಿತವಾಗಿ ಕಾಣುತ್ತಿದೆ. ಇದರ ಅನುಮತಿಗಳು ಉದ್ದೇಶಕ್ಕೆ ತಕ್ಕಂತೆ ಇವೆ ಮತ್ತು ಅನುಮಾನಾಸ್ಪದ DEX ಕೋಡ್ ಕಂಡುಬಂದಿಲ್ಲ."
            )
            RiskTier.MODERATE -> BilingualText(
                "Be careful before installing. Found $unnecessaryCount unnecessary and $dangerousCount sensitive permission(s), ${warnings.size} build note(s), and $dexCount code pattern(s).",
                "ಇನ್‌ಸ್ಟಾಲ್ ಮಾಡುವ ಮುನ್ನ ಗಮನಿಸಿ. $unnecessaryCount ಅನಗತ್ಯ ಮತ್ತು $dangerousCount ಸೂಕ್ಷ್ಮ ಅನುಮತಿಗಳು, ${warnings.size} ಸುರಕ್ಷತಾ ಸೂಚನೆ ಮತ್ತು $dexCount ಕೋಡ್ ಲಕ್ಷಣ ಕಂಡುಬಂದಿವೆ."
            )
            RiskTier.HIGH -> BilingualText(
                "This app looks unsafe (score $riskScore/100). Detected $unnecessaryCount unnecessary, $highRiskCount high-danger permission(s), and $dexCount suspicious DEX code pattern(s).",
                "ಈ ಆ್ಯಪ್ ಅಸುರಕ್ಷಿತವಾಗಿ ಕಾಣುತ್ತಿದೆ ($riskScore/೧೦೦). $unnecessaryCount ಅನಗತ್ಯ, $highRiskCount ಅತಿ ಅಪಾಯಕಾರಿ ಅನುಮತಿ ಮತ್ತು $dexCount ಅನುಮಾನಾಸ್ಪದ ಕೋಡ್ ಪತ್ತೆಯಾಗಿದೆ."
            )
            RiskTier.CRITICAL -> BilingualText(
                "High danger (score $riskScore/100)! Strong signs of spying, hidden code behavior ($dexCount DEX findings), or unnecessary sensitive permissions.",
                "ಅತ್ಯಂತ ಅಪಾಯಕಾರಿ ($riskScore/೧೦೦)! ಗೂಢಚರ್ಯೆ, ಗುಪ್ತ DEX ಕೋಡ್ ವರ್ತನೆ ($dexCount ಪತ್ತೆ) ಅಥವಾ ಅನಗತ್ಯ ಸೂಕ್ಷ್ಮ ಅನುಮತಿಗಳ ದೊಡ್ಡ ಲಕ್ಷಣಗಳಿವೆ."
            )
        }

        val recs = mutableListOf<DiagnosisRecommendation>()

        if (riskTier == RiskTier.CRITICAL || riskTier == RiskTier.HIGH) {
            recs.add(
                DiagnosisRecommendation(
                    priority = RecommendationPriority.ACTION_REQUIRED,
                    title = BilingualText(
                        "Do not install unless you completely trust the sender",
                        "ನೀವು ಕಳುಹಿಸಿದವರನ್ನು ಪೂರ್ಣವಾಗಿ ನಂಬದಿದ್ದರೆ ಇನ್‌ಸ್ಟಾಲ್ ಮಾಡಬೇಡಿ"
                    ),
                    detail = BilingualText(
                        "Only install apps like this if they come from an official store or a source you personally know.",
                        "ಇಂತಹ ಆ್ಯಪ್‌ಗಳನ್ನು ಅಧಿಕೃತ ಪ್ಲೇ ಸ್ಟೋರ್ ಅಥವಾ ನಿಮಗೆ ಖಚಿತವಾಗಿ ತಿಳಿದಿರುವ ಮೂಲದಿಂದ ಮಾತ್ರ ಇನ್‌ಸ್ಟಾಲ್ ಮಾಡಿ."
                    )
                )
            )
        }

        if (unnecessaryCount > 0) {
            recs.add(
                DiagnosisRecommendation(
                    priority = RecommendationPriority.ACTION_REQUIRED,
                    title = BilingualText(
                        "Deny $unnecessaryCount permission(s) this app does not need",
                        "ಈ ಆ್ಯಪ್‌ಗೆ ಅಗತ್ಯವಿಲ್ಲದ $unnecessaryCount ಅನುಮತಿಗಳನ್ನು ನಿರಾಕರಿಸಿ"
                    ),
                    detail = BilingualText(
                        "This app asks for sensitive data that doesn't match what the app is supposed to do. Tap 'Don't allow' if it prompts.",
                        "ಆ್ಯಪ್‌ನ ಕೆಲಸಕ್ಕೆ ಸಂಬಂಧವಿಲ್ಲದ ಖಾಸಗಿ ಅನುಮತಿಗಳನ್ನು ಇದು ಕೇಳುತ್ತಿದೆ. ಕೇಳಿದಾಗ 'Don't allow' ಒತ್ತಿ."
                    )
                )
            )
        }

        val hasExfilDex = dexAnalysis.findings.any { it.category == DexPatternCategory.DATA_EXFILTRATION }
        val hasPrivDex = dexAnalysis.findings.any { it.category == DexPatternCategory.PRIVILEGE_ESCALATION }
        val hasObfDex = dexAnalysis.findings.any { it.category == DexPatternCategory.OBFUSCATION }

        if (hasExfilDex) {
            recs.add(
                DiagnosisRecommendation(
                    priority = RecommendationPriority.ACTION_REQUIRED,
                    title = BilingualText(
                        "Hidden code can copy or send out private data",
                        "ಕೋಡ್ ಒಳಗೆ ಖಾಸಗಿ ಮಾಹಿತಿ ಕಳುಹಿಸುವ ತಂತ್ರ ಕಂಡುಬಂದಿದೆ"
                    ),
                    detail = BilingualText(
                        "DEX bytecode inspection detected data-exfiltration APIs (such as silent SMS sending or IMEI/database reads with network access).",
                        "DEX ಕೋಡ್ ಪರಿಶೀಲನೆಯಲ್ಲಿ ರಹಸ್ಯ ಎಸ್‌ಎಂಎಸ್ ಅಥವಾ ಫೋನ್ ಮಾಹಿತಿ ಹೊರಕಳುಹಿಸುವ API ಗಳು ಕಂಡುಬಂದಿವೆ."
                    )
                )
            )
        }

        if (hasPrivDex) {
            recs.add(
                DiagnosisRecommendation(
                    priority = RecommendationPriority.ACTION_REQUIRED,
                    title = BilingualText(
                        "Code tries to gain system control or tap screens automatically",
                        "ಕೋಡ್ ಸಿಸ್ಟಮ್ ನಿಯಂತ್ರಣ ಅಥವಾ ಸ್ವಯಂ ಪರದೆ ಒತ್ತಲು ಯತ್ನಿಸುತ್ತದೆ"
                    ),
                    detail = BilingualText(
                        "Suspicious privilege-escalation APIs (root shell commands, device lock/wipe, or Accessibility auto-click) were flagged in DEX code.",
                        "ರೂಟ್ ಕಮಾಂಡ್, ಫೋನ್ ಲಾಕ್ ಅಥವಾ ಸ್ವಯಂ ಕ್ಲಿಕ್ ಮಾಡುವ ಅಪಾಯಕಾರಿ ಕೋಡ್ ಪತ್ತೆಯಾಗಿದೆ."
                    )
                )
            )
        }

        if (hasObfDex) {
            recs.add(
                DiagnosisRecommendation(
                    priority = RecommendationPriority.BE_CAREFUL,
                    title = BilingualText(
                        "App hides parts of its code until after launch",
                        "ಆ್ಯಪ್ ತೆರೆದ ನಂತರ ಗುಪ್ತ ಕೋಡ್ ಲೋಡ್ ಮಾಡುವ ಲಕ್ಷಣವಿದೆ"
                    ),
                    detail = BilingualText(
                        "Dynamic code loading, reflection-decryption, or heavy obfuscation can conceal malware payloads from basic checks.",
                        "ಆ್ಯಪ್ ಚಾಲನೆಯಲ್ಲಿದ್ದಾಗ ಗುಪ್ತ ಕೋಡ್ ಲೋಡ್ ಮಾಡುವುದು ಅಥವಾ ಹೆಸರು ಮರೆಮಾಚುವುದು ಅಪಾಯದ ಸೂಚನೆಯಾಗಿರಬಹುದು."
                    )
                )
            )
        }

        if ("READ_SMS" in shortSet || "RECEIVE_SMS" in shortSet || "SEND_SMS" in shortSet) {
            recs.add(
                DiagnosisRecommendation(
                    priority = RecommendationPriority.ACTION_REQUIRED,
                    title = BilingualText(
                        "Protect your bank OTPs and messages",
                        "ನಿಮ್ಮ ಬ್ಯಾಂಕ್ ಓಟಿಪಿ ಮತ್ತು ಸಂದೇಶಗಳನ್ನು ರಕ್ಷಿಸಿ"
                    ),
                    detail = BilingualText(
                        "This app asks to read or send SMS. If it is not a messaging or banking app, tap 'Don't allow' when it asks.",
                        "ಈ ಆ್ಯಪ್ ಎಸ್‌ಎಂಎಸ್ ಓದಲು ಅಥವಾ ಕಳುಹಿಸಲು ಕೇಳುತ್ತದೆ. ಇದು ಮೆಸೇಜ್ ಆ್ಯಪ್ ಅಲ್ಲದಿದ್ದರೆ ಅನುಮತಿ ನೀಡಬೇಡಿ."
                    )
                )
            )
        }

        if ("BIND_ACCESSIBILITY_SERVICE" in shortSet || "BIND_DEVICE_ADMIN" in shortSet || "SYSTEM_ALERT_WINDOW" in shortSet) {
            recs.add(
                DiagnosisRecommendation(
                    priority = RecommendationPriority.ACTION_REQUIRED,
                    title = BilingualText(
                        "Never give full screen control or admin rights",
                        "ಪೂರ್ಣ ಪರದೆ ನಿಯಂತ್ರಣ ಅಥವಾ ಅಡ್ಮಿನ್ ಅಧಿಕಾರ ನೀಡಬೇಡಿ"
                    ),
                    detail = BilingualText(
                        "Decline if the app asks you to turn on Accessibility, Device Admin, or 'Display over other apps'.",
                        "ಆ್ಯಪ್ Accessibility, Device Admin ಅಥವಾ 'ಇತರ ಆ್ಯಪ್‌ಗಳ ಮೇಲೆ ತೋರಿಸಿ' ಕೇಳಿದರೆ ನಿರಾಕರಿಸಿ."
                    )
                )
            )
        }

        if ("REQUEST_INSTALL_PACKAGES" in shortSet) {
            recs.add(
                DiagnosisRecommendation(
                    priority = RecommendationPriority.BE_CAREFUL,
                    title = BilingualText(
                        "Watch out for extra app installs",
                        "ಹೆಚ್ಚುವರಿ ಆ್ಯಪ್ ಇನ್‌ಸ್ಟಾಲ್‌ಗಳ ಬಗ್ಗೆ ಎಚ್ಚರವಿರಲಿ"
                    ),
                    detail = BilingualText(
                        "This app can ask to install other apps on your phone. Refuse unexpected install pop-ups.",
                        "ಈ ಆ್ಯಪ್ ಬೇರೆ ಆ್ಯಪ್‌ಗಳನ್ನು ಇನ್‌ಸ್ಟಾಲ್ ಮಾಡಲು ಕೇಳಬಹುದು. ಅನಿರೀಕ್ಷಿತ ಇನ್‌ಸ್ಟಾಲ್ ಕೇಳಿದರೆ ತಿರಸ್ಕರಿಸಿ."
                    )
                )
            )
        }

        if (signedWithDebugKey || isDebuggable) {
            recs.add(
                DiagnosisRecommendation(
                    priority = RecommendationPriority.BE_CAREFUL,
                    title = BilingualText(
                        "This may be a modified or test build",
                        "ಇದು ತಿದ್ದಲಾದ ಅಥವಾ ಟೆಸ್ಟ್ ಆವೃತ್ತಿಯಾಗಿರಬಹುದು"
                    ),
                    detail = BilingualText(
                        "Avoid modded or re-signed APKs. Download the original app from Google Play Store when possible.",
                        "ಮಾರ್ಪಡಿಸಿದ APK ಬದಲು ಗೂಗಲ್ ಪ್ಲೇ ಸ್ಟೋರ್‌ನಿಂದ ಮೂಲ ಆ್ಯಪ್ ಡೌನ್‌ಲೋಡ್ ಮಾಡಿ."
                    )
                )
            )
        }

        if (usesCleartextTraffic) {
            recs.add(
                DiagnosisRecommendation(
                    priority = RecommendationPriority.BE_CAREFUL,
                    title = BilingualText(
                        "Avoid using on public Wi-Fi",
                        "ಸಾರ್ವಜನಿಕ ವೈ-ಫೈನಲ್ಲಿ ಇದನ್ನು ಬಳಸಬೇಡಿ"
                    ),
                    detail = BilingualText(
                        "It allows unencrypted internet connections, so do not type passwords on shared Wi-Fi.",
                        "ಇದು ಸುರಕ್ಷಿತವಲ್ಲದ ಇಂಟರ್ನೆಟ್ ಬಳಸುವುದರಿಂದ ಸಾರ್ವಜನಿಕ ವೈ-ಫೈನಲ್ಲಿ ಪಾಸ್‌ವರ್ಡ್ ಹಾಕಬೇಡಿ."
                    )
                )
            )
        }

        if (recs.isEmpty()) {
            recs.add(
                DiagnosisRecommendation(
                    priority = RecommendationPriority.ALL_GOOD,
                    title = BilingualText(
                        "Looks safe for normal use",
                        "ಸಾಮಾನ್ಯ ಬಳಕೆಗೆ ಸುರಕ್ಷಿತವಾಗಿದೆ"
                    ),
                    detail = BilingualText(
                        "Permissions match what this app needs and DEX bytecode checks came back clean.",
                        "ಅನುಮತಿಗಳು ಆ್ಯಪ್‌ಗೆ ತಕ್ಕಂತೆ ಇವೆ ಮತ್ತು DEX ಕೋಡ್ ಪರಿಶೀಲನೆ ಸುರಕ್ಷಿತವಾಗಿದೆ."
                    )
                )
            )
        }

        return DiagnosisReport(
            riskScore = riskScore,
            riskTier = riskTier,
            breakdown = breakdown,
            summaryText = summaryText,
            recommendations = recs.sortedBy { it.priority.ordinal }
        )
    }

    @Suppress("DEPRECATION")
    private fun buildOsPermissionMeta(
        pm: PackageManager,
        permissions: List<String>
    ): Map<String, OsPermissionMeta> {
        val map = LinkedHashMap<String, OsPermissionMeta>(permissions.size)
        for (fullName in permissions.distinct()) {
            val meta = runCatching {
                val pInfo = pm.getPermissionInfo(fullName, 0)
                val baseProt = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    pInfo.protection
                } else {
                    pInfo.protectionLevel and PermissionInfo.PROTECTION_MASK_BASE
                }
                val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    pInfo.protectionFlags
                } else {
                    pInfo.protectionLevel and PermissionInfo.PROTECTION_MASK_FLAGS
                }
                val isDangerous = baseProt == PermissionInfo.PROTECTION_DANGEROUS
                val protText = when {
                    isDangerous -> BilingualText(
                        "Dangerous (Runtime User Prompt)",
                        "ಸೂಕ್ಷ್ಮ (ಬಳಕೆದಾರರ ಅನುಮತಿ ಅಗತ್ಯ)"
                    )
                    baseProt == PermissionInfo.PROTECTION_SIGNATURE &&
                        (flags and PermissionInfo.PROTECTION_FLAG_PRIVILEGED) != 0 -> BilingualText(
                        "Signature / Privileged System",
                        "ಸಿಸ್ಟಮ್ ವಿಶೇಷ ಅನುಮತಿ"
                    )
                    baseProt == PermissionInfo.PROTECTION_SIGNATURE -> BilingualText(
                        "Signature / App-Signed",
                        "ಸಹಿ ಆಧಾರಿತ ಅನುಮತಿ"
                    )
                    else -> BilingualText(
                        "Normal (Auto-granted)",
                        "ಸಾಮಾನ್ಯ (ಸ್ವಯಂ ಅನುಮತಿ)"
                    )
                }
                OsPermissionMeta(
                    label = pInfo.loadLabel(pm).toString(),
                    description = pInfo.loadDescription(pm)?.toString(),
                    isDangerous = isDangerous,
                    protectionLevel = protText
                )
            }.getOrNull()
            if (meta != null) {
                map[fullName] = meta
            }
        }
        return map
    }

    private fun computeSha256(apkPath: String): String {
        val file = File(apkPath)
        if (!file.exists() || !file.isFile) return ""
        return runCatching {
            val digest = MessageDigest.getInstance("SHA-256")
            file.inputStream().use { input ->
                val buf = ByteArray(16 * 1024)
                while (true) {
                    val read = input.read(buf)
                    if (read <= 0) break
                    digest.update(buf, 0, read)
                }
            }
            digest.digest().joinToString("") { "%02x".format(it) }
        }.getOrDefault("")
    }

    private fun extractManifestIntentSignals(apkPath: String): List<String> {
        val file = File(apkPath)
        if (!file.exists() || !file.isFile) return emptyList()

        return runCatching {
            ZipFile(file).use { zip ->
                val entry = zip.getEntry("AndroidManifest.xml") ?: return emptyList()
                val size = entry.size
                if (size > MAX_MANIFEST_BYTES) return emptyList()
                val bytes = zip.getInputStream(entry).readBytes()
                val asciiText = bytes.decodeToString()
                val utf16Text = runCatching {
                    String(bytes, Charsets.UTF_16LE)
                }.getOrDefault("")
                MANIFEST_SIGNAL_PATTERNS.filter { pattern ->
                    asciiText.contains(pattern) || utf16Text.contains(pattern)
                }
            }
        }.getOrDefault(emptyList())
    }

    @Suppress("DEPRECATION")
    private fun isSignedWithDebugKey(info: PackageInfo): Boolean {
        val signatures: Array<Signature> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = info.signingInfo ?: return false
            if (signingInfo.hasMultipleSigners()) {
                signingInfo.apkContentsSigners ?: emptyArray()
            } else {
                signingInfo.signingCertificateHistory ?: emptyArray()
            }
        } else {
            info.signatures ?: emptyArray()
        }

        if (signatures.isEmpty()) return false

        return try {
            val factory = CertificateFactory.getInstance("X.509")
            signatures.any { sig ->
                val cert = factory.generateCertificate(
                    ByteArrayInputStream(sig.toByteArray())
                ) as? X509Certificate
                val subject = cert?.subjectX500Principal?.name ?: ""
                subject.contains("CN=Android Debug", ignoreCase = true)
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun classify(
        full: String,
        appCategory: AppCategory,
        osMeta: OsPermissionMeta?
    ): PermissionFinding {
        val short = full.removePrefix(PREFIX)

        val known = PermissionCatalog.findKnownSpec(full, short)
        val baseLevel = when {
            known != null -> known.first
            osMeta?.isDangerous == true -> PermLevel.DANGEROUS
            else -> PermLevel.NORMAL
        }
        val spec = known?.second ?: PermissionCatalog.buildSmartFallbackSpec(
            fullName = full,
            shortName = short,
            osLabel = osMeta?.label,
            osDescription = osMeta?.description,
            isDangerous = baseLevel != PermLevel.NORMAL
        )

        val unnecessaryReason = if (baseLevel == PermLevel.DANGEROUS || baseLevel == PermLevel.HIGH_RISK) {
            contextualUnnecessaryReason(short, appCategory)
        } else {
            null
        }

        val finalLevel = if (unnecessaryReason != null) {
            PermLevel.CONTEXTUALLY_UNNECESSARY
        } else {
            baseLevel
        }

        val riskPoints = when (finalLevel) {
            PermLevel.CONTEXTUALLY_UNNECESSARY ->
                if (baseLevel == PermLevel.HIGH_RISK) 12 else 9
            PermLevel.HIGH_RISK -> 11
            PermLevel.DANGEROUS ->
                if (short in CRITICAL_DANGEROUS_PERMS) 7 else 3
            PermLevel.NORMAL -> 0
        }

        val defaultProtLevel = when (baseLevel) {
            PermLevel.HIGH_RISK -> BilingualText(
                "Special / High-Risk Access",
                "ವಿಶೇಷ / ಅತಿ ಸೂಕ್ಷ್ಮ ಅನುಮತಿ"
            )
            PermLevel.DANGEROUS -> BilingualText(
                "Dangerous (Runtime User Prompt)",
                "ಸೂಕ್ಷ್ಮ (ಬಳಕೆದಾರರ ಅನುಮತಿ ಅಗತ್ಯ)"
            )
            PermLevel.NORMAL -> BilingualText(
                if (full.startsWith(PREFIX)) "Normal (Auto-granted)" else "App / SDK Defined",
                if (full.startsWith(PREFIX)) "ಸಾಮಾನ್ಯ (ಸ್ವಯಂ ಅನುಮತಿ)" else "ಆ್ಯಪ್ / SDK ಅನುಮತಿ"
            )
            PermLevel.CONTEXTUALLY_UNNECESSARY -> BilingualText(
                "Dangerous (Runtime User Prompt)",
                "ಸೂಕ್ಷ್ಮ (ಬಳಕೆದಾರರ ಅನುಮತಿ ಅಗತ್ಯ)"
            )
        }

        return PermissionFinding(
            fullName = full,
            shortName = short,
            level = finalLevel,
            baseLevel = baseLevel,
            riskPoints = riskPoints,
            title = spec.title,
            category = spec.category,
            simpleMeaning = spec.simpleMeaning,
            possibleDamage = spec.possibleDamage,
            unnecessaryReason = unnecessaryReason,
            osDescription = osMeta?.description?.takeIf { it.isNotBlank() },
            protectionLevel = osMeta?.protectionLevel ?: defaultProtLevel
        )
    }

    private fun contextualUnnecessaryReason(
        shortName: String,
        appCategory: AppCategory
    ): BilingualText? {
        val isSmsOrCall = shortName in setOf(
            "READ_SMS", "RECEIVE_SMS", "SEND_SMS", "RECEIVE_MMS",
            "READ_CALL_LOG", "WRITE_CALL_LOG", "PROCESS_OUTGOING_CALLS",
            "CALL_PHONE", "ANSWER_PHONE_CALLS"
        )
        val isSystemAbuse = shortName in setOf(
            "BIND_ACCESSIBILITY_SERVICE", "BIND_DEVICE_ADMIN",
            "SYSTEM_ALERT_WINDOW", "REQUEST_INSTALL_PACKAGES",
            "BIND_NOTIFICATION_LISTENER_SERVICE"
        )

        return when (appCategory) {
            AppCategory.UTILITY -> when {
                isSmsOrCall -> BilingualText(
                    "A simple utility/calculator/notes app has no genuine reason to access SMS messages or phone call history.",
                    "ಕ್ಯಾಲ್ಕುಲೇಟರ್, ನೋಟ್ಸ್ ಅಥವಾ ಅಲಾರಾಂ ಆ್ಯಪ್‌ಗೆ ಎಸ್‌ಎಂಎಸ್ ಅಥವಾ ಕರೆ ಇತಿಹಾಸ ಓದುವ ಅಗತ್ಯವಿರುವುದಿಲ್ಲ."
                )
                shortName in setOf("ACCESS_FINE_LOCATION", "ACCESS_COARSE_LOCATION", "ACCESS_BACKGROUND_LOCATION") -> BilingualText(
                    "Offline utility apps do not need your physical GPS location.",
                    "ಸಾಮಾನ್ಯ ಆಫ್‌ಲೈನ್ ಉಪಯುಕ್ತ ಆ್ಯಪ್‌ಗಳಿಗೆ ನಿಮ್ಮ ಜಿಪಿಎಸ್ ಸ್ಥಳದ ಅಗತ್ಯವಿರುವುದಿಲ್ಲ."
                )
                shortName in setOf("RECORD_AUDIO", "CAMERA", "READ_CONTACTS", "WRITE_CONTACTS") -> BilingualText(
                    "This utility app should not need your microphone, camera, or phonebook contacts.",
                    "ಈ ಉಪಯುಕ್ತ ಆ್ಯಪ್‌ಗೆ ನಿಮ್ಮ ಮೈಕ್, ಕ್ಯಾಮೆರಾ ಅಥವಾ ಸಂಪರ್ಕ ಪಟ್ಟಿಯ ಅಗತ್ಯವಿರುವುದಿಲ್ಲ."
                )
                isSystemAbuse -> BilingualText(
                    "A basic utility app never needs screen overlays, device admin, or hidden app-install powers.",
                    "ಸಾಮಾನ್ಯ ಆ್ಯಪ್‌ಗೆ ಪರದೆ ಓವರ್‌ಲೇ, ಅಡ್ಮಿನ್ ಅಧಿಕಾರ ಅಥವಾ ಇತರ ಆ್ಯಪ್ ಇನ್‌ಸ್ಟಾಲ್ ಮಾಡುವ ಅಧಿಕಾರ ಬೇಕಿಲ್ಲ."
                )
                else -> null
            }

            AppCategory.MEDIA_CAMERA -> when {
                isSmsOrCall -> BilingualText(
                    "A camera, gallery, or music app does not need access to your text messages or call logs.",
                    "ಕ್ಯಾಮೆರಾ, ಫೋಟೋ ಅಥವಾ ಸಂಗೀತ ಆ್ಯಪ್‌ಗೆ ನಿಮ್ಮ ಎಸ್‌ಎಂಎಸ್ ಮತ್ತು ಕರೆ ಪಟ್ಟಿ ಬೇಕಾಗಿಲ್ಲ."
                )
                shortName == "ACCESS_BACKGROUND_LOCATION" -> BilingualText(
                    "Media and camera apps never need 24/7 background location tracking.",
                    "ಫೋಟೋ ಅಥವಾ ಸಂಗೀತ ಆ್ಯಪ್‌ಗಳಿಗೆ ದಿನದ ೨೪ ಗಂಟೆ ಹಿನ್ನೆಲೆ ಸ್ಥಳ ಟ್ರ್ಯಾಕಿಂಗ್ ಅಗತ್ಯವಿಲ್ಲ."
                )
                shortName in setOf("READ_CONTACTS", "WRITE_CONTACTS") -> BilingualText(
                    "Playing music or editing photos does not require reading your private contact list.",
                    "ಹಾಡು ಕೇಳಲು ಅಥವಾ ಫೋಟೋ ಎಡಿಟ್ ಮಾಡಲು ನಿಮ್ಮ ಸಂಪರ್ಕ ಪಟ್ಟಿ ಬೇಕಿಲ್ಲ."
                )
                isSystemAbuse -> BilingualText(
                    "Media apps should not request Accessibility control, Device Admin, or APK installer rights.",
                    "ಮೀಡಿಯಾ ಆ್ಯಪ್‌ಗಳಿಗೆ Accessibility, Device Admin ಅಥವಾ APK ಇನ್‌ಸ್ಟಾಲ್ ಅಧಿಕಾರ ಬೇಕಿಲ್ಲ."
                )
                else -> null
            }

            AppCategory.LOCATION_TRAVEL -> when {
                isSmsOrCall -> BilingualText(
                    "Weather, maps, or fitness apps have no reason to read your private SMS or call history.",
                    "ಹವಾಮಾನ, ನಕ್ಷೆ ಅಥವಾ ಫಿಟ್‌ನೆಸ್ ಆ್ಯಪ್‌ಗಳಿಗೆ ನಿಮ್ಮ ಎಸ್‌ಎಂಎಸ್ ಅಥವಾ ಕರೆ ಪಟ್ಟಿ ಅಗತ್ಯವಿಲ್ಲ."
                )
                shortName == "RECORD_AUDIO" -> BilingualText(
                    "Step counters and weather apps do not need to listen through your microphone.",
                    "ಹವಾಮಾನ ಅಥವಾ ಹೆಜ್ಜೆ ಎಣಿಸುವ ಆ್ಯಪ್‌ಗೆ ಮೈಕ್ ಆಲಿಸುವ ಅಗತ್ಯವಿಲ್ಲ."
                )
                isSystemAbuse -> BilingualText(
                    "Travel or fitness apps never need Device Admin, Accessibility auto-click, or app-installer powers.",
                    "ಪ್ರಯಾಣ ಅಥವಾ ಫಿಟ್‌ನೆಸ್ ಆ್ಯಪ್‌ಗಳಿಗೆ ಅಡ್ಮಿನ್ ಅಥವಾ ಇತರೆ ಆ್ಯಪ್ ಇನ್‌ಸ್ಟಾಲ್ ಅಧಿಕಾರ ಬೇಕಿಲ್ಲ."
                )
                else -> null
            }

            AppCategory.FINANCE -> when {
                shortName in setOf("BIND_ACCESSIBILITY_SERVICE", "BIND_DEVICE_ADMIN", "REQUEST_INSTALL_PACKAGES") -> BilingualText(
                    "Legitimate banking apps do not ask for Accessibility screen takeover, Device Admin, or side-loading APKs.",
                    "ನಿಜವಾದ ಬ್ಯಾಂಕ್ ಆ್ಯಪ್‌ಗಳು Accessibility, Device Admin ಅಥವಾ ಬೇರೆ APK ಇನ್‌ಸ್ಟಾಲ್ ಕೇಳುವುದಿಲ್ಲ."
                )
                shortName in setOf("RECORD_AUDIO", "WRITE_CALL_LOG") -> BilingualText(
                    "Payment apps do not need to modify call logs or record microphone audio.",
                    "ಪಾವತಿ ಆ್ಯಪ್‌ಗಳಿಗೆ ಕರೆ ಪಟ್ಟಿ ಬದಲಿಸಲು ಅಥವಾ ಮೈಕ್ ರೆಕಾರ್ಡ್ ಮಾಡಲು ಅಗತ್ಯವಿಲ್ಲ."
                )
                else -> null
            }

            AppCategory.COMMUNICATION -> when {
                shortName in setOf("BIND_DEVICE_ADMIN", "REQUEST_INSTALL_PACKAGES", "ACCESS_BACKGROUND_LOCATION") -> BilingualText(
                    "Messaging or calling apps do not need Device Admin control, silent app installs, or 24/7 background GPS.",
                    "ಮೆಸೇಜಿಂಗ್ ಆ್ಯಪ್‌ಗಳಿಗೆ Device Admin, ಬೇರೆ ಆ್ಯಪ್ ಇನ್‌ಸ್ಟಾಲ್ ಅಥವಾ ೨೪/೭ ಸ್ಥಳ ಟ್ರ್ಯಾಕಿಂಗ್ ಅಗತ್ಯವಿಲ್ಲ."
                )
                else -> null
            }

            AppCategory.GENERAL -> null
        }
    }

    private fun containsAny(haystack: String, vararg needles: String): Boolean =
        needles.any { haystack.contains(it) }
}
