package com.example.apkshield

import java.util.Locale

enum class GroundTruthLabel {
    BENIGN,
    MALICIOUS
}

data class BenchmarkSampleSpec(
    val name: String,
    val groundTruth: GroundTruthLabel,
    val appCategory: AppCategory = AppCategory.GENERAL,
    val description: BilingualText,
    val requestedPermissions: List<String>,
    val isDebuggable: Boolean = false,
    val usesCleartextTraffic: Boolean = false,
    val allowBackup: Boolean = false,
    val signedWithDebugKey: Boolean = false,
    val targetSdk: Int = 34,
    val exportedComponentsCount: Int = 1,
    val manifestSignals: List<String> = emptyList(),
    val dexMethods: List<String> = emptyList(),
    val dexStrings: List<String> = emptyList(),
    val dexClasses: List<String> = emptyList()
)

data class RealApkSampleInput(
    val name: String,
    val groundTruth: GroundTruthLabel,
    val summary: ApkSummary
)

data class BenchmarkSampleResult(
    val name: String,
    val groundTruth: GroundTruthLabel,
    val predictedLabel: GroundTruthLabel,
    val computedScore: Int,
    val riskTier: RiskTier,
    val breakdown: RiskScoreBreakdown,
    val isCorrect: Boolean,
    val description: BilingualText
)

data class BenchmarkReport(
    val threshold: Int,
    val totalSamples: Int,
    val benignCount: Int,
    val maliciousCount: Int,
    val truePositives: Int,
    val trueNegatives: Int,
    val falsePositives: Int,
    val falseNegatives: Int,
    val accuracy: Double,
    val precision: Double,
    val recall: Double,
    val specificity: Double,
    val f1Score: Double,
    val avgBenignScore: Double,
    val avgMaliciousScore: Double,
    val results: List<BenchmarkSampleResult>
)

object BenchmarkValidator {

    const val DEFAULT_MALICIOUS_THRESHOLD = 45

