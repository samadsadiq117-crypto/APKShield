package com.example.apkshield

enum class AppLanguage(val code: String, val toggleLabel: String) {
    ENGLISH("en", "EN"),
    KANNADA("kn", "ಕನ್ನಡ")
}

data class BilingualText(
    val en: String,
    val kn: String
) {
    fun get(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> en
        AppLanguage.KANNADA -> kn
    }
}

data class PermissionTextSpec(
    val title: BilingualText,
    val category: BilingualText,
    val simpleMeaning: BilingualText,
    val possibleDamage: BilingualText
)

data class AppUiStrings(
    val appName: String,
    val appTagline: String,
    val switchToLightLabel: String,
    val switchToDarkLabel: String,
    val emptyTitle: String,
    val emptyDescription: String,
    val selectApkButton: String,
    val scanningText: String,
    val rescanButton: String,
    val errorReadFile: String,
    val errorInvalidApk: String,
    val threatAssessmentTitle: String,
    val threatScoreBasis: String,
    val riskGradeLow: String,
    val riskAdviceLow: String,
    val riskGradeModerate: String,
    val riskAdviceModerate: String,
    val riskGradeHigh: String,
    val riskAdviceHigh: String,
    val riskGradeCritical: String,
    val riskAdviceCritical: String,
    val codeWarningsTitle: String,
    val appStructureTitle: String,
    val statActivities: String,
    val statServices: String,
    val statReceivers: String,
    val statExported: String,
    val permissionsSectionTitle: String,
    val searchPlaceholder: String,
    val filterAll: String,
    val filterUnnecessary: String,
    val filterHighRisk: String,
    val filterDangerous: String,
    val filterNormal: String,
    val badgeUnnecessary: String,
    val badgeHighRisk: String,
    val badgeDangerous: String,
    val badgeNormal: String,
    val whyUnnecessaryLabel: String,
    val appCategoryLabel: String,
    val changeCategoryHint: String,
    val noMatchingPermissions: String,
    val whatItDoesLabel: String,
    val possibleDamageLabel: String,
    val safeImpactLabel: String,
    val versionLabel: String,
    val targetSdkLabel: String,
    val scoreOutOf: String,
    val unknownApp: String,
    val unknownVersion: String,
    val customPermTitle: String,
    val customPermCategory: String,
    val customPermMeaning: String,
    val customPermDamage: String,
    // Simple Diagnosis & Progressive Disclosure Strings
    val recommendationsTitle: String,
    val priorityActionRequired: String,
    val priorityBeCareful: String,
    val priorityAllGood: String,
    val shareReportButton: String,
    val exploreDetailsTitle: String,
    val menuPermissionsTitle: String,
    val menuPermissionsEmptySubtitle: String,
    val menuCodeBehaviorTitle: String,
    val menuCodeBehaviorClean: String,
    val menuSafetyChecksTitle: String,
    val menuSafetyChecksClean: String,
    val menuBenchmarkTitle: String,
    val menuBenchmarkSubtitle: String,
    val backButton: String,
    val tapCardForTechHint: String,
    val tapCardOpenTechPrompt: String,
    val tapCardHideTechPrompt: String,
    val technicalCodeLabel: String,
    val androidOsDescriptionLabel: String,
    val protectionLevelLabel: String,
    val permissionWeightLabel: String,
    val overviewStatUnnecessary: String,
    val overviewStatSensitive: String,
    val overviewStatCodeAlerts: String,
    val contextCheckSummaryPrefix: String,
    val changeLabel: String,
    val doneLabel: String,
    val codeBehaviorSectionTitle: String,
    val dexCategoryExfiltration: String,
    val dexCategoryPrivilege: String,
    val dexCategoryObfuscation: String,
    val dexMatchedApisLabel: String,
    val dexRuleIdLabel: String,
    val noDexIssuesTitle: String,
    val noDexIssuesSubtitle: String,
    val dexStatsTitle: String,
    val dexFilesScannedLabel: String,
    val dexClassesScannedLabel: String,
    val dexMethodsScannedLabel: String,
    val dexObfuscatedRatioLabel: String,
    val scoreBreakdownTitle: String,
    val scoreWeightPermissions: String,
    val scoreWeightDex: String,
    val scoreWeightFlaws: String,
    val riskyCombosTitle: String,
    val noWarningsTitle: String,
    val noWarningsSubtitle: String,
    val showTechnicalAppInfo: String,
    val hideTechnicalAppInfo: String,
    val technicalAppInfoTitle: String,
    val packageIdLabel: String,
    val minSdkLabel: String,
    val versionCodeLabel: String,
    val sha256Label: String,
    val signingCertLabel: String,
    val signingDebugValue: String,
    val signingReleaseValue: String,
    val manifestFlagsLabel: String,
    val manifestSignalsTitle: String,
    val noneDetectedLabel: String,
    // Benchmark Accuracy Validator Strings
    val benchmarkHomeButton: String,
    val benchmarkTitle: String,
    val benchmarkPlainIntro: String,
    val benchmarkRunning: String,
    val benchmarkCorrectLabel: String,
    val benchmarkSafePassedLabel: String,
    val benchmarkHarmfulCaughtLabel: String,
    val showTechnicalMetrics: String,
    val hideTechnicalMetrics: String,
    val benchmarkMetricsTitle: String,
    val benchmarkAccuracyLabel: String,
    val benchmarkPrecisionLabel: String,
    val benchmarkRecallLabel: String,
    val benchmarkF1Label: String,
    val benchmarkConfusionTitle: String,
    val benchmarkAvgScoresTitle: String,
    val benchmarkSamplesTitle: String,
    val benchmarkActualSafe: String,
    val benchmarkActualHarmful: String,
    val benchmarkPredictedSafe: String,
    val benchmarkPredictedHarmful: String,
    val realApkBenchmarkTitle: String,
    val realApkBenchmarkHint: String,
    val pickBenignApksButton: String,
    val pickMaliciousApksButton: String,
    val runRealApkBenchmarkButton: String,
    val clearRealApksButton: String,
    val realApkRunningText: String,
    val realApkSelectedSummary: String,
    val downloadReportButton: String,
    val downloadingReportText: String,
    val reportSavedPrefix: String,
    val openReportButton: String,
    val reportSaveFailedText: String
)

object AppLocalization {

    private val englishStrings = AppUiStrings(
        appName = "APKShield",
        appTagline = "Simple Security Check Before You Install",
        switchToLightLabel = "Light",
        switchToDarkLabel = "Dark",
        emptyTitle = "Check Any APK Before Installing",
        emptyDescription = "Find out in plain English if an app file is safe, what personal info it wants to access, and what you should do before installing.",
        selectApkButton = "Choose APK File to Check",
        scanningText = "Checking APK for risks...",
        rescanButton = "Check Another",
        errorReadFile = "Could not read the selected file. Please try again.",
        errorInvalidApk = "This file is not a valid Android APK package.",
        threatAssessmentTitle = "Safety Report",
        threatScoreBasis = "Risk score from 0 (safest) to 100 (highest risk)",
        riskGradeLow = "Safe",
        riskAdviceLow = "This app asks for minimal permissions and shows no major security flaws.",
        riskGradeModerate = "Be Careful",
        riskAdviceModerate = "This app accesses some personal data. Install only if you actually need those features.",
        riskGradeHigh = "Unsafe",
        riskAdviceHigh = "Can access sensitive data or control parts of your phone. Think twice before installing.",
        riskGradeCritical = "High Danger",
        riskAdviceCritical = "High chance of spying, fraud, or data theft! Do NOT install unless you fully trust the sender.",
        codeWarningsTitle = "Security & Build Warnings",
        appStructureTitle = "App Parts & Open Entry Points",
        statActivities = "Screens",
        statServices = "Background",
        statReceivers = "Triggers",
        statExported = "Open Doors",
        permissionsSectionTitle = "What This App Can Access",
        searchPlaceholder = "Search permissions or risks...",
        filterAll = "All",
        filterUnnecessary = "Unnecessary",
        filterHighRisk = "High Danger",
        filterDangerous = "Sensitive",
        filterNormal = "Basic",
        badgeUnnecessary = "Unnecessary",
        badgeHighRisk = "High Danger",
        badgeDangerous = "Sensitive",
        badgeNormal = "Basic",
        whyUnnecessaryLabel = "Why it seems unnecessary:",
        appCategoryLabel = "App Type:",
        changeCategoryHint = "Tap a category to test context check:",
        noMatchingPermissions = "No permissions match your search or filter.",
        whatItDoesLabel = "What it can do:",
        possibleDamageLabel = "Possible risk:",
        safeImpactLabel = "Safety note:",
        versionLabel = "Version",
        targetSdkLabel = "Android Target",
        scoreOutOf = "/100",
        unknownApp = "Unknown App",
        unknownVersion = "Unknown",
        customPermTitle = "Internal App Feature",
        customPermCategory = "App Feature",
        customPermMeaning = "Used inside the app to run its own features safely.",
        customPermDamage = "Safe — does not read your personal files, messages, or location.",
        recommendationsTitle = "What You Should Do",
        priorityActionRequired = "Action Needed",
        priorityBeCareful = "Be Careful",
        priorityAllGood = "All Good",
        shareReportButton = "Share Diagnosis Report",
        exploreDetailsTitle = "See More Details",
        menuPermissionsTitle = "What This App Can Access",
        menuPermissionsEmptySubtitle = "No permissions requested",
        menuCodeBehaviorTitle = "Hidden Code Behavior (DEX Scan)",
        menuCodeBehaviorClean = "No suspicious code patterns found",
        menuSafetyChecksTitle = "Safety Checks & How Score Was Made",
        menuSafetyChecksClean = "All basic safety checks passed",
        menuBenchmarkTitle = "Check App Accuracy (Benchmark Test)",
        menuBenchmarkSubtitle = "See how accurately APKShield detects safe vs harmful apps",
        backButton = "Back",
        tapCardForTechHint = "Sorted by risk level. Tap any item to view risk & technical info.",
        tapCardOpenTechPrompt = "Tap for risk & tech details ›",
        tapCardHideTechPrompt = "Hide risk & tech details ⌃",
        technicalCodeLabel = "Technical Permission ID:",
        androidOsDescriptionLabel = "Android System Description:",
        protectionLevelLabel = "Protection Level",
        permissionWeightLabel = "Score Impact",
        overviewStatUnnecessary = "Unnecessary",
        overviewStatSensitive = "Sensitive/High",
        overviewStatCodeAlerts = "Code Alerts",
        contextCheckSummaryPrefix = "Checked as",
        changeLabel = "Change",
        doneLabel = "Done",
        codeBehaviorSectionTitle = "Hidden Code Behavior (DEX)",
        dexCategoryExfiltration = "Data Theft / Exfiltration",
        dexCategoryPrivilege = "Hidden Control / Escalation",
        dexCategoryObfuscation = "Code Hiding / Obfuscation",
        dexMatchedApisLabel = "Detected DEX API / String Signals:",
        dexRuleIdLabel = "Detection Rule ID",
        noDexIssuesTitle = "No Suspicious Code Patterns Found",
        noDexIssuesSubtitle = "Scanned compiled DEX bytecode and found no silent SMS sending, root shell escalation, or hidden code loading.",
        dexStatsTitle = "DEX Bytecode Scan Summary",
        dexFilesScannedLabel = "DEX Files",
        dexClassesScannedLabel = "Classes",
        dexMethodsScannedLabel = "Methods",
        dexObfuscatedRatioLabel = "Short Names",
        scoreBreakdownTitle = "How This Score Was Made",
        scoreWeightPermissions = "Permissions & Context Mismatch (max 35)",
        scoreWeightDex = "DEX Code Behavior Patterns (max 35)",
        scoreWeightFlaws = "Build Flaws & Risky Combos (max 30)",
        riskyCombosTitle = "Risky Permission & Code Combinations",
        noWarningsTitle = "All Basic Safety Checks Passed",
        noWarningsSubtitle = "No debug mode, no unencrypted web traffic flag, and no test signing key were found.",
        showTechnicalAppInfo = "Show Technical APK, Cert & Manifest Details",
        hideTechnicalAppInfo = "Hide Technical Details",
        technicalAppInfoTitle = "Technical Package & Security Details",
        packageIdLabel = "Package ID",
        minSdkLabel = "Min Android API",
        versionCodeLabel = "Build Code",
        sha256Label = "APK SHA-256",
        signingCertLabel = "Signing Key",
        signingDebugValue = "Android Debug Test Key (Unsafe)",
        signingReleaseValue = "Developer Release Key",
        manifestFlagsLabel = "Manifest Flags",
        manifestSignalsTitle = "Manifest Intent Signals",
        noneDetectedLabel = "None detected",
        benchmarkHomeButton = "Check App Accuracy (Benchmark Test)",
        benchmarkTitle = "APKShield Accuracy Test",
        benchmarkPlainIntro = "We tested APKShield against 20 labelled sample apps (10 safe apps and 10 harmful apps) to verify its risk score.",
        benchmarkRunning = "Testing against benchmark dataset...",
        benchmarkCorrectLabel = "Correctly Identified",
        benchmarkSafePassedLabel = "Safe Apps Passed",
        benchmarkHarmfulCaughtLabel = "Harmful Apps Caught",
        showTechnicalMetrics = "Show Technical Metrics, Sample List & Live APK Test",
        hideTechnicalMetrics = "Hide Technical Metrics",
        benchmarkMetricsTitle = "Validation Metrics (Threshold ≥ 45)",
        benchmarkAccuracyLabel = "Accuracy",
        benchmarkPrecisionLabel = "Precision",
        benchmarkRecallLabel = "Recall",
        benchmarkF1Label = "F1 Score",
        benchmarkConfusionTitle = "Confusion Matrix",
        benchmarkAvgScoresTitle = "Average Risk Score",
        benchmarkSamplesTitle = "Labelled Benchmark APKs",
        benchmarkActualSafe = "Actual: Safe",
        benchmarkActualHarmful = "Actual: Harmful",
        benchmarkPredictedSafe = "Predicted: Safe",
        benchmarkPredictedHarmful = "Predicted: Harmful",
        realApkBenchmarkTitle = "Test With Real APK Files",
        realApkBenchmarkHint = "Pick real safe (benign) and harmful (malicious) .apk files on your device to validate accuracy on live APKs.",
        pickBenignApksButton = "Pick Safe APKs",
        pickMaliciousApksButton = "Pick Harmful APKs",
        runRealApkBenchmarkButton = "Run Live APK Benchmark",
        clearRealApksButton = "Reset to 20-App Set",
        realApkRunningText = "Analyzing selected APK files...",
        realApkSelectedSummary = "Selected",
        downloadReportButton = "Download Full Report (PDF)",
        downloadingReportText = "Creating PDF report...",
        reportSavedPrefix = "Report saved to",
        openReportButton = "Open PDF",
        reportSaveFailedText = "Could not save the report. Please try again."
    )

