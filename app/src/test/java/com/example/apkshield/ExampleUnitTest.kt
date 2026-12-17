package com.example.apkshield

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class ExampleUnitTest {

    @Test
    fun allPermissionSpecsHaveEnglishAndKannadaContent() {
        val allSpecs = AppLocalization.highRiskSpecs +
            AppLocalization.dangerousSpecs +
            AppLocalization.normalSpecs

        assertTrue(allSpecs.isNotEmpty())

        allSpecs.forEach { (permName, spec) ->
            assertTrue("Missing EN title for $permName", spec.title.en.isNotBlank())
            assertTrue("Missing KN title for $permName", spec.title.kn.isNotBlank())
            assertTrue("Missing EN category for $permName", spec.category.en.isNotBlank())
            assertTrue("Missing KN category for $permName", spec.category.kn.isNotBlank())
            assertTrue("Missing EN meaning for $permName", spec.simpleMeaning.en.isNotBlank())
            assertTrue("Missing KN meaning for $permName", spec.simpleMeaning.kn.isNotBlank())
            assertTrue("Missing EN damage for $permName", spec.possibleDamage.en.isNotBlank())
            assertTrue("Missing KN damage for $permName", spec.possibleDamage.kn.isNotBlank())
        }
    }

    @Test
    fun englishAndKannadaUiStringsAreDistinct() {
        val en = AppLocalization.ui(AppLanguage.ENGLISH)
        val kn = AppLocalization.ui(AppLanguage.KANNADA)

        assertNotEquals(en.emptyTitle, kn.emptyTitle)
        assertNotEquals(en.selectApkButton, kn.selectApkButton)
        assertNotEquals(en.riskGradeCritical, kn.riskGradeCritical)
        assertNotEquals(en.possibleDamageLabel, kn.possibleDamageLabel)
        assertNotEquals(en.codeWarningsTitle, kn.codeWarningsTitle)
        assertNotEquals(en.recommendationsTitle, kn.recommendationsTitle)
        assertNotEquals(en.benchmarkTitle, kn.benchmarkTitle)
        assertNotEquals(en.menuCodeBehaviorTitle, kn.menuCodeBehaviorTitle)
        assertNotEquals(en.badgeUnnecessary, kn.badgeUnnecessary)
        assertNotEquals(en.tapCardOpenTechPrompt, kn.tapCardOpenTechPrompt)
        assertNotEquals(en.overviewStatUnnecessary, kn.overviewStatUnnecessary)
        assertNotEquals(en.androidOsDescriptionLabel, kn.androidOsDescriptionLabel)
        assertNotEquals(en.signingCertLabel, kn.signingCertLabel)
        assertNotEquals(en.manifestFlagsLabel, kn.manifestFlagsLabel)
        assertNotEquals(en.downloadReportButton, kn.downloadReportButton)
        assertNotEquals(en.downloadingReportText, kn.downloadingReportText)
        assertNotEquals(en.reportSavedPrefix, kn.reportSavedPrefix)
        assertNotEquals(en.openReportButton, kn.openReportButton)
        assertNotEquals(en.reportSaveFailedText, kn.reportSaveFailedText)
    }

    @Test
    fun permissionCatalogProvidesKnownAndSmartFallbackSpecsForAnyPermission() {
        val known = PermissionCatalog.findKnownSpec(
            fullName = "android.permission.BIND_NOTIFICATION_LISTENER_SERVICE",
            shortName = "BIND_NOTIFICATION_LISTENER_SERVICE"
        )
        assertNotNull(known)
        assertEquals(PermLevel.HIGH_RISK, known!!.first)

        val fallbackAndroid = PermissionCatalog.buildSmartFallbackSpec(
            fullName = "android.permission.MANAGE_OWN_CALLS",
            shortName = "MANAGE_OWN_CALLS",
            osLabel = null,
            osDescription = null,
            isDangerous = true
        )
        assertEquals("Manage Own Calls", fallbackAndroid.title.en)
        assertEquals("Phone Calls", fallbackAndroid.category.en)
        assertTrue(fallbackAndroid.simpleMeaning.en.isNotBlank())
        assertTrue(fallbackAndroid.simpleMeaning.kn.isNotBlank())
        assertTrue(fallbackAndroid.possibleDamage.en.contains("sensitive", ignoreCase = true))

        val fallbackVendor = PermissionCatalog.buildSmartFallbackSpec(
            fullName = "com.vendor.badge.READ_APP_BADGE",
            shortName = "com.vendor.badge.READ_APP_BADGE",
            osLabel = null,
            osDescription = null,
            isDangerous = false
        )
        assertEquals("Read App Badge", fallbackVendor.title.en)
        assertEquals("Notifications", fallbackVendor.category.en)
        assertTrue(fallbackVendor.simpleMeaning.en.contains("badge", ignoreCase = true))
    }

    @Test
    fun permissionAnalyzerSortsFindingsWarningsAndRecommendationsDeterministically() {
        val result = PermissionAnalyzer.analyzeSignals(
            requestedPermissions = listOf(
                "android.permission.VIBRATE",
                "android.permission.INTERNET",
                "android.permission.CAMERA",
                "android.permission.SYSTEM_ALERT_WINDOW",
                "android.permission.ACCESS_BACKGROUND_LOCATION",
                "com.custom.vendor.READ_CUSTOM_BADGE"
            ),
            appCategory = AppCategory.COMMUNICATION,
            allowBackup = true,
            isDebuggable = true,
            targetSdk = 34
        )

        val expectedOrder = listOf(
            PermLevel.CONTEXTUALLY_UNNECESSARY,
            PermLevel.HIGH_RISK,
            PermLevel.DANGEROUS,
            PermLevel.NORMAL,
            PermLevel.NORMAL,
            PermLevel.NORMAL
        )
        assertEquals(expectedOrder, result.permissions.map { it.level })

        result.permissions.forEach { finding ->
            if (finding.level == PermLevel.NORMAL) {
                assertEquals(0, finding.riskPoints)
            } else {
                assertTrue("Expected positive riskPoints for ${finding.shortName}", finding.riskPoints > 0)
            }
            assertNotNull("Expected non-null title for ${finding.fullName}", finding.title)
            assertNotNull("Expected non-null meaning for ${finding.fullName}", finding.simpleMeaning)
        }

        // Severe warnings should come before non-severe warnings
        assertTrue(result.warnings.first().isSevere)
        val firstNonSevereIdx = result.warnings.indexOfFirst { !it.isSevere }
        if (firstNonSevereIdx >= 0) {
            assertTrue(result.warnings.drop(firstNonSevereIdx).all { !it.isSevere })
        }

        // Recommendations sorted ACTION_REQUIRED -> BE_CAREFUL -> ALL_GOOD
        val recOrdinals = result.diagnosis.recommendations.map { it.priority.ordinal }
        assertEquals(recOrdinals.sorted(), recOrdinals)
    }

    @Test
    fun contextuallyUnnecessaryPermissionsAreFlaggedForUtilityApps() {
        val inferred = PermissionAnalyzer.inferAppCategory("Simple Calculator Pro", "com.example.calc")
        assertEquals(AppCategory.UTILITY, inferred)

        val utilityResult = PermissionAnalyzer.analyzeSignals(
            requestedPermissions = listOf(
                "android.permission.VIBRATE",
                "android.permission.READ_SMS",
                "android.permission.ACCESS_FINE_LOCATION"
            ),
            appCategory = AppCategory.UTILITY
        )

        val smsFinding = utilityResult.permissions.first { it.shortName == "READ_SMS" }
        val locFinding = utilityResult.permissions.first { it.shortName == "ACCESS_FINE_LOCATION" }
        val vibFinding = utilityResult.permissions.first { it.shortName == "VIBRATE" }

        assertEquals(PermLevel.CONTEXTUALLY_UNNECESSARY, smsFinding.level)
        assertEquals(PermLevel.CONTEXTUALLY_UNNECESSARY, locFinding.level)
        assertEquals(PermLevel.NORMAL, vibFinding.level)
        assertTrue(smsFinding.unnecessaryReason != null)

        val chatResult = PermissionAnalyzer.analyzeSignals(
            requestedPermissions = listOf("android.permission.READ_SMS"),
            appCategory = AppCategory.COMMUNICATION
        )
        assertEquals(PermLevel.DANGEROUS, chatResult.permissions.first().level)
    }

    @Test
    fun dexBytecodeAnalyzerFlagsExfiltrationEscalationAndObfuscation() {
        val dexSignals = DexBytecodeAnalyzer.analyzeSignals(
            dexFilesCount = 1,
            classDescriptors = listOf("Ldalvik/system/DexClassLoader;"),
            methodSignatures = listOf(
                "Landroid/telephony/SmsManager;->sendTextMessage",
                "Ljava/lang/Runtime;->exec",
                "Ldalvik/system/DexClassLoader;-><init>"
            ),
            strings = listOf("/system/bin/su")
        )

        val categories = dexSignals.findings.map { it.category }.toSet()
        assertTrue(DexPatternCategory.DATA_EXFILTRATION in categories)
        assertTrue(DexPatternCategory.PRIVILEGE_ESCALATION in categories)
        assertTrue(DexPatternCategory.OBFUSCATION in categories)
    }

    @Test
    fun dexBytecodeAnalyzerParsesRealDexBytesInsideApkZip() {
        val dexBytes = buildMinimalDex(
            strings = listOf(
                "Landroid/telephony/SmsManager;",
                "sendTextMessage",
                "/system/bin/su"
            ),
            typeStringIndices = listOf(0),
            methodPairs = listOf(0 to 1)
        )

        val tempApk = File.createTempFile("apkshield_dex_test", ".apk")
        try {
            ZipOutputStream(tempApk.outputStream()).use { zip ->
                zip.putNextEntry(ZipEntry("classes.dex"))
                zip.write(dexBytes)
                zip.closeEntry()
            }

            val result = DexBytecodeAnalyzer.analyzeApk(tempApk.absolutePath)
            assertEquals(1, result.dexFilesCount)
            assertTrue(result.totalMethodsScanned >= 1)
            assertTrue(result.findings.any { it.id == "DEX_SMS_SEND" })
        } finally {
            tempApk.delete()
        }
    }

    @Test
    fun weightedRiskScoreAndBreakdownAreConsistent() {
        val benignResult = PermissionAnalyzer.analyzeSignals(
            requestedPermissions = listOf("android.permission.INTERNET", "android.permission.VIBRATE"),
            appCategory = AppCategory.GENERAL,
            targetSdk = 34
        )
        assertEquals(0, benignResult.riskScore)
        assertEquals(RiskTier.LOW, benignResult.riskTier)
        assertEquals(
            RecommendationPriority.ALL_GOOD,
            benignResult.diagnosis.recommendations.first().priority
        )

        val dexResult = DexBytecodeAnalyzer.analyzeSignals(
            dexFilesCount = 1,
            methodSignatures = listOf(
                "Landroid/telephony/SmsManager;->sendTextMessage",
                "Ljava/lang/Runtime;->exec",
                "Ldalvik/system/DexClassLoader;-><init>"
            ),
            strings = listOf("/system/bin/su")
        )

        val maliciousResult = PermissionAnalyzer.analyzeSignals(
            requestedPermissions = listOf(
                "android.permission.READ_SMS",
                "android.permission.RECEIVE_SMS",
                "android.permission.INTERNET",
                "android.permission.SYSTEM_ALERT_WINDOW",
                "android.permission.BIND_ACCESSIBILITY_SERVICE"
            ),
            appCategory = AppCategory.UTILITY,
            isDebuggable = true,
            usesCleartextTraffic = true,
            signedWithDebugKey = true,
            targetSdk = 29,
            exportedComponentsCount = 12,
            dexAnalysis = dexResult
        )

        val breakdown = maliciousResult.diagnosis.breakdown
        assertTrue(maliciousResult.riskScore in 0..100)
        assertTrue(breakdown.permissionRiskPoints in 0..35)
        assertTrue(breakdown.dexRiskPoints in 0..35)
        assertTrue(breakdown.securityAndComboPoints in 0..30)
        assertEquals(
            (breakdown.permissionRiskPoints + breakdown.dexRiskPoints + breakdown.securityAndComboPoints)
                .coerceIn(0, 100),
            maliciousResult.riskScore
        )
        assertEquals(RiskTier.CRITICAL, maliciousResult.riskTier)
        assertTrue(breakdown.triggeredCombos.isNotEmpty())
        assertTrue(
            maliciousResult.diagnosis.recommendations.any {
                it.priority == RecommendationPriority.ACTION_REQUIRED
            }
        )
        assertTrue(maliciousResult.diagnosis.summaryText.en.isNotBlank())
        assertTrue(maliciousResult.diagnosis.summaryText.kn.isNotBlank())
    }

    @Test
    fun benchmarkValidatorMeetsHighAccuracyOnLabelledDataset() {
        val report = BenchmarkValidator.runDefaultBenchmark()

        assertEquals(20, report.totalSamples)
        assertEquals(10, report.benignCount)
        assertEquals(10, report.maliciousCount)
        assertTrue("Expected accuracy >= 90%, got ${report.accuracy}", report.accuracy >= 0.90)
        assertTrue("Expected precision >= 90%, got ${report.precision}", report.precision >= 0.90)
        assertTrue("Expected recall >= 90%, got ${report.recall}", report.recall >= 0.90)
        assertTrue("Expected F1 >= 90%, got ${report.f1Score}", report.f1Score >= 0.90)
        assertTrue(
            "Malicious average (${report.avgMaliciousScore}) must exceed benign (${report.avgBenignScore})",
            report.avgMaliciousScore > report.avgBenignScore
        )
    }

    @Test
    fun reportExporterBuildsSanitizedFileNameAndCompleteBilingualReport() {
        val dexResult = DexBytecodeAnalyzer.analyzeSignals(
            dexFilesCount = 1,
            methodSignatures = listOf(
                "Landroid/telephony/SmsManager;->sendTextMessage",
                "Ldalvik/system/DexClassLoader;-><init>"
            ),
            strings = listOf("/system/bin/su")
        )
        val analysis = PermissionAnalyzer.analyzeSignals(
            requestedPermissions = listOf(
                "android.permission.READ_SMS",
                "android.permission.SYSTEM_ALERT_WINDOW",
                "android.permission.INTERNET"
            ),
            appCategory = AppCategory.UTILITY,
            allowBackup = true,
            isDebuggable = true,
            usesCleartextTraffic = true,
            signedWithDebugKey = true,
            targetSdk = 29,
            exportedComponentsCount = 5,
            dexAnalysis = dexResult
        )
        val summary = ApkSummary(
            appName = "Flash Light: Free! (v2)",
            packageName = "com.test.flashlight",
            versionName = "2.1.0",
            versionCode = 21L,
            minSdk = 26,
            targetSdk = 29,
            appIcon = null,
            appCategory = AppCategory.UTILITY,
            permissions = analysis.permissions,
            riskScore = analysis.riskScore,
            riskTier = analysis.riskTier,
            warnings = analysis.warnings,
            diagnosis = analysis.diagnosis,
            dexAnalysis = dexResult,
            totalActivities = 3,
            totalServices = 1,
            totalReceivers = 2,
            totalProviders = 0,
            exportedComponentsCount = 5,
            isDebuggable = true,
            usesCleartextTraffic = true,
            allowBackup = true,
            signedWithDebugKey = true,
            sha256 = "abcdef0123456789abcdef0123456789abcdef0123456789abcdef0123456789",
            manifestSignals = listOf("BOOT_COMPLETED", "SMS_RECEIVED")
        )

        val fileName = ReportExporter.buildSuggestedFileName(summary, generatedAtMillis = 1700000000000L)
        assertTrue(fileName.startsWith("APKShield_Flash_Light_Free_v2_"))
        assertTrue(fileName.endsWith(".pdf"))
        assertTrue(!fileName.contains(":"))
        assertTrue(!fileName.contains(" "))

        val enStrings = AppLocalization.ui(AppLanguage.ENGLISH)
        val enReport = ReportExporter.buildCompleteTextReport(summary, AppLanguage.ENGLISH, enStrings, 1700000000000L)
        assertTrue(enReport.contains("com.test.flashlight"))
        assertTrue(enReport.contains("abcdef0123456789"))
        assertTrue(enReport.contains("${analysis.riskScore}/100"))
        assertTrue(enReport.contains("android.permission.READ_SMS"))
        assertTrue(enReport.contains("android.permission.SYSTEM_ALERT_WINDOW"))
        assertTrue(enReport.contains("DEX_SMS_SEND"))
        assertTrue(enReport.contains("sendTextMessage"))
        assertTrue(enReport.contains("BOOT_COMPLETED, SMS_RECEIVED"))
        assertTrue(enReport.contains(enStrings.protectionLevelLabel))

        val knStrings = AppLocalization.ui(AppLanguage.KANNADA)
        val knReport = ReportExporter.buildCompleteTextReport(summary, AppLanguage.KANNADA, knStrings, 1700000000000L)
        assertTrue(knReport.contains(knStrings.threatAssessmentTitle))
        assertTrue(knReport.contains(knStrings.permissionsSectionTitle))
        assertTrue(knReport.contains(knStrings.codeBehaviorSectionTitle))
        assertTrue(knReport.contains("android.permission.READ_SMS"))
    }

    private fun buildMinimalDex(
        strings: List<String>,
        typeStringIndices: List<Int>,
        methodPairs: List<Pair<Int, Int>>
    ): ByteArray {
        val headerSize = 112
        val stringIdsOff = headerSize
        val typeIdsOff = stringIdsOff + strings.size * 4
        val methodIdsOff = typeIdsOff + typeStringIndices.size * 4
        val dataStart = methodIdsOff + methodPairs.size * 8

        val dataOut = ByteArrayOutputStream()
        val stringDataOffsets = IntArray(strings.size)
        strings.forEachIndexed { idx, s ->
            stringDataOffsets[idx] = dataStart + dataOut.size()
            val utf = s.toByteArray(Charsets.UTF_8)
            dataOut.write(utf.size and 0x7F)
            dataOut.write(utf)
            dataOut.write(0)
        }

        val totalSize = dataStart + dataOut.size()
        val buf = ByteBuffer.allocate(totalSize).order(ByteOrder.LITTLE_ENDIAN)
        buf.put("dex\n035\u0000".toByteArray(Charsets.US_ASCII))
        buf.putInt(0x20, totalSize)
        buf.putInt(0x24, headerSize)
        buf.putInt(0x38, strings.size)
        buf.putInt(0x3C, stringIdsOff)
        buf.putInt(0x40, typeStringIndices.size)
        buf.putInt(0x44, typeIdsOff)
        buf.putInt(0x58, methodPairs.size)
        buf.putInt(0x5C, methodIdsOff)

        strings.indices.forEach { i ->
            buf.putInt(stringIdsOff + i * 4, stringDataOffsets[i])
        }
        typeStringIndices.forEachIndexed { i, strIdx ->
            buf.putInt(typeIdsOff + i * 4, strIdx)
        }
        methodPairs.forEachIndexed { i, (classIdx, nameIdx) ->
            val base = methodIdsOff + i * 8
            buf.putShort(base, classIdx.toShort())
            buf.putShort(base + 2, 0.toShort())
            buf.putInt(base + 4, nameIdx)
        }

        val dataBytes = dataOut.toByteArray()
        System.arraycopy(dataBytes, 0, buf.array(), dataStart, dataBytes.size)
        return buf.array()
    }
}