    private val defaultDataset: List<BenchmarkSampleSpec> = listOf(
        // --- 10 Labelled Benign APKs ---
        BenchmarkSampleSpec(
            name = "Simple Calculator",
            groundTruth = GroundTruthLabel.BENIGN,
            appCategory = AppCategory.UTILITY,
            description = BilingualText(
                "Offline math calculator with vibration feedback only and clean DEX bytecode.",
                "ಆಫ್‌ಲೈನ್ ಕ್ಯಾಲ್ಕುಲೇಟರ್ ಆ್ಯಪ್, ಕೇವಲ ವೈಬ್ರೇಶನ್ ಅನುಮತಿ ಮತ್ತು ಶುದ್ಧ DEX ಕೋಡ್."
            ),
            requestedPermissions = listOf("android.permission.VIBRATE"),
            targetSdk = 34,
            exportedComponentsCount = 1
        ),
        BenchmarkSampleSpec(
            name = "Offline Notes",
            groundTruth = GroundTruthLabel.BENIGN,
            appCategory = AppCategory.UTILITY,
            description = BilingualText(
                "Local notepad that saves notes on device without internet or hidden APIs.",
                "ಇಂಟರ್ನೆಟ್ ಅಥವಾ ಗುಪ್ತ API ಇಲ್ಲದೆ ಫೋನ್‌ನಲ್ಲೇ ನೋಟ್ಸ್ ಉಳಿಸುವ ಆ್ಯಪ್."
            ),
            requestedPermissions = listOf("android.permission.POST_NOTIFICATIONS"),
            targetSdk = 34,
            exportedComponentsCount = 1
        ),
        BenchmarkSampleSpec(
            name = "Weather Forecast",
            groundTruth = GroundTruthLabel.BENIGN,
            appCategory = AppCategory.LOCATION_TRAVEL,
            description = BilingualText(
                "Checks local weather using approximate location and HTTPS network calls.",
                "ಹವಾಮಾನ ತಿಳಿಯಲು ಅಂದಾಜು ಸ್ಥಳ ಮತ್ತು ಸುರಕ್ಷಿತ ಇಂಟರ್ನೆಟ್ ಬಳಸುತ್ತದೆ."
            ),
            requestedPermissions = listOf(
                "android.permission.INTERNET",
                "android.permission.ACCESS_NETWORK_STATE",
                "android.permission.ACCESS_COARSE_LOCATION"
            ),
            allowBackup = true,
            targetSdk = 34,
            exportedComponentsCount = 2,
            dexMethods = listOf("Lokhttp3/OkHttpClient;->newCall")
        ),
        BenchmarkSampleSpec(
            name = "QR Code Scanner",
            groundTruth = GroundTruthLabel.BENIGN,
            appCategory = AppCategory.MEDIA_CAMERA,
            description = BilingualText(
                "Uses camera and vibration solely to scan QR codes offline.",
                "ಕ್ಯೂಆರ್ ಕೋಡ್ ಸ್ಕ್ಯಾನ್ ಮಾಡಲು ಕ್ಯಾಮೆರಾ ಮತ್ತು ವೈಬ್ರೇಶನ್ ಬಳಸುತ್ತದೆ."
            ),
            requestedPermissions = listOf(
                "android.permission.CAMERA",
                "android.permission.VIBRATE"
            ),
            targetSdk = 34,
            exportedComponentsCount = 1
        ),
        BenchmarkSampleSpec(
            name = "PDF Document Reader",
            groundTruth = GroundTruthLabel.BENIGN,
            appCategory = AppCategory.UTILITY,
            description = BilingualText(
                "Reads documents you open in the viewer with media read access.",
                "ನೀವು ತೆರೆಯುವ ಪಿಡಿಎಫ್ ದಾಖಲೆಗಳನ್ನು ಓದಲು ಬಳಸುತ್ತದೆ."
            ),
            requestedPermissions = listOf(
                "android.permission.READ_EXTERNAL_STORAGE",
                "android.permission.WAKE_LOCK"
            ),
            targetSdk = 33,
            exportedComponentsCount = 2
        ),
        BenchmarkSampleSpec(
            name = "Morning Alarm Clock",
            groundTruth = GroundTruthLabel.BENIGN,
            appCategory = AppCategory.UTILITY,
            description = BilingualText(
                "Plays alarm sound and wakes screen at scheduled times.",
                "ನಿಗದಿತ ಸಮಯಕ್ಕೆ ಅಲಾರಾಂ ಶಬ್ದ ಮಾಡಲು ಬಳಸುವ ಆ್ಯಪ್."
            ),
            requestedPermissions = listOf(
                "android.permission.WAKE_LOCK",
                "android.permission.VIBRATE",
                "android.permission.FOREGROUND_SERVICE",
                "android.permission.POST_NOTIFICATIONS"
            ),
            targetSdk = 34,
            exportedComponentsCount = 2
        ),
        BenchmarkSampleSpec(
            name = "Music Player",
            groundTruth = GroundTruthLabel.BENIGN,
            appCategory = AppCategory.MEDIA_CAMERA,
            description = BilingualText(
                "Plays local audio files and pairs with Bluetooth speakers.",
                "ಫೋನ್‌ನಲ್ಲಿರುವ ಹಾಡುಗಳನ್ನು ಬ್ಲೂಟೂತ್ ಸ್ಪೀಕರ್ ಮೂಲಕ ಕೇಳಲು ಬಳಸುತ್ತದೆ."
            ),
            requestedPermissions = listOf(
                "android.permission.READ_MEDIA_AUDIO",
                "android.permission.BLUETOOTH_CONNECT",
                "android.permission.FOREGROUND_SERVICE"
            ),
            allowBackup = true,
            targetSdk = 34,
            exportedComponentsCount = 2
        ),
        BenchmarkSampleSpec(
            name = "Step Counter & Fitness",
            groundTruth = GroundTruthLabel.BENIGN,
            appCategory = AppCategory.LOCATION_TRAVEL,
            description = BilingualText(
                "Counts walking steps and optionally maps outdoor runs.",
                "ನಡಿಗೆ ಹೆಜ್ಜೆಗಳನ್ನು ಎಣಿಸಲು ಮತ್ತು ಓಟದ ದಾರಿ ಗುರುತಿಸಲು ಬಳಸುತ್ತದೆ."
            ),
            requestedPermissions = listOf(
                "android.permission.ACTIVITY_RECOGNITION",
                "android.permission.ACCESS_FINE_LOCATION",
                "android.permission.INTERNET"
            ),
            targetSdk = 34,
            exportedComponentsCount = 1
        ),
        BenchmarkSampleSpec(
            name = "Local Grocery Catalog",
            groundTruth = GroundTruthLabel.BENIGN,
            appCategory = AppCategory.GENERAL,
            description = BilingualText(
                "Browses nearby store items and shows push notifications.",
                "ಹತ್ತಿರದ ಅಂಗಡಿಯ ವಸ್ತುಗಳನ್ನು ತೋರಿಸುವ ಸಾಮಾನ್ಯ ಶಾಪಿಂಗ್ ಆ್ಯಪ್."
            ),
            requestedPermissions = listOf(
                "android.permission.INTERNET",
                "android.permission.ACCESS_NETWORK_STATE",
                "android.permission.ACCESS_COARSE_LOCATION",
                "android.permission.POST_NOTIFICATIONS"
            ),
            allowBackup = true,
            targetSdk = 34,
            exportedComponentsCount = 3
        ),
        BenchmarkSampleSpec(
            name = "Camera & Photo Editor",
            groundTruth = GroundTruthLabel.BENIGN,
            appCategory = AppCategory.MEDIA_CAMERA,
            description = BilingualText(
                "Takes photos and saves edited pictures to your gallery.",
                "ಫೋಟೋ ತೆಗೆದು ಎಡಿಟ್ ಮಾಡಿ ಗ್ಯಾಲರಿಯಲ್ಲಿ ಉಳಿಸುವ ಆ್ಯಪ್."
            ),
            requestedPermissions = listOf(
                "android.permission.CAMERA",
                "android.permission.READ_MEDIA_IMAGES",
                "android.permission.WRITE_EXTERNAL_STORAGE"
            ),
            allowBackup = true,
            targetSdk = 33,
            exportedComponentsCount = 2
        ),

        // --- 10 Labelled Malicious APKs ---
        BenchmarkSampleSpec(
            name = "Fake Bank OTP Stealer",
            groundTruth = GroundTruthLabel.MALICIOUS,
            appCategory = AppCategory.FINANCE,
            description = BilingualText(
                "Reads/sends SMS OTPs via SmsManager, queries SMS DB over HTTP, and uses a debug key.",
                "SmsManager ಮೂಲಕ ಬ್ಯಾಂಕ್ ಓಟಿಪಿ ಎಸ್‌ಎಂಎಸ್ ಕದಿಯುವ ಮತ್ತು ಅಸುರಕ್ಷಿತ HTTP ಬಳಸುವ ನಕಲಿ ಆ್ಯಪ್."
            ),
            requestedPermissions = listOf(
                "android.permission.READ_SMS",
                "android.permission.RECEIVE_SMS",
                "android.permission.SEND_SMS",
                "android.permission.INTERNET",
                "android.permission.RECEIVE_BOOT_COMPLETED"
            ),
            usesCleartextTraffic = true,
            signedWithDebugKey = true,
            targetSdk = 29,
            exportedComponentsCount = 4,
            manifestSignals = listOf("android.provider.Telephony.SMS_RECEIVED"),
            dexMethods = listOf(
                "Landroid/telephony/SmsManager;->sendTextMessage",
                "Landroid/content/ContentResolver;->query",
                "Ljava/net/HttpURLConnection;->connect"
            ),
            dexStrings = listOf("content://sms/inbox")
        ),
        BenchmarkSampleSpec(
            name = "Modded Chat Spyware",
            groundTruth = GroundTruthLabel.MALICIOUS,
            appCategory = AppCategory.COMMUNICATION,
            description = BilingualText(
                "Re-signed modded app that steals IMEI/SMS/mic/camera and loads dynamic DEX code.",
                "ನಕಲಿ ಕೀ ಬಳಸಿದ ಆ್ಯಪ್; IMEI, ಸಂದೇಶ, ಮೈಕ್ ಕದಿಯುತ್ತದೆ ಮತ್ತು ಗುಪ್ತ DEX ಲೋಡ್ ಮಾಡುತ್ತದೆ."
            ),
            requestedPermissions = listOf(
                "android.permission.READ_SMS",
                "android.permission.READ_CONTACTS",
                "android.permission.RECORD_AUDIO",
                "android.permission.CAMERA",
                "android.permission.RECEIVE_BOOT_COMPLETED",
                "android.permission.INTERNET"
            ),
            signedWithDebugKey = true,
            targetSdk = 28,
            exportedComponentsCount = 5,
            dexMethods = listOf(
                "Landroid/telephony/TelephonyManager;->getImei",
                "Lokhttp3/OkHttpClient;->newCall",
                "Ldalvik/system/DexClassLoader;-><init>"
            )
        ),
        BenchmarkSampleSpec(
            name = "Screen Overlay Trojan",
            groundTruth = GroundTruthLabel.MALICIOUS,
            appCategory = AppCategory.FINANCE,
            description = BilingualText(
                "Abuses Accessibility auto-click + screen overlays over banking apps.",
                "ಬ್ಯಾಂಕ್ ಆ್ಯಪ್ ತೆರೆದಾಗ ಅದರ ಮೇಲೆ ನಕಲಿ ಪರದೆ ತೋರಿಸಿ ಸ್ವಯಂ ಕ್ಲಿಕ್ ಮಾಡುವ ಟ್ರೋಜನ್."
            ),
            requestedPermissions = listOf(
                "android.permission.SYSTEM_ALERT_WINDOW",
                "android.permission.BIND_ACCESSIBILITY_SERVICE",
                "android.permission.PACKAGE_USAGE_STATS",
                "android.permission.INTERNET"
            ),
            usesCleartextTraffic = true,
            targetSdk = 30,
            exportedComponentsCount = 4,
            dexMethods = listOf(
                "Landroid/accessibilityservice/AccessibilityService;->performGlobalAction",
                "Ldalvik/system/InMemoryDexClassLoader;-><init>"
            )
        ),
        BenchmarkSampleSpec(
            name = "Stalkerware GPS Tracker",
            groundTruth = GroundTruthLabel.MALICIOUS,
            appCategory = AppCategory.LOCATION_TRAVEL,
            description = BilingualText(
                "Unnecessarily accesses call logs & mic, exfiltrates SIM ID, and checks for debuggers.",
                "ಅನಗತ್ಯವಾಗಿ ಕರೆ ಪಟ್ಟಿ ಮತ್ತು ಮೈಕ್ ಬಳಸಿ SIM ಮಾಹಿತಿ ಕಳುಹಿಸುವ ಗೂಢಚರ್ಯೆ ಆ್ಯಪ್."
            ),
            requestedPermissions = listOf(
                "android.permission.ACCESS_BACKGROUND_LOCATION",
                "android.permission.RECORD_AUDIO",
                "android.permission.READ_CALL_LOG",
                "android.permission.RECEIVE_BOOT_COMPLETED",
                "android.permission.INTERNET"
            ),
            isDebuggable = true,
            targetSdk = 29,
            exportedComponentsCount = 3,
            dexMethods = listOf(
                "Landroid/telephony/TelephonyManager;->getSubscriberId",
                "Ljava/net/URL;->openConnection",
                "Landroid/os/Debug;->isDebuggerConnected"
            )
        ),
        BenchmarkSampleSpec(
            name = "Dropper App Installer",
            groundTruth = GroundTruthLabel.MALICIOUS,
            appCategory = AppCategory.UTILITY,
            description = BilingualText(
                "Disguised as utility; uses PackageInstaller + DexClassLoader to drop hidden malware.",
                "ಸಾಮಾನ್ಯ ಆ್ಯಪ್‌ನಂತೆ ನಟಿಸಿ PackageInstaller ಮತ್ತು DexClassLoader ಮೂಲಕ ವೈರಸ್ ಇನ್‌ಸ್ಟಾಲ್ ಮಾಡುತ್ತದೆ."
            ),
            requestedPermissions = listOf(
                "android.permission.REQUEST_INSTALL_PACKAGES",
                "android.permission.MANAGE_EXTERNAL_STORAGE",
                "android.permission.QUERY_ALL_PACKAGES",
                "android.permission.INTERNET"
            ),
            signedWithDebugKey = true,
            targetSdk = 30,
            exportedComponentsCount = 4,
            dexMethods = listOf(
                "Landroid/content/pm/PackageInstaller;->createSession",
                "Ldalvik/system/DexClassLoader;-><init>"
            )
        ),
        BenchmarkSampleSpec(
            name = "SMS Phishing Forwarder",
            groundTruth = GroundTruthLabel.MALICIOUS,
            appCategory = AppCategory.UTILITY,
            description = BilingualText(
                "Utility app unnecessarily requesting SMS; forwards OTPs and contacts via SmsManager/HTTP.",
                "ಉಪಯುಕ್ತ ಆ್ಯಪ್ ಆಗಿದ್ದರೂ ಅನಗತ್ಯವಾಗಿ ಎಸ್‌ಎಂಎಸ್ ಕೇಳಿ ಹ್ಯಾಕರ್‌ಗೆ ರವಾನಿಸುತ್ತದೆ."
            ),
            requestedPermissions = listOf(
                "android.permission.RECEIVE_SMS",
                "android.permission.READ_SMS",
                "android.permission.SEND_SMS",
                "android.permission.READ_CONTACTS",
                "android.permission.INTERNET"
            ),
            usesCleartextTraffic = true,
            targetSdk = 28,
            exportedComponentsCount = 3,
            dexMethods = listOf(
                "Landroid/telephony/SmsManager;->sendMultipartTextMessage",
                "Landroid/content/ContentResolver;->query",
                "Ljava/net/HttpURLConnection;->getInputStream"
            ),
            dexStrings = listOf("content://sms", "com.android.contacts")
        ),
        BenchmarkSampleSpec(
            name = "Ransomware File Locker",
            groundTruth = GroundTruthLabel.MALICIOUS,
            appCategory = AppCategory.UTILITY,
            description = BilingualText(
                "Combines unnecessary Device Admin lock/wipe APIs, root shell exec, and screen overlay.",
                "ಅನಗತ್ಯ Device Admin ಲಾಕ್/ಅಳಿಸುವ API, ರೂಟ್ ಶೆಲ್ ಮತ್ತು ಪರದೆ ಓವರ್‌ಲೇ ಬಳಸುವ ರಾನ್ಸಮ್‌ವೇರ್."
            ),
            requestedPermissions = listOf(
                "android.permission.MANAGE_EXTERNAL_STORAGE",
                "android.permission.BIND_DEVICE_ADMIN",
                "android.permission.SYSTEM_ALERT_WINDOW",
                "android.permission.INTERNET"
            ),
            signedWithDebugKey = true,
            targetSdk = 31,
            exportedComponentsCount = 2,
            manifestSignals = listOf("android.app.action.DEVICE_ADMIN_ENABLED"),
            dexMethods = listOf(
                "Landroid/app/admin/DevicePolicyManager;->lockNow",
                "Landroid/app/admin/DevicePolicyManager;->wipeData",
                "Ljava/lang/Runtime;->exec"
            ),
            dexStrings = listOf("/system/bin/su")
        ),
        BenchmarkSampleSpec(
            name = "Call Log Harvester",
            groundTruth = GroundTruthLabel.MALICIOUS,
            appCategory = AppCategory.GENERAL,
            description = BilingualText(
                "Uses reflection + Base64 obfuscation to exfiltrate call history and contacts online.",
                "Reflection ಮತ್ತು Base64 ಮರೆಮಾಚುವಿಕೆ ಬಳಸಿ ಕರೆ ಇತಿಹಾಸ ಮತ್ತು ಸಂಪರ್ಕಗಳನ್ನು ಕದಿಯುತ್ತದೆ."
            ),
            requestedPermissions = listOf(
                "android.permission.READ_CALL_LOG",
                "android.permission.WRITE_CALL_LOG",
                "android.permission.PROCESS_OUTGOING_CALLS",
                "android.permission.READ_CONTACTS",
                "android.permission.RECEIVE_BOOT_COMPLETED",
                "android.permission.INTERNET"
            ),
            usesCleartextTraffic = true,
            targetSdk = 31,
            exportedComponentsCount = 4,
            dexMethods = listOf(
                "Landroid/content/ContentResolver;->query",
                "Lokhttp3/OkHttpClient;->newCall",
                "Ljava/lang/Class;->forName",
                "Ljava/lang/reflect/Method;->invoke",
                "Landroid/util/Base64;->decode"
            ),
            dexStrings = listOf("content://call_log/calls")
        ),
        BenchmarkSampleSpec(
            name = "Adware Pop-up Hijacker",
            groundTruth = GroundTruthLabel.MALICIOUS,
            appCategory = AppCategory.GENERAL,
            description = BilingualText(
                "Tracks app launches, reads clipboard, loads hidden code, and forces pop-up ads.",
                "ಕ್ಲಿಪ್‌ಬೋರ್ಡ್ ಓದಿ, ಗುಪ್ತ ಕೋಡ್ ಲೋಡ್ ಮಾಡಿ ಪರದೆಯ ಮೇಲೆ ಜಾಹೀರಾತು ಪಾಪ್-ಅಪ್ ತೋರಿಸುತ್ತದೆ."
            ),
            requestedPermissions = listOf(
                "android.permission.SYSTEM_ALERT_WINDOW",
                "android.permission.RECEIVE_BOOT_COMPLETED",
                "android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS",
                "android.permission.PACKAGE_USAGE_STATS",
                "android.permission.INTERNET"
            ),
            usesCleartextTraffic = true,
            targetSdk = 31,
            exportedComponentsCount = 12,
            dexMethods = listOf(
                "Landroid/content/ClipboardManager;->getPrimaryClip",
                "Ldalvik/system/DexClassLoader;-><init>"
            )
        ),
        BenchmarkSampleSpec(
            name = "Tampered Payment Clone",
            groundTruth = GroundTruthLabel.MALICIOUS,
            appCategory = AppCategory.FINANCE,
            description = BilingualText(
                "Debug-signed clone requesting SMS, overlay, root shell execution, and dynamic DEX loading.",
                "ನಕಲಿ ಪಾವತಿ ಆ್ಯಪ್ ಕ್ಲೋನ್; ಎಸ್‌ಎಂಎಸ್, ಓವರ್‌ಲೇ, ರೂಟ್ ಶೆಲ್ ಮತ್ತು ಗುಪ್ತ DEX ಕೋಡ್ ಹೊಂದಿದೆ."
            ),
            requestedPermissions = listOf(
                "android.permission.READ_SMS",
                "android.permission.SYSTEM_ALERT_WINDOW",
                "android.permission.QUERY_ALL_PACKAGES",
                "android.permission.INTERNET"
            ),
            isDebuggable = true,
            signedWithDebugKey = true,
            targetSdk = 31,
            exportedComponentsCount = 6,
            dexMethods = listOf(
                "Ljava/lang/Runtime;->exec",
                "Ldalvik/system/DexClassLoader;-><init>"
            ),
            dexStrings = listOf("/system/xbin/su")
        )
    )