    private val kannadaStrings = AppUiStrings(
        appName = "ಎಪಿಕೆ ಶೀಲ್ಡ್ (APKShield)",
        appTagline = "ಇನ್‌ಸ್ಟಾಲ್ ಮಾಡುವ ಮುನ್ನ ಸರಳ ಸುರಕ್ಷತಾ ಪರಿಶೀಲನೆ",
        switchToLightLabel = "ಬೆಳಕು",
        switchToDarkLabel = "ಕತ್ತಲೆ",
        emptyTitle = "ಇನ್‌ಸ್ಟಾಲ್ ಮಾಡುವ ಮೊದಲು ಯಾವುದೇ APK ಪರಿಶೀಲಿಸಿ",
        emptyDescription = "ಒಂದು ಆ್ಯಪ್ ಸುರಕ್ಷಿತವಾಗಿದೆಯೇ, ಅದು ಯಾವ ವೈಯಕ್ತಿಕ ಮಾಹಿತಿಯನ್ನು ಕೇಳುತ್ತದೆ ಮತ್ತು ಇನ್‌ಸ್ಟಾಲ್ ಮಾಡುವ ಮುನ್ನ ಏನು ಮಾಡಬೇಕು ಎಂಬುದನ್ನು ಸರಳವಾಗಿ ತಿಳಿಯಿರಿ.",
        selectApkButton = "ಪರಿಶೀಲಿಸಲು APK ಫೈಲ್ ಆಯ್ಕೆಮಾಡಿ",
        scanningText = "ಅಪಾಯಗಳಿಗಾಗಿ APK ಪರಿಶೀಲಿಸಲಾಗುತ್ತಿದೆ...",
        rescanButton = "ಬೇರೆ ಫೈಲ್",
        errorReadFile = "ಆಯ್ಕೆಮಾಡಿದ ಫೈಲ್ ಓದಲು ಸಾಧ್ಯವಾಗಲಿಲ್ಲ. ದಯವಿಟ್ಟು ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ.",
        errorInvalidApk = "ಈ ಫೈಲ್ ಮಾನ್ಯವಾದ ಆಂಡ್ರಾಯ್ಡ್ APK ಪ್ಯಾಕೇಜ್ ಅಲ್ಲ.",
        threatAssessmentTitle = "ಸುರಕ್ಷತಾ ವರದಿ",
        threatScoreBasis = "0 (ಅತ್ಯಂತ ಸುರಕ್ಷಿತ) ದಿಂದ 100 (ಅತಿ ಹೆಚ್ಚು ಅಪಾಯ) ಅಂಕ",
        riskGradeLow = "ಸುರಕ್ಷಿತ",
        riskAdviceLow = "ಈ ಆ್ಯಪ್ ಕಡಿಮೆ ಅನುಮತಿಗಳನ್ನು ಕೇಳುತ್ತದೆ ಮತ್ತು ಯಾವುದೇ ದೊಡ್ಡ ಸುರಕ್ಷತಾ ದೋಷ ಕಂಡುಬಂದಿಲ್ಲ.",
        riskGradeModerate = "ಎಚ್ಚರಿಕೆ",
        riskAdviceModerate = "ಈ ಆ್ಯಪ್ ಕೆಲವು ಖಾಸಗಿ ಮಾಹಿತಿಯನ್ನು ಬಳಸುತ್ತದೆ. ಅಗತ್ಯವಿದ್ದರೆ ಮಾತ್ರ ಇನ್‌ಸ್ಟಾಲ್ ಮಾಡಿ.",
        riskGradeHigh = "ಅಸುರಕ್ಷಿತ",
        riskAdviceHigh = "ನಿಮ್ಮ ಸೂಕ್ಷ್ಮ ಮಾಹಿತಿ ಅಥವಾ ಫೋನ್ ನಿಯಂತ್ರಣ ಪಡೆಯಬಹುದು. ಇನ್‌ಸ್ಟಾಲ್ ಮಾಡುವ ಮುನ್ನ ಯೋಚಿಸಿ.",
        riskGradeCritical = "ಅತ್ಯಂತ ಅಪಾಯಕಾರಿ!",
        riskAdviceCritical = "ಗೂಢಚರ್ಯೆ, ಹಣದ ವಂಚನೆ ಅಥವಾ ಮಾಹಿತಿ ಕಳ್ಳತನದ ದೊಡ್ಡ ಅಪಾಯವಿದೆ! ಸಂಪೂರ್ಣ ನಂಬಿಕೆಯಿಲ್ಲದಿದ್ದರೆ ಇನ್‌ಸ್ಟಾಲ್ ಮಾಡಬೇಡಿ.",
        codeWarningsTitle = "ಸುರಕ್ಷತೆ ಮತ್ತು ನಿರ್ಮಾಣ ಎಚ್ಚರಿಕೆಗಳು",
        appStructureTitle = "ಆ್ಯಪ್ ಭಾಗಗಳು ಮತ್ತು ತೆರೆದ ದ್ವಾರಗಳು",
        statActivities = "ಪರದೆಗಳು",
        statServices = "ಹಿನ್ನೆಲೆ ಸೇವೆ",
        statReceivers = "ಟ್ರಿಗರ್‌ಗಳು",
        statExported = "ತೆರೆದ ದ್ವಾರಗಳು",
        permissionsSectionTitle = "ಈ ಆ್ಯಪ್ ಕೇಳುತ್ತಿರುವ ಅನುಮತಿಗಳು",
        searchPlaceholder = "ಅನುಮತಿ ಅಥವಾ ಅಪಾಯ ಹುಡುಕಿ...",
        filterAll = "ಎಲ್ಲಾ",
        filterUnnecessary = "ಅನಗತ್ಯ",
        filterHighRisk = "ತೀವ್ರ ಅಪಾಯ",
        filterDangerous = "ಸೂಕ್ಷ್ಮ",
        filterNormal = "ಸಾಮಾನ್ಯ",
        badgeUnnecessary = "ಅನಗತ್ಯ",
        badgeHighRisk = "ತೀವ್ರ ಅಪಾಯ",
        badgeDangerous = "ಸೂಕ್ಷ್ಮ",
        badgeNormal = "ಸಾಮಾನ್ಯ",
        whyUnnecessaryLabel = "ಇದು ಏಕೆ ಅನಗತ್ಯವೆಂದು ಕಾಣುತ್ತದೆ:",
        appCategoryLabel = "ಆ್ಯಪ್ ವಿಧ:",
        changeCategoryHint = "ಸಂದರ್ಭ ಪರಿಶೀಲಿಸಲು ಆ್ಯಪ್ ವಿಧ ಬದಲಿಸಿ:",
        noMatchingPermissions = "ನಿಮ್ಮ ಹುಡುಕಾಟಕ್ಕೆ ಹೊಂದುವ ಅನುಮತಿಗಳು ಕಂಡುಬಂದಿಲ್ಲ.",
        whatItDoesLabel = "ಇದು ಏನು ಮಾಡಬಲ್ಲದು:",
        possibleDamageLabel = "ಸಂಭವನೀಯ ಹಾನಿ:",
        safeImpactLabel = "ಸುರಕ್ಷತಾ ಮಾಹಿತಿ:",
        versionLabel = "ಆವೃತ್ತಿ",
        targetSdkLabel = "ಆಂಡ್ರಾಯ್ಡ್ ಗುರಿ",
        scoreOutOf = "/೧೦೦",
        unknownApp = "ಅಜ್ಞಾತ ಆ್ಯಪ್",
        unknownVersion = "ತಿಳಿದಿಲ್ಲ",
        customPermTitle = "ಆ್ಯಪ್‌ನ ಆಂತರಿಕ ಸೌಲಭ್ಯ",
        customPermCategory = "ಆ್ಯಪ್ ವೈಶಿಷ್ಟ್ಯ",
        customPermMeaning = "ಆ್ಯಪ್ ತನ್ನದೇ ಸೌಲಭ್ಯಗಳನ್ನು ಸುರಕ್ಷಿತವಾಗಿ ನಡೆಸಲು ಬಳಸುವ ಸಾಮಾನ್ಯ ಅನುಮತಿ.",
        customPermDamage = "ಸುರಕ್ಷಿತ — ಇದರಿಂದ ನಿಮ್ಮ ಖಾಸಗಿ ಫೈಲ್, ಸಂದೇಶ ಅಥವಾ ಸ್ಥಳಕ್ಕೆ ಯಾವುದೇ ಹಾನಿಯಿಲ್ಲ.",
        recommendationsTitle = "ನೀವು ಏನು ಮಾಡಬೇಕು",
        priorityActionRequired = "ಕ್ರಮ ಅಗತ್ಯ",
        priorityBeCareful = "ಎಚ್ಚರಿಕೆ",
        priorityAllGood = "ಎಲ್ಲವೂ ಸರಿ",
        shareReportButton = "ಸುರಕ್ಷತಾ ವರದಿ ಹಂಚಿಕೊಳ್ಳಿ",
        exploreDetailsTitle = "ಹೆಚ್ಚಿನ ವಿವರಗಳನ್ನು ನೋಡಿ",
        menuPermissionsTitle = "ಈ ಆ್ಯಪ್ ಏನನ್ನು ನೋಡಬಹುದು",
        menuPermissionsEmptySubtitle = "ಯಾವುದೇ ಅನುಮತಿ ಕೇಳಿಲ್ಲ",
        menuCodeBehaviorTitle = "ಗುಪ್ತ ಕೋಡ್ ವರ್ತನೆ (DEX ಸ್ಕ್ಯಾನ್)",
        menuCodeBehaviorClean = "ಯಾವುದೇ ಅನುಮಾನಾಸ್ಪದ ಕೋಡ್ ಕಂಡುಬಂದಿಲ್ಲ",
        menuSafetyChecksTitle = "ಸುರಕ್ಷತಾ ತಪಾಸಣೆ ಮತ್ತು ಅಂಕದ ವಿವರ",
        menuSafetyChecksClean = "ಎಲ್ಲಾ ಮೂಲಭೂತ ಸುರಕ್ಷತಾ ತಪಾಸಣೆಗಳು ಉತ್ತೀರ್ಣವಾಗಿವೆ",
        menuBenchmarkTitle = "ಆ್ಯಪ್ ನಿಖರತೆ ಪರೀಕ್ಷಿಸಿ (ಬೆಂಚ್‌ಮಾರ್ಕ್)",
        menuBenchmarkSubtitle = "ಸುರಕ್ಷಿತ ಮತ್ತು ಹಾನಿಕಾರಕ ಆ್ಯಪ್‌ಗಳನ್ನು APKShield ಎಷ್ಟು ನಿಖರವಾಗಿ ಗುರುತಿಸುತ್ತದೆ ನೋಡಿ",
        backButton = "ಹಿಂದೆ",
        tapCardForTechHint = "ಅಪಾಯದ ಮಟ್ಟದಂತೆ ಜೋಡಿಸಲಾಗಿದೆ. ತಾಂತ್ರಿಕ ವಿವರ ನೋಡಲು ಕಾರ್ಡ್ ಒತ್ತಿರಿ.",
        tapCardOpenTechPrompt = "ಅಪಾಯ ಮತ್ತು ತಾಂತ್ರಿಕ ವಿವರ ನೋಡಿ ›",
        tapCardHideTechPrompt = "ತಾಂತ್ರಿಕ ವಿವರ ಮರೆಮಾಡಿ ⌃",
        technicalCodeLabel = "ತಾಂತ್ರಿಕ ಅನುಮತಿ ಕೋಡ್:",
        androidOsDescriptionLabel = "ಆಂಡ್ರಾಯ್ಡ್ ಸಿಸ್ಟಮ್ ವಿವರಣೆ:",
        protectionLevelLabel = "ರಕ್ಷಣಾ ಮಟ್ಟ",
        permissionWeightLabel = "ಅಂಕದ ಪ್ರಭಾವ",
        overviewStatUnnecessary = "ಅನಗತ್ಯ",
        overviewStatSensitive = "ಸೂಕ್ಷ್ಮ / ಅಪಾಯ",
        overviewStatCodeAlerts = "ಕೋಡ್ ಎಚ್ಚರಿಕೆ",
        contextCheckSummaryPrefix = "ಪರಿಶೀಲಿಸಿದ ವಿಧ",
        changeLabel = "ಬದಲಿಸಿ",
        doneLabel = "ಮುಗಿದಿದೆ",
        codeBehaviorSectionTitle = "ಗುಪ್ತ ಕೋಡ್ ವರ್ತನೆ (DEX)",
        dexCategoryExfiltration = "ಮಾಹಿತಿ ಕಳ್ಳತನ / ಹೊರಕಳುಹಿಸುವಿಕೆ",
        dexCategoryPrivilege = "ಗುಪ್ತ ನಿಯಂತ್ರಣ / ಅಧಿಕಾರ ಹೆಚ್ಚಳ",
        dexCategoryObfuscation = "ಕೋಡ್ ಮರೆಮಾಚುವಿಕೆ",
        dexMatchedApisLabel = "ಪತ್ತೆಯಾದ DEX API / ಪಠ್ಯ ಸೂಚನೆಗಳು:",
        dexRuleIdLabel = "ಪತ್ತೆ ನಿಯಮ ID",
        noDexIssuesTitle = "ಅನುಮಾನಾಸ್ಪದ ಕೋಡ್ ಪತ್ತೆಯಾಗಿಲ್ಲ",
        noDexIssuesSubtitle = "ಸಂಕಲಿಸಿದ DEX ಕೋಡ್‌ನಲ್ಲಿ ರಹಸ್ಯ ಎಸ್‌ಎಂಎಸ್, ರೂಟ್ ಶೆಲ್ ಅಥವಾ ಗುಪ್ತ ಕೋಡ್ ಲೋಡಿಂಗ್ ಕಂಡುಬಂದಿಲ್ಲ.",
        dexStatsTitle = "DEX ಬೈಟ್‌ಕೋಡ್ ಸ್ಕ್ಯಾನ್ ಸಾರಾಂಶ",
        dexFilesScannedLabel = "DEX ಫೈಲ್‌ಗಳು",
        dexClassesScannedLabel = "ಕ್ಲಾಸ್‌ಗಳು",
        dexMethodsScannedLabel = "ಮೆಥಡ್‌ಗಳು",
        dexObfuscatedRatioLabel = "ಅಸ್ಪಷ್ಟ ಹೆಸರುಗಳು",
        scoreBreakdownTitle = "ಈ ಅಂಕ ಹೇಗೆ ಲೆಕ್ಕ ಹಾಕಲಾಗಿದೆ",
        scoreWeightPermissions = "ಅನುಮತಿಗಳು ಮತ್ತು ಸಂದರ್ಭ (ಗರಿಷ್ಠ ೩೫)",
        scoreWeightDex = "DEX ಕೋಡ್ ವರ್ತನೆ (ಗರಿಷ್ಠ ೩೫)",
        scoreWeightFlaws = "ನಿರ್ಮಾಣ ದೋಷ ಮತ್ತು ಅಪಾಯ ಸಂಯೋಜನೆ (ಗರಿಷ್ಠ ೩೦)",
        riskyCombosTitle = "ಅಪಾಯಕಾರಿ ಅನುಮತಿ ಮತ್ತು ಕೋಡ್ ಸಂಯೋಜನೆಗಳು",
        noWarningsTitle = "ಯಾವುದೇ ದೊಡ್ಡ ದೋಷಗಳು ಕಂಡುಬಂದಿಲ್ಲ",
        noWarningsSubtitle = "ಡೀಬಗ್ ಮೋಡ್, ಅಸುರಕ್ಷಿತ HTTP ಸಂಪರ್ಕ ಅಥವಾ ನಕಲಿ ಕೀ ಕಂಡುಬಂದಿಲ್ಲ.",
        showTechnicalAppInfo = "ತಾಂತ್ರಿಕ APK, ಸಹಿ ಮತ್ತು ಮ್ಯಾನಿಫೆಸ್ಟ್ ವಿವರ ತೋರಿಸಿ",
        hideTechnicalAppInfo = "ತಾಂತ್ರಿಕ ವಿವರ ಮರೆಮಾಡಿ",
        technicalAppInfoTitle = "ತಾಂತ್ರಿಕ ಪ್ಯಾಕೇಜ್ ಮತ್ತು ಸುರಕ್ಷತಾ ವಿವರ",
        packageIdLabel = "ಪ್ಯಾಕೇಜ್ ಐಡಿ",
        minSdkLabel = "ಕನಿಷ್ಠ ಆಂಡ್ರಾಯ್ಡ್ API",
        versionCodeLabel = "ಬಿಲ್ಡ್ ಕೋಡ್",
        sha256Label = "APK SHA-256",
        signingCertLabel = "ಸಹಿ ಕೀ (Signing Key)",
        signingDebugValue = "ಟೆಸ್ಟ್ / ಡೀಬಗ್ ಕೀ (ಅಸುರಕ್ಷಿತ)",
        signingReleaseValue = "ಅಧಿಕೃತ ಡೆವಲಪರ್ ಕೀ",
        manifestFlagsLabel = "ಮ್ಯಾನಿಫೆಸ್ಟ್ ಫ್ಲ್ಯಾಗ್‌ಗಳು",
        manifestSignalsTitle = "ಮ್ಯಾನಿಫೆಸ್ಟ್ ಇಂಟೆಂಟ್ ಸೂಚನೆಗಳು",
        noneDetectedLabel = "ಯಾವುದೂ ಕಂಡುಬಂದಿಲ್ಲ",
        benchmarkHomeButton = "ಆ್ಯಪ್ ನಿಖರತೆ ಪರೀಕ್ಷಿಸಿ (ಬೆಂಚ್‌ಮಾರ್ಕ್)",
        benchmarkTitle = "APKShield ನಿಖರತೆ ಪರೀಕ್ಷೆ",
        benchmarkPlainIntro = "ಅಪಾಯದ ಅಂಕವನ್ನು ಪರೀಕ್ಷಿಸಲು APKShield ಅನ್ನು ೨೦ ಮಾದರಿ ಆ್ಯಪ್‌ಗಳ (೧೦ ಸುರಕ್ಷಿತ ಮತ್ತು ೧೦ ಹಾನಿಕಾರಕ) ಮೇಲೆ ಪರೀಕ್ಷಿಸಲಾಗಿದೆ.",
        benchmarkRunning = "ಮಾದರಿ ಆ್ಯಪ್‌ಗಳ ಮೇಲೆ ಪರೀಕ್ಷಿಸಲಾಗುತ್ತಿದೆ...",
        benchmarkCorrectLabel = "ಸರಿಯಾಗಿ ಗುರುತಿಸಲಾಗಿದೆ",
        benchmarkSafePassedLabel = "ಸುರಕ್ಷಿತ ಆ್ಯಪ್‌ಗಳು ಉತ್ತೀರ್ಣ",
        benchmarkHarmfulCaughtLabel = "ಹಾನಿಕಾರಕ ಆ್ಯಪ್‌ಗಳು ಪತ್ತೆ",
        showTechnicalMetrics = "ತಾಂತ್ರಿಕ ಅಂಕಿಅಂಶ, ಪಟ್ಟಿ ಮತ್ತು ಲೈವ್ APK ಪರೀಕ್ಷೆ ತೋರಿಸಿ",
        hideTechnicalMetrics = "ತಾಂತ್ರಿಕ ಅಂಕಿಅಂಶ ಮರೆಮಾಡಿ",
        benchmarkMetricsTitle = "ಮೌಲ್ಯಮಾಪನ ಅಂಕಿಅಂಶ (ಮಿತಿ ≥ 45)",
        benchmarkAccuracyLabel = "ನಿಖರತೆ (Accuracy)",
        benchmarkPrecisionLabel = "ನಿಖರತೆ (Precision)",
        benchmarkRecallLabel = "ಪತ್ತೆ ದರ (Recall)",
        benchmarkF1Label = "F1 ಸ್ಕೋರ್",
        benchmarkConfusionTitle = "ಕನ್‌ಫ್ಯೂಷನ್ ಮ್ಯಾಟ್ರಿಕ್ಸ್",
        benchmarkAvgScoresTitle = "ಸರಾಸರಿ ಅಪಾಯದ ಅಂಕ",
        benchmarkSamplesTitle = "ಲೇಬಲ್ ಮಾಡಿದ ಮಾದರಿ APKಗಳು",
        benchmarkActualSafe = "ನಿಜ: ಸುರಕ್ಷಿತ",
        benchmarkActualHarmful = "ನಿಜ: ಹಾನಿಕಾರಕ",
        benchmarkPredictedSafe = "ಅಂದಾಜು: ಸುರಕ್ಷಿತ",
        benchmarkPredictedHarmful = "ಅಂದಾಜು: ಹಾನಿಕಾರಕ",
        realApkBenchmarkTitle = "ನಿಜವಾದ APK ಫೈಲ್‌ಗಳೊಂದಿಗೆ ಪರೀಕ್ಷಿಸಿ",
        realApkBenchmarkHint = "ನಿಜವಾದ ನಿಖರತೆ ಅಳೆಯಲು ಫೋನ್‌ನಿಂದ ಸುರಕ್ಷಿತ ಮತ್ತು ಹಾನಿಕಾರಕ .apk ಫೈಲ್‌ಗಳನ್ನು ಆಯ್ಕೆಮಾಡಿ.",
        pickBenignApksButton = "ಸುರಕ್ಷಿತ APK ಆಯ್ಕೆ",
        pickMaliciousApksButton = "ಹಾನಿಕಾರಕ APK ಆಯ್ಕೆ",
        runRealApkBenchmarkButton = "ಲೈವ್ APK ಪರೀಕ್ಷೆ ನಡೆಸಿ",
        clearRealApksButton = "೨೦ ಆ್ಯಪ್ ಪಟ್ಟಿಗೆ ಮರಳಿ",
        realApkRunningText = "ಆಯ್ಕೆಮಾಡಿದ APK ಫೈಲ್‌ಗಳನ್ನು ವಿಶ್ಲೇಷಿಸಲಾಗುತ್ತಿದೆ...",
        realApkSelectedSummary = "ಆಯ್ಕೆಯಾದವು",
        downloadReportButton = "ಸಂಪೂರ್ಣ ವರದಿ ಡೌನ್‌ಲೋಡ್ ಮಾಡಿ (PDF)",
        downloadingReportText = "PDF ವರದಿ ತಯಾರಿಸಲಾಗುತ್ತಿದೆ...",
        reportSavedPrefix = "ವರದಿ ಉಳಿಸಲಾಗಿದೆ:",
        openReportButton = "PDF ತೆರೆಯಿರಿ",
        reportSaveFailedText = "ವರದಿಯನ್ನು ಉಳಿಸಲು ಸಾಧ್ಯವಾಗಲಿಲ್ಲ. ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ."
    )

