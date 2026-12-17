package com.example.apkshield

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import com.example.apkshield.ui.theme.APKShieldTheme
import com.example.apkshield.ui.theme.LocalShieldColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.cos
import kotlin.math.sin

private enum class ScanError {
    READ_FILE,
    INVALID_APK
}

private enum class AppSubScreen {
    OVERVIEW,
    PERMISSIONS,
    CODE_BEHAVIOR,
    SAFETY_DETAILS,
    BENCHMARK
}

private const val PREFS_NAME = "apkshield_prefs"
private const val KEY_LANGUAGE = "app_language"
private const val KEY_DARK_MODE = "dark_mode"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val prefs = remember { context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE) }
            val systemDark = isSystemInDarkTheme()

            var isDarkMode by remember {
                mutableStateOf(
                    if (prefs.contains(KEY_DARK_MODE)) {
                        prefs.getBoolean(KEY_DARK_MODE, systemDark)
                    } else {
                        systemDark
                    }
                )
            }

            var language by remember {
                val savedCode = prefs.getString(KEY_LANGUAGE, AppLanguage.ENGLISH.code)
                mutableStateOf(
                    if (savedCode == AppLanguage.KANNADA.code) AppLanguage.KANNADA else AppLanguage.ENGLISH
                )
            }

            APKShieldTheme(darkTheme = isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ApkShieldApp(
                        language = language,
                        isDarkMode = isDarkMode,
                        onLanguageChange = { newLang ->
                            language = newLang
                            prefs.edit { putString(KEY_LANGUAGE, newLang.code) }
                        },
                        onToggleDarkMode = {
                            val next = !isDarkMode
                            isDarkMode = next
                            prefs.edit { putBoolean(KEY_DARK_MODE, next) }
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApkShieldApp(
    language: AppLanguage,
    isDarkMode: Boolean,
    onLanguageChange: (AppLanguage) -> Unit,
    onToggleDarkMode: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val strings = AppLocalization.ui(language)

    var summary by remember { mutableStateOf<ApkSummary?>(null) }
    var scanError by remember { mutableStateOf<ScanError?>(null) }
    var busy by remember { mutableStateOf(false) }
    var subScreen by remember { mutableStateOf(AppSubScreen.OVERVIEW) }
    var exportingReport by remember { mutableStateOf(false) }
    var exportedReport by remember { mutableStateOf<ExportedReportResult?>(null) }
    var exportError by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = subScreen != AppSubScreen.OVERVIEW) {
        subScreen = AppSubScreen.OVERVIEW
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { chosen ->
            scope.launch {
                busy = true
                scanError = null
                exportedReport = null
                exportError = null
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        val file = ApkLoader.copyToCache(context, chosen)
                        PermissionAnalyzer.analyze(context, file.absolutePath)
                    }
                }
                val parsed = result.getOrNull()
                summary = parsed
                subScreen = AppSubScreen.OVERVIEW
                scanError = when {
                    result.isFailure -> ScanError.READ_FILE
                    parsed == null -> ScanError.INVALID_APK
                    else -> null
                }
                busy = false
            }
        }
    }

    val savePdfLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val currentSummary = summary ?: return@rememberLauncherForActivityResult
        if (uri != null) {
            scope.launch {
                exportingReport = true
                exportError = null
                val ok = withContext(Dispatchers.IO) {
                    ReportExporter.writePdfToUri(context, uri, currentSummary, language, strings)
                }
                if (ok) {
                    val fileName = uri.lastPathSegment?.substringAfterLast('/')
                        ?: ReportExporter.buildSuggestedFileName(currentSummary)
                    exportedReport = ExportedReportResult(
                        uri = uri,
                        displayName = fileName,
                        locationLabel = fileName
                    )
                } else {
                    exportError = strings.reportSaveFailedText
                }
                exportingReport = false
            }
        }
    }

    val onPickApk = {
        picker.launch(
            arrayOf(
                "application/vnd.android.package-archive",
                "application/octet-stream",
                "*/*"
            )
        )
    }

    val onDownloadReport: (ApkSummary) -> Unit = { reportSummary ->
        if (!exportingReport) {
            exportError = null
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                scope.launch {
                    exportingReport = true
                    val saved = withContext(Dispatchers.IO) {
                        ReportExporter.savePdfToDownloads(context, reportSummary, language, strings)
                    }
                    exportingReport = false
                    if (saved != null) {
                        exportedReport = saved
                    } else {
                        savePdfLauncher.launch(ReportExporter.buildSuggestedFileName(reportSummary))
                    }
                }
            } else {
                savePdfLauncher.launch(ReportExporter.buildSuggestedFileName(reportSummary))
            }
        }
    }

    val onOpenExportedReport: (ExportedReportResult) -> Unit = { result ->
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(result.uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching {
            context.startActivity(Intent.createChooser(viewIntent, strings.openReportButton))
        }.onFailure {
            exportError = strings.reportSaveFailedText
        }
    }

    val onShareReport: (ApkSummary) -> Unit = { reportSummary ->
        val shareText = buildPlainShareReport(reportSummary, language, strings)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "${strings.appName} - ${reportSummary.appName ?: strings.unknownApp}")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(Intent.createChooser(intent, strings.shareReportButton))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_apkshield_logo),
                            contentDescription = strings.appName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    1.dp,
                                    Color(0xFF22D3EE).copy(alpha = 0.55f),
                                    RoundedCornerShape(10.dp)
                                )
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f, fill = false)) {
                            Text(
                                text = strings.appName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = strings.appTagline,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                actions = {
                    LanguageTogglePill(
                        selected = language,
                        onSelect = onLanguageChange
                    )
                    Spacer(Modifier.width(6.dp))
                    ThemeToggleButton(
                        isDarkMode = isDarkMode,
                        label = if (isDarkMode) strings.switchToLightLabel else strings.switchToDarkLabel,
                        onToggle = onToggleDarkMode
                    )
                    Spacer(Modifier.width(8.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            if (busy) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            when {
                subScreen == AppSubScreen.BENCHMARK -> {
                    BenchmarkScreen(
                        language = language,
                        strings = strings,
                        onBack = { subScreen = AppSubScreen.OVERVIEW }
                    )
                }

                summary == null -> {
                    val errorText = when (scanError) {
                        ScanError.READ_FILE -> strings.errorReadFile
                        ScanError.INVALID_APK -> strings.errorInvalidApk
                        null -> null
                    }
                    EmptyStateView(
                        strings = strings,
                        isBusy = busy,
                        error = errorText,
                        onPickApk = onPickApk,
                        onOpenBenchmark = { subScreen = AppSubScreen.BENCHMARK }
                    )
                }

                subScreen == AppSubScreen.PERMISSIONS -> {
                    PermissionsDetailScreen(
                        summary = summary!!,
                        language = language,
                        strings = strings,
                        onCategoryChange = { newCategory ->
                            summary = summary?.let {
                                PermissionAnalyzer.reclassifyAppCategory(it, newCategory)
                            }
                            exportedReport = null
                            exportError = null
                        },
                        onBack = { subScreen = AppSubScreen.OVERVIEW }
                    )
                }

                subScreen == AppSubScreen.CODE_BEHAVIOR -> {
                    CodeBehaviorScreen(
                        summary = summary!!,
                        language = language,
                        strings = strings,
                        onBack = { subScreen = AppSubScreen.OVERVIEW }
                    )
                }

                subScreen == AppSubScreen.SAFETY_DETAILS -> {
                    SafetyDetailsScreen(
                        summary = summary!!,
                        language = language,
                        strings = strings,
                        onBack = { subScreen = AppSubScreen.OVERVIEW }
                    )
                }

                else -> {
                    ScanOverviewScreen(
                        summary = summary!!,
                        language = language,
                        strings = strings,
                        isExportingReport = exportingReport,
                        exportedReport = exportedReport,
                        exportError = exportError,
                        onScanAnother = onPickApk,
                        onDownloadReport = { onDownloadReport(summary!!) },
                        onOpenExportedReport = onOpenExportedReport,
                        onShareReport = { onShareReport(summary!!) },
                        onOpenPermissions = { subScreen = AppSubScreen.PERMISSIONS },
                        onOpenCodeBehavior = { subScreen = AppSubScreen.CODE_BEHAVIOR },
                        onOpenSafetyDetails = { subScreen = AppSubScreen.SAFETY_DETAILS },
                        onOpenBenchmark = { subScreen = AppSubScreen.BENCHMARK }
                    )
                }
            }
        }
    }
}

private fun buildPlainShareReport(
    summary: ApkSummary,
    language: AppLanguage,
    strings: AppUiStrings
): String {
    val gradeText = when (summary.riskTier) {
        RiskTier.CRITICAL -> strings.riskGradeCritical
        RiskTier.HIGH -> strings.riskGradeHigh
        RiskTier.MODERATE -> strings.riskGradeModerate
        RiskTier.LOW -> strings.riskGradeLow
    }
    val sb = StringBuilder()
    sb.appendLine("${strings.appName} — ${strings.threatAssessmentTitle}")
    sb.appendLine("${summary.appName ?: strings.unknownApp} (${summary.packageName})")
    sb.appendLine("${strings.appCategoryLabel} ${summary.appCategory.label.get(language)}")
    sb.appendLine("$gradeText • ${summary.riskScore}/100")
    sb.appendLine()
    sb.appendLine(summary.diagnosis.summaryText.get(language))
    sb.appendLine()
    sb.appendLine("${strings.recommendationsTitle}:")
    summary.diagnosis.recommendations.forEach { rec ->
        sb.appendLine("• ${rec.title.get(language)}: ${rec.detail.get(language)}")
    }
    return sb.toString().trim()
}

@Composable
private fun SubScreenBackBar(
    title: String,
    backLabel: String,
    onBack: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onBack,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("← $backLabel", fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun LanguageTogglePill(
    selected: AppLanguage,
    onSelect: (AppLanguage) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, LocalShieldColors.current.cardBorder)
    ) {
        Row(
            modifier = Modifier.padding(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppLanguage.entries.forEach { lang ->
                val active = lang == selected
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (active) MaterialTheme.colorScheme.primary else Color.Transparent
                        )
                        .clickable { onSelect(lang) }
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = lang.toggleLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (active) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemeToggleButton(
    isDarkMode: Boolean,
    label: String,
    onToggle: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, LocalShieldColors.current.cardBorder),
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable { onToggle() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isDarkMode) {
                SunIcon(
                    tint = Color(0xFFFFD54F),
                    modifier = Modifier.size(15.dp)
                )
            } else {
                MoonIcon(
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(15.dp)
                )
            }
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun SunIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension * 0.24f
        drawCircle(color = tint, radius = radius, center = center)
        val outerR = size.minDimension * 0.44f
        val innerR = size.minDimension * 0.34f
        for (i in 0 until 8) {
            val angle = Math.toRadians(i * 45.0)
            val start = Offset(
                center.x + (innerR * cos(angle)).toFloat(),
                center.y + (innerR * sin(angle)).toFloat()
            )
            val end = Offset(
                center.x + (outerR * cos(angle)).toFloat(),
                center.y + (outerR * sin(angle)).toFloat()
            )
            drawLine(color = tint, start = start, end = end, strokeWidth = 2f, cap = StrokeCap.Round)
        }
    }
}

@Composable
private fun MoonIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.62f, h * 0.14f)
            cubicTo(w * 0.30f, h * 0.18f, w * 0.16f, h * 0.52f, w * 0.34f, h * 0.76f)
            cubicTo(w * 0.48f, h * 0.92f, w * 0.76f, h * 0.88f, w * 0.86f, h * 0.68f)
            cubicTo(w * 0.64f, h * 0.72f, w * 0.48f, h * 0.54f, w * 0.52f, h * 0.32f)
            cubicTo(w * 0.54f, h * 0.24f, w * 0.58f, h * 0.18f, w * 0.62f, h * 0.14f)
            close()
        }
        drawPath(path = path, color = tint)
    }
}

