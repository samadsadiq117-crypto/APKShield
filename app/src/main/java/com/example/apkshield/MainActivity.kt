package com.example.apkshield

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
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
                    },
                )
            }

            var language by remember {
                val savedCode = prefs.getString(KEY_LANGUAGE, AppLanguage.ENGLISH.code)
                mutableStateOf(
                    if (savedCode == AppLanguage.KANNADA.code) AppLanguage.KANNADA else AppLanguage.ENGLISH,
                )
            }

            APKShieldTheme(darkTheme = isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    ApkShieldApp(
                        language = language,
                        isDarkMode = isDarkMode,
                        onLanguageChange = { newLang ->
                            language = newLang
                            prefs.edit { putString(KEY_LANGUAGE, newLang.code) }
                        },
                    ) {
                        val next = !isDarkMode
                        isDarkMode = next
                        prefs.edit { putBoolean(KEY_DARK_MODE, next) }
                    }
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
    onToggleDarkMode: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val strings = AppLocalization.ui(language)

    var summary by remember { mutableStateOf<ApkSummary?>(null) }
    var scanError by remember { mutableStateOf<ScanError?>(null) }
    var busy by remember { mutableStateOf(value = false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { chosen ->
            scope.launch {
                busy = true
                scanError = null
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        val file = ApkLoader.copyToCache(context, chosen)
                        PermissionAnalyzer.analyze(context, file.absolutePath)
                    }
                }
                summary = result.getOrNull()
                scanError = when {
                    result.isFailure -> ScanError.READ_FILE
                    summary == null -> ScanError.INVALID_APK
                    else -> null
                }
                busy = false
            }
        }
    }

    val onPickApk = {
        picker.launch(
            arrayOf(
                "application/vnd.android.package-archive",
                "application/octet-stream",
                "*/*",
            ),
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center,
                        ) {
                            ShieldLogoIcon(
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f, fill = false)) {
                            Text(
                                text = strings.appName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = strings.appTagline,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                },
                actions = {
                    LanguageTogglePill(
                        selected = language,
                        onSelect = onLanguageChange,
                    )
                    Spacer(Modifier.width(6.dp))
                    ThemeToggleButton(
                        isDarkMode = isDarkMode,
                        label = if (isDarkMode) strings.switchToLightLabel else strings.switchToDarkLabel,
                        onToggle = onToggleDarkMode,
                    )
                    Spacer(Modifier.width(8.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
        ) {
            if (busy) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            val currentSummary = summary
            if (currentSummary == null) {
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
                )
            } else {
                ScanReportView(
                    summary = currentSummary,
                    language = language,
                    strings = strings,
                    onScanAnother = onPickApk,
                )
            }
        }
    }
}

@Composable
private fun LanguageTogglePill(
    selected: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, LocalShieldColors.current.cardBorder),
    ) {
        Row(
            modifier = Modifier.padding(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppLanguage.entries.forEach { lang ->
                val active = lang == selected
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (active) MaterialTheme.colorScheme.primary else Color.Transparent,
                        )
                        .clickable { onSelect(lang) }
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = lang.toggleLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (active) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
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
    onToggle: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, LocalShieldColors.current.cardBorder),
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable { onToggle() },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isDarkMode) {
                SunIcon(
                    tint = Color(0xFFFFD54F),
                    modifier = Modifier.size(15.dp),
                )
            } else {
                MoonIcon(
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(15.dp),
                )
            }
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun ShieldLogoIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.5f, h * 0.08f)
            lineTo(w * 0.88f, h * 0.24f)
            lineTo(w * 0.88f, h * 0.52f)
            cubicTo(w * 0.88f, h * 0.76f, w * 0.5f, h * 0.94f, w * 0.5f, h * 0.94f)
            cubicTo(w * 0.5f, h * 0.94f, w * 0.12f, h * 0.76f, w * 0.12f, h * 0.52f)
            lineTo(w * 0.12f, h * 0.24f)
            close()
        }
        drawPath(path = path, color = tint, style = Stroke(width = w * 0.12f))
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
    onPickApk: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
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
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    ShieldLogoIcon(
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(38.dp)
                    )
                }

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

        if (error != null) {
            Spacer(Modifier.height(16.dp))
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

@Composable
fun ScanReportView(
    summary: ApkSummary,
    language: AppLanguage,
    strings: AppUiStrings,
    onScanAnother: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf<PermLevel?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredPermissions = remember(summary.permissions, selectedFilter, searchQuery, language) {
        summary.permissions.filter { perm ->
            val matchesFilter = (selectedFilter == null) || (perm.level == selectedFilter)
            val titleText = perm.title?.get(language) ?: strings.customPermTitle
            val categoryText = perm.category?.get(language) ?: strings.customPermCategory
            val meaningText = perm.simpleMeaning?.get(language) ?: strings.customPermMeaning
            val damageText = perm.possibleDamage?.get(language) ?: strings.customPermDamage

            val matchesSearch = searchQuery.isBlank() ||
                perm.fullName.contains(searchQuery, ignoreCase = true) ||
                perm.shortName.contains(searchQuery, ignoreCase = true) ||
                titleText.contains(searchQuery, ignoreCase = true) ||
                categoryText.contains(searchQuery, ignoreCase = true) ||
                meaningText.contains(searchQuery, ignoreCase = true) ||
                damageText.contains(searchQuery, ignoreCase = true)
            matchesFilter && matchesSearch
        }
    }

    val countsByLevel = remember(summary.permissions) {
        summary.permissions.groupingBy(PermissionFinding::level).eachCount()
    }
    val highRiskCount = countsByLevel[PermLevel.HIGH_RISK] ?: 0
    val dangerousCount = countsByLevel[PermLevel.DANGEROUS] ?: 0
    val normalCount = countsByLevel[PermLevel.NORMAL] ?: 0
    val shieldColors = LocalShieldColors.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            AppHeaderCard(summary, strings, onScanAnother)
        }

        item {
            Spacer(Modifier.height(12.dp))
            RiskScoreCard(summary, strings)
        }

        if (summary.warnings.isNotEmpty()) {
            item {
                Spacer(Modifier.height(12.dp))
                SecurityWarningsSection(summary.warnings, language, strings)
            }
        }

        item {
            Spacer(Modifier.height(12.dp))
            ComponentStatsCard(summary, strings)
        }

        item {
            Spacer(Modifier.height(16.dp))
            Text(
                text = "${strings.permissionsSectionTitle} (${summary.permissions.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(8.dp))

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

            Spacer(Modifier.height(12.dp))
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
            items(filteredPermissions) { finding ->
                PermissionCard(finding = finding, language = language, strings = strings)
                Spacer(Modifier.height(10.dp))
            }
        }

        item {
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun AppHeaderCard(
    summary: ApkSummary,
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
            if (summary.appIcon != null) {
                Image(
                    bitmap = summary.appIcon.asImageBitmap(),
                    contentDescription = summary.appName ?: strings.unknownApp,
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    ShieldLogoIcon(
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(28.dp)
                    )
                }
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
                    text = summary.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${strings.versionLabel} ${summary.versionName ?: strings.unknownVersion} • ${strings.targetSdkLabel} ${summary.targetSdk}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
fun RiskScoreCard(summary: ApkSummary, strings: AppUiStrings) {
    val shieldColors = LocalShieldColors.current
    val (cardBg, accentFg, gradeText, adviceText) = when (summary.riskTier) {
        RiskTier.CRITICAL -> Quad(
            shieldColors.criticalBg,
            shieldColors.criticalFg,
            strings.riskGradeCritical,
            strings.riskAdviceCritical
        )
        RiskTier.HIGH -> Quad(
            shieldColors.highBg,
            shieldColors.highFg,
            strings.riskGradeHigh,
            strings.riskAdviceHigh
        )
        RiskTier.MODERATE -> Quad(
            shieldColors.moderateBg,
            shieldColors.moderateFg,
            strings.riskGradeModerate,
            strings.riskAdviceModerate
        )
        RiskTier.LOW -> Quad(
            shieldColors.safeBg,
            shieldColors.safeFg,
            strings.riskGradeLow,
            strings.riskAdviceLow
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, accentFg.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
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
                        .size(66.dp)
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

            Spacer(Modifier.height(10.dp))

            Text(
                text = adviceText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium,
                lineHeight = 20.sp
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = strings.threatScoreBasis,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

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

@Composable
fun PermissionCard(
    finding: PermissionFinding,
    language: AppLanguage,
    strings: AppUiStrings
) {
    val shieldColors = LocalShieldColors.current
    val (badgeBg, badgeText, badgeLabel) = when (finding.level) {
        PermLevel.HIGH_RISK -> Triple(shieldColors.criticalBg, shieldColors.criticalFg, strings.badgeHighRisk)
        PermLevel.DANGEROUS -> Triple(shieldColors.highBg, shieldColors.highFg, strings.badgeDangerous)
        PermLevel.NORMAL -> Triple(shieldColors.safeBg, shieldColors.safeFg, strings.badgeNormal)
    }

    val friendlyTitle = finding.title?.get(language) ?: strings.customPermTitle
    val category = finding.category?.get(language) ?: strings.customPermCategory
    val meaning = finding.simpleMeaning?.get(language) ?: strings.customPermMeaning
    val damage = finding.possibleDamage?.get(language) ?: strings.customPermDamage

    Card(
        modifier = Modifier.fillMaxWidth(),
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

            if (language == AppLanguage.ENGLISH) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = finding.fullName,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp
                )
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = "${strings.whatItDoesLabel} $meaning",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 18.sp
            )

            Spacer(Modifier.height(6.dp))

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
        }
    }
}