    fun ui(language: AppLanguage): AppUiStrings = when (language) {
        AppLanguage.ENGLISH -> englishStrings
        AppLanguage.KANNADA -> kannadaStrings
    }

    // High-Risk Permissions with plain meaning and real-world damage
    val highRiskSpecs: Map<String, PermissionTextSpec> = mapOf(
        "SYSTEM_ALERT_WINDOW" to PermissionTextSpec(
            title = BilingualText("Draw Over Other Apps", "ಇತರ ಆ್ಯಪ್‌ಗಳ ಮೇಲೆ ಪರದೆ ತೋರಿಸುವುದು"),
            category = BilingualText("Screen Overlay", "ಪರದೆ ನಿಯಂತ್ರಣ"),
            simpleMeaning = BilingualText(
                "Lets the app display pop-ups or hidden screens on top of other apps.",
                "ಬೇರೆ ಆ್ಯಪ್‌ಗಳು ತೆರೆದಿರುವಾಗ ಅದರ ಮೇಲೆ ತನ್ನ ಪರದೆ ಅಥವಾ ಪಾಪ್-ಅಪ್ ತೋರಿಸಲು ಅನುಮತಿಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Scammers use this to show fake login screens over your banking or UPI apps to steal your PIN and password.",
                "ವಂಚಕರು ನಿಮ್ಮ ಬ್ಯಾಂಕ್ ಅಥವಾ ಯುಪಿಐ (UPI) ಆ್ಯಪ್‌ಗಳ ಮೇಲೆ ನಕಲಿ ಲಾಗಿನ್ ಪರದೆ ತೋರಿಸಿ ಪಿನ್ ಮತ್ತು ಪಾಸ್‌ವರ್ಡ್ ಕದಿಯಬಹುದು."
            )
        ),
        "REQUEST_INSTALL_PACKAGES" to PermissionTextSpec(
            title = BilingualText("Install Other Apps", "ಬೇರೆ ಆ್ಯಪ್‌ಗಳನ್ನು ಇನ್‌ಸ್ಟಾಲ್ ಮಾಡುವುದು"),
            category = BilingualText("App Installer", "ಆ್ಯಪ್ ಸ್ಥಾಪನೆ"),
            simpleMeaning = BilingualText(
                "Allows this app to download and ask to install additional APK apps.",
                "ಈ ಆ್ಯಪ್ ಫೋನ್‌ನಲ್ಲಿ ಹೊಸ ಆ್ಯಪ್‌ಗಳನ್ನು ಡೌನ್‌ಲೋಡ್ ಮಾಡಿ ಇನ್‌ಸ್ಟಾಲ್ ಮಾಡಲು ಅನುಮತಿಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "A harmless-looking app can secretly trick you into installing hidden spyware or malware.",
                "ಸಾಮಾನ್ಯ ಆ್ಯಪ್‌ನಂತೆ ಕಂಡು ನಿಮ್ಮ ಫೋನ್‌ನಲ್ಲಿ ಗೂಢಚರ್ಯೆ ಅಥವಾ ವೈರಸ್ ಆ್ಯಪ್‌ಗಳನ್ನು ಇನ್‌ಸ್ಟಾಲ್ ಮಾಡಿಸಬಹುದು."
            )
        ),
        "MANAGE_EXTERNAL_STORAGE" to PermissionTextSpec(
            title = BilingualText("Full Access to All Files", "ಫೋನ್‌ನ ಎಲ್ಲಾ ಫೈಲ್‌ಗಳ ಸಂಪೂರ್ಣ ಪ್ರವೇಶ"),
            category = BilingualText("All Files", "ಎಲ್ಲಾ ಫೈಲ್‌ಗಳು"),
            simpleMeaning = BilingualText(
                "Can read, modify, or delete every file and folder on your phone storage.",
                "ನಿಮ್ಮ ಫೋನ್‌ನಲ್ಲಿರುವ ಪ್ರತಿಯೊಂದು ಫೈಲ್ ಮತ್ತು ಫೋಲ್ಡರ್ ಅನ್ನು ಓದಲು, ಬದಲಾಯಿಸಲು ಅಥವಾ ಅಳಿಸಲು ಸಾಧ್ಯ."
            ),
            possibleDamage = BilingualText(
                "Private documents, ID scans, photos, and downloaded bank statements can be stolen or locked by ransomware.",
                "ನಿಮ್ಮ ಖಾಸಗಿ ದಾಖಲೆಗಳು, ಆಧಾರ್/ಪ್ಯಾನ್ ಫೋಟೋಗಳು ಮತ್ತು ಬ್ಯಾಂಕ್ ಸ್ಟೇಟ್‌ಮೆಂಟ್‌ಗಳನ್ನು ಕದಿಯಬಹುದು ಅಥವಾ ಲಾಕ್ ಮಾಡಬಹುದು."
            )
        ),
        "QUERY_ALL_PACKAGES" to PermissionTextSpec(
            title = BilingualText("See All Installed Apps", "ಇನ್‌ಸ್ಟಾಲ್ ಆಗಿರುವ ಎಲ್ಲಾ ಆ್ಯಪ್‌ಗಳನ್ನು ನೋಡುವುದು"),
            category = BilingualText("App List", "ಆ್ಯಪ್ ಪಟ್ಟಿ"),
            simpleMeaning = BilingualText(
                "Lets the app scan and list every other app you have installed on your phone.",
                "ನಿಮ್ಮ ಫೋನ್‌ನಲ್ಲಿ ಯಾವೆಲ್ಲಾ ಆ್ಯಪ್‌ಗಳಿವೆ ಎಂಬ ಸಂಪೂರ್ಣ ಪಟ್ಟಿಯನ್ನು ನೋಡಲು ಅನುಮತಿಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Reveals which banking, crypto, or health apps you use so attackers can target you better.",
                "ನೀವು ಯಾವ ಬ್ಯಾಂಕ್ ಅಥವಾ ಹಣಕಾಸು ಆ್ಯಪ್ ಬಳಸುತ್ತೀರಿ ಎಂದು ತಿಳಿದು ಗುರಿಯಾಗಿಸಿ ವಂಚನೆ ಮಾಡಬಹುದು."
            )
        ),
        "RECEIVE_BOOT_COMPLETED" to PermissionTextSpec(
            title = BilingualText("Auto-Start on Phone Boot", "ಫೋನ್ ಆನ್ ಆದ ತಕ್ಷಣ ತಾನಾಗಿಯೇ ಶುರುವಾಗುವುದು"),
            category = BilingualText("Auto Start", "ಸ್ವಯಂ ಆರಂಭ"),
            simpleMeaning = BilingualText(
                "Starts running automatically in the background every time you turn on your phone.",
                "ನೀವು ಫೋನ್ ಆನ್ ಮಾಡಿದ ತಕ್ಷಣ ನಿಮ್ಮ ಅರಿವಿಲ್ಲದೆ ಹಿನ್ನೆಲೆಯಲ್ಲಿ ತಾನಾಗಿಯೇ ಕೆಲಸ ಶುರುಮಾಡುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Malware stays active permanently in the background, draining battery and spying continuously.",
                "ಮಾಲ್‌ವೇರ್ ಯಾವಾಗಲೂ ಹಿನ್ನೆಲೆಯಲ್ಲಿ ಚಾಲನೆಯಲ್ಲಿದ್ದು ಬ್ಯಾಟರಿ ಖಾಲಿ ಮಾಡಬಹುದು ಮತ್ತು ಸತತ ನಿಗಾ ಇಡಬಹುದು."
            )
        ),
        "PACKAGE_USAGE_STATS" to PermissionTextSpec(
            title = BilingualText("Track Which Apps You Use", "ನೀವು ಯಾವ ಆ್ಯಪ್ ಬಳಸುತ್ತೀರಿ ಎಂದು ಗಮನಿಸುವುದು"),
            category = BilingualText("Usage Tracking", "ಬಳಕೆ ನಿಗಾ"),
            simpleMeaning = BilingualText(
                "Can monitor which apps you open, when you open them, and for how long.",
                "ನೀವು ಯಾವ ಆ್ಯಪ್ ಅನ್ನು ಯಾವಾಗ ಮತ್ತು ಎಷ್ಟು ಹೊತ್ತು ಬಳಸುತ್ತೀರಿ ಎಂದು ಗಮನಿಸಬಲ್ಲದು."
            ),
            possibleDamage = BilingualText(
                "Tracks your daily habits and can trigger phishing overlays the exact second you open a banking app.",
                "ನಿಮ್ಮ ದಿನಚರಿಯನ್ನು ಪತ್ತೆಹಚ್ಚಿ, ನೀವು ಬ್ಯಾಂಕ್ ಆ್ಯಪ್ ತೆರೆದ ತಕ್ಷಣ ನಕಲಿ ಪರದೆ ತೋರಿಸಿ ಮೋಸ ಮಾಡಬಹುದು."
            )
        ),
        "BIND_ACCESSIBILITY_SERVICE" to PermissionTextSpec(
            title = BilingualText("Read Screen & Control Phone", "ಪರದೆ ಓದುವುದು ಮತ್ತು ಫೋನ್ ನಿಯಂತ್ರಣ"),
            category = BilingualText("Full Control", "ಪೂರ್ಣ ನಿಯಂತ್ರಣ"),
            simpleMeaning = BilingualText(
                "Can read everything shown on your screen, detect what you type, and tap buttons for you.",
                "ನಿಮ್ಮ ಪರದೆಯ ಮೇಲಿರುವ ಎಲ್ಲವನ್ನೂ ಓದಬಲ್ಲದು, ನೀವು ಟೈಪ್ ಮಾಡುವುದನ್ನು ನೋಡಬಲ್ಲದು ಮತ್ತು ತಾನೇ ಬಟನ್ ಒತ್ತಬಲ್ಲದು."
            ),
            possibleDamage = BilingualText(
                "Extremely dangerous if misused: can steal passwords, read OTPs on screen, and send money automatically.",
                "ದುರುಪಯೋಗವಾದರೆ ಅತ್ಯಂತ ಅಪಾಯಕಾರಿ: ಪಾಸ್‌ವರ್ಡ್, ಓಟಿಪಿ ಕದಿಯಬಹುದು ಮತ್ತು ತಾನಾಗಿಯೇ ಹಣ ವರ್ಗಾವಣೆ ಮಾಡಬಹುದು."
            )
        ),
        "BIND_DEVICE_ADMIN" to PermissionTextSpec(
            title = BilingualText("Phone Administrator Control", "ಫೋನ್ ಆಡಳಿತಾಧಿಕಾರಿ ನಿಯಂತ್ರಣ"),
            category = BilingualText("Device Admin", "ಸಾಧನ ನಿಯಂತ್ರಣ"),
            simpleMeaning = BilingualText(
                "Gives deep admin control like locking the screen, changing passwords, or wiping the phone.",
                "ಪರದೆ ಲಾಕ್ ಮಾಡುವ, ಪಾಸ್‌ವರ್ಡ್ ಬದಲಿಸುವ ಅಥವಾ ಫೋನ್ ಡೇಟಾ ಅಳಿಸುವ ಆಡಳಿತಾಧಿಕಾರ ಪಡೆಯುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Malicious apps use this to block you from uninstalling them or lock your phone for ransom.",
                "ಕೆಟ್ಟ ಆ್ಯಪ್‌ಗಳು ಇದನ್ನು ಬಳಸಿ ನೀವು ಆ್ಯಪ್ ಡಿಲೀಟ್ ಮಾಡದಂತೆ ತಡೆಯಬಹುದು ಅಥವಾ ಫೋನ್ ಲಾಕ್ ಮಾಡಿ ಹಣ ಕೇಳಬಹುದು."
            )
        ),
        "WRITE_SETTINGS" to PermissionTextSpec(
            title = BilingualText("Change System Settings", "ಫೋನ್ ಸೆಟ್ಟಿಂಗ್‌ಗಳನ್ನು ಬದಲಿಸುವುದು"),
            category = BilingualText("Settings", "ಸೆಟ್ಟಿಂಗ್‌ಗಳು"),
            simpleMeaning = BilingualText(
                "Allows the app to modify your phone's brightness, ringtone, or network preferences.",
                "ನಿಮ್ಮ ಫೋನ್‌ನ ಸೆಟ್ಟಿಂಗ್‌ಗಳನ್ನು ನಿಮ್ಮ ಅನುಮತಿಯಿಲ್ಲದೆ ಬದಲಾಯಿಸಲು ಸಾಧ್ಯವಾಗುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Can alter system behavior, mute alerts, or weaken device protections silently.",
                "ಫೋನ್ ವರ್ತನೆಯನ್ನು ಬದಲಿಸಬಹುದು, ಎಚ್ಚರಿಕೆ ಸದ್ದು ನಿಲ್ಲಿಸಬಹುದು ಅಥವಾ ಸುರಕ್ಷತೆಯನ್ನು ದುರ್ಬಲಗೊಳಿಸಬಹುದು."
            )
        ),
        "REQUEST_IGNORE_BATTERY_OPTIMIZATIONS" to PermissionTextSpec(
            title = BilingualText("Bypass Battery Saver", "ಬ್ಯಾಟರಿ ಉಳಿತಾಯವನ್ನು ತಪ್ಪಿಸುವುದು"),
            category = BilingualText("Background", "ಹಿನ್ನೆಲೆ ಚಾಲನೆ"),
            simpleMeaning = BilingualText(
                "Stops Android from putting this app to sleep to save battery.",
                "ಆಂಡ್ರಾಯ್ಡ್ ಸಿಸ್ಟಮ್ ಈ ಆ್ಯಪ್ ಅನ್ನು ಹಿನ್ನೆಲೆಯಲ್ಲಿ ನಿಲ್ಲಿಸದಂತೆ ತಡೆಯುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Lets background spyware or adware keep running 24/7 and drain your battery quickly.",
                "ಗೂಢಚರ್ಯೆ ಆ್ಯಪ್‌ಗಳು ದಿನದ ೨೪ ಗಂಟೆಯೂ ಹಿನ್ನೆಲೆಯಲ್ಲಿ ಚಾಲನೆಯಲ್ಲಿದ್ದು ಬ್ಯಾಟರಿ ಮತ್ತು ಡೇಟಾ ಖಾಲಿ ಮಾಡಬಹುದು."
            )
        )
    )