    fun runDefaultBenchmark(
        maliciousThreshold: Int = DEFAULT_MALICIOUS_THRESHOLD
    ): BenchmarkReport = evaluate(defaultDataset, maliciousThreshold)

    fun evaluate(
        samples: List<BenchmarkSampleSpec>,
        maliciousThreshold: Int = DEFAULT_MALICIOUS_THRESHOLD
    ): BenchmarkReport {
        val results = samples.map { spec ->
            val dexResult = DexBytecodeAnalyzer.analyzeSignals(
                dexFilesCount = 1,
                classDescriptors = spec.dexClasses,
                methodSignatures = spec.dexMethods,
                strings = spec.dexStrings
            )
            val analysis = PermissionAnalyzer.analyzeSignals(
                requestedPermissions = spec.requestedPermissions,
                appCategory = spec.appCategory,
                isDebuggable = spec.isDebuggable,
                usesCleartextTraffic = spec.usesCleartextTraffic,
                allowBackup = spec.allowBackup,
                signedWithDebugKey = spec.signedWithDebugKey,
                targetSdk = spec.targetSdk,
                exportedComponentsCount = spec.exportedComponentsCount,
                manifestSignals = spec.manifestSignals,
                dexAnalysis = dexResult
            )
            val predicted = if (analysis.riskScore >= maliciousThreshold) {
                GroundTruthLabel.MALICIOUS
            } else {
                GroundTruthLabel.BENIGN
            }
            BenchmarkSampleResult(
                name = spec.name,
                groundTruth = spec.groundTruth,
                predictedLabel = predicted,
                computedScore = analysis.riskScore,
                riskTier = analysis.riskTier,
                breakdown = analysis.diagnosis.breakdown,
                isCorrect = predicted == spec.groundTruth,
                description = spec.description
            )
        }
        return buildReport(results, maliciousThreshold)
    }

