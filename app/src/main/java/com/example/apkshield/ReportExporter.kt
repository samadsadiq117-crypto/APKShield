package com.example.apkshield

import android.content.ContentValues
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ExportedReportResult(
    val uri: Uri,
    val displayName: String,
    val locationLabel: String
)

object ReportExporter {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_X = 38f
    private const val MARGIN_TOP = 42f
    private const val MARGIN_BOTTOM = 48f
    private const val CONTENT_WIDTH = (PAGE_WIDTH - MARGIN_X * 2).toInt()

    fun buildSuggestedFileName(
        summary: ApkSummary,
        generatedAtMillis: Long = System.currentTimeMillis()
    ): String {
        val rawName = (summary.appName?.takeIf { it.isNotBlank() } ?: summary.packageName)
            .replace(Regex("[^A-Za-z0-9._-]+"), "_")
            .trim('_')
            .ifBlank { "APK_Report" }
            .take(36)
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date(generatedAtMillis))
        return "APKShield_${rawName}_$stamp.pdf"
    }

    fun savePdfToDownloads(
        context: Context,
        summary: ApkSummary,
        language: AppLanguage,
        strings: AppUiStrings
    ): ExportedReportResult? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null

        val fileName = buildSuggestedFileName(summary)
        val resolver = context.contentResolver
        val relativeDir = "${Environment.DIRECTORY_DOWNLOADS}/APKShield"
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
            put(MediaStore.Downloads.RELATIVE_PATH, relativeDir)
            put(MediaStore.Downloads.IS_PENDING, 1)
        }

        val uri = runCatching {
            resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
        }.getOrNull() ?: return null

        return try {
            resolver.openOutputStream(uri)?.use { out ->
                writePdfReport(summary, language, strings, out)
            } ?: throw IllegalStateException("Unable to open output stream")

            val publishValues = ContentValues().apply {
                put(MediaStore.Downloads.IS_PENDING, 0)
            }
            resolver.update(uri, publishValues, null, null)

            ExportedReportResult(
                uri = uri,
                displayName = fileName,
                locationLabel = "$relativeDir/$fileName"
            )
        } catch (_: Throwable) {
            runCatching { resolver.delete(uri, null, null) }
            null
        }
    }

    fun writePdfToUri(
        context: Context,
        uri: Uri,
        summary: ApkSummary,
        language: AppLanguage,
        strings: AppUiStrings
    ): Boolean {
        return runCatching {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                writePdfReport(summary, language, strings, out)
            } ?: return false
            true
        }.getOrDefault(false)
    }

    fun writePdfReport(
        summary: ApkSummary,
        language: AppLanguage,
        strings: AppUiStrings,
        outputStream: OutputStream,
        generatedAtMillis: Long = System.currentTimeMillis()
    ) {
        val document = PdfDocument()
        try {
            val writer = PdfReportWriter(document, strings)
            writer.render(summary, language, strings, generatedAtMillis)
            document.writeTo(outputStream)
            outputStream.flush()
        } finally {
            document.close()
        }
    }

    fun buildCompleteTextReport(
        summary: ApkSummary,
        language: AppLanguage,
        strings: AppUiStrings,
        generatedAtMillis: Long = System.currentTimeMillis()
    ): String {
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            .format(Date(generatedAtMillis))
        val gradeText = riskGradeLabel(summary.riskTier, strings)
        val activeFlags = activeManifestFlags(summary)
        val breakdown = summary.diagnosis.breakdown

        val sb = StringBuilder()
        sb.appendLine("============================================================")
        sb.appendLine("${strings.appName} — ${strings.threatAssessmentTitle}")
        sb.appendLine("Generated: $timestamp")
        sb.appendLine("============================================================")
        sb.appendLine()

        sb.appendLine("1. ${strings.technicalAppInfoTitle}")
        sb.appendLine("- App Name: ${summary.appName ?: strings.unknownApp}")
        sb.appendLine("- ${strings.packageIdLabel}: ${summary.packageName}")
        sb.appendLine("- ${strings.appCategoryLabel.trimEnd(':')}: ${summary.appCategory.label.get(language)}")
        sb.appendLine("- ${strings.versionLabel}: ${summary.versionName ?: strings.unknownVersion} (${strings.versionCodeLabel}: ${summary.versionCode})")
        sb.appendLine("- ${strings.minSdkLabel}: API ${summary.minSdk} | ${strings.targetSdkLabel}: API ${summary.targetSdk}")
        sb.appendLine("- ${strings.signingCertLabel}: ${if (summary.signedWithDebugKey) strings.signingDebugValue else strings.signingReleaseValue}")
        sb.appendLine("- ${strings.manifestFlagsLabel}: ${if (activeFlags.isEmpty()) strings.noneDetectedLabel else activeFlags.joinToString(", ")}")
        if (summary.sha256.isNotBlank()) {
            sb.appendLine("- ${strings.sha256Label}: ${summary.sha256}")
        }
        sb.appendLine()

        sb.appendLine("2. ${strings.scoreBreakdownTitle}")
        sb.appendLine("- Overall Risk Verdict: $gradeText (${summary.riskScore}/100)")
        sb.appendLine("- Diagnosis: ${summary.diagnosis.summaryText.get(language)}")
        sb.appendLine("- ${strings.scoreWeightPermissions}: ${breakdown.permissionRiskPoints} / 35")
        sb.appendLine("- ${strings.scoreWeightDex}: ${breakdown.dexRiskPoints} / 35")
        sb.appendLine("- ${strings.scoreWeightFlaws}: ${breakdown.securityAndComboPoints} / 30")
        if (breakdown.triggeredCombos.isNotEmpty()) {
            sb.appendLine("- ${strings.riskyCombosTitle}:")
            breakdown.triggeredCombos.forEach { combo ->
                sb.appendLine("  * ${combo.get(language)}")
            }
        }
        sb.appendLine()

        sb.appendLine("3. ${strings.recommendationsTitle}")
        summary.diagnosis.recommendations.forEach { rec ->
            val priorityText = when (rec.priority) {
                RecommendationPriority.ACTION_REQUIRED -> strings.priorityActionRequired
                RecommendationPriority.BE_CAREFUL -> strings.priorityBeCareful
                RecommendationPriority.ALL_GOOD -> strings.priorityAllGood
            }
            sb.appendLine("- [$priorityText] ${rec.title.get(language)}")
            sb.appendLine("  ${rec.detail.get(language)}")
        }
        sb.appendLine()

        sb.appendLine("4. ${strings.codeWarningsTitle} (${summary.warnings.size})")
        if (summary.warnings.isEmpty()) {
            sb.appendLine("- ${strings.noWarningsTitle}: ${strings.noWarningsSubtitle}")
        } else {
            summary.warnings.forEach { warning ->
                sb.appendLine("- ${warning.title.get(language)}")
                sb.appendLine("  ${strings.whatItDoesLabel} ${warning.whatItMeans.get(language)}")
                sb.appendLine("  ${strings.possibleDamageLabel} ${warning.possibleDamage.get(language)}")
            }
        }
        sb.appendLine()

        sb.appendLine("5. ${strings.permissionsSectionTitle} (${summary.permissions.size})")
        if (summary.permissions.isEmpty()) {
            sb.appendLine("- ${strings.menuPermissionsEmptySubtitle}")
        } else {
            summary.permissions.forEachIndexed { idx, perm ->
                val title = perm.title?.get(language) ?: strings.customPermTitle
                val category = perm.category?.get(language) ?: strings.customPermCategory
                val meaning = perm.simpleMeaning?.get(language) ?: strings.customPermMeaning
                val damage = perm.possibleDamage?.get(language) ?: strings.customPermDamage
                val badge = permBadgeLabel(perm.level, strings)
                val protLevel = perm.protectionLevel?.get(language) ?: permBadgeLabel(perm.baseLevel, strings)
                val weightText = if (perm.riskPoints > 0) "+${perm.riskPoints}" else "0"

                sb.appendLine("${idx + 1}. $title [$badge | $category | ${strings.permissionWeightLabel}: $weightText]")
                sb.appendLine("   ${strings.technicalCodeLabel} ${perm.fullName}")
                sb.appendLine("   ${strings.protectionLevelLabel}: $protLevel")
                sb.appendLine("   ${strings.whatItDoesLabel} $meaning")
                if (perm.unnecessaryReason != null) {
                    sb.appendLine("   ${strings.whyUnnecessaryLabel} ${perm.unnecessaryReason.get(language)}")
                }
                sb.appendLine("   ${strings.possibleDamageLabel} $damage")
                val osDesc = perm.osDescription?.trim()
                if (!osDesc.isNullOrBlank() && osDesc != meaning.trim()) {
                    sb.appendLine("   ${strings.androidOsDescriptionLabel} $osDesc")
                }
            }
        }
        sb.appendLine()

        val dex = summary.dexAnalysis
        sb.appendLine("6. ${strings.codeBehaviorSectionTitle} (${dex.findings.size})")
        sb.appendLine(
            "- ${strings.dexStatsTitle}: ${strings.dexFilesScannedLabel}=${dex.dexFilesCount}, " +
                "${strings.dexClassesScannedLabel}=${dex.totalClassesScanned}, " +
                "${strings.dexMethodsScannedLabel}=${dex.totalMethodsScanned}, " +
                "${strings.dexObfuscatedRatioLabel}=${(dex.obfuscatedClassRatio * 100).toInt()}%"
        )
        if (dex.findings.isEmpty()) {
            sb.appendLine("- ${strings.noDexIssuesTitle}: ${strings.noDexIssuesSubtitle}")
        } else {
            dex.findings.forEachIndexed { idx, finding ->
                val catLabel = dexCategoryLabel(finding.category, strings)
                sb.appendLine("${idx + 1}. ${finding.title.get(language)} [$catLabel | +${finding.weight}]")
                sb.appendLine("   ${strings.dexRuleIdLabel}: ${finding.id}")
                sb.appendLine("   ${strings.whatItDoesLabel} ${finding.plainMeaning.get(language)}")
                sb.appendLine("   ${strings.possibleDamageLabel} ${finding.possibleDamage.get(language)}")
                if (finding.matchedApis.isNotEmpty()) {
                    sb.appendLine("   ${strings.dexMatchedApisLabel} ${finding.matchedApis.joinToString(", ")}")
                }
            }
        }
        sb.appendLine()

        sb.appendLine("7. ${strings.appStructureTitle} & ${strings.manifestSignalsTitle}")
        sb.appendLine(
            "- ${strings.statActivities}: ${summary.totalActivities}, " +
                "${strings.statServices}: ${summary.totalServices}, " +
                "${strings.statReceivers}: ${summary.totalReceivers}, " +
                "Providers: ${summary.totalProviders}, " +
                "${strings.statExported}: ${summary.exportedComponentsCount}"
        )
        val signalText = if (summary.manifestSignals.isEmpty()) {
            strings.noneDetectedLabel
        } else {
            summary.manifestSignals.joinToString(", ")
        }
        sb.appendLine("- ${strings.manifestSignalsTitle}: $signalText")

        return sb.toString().trim()
    }

    private fun riskGradeLabel(tier: RiskTier, strings: AppUiStrings): String = when (tier) {
        RiskTier.CRITICAL -> strings.riskGradeCritical
        RiskTier.HIGH -> strings.riskGradeHigh
        RiskTier.MODERATE -> strings.riskGradeModerate
        RiskTier.LOW -> strings.riskGradeLow
    }

    private fun permBadgeLabel(level: PermLevel, strings: AppUiStrings): String = when (level) {
        PermLevel.CONTEXTUALLY_UNNECESSARY -> strings.badgeUnnecessary
        PermLevel.HIGH_RISK -> strings.badgeHighRisk
        PermLevel.DANGEROUS -> strings.badgeDangerous
        PermLevel.NORMAL -> strings.badgeNormal
    }

    private fun dexCategoryLabel(category: DexPatternCategory, strings: AppUiStrings): String = when (category) {
        DexPatternCategory.DATA_EXFILTRATION -> strings.dexCategoryExfiltration
        DexPatternCategory.PRIVILEGE_ESCALATION -> strings.dexCategoryPrivilege
        DexPatternCategory.OBFUSCATION -> strings.dexCategoryObfuscation
    }

    private fun activeManifestFlags(summary: ApkSummary): List<String> = buildList {
        if (summary.isDebuggable) add("debuggable")
        if (summary.usesCleartextTraffic) add("usesCleartextTraffic")
        if (summary.allowBackup) add("allowBackup")
    }

    private class PdfReportWriter(
        private val document: PdfDocument,
        private val strings: AppUiStrings
    ) {
        private var pageNumber = 0
        private var currentPage: PdfDocument.Page? = null
        private var canvas: Canvas? = null
        private var y = MARGIN_TOP

        private val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        private val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E2E8F0")
            textSize = 10f
        }
        private val sectionHeaderPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        private val itemTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 10.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        private val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            textSize = 9.5f
        }
        private val alertPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B91C1C")
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        private val monoPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 8.5f
            typeface = Typeface.MONOSPACE
        }
        private val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 8.5f
        }
        private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 1f
        }

        fun render(
            summary: ApkSummary,
            language: AppLanguage,
            strings: AppUiStrings,
            generatedAtMillis: Long
        ) {
            startNewPage()
            drawCoverBanner(summary, language, strings, generatedAtMillis)

            // 1. Package & Security Metadata
            drawSectionHeader(strings.technicalAppInfoTitle)
            val activeFlags = activeManifestFlags(summary)
            drawParagraph("${strings.packageIdLabel}: ${summary.packageName}", monoPaint, bottomGap = 3f)
            drawParagraph(
                "${strings.appCategoryLabel.trimEnd(':')}: ${summary.appCategory.label.get(language)}  |  " +
                    "${strings.versionLabel}: ${summary.versionName ?: strings.unknownVersion} (${strings.versionCodeLabel}: ${summary.versionCode})",
                bodyPaint,
                bottomGap = 3f
            )
            drawParagraph(
                "${strings.minSdkLabel}: API ${summary.minSdk}  |  ${strings.targetSdkLabel}: API ${summary.targetSdk}",
                bodyPaint,
                bottomGap = 3f
            )
            drawParagraph(
                "${strings.signingCertLabel}: ${if (summary.signedWithDebugKey) strings.signingDebugValue else strings.signingReleaseValue}",
                if (summary.signedWithDebugKey) alertPaint else bodyPaint,
                bottomGap = 3f
            )
            drawParagraph(
                "${strings.manifestFlagsLabel}: ${if (activeFlags.isEmpty()) strings.noneDetectedLabel else activeFlags.joinToString(", ")}",
                bodyPaint,
                bottomGap = 3f
            )
            if (summary.sha256.isNotBlank()) {
                drawParagraph("${strings.sha256Label}: ${summary.sha256}", monoPaint, bottomGap = 6f)
            }

            // 2. Score Breakdown & Risky Combos
            drawSectionHeader("${strings.scoreBreakdownTitle} (${summary.riskScore}/100)")
            val breakdown = summary.diagnosis.breakdown
            drawParagraph(summary.diagnosis.summaryText.get(language), itemTitlePaint, bottomGap = 5f)
            drawParagraph("• ${strings.scoreWeightPermissions}: ${breakdown.permissionRiskPoints} / 35", bodyPaint, bottomGap = 2f)
            drawParagraph("• ${strings.scoreWeightDex}: ${breakdown.dexRiskPoints} / 35", bodyPaint, bottomGap = 2f)
            drawParagraph("• ${strings.scoreWeightFlaws}: ${breakdown.securityAndComboPoints} / 30", bodyPaint, bottomGap = 5f)
            if (breakdown.triggeredCombos.isNotEmpty()) {
                drawParagraph(strings.riskyCombosTitle, itemTitlePaint, bottomGap = 3f)
                breakdown.triggeredCombos.forEach { combo ->
                    drawParagraph("• ${combo.get(language)}", alertPaint, indent = 10f, bottomGap = 2f)
                }
            }

            // 3. Recommendations
            drawSectionHeader(strings.recommendationsTitle)
            summary.diagnosis.recommendations.forEach { rec ->
                val priorityText = when (rec.priority) {
                    RecommendationPriority.ACTION_REQUIRED -> strings.priorityActionRequired
                    RecommendationPriority.BE_CAREFUL -> strings.priorityBeCareful
                    RecommendationPriority.ALL_GOOD -> strings.priorityAllGood
                }
                val titleL = layoutFor("[$priorityText] ${rec.title.get(language)}", itemTitlePaint, CONTENT_WIDTH)
                val detailL = layoutFor(rec.detail.get(language), bodyPaint, CONTENT_WIDTH - 10)
                ensureSpace(titleL.height + detailL.height + 8f)
                drawStaticLayout(titleL, MARGIN_X)
                y += titleL.height + 2f
                drawStaticLayout(detailL, MARGIN_X + 10f)
                y += detailL.height + 6f
            }

            // 4. Security & Build Warnings
            drawSectionHeader("${strings.codeWarningsTitle} (${summary.warnings.size})")
            if (summary.warnings.isEmpty()) {
                drawParagraph("${strings.noWarningsTitle} — ${strings.noWarningsSubtitle}", bodyPaint, bottomGap = 6f)
            } else {
                summary.warnings.forEach { warning ->
                    val wTitle = layoutFor("• ${warning.title.get(language)}", if (warning.isSevere) alertPaint else itemTitlePaint, CONTENT_WIDTH)
                    val wMean = layoutFor("${strings.whatItDoesLabel} ${warning.whatItMeans.get(language)}", bodyPaint, CONTENT_WIDTH - 10)
                    val wDmg = layoutFor("${strings.possibleDamageLabel} ${warning.possibleDamage.get(language)}", bodyPaint, CONTENT_WIDTH - 10)
                    ensureSpace(wTitle.height + wMean.height + wDmg.height + 12f)
                    drawStaticLayout(wTitle, MARGIN_X)
                    y += wTitle.height + 2f
                    drawStaticLayout(wMean, MARGIN_X + 10f)
                    y += wMean.height + 2f
                    drawStaticLayout(wDmg, MARGIN_X + 10f)
                    y += wDmg.height + 7f
                }
            }

            // 5. Permissions Analysis (Sorted)
            drawSectionHeader("${strings.permissionsSectionTitle} (${summary.permissions.size})")
            if (summary.permissions.isEmpty()) {
                drawParagraph(strings.menuPermissionsEmptySubtitle, bodyPaint, bottomGap = 6f)
            } else {
                val unnecessary = summary.permissions.count { it.level == PermLevel.CONTEXTUALLY_UNNECESSARY }
                val high = summary.permissions.count { it.level == PermLevel.HIGH_RISK }
                val dangerous = summary.permissions.count { it.level == PermLevel.DANGEROUS }
                val normal = summary.permissions.count { it.level == PermLevel.NORMAL }
                drawParagraph(
                    "${strings.filterUnnecessary}: $unnecessary  |  ${strings.filterHighRisk}: $high  |  " +
                        "${strings.filterDangerous}: $dangerous  |  ${strings.filterNormal}: $normal",
                    itemTitlePaint,
                    bottomGap = 6f
                )

                summary.permissions.forEachIndexed { index, perm ->
                    val title = perm.title?.get(language) ?: strings.customPermTitle
                    val category = perm.category?.get(language) ?: strings.customPermCategory
                    val meaning = perm.simpleMeaning?.get(language) ?: strings.customPermMeaning
                    val damage = perm.possibleDamage?.get(language) ?: strings.customPermDamage
                    val badge = permBadgeLabel(perm.level, strings)
                    val protLevel = perm.protectionLevel?.get(language) ?: permBadgeLabel(perm.baseLevel, strings)
                    val pts = if (perm.riskPoints > 0) "+${perm.riskPoints}" else "0"

                    val pHeader = layoutFor(
                        "${index + 1}. $title [$badge • $category • $pts]",
                        if (perm.level == PermLevel.CONTEXTUALLY_UNNECESSARY || perm.level == PermLevel.HIGH_RISK) alertPaint else itemTitlePaint,
                        CONTENT_WIDTH
                    )
                    val pWhat = layoutFor("${strings.whatItDoesLabel} $meaning", bodyPaint, CONTENT_WIDTH - 10)
                    val pWhy = perm.unnecessaryReason?.let {
                        layoutFor("${strings.whyUnnecessaryLabel} ${it.get(language)}", alertPaint, CONTENT_WIDTH - 10)
                    }
                    val pRisk = layoutFor("${strings.possibleDamageLabel} $damage", bodyPaint, CONTENT_WIDTH - 10)
                    val osDesc = perm.osDescription?.trim()
                    val pOsDesc = if (!osDesc.isNullOrBlank() && osDesc != meaning.trim()) {
                        layoutFor("${strings.androidOsDescriptionLabel} $osDesc", bodyPaint, CONTENT_WIDTH - 10)
                    } else null
                    val pTech = layoutFor(
                        "${perm.fullName}  |  ${strings.protectionLevelLabel}: $protLevel",
                        monoPaint,
                        CONTENT_WIDTH - 10
                    )

                    val needed = pHeader.height + pWhat.height + (pWhy?.height ?: 0) +
                        pRisk.height + (pOsDesc?.height ?: 0) + pTech.height + 16f
                    ensureSpace(needed)

                    drawStaticLayout(pHeader, MARGIN_X)
                    y += pHeader.height + 2f
                    drawStaticLayout(pWhat, MARGIN_X + 10f)
                    y += pWhat.height + 2f
                    if (pWhy != null) {
                        drawStaticLayout(pWhy, MARGIN_X + 10f)
                        y += pWhy.height + 2f
                    }
                    drawStaticLayout(pRisk, MARGIN_X + 10f)
                    y += pRisk.height + 2f
                    if (pOsDesc != null) {
                        drawStaticLayout(pOsDesc, MARGIN_X + 10f)
                        y += pOsDesc.height + 2f
                    }
                    drawStaticLayout(pTech, MARGIN_X + 10f)
                    y += pTech.height + 8f
                }
            }

            // 6. DEX Bytecode Analysis
            val dex = summary.dexAnalysis
            drawSectionHeader("${strings.codeBehaviorSectionTitle} (${dex.findings.size})")
            drawParagraph(
                "${strings.dexFilesScannedLabel}: ${dex.dexFilesCount}  |  " +
                    "${strings.dexClassesScannedLabel}: ${dex.totalClassesScanned}  |  " +
                    "${strings.dexMethodsScannedLabel}: ${dex.totalMethodsScanned}  |  " +
                    "${strings.dexObfuscatedRatioLabel}: ${(dex.obfuscatedClassRatio * 100).toInt()}%",
                itemTitlePaint,
                bottomGap = 6f
            )
            if (dex.findings.isEmpty()) {
                drawParagraph("${strings.noDexIssuesTitle} — ${strings.noDexIssuesSubtitle}", bodyPaint, bottomGap = 6f)
            } else {
                dex.findings.forEachIndexed { idx, finding ->
                    val cat = dexCategoryLabel(finding.category, strings)
                    val dHeader = layoutFor(
                        "${idx + 1}. ${finding.title.get(language)} [$cat • +${finding.weight}]",
                        if (finding.isSevere) alertPaint else itemTitlePaint,
                        CONTENT_WIDTH
                    )
                    val dMean = layoutFor("${strings.whatItDoesLabel} ${finding.plainMeaning.get(language)}", bodyPaint, CONTENT_WIDTH - 10)
                    val dRisk = layoutFor("${strings.possibleDamageLabel} ${finding.possibleDamage.get(language)}", bodyPaint, CONTENT_WIDTH - 10)
                    val dApis = layoutFor(
                        "${strings.dexRuleIdLabel}: ${finding.id}  |  ${finding.matchedApis.joinToString(", ")}",
                        monoPaint,
                        CONTENT_WIDTH - 10
                    )
                    ensureSpace(dHeader.height + dMean.height + dRisk.height + dApis.height + 14f)
                    drawStaticLayout(dHeader, MARGIN_X)
                    y += dHeader.height + 2f
                    drawStaticLayout(dMean, MARGIN_X + 10f)
                    y += dMean.height + 2f
                    drawStaticLayout(dRisk, MARGIN_X + 10f)
                    y += dRisk.height + 2f
                    drawStaticLayout(dApis, MARGIN_X + 10f)
                    y += dApis.height + 8f
                }
            }

            // 7. App Structure & Manifest Intent Signals
            drawSectionHeader("${strings.appStructureTitle} & ${strings.manifestSignalsTitle}")
            drawParagraph(
                "${strings.statActivities}: ${summary.totalActivities}  |  " +
                    "${strings.statServices}: ${summary.totalServices}  |  " +
                    "${strings.statReceivers}: ${summary.totalReceivers}  |  " +
                    "Providers: ${summary.totalProviders}  |  " +
                    "${strings.statExported}: ${summary.exportedComponentsCount}",
                bodyPaint,
                bottomGap = 4f
            )
            val signalLine = if (summary.manifestSignals.isEmpty()) {
                strings.noneDetectedLabel
            } else {
                summary.manifestSignals.joinToString(", ")
            }
            drawParagraph("${strings.manifestSignalsTitle}: $signalLine", monoPaint, bottomGap = 8f)

            finishCurrentPage()
        }

        private fun drawCoverBanner(
            summary: ApkSummary,
            language: AppLanguage,
            strings: AppUiStrings,
            generatedAtMillis: Long
        ) {
            val bannerColor = when (summary.riskTier) {
                RiskTier.CRITICAL -> Color.parseColor("#991B1B")
                RiskTier.HIGH -> Color.parseColor("#C2410C")
                RiskTier.MODERATE -> Color.parseColor("#B45309")
                RiskTier.LOW -> Color.parseColor("#166534")
            }
            val appTitle = summary.appName ?: strings.unknownApp
            val gradeText = riskGradeLabel(summary.riskTier, strings)
            val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                .format(Date(generatedAtMillis))

            val headerL = layoutFor("${strings.appName} — ${strings.threatAssessmentTitle}", subtitlePaint, CONTENT_WIDTH - 120)
            val appL = layoutFor(appTitle, titlePaint, CONTENT_WIDTH - 120)
            val metaL = layoutFor("$gradeText  •  $timestamp", subtitlePaint, CONTENT_WIDTH - 120)
            val bannerHeight = (12f + headerL.height + 3f + appL.height + 4f + metaL.height + 12f).coerceAtLeast(86f)

            fillPaint.color = bannerColor
            val rect = RectF(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + bannerHeight)
            canvas?.drawRoundRect(rect, 10f, 10f, fillPaint)

            canvas?.save()
            canvas?.translate(MARGIN_X + 14f, y + 12f)
            headerL.draw(canvas)
            canvas?.translate(0f, headerL.height + 3f)
            appL.draw(canvas)
            canvas?.translate(0f, appL.height + 4f)
            metaL.draw(canvas)
            canvas?.restore()

            // Score badge box on right
            val badgeTop = y + (bannerHeight - 54f) / 2f
            val badgeRect = RectF(PAGE_WIDTH - MARGIN_X - 96f, badgeTop, PAGE_WIDTH - MARGIN_X - 14f, badgeTop + 54f)
            fillPaint.color = Color.WHITE
            canvas?.drawRoundRect(badgeRect, 8f, 8f, fillPaint)

            val scorePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = bannerColor
                textSize = 20f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val outOfPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#475569")
                textSize = 9f
                textAlign = Paint.Align.CENTER
            }
            val cx = badgeRect.centerX()
            canvas?.drawText(summary.riskScore.toString(), cx, badgeRect.centerY() + 3f, scorePaint)
            canvas?.drawText(strings.scoreOutOf, cx, badgeRect.centerY() + 16f, outOfPaint)

            y += bannerHeight + 14f
        }

        private fun drawSectionHeader(title: String) {
            val headerLayout = layoutFor(title, sectionHeaderPaint, CONTENT_WIDTH)
            ensureSpace(headerLayout.height + 24f)
            y += 6f
            drawStaticLayout(headerLayout, MARGIN_X)
            y += headerLayout.height + 3f
            canvas?.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, dividerPaint)
            y += 7f
        }

        private fun drawParagraph(
            text: String,
            paint: TextPaint,
            indent: Float = 0f,
            bottomGap: Float = 4f
        ) {
            val layout = layoutFor(text, paint, (CONTENT_WIDTH - indent).toInt().coerceAtLeast(100))
            ensureSpace(layout.height + bottomGap)
            drawStaticLayout(layout, MARGIN_X + indent)
            y += layout.height + bottomGap
        }

        private fun layoutFor(text: String, paint: TextPaint, width: Int): StaticLayout {
            return StaticLayout.Builder
                .obtain(text, 0, text.length, paint, width)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(0f, 1.15f)
                .setIncludePad(false)
                .build()
        }

        private fun drawStaticLayout(layout: StaticLayout, x: Float) {
            val c = canvas ?: return
            c.save()
            c.translate(x, y)
            layout.draw(c)
            c.restore()
        }

        private fun ensureSpace(neededHeight: Float) {
            if (y > MARGIN_TOP && y + neededHeight > PAGE_HEIGHT - MARGIN_BOTTOM) {
                finishCurrentPage()
                startNewPage()
            }
        }

        private fun startNewPage() {
            pageNumber++
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            val page = document.startPage(pageInfo)
            currentPage = page
            canvas = page.canvas
            y = MARGIN_TOP
        }

        private fun finishCurrentPage() {
            val page = currentPage ?: return
            val c = canvas
            if (c != null) {
                val footerText = "${strings.appName} • Page $pageNumber"
                c.drawLine(
                    MARGIN_X,
                    PAGE_HEIGHT - 32f,
                    PAGE_WIDTH - MARGIN_X,
                    PAGE_HEIGHT - 32f,
                    dividerPaint
                )
                c.drawText(footerText, MARGIN_X, PAGE_HEIGHT - 18f, footerPaint)
            }
            document.finishPage(page)
            currentPage = null
            canvas = null
        }
    }
}