    // Dangerous Permissions with plain meaning and real-world damage
    val dangerousSpecs: Map<String, PermissionTextSpec> = mapOf(
        "ACCESS_FINE_LOCATION" to PermissionTextSpec(
            title = BilingualText("Exact GPS Location", "ನಿಖರವಾದ ಜಿಪಿಎಸ್ ಸ್ಥಳ (Location)"),
            category = BilingualText("Location", "ಸ್ಥಳ"),
            simpleMeaning = BilingualText(
                "Can pinpoint your exact street address and live movements using GPS.",
                "ಜಿಪಿಎಸ್ ಮೂಲಕ ನೀವು ಇರುವ ನಿಖರವಾದ ವಿಳಾಸ ಮತ್ತು ಚಲನವಲನಗಳನ್ನು ಪತ್ತೆಹಚ್ಚಬಲ್ಲದು."
            ),
            possibleDamage = BilingualText(
                "Your home, workplace, and daily travel routine can be tracked or sold to third parties.",
                "ನಿಮ್ಮ ಮನೆ, ಕಚೇರಿ ಮತ್ತು ದಿನನಿತ್ಯದ ಓಡಾಟದ ಮಾಹಿತಿಯನ್ನು ಟ್ರ್ಯಾಕ್ ಮಾಡಬಹುದು ಅಥವಾ ಬೇರೆಯವರಿಗೆ ಮಾರಬಹುದು."
            )
        ),
        "ACCESS_COARSE_LOCATION" to PermissionTextSpec(
            title = BilingualText("Approximate Location", "ಅಂದಾಜು ಸ್ಥಳ (Location)"),
            category = BilingualText("Location", "ಸ್ಥಳ"),
            simpleMeaning = BilingualText(
                "Can find your general neighborhood or city using Wi-Fi and mobile towers.",
                "ವೈ-ಫೈ ಮತ್ತು ಮೊಬೈಲ್ ಟವರ್ ಮೂಲಕ ನೀವು ಇರುವ ಪ್ರದೇಶ ಅಥವಾ ನಗರವನ್ನು ತಿಳಿಯಬಲ್ಲದು."
            ),
            possibleDamage = BilingualText(
                "Can reveal where you travel and build a profile of your location habits.",
                "ನೀವು ಎಲ್ಲಿಗೆ ಹೋಗುತ್ತೀರಿ ಎಂಬ ಮಾಹಿತಿಯನ್ನು ಸಂಗ್ರಹಿಸಿ ನಿಮ್ಮ ಮೇಲೆ ನಿಗಾ ಇಡಬಹುದು."
            )
        ),
        "ACCESS_BACKGROUND_LOCATION" to PermissionTextSpec(
            title = BilingualText("24/7 Location Tracking", "ಆ್ಯಪ್ ಮುಚ್ಚಿದರೂ ಸ್ಥಳ ಟ್ರ್ಯಾಕಿಂಗ್"),
            category = BilingualText("Location", "ಸ್ಥಳ"),
            simpleMeaning = BilingualText(
                "Tracks your location constantly even when you are not using the app.",
                "ನೀವು ಆ್ಯಪ್ ಬಳಸದಿದ್ದರೂ ಅಥವಾ ಪರದೆ ಆಫ್ ಇದ್ದರೂ ನಿಮ್ಮ ಸ್ಥಳವನ್ನು ಸತತವಾಗಿ ಗುರುತಿಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Enables silent stalking of everywhere you go, day and night, and drains battery.",
                "ಹಗಲು-ರಾತ್ರಿ ನಿಮ್ಮ ಪ್ರತಿಯೊಂದು ಓಡಾಟವನ್ನು ರಹಸ್ಯವಾಗಿ ಗಮನಿಸಬಹುದು ಮತ್ತು ಬ್ಯಾಟರಿ ಖಾಲಿ ಮಾಡುತ್ತದೆ."
            )
        ),
        "ACCESS_MEDIA_LOCATION" to PermissionTextSpec(
            title = BilingualText("Read Photo Location Tags", "ಫೋಟೋಗಳಲ್ಲಿರುವ ಸ್ಥಳದ ಮಾಹಿತಿ ಓದುವುದು"),
            category = BilingualText("Location", "ಸ್ಥಳ"),
            simpleMeaning = BilingualText(
                "Reads hidden GPS coordinates saved inside your photos and videos.",
                "ನಿಮ್ಮ ಫೋಟೋ ಮತ್ತು ವಿಡಿಯೋಗಳಲ್ಲಿ ಅಡಗಿರುವ ಜಿಪಿಎಸ್ ಸ್ಥಳದ ವಿವರಗಳನ್ನು ಓದಬಲ್ಲದು."
            ),
            possibleDamage = BilingualText(
                "Reveals where your private photos were taken, exposing your home or visited places.",
                "ನಿಮ್ಮ ಖಾಸಗಿ ಫೋಟೋಗಳನ್ನು ಎಲ್ಲಿ ತೆಗೆಯಲಾಗಿದೆ ಎಂಬುದನ್ನು ಪತ್ತೆಹಚ್ಚಿ ನಿಮ್ಮ ವಿಳಾಸವನ್ನು ಬಹಿರಂಗಪಡಿಸಬಹುದು."
            )
        ),
        "CAMERA" to PermissionTextSpec(
            title = BilingualText("Use Camera", "ಕ್ಯಾಮೆರಾ ಬಳಕೆ"),
            category = BilingualText("Camera & Mic", "ಕ್ಯಾಮೆರಾ ಮತ್ತು ಮೈಕ್"),
            simpleMeaning = BilingualText(
                "Allows the app to take photos and record videos using your front or back camera.",
                "ನಿಮ್ಮ ಫೋನ್‌ನ ಮುಂದಿನ ಅಥವಾ ಹಿಂದಿನ ಕ್ಯಾಮೆರಾ ಬಳಸಿ ಫೋಟೋ ಮತ್ತು ವಿಡಿಯೋ ತೆಗೆಯಲು ಅನುಮತಿಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Spyware can secretly capture photos or videos of you and your surroundings.",
                "ನಿಮ್ಮ ಅರಿವಿಲ್ಲದೆ ರಹಸ್ಯವಾಗಿ ನಿಮ್ಮ ಮತ್ತು ಸುತ್ತಮುತ್ತಲಿನ ಫೋಟೋ ಅಥವಾ ವಿಡಿಯೋ ರೆಕಾರ್ಡ್ ಮಾಡಬಹುದು."
            )
        ),
        "RECORD_AUDIO" to PermissionTextSpec(
            title = BilingualText("Record Microphone Audio", "ಮೈಕ್ರೊಫೋನ್ ಮೂಲಕ ಧ್ವನಿ ರೆಕಾರ್ಡ್"),
            category = BilingualText("Camera & Mic", "ಕ್ಯಾಮೆರಾ ಮತ್ತು ಮೈಕ್"),
            simpleMeaning = BilingualText(
                "Can listen to and record voices and sounds around your phone.",
                "ನಿಮ್ಮ ಫೋನ್ ಸುತ್ತಮುತ್ತಲಿನ ಮಾತುಕತೆ ಮತ್ತು ಶಬ್ದಗಳನ್ನು ಕೇಳಿಸಿಕೊಳ್ಳಬಹುದು ಮತ್ತು ರೆಕಾರ್ಡ್ ಮಾಡಬಹುದು."
            ),
            possibleDamage = BilingualText(
                "Private conversations, calls, or spoken passwords can be secretly eavesdropped and uploaded.",
                "ನಿಮ್ಮ ಖಾಸಗಿ ಮಾತುಕತೆಗಳನ್ನು ರಹಸ್ಯವಾಗಿ ರೆಕಾರ್ಡ್ ಮಾಡಿ ಹೊರಗಿನ ಸರ್ವರ್‌ಗೆ ಕಳುಹಿಸಬಹುದು."
            )
        ),
        "READ_CONTACTS" to PermissionTextSpec(
            title = BilingualText("Read Your Contacts", "ನಿಮ್ಮ ಸಂಪರ್ಕ ಸಂಖ್ಯೆಗಳನ್ನು (Contacts) ಓದುವುದು"),
            category = BilingualText("Contacts", "ಸಂಪರ್ಕಗಳು"),
            simpleMeaning = BilingualText(
                "Can view all saved names, phone numbers, and email addresses in your address book.",
                "ನಿಮ್ಮ ಫೋನ್‌ನಲ್ಲಿ ಉಳಿಸಿರುವ ಎಲ್ಲಾ ಹೆಸರುಗಳು, ಫೋನ್ ನಂಬರ್ ಮತ್ತು ಇಮೇಲ್‌ಗಳನ್ನು ನೋಡಬಲ್ಲದು."
            ),
            possibleDamage = BilingualText(
                "Loan-shark or scam apps upload your friends' and family's numbers to spam or blackmail you.",
                "ವಂಚಕ ಆ್ಯಪ್‌ಗಳು ನಿಮ್ಮ ಕುಟುಂಬ ಮತ್ತು ಸ್ನೇಹಿತರ ನಂಬರ್‌ಗಳನ್ನು ಕದ್ದು ಸ್ಪ್ಯಾಮ್ ಅಥವಾ ಬ್ಲ್ಯಾಕ್‌ಮೇಲ್ ಮಾಡಲು ಬಳಸಬಹುದು."
            )
        ),
        "WRITE_CONTACTS" to PermissionTextSpec(
            title = BilingualText("Modify or Delete Contacts", "ಸಂಪರ್ಕಗಳನ್ನು ಬದಲಿಸುವುದು ಅಥವಾ ಅಳಿಸುವುದು"),
            category = BilingualText("Contacts", "ಸಂಪರ್ಕಗಳು"),
            simpleMeaning = BilingualText(
                "Can add, edit, or delete entries in your phone's contact list.",
                "ನಿಮ್ಮ ಫೋನ್ ಬುಕ್‌ನಲ್ಲಿರುವ ನಂಬರ್‌ಗಳನ್ನು ಸೇರಿಸಲು, ಬದಲಾಯಿಸಲು ಅಥವಾ ಅಳಿಸಲು ಸಾಧ್ಯ."
            ),
            possibleDamage = BilingualText(
                "Malicious apps can alter saved bank/support numbers to scam numbers or erase your contacts.",
                "ನಿಮ್ಮ ಸಂಪರ್ಕ ಪಟ್ಟಿಯನ್ನು ಅಳಿಸಬಹುದು ಅಥವಾ ಬ್ಯಾಂಕ್ ನಂಬರ್‌ಗಳನ್ನು ವಂಚಕರ ನಂಬರ್‌ಗೆ ಬದಲಾಯಿಸಬಹುದು."
            )
        ),
        "GET_ACCOUNTS" to PermissionTextSpec(
            title = BilingualText("View Saved Accounts", "ಫೋನ್‌ನಲ್ಲಿರುವ ಖಾತೆಗಳನ್ನು ನೋಡುವುದು"),
            category = BilingualText("Accounts", "ಖಾತೆಗಳು"),
            simpleMeaning = BilingualText(
                "Can see the email addresses and accounts (Google, WhatsApp, etc.) signed in on your phone.",
                "ನಿಮ್ಮ ಫೋನ್‌ನಲ್ಲಿ ಲಾಗಿನ್ ಆಗಿರುವ ಇಮೇಲ್ ಮತ್ತು ಇತರ ಖಾತೆಗಳ ಪಟ್ಟಿಯನ್ನು ನೋಡಬಲ್ಲದು."
            ),
            possibleDamage = BilingualText(
                "Exposes your primary email IDs for targeted phishing emails or account takeover attempts.",
                "ನಿಮ್ಮ ಪ್ರಮುಖ ಇಮೇಲ್ ವಿಳಾಸಗಳನ್ನು ತಿಳಿದು ನಕಲಿ ಇಮೇಲ್ ವಂಚನೆ (Phishing) ಮಾಡಲು ಬಳಸಬಹುದು."
            )
        ),
        "READ_SMS" to PermissionTextSpec(
            title = BilingualText("Read Text Messages (SMS)", "ಎಸ್‌ಎಂಎಸ್ (SMS) ಸಂದೇಶಗಳನ್ನು ಓದುವುದು"),
            category = BilingualText("Messages", "ಸಂದೇಶಗಳು"),
            simpleMeaning = BilingualText(
                "Can read all incoming and saved SMS messages in your inbox.",
                "ನಿಮ್ಮ ಫೋನ್‌ಗೆ ಬಂದಿರುವ ಮತ್ತು ಉಳಿಸಿರುವ ಎಲ್ಲಾ ಎಸ್‌ಎಂಎಸ್ ಸಂದೇಶಗಳನ್ನು ಓದಬಲ್ಲದು."
            ),
            possibleDamage = BilingualText(
                "Major financial risk: hackers can steal bank OTPs, transaction alerts, and private chats.",
                "ದೊಡ್ಡ ಆರ್ಥಿಕ ಅಪಾಯ: ಬ್ಯಾಂಕ್ ಓಟಿಪಿ (OTP), ಹಣದ ಸಂದೇಶಗಳು ಮತ್ತು ಖಾಸಗಿ ವಿವರಗಳನ್ನು ಕದಿಯಬಹುದು."
            )
        ),
        "RECEIVE_SMS" to PermissionTextSpec(
            title = BilingualText("Intercept Incoming SMS", "ಬರುವ ಎಸ್‌ಎಂಎಸ್ ಸಂದೇಶಗಳನ್ನು ತಕ್ಷಣ ನೋಡುವುದು"),
            category = BilingualText("Messages", "ಸಂದೇಶಗಳು"),
            simpleMeaning = BilingualText(
                "Reads new text messages the moment they arrive on your phone.",
                "ಹೊಸ ಎಸ್‌ಎಂಎಸ್ ಬಂದ ಕ್ಷಣದಲ್ಲೇ ನಿಮ್ಮ ಫೋನ್‌ಗಿಂತ ಮೊದಲು ಅದನ್ನು ಓದಬಲ್ಲದು."
            ),
            possibleDamage = BilingualText(
                "Attackers can silently capture bank OTPs and verification codes before you even see them.",
                "ನೀವು ನೋಡುವ ಮೊದಲೇ ಬ್ಯಾಂಕ್ ಓಟಿಪಿ ಮತ್ತು ಲಾಗಿನ್ ಕೋಡ್‌ಗಳನ್ನು ರಹಸ್ಯವಾಗಿ ಕದ್ದು ಹಣ ದೋಚಬಹುದು."
            )
        ),
        "SEND_SMS" to PermissionTextSpec(
            title = BilingualText("Send SMS Messages", "ಎಸ್‌ಎಂಎಸ್ ಸಂದೇಶ ಕಳುಹಿಸುವುದು"),
            category = BilingualText("Messages", "ಸಂದೇಶಗಳು"),
            simpleMeaning = BilingualText(
                "Can send text messages from your SIM card without asking you.",
                "ನಿಮ್ಮ ಅನುಮತಿ ಕೇಳದೆಯೇ ನಿಮ್ಮ ಸಿಮ್ ಕಾರ್ಡ್‌ನಿಂದ ಬೇರೆಯವರಿಗೆ ಎಸ್‌ಎಂಎಸ್ ಕಳುಹಿಸಬಲ್ಲದು."
            ),
            possibleDamage = BilingualText(
                "Can secretly subscribe to paid services (draining balance) or send scam links to your contacts.",
                "ನಿಮ್ಮ ಹಣ ಕಡಿತವಾಗುವ ಸೇವೆಗಳಿಗೆ ಮೆಸೇಜ್ ಕಳುಹಿಸಬಹುದು ಅಥವಾ ನಿಮ್ಮ ಹೆಸರಿನಲ್ಲಿ ಸ್ನೇಹಿತರಿಗೆ ಮೋಸದ ಲಿಂಕ್ ಕಳುಹಿಸಬಹುದು."
            )
        ),
        "RECEIVE_MMS" to PermissionTextSpec(
            title = BilingualText("Intercept Incoming MMS", "ಬರುವ ಎಂಎಂಎಸ್ ಸಂದೇಶಗಳನ್ನು ನೋಡುವುದು"),
            category = BilingualText("Messages", "ಸಂದೇಶಗಳು"),
            simpleMeaning = BilingualText(
                "Can read incoming multimedia messages (pictures/text via MMS).",
                "ನಿಮ್ಮ ಫೋನ್‌ಗೆ ಬರುವ ಚಿತ್ರ/ವಿಡಿಯೋ ಸಂದೇಶಗಳನ್ನು (MMS) ಓದಬಲ್ಲದು."
            ),
            possibleDamage = BilingualText(
                "Private multimedia messages sent to you can be intercepted without permission.",
                "ನಿಮಗೆ ಬರುವ ಖಾಸಗಿ ಚಿತ್ರ ಅಥವಾ ಸಂದೇಶಗಳನ್ನು ರಹಸ್ಯವಾಗಿ ಕದಿಯಬಹುದು."
            )
        ),
        "READ_CALL_LOG" to PermissionTextSpec(
            title = BilingualText("Read Call History", "ಕರೆ ಇತಿಹಾಸ (Call Log) ನೋಡುವುದು"),
            category = BilingualText("Phone Calls", "ಫೋನ್ ಕರೆಗಳು"),
            simpleMeaning = BilingualText(
                "Can see who you called, who called you, when, and for how long.",
                "ನೀವು ಯಾರಿಗೆ ಕರೆ ಮಾಡಿದ್ದೀರಿ, ಯಾರು ಕರೆ ಮಾಡಿದ್ದಾರೆ ಮತ್ತು ಎಷ್ಟು ಹೊತ್ತು ಮಾತನಾಡಿದ್ದೀರಿ ಎಂದು ನೋಡಬಲ್ಲದು."
            ),
            possibleDamage = BilingualText(
                "Exposes your personal and business relationships to trackers or extortionists.",
                "ನಿಮ್ಮ ವೈಯಕ್ತಿಕ ಮತ್ತು ವ್ಯಾಪಾರದ ಸಂಪರ್ಕ ವಿವರಗಳನ್ನು ಸೋರಿಕೆ ಮಾಡಬಹುದು."
            )
        ),
        "WRITE_CALL_LOG" to PermissionTextSpec(
            title = BilingualText("Edit or Delete Call History", "ಕರೆ ಇತಿಹಾಸ ಬದಲಿಸುವುದು ಅಥವಾ ಅಳಿಸುವುದು"),
            category = BilingualText("Phone Calls", "ಫೋನ್ ಕರೆಗಳು"),
            simpleMeaning = BilingualText(
                "Can modify or erase records from your phone's call history.",
                "ನಿಮ್ಮ ಫೋನ್‌ನ ಕರೆ ಪಟ್ಟಿಯಲ್ಲಿರುವ ದಾಖಲೆಗಳನ್ನು ತಿದ್ದಲು ಅಥವಾ ಅಳಿಸಲು ಸಾಧ್ಯ."
            ),
            possibleDamage = BilingualText(
                "Malware can hide evidence of secret calls made from your phone.",
                "ನಿಮ್ಮ ಫೋನ್‌ನಿಂದ ರಹಸ್ಯವಾಗಿ ಮಾಡಿದ ಕರೆಗಳ ಸಾಕ್ಷ್ಯವನ್ನು ಅಳಿಸಿಹಾಕಬಹುದು."
            )
        ),
        "CALL_PHONE" to PermissionTextSpec(
            title = BilingualText("Make Phone Calls", "ತಾನಾಗಿಯೇ ಫೋನ್ ಕರೆ ಮಾಡುವುದು"),
            category = BilingualText("Phone Calls", "ಫೋನ್ ಕರೆಗಳು"),
            simpleMeaning = BilingualText(
                "Can dial phone numbers directly without opening the dialer for confirmation.",
                "ನಿಮ್ಮ ಒಪ್ಪಿಗೆ ಇಲ್ಲದೆ ತಾನಾಗಿಯೇ ಬೇರೆ ನಂಬರ್‌ಗಳಿಗೆ ಫೋನ್ ಕರೆ ಮಾಡಬಲ್ಲದು."
            ),
            possibleDamage = BilingualText(
                "Can secretly call expensive premium-rate numbers and drain your mobile balance.",
                "ದುಬಾರಿ ಶುಲ್ಕದ ನಂಬರ್‌ಗಳಿಗೆ ರಹಸ್ಯವಾಗಿ ಕರೆ ಮಾಡಿ ನಿಮ್ಮ ಫೋನ್ ಬ್ಯಾಲೆನ್ಸ್ ಖಾಲಿ ಮಾಡಬಹುದು."
            )
        ),
        "READ_PHONE_STATE" to PermissionTextSpec(
            title = BilingualText("Read Phone Identity & Call State", "ಫೋನ್ ಗುರುತು ಮತ್ತು ಕರೆ ಸ್ಥಿತಿ ಓದುವುದು"),
            category = BilingualText("Phone Calls", "ಫೋನ್ ಕರೆಗಳು"),
            simpleMeaning = BilingualText(
                "Can see your device IDs, SIM carrier, and whether you are currently on a call.",
                "ನಿಮ್ಮ ಫೋನ್ ಮಾಹಿತಿ, ಸಿಮ್ ಕಂಪನಿ ಮತ್ತು ನೀವು ಕರೆಯಲ್ಲಿರುವುದನ್ನು ತಿಳಿಯಬಲ್ಲದು."
            ),
            possibleDamage = BilingualText(
                "Device identifiers can be used to track and fingerprint you across different apps.",
                "ನಿಮ್ಮ ಫೋನ್ ಗುರುತನ್ನು ಬಳಸಿ ಬೇರೆ ಆ್ಯಪ್‌ಗಳಲ್ಲೂ ನಿಮ್ಮನ್ನು ಟ್ರ್ಯಾಕ್ ಮಾಡಬಹುದು."
            )
        ),
        "READ_PHONE_NUMBERS" to PermissionTextSpec(
            title = BilingualText("Read Your Phone Number", "ನಿಮ್ಮ ಫೋನ್ ನಂಬರ್ ಓದುವುದು"),
            category = BilingualText("Phone Calls", "ಫೋನ್ ಕರೆಗಳು"),
            simpleMeaning = BilingualText(
                "Allows the app to read the mobile number linked to your SIM card.",
                "ನಿಮ್ಮ ಸಿಮ್ ಕಾರ್ಡ್‌ನಲ್ಲಿರುವ ಮೊಬೈಲ್ ನಂಬರ್ ಅನ್ನು ತಿಳಿದುಕೊಳ್ಳಲು ಅನುಮತಿಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Your personal phone number can be collected for spam calls, telemarketing, or phishing.",
                "ನಿಮ್ಮ ಮೊಬೈಲ್ ನಂಬರ್ ಅನ್ನು ಸ್ಪ್ಯಾಮ್ ಕರೆಗಳು ಅಥವಾ ಮೋಸದ ಸಂದೇಶಗಳಿಗಾಗಿ ಬಳಸಬಹುದು."
            )
        ),
        "ANSWER_PHONE_CALLS" to PermissionTextSpec(
            title = BilingualText("Auto-Answer Calls", "ಕರೆಗಳನ್ನು ತಾನಾಗಿಯೇ ಸ್ವೀಕರಿಸುವುದು"),
            category = BilingualText("Phone Calls", "ಫೋನ್ ಕರೆಗಳು"),
            simpleMeaning = BilingualText(
                "Can accept incoming phone calls automatically without you touching the screen.",
                "ನೀವು ಪರದೆ ಮುಟ್ಟದೆಯೇ ಬರುವ ಕರೆಗಳನ್ನು ತಾನಾಗಿಯೇ ರಿಸೀವ್ ಮಾಡಬಲ್ಲದು."
            ),
            possibleDamage = BilingualText(
                "Attackers can silently answer verification calls or listen in via an auto-answered call.",
                "ವಂಚಕರು ದೃಢೀಕರಣ ಕರೆಗಳನ್ನು (Verification calls) ತಾವೇ ಸ್ವೀಕರಿಸಿ ಮೋಸ ಮಾಡಬಹುದು."
            )
        ),
        "READ_EXTERNAL_STORAGE" to PermissionTextSpec(
            title = BilingualText("Read Photos & Files", "ಫೋಟೋ ಮತ್ತು ಫೈಲ್‌ಗಳನ್ನು ಓದುವುದು"),
            category = BilingualText("Storage", "ಸಂಗ್ರಹಣೆ (Storage)"),
            simpleMeaning = BilingualText(
                "Can open and view photos, videos, downloads, and documents on your phone.",
                "ನಿಮ್ಮ ಫೋನ್‌ನಲ್ಲಿರುವ ಫೋಟೋಗಳು, ವಿಡಿಯೋಗಳು ಮತ್ತು ಡಾಕ್ಯುಮೆಂಟ್‌ಗಳನ್ನು ನೋಡಬಲ್ಲದು."
            ),
            possibleDamage = BilingualText(
                "Sensitive screenshots (like passwords, QR codes, or ID cards) can be copied silently.",
                "ನಿಮ್ಮ ಫೋನ್‌ನಲ್ಲಿರುವ ಪಾಸ್‌ವರ್ಡ್ ಸ್ಕ್ರೀನ್‌ಶಾಟ್‌ಗಳು, ಫೋಟೋಗಳು ಮತ್ತು ದಾಖಲೆಗಳನ್ನು ಕದಿಯಬಹುದು."
            )
        ),
        "WRITE_EXTERNAL_STORAGE" to PermissionTextSpec(
            title = BilingualText("Modify or Delete Files", "ಫೈಲ್‌ಗಳನ್ನು ಬದಲಿಸುವುದು ಅಥವಾ ಅಳಿಸುವುದು"),
            category = BilingualText("Storage", "ಸಂಗ್ರಹಣೆ (Storage)"),
            simpleMeaning = BilingualText(
                "Can save, edit, or delete files in your phone's shared folders.",
                "ನಿಮ್ಮ ಫೋನ್‌ನಲ್ಲಿರುವ ಫೈಲ್‌ಗಳನ್ನು ಬದಲಾಯಿಸಲು, ಸೇರಿಸಲು ಅಥವಾ ಅಳಿಸಲು ಸಾಧ್ಯ."
            ),
            possibleDamage = BilingualText(
                "Can corrupt or delete your personal files or drop hidden malicious files onto storage.",
                "ನಿಮ್ಮ ಮುಖ್ಯ ಫೈಲ್‌ಗಳನ್ನು ಅಳಿಸಬಹುದು ಅಥವಾ ಫೋನ್‌ನಲ್ಲಿ ಕೆಟ್ಟ ಫೈಲ್‌ಗಳನ್ನು ಉಳಿಸಬಹುದು."
            )
        ),
        "READ_MEDIA_IMAGES" to PermissionTextSpec(
            title = BilingualText("Access Your Photos", "ನಿಮ್ಮ ಫೋಟೋಗಳನ್ನು ನೋಡುವುದು"),
            category = BilingualText("Storage", "ಸಂಗ್ರಹಣೆ (Storage)"),
            simpleMeaning = BilingualText(
                "Allows the app to view all pictures and screenshots in your gallery.",
                "ನಿಮ್ಮ ಗ್ಯಾಲರಿಯಲ್ಲಿರುವ ಎಲ್ಲಾ ಚಿತ್ರಗಳು ಮತ್ತು ಸ್ಕ್ರೀನ್‌ಶಾಟ್‌ಗಳನ್ನು ನೋಡಬಲ್ಲದು."
            ),
            possibleDamage = BilingualText(
                "Private family photos or ID document pictures can be uploaded without your knowledge.",
                "ನಿಮ್ಮ ಖಾಸಗಿ ಫೋಟೋಗಳು ಅಥವಾ ಗುರುತಿನ ಚೀಟಿಯ ಚಿತ್ರಗಳನ್ನು ನಿಮ್ಮ ಅರಿವಿಲ್ಲದೆ ಅಪ್‌ಲೋಡ್ ಮಾಡಬಹುದು."
            )
        ),
        "READ_MEDIA_VIDEO" to PermissionTextSpec(
            title = BilingualText("Access Your Videos", "ನಿಮ್ಮ ವಿಡಿಯೋಗಳನ್ನು ನೋಡುವುದು"),
            category = BilingualText("Storage", "ಸಂಗ್ರಹಣೆ (Storage)"),
            simpleMeaning = BilingualText(
                "Allows the app to view videos stored in your phone gallery.",
                "ನಿಮ್ಮ ಫೋನ್ ಗ್ಯಾಲರಿಯಲ್ಲಿರುವ ವಿಡಿಯೋಗಳನ್ನು ನೋಡಲು ಅನುಮತಿಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Personal video clips could be scanned or uploaded to external servers.",
                "ನಿಮ್ಮ ಖಾಸಗಿ ವಿಡಿಯೋಗಳನ್ನು ಹೊರಗಿನ ಸರ್ವರ್‌ಗಳಿಗೆ ಕಳುಹಿಸುವ ಅಪಾಯವಿದೆ."
            )
        ),
        "READ_MEDIA_AUDIO" to PermissionTextSpec(
            title = BilingualText("Access Audio & Recordings", "ಆಡಿಯೋ ಮತ್ತು ರೆಕಾರ್ಡಿಂಗ್ ಫೈಲ್ ನೋಡುವುದು"),
            category = BilingualText("Storage", "ಸಂಗ್ರಹಣೆ (Storage)"),
            simpleMeaning = BilingualText(
                "Can access music files, voice notes, and call recordings saved on your device.",
                "ನಿಮ್ಮ ಫೋನ್‌ನಲ್ಲಿರುವ ಹಾಡುಗಳು, ಧ್ವನಿ ಸಂದೇಶಗಳು ಮತ್ತು ರೆಕಾರ್ಡಿಂಗ್‌ಗಳನ್ನು ಓದಬಲ್ಲದು."
            ),
            possibleDamage = BilingualText(
                "Saved private voice notes or call recordings can be accessed and copied.",
                "ನೀವು ಉಳಿಸಿರುವ ಖಾಸಗಿ ಧ್ವನಿ ರೆಕಾರ್ಡಿಂಗ್‌ಗಳನ್ನು ಕೇಳಬಹುದು ಮತ್ತು ಕದಿಯಬಹುದು."
            )
        ),
        "READ_CALENDAR" to PermissionTextSpec(
            title = BilingualText("Read Your Calendar", "ನಿಮ್ಮ ಕ್ಯಾಲೆಂಡರ್ ವೇಳಾಪಟ್ಟಿ ನೋಡುವುದು"),
            category = BilingualText("Personal Info", "ವೈಯಕ್ತಿಕ ಮಾಹಿತಿ"),
            simpleMeaning = BilingualText(
                "Can see your scheduled meetings, birthdays, reminders, and event notes.",
                "ನಿಮ್ಮ ಕ್ಯಾಲೆಂಡರ್‌ನಲ್ಲಿರುವ ಮೀಟಿಂಗ್, ಹುಟ್ಟುಹಬ್ಬ ಮತ್ತು ಪ್ರಮುಖ ದಿನಾಂಕಗಳ ವಿವರ ನೋಡಬಲ್ಲದು."
            ),
            possibleDamage = BilingualText(
                "Exposes your private appointments, travel dates, and meeting contacts.",
                "ನಿಮ್ಮ ಖಾಸಗಿ ಭೇಟಿಗಳು, ಪ್ರಯಾಣದ ದಿನಾಂಕಗಳು ಮತ್ತು ಕೆಲಸದ ವಿವರಗಳು ಬಹಿರಂಗವಾಗಬಹುದು."
            )
        ),
        "WRITE_CALENDAR" to PermissionTextSpec(
            title = BilingualText("Add or Edit Calendar Events", "ಕ್ಯಾಲೆಂಡರ್ ಕಾರ್ಯಕ್ರಮ ಸೇರಿಸುವುದು/ತಿದ್ದುವುದು"),
            category = BilingualText("Personal Info", "ವೈಯಕ್ತಿಕ ಮಾಹಿತಿ"),
            simpleMeaning = BilingualText(
                "Can create new events or delete existing reminders in your calendar.",
                "ನಿಮ್ಮ ಕ್ಯಾಲೆಂಡರ್‌ನಲ್ಲಿ ಹೊಸ ಕಾರ್ಯಕ್ರಮ ಸೇರಿಸಬಹುದು ಅಥವಾ ಹಳೆಯದನ್ನು ಅಳಿಸಬಹುದು."
            ),
            possibleDamage = BilingualText(
                "Adware uses this to flood your calendar with fake spam alerts and scam links.",
                "ಕೆಟ್ಟ ಆ್ಯಪ್‌ಗಳು ನಿಮ್ಮ ಕ್ಯಾಲೆಂಡರ್‌ನಲ್ಲಿ ನಕಲಿ ಎಚ್ಚರಿಕೆಗಳು ಮತ್ತು ಮೋಸದ ಲಿಂಕ್‌ಗಳನ್ನು ತುಂಬಬಹುದು."
            )
        ),
        "BODY_SENSORS" to PermissionTextSpec(
            title = BilingualText("Read Health & Body Sensors", "ಆರೋಗ್ಯ ಮತ್ತು ದೇಹದ ಸೆನ್ಸರ್‌ಗಳನ್ನು ಓದುವುದು"),
            category = BilingualText("Health", "ಆರೋಗ್ಯ"),
            simpleMeaning = BilingualText(
                "Can read data from health sensors like heart rate monitors.",
                "ಹೃದಯ ಬಡಿತದಂತಹ ಆರೋಗ್ಯ ಸೆನ್ಸರ್ ಮಾಹಿತಿಯನ್ನು ಓದಬಲ್ಲದು."
            ),
            possibleDamage = BilingualText(
                "Sensitive personal health measurements could be collected or shared without consent.",
                "ನಿಮ್ಮ ವೈಯಕ್ತಿಕ ಆರೋಗ್ಯದ ಮಾಹಿತಿಯು ಅನುಮತಿಯಿಲ್ಲದೆ ಹಂಚಿಕೆಯಾಗಬಹುದು."
            )
        ),
        "BODY_SENSORS_BACKGROUND" to PermissionTextSpec(
            title = BilingualText("24/7 Health Sensor Access", "ಹಿನ್ನೆಲೆಯಲ್ಲಿ ಆರೋಗ್ಯ ಸೆನ್ಸರ್ ನಿಗಾ"),
            category = BilingualText("Health", "ಆರೋಗ್ಯ"),
            simpleMeaning = BilingualText(
                "Reads body sensor data continuously even when the app is closed.",
                "ಆ್ಯಪ್ ಮುಚ್ಚಿದ್ದರೂ ಸತತವಾಗಿ ನಿಮ್ಮ ದೇಹದ ಆರೋಗ್ಯ ಸೆನ್ಸರ್ ಡೇಟಾವನ್ನು ಸಂಗ್ರಹಿಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Continuous health profiling without active user awareness.",
                "ನಿಮ್ಮ ಅರಿವಿಲ್ಲದೆ ಸತತವಾಗಿ ಆರೋಗ್ಯದ ಮಾಹಿತಿಯನ್ನು ಸಂಗ್ರಹಿಸಬಹುದು."
            )
        ),
        "ACTIVITY_RECOGNITION" to PermissionTextSpec(
            title = BilingualText("Detect Physical Movement", "ನೀವು ನಡೆಯುತ್ತಿದ್ದೀರಾ/ಪ್ರಯಾಣಿಸುತ್ತಿದ್ದೀರಾ ತಿಳಿಯುವುದು"),
            category = BilingualText("Activity", "ಚಟುವಟಿಕೆ"),
            simpleMeaning = BilingualText(
                "Can detect if you are walking, running, cycling, or driving in a vehicle.",
                "ನೀವು ನಡೆಯುತ್ತಿದ್ದೀರಾ, ಓಡುತ್ತಿದ್ದೀರಾ ಅಥವಾ ವಾಹನದಲ್ಲಿ ಹೋಗುತ್ತಿದ್ದೀರಾ ಎಂದು ತಿಳಿಯಬಲ್ಲದು."
            ),
            possibleDamage = BilingualText(
                "Tracks your physical routine and movement patterns throughout the day.",
                "ದಿನವಿಡೀ ನಿಮ್ಮ ಚಲನವಲನ ಮತ್ತು ದಿನಚರಿಯನ್ನು ಪತ್ತೆಹಚ್ಚಬಹುದು."
            )
        ),
        "BLUETOOTH_SCAN" to PermissionTextSpec(
            title = BilingualText("Scan Nearby Bluetooth Devices", "ಹತ್ತಿರದ ಬ್ಲೂಟೂತ್ ಸಾಧನಗಳನ್ನು ಹುಡುಕುವುದು"),
            category = BilingualText("Connectivity", "ಸಂಪರ್ಕ"),
            simpleMeaning = BilingualText(
                "Searches for nearby Bluetooth headphones, watches, and beacons.",
                "ಸುತ್ತಮುತ್ತಲಿನ ಬ್ಲೂಟೂತ್ ಸಾಧನಗಳು ಮತ್ತು ಬೀಕನ್‌ಗಳನ್ನು ಸ್ಕ್ಯಾನ್ ಮಾಡಬಲ್ಲದು."
            ),
            possibleDamage = BilingualText(
                "Can indirectly figure out your indoor location (like inside shops or malls) without GPS.",
                "ಜಿಪಿಎಸ್ ಇಲ್ಲದೆಯೂ ನೀವು ಯಾವ ಅಂಗಡಿ ಅಥವಾ ಸ್ಥಳದಲ್ಲಿದ್ದೀರಿ ಎಂಬುದನ್ನು ಪತ್ತೆಹಚ್ಚಬಹುದು."
            )
        ),
        "BLUETOOTH_CONNECT" to PermissionTextSpec(
            title = BilingualText("Connect to Bluetooth Devices", "ಬ್ಲೂಟೂತ್ ಸಾಧನಗಳಿಗೆ ಸಂಪರ್ಕಿಸುವುದು"),
            category = BilingualText("Connectivity", "ಸಂಪರ್ಕ"),
            simpleMeaning = BilingualText(
                "Can communicate with already-paired Bluetooth speakers, watches, or car kits.",
                "ಈಗಾಗಲೇ ಜೋಡಿಸಿರುವ (Paired) ಬ್ಲೂಟೂತ್ ಸಾಧನಗಳೊಂದಿಗೆ ಸಂಪರ್ಕ ಸಾಧಿಸಬಲ್ಲದು."
            ),
            possibleDamage = BilingualText(
                "Could access audio routing or connected accessory metadata unexpectedly.",
                "ಸಂಪರ್ಕಿತ ಸಾಧನಗಳ ಮಾಹಿತಿ ಅಥವಾ ಆಡಿಯೋವನ್ನು ನಿಯಂತ್ರಿಸಬಹುದು."
            )
        ),
        "BLUETOOTH_ADVERTISE" to PermissionTextSpec(
            title = BilingualText("Broadcast Bluetooth Signal", "ಬ್ಲೂಟೂತ್ ಸಿಗ್ನಲ್ ಪ್ರಸಾರ ಮಾಡುವುದು"),
            category = BilingualText("Connectivity", "ಸಂಪರ್ಕ"),
            simpleMeaning = BilingualText(
                "Makes your phone visible via Bluetooth to nearby devices.",
                "ಹತ್ತಿರದ ಇತರ ಸಾಧನಗಳಿಗೆ ನಿಮ್ಮ ಫೋನ್ ಅನ್ನು ಬ್ಲೂಟೂತ್ ಮೂಲಕ ತೋರಿಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Allows nearby scanners to detect your presence.",
                "ಹತ್ತಿರದ ಸ್ಕ್ಯಾನರ್‌ಗಳು ನಿಮ್ಮ ಇರುವಿಕೆಯನ್ನು ಗುರುತಿಸಲು ಸಾಧ್ಯವಾಗುತ್ತದೆ."
            )
        ),
        "POST_NOTIFICATIONS" to PermissionTextSpec(
            title = BilingualText("Show Notifications", "ನೋಟಿಫಿಕೇಶನ್ ತೋರಿಸುವುದು"),
            category = BilingualText("Notifications", "ಸೂಚನೆಗಳು"),
            simpleMeaning = BilingualText(
                "Lets the app send alerts and pop-up notifications to your status bar.",
                "ನಿಮ್ಮ ಫೋನ್ ಪರದೆಯ ಮೇಲೆ ಸಂದೇಶಗಳು ಮತ್ತು ಎಚ್ಚರಿಕೆಗಳನ್ನು ತೋರಿಸಲು ಅನುಮತಿಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Can spam you with misleading ads or fake system-warning notifications.",
                "ನಕಲಿ ಜಾಹೀರಾತುಗಳು ಅಥವಾ ಮೋಸದ ಸಿಸ್ಟಮ್ ಎಚ್ಚರಿಕೆಗಳನ್ನು ಕಳುಹಿಸಿ ತೊಂದರೆ ನೀಡಬಹುದು."
            )
        )
    )