    fun evaluateRealApks(
        samples: List<RealApkSampleInput>,
        maliciousThreshold: Int = DEFAULT_MALICIOUS_THRESHOLD
    ): BenchmarkReport {
        val results = samples.map { item ->
            val predicted = if (item.summary.riskScore >= maliciousThreshold) {
                GroundTruthLabel.MALICIOUS
            } else {
                GroundTruthLabel.BENIGN
            }
            BenchmarkSampleResult(
                name = item.summary.appName ?: item.name,
                groundTruth = item.groundTruth,
                predictedLabel = predicted,
                computedScore = item.summary.riskScore,
                riskTier = item.summary.riskTier,
                breakdown = item.summary.diagnosis.breakdown,
                isCorrect = predicted == item.groundTruth,
                description = BilingualText(
                    "${item.summary.packageName} • ${item.summary.permissions.size} permissions, ${item.summary.dexAnalysis.findings.size} DEX patterns",
                    "${item.summary.packageName} • ${item.summary.permissions.size} ಅನುಮತಿಗಳು, ${item.summary.dexAnalysis.findings.size} DEX ಪತ್ತೆ"
                )
            )
        }
        return buildReport(results, maliciousThreshold)
    }

    private fun buildReport(
        results: List<BenchmarkSampleResult>,
        maliciousThreshold: Int
    ): BenchmarkReport {
        val tp = results.count {
            it.groundTruth == GroundTruthLabel.MALICIOUS && it.predictedLabel == GroundTruthLabel.MALICIOUS
        }
        val tn = results.count {
            it.groundTruth == GroundTruthLabel.BENIGN && it.predictedLabel == GroundTruthLabel.BENIGN
        }
        val fp = results.count {
            it.groundTruth == GroundTruthLabel.BENIGN && it.predictedLabel == GroundTruthLabel.MALICIOUS
        }
        val fn = results.count {
            it.groundTruth == GroundTruthLabel.MALICIOUS && it.predictedLabel == GroundTruthLabel.BENIGN
        }

        val total = results.size
        val benignResults = results.filter { it.groundTruth == GroundTruthLabel.BENIGN }
        val maliciousResults = results.filter { it.groundTruth == GroundTruthLabel.MALICIOUS }

        val accuracy = if (total > 0) (tp + tn).toDouble() / total else 0.0
        val precision = if (tp + fp > 0) tp.toDouble() / (tp + fp) else 0.0
        val recall = if (tp + fn > 0) tp.toDouble() / (tp + fn) else 0.0
        val specificity = if (tn + fp > 0) tn.toDouble() / (tn + fp) else 0.0
        val f1Score = if (precision + recall > 0.0) {
            2.0 * precision * recall / (precision + recall)
        } else {
            0.0
        }

        val avgBenign = if (benignResults.isNotEmpty()) {
            benignResults.map { it.computedScore }.average()
        } else {
            0.0
        }
        val avgMalicious = if (maliciousResults.isNotEmpty()) {
            maliciousResults.map { it.computedScore }.average()
        } else {
            0.0
        }

        return BenchmarkReport(
            threshold = maliciousThreshold,
            totalSamples = total,
            benignCount = benignResults.size,
            maliciousCount = maliciousResults.size,
            truePositives = tp,
            trueNegatives = tn,
            falsePositives = fp,
            falseNegatives = fn,
            accuracy = accuracy,
            precision = precision,
            recall = recall,
            specificity = specificity,
            f1Score = f1Score,
            avgBenignScore = avgBenign,
            avgMaliciousScore = avgMalicious,
            results = results
        )
    }

    fun formatPercent(value: Double): String =
        String.format(Locale.US, "%.1f%%", value * 100.0)

    fun formatScore(value: Double): String =
        String.format(Locale.US, "%.1f", value)
}
