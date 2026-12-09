package com.example.apkshield

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.graphics.Bitmap
import android.os.Build
import androidx.core.graphics.drawable.toBitmap
import java.io.ByteArrayInputStream
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate

enum class PermLevel { NORMAL, DANGEROUS, HIGH_RISK }

enum class RiskTier { LOW, MODERATE, HIGH, CRITICAL }

data class PermissionFinding(
    val fullName: String,
    val shortName: String,
    val level: PermLevel,
    val title: BilingualText?,
    val category: BilingualText?,
    val simpleMeaning: BilingualText?,
    val possibleDamage: BilingualText?,
)

data class SecurityWarning(
    val title: BilingualText,
    val whatItMeans: BilingualText,
    val possibleDamage: BilingualText,
    val isSevere: Boolean,
)

data class ApkSummary(
    val appName: String?,
    val packageName: String,
    val versionName: String?,
    val versionCode: Long,
    val minSdk: Int,
    val targetSdk: Int,
    val appIcon: Bitmap?,
    val riskScore: Int,
    val riskTier: RiskTier,
    val warnings: List<SecurityWarning>,
    val totalActivities: Int,
    val totalServices: Int,
    val totalReceivers: Int,
    val totalProviders: Int,
    val exportedComponentsCount: Int,
    val permissions: List<PermissionFinding>,
)

object PermissionAnalyzer {