    // Helpful explanations for common Normal permissions in super simple language
    val normalSpecs: Map<String, PermissionTextSpec> = mapOf(
        "INTERNET" to PermissionTextSpec(
            title = BilingualText("Use Internet", "ಇಂಟರ್ನೆಟ್ ಬಳಕೆ"),
            category = BilingualText("Internet", "ಇಂಟರ್ನೆಟ್"),
            simpleMeaning = BilingualText(
                "Lets the app connect to the internet using your Wi-Fi or mobile data.",
                "ವೈ-ಫೈ ಅಥವಾ ಮೊಬೈಲ್ ಡೇಟಾ ಮೂಲಕ ಇಂಟರ್ನೆಟ್ ಬಳಸಲು ಅನುಮತಿಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Safe by itself. Only risky if the app also has SMS, Contacts, or Camera access to send your data online.",
                "ಇದರಿಂದ ಮಾತ್ರ ಅಪಾಯವಿಲ್ಲ. ಆದರೆ ಎಸ್‌ಎಂಎಸ್/ಕಾಂಟ್ಯಾಕ್ಟ್ಸ್ ಅನುಮತಿ ಇದ್ದರೆ ನಿಮ್ಮ ಮಾಹಿತಿಯನ್ನು ಹೊರಗೆ ಕಳುಹಿಸಬಹುದು."
            )
        ),
        "ACCESS_NETWORK_STATE" to PermissionTextSpec(
            title = BilingualText("Check If Internet Is On", "ಇಂಟರ್ನೆಟ್ ಆನ್ ಇದೆಯೇ ಎಂದು ನೋಡುವುದು"),
            category = BilingualText("Internet", "ಇಂಟರ್ನೆಟ್"),
            simpleMeaning = BilingualText(
                "Checks whether your phone is online or offline before loading pages.",
                "ಪುಟಗಳನ್ನು ತೆರೆಯುವ ಮುನ್ನ ಫೋನ್ ಆನ್‌ಲೈನ್ ಇದೆಯೇ ಅಥವಾ ಆಫ್‌ಲೈನ್ ಇದೆಯೇ ಎಂದು ಪರಿಶೀಲಿಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Completely safe — cannot read your data or activity.",
                "ಸಂಪೂರ್ಣ ಸುರಕ್ಷಿತ — ನಿಮ್ಮ ಯಾವುದೇ ಮಾಹಿತಿಯನ್ನು ಓದಲು ಸಾಧ್ಯವಿಲ್ಲ."
            )
        ),
        "CHANGE_NETWORK_STATE" to PermissionTextSpec(
            title = BilingualText("Switch Mobile Network", "ಮೊಬೈಲ್ ನೆಟ್‌ವರ್ಕ್ ಬದಲಾಯಿಸುವುದು"),
            category = BilingualText("Internet", "ಇಂಟರ್ನೆಟ್"),
            simpleMeaning = BilingualText(
                "Allows the app to switch between Wi-Fi and mobile data connections.",
                "ವೈ-ಫೈ ಮತ್ತು ಮೊಬೈಲ್ ಡೇಟಾ ಸಂಪರ್ಕಗಳ ನಡುವೆ ಬದಲಾಯಿಸಲು ಸಹಾಯ ಮಾಡುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Safe — cannot steal personal data, though switching to mobile data can use your data pack.",
                "ಸುರಕ್ಷಿತ — ವೈಯಕ್ತಿಕ ಮಾಹಿತಿಗೆ ಹಾನಿಯಿಲ್ಲ, ಆದರೆ ಮೊಬೈಲ್ ಡೇಟಾ ಖರ್ಚಾಗಬಹುದು."
            )
        ),
        "ACCESS_WIFI_STATE" to PermissionTextSpec(
            title = BilingualText("Check Wi-Fi Connection", "ವೈ-ಫೈ ಸಂಪರ್ಕ ನೋಡುವುದು"),
            category = BilingualText("Wi-Fi", "ವೈ-ಫೈ"),
            simpleMeaning = BilingualText(
                "Checks if your Wi-Fi is turned on and how strong the signal is.",
                "ನಿಮ್ಮ ಫೋನ್‌ನಲ್ಲಿ ವೈ-ಫೈ ಆನ್ ಇದೆಯೇ ಮತ್ತು ಸಿಗ್ನಲ್ ಎಷ್ಟಿದೆ ಎಂದು ನೋಡುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Safe — only checks Wi-Fi status without reading your files or chats.",
                "ಸುರಕ್ಷಿತ — ಕೇವಲ ವೈ-ಫೈ ಸ್ಥಿತಿ ನೋಡುತ್ತದೆ, ನಿಮ್ಮ ಫೈಲ್ ಅಥವಾ ಚಾಟ್ ಓದುವುದಿಲ್ಲ."
            )
        ),
        "CHANGE_WIFI_STATE" to PermissionTextSpec(
            title = BilingualText("Turn Wi-Fi On or Off", "ವೈ-ಫೈ ಆನ್ ಅಥವಾ ಆಫ್ ಮಾಡುವುದು"),
            category = BilingualText("Wi-Fi", "ವೈ-ಫೈ"),
            simpleMeaning = BilingualText(
                "Lets the app connect to Wi-Fi devices (like smartwatches, printers, or cameras).",
                "ಸ್ಮಾರ್ಟ್‌ವಾಚ್, ಪ್ರಿಂಟರ್ ಅಥವಾ ಕ್ಯಾಮೆರಾಗೆ ಜೋಡಿಸಲು ವೈ-ಫೈ ಆನ್/ಆಫ್ ಮಾಡುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Mostly safe — mainly used by file-sharing and smart-home apps.",
                "ಸಾಮಾನ್ಯವಾಗಿ ಸುರಕ್ಷಿತ — ಫೈಲ್ ಶೇರಿಂಗ್ ಮತ್ತು ಸ್ಮಾರ್ಟ್ ಸಾಧನಗಳ ಆ್ಯಪ್‌ಗಳು ಇದನ್ನು ಬಳಸುತ್ತವೆ."
            )
        ),
        "CHANGE_WIFI_MULTICAST_STATE" to PermissionTextSpec(
            title = BilingualText("Find Smart Devices on Wi-Fi", "ವೈ-ಫೈನಲ್ಲಿರುವ ಸಾಧನಗಳನ್ನು ಹುಡುಕುವುದು"),
            category = BilingualText("Wi-Fi", "ವೈ-ಫೈ"),
            simpleMeaning = BilingualText(
                "Helps the app discover nearby smart TVs, speakers, or printers on the same Wi-Fi.",
                "ಅದೇ ವೈ-ಫೈನಲ್ಲಿರುವ ಸ್ಮಾರ್ಟ್ ಟಿವಿ, ಸ್ಪೀಕರ್ ಅಥವಾ ಪ್ರಿಂಟರ್ ಹುಡುಕಲು ಬಳಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Safe — only used to connect to nearby home devices.",
                "ಸುರಕ್ಷಿತ — ಮನೆಯ ಹತ್ತಿರದ ಸಾಧನಗಳಿಗೆ ಸಂಪರ್ಕಿಸಲು ಮಾತ್ರ ಬಳಸಲಾಗುತ್ತದೆ."
            )
        ),
        "VIBRATE" to PermissionTextSpec(
            title = BilingualText("Vibrate Phone", "ಫೋನ್ ವೈಬ್ರೇಟ್ ಮಾಡುವುದು"),
            category = BilingualText("Phone Feedback", "ಫೋನ್ ಸ್ಪಂದನೆ"),
            simpleMeaning = BilingualText(
                "Makes your phone vibrate when you get a message or tap a button.",
                "ಸಂದೇಶ ಬಂದಾಗ ಅಥವಾ ಬಟನ್ ಒತ್ತಿದಾಗ ಫೋನ್ ವೈಬ್ರೇಟ್ ಆಗುವಂತೆ ಮಾಡುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Completely safe — causes no harm to privacy or money.",
                "ಸಂಪೂರ್ಣ ಸುರಕ್ಷಿತ — ನಿಮ್ಮ ಮಾಹಿತಿ ಅಥವಾ ಹಣಕ್ಕೆ ಯಾವುದೇ ಹಾನಿಯಿಲ್ಲ."
            )
        ),
        "FLASHLIGHT" to PermissionTextSpec(
            title = BilingualText("Use Phone Torch / Flash", "ಫೋನ್ ಟಾರ್ಚ್ (Flash) ಬಳಸುವುದು"),
            category = BilingualText("Hardware", "ಹಾರ್ಡ್‌ವೇರ್"),
            simpleMeaning = BilingualText(
                "Allows the app to turn your phone's back flashlight on and off.",
                "ನಿಮ್ಮ ಫೋನ್‌ನ ಹಿಂಭಾಗದ ಟಾರ್ಚ್ ಲೈಟ್ ಆನ್ ಮತ್ತು ಆಫ್ ಮಾಡಲು ಅನುಮತಿಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Completely safe — only controls the torch light.",
                "ಸಂಪೂರ್ಣ ಸುರಕ್ಷಿತ — ಕೇವಲ ಟಾರ್ಚ್ ಲೈಟ್ ನಿಯಂತ್ರಿಸುತ್ತದೆ."
            )
        ),
        "WAKE_LOCK" to PermissionTextSpec(
            title = BilingualText("Keep Phone Screen On", "ಫೋನ್ ಪರದೆಯನ್ನು ಆನ್ ಆಗಿಡುವುದು"),
            category = BilingualText("Screen & Battery", "ಪರದೆ ಮತ್ತು ಬ್ಯಾಟರಿ"),
            simpleMeaning = BilingualText(
                "Stops your screen from turning off while watching videos, reading, or downloading.",
                "ವಿಡಿಯೋ ನೋಡುವಾಗ ಅಥವಾ ಡೌನ್‌ಲೋಡ್ ಆಗುವಾಗ ಪರದೆ ತಾನಾಗಿಯೇ ಆಫ್ ಆಗದಂತೆ ತಡೆಯುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Safe for privacy — only uses a bit more battery while active.",
                "ಖಾಸಗಿತನಕ್ಕೆ ಸುರಕ್ಷಿತ — ಬಳಕೆಯಲ್ಲಿದ್ದಾಗ ಸ್ವಲ್ಪ ಬ್ಯಾಟರಿ ಹೆಚ್ಚು ಖರ್ಚಾಗಬಹುದು."
            )
        ),
        "FOREGROUND_SERVICE" to PermissionTextSpec(
            title = BilingualText("Keep Working in Background", "ಹಿನ್ನೆಲೆಯಲ್ಲಿ ಕೆಲಸ ಮುಂದುವರಿಸುವುದು"),
            category = BilingualText("Background", "ಹಿನ್ನೆಲೆ"),
            simpleMeaning = BilingualText(
                "Lets the app finish tasks (like music, navigation, or downloads) while showing a small notification.",
                "ನೋಟಿಫಿಕೇಶನ್ ತೋರಿಸುತ್ತಾ ಹಾಡು ಕೇಳುವ, ನಕ್ಷೆ ತೋರಿಸುವ ಅಥವಾ ಡೌನ್‌ಲೋಡ್ ಕೆಲಸವನ್ನು ಮುಂದುವರಿಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Usually safe — may use extra battery or mobile data if left running long.",
                "ಸಾಮಾನ್ಯವಾಗಿ ಸುರಕ್ಷಿತ — ದೀರ್ಘಕಾಲ ನಡೆದರೆ ಹೆಚ್ಚು ಬ್ಯಾಟರಿ ಮತ್ತು ಡೇಟಾ ಬಳಸಬಹುದು."
            )
        ),
        "SCHEDULE_EXACT_ALARM" to PermissionTextSpec(
            title = BilingualText("Set Exact Alarms & Reminders", "ನಿಖರ ಸಮಯದ ಅಲಾರಂ ಮತ್ತು ಜ್ಞಾಪನೆ ಇಡುವುದು"),
            category = BilingualText("Reminders", "ಜ್ಞಾಪನೆಗಳು"),
            simpleMeaning = BilingualText(
                "Lets the app ring alarms or show reminders at the exact minute you choose.",
                "ನೀವು ನಿಗದಿಪಡಿಸಿದ ನಿಖರ ಸಮಯಕ್ಕೆ ಅಲಾರಂ ಅಥವಾ ಜ್ಞಾಪನೆ ತೋರಿಸಲು ಅನುಮತಿಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Safe — used by alarm clocks, medicine reminders, and calendar apps.",
                "ಸುರಕ್ಷಿತ — ಅಲಾರಂ, ಔಷಧಿ ಜ್ಞಾಪನೆ ಮತ್ತು ಕ್ಯಾಲೆಂಡರ್ ಆ್ಯಪ್‌ಗಳು ಇದನ್ನು ಬಳಸುತ್ತವೆ."
            )
        ),
        "USE_EXACT_ALARM" to PermissionTextSpec(
            title = BilingualText("Trigger Timed Alarms", "ಸಮಯಕ್ಕೆ ಸರಿಯಾಗಿ ಅಲಾರಂ ಹಾಕುವುದು"),
            category = BilingualText("Reminders", "ಜ್ಞಾಪನೆಗಳು"),
            simpleMeaning = BilingualText(
                "Allows alarm and timer apps to ring on time even when the phone is locked.",
                "ಫೋನ್ ಲಾಕ್ ಆಗಿದ್ದರೂ ಅಲಾರಂ ಮತ್ತು ಟೈಮರ್ ಸಮಯಕ್ಕೆ ಸರಿಯಾಗಿ ಬಾರಿಸಲು ಸಹಾಯ ಮಾಡುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Safe — cannot access your personal data.",
                "ಸುರಕ್ಷಿತ — ನಿಮ್ಮ ಖಾಸಗಿ ಮಾಹಿತಿಯನ್ನು ನೋಡಲು ಸಾಧ್ಯವಿಲ್ಲ."
            )
        ),
        "USE_BIOMETRIC" to PermissionTextSpec(
            title = BilingualText("Use Fingerprint / Face Lock", "ಫಿಂಗರ್‌ಪ್ರಿಂಟ್ / ಫೇಸ್ ಲಾಕ್ ಬಳಕೆ"),
            category = BilingualText("App Lock", "ಆ್ಯಪ್ ಲಾಕ್"),
            simpleMeaning = BilingualText(
                "Lets you unlock the app using your fingerprint or face instead of typing a password.",
                "ಪಾಸ್‌ವರ್ಡ್ ಟೈಪ್ ಮಾಡುವ ಬದಲು ನಿಮ್ಮ ಫಿಂಗರ್‌ಪ್ರಿಂಟ್ ಅಥವಾ ಮುಖದ ಮೂಲಕ ಆ್ಯಪ್ ತೆರೆಯಲು ಬಳಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Completely safe — Android checks your fingerprint privately and never shares it with the app.",
                "ಸಂಪೂರ್ಣ ಸುರಕ್ಷಿತ — ನಿಮ್ಮ ಫಿಂಗರ್‌ಪ್ರಿಂಟ್ ಮಾಹಿತಿಯನ್ನು ಆಂಡ್ರಾಯ್ಡ್ ಆ್ಯಪ್‌ಗೆ ನೀಡುವುದಿಲ್ಲ."
            )
        ),
        "USE_FINGERPRINT" to PermissionTextSpec(
            title = BilingualText("Use Fingerprint Unlock", "ಫಿಂಗರ್‌ಪ್ರಿಂಟ್ ಅನ್‌ಲಾಕ್ ಬಳಕೆ"),
            category = BilingualText("App Lock", "ಆ್ಯಪ್ ಲಾಕ್"),
            simpleMeaning = BilingualText(
                "Lets you use your fingerprint to log in safely inside the app.",
                "ಆ್ಯಪ್ ಒಳಗೆ ಸುರಕ್ಷಿತವಾಗಿ ಲಾಗಿನ್ ಆಗಲು ನಿಮ್ಮ ಫಿಂಗರ್‌ಪ್ರಿಂಟ್ ಬಳಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Completely safe — your fingerprint stays protected inside your phone.",
                "ಸಂಪೂರ್ಣ ಸುರಕ್ಷಿತ — ನಿಮ್ಮ ಫಿಂಗರ್‌ಪ್ರಿಂಟ್ ಫೋನ್ ಒಳಗೇ ಸುರಕ್ಷಿತವಾಗಿರುತ್ತದೆ."
            )
        ),
        "NFC" to PermissionTextSpec(
            title = BilingualText("Tap-to-Read Cards (NFC)", "ಕಾರ್ಡ್ ಟ್ಯಾಪ್ ಓದುವುದು (NFC)"),
            category = BilingualText("Connectivity", "ಸಂಪರ್ಕ"),
            simpleMeaning = BilingualText(
                "Lets your phone read metro cards, payment cards, or smart tags when you tap them to the back.",
                "ಮೆಟ್ರೋ ಕಾರ್ಡ್ ಅಥವಾ ಸ್ಮಾರ್ಟ್ ಟ್ಯಾಗ್‌ಗಳನ್ನು ಫೋನ್ ಹಿಂಭಾಗಕ್ಕೆ ತಾಗಿಸಿದಾಗ ಓದಲು ಬಳಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Safe — only works when you physically touch a card to your phone.",
                "ಸುರಕ್ಷಿತ — ನೀವು ಕಾರ್ಡ್ ಅನ್ನು ಫೋನ್‌ಗೆ ತಾಗಿಸಿದಾಗ ಮಾತ್ರ ಕೆಲಸ ಮಾಡುತ್ತದೆ."
            )
        ),
        "BLUETOOTH" to PermissionTextSpec(
            title = BilingualText("Use Bluetooth", "ಬ್ಲೂಟೂತ್ ಬಳಕೆ"),
            category = BilingualText("Connectivity", "ಸಂಪರ್ಕ"),
            simpleMeaning = BilingualText(
                "Lets the app connect to Bluetooth earphones, speakers, or smartwatches.",
                "ಬ್ಲೂಟೂತ್ ಇಯರ್‌ಫೋನ್, ಸ್ಪೀಕರ್ ಅಥವಾ ಸ್ಮಾರ್ಟ್‌ವಾಚ್‌ಗೆ ಸಂಪರ್ಕಿಸಲು ಅನುಮತಿಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Safe — only connects to wireless accessories.",
                "ಸುರಕ್ಷಿತ — ವೈರ್‌ಲೆಸ್ ಸಾಧನಗಳಿಗೆ ಸಂಪರ್ಕಿಸಲು ಮಾತ್ರ ಬಳಸಲಾಗುತ್ತದೆ."
            )
        ),
        "BLUETOOTH_ADMIN" to PermissionTextSpec(
            title = BilingualText("Manage Bluetooth Pairing", "ಬ್ಲೂಟೂತ್ ಜೋಡಣೆ ನಿರ್ವಹಣೆ"),
            category = BilingualText("Connectivity", "ಸಂಪರ್ಕ"),
            simpleMeaning = BilingualText(
                "Lets the app turn Bluetooth on/off and search for nearby accessories to pair.",
                "ಬ್ಲೂಟೂತ್ ಆನ್/ಆಫ್ ಮಾಡಲು ಮತ್ತು ಹತ್ತಿರದ ಸಾಧನಗಳನ್ನು ಜೋಡಿಸಲು (Pair) ಬಳಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Low risk — used to pair watches or speakers.",
                "ಕಡಿಮೆ ಅಪಾಯ — ವಾಚ್ ಅಥವಾ ಸ್ಪೀಕರ್ ಜೋಡಿಸಲು ಬಳಸಲಾಗುತ್ತದೆ."
            )
        ),
        "MODIFY_AUDIO_SETTINGS" to PermissionTextSpec(
            title = BilingualText("Adjust Sound & Speaker", "ಶಬ್ದ ಮತ್ತು ಸ್ಪೀಕರ್ ನಿಯಂತ್ರಣ"),
            category = BilingualText("Audio", "ಧ್ವನಿ"),
            simpleMeaning = BilingualText(
                "Lets the app change speakerphone, headset audio, or volume balance during calls or media.",
                "ಕರೆ ಅಥವಾ ವಿಡಿಯೋ ಸಮಯದಲ್ಲಿ ಸ್ಪೀಕರ್, ಹೆಡ್‌ಸೆಟ್ ಮತ್ತು ಶಬ್ದವನ್ನು ಸರಿಹೊಂದಿಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Completely safe — cannot record your voice or listen to you.",
                "ಸಂಪೂರ್ಣ ಸುರಕ್ಷಿತ — ನಿಮ್ಮ ಧ್ವನಿಯನ್ನು ರೆಕಾರ್ಡ್ ಮಾಡಲು ಸಾಧ್ಯವಿಲ್ಲ."
            )
        ),
        "SET_WALLPAPER" to PermissionTextSpec(
            title = BilingualText("Change Phone Wallpaper", "ಫೋನ್ ವಾಲ್‌ಪೇಪರ್ ಬದಲಿಸುವುದು"),
            category = BilingualText("Display", "ಪರದೆ"),
            simpleMeaning = BilingualText(
                "Lets the app set a picture as your home screen or lock screen background.",
                "ನಿಮ್ಮ ಫೋನ್‌ನ ಹೋಮ್ ಸ್ಕ್ರೀನ್ ಅಥವಾ ಲಾಕ್ ಸ್ಕ್ರೀನ್ ಚಿತ್ರವನ್ನು ಬದಲಿಸಲು ಅನುಮತಿಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Safe — only changes your background picture.",
                "ಸುರಕ್ಷಿತ — ಕೇವಲ ನಿಮ್ಮ ಹಿನ್ನೆಲೆ ಚಿತ್ರವನ್ನು ಬದಲಿಸುತ್ತದೆ."
            )
        ),
        "SET_WALLPAPER_HINTS" to PermissionTextSpec(
            title = BilingualText("Adjust Wallpaper Size", "ವಾಲ್‌ಪೇಪರ್ ಗಾತ್ರ ಸರಿಹೊಂದಿಸುವುದು"),
            category = BilingualText("Display", "ಪರದೆ"),
            simpleMeaning = BilingualText(
                "Adjusts wallpaper pictures so they fit your screen cleanly.",
                "ವಾಲ್‌ಪೇಪರ್ ಚಿತ್ರಗಳು ನಿಮ್ಮ ಪರದೆಗೆ ಸರಿಯಾಗಿ ಹೊಂದಿಕೊಳ್ಳುವಂತೆ ಮಾಡುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Completely safe — visual display setting only.",
                "ಸಂಪೂರ್ಣ ಸುರಕ್ಷಿತ — ಕೇವಲ ಪರದೆಯ ಗಾತ್ರದ ಸೆಟ್ಟಿಂಗ್ ಮಾತ್ರ."
            )
        ),
        "INSTALL_SHORTCUT" to PermissionTextSpec(
            title = BilingualText("Add Home Screen Shortcut", "ಹೋಮ್ ಸ್ಕ್ರೀನ್ ಶಾರ್ಟ್‌ಕಟ್ ಸೇರಿಸುವುದು"),
            category = BilingualText("Home Screen", "ಹೋಮ್ ಸ್ಕ್ರೀನ್"),
            simpleMeaning = BilingualText(
                "Lets the app place a quick shortcut icon on your phone's home screen.",
                "ನಿಮ್ಮ ಫೋನ್‌ನ ಹೋಮ್ ಸ್ಕ್ರೀನ್ ಮೇಲೆ ಶಾರ್ಟ್‌ಕಟ್ ಐಕಾನ್ ಇರಿಸಲು ಅನುಮತಿಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Safe — at worst can add unwanted shortcut icons on your home screen.",
                "ಸುರಕ್ಷಿತ — ಹೆಚ್ಚೆಂದರೆ ಹೋಮ್ ಸ್ಕ್ರೀನ್‌ನಲ್ಲಿ ಹೆಚ್ಚುವರಿ ಐಕಾನ್ ಹಾಕಬಹುದು."
            )
        ),
        "UNINSTALL_SHORTCUT" to PermissionTextSpec(
            title = BilingualText("Remove Home Screen Shortcut", "ಹೋಮ್ ಸ್ಕ್ರೀನ್ ಶಾರ್ಟ್‌ಕಟ್ ತೆಗೆಯುವುದು"),
            category = BilingualText("Home Screen", "ಹೋಮ್ ಸ್ಕ್ರೀನ್"),
            simpleMeaning = BilingualText(
                "Lets the app remove shortcut icons it previously placed on your home screen.",
                "ಹೋಮ್ ಸ್ಕ್ರೀನ್‌ನಲ್ಲಿರುವ ಶಾರ್ಟ್‌ಕಟ್ ಐಕಾನ್ ತೆಗೆದುಹಾಕಲು ಅನುಮತಿಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Completely safe.",
                "ಸಂಪೂರ್ಣ ಸುರಕ್ಷಿತ."
            )
        ),
        "EXPAND_STATUS_BAR" to PermissionTextSpec(
            title = BilingualText("Open Notification Drawer", "ನೋಟಿಫಿಕೇಶನ್ ಪಟ್ಟಿ ತೆರೆಯುವುದು"),
            category = BilingualText("Display", "ಪರದೆ"),
            simpleMeaning = BilingualText(
                "Lets the app pull down or close the top notification shade.",
                "ಮೇಲಿನ ನೋಟಿಫಿಕೇಶನ್ ಪಟ್ಟಿಯನ್ನು ತೆರೆಯಲು ಅಥವಾ ಮುಚ್ಚಲು ಅನುಮತಿಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Safe — cannot read notifications from other apps.",
                "ಸುರಕ್ಷಿತ — ಇತರ ಆ್ಯಪ್‌ಗಳ ನೋಟಿಫಿಕೇಶನ್ ಓದಲು ಸಾಧ್ಯವಿಲ್ಲ."
            )
        ),
        "DOWNLOAD_WITHOUT_NOTIFICATION" to PermissionTextSpec(
            title = BilingualText("Quiet File Download", "ಸದ್ದಿಲ್ಲದೆ ಫೈಲ್ ಡೌನ್‌ಲೋಡ್"),
            category = BilingualText("Downloads", "ಡೌನ್‌ಲೋಡ್"),
            simpleMeaning = BilingualText(
                "Lets the app download updates or files without showing a progress bar in notifications.",
                "ನೋಟಿಫಿಕೇಶನ್‌ನಲ್ಲಿ ತೋರಿಸದೆಯೇ ಆ್ಯಪ್ ಫೈಲ್‌ಗಳನ್ನು ಡೌನ್‌ಲೋಡ್ ಮಾಡಬಲ್ಲದು."
            ),
            possibleDamage = BilingualText(
                "Mostly safe for normal updates, though it can use mobile data silently in the background.",
                "ಸಾಮಾನ್ಯವಾಗಿ ಸುರಕ್ಷಿತ, ಆದರೆ ಹಿನ್ನೆಲೆಯಲ್ಲಿ ನಿಮ್ಮ ಮೊಬೈಲ್ ಡೇಟಾ ಬಳಸಬಹುದು."
            )
        ),
        "REQUEST_DELETE_PACKAGES" to PermissionTextSpec(
            title = BilingualText("Ask to Uninstall Apps", "ಆ್ಯಪ್ ಅನ್‌ಇನ್‌ಸ್ಟಾಲ್ ಮಾಡಲು ಕೇಳುವುದು"),
            category = BilingualText("App Manager", "ಆ್ಯಪ್ ನಿರ್ವಹಣೆ"),
            simpleMeaning = BilingualText(
                "Lets the app ask for your permission to uninstall another app.",
                "ಬೇರೆ ಆ್ಯಪ್ ಅನ್ನು ಅನ್‌ಇನ್‌ಸ್ಟಾಲ್ ಮಾಡಲು ನಿಮ್ಮ ಅನುಮತಿ ಕೇಳುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Safe — Android always asks you to confirm before removing any app.",
                "ಸುರಕ್ಷಿತ — ನಿಮ್ಮ ಒಪ್ಪಿಗೆ ಇಲ್ಲದೆ ಯಾವುದೇ ಆ್ಯಪ್ ಡಿಲೀಟ್ ಆಗುವುದಿಲ್ಲ."
            )
        ),
        "READ_SYNC_SETTINGS" to PermissionTextSpec(
            title = BilingualText("Check Auto-Sync Setting", "ಸ್ವಯಂ-ಸಿಂಕ್ (Auto-Sync) ಸ್ಥಿತಿ ನೋಡುವುದು"),
            category = BilingualText("Sync", "ಸಿಂಕ್"),
            simpleMeaning = BilingualText(
                "Checks if automatic cloud backup/sync is enabled on your phone.",
                "ಫೋನ್‌ನಲ್ಲಿ ಆಟೋ-ಸಿಂಕ್ ಆನ್ ಇದೆಯೇ ಎಂದು ಪರಿಶೀಲಿಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Completely safe.",
                "ಸಂಪೂರ್ಣ ಸುರಕ್ಷಿತ."
            )
        ),
        "WRITE_SYNC_SETTINGS" to PermissionTextSpec(
            title = BilingualText("Turn Auto-Sync On or Off", "ಆಟೋ-ಸಿಂಕ್ ಆನ್ ಅಥವಾ ಆಫ್ ಮಾಡುವುದು"),
            category = BilingualText("Sync", "ಸಿಂಕ್"),
            simpleMeaning = BilingualText(
                "Lets the app turn cloud syncing on or off for its own account.",
                "ತನ್ನ ಖಾತೆಯ ಮಾಹಿತಿ ಸಿಂಕ್ ಆಗುವುದನ್ನು ಆನ್ ಅಥವಾ ಆಫ್ ಮಾಡಲು ಬಳಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Safe — only affects account syncing.",
                "ಸುರಕ್ಷಿತ — ಕೇವಲ ಖಾತೆ ಸಿಂಕ್ ಸೆಟ್ಟಿಂಗ್‌ಗೆ ಮಾತ್ರ."
            )
        ),
        "KILL_BACKGROUND_PROCESSES" to PermissionTextSpec(
            title = BilingualText("Close Idle Background Apps", "ಹಿನ್ನೆಲೆಯ ಖಾಲಿ ಆ್ಯಪ್ ನಿಲ್ಲಿಸುವುದು"),
            category = BilingualText("Performance", "ವೇಗ"),
            simpleMeaning = BilingualText(
                "Used by cleaner or booster apps to stop paused background apps.",
                "ಫೋನ್ ವೇಗ ಹೆಚ್ಚಿಸಲು ಹಿನ್ನೆಲೆಯಲ್ಲಿ ನಿಂತಿರುವ ಆ್ಯಪ್‌ಗಳನ್ನು ನಿಲ್ಲಿಸಲು ಬಳಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Safe — cannot delete your files or read personal data.",
                "ಸುರಕ್ಷಿತ — ನಿಮ್ಮ ಫೈಲ್ ಅಥವಾ ಖಾಸಗಿ ಮಾಹಿತಿಗೆ ಯಾವುದೇ ಹಾನಿಯಿಲ್ಲ."
            )
        ),
        "DISABLE_KEYGUARD" to PermissionTextSpec(
            title = BilingualText("Wake Up Over Lock Screen", "ಲಾಕ್ ಸ್ಕ್ರೀನ್ ಮೇಲೆ ತೆರೆಯುವುದು"),
            category = BilingualText("Display", "ಪರದೆ"),
            simpleMeaning = BilingualText(
                "Lets alarms or incoming call screens appear without unlocking first.",
                "ಫೋನ್ ಅನ್‌ಲಾಕ್ ಮಾಡದೆಯೇ ಅಲಾರಂ ಅಥವಾ ಕರೆ ಪರದೆ ಕಾಣಿಸುವಂತೆ ಮಾಡುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Low risk — cannot bypass your PIN or fingerprint for other apps.",
                "ಕಡಿಮೆ ಅಪಾಯ — ನಿಮ್ಮ ಪಿನ್ ಅಥವಾ ಫಿಂಗರ್‌ಪ್ರಿಂಟ್ ಲಾಕ್ ಅನ್ನು ತೆಗೆಯಲು ಸಾಧ್ಯವಿಲ್ಲ."
            )
        ),
        "TRANSMIT_IR" to PermissionTextSpec(
            title = BilingualText("TV Remote Blaster (IR)", "ಟಿವಿ ರಿಮೋಟ್ ಸೆನ್ಸರ್ (IR)"),
            category = BilingualText("Hardware", "ಹಾರ್ಡ್‌ವೇರ್"),
            simpleMeaning = BilingualText(
                "Uses the phone's infrared blaster to control TVs, ACs, or set-top boxes like a remote.",
                "ನಿಮ್ಮ ಫೋನ್ ಅನ್ನು ಟಿವಿ ಅಥವಾ ಎಸಿ ರಿಮೋಟ್ ತರಹ ಬಳಸಲು ಅನುಮತಿಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Completely safe.",
                "ಸಂಪೂರ್ಣ ಸುರಕ್ಷಿತ."
            )
        )
    )