@Composable
fun EmptyStateView(
    strings: AppUiStrings,
    isBusy: Boolean,
    error: String?,
    onPickApk: () -> Unit,
    onOpenBenchmark: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(1.dp, LocalShieldColors.current.cardBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.apkshield_hero_banner),
                    contentDescription = "${strings.appName} — ${strings.appTagline}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(16.dp))
                        .border(
                            1.dp,
                            Color(0xFF22D3EE).copy(alpha = 0.45f),
                            RoundedCornerShape(16.dp)
                        )
                )

                Spacer(Modifier.height(18.dp))

                Text(
                    text = strings.emptyTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    text = strings.emptyDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 22.sp
                )

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = onPickApk,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(strings.scanningText, fontWeight = FontWeight.SemiBold)
                    } else {
                        Text(strings.selectApkButton, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        TextButton(
            onClick = onOpenBenchmark,
            enabled = !isBusy
        ) {
            Text(
                text = strings.benchmarkHomeButton,
                fontWeight = FontWeight.Medium
            )
        }

        if (error != null) {
            Spacer(Modifier.height(12.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

/**
 * 1ST CLICK / MAIN OVERVIEW SCREEN:
 * Designed in simple, non-technical language for everyday users:
 * 1. Simple App Header (Icon + Name + App Type + Scan Another)
 * 2. Risk Level & 0–100 Score + Quick Summary Counts + Plain Diagnosis Summary
 * 3. What You Should Do (Sorted Actionable Recommendations + Download Full PDF Report + Share)
 * 4. "See More Details" Menu (4 clean tappable rows -> 2nd click)
 */
@Composable
private fun ScanOverviewScreen(
    summary: ApkSummary,
    language: AppLanguage,
    strings: AppUiStrings,
    isExportingReport: Boolean,
    exportedReport: ExportedReportResult?,
    exportError: String?,
    onScanAnother: () -> Unit,
    onDownloadReport: () -> Unit,
    onOpenExportedReport: (ExportedReportResult) -> Unit,
    onShareReport: () -> Unit,
    onOpenPermissions: () -> Unit,
    onOpenCodeBehavior: () -> Unit,
    onOpenSafetyDetails: () -> Unit,
    onOpenBenchmark: () -> Unit
) {
    val unnecessaryCount = summary.permissions.count { it.level == PermLevel.CONTEXTUALLY_UNNECESSARY }
    val highRiskCount = summary.permissions.count { it.level == PermLevel.HIGH_RISK }
    val dangerousCount = summary.permissions.count { it.level == PermLevel.DANGEROUS }
    val dexCount = summary.dexAnalysis.findings.size

    val permissionsSubtitle = when {
        summary.permissions.isEmpty() -> strings.menuPermissionsEmptySubtitle
        unnecessaryCount > 0 ->
            "${summary.permissions.size} • $unnecessaryCount ${strings.filterUnnecessary}, $highRiskCount ${strings.filterHighRisk}"
        else ->
            "${summary.permissions.size} • $highRiskCount ${strings.filterHighRisk}, $dangerousCount ${strings.filterDangerous}"
    }

    val codeBehaviorSubtitle = if (dexCount == 0) {
        strings.menuCodeBehaviorClean
    } else {
        "$dexCount • ${summary.dexAnalysis.dexFilesCount} DEX"
    }

    val safetySubtitle = if (summary.warnings.isEmpty()) {
        strings.menuSafetyChecksClean
    } else {
        "${summary.warnings.size} ${strings.codeWarningsTitle.lowercase()} • ${summary.riskScore}${strings.scoreOutOf}"
    }

    val permAlertCount = unnecessaryCount + highRiskCount

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            SimpleAppHeaderCard(summary, language, strings, onScanAnother)
        }

        item {
            Spacer(Modifier.height(12.dp))
            DiagnosisSummaryCard(summary, language, strings)
        }

        item {
            Spacer(Modifier.height(12.dp))
            RecommendationsCard(
                recommendations = summary.diagnosis.recommendations,
                language = language,
                strings = strings,
                isExportingReport = isExportingReport,
                exportedReport = exportedReport,
                exportError = exportError,
                onDownloadReport = onDownloadReport,
                onOpenExportedReport = onOpenExportedReport,
                onShareReport = onShareReport
            )
        }

        item {
            Spacer(Modifier.height(18.dp))
            Text(
                text = strings.exploreDetailsTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(8.dp))
        }

        item {
            DetailMenuCard(
                title = strings.menuPermissionsTitle,
                subtitle = permissionsSubtitle,
                badgeText = if (permAlertCount > 0) "$permAlertCount !" else summary.permissions.size.toString(),
                highlightBadge = permAlertCount > 0,
                onClick = onOpenPermissions
            )
            Spacer(Modifier.height(10.dp))
        }

        item {
            DetailMenuCard(
                title = strings.menuCodeBehaviorTitle,
                subtitle = codeBehaviorSubtitle,
                badgeText = if (dexCount > 0) "$dexCount !" else "0",
                highlightBadge = dexCount > 0,
                onClick = onOpenCodeBehavior
            )
            Spacer(Modifier.height(10.dp))
        }

        item {
            DetailMenuCard(
                title = strings.menuSafetyChecksTitle,
                subtitle = safetySubtitle,
                badgeText = "${summary.riskScore}${strings.scoreOutOf}",
                highlightBadge = summary.warnings.isNotEmpty(),
                onClick = onOpenSafetyDetails
            )
            Spacer(Modifier.height(10.dp))
        }

        item {
            DetailMenuCard(
                title = strings.menuBenchmarkTitle,
                subtitle = strings.menuBenchmarkSubtitle,
                badgeText = "20",
                highlightBadge = false,
                onClick = onOpenBenchmark
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SimpleAppHeaderCard(
    summary: ApkSummary,
    language: AppLanguage,
    strings: AppUiStrings,
    onScanAnother: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, LocalShieldColors.current.cardBorder)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val context = LocalContext.current
            val appIcon = summary.appIcon
            if (appIcon != null && summary.packageName != context.packageName) {
                Image(
                    bitmap = appIcon.asImageBitmap(),
                    contentDescription = summary.appName ?: strings.unknownApp,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.ic_apkshield_logo),
                    contentDescription = summary.appName ?: strings.unknownApp,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(
                            1.dp,
                            Color(0xFF22D3EE).copy(alpha = 0.55f),
                            RoundedCornerShape(12.dp)
                        )
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = summary.appName ?: strings.unknownApp,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${strings.versionLabel} ${summary.versionName ?: strings.unknownVersion}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${strings.appCategoryLabel} ${summary.appCategory.label.get(language)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(8.dp))

            OutlinedButton(
                onClick = onScanAnother,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(strings.rescanButton, maxLines = 1)
            }
        }
    }
}

@Composable
private fun DiagnosisSummaryCard(
    summary: ApkSummary,
    language: AppLanguage,
    strings: AppUiStrings
) {
    val shieldColors = LocalShieldColors.current
    val (cardBg, accentFg, gradeText) = when (summary.riskTier) {
        RiskTier.CRITICAL -> Triple(shieldColors.criticalBg, shieldColors.criticalFg, strings.riskGradeCritical)
        RiskTier.HIGH -> Triple(shieldColors.highBg, shieldColors.highFg, strings.riskGradeHigh)
        RiskTier.MODERATE -> Triple(shieldColors.moderateBg, shieldColors.moderateFg, strings.riskGradeModerate)
        RiskTier.LOW -> Triple(shieldColors.safeBg, shieldColors.safeFg, strings.riskGradeLow)
    }

    val unnecessaryCount = summary.permissions.count { it.level == PermLevel.CONTEXTUALLY_UNNECESSARY }
    val sensitiveCount = summary.permissions.count {
        it.level == PermLevel.HIGH_RISK || it.level == PermLevel.DANGEROUS
    }
    val codeAlertsCount = summary.dexAnalysis.findings.size

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, accentFg.copy(alpha = 0.28f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.threatAssessmentTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = accentFg,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = gradeText,
                        style = MaterialTheme.typography.headlineSmall,
                        color = accentFg,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(shieldColors.scoreCircleBg)
                        .border(3.dp, accentFg, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = summary.riskScore.toString(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = accentFg
                        )
                        Text(
                            text = strings.scoreOutOf,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 9.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = summary.diagnosis.summaryText.get(language),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium,
                lineHeight = 21.sp
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OverviewStatPill(
                    count = unnecessaryCount,
                    label = strings.overviewStatUnnecessary,
                    alertBg = shieldColors.criticalBg,
                    alertFg = shieldColors.criticalFg,
                    neutralBg = shieldColors.scoreCircleBg,
                    modifier = Modifier.weight(1f)
                )
                OverviewStatPill(
                    count = sensitiveCount,
                    label = strings.overviewStatSensitive,
                    alertBg = shieldColors.highBg,
                    alertFg = shieldColors.highFg,
                    neutralBg = shieldColors.scoreCircleBg,
                    modifier = Modifier.weight(1f)
                )
                OverviewStatPill(
                    count = codeAlertsCount,
                    label = strings.overviewStatCodeAlerts,
                    alertBg = shieldColors.criticalBg,
                    alertFg = shieldColors.criticalFg,
                    neutralBg = shieldColors.scoreCircleBg,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = strings.threatScoreBasis,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun OverviewStatPill(
    count: Int,
    label: String,
    alertBg: Color,
    alertFg: Color,
    neutralBg: Color,
    modifier: Modifier = Modifier
) {
    val active = count > 0
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = if (active) alertBg else neutralBg,
        border = BorderStroke(
            width = 1.dp,
            color = if (active) alertFg.copy(alpha = 0.25f) else LocalShieldColors.current.cardBorder
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (active) alertFg else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) alertFg else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RecommendationsCard(
    recommendations: List<DiagnosisRecommendation>,
    language: AppLanguage,
    strings: AppUiStrings,
    isExportingReport: Boolean,
    exportedReport: ExportedReportResult?,
    exportError: String?,
    onDownloadReport: () -> Unit,
    onOpenExportedReport: (ExportedReportResult) -> Unit,
    onShareReport: () -> Unit
) {
    val shieldColors = LocalShieldColors.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, shieldColors.cardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = strings.recommendationsTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(Modifier.height(10.dp))

            recommendations.forEachIndexed { index, rec ->
                val (pillBg, pillFg, pillText) = when (rec.priority) {
                    RecommendationPriority.ACTION_REQUIRED ->
                        Triple(shieldColors.criticalBg, shieldColors.criticalFg, strings.priorityActionRequired)
                    RecommendationPriority.BE_CAREFUL ->
                        Triple(shieldColors.highBg, shieldColors.highFg, strings.priorityBeCareful)
                    RecommendationPriority.ALL_GOOD ->
                        Triple(shieldColors.safeBg, shieldColors.safeFg, strings.priorityAllGood)
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = pillBg
                    ) {
                        Text(
                            text = pillText,
                            style = MaterialTheme.typography.labelSmall,
                            color = pillFg,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = rec.title.get(language),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = rec.detail.get(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                }

                if (index < recommendations.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 10.dp),
                        color = shieldColors.cardBorder
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Button(
                onClick = onDownloadReport,
                enabled = !isExportingReport,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isExportingReport) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(strings.downloadingReportText, fontWeight = FontWeight.SemiBold)
                } else {
                    Text(strings.downloadReportButton, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(8.dp))

            OutlinedButton(
                onClick = onShareReport,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(strings.shareReportButton, fontWeight = FontWeight.SemiBold)
            }

            if (exportedReport != null) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = shieldColors.safeBg,
                    border = BorderStroke(1.dp, shieldColors.safeFg.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${strings.reportSavedPrefix} ${exportedReport.locationLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = shieldColors.safeFg,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        TextButton(onClick = { onOpenExportedReport(exportedReport) }) {
                            Text(
                                text = strings.openReportButton,
                                fontWeight = FontWeight.Bold,
                                color = shieldColors.safeFg
                            )
                        }
                    }
                }
            }

            if (exportError != null) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = exportError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailMenuCard(
    title: String,
    subtitle: String,
    badgeText: String,
    highlightBadge: Boolean,
    onClick: () -> Unit
) {
    val shieldColors = LocalShieldColors.current
    val badgeBg = if (highlightBadge) shieldColors.highBg else MaterialTheme.colorScheme.surfaceVariant
    val badgeFg = if (highlightBadge) shieldColors.highFg else MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, shieldColors.cardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(10.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = badgeBg
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = badgeFg,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "›",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * 2ND CLICK SCREEN: Sorted Permissions List (plain language first, 3rd click reveals risk + OS description + technical ID & protection level)
 */
@Composable
private fun PermissionsDetailScreen(
    summary: ApkSummary,
    language: AppLanguage,
    strings: AppUiStrings,
    onCategoryChange: (AppCategory) -> Unit,
    onBack: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf<PermLevel?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showCategoryPicker by remember { mutableStateOf(false) }

    val filteredPermissions = remember(summary.permissions, selectedFilter, searchQuery, language) {
        summary.permissions.filter { perm ->
            val matchesFilter = (selectedFilter == null) || (perm.level == selectedFilter)
            val titleText = perm.title?.get(language) ?: strings.customPermTitle
            val categoryText = perm.category?.get(language) ?: strings.customPermCategory
            val meaningText = perm.simpleMeaning?.get(language) ?: strings.customPermMeaning
            val damageText = perm.possibleDamage?.get(language) ?: strings.customPermDamage
            val reasonText = perm.unnecessaryReason?.get(language).orEmpty()
            val osDescText = perm.osDescription.orEmpty()
            val protLevelText = perm.protectionLevel?.get(language).orEmpty()

            val matchesSearch = searchQuery.isBlank() ||
                perm.fullName.contains(searchQuery, ignoreCase = true) ||
                perm.shortName.contains(searchQuery, ignoreCase = true) ||
                titleText.contains(searchQuery, ignoreCase = true) ||
                categoryText.contains(searchQuery, ignoreCase = true) ||
                meaningText.contains(searchQuery, ignoreCase = true) ||
                damageText.contains(searchQuery, ignoreCase = true) ||
                reasonText.contains(searchQuery, ignoreCase = true) ||
                osDescText.contains(searchQuery, ignoreCase = true) ||
                protLevelText.contains(searchQuery, ignoreCase = true)
            matchesFilter && matchesSearch
        }
    }

    val unnecessaryCount = summary.permissions.count { it.level == PermLevel.CONTEXTUALLY_UNNECESSARY }
    val highRiskCount = summary.permissions.count { it.level == PermLevel.HIGH_RISK }
    val dangerousCount = summary.permissions.count { it.level == PermLevel.DANGEROUS }
    val normalCount = summary.permissions.count { it.level == PermLevel.NORMAL }
    val shieldColors = LocalShieldColors.current

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenBackBar(
            title = "${strings.permissionsSectionTitle} (${summary.permissions.size})",
            backLabel = strings.backButton,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            item {
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(strings.searchPlaceholder) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = selectedFilter == null,
                        onClick = { selectedFilter = null },
                        label = { Text("${strings.filterAll} (${summary.permissions.size})") }
                    )
                    FilterChip(
                        selected = selectedFilter == PermLevel.CONTEXTUALLY_UNNECESSARY,
                        onClick = {
                            selectedFilter = if (selectedFilter == PermLevel.CONTEXTUALLY_UNNECESSARY) {
                                null
                            } else {
                                PermLevel.CONTEXTUALLY_UNNECESSARY
                            }
                        },
                        label = { Text("${strings.filterUnnecessary} ($unnecessaryCount)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = shieldColors.criticalBg,
                            selectedLabelColor = shieldColors.criticalFg
                        )
                    )
                    FilterChip(
                        selected = selectedFilter == PermLevel.HIGH_RISK,
                        onClick = {
                            selectedFilter = if (selectedFilter == PermLevel.HIGH_RISK) null else PermLevel.HIGH_RISK
                        },
                        label = { Text("${strings.filterHighRisk} ($highRiskCount)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = shieldColors.criticalBg,
                            selectedLabelColor = shieldColors.criticalFg
                        )
                    )
                    FilterChip(
                        selected = selectedFilter == PermLevel.DANGEROUS,
                        onClick = {
                            selectedFilter = if (selectedFilter == PermLevel.DANGEROUS) null else PermLevel.DANGEROUS
                        },
                        label = { Text("${strings.filterDangerous} ($dangerousCount)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = shieldColors.highBg,
                            selectedLabelColor = shieldColors.highFg
                        )
                    )
                    FilterChip(
                        selected = selectedFilter == PermLevel.NORMAL,
                        onClick = {
                            selectedFilter = if (selectedFilter == PermLevel.NORMAL) null else PermLevel.NORMAL
                        },
                        label = { Text("${strings.filterNormal} ($normalCount)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = shieldColors.safeBg,
                            selectedLabelColor = shieldColors.safeFg
                        )
                    )
                }

                Spacer(Modifier.height(8.dp))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showCategoryPicker = !showCategoryPicker },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, shieldColors.cardBorder)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${strings.contextCheckSummaryPrefix}: ${summary.appCategory.label.get(language)}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = if (showCategoryPicker) strings.doneLabel else "${strings.changeLabel} ›",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        AnimatedVisibility(visible = showCategoryPicker) {
                            Column {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = strings.changeCategoryHint,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(6.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    AppCategory.entries.forEach { cat ->
                                        FilterChip(
                                            selected = summary.appCategory == cat,
                                            onClick = { onCategoryChange(cat) },
                                            label = {
                                                Text(
                                                    text = cat.label.get(language),
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = strings.tapCardForTechHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
            }

            if (filteredPermissions.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, shieldColors.cardBorder)
                    ) {
                        Text(
                            text = strings.noMatchingPermissions,
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(filteredPermissions, key = { it.fullName }) { finding ->
                    PermissionCard(finding = finding, language = language, strings = strings)
                    Spacer(Modifier.height(10.dp))
                }
            }

            item {
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun PermissionCard(
    finding: PermissionFinding,
    language: AppLanguage,
    strings: AppUiStrings
) {
    val shieldColors = LocalShieldColors.current
    var showTechnical by remember { mutableStateOf(false) }

    val (badgeBg, badgeText, badgeLabel) = when (finding.level) {
        PermLevel.CONTEXTUALLY_UNNECESSARY ->
            Triple(shieldColors.criticalBg, shieldColors.criticalFg, strings.badgeUnnecessary)
        PermLevel.HIGH_RISK -> Triple(shieldColors.criticalBg, shieldColors.criticalFg, strings.badgeHighRisk)
        PermLevel.DANGEROUS -> Triple(shieldColors.highBg, shieldColors.highFg, strings.badgeDangerous)
        PermLevel.NORMAL -> Triple(shieldColors.safeBg, shieldColors.safeFg, strings.badgeNormal)
    }

    val friendlyTitle = finding.title?.get(language) ?: strings.customPermTitle
    val category = finding.category?.get(language) ?: strings.customPermCategory
    val meaning = finding.simpleMeaning?.get(language) ?: strings.customPermMeaning
    val damage = finding.possibleDamage?.get(language) ?: strings.customPermDamage
    val protectionText = finding.protectionLevel?.get(language) ?: when (finding.baseLevel) {
        PermLevel.NORMAL -> strings.badgeNormal
        PermLevel.DANGEROUS -> strings.badgeDangerous
        else -> strings.badgeHighRisk
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { showTechnical = !showTechnical },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, shieldColors.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = friendlyTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = category,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeBg
                ) {
                    Text(
                        text = badgeLabel,
                        color = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = "${strings.whatItDoesLabel} $meaning",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 18.sp
            )

            if (finding.unnecessaryReason != null) {
                Spacer(Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = shieldColors.criticalBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${strings.whyUnnecessaryLabel} ${finding.unnecessaryReason.get(language)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = shieldColors.criticalFg,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = if (showTechnical) strings.tapCardHideTechPrompt else strings.tapCardOpenTechPrompt,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )

            // 3RD CLICK: Risk Impact, Official Android System Description, and Technical Metadata
            AnimatedVisibility(visible = showTechnical) {
                val damageBg = if (finding.level == PermLevel.NORMAL) {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                } else {
                    shieldColors.damageBoxBg
                }
                val damageTextColor = if (finding.level == PermLevel.NORMAL) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    badgeText
                }

                Column(modifier = Modifier.padding(top = 10.dp)) {
                    HorizontalDivider(color = shieldColors.cardBorder)
                    Spacer(Modifier.height(8.dp))

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = damageBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${strings.possibleDamageLabel} $damage",
                            style = MaterialTheme.typography.bodySmall,
                            color = damageTextColor,
                            fontWeight = if (finding.level == PermLevel.NORMAL) FontWeight.Normal else FontWeight.Medium,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }

                    val osDesc = finding.osDescription?.trim()
                    if (!osDesc.isNullOrBlank() && osDesc != meaning.trim()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = strings.androidOsDescriptionLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = osDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 18.sp
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = strings.technicalCodeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = finding.fullName,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 11.sp
                    )

                    Spacer(Modifier.height(6.dp))
                    TechKeyValueRow(strings.protectionLevelLabel, protectionText)
                    TechKeyValueRow(
                        strings.permissionWeightLabel,
                        if (finding.riskPoints > 0) "+${finding.riskPoints}" else "0"
                    )
                }
            }
        }
    }
}

/**
 * 2ND CLICK SCREEN: DEX Bytecode Suspicious API Patterns (Grouped by Threat Category)
 * Plain-English explanation first; 3rd click expands risk impact, rule ID, and matched Dalvik API signatures.
 */
@Composable
private fun CodeBehaviorScreen(
    summary: ApkSummary,
    language: AppLanguage,
    strings: AppUiStrings,
    onBack: () -> Unit
) {
    val dex = summary.dexAnalysis
    val shieldColors = LocalShieldColors.current
    val groupedFindings = remember(dex.findings) {
        dex.findings.groupBy { it.category }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenBackBar(
            title = "${strings.codeBehaviorSectionTitle} (${dex.findings.size})",
            backLabel = strings.backButton,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            item {
                Spacer(Modifier.height(12.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, shieldColors.cardBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = strings.dexStatsTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            StatItem(strings.dexFilesScannedLabel, dex.dexFilesCount.toString())
                            StatItem(strings.dexClassesScannedLabel, dex.totalClassesScanned.toString())
                            StatItem(strings.dexMethodsScannedLabel, dex.totalMethodsScanned.toString())
                            StatItem(
                                strings.dexObfuscatedRatioLabel,
                                "${(dex.obfuscatedClassRatio * 100).toInt()}%",
                                highlight = dex.obfuscatedClassRatio >= 0.35f
                            )
                        }
                    }
                }
            }

            if (dex.findings.isEmpty()) {
                item {
                    Spacer(Modifier.height(12.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = shieldColors.safeBg),
                        border = BorderStroke(1.dp, shieldColors.safeFg.copy(alpha = 0.25f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = strings.noDexIssuesTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = shieldColors.safeFg
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = strings.noDexIssuesSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            } else {
                item {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = strings.tapCardForTechHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                }

                groupedFindings.forEach { (category, catFindings) ->
                    val categoryTitle = when (category) {
                        DexPatternCategory.DATA_EXFILTRATION -> strings.dexCategoryExfiltration
                        DexPatternCategory.PRIVILEGE_ESCALATION -> strings.dexCategoryPrivilege
                        DexPatternCategory.OBFUSCATION -> strings.dexCategoryObfuscation
                    }
                    item(key = "dex_header_${category.name}") {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "$categoryTitle (${catFindings.size})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(6.dp))
                    }
                    items(catFindings, key = { it.id }) { finding ->
                        DexFindingCard(finding = finding, language = language, strings = strings)
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }

            item {
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun DexFindingCard(
    finding: DexApiFinding,
    language: AppLanguage,
    strings: AppUiStrings
) {
    val shieldColors = LocalShieldColors.current
    var showTechnical by remember { mutableStateOf(false) }

    val categoryLabel = when (finding.category) {
        DexPatternCategory.DATA_EXFILTRATION -> strings.dexCategoryExfiltration
        DexPatternCategory.PRIVILEGE_ESCALATION -> strings.dexCategoryPrivilege
        DexPatternCategory.OBFUSCATION -> strings.dexCategoryObfuscation
    }
    val badgeBg = if (finding.isSevere) shieldColors.criticalBg else shieldColors.highBg
    val badgeFg = if (finding.isSevere) shieldColors.criticalFg else shieldColors.highFg

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { showTechnical = !showTechnical },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, shieldColors.cardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = finding.title.get(language),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = categoryLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(shape = RoundedCornerShape(8.dp), color = badgeBg) {
                    Text(
                        text = "+${finding.weight}",
                        color = badgeFg,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "${strings.whatItDoesLabel} ${finding.plainMeaning.get(language)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 18.sp
            )

            Spacer(Modifier.height(8.dp))
            Text(
                text = if (showTechnical) strings.tapCardHideTechPrompt else strings.tapCardOpenTechPrompt,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )

            // 3RD CLICK: Risk Impact, Detection Rule ID, and Matched Dalvik API Signatures
            AnimatedVisibility(visible = showTechnical) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    HorizontalDivider(color = shieldColors.cardBorder)
                    Spacer(Modifier.height(8.dp))

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = shieldColors.damageBoxBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${strings.possibleDamageLabel} ${finding.possibleDamage.get(language)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = badgeFg,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                    TechKeyValueRow(strings.dexRuleIdLabel, finding.id, mono = true)

                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = strings.dexMatchedApisLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    finding.matchedApis.forEach { api ->
                        Text(
                            text = "• $api",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

/**
 * 2ND CLICK SCREEN: Safety Checks & Weighted Score Breakdown
 * (3rd click expands technical Package ID, SHA-256, Signing Cert, Manifest Flags & Intent Signals, and component counts)
 */
@Composable
private fun SafetyDetailsScreen(
    summary: ApkSummary,
    language: AppLanguage,
    strings: AppUiStrings,
    onBack: () -> Unit
) {
    var showTechnicalInfo by remember { mutableStateOf(false) }
    val shieldColors = LocalShieldColors.current
    val breakdown = summary.diagnosis.breakdown

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenBackBar(
            title = strings.menuSafetyChecksTitle,
            backLabel = strings.backButton,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            item {
                Spacer(Modifier.height(12.dp))
                ScoreBreakdownCard(breakdown = breakdown, strings = strings)
            }

            if (breakdown.triggeredCombos.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(12.dp))
                    RiskyCombosCard(
                        combos = breakdown.triggeredCombos,
                        language = language,
                        strings = strings
                    )
                }
            }

            item {
                Spacer(Modifier.height(12.dp))
                if (summary.warnings.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = shieldColors.safeBg),
                        border = BorderStroke(1.dp, shieldColors.safeFg.copy(alpha = 0.25f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = strings.noWarningsTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = shieldColors.safeFg
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = strings.noWarningsSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 18.sp
                            )
                        }
                    }
                } else {
                    SecurityWarningsSection(summary.warnings, language, strings)
                }
            }

            // 3RD CLICK: Technical App Info, Cert/Hash, Manifest Signals & Components
            item {
                Spacer(Modifier.height(14.dp))
                OutlinedButton(
                    onClick = { showTechnicalInfo = !showTechnicalInfo },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (showTechnicalInfo) strings.hideTechnicalAppInfo else strings.showTechnicalAppInfo,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                AnimatedVisibility(visible = showTechnicalInfo) {
                    Column {
                        Spacer(Modifier.height(12.dp))
                        TechnicalPackageCard(summary = summary, language = language, strings = strings)
                        Spacer(Modifier.height(12.dp))
                        ComponentStatsCard(summary = summary, strings = strings)
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun ScoreBreakdownCard(
    breakdown: RiskScoreBreakdown,
    strings: AppUiStrings
) {
    val shieldColors = LocalShieldColors.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, shieldColors.cardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.scoreBreakdownTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${breakdown.totalScore}${strings.scoreOutOf}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(Modifier.height(12.dp))

            BreakdownBarRow(
                label = strings.scoreWeightPermissions,
                points = breakdown.permissionRiskPoints,
                maxPoints = 35,
                barColor = shieldColors.highFg
            )
            Spacer(Modifier.height(10.dp))
            BreakdownBarRow(
                label = strings.scoreWeightDex,
                points = breakdown.dexRiskPoints,
                maxPoints = 35,
                barColor = shieldColors.criticalFg
            )
            Spacer(Modifier.height(10.dp))
            BreakdownBarRow(
                label = strings.scoreWeightFlaws,
                points = breakdown.securityAndComboPoints,
                maxPoints = 30,
                barColor = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun BreakdownBarRow(
    label: String,
    points: Int,
    maxPoints: Int,
    barColor: Color
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "$points / $maxPoints",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { (points.toFloat() / maxPoints.toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = barColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
private fun RiskyCombosCard(
    combos: List<BilingualText>,
    language: AppLanguage,
    strings: AppUiStrings
) {
    val shieldColors = LocalShieldColors.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = shieldColors.highBg),
        border = BorderStroke(1.dp, shieldColors.highFg.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = strings.riskyCombosTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = shieldColors.highFg
            )
            Spacer(Modifier.height(8.dp))
            combos.forEach { combo ->
                Text(
                    text = "• ${combo.get(language)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 18.sp
                )
                Spacer(Modifier.height(4.dp))
            }
        }
    }
}

@Composable
private fun TechnicalPackageCard(
    summary: ApkSummary,
    language: AppLanguage,
    strings: AppUiStrings
) {
    val shieldColors = LocalShieldColors.current
    val activeFlags = buildList {
        if (summary.isDebuggable) add("debuggable")
        if (summary.usesCleartextTraffic) add("usesCleartextTraffic")
        if (summary.allowBackup) add("allowBackup")
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, shieldColors.cardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = strings.technicalAppInfoTitle,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(10.dp))
            TechKeyValueRow(strings.packageIdLabel, summary.packageName, mono = true)
            TechKeyValueRow(strings.appCategoryLabel.trimEnd(':'), summary.appCategory.label.get(language))
            TechKeyValueRow(strings.versionLabel, summary.versionName ?: strings.unknownVersion)
            TechKeyValueRow(strings.versionCodeLabel, summary.versionCode.toString())
            TechKeyValueRow(strings.minSdkLabel, "API ${summary.minSdk}")
            TechKeyValueRow(strings.targetSdkLabel, "API ${summary.targetSdk}")
            TechKeyValueRow(
                strings.signingCertLabel,
                if (summary.signedWithDebugKey) strings.signingDebugValue else strings.signingReleaseValue
            )
            TechKeyValueRow(
                strings.manifestFlagsLabel,
                if (activeFlags.isEmpty()) strings.noneDetectedLabel else activeFlags.joinToString(", "),
                mono = activeFlags.isNotEmpty()
            )

            if (summary.sha256.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = strings.sha256Label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = summary.sha256,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 11.sp
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = shieldColors.cardBorder
            )
            Text(
                text = strings.manifestSignalsTitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(4.dp))
            if (summary.manifestSignals.isEmpty()) {
                Text(
                    text = strings.noneDetectedLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                summary.manifestSignals.forEach { signal ->
                    Text(
                        text = "• $signal",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun TechKeyValueRow(label: String, value: String, mono: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.42f)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontFamily = if (mono) FontFamily.Monospace else FontFamily.Default,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.58f)
        )
    }
}

@Composable
fun SecurityWarningsSection(
    warnings: List<SecurityWarning>,
    language: AppLanguage,
    strings: AppUiStrings
) {
    val shieldColors = LocalShieldColors.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = shieldColors.warningBannerBg),
        border = BorderStroke(1.dp, shieldColors.criticalFg.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "${strings.codeWarningsTitle} (${warnings.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = shieldColors.criticalFg
            )
            Spacer(Modifier.height(10.dp))

            warnings.forEachIndexed { index, warning ->
                val titleColor = if (warning.isSevere) shieldColors.criticalFg else shieldColors.highFg
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "• ${warning.title.get(language)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = titleColor
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${strings.whatItDoesLabel} ${warning.whatItMeans.get(language)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 18.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = shieldColors.damageBoxBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${strings.possibleDamageLabel} ${warning.possibleDamage.get(language)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = titleColor,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
                if (index < warnings.lastIndex) {
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
fun ComponentStatsCard(summary: ApkSummary, strings: AppUiStrings) {
    val shieldColors = LocalShieldColors.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, shieldColors.cardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = strings.appStructureTitle,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                StatItem(label = strings.statActivities, value = summary.totalActivities.toString())
                StatItem(label = strings.statServices, value = summary.totalServices.toString())
                StatItem(label = strings.statReceivers, value = summary.totalReceivers.toString())
                StatItem(
                    label = strings.statExported,
                    value = summary.exportedComponentsCount.toString(),
                    highlight = summary.exportedComponentsCount > 0
                )
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String, highlight: Boolean = false) {
    val shieldColors = LocalShieldColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (highlight) shieldColors.highFg else MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * 2ND CLICK SCREEN: Benchmark Accuracy Validation
 * Plain-English accuracy overview first; 3rd click opens Confusion Matrix, Precision/Recall/F1, Live APK Test, and Samples.
 */
@Composable
private fun BenchmarkScreen(
    language: AppLanguage,
    strings: AppUiStrings,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var report by remember { mutableStateOf<BenchmarkReport?>(null) }
    var showTechnicalMetrics by remember { mutableStateOf(false) }
    var benignUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var maliciousUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var runningRealApks by remember { mutableStateOf(false) }
    val shieldColors = LocalShieldColors.current

    val benignPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) benignUris = uris
    }

    val maliciousPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) maliciousUris = uris
    }

    val apkMimeTypes = arrayOf(
        "application/vnd.android.package-archive",
        "application/octet-stream",
        "*/*"
    )

    LaunchedEffect(Unit) {
        report = withContext(Dispatchers.Default) {
            BenchmarkValidator.runDefaultBenchmark()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenBackBar(
            title = strings.benchmarkTitle,
            backLabel = strings.backButton,
            onBack = onBack
        )

        val currentReport = report
        if (currentReport == null || runningRealApks) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = if (runningRealApks) strings.realApkRunningText else strings.benchmarkRunning,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            val totalCorrect = currentReport.truePositives + currentReport.trueNegatives
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                item {
                    Spacer(Modifier.height(12.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = shieldColors.safeBg),
                        border = BorderStroke(1.dp, shieldColors.safeFg.copy(alpha = 0.25f))
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = strings.benchmarkPlainIntro,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 20.sp
                            )
                            Spacer(Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = strings.benchmarkCorrectLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = shieldColors.safeFg,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "$totalCorrect / ${currentReport.totalSamples}",
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = shieldColors.safeFg
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = shieldColors.scoreCircleBg,
                                    border = BorderStroke(2.dp, shieldColors.safeFg)
                                ) {
                                    Text(
                                        text = BenchmarkValidator.formatPercent(currentReport.accuracy),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = shieldColors.safeFg,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                            }

                            Spacer(Modifier.height(12.dp))
                            HorizontalDivider(color = shieldColors.safeFg.copy(alpha = 0.2f))
                            Spacer(Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = strings.benchmarkSafePassedLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${currentReport.trueNegatives} / ${currentReport.benignCount}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = shieldColors.safeFg
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = strings.benchmarkHarmfulCaughtLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${currentReport.truePositives} / ${currentReport.maliciousCount}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = shieldColors.safeFg
                                )
                            }
                        }
                    }
                }

                // 3RD CLICK: Expand Technical Metrics + Live Real APK Runner + Dataset List
                item {
                    Spacer(Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = { showTechnicalMetrics = !showTechnicalMetrics },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (showTechnicalMetrics) strings.hideTechnicalMetrics else strings.showTechnicalMetrics,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                if (showTechnicalMetrics) {
                    item {
                        Spacer(Modifier.height(12.dp))
                        BenchmarkTechnicalMetricsCard(report = currentReport, strings = strings)
                    }

                    item {
                        Spacer(Modifier.height(12.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, shieldColors.cardBorder)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = strings.realApkBenchmarkTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = strings.realApkBenchmarkHint,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 18.sp
                                )
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { benignPicker.launch(apkMimeTypes) },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = "${strings.pickBenignApksButton} (${benignUris.size})",
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { maliciousPicker.launch(apkMimeTypes) },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = "${strings.pickMaliciousApksButton} (${maliciousUris.size})",
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            scope.launch {
                                                runningRealApks = true
                                                val liveReport = withContext(Dispatchers.IO) {
                                                    val inputs = mutableListOf<RealApkSampleInput>()
                                                    benignUris.forEachIndexed { idx, uri ->
                                                        runCatching {
                                                            val file = ApkLoader.copyToCache(context, uri)
                                                            PermissionAnalyzer.analyze(context, file.absolutePath)?.let { parsed ->
                                                                inputs.add(
                                                                    RealApkSampleInput(
                                                                        name = uri.lastPathSegment ?: "Benign-${idx + 1}.apk",
                                                                        groundTruth = GroundTruthLabel.BENIGN,
                                                                        summary = parsed
                                                                    )
                                                                )
                                                            }
                                                        }
                                                    }
                                                    maliciousUris.forEachIndexed { idx, uri ->
                                                        runCatching {
                                                            val file = ApkLoader.copyToCache(context, uri)
                                                            PermissionAnalyzer.analyze(context, file.absolutePath)?.let { parsed ->
                                                                inputs.add(
                                                                    RealApkSampleInput(
                                                                        name = uri.lastPathSegment ?: "Malicious-${idx + 1}.apk",
                                                                        groundTruth = GroundTruthLabel.MALICIOUS,
                                                                        summary = parsed
                                                                    )
                                                                )
                                                            }
                                                        }
                                                    }
                                                    if (inputs.isNotEmpty()) {
                                                        BenchmarkValidator.evaluateRealApks(inputs)
                                                    } else {
                                                        BenchmarkValidator.runDefaultBenchmark()
                                                    }
                                                }
                                                report = liveReport
                                                runningRealApks = false
                                            }
                                        },
                                        enabled = benignUris.isNotEmpty() || maliciousUris.isNotEmpty(),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = strings.runRealApkBenchmarkButton,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    TextButton(
                                        onClick = {
                                            benignUris = emptyList()
                                            maliciousUris = emptyList()
                                            scope.launch {
                                                report = withContext(Dispatchers.Default) {
                                                    BenchmarkValidator.runDefaultBenchmark()
                                                }
                                            }
                                        }
                                    ) {
                                        Text(strings.clearRealApksButton, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = strings.benchmarkSamplesTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(8.dp))
                    }

                    items(currentReport.results) { sample ->
                        BenchmarkSampleCard(
                            sample = sample,
                            language = language,
                            strings = strings
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                }

                item {
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun BenchmarkTechnicalMetricsCard(
    report: BenchmarkReport,
    strings: AppUiStrings
) {
    val shieldColors = LocalShieldColors.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, shieldColors.cardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = strings.benchmarkMetricsTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatItem(strings.benchmarkAccuracyLabel, BenchmarkValidator.formatPercent(report.accuracy))
                StatItem(strings.benchmarkPrecisionLabel, BenchmarkValidator.formatPercent(report.precision))
                StatItem(strings.benchmarkRecallLabel, BenchmarkValidator.formatPercent(report.recall))
                StatItem(strings.benchmarkF1Label, BenchmarkValidator.formatPercent(report.f1Score))
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = shieldColors.cardBorder
            )

            Text(
                text = strings.benchmarkConfusionTitle,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(6.dp))
            TechKeyValueRow("True Positive (TP)", report.truePositives.toString())
            TechKeyValueRow("True Negative (TN)", report.trueNegatives.toString())
            TechKeyValueRow("False Positive (FP)", report.falsePositives.toString())
            TechKeyValueRow("False Negative (FN)", report.falseNegatives.toString())

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = shieldColors.cardBorder
            )

            Text(
                text = strings.benchmarkAvgScoresTitle,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(6.dp))
            TechKeyValueRow(
                strings.benchmarkActualSafe,
                "${BenchmarkValidator.formatScore(report.avgBenignScore)} / 100"
            )
            TechKeyValueRow(
                strings.benchmarkActualHarmful,
                "${BenchmarkValidator.formatScore(report.avgMaliciousScore)} / 100"
            )
        }
    }
}

@Composable
private fun BenchmarkSampleCard(
    sample: BenchmarkSampleResult,
    language: AppLanguage,
    strings: AppUiStrings
) {
    val shieldColors = LocalShieldColors.current
    val isBenign = sample.groundTruth == GroundTruthLabel.BENIGN
    val badgeBg = if (sample.isCorrect) shieldColors.safeBg else shieldColors.criticalBg
    val badgeFg = if (sample.isCorrect) shieldColors.safeFg else shieldColors.criticalFg
    val truthLabel = if (isBenign) strings.benchmarkActualSafe else strings.benchmarkActualHarmful
    val predictedText = if (sample.predictedLabel == GroundTruthLabel.BENIGN) {
        strings.benchmarkPredictedSafe
    } else {
        strings.benchmarkPredictedHarmful
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, shieldColors.cardBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = sample.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Surface(shape = RoundedCornerShape(8.dp), color = badgeBg) {
                    Text(
                        text = "${sample.computedScore}/100",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = badgeFg,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = sample.description.get(language),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "$truthLabel • $predictedText",
                style = MaterialTheme.typography.labelSmall,
                color = badgeFg,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