    private const val PREFIX = "android.permission."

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
            appInfo?.let {
                val drawable = pm.getApplicationIcon(it)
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

        // Security & Code Warnings
        val warnings = mutableListOf<SecurityWarning>()

        if (appInfo != null) {
            if ((appInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
                warnings.add(
                    SecurityWarning(
                        title = BilingualText(
                            "App Built in Debug Mode",
                            "ಆ್ಯಪ್ ಡೀಬಗ್ (Debug) ಮೋಡ್‌ನಲ್ಲಿ ತಯಾರಾಗಿದೆ",
                        ),
                        whatItMeans = BilingualText(
                            "Developers left testing/debugging mode turned on inside this APK's code.",
                            "ಆ್ಯಪ್ ಬಿಡುಗಡೆ ಮಾಡುವ ಮುನ್ನ ಡೆವಲಪರ್‌ಗಳು ಟೆಸ್ಟಿಂಗ್ (Debug) ಮೋಡ್ ಆಫ್ ಮಾಡಿಲ್ಲ.",
                        ),
                        possibleDamage = BilingualText(
                            "Attackers can attach tools to inspect app memory, bypass login locks, and steal passwords or private data.",
                            "ಹ್ಯಾಕರ್‌ಗಳು ಆ್ಯಪ್ ಮೆಮೊರಿ ಪರಿಶೀಲಿಸಿ, ಲಾಗಿನ್ ಲಾಕ್ ತಪ್ಪಿಸಿ, ನಿಮ್ಮ ಪಾಸ್‌ವರ್ಡ್ ಮತ್ತು ಖಾಸಗಿ ಮಾಹಿತಿ ಕದಿಯಬಹುದು.",
                        ),
                        isSevere = true,
                    ),
                )
            }

            if ((appInfo.flags and ApplicationInfo.FLAG_USES_CLEARTEXT_TRAFFIC) != 0) {
                warnings.add(
                    SecurityWarning(
                        title = BilingualText(
                            "Unencrypted Internet Traffic (HTTP)",
                            "ಅಸುರಕ್ಷಿತ ಇಂಟರ್ನೆಟ್ ಸಂಪರ್ಕ (HTTP)",
                        ),
                        whatItMeans = BilingualText(
                            "The app code allows sending data over plain HTTP instead of secure encrypted HTTPS.",
                            "ಈ ಆ್ಯಪ್ ಸುರಕ್ಷಿತ HTTPS ಬದಲು ಗೂಢಲಿಪೀಕರಣವಿಲ್ಲದ HTTP ಮೂಲಕ ಮಾಹಿತಿ ಕಳುಹಿಸಲು ಅನುಮತಿಸುತ್ತದೆ.",
                        ),
                        possibleDamage = BilingualText(
                            "Anyone on the same Wi-Fi (cafes, colleges, public networks) can spy on or tamper with your logins and messages.",
                            "ಅದೇ ವೈ-ಫೈ ಬಳಸುವ ಯಾರಾದರೂ ನಿಮ್ಮ ಲಾಗಿನ್ ವಿವರ, ಸಂದೇಶ ಮತ್ತು ಪಾವತಿ ಮಾಹಿತಿಯನ್ನು ಕದಿಯಬಹುದು.",
                        ),
                        isSevere = true,
                    ),
                )
            }

            if ((appInfo.flags and ApplicationInfo.FLAG_ALLOW_BACKUP) != 0) {
                warnings.add(
                    SecurityWarning(
                        title = BilingualText(
                            "Unprotected Data Backup Allowed",
                            "ಅಸುರಕ್ಷಿತ ಡೇಟಾ ಬ್ಯಾಕಪ್ ಅನುಮತಿ",
                        ),
                        whatItMeans = BilingualText(
                            "App settings allow copying its private data using a USB cable and computer.",
                            "ಯುಎಸ್‌ಬಿ ಕೇಬಲ್ ಮತ್ತು ಕಂಪ್ಯೂಟರ್ ಮೂಲಕ ಈ ಆ್ಯಪ್‌ನ ಒಳಗಿನ ಡೇಟಾವನ್ನು ಕಾಪಿ ಮಾಡಲು ಅವಕಾಶವಿದೆ.",
                        ),
                        possibleDamage = BilingualText(
                            "If someone gets physical access to your unlocked phone, saved login tokens and private files can be extracted.",
                            "ಬೇರೆಯವರ ಕೈಗೆ ನಿಮ್ಮ ಫೋನ್ ಸಿಕ್ಕರೆ ಆ್ಯಪ್ ಒಳಗಿನ ಖಾಸಗಿ ಫೈಲ್ ಮತ್ತು ಲಾಗಿನ್ ಮಾಹಿತಿ ಹೊರಗೆ ಹೋಗಬಹುದು.",
                        ),
                        isSevere = false,
                    ),
                )
            }
        }

        if (isSignedWithDebugKey(info)) {
            warnings.add(
                SecurityWarning(
                    title = BilingualText(
                        "Signed With a Test/Debug Key",
                        "ಟೆಸ್ಟ್ ಅಥವಾ ನಕಲಿ ಕೀ ಮೂಲಕ ಸಹಿ ಮಾಡಲಾಗಿದೆ",
                    ),
                    whatItMeans = BilingualText(
                        "This APK is signed with a generic Android test key instead of a real developer's official key.",
                        "ಈ ಆ್ಯಪ್ ಅಧಿಕೃತ ಡೆವಲಪರ್ ಕೀ ಬದಲು ಸಾಮಾನ್ಯ ಟೆಸ್ಟಿಂಗ್ ಕೀ ಬಳಸಿ ಸಹಿ ಮಾಡಲ್ಪಟ್ಟಿದೆ.",
                    ),
                    possibleDamage = BilingualText(
                        "Strong sign of a modified, pirated, or tampered APK that may contain hidden malware code.",
                        "ಇದು ತಿದ್ದಲಾದ ಅಥವಾ ನಕಲಿ ಆ್ಯಪ್ ಆಗಿರುವ ಸಾಧ್ಯತೆ ಹೆಚ್ಚು; ಇದರಲ್ಲಿ ಗುಪ್ತ ವೈರಸ್ ಕೋಡ್ ಇರಬಹುದು.",
                    ),
                    isSevere = true,
                ),
            )
        }

        if (targetSdk in (1..<31)) {
            warnings.add(
                SecurityWarning(
                    title = BilingualText(
                        "Built for Outdated Android Rules (API $targetSdk)",
                        "ಹಳೆಯ ಆಂಡ್ರಾಯ್ಡ್ ನಿಯಮಗಳಿಗಾಗಿ ತಯಾರಾಗಿದೆ (API $targetSdk)",
                    ),
                    whatItMeans = BilingualText(
                        "The app targets an older Android version, skipping modern security and privacy protections.",
                        "ಈ ಆ್ಯಪ್ ಹಳೆಯ ಆಂಡ್ರಾಯ್ಡ್ ಆವೃತ್ತಿಯನ್ನು ಗುರಿಯಾಗಿಸಿದ್ದು, ಆಧುನಿಕ ಸುರಕ್ಷತಾ ನಿಯಮಗಳನ್ನು ಪಾಲಿಸುವುದಿಲ್ಲ.",
                    ),
                    possibleDamage = BilingualText(
                        "Can bypass newer Android limits on storage access, background tracking, and silent pop-ups.",
                        "ನಿಮ್ಮ ಫೈಲ್‌ಗಳು ಮತ್ತು ಹಿನ್ನೆಲೆ ಚಟುವಟಿಕೆಯನ್ನು ರಕ್ಷಿಸುವ ಹೊಸ ಆಂಡ್ರಾಯ್ಡ್ ಸುರಕ್ಷತಾ ಗೋಡೆಗಳನ್ನು ಇದು ತಪ್ಪಿಸಬಹುದು.",
                    ),
                    isSevere = true,
                ),
            )
        }

        // Component Analysis
        val activities = info.activities ?: emptyArray()
        val services = info.services ?: emptyArray()
        val receivers = info.receivers ?: emptyArray()
        val providers = info.providers ?: emptyArray()

        var exportedCount = 0
        activities.forEach { if (it.exported) exportedCount++ }
        services.forEach { if (it.exported) exportedCount++ }
        receivers.forEach { if (it.exported) exportedCount++ }
        providers.forEach { if (it.exported) exportedCount++ }

        if (exportedCount > 5) {
            warnings.add(
                SecurityWarning(
                    title = BilingualText(
                        "$exportedCount Open App Entry Points",
                        "ಆ್ಯಪ್‌ನಲ್ಲಿ $exportedCount ತೆರೆದ ಪ್ರವೇಶ ದ್ವಾರಗಳಿವೆ",
                    ),
                    whatItMeans = BilingualText(
                        "Several screens and background tasks inside this app are left open for other apps to trigger.",
                        "ಈ ಆ್ಯಪ್‌ನ ಹಲವು ಪರದೆಗಳು ಮತ್ತು ಹಿನ್ನೆಲೆ ಸೇವೆಗಳು ಇತರ ಆ್ಯಪ್‌ಗಳಿಗೆ ತೆರೆದಿವೆ.",
                    ),
                    possibleDamage = BilingualText(
                        "Another malicious app on your phone could exploit these open doors to steal data or run hidden actions.",
                        "ಫೋನ್‌ನಲ್ಲಿರುವ ಇತರ ಕೆಟ್ಟ ಆ್ಯಪ್‌ಗಳು ಈ ತೆರೆದ ದ್ವಾರಗಳನ್ನು ಬಳಸಿ ಮಾಹಿತಿ ಕದಿಯಬಹುದು ಅಥವಾ ತೊಂದರೆ ಕೊಡಬಹುದು.",
                    ),
                    isSevere = false,
                ),
            )
        }

        // Permissions Analysis
        val requested = info.requestedPermissions ?: emptyArray()
        val findings = requested
            .asSequence()
            .distinct()
            .map { classify(it) }
            .sortedByDescending(PermissionFinding::level)
            .toList()

        val countsByLevel = findings.groupingBy(PermissionFinding::level).eachCount()
        val highRiskCount = countsByLevel[PermLevel.HIGH_RISK] ?: 0
        val dangerousCount = countsByLevel[PermLevel.DANGEROUS] ?: 0
        val severeWarningsCount = warnings.count(SecurityWarning::isSevere)

        var calculatedScore = (highRiskCount * 14) +
            (dangerousCount * 4) +
            (severeWarningsCount * 20) +
            (warnings.size * 5)
        if (calculatedScore > 100) calculatedScore = 100

        val riskTier = when {
            calculatedScore >= 75 -> RiskTier.CRITICAL
            calculatedScore >= 45 -> RiskTier.HIGH
            calculatedScore >= 20 -> RiskTier.MODERATE
            else -> RiskTier.LOW
        }

        return ApkSummary(
            appName = appName,
            packageName = info.packageName,
            versionName = info.versionName,
            versionCode = versionCode,
            minSdk = minSdk,
            targetSdk = targetSdk,
            appIcon = iconBitmap,
            riskScore = calculatedScore,
            riskTier = riskTier,
            warnings = warnings,
            totalActivities = activities.size,
            totalServices = services.size,
            totalReceivers = receivers.size,
            totalProviders = providers.size,
            exportedComponentsCount = exportedCount,
            permissions = findings,
        )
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

        return signatures.isNotEmpty() && try {
            val factory = CertificateFactory.getInstance("X.509")
            signatures.any { sig ->
                val cert = factory.generateCertificate(
                    ByteArrayInputStream(sig.toByteArray()),
                ) as? X509Certificate
                val subject = cert?.subjectX500Principal?.name ?: ""
                subject.contains("CN=Android Debug", ignoreCase = true)
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun classify(full: String): PermissionFinding {
        val short = full.removePrefix(PREFIX)

        AppLocalization.highRiskSpecs[short]?.let { (title, category, simpleMeaning, possibleDamage) ->
            return PermissionFinding(
                fullName = full,
                shortName = short,
                level = PermLevel.HIGH_RISK,
                title = title,
                category = category,
                simpleMeaning = simpleMeaning,
                possibleDamage = possibleDamage,
            )
        }

        AppLocalization.dangerousSpecs[short]?.let { (title, category, simpleMeaning, possibleDamage) ->
            return PermissionFinding(
                fullName = full,
                shortName = short,
                level = PermLevel.DANGEROUS,
                title = title,
                category = category,
                simpleMeaning = simpleMeaning,
                possibleDamage = possibleDamage,
            )
        }

        AppLocalization.findNormalSpec(full, short)?.let { (title, category, simpleMeaning, possibleDamage) ->
            return PermissionFinding(
                fullName = full,
                shortName = short,
                level = PermLevel.NORMAL,
                title = title,
                category = category,
                simpleMeaning = simpleMeaning,
                possibleDamage = possibleDamage,
            )
        }

        return PermissionFinding(
            fullName = full,
            shortName = short,
            level = PermLevel.NORMAL,
            title = null,
            category = null,
            simpleMeaning = null,
            possibleDamage = null,
        )
    }
}