    fun findNormalSpec(fullName: String, shortName: String): PermissionTextSpec? {
        normalSpecs[shortName]?.let { return it }

        return when {
            shortName.startsWith("FOREGROUND_SERVICE_") -> PermissionTextSpec(
                title = BilingualText("Keep Working in Background", "ಹಿನ್ನೆಲೆಯಲ್ಲಿ ಕೆಲಸ ಮುಂದುವರಿಸುವುದು"),
                category = BilingualText("Background", "ಹಿನ್ನೆಲೆ"),
                simpleMeaning = BilingualText(
                    "Lets the app keep running an active feature (such as media, sync, or location) with a visible notification.",
                    "ನೋಟಿಫಿಕೇಶನ್ ತೋರಿಸುತ್ತಾ ಹಿನ್ನೆಲೆಯಲ್ಲಿ ಹಾಡು, ಸಿಂಕ್ ಅಥವಾ ಇತರ ಕೆಲಸವನ್ನು ನಡೆಸಲು ಅನುಮತಿಸುತ್ತದೆ."
                ),
                possibleDamage = BilingualText(
                    "Usually safe — may use extra battery or data while running.",
                    "ಸಾಮಾನ್ಯವಾಗಿ ಸುರಕ್ಷಿತ — ಚಾಲನೆಯಲ್ಲಿದ್ದಾಗ ಸ್ವಲ್ಪ ಬ್ಯಾಟರಿ ಮತ್ತು ಡೇಟಾ ಬಳಸಬಹುದು."
                )
            )
            fullName.endsWith(".AD_ID") || shortName.contains("ADSERVICES") -> PermissionTextSpec(
                title = BilingualText("Advertising ID for Ads", "ಜಾಹೀರಾತು ತೋರಿಸುವ ಗುರುತು (Ad ID)"),
                category = BilingualText("Ads & Analytics", "ಜಾಹೀರಾತು"),
                simpleMeaning = BilingualText(
                    "Reads a resettable Advertising ID so the app can show relevant ads instead of random ones.",
                    "ನಿಮಗೆ ಸರಿಹೊಂದುವ ಜಾಹೀರಾತುಗಳನ್ನು ತೋರಿಸಲು ಫೋನ್‌ನ ಜಾಹೀರಾತು ಗುರುತನ್ನು ಬಳಸುತ್ತದೆ."
                ),
                possibleDamage = BilingualText(
                    "Low privacy impact — tracks ad interests, not your name, phone number, or files. You can reset it in phone settings.",
                    "ಕಡಿಮೆ ಅಪಾಯ — ನಿಮ್ಮ ಹೆಸರು, ನಂಬರ್ ಅಥವಾ ಫೈಲ್ ನೋಡುವುದಿಲ್ಲ; ಕೇವಲ ಜಾಹೀರಾತು ಆಸಕ್ತಿ ಗಮನಿಸುತ್ತದೆ."
                )
            )
            fullName.endsWith(".BILLING") -> PermissionTextSpec(
                title = BilingualText("In-App Purchases (Play Billing)", "ಆ್ಯಪ್ ಒಳಗಿನ ಖರೀದಿ (Play Billing)"),
                category = BilingualText("Payments", "ಪಾವತಿ"),
                simpleMeaning = BilingualText(
                    "Lets you buy subscriptions, coins, or pro features using Google Play.",
                    "ಗೂಗಲ್ ಪ್ಲೇ ಮೂಲಕ ಆ್ಯಪ್ ಒಳಗೆ ಚಂದಾದಾರಿಕೆ (Subscription) ಅಥವಾ ಸೌಲಭ್ಯ ಖರೀದಿಸಲು ಬಳಸುತ್ತದೆ."
                ),
                possibleDamage = BilingualText(
                    "Safe — Google Play always asks for your confirmation before charging any money.",
                    "ಸುರಕ್ಷಿತ — ನಿಮ್ಮ ಒಪ್ಪಿಗೆ ಇಲ್ಲದೆ ಗೂಗಲ್ ಪ್ಲೇ ಹಣ ಕಡಿತಗೊಳಿಸುವುದಿಲ್ಲ."
                )
            )
            fullName.endsWith(".CHECK_LICENSE") -> PermissionTextSpec(
                title = BilingualText("Verify App Purchase", "ಆ್ಯಪ್ ಖರೀದಿ ಪರಿಶೀಲನೆ"),
                category = BilingualText("App Store", "ಆ್ಯಪ್ ಸ್ಟೋರ್"),
                simpleMeaning = BilingualText(
                    "Checks with Google Play whether this paid app was genuinely purchased.",
                    "ಈ ಆ್ಯಪ್ ಅನ್ನು ಗೂಗಲ್ ಪ್ಲೇಯಿಂದ ಅಧಿಕೃತವಾಗಿ ಖರೀದಿಸಲಾಗಿದೆಯೇ ಎಂದು ಪರಿಶೀಲಿಸುತ್ತದೆ."
                ),
                possibleDamage = BilingualText(
                    "Completely safe — anti-piracy check only.",
                    "ಸಂಪೂರ್ಣ ಸುರಕ್ಷಿತ — ನಕಲಿ ತಡೆಯುವ ಪರಿಶೀಲನೆ ಮಾತ್ರ."
                )
            )
            fullName.endsWith(".BIND_GET_INSTALL_REFERRER_SERVICE") -> PermissionTextSpec(
                title = BilingualText("Check Where App Came From", "ಆ್ಯಪ್ ಎಲ್ಲಿಂದ ಡೌನ್‌ಲೋಡ್ ಆಯಿತು ಎಂದು ನೋಡುವುದು"),
                category = BilingualText("Analytics", "ವಿಶ್ಲೇಷಣೆ"),
                simpleMeaning = BilingualText(
                    "Sees which ad or Play Store link led you to install the app.",
                    "ನೀವು ಯಾವ ಲಿಂಕ್ ಅಥವಾ ಜಾಹೀರಾತಿನ ಮೂಲಕ ಈ ಆ್ಯಪ್ ಇನ್‌ಸ್ಟಾಲ್ ಮಾಡಿದಿರಿ ಎಂದು ನೋಡುತ್ತದೆ."
                ),
                possibleDamage = BilingualText(
                    "Safe — only checks install source for marketing analytics.",
                    "ಸುರಕ್ಷಿತ — ಕೇವಲ ಡೌನ್‌ಲೋಡ್ ಮೂಲವನ್ನು ತಿಳಿಯಲು ಬಳಸಲಾಗುತ್ತದೆ."
                )
            )
            fullName.endsWith(".C2D_MESSAGE") || fullName.contains("c2dm.permission.RECEIVE") -> PermissionTextSpec(
                title = BilingualText("Receive Push Alerts", "ಪುಶ್ ಸಂದೇಶಗಳನ್ನು ಪಡೆಯುವುದು"),
                category = BilingualText("Notifications", "ಸೂಚನೆಗಳು"),
                simpleMeaning = BilingualText(
                    "Allows the app to receive instant alerts and messages from its server.",
                    "ಆ್ಯಪ್ ತನ್ನ ಸರ್ವರ್‌ನಿಂದ ತಕ್ಷಣದ ಸಂದೇಶಗಳು ಮತ್ತು ಸೂಚನೆಗಳನ್ನು ಪಡೆಯಲು ಸಹಾಯ ಮಾಡುತ್ತದೆ."
                ),
                possibleDamage = BilingualText(
                    "Safe — used by almost all apps to deliver notifications.",
                    "ಸುರಕ್ಷಿತ — ಬಹುತೇಕ ಎಲ್ಲಾ ಆ್ಯಪ್‌ಗಳು ನೋಟಿಫಿಕೇಶನ್ ತಲುಪಿಸಲು ಇದನ್ನು ಬಳಸುತ್ತವೆ."
                )
            )
            fullName.endsWith(".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION") -> PermissionTextSpec(
                title = BilingualText("Internal Security Shield", "ಆ್ಯಪ್‌ನ ಆಂತರಿಕ ಸುರಕ್ಷತಾ ಕವಚ"),
                category = BilingualText("Security", "ಸುರಕ್ಷತೆ"),
                simpleMeaning = BilingualText(
                    "A built-in Android security lock that stops other apps from spying on this app's internal messages.",
                    "ಬೇರೆ ಆ್ಯಪ್‌ಗಳು ಈ ಆ್ಯಪ್‌ನ ಒಳಗಿನ ಸಂದೇಶಗಳನ್ನು ಕದಿಯದಂತೆ ತಡೆಯುವ ಆಂಡ್ರಾಯ್ಡ್ ಸುರಕ್ಷತಾ ಲಾಕ್."
                ),
                possibleDamage = BilingualText(
                    "Completely safe — actually protects the app from other apps.",
                    "ಸಂಪೂರ್ಣ ಸುರಕ್ಷಿತ — ಇದು ಇತರ ಆ್ಯಪ್‌ಗಳಿಂದ ನಿಮ್ಮ ಆ್ಯಪ್ ಅನ್ನು ರಕ್ಷಿಸುತ್ತದೆ."
                )
            )
            else -> null
        }
    }
}
