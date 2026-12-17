package com.example.apkshield

import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.zip.ZipFile

enum class DexPatternCategory {
    DATA_EXFILTRATION,
    PRIVILEGE_ESCALATION,
    OBFUSCATION
}

data class DexApiFinding(
    val id: String,
    val category: DexPatternCategory,
    val title: BilingualText,
    val plainMeaning: BilingualText,
    val possibleDamage: BilingualText,
    val matchedApis: List<String>,
    val weight: Int,
    val isSevere: Boolean
)

data class DexAnalysisResult(
    val dexFilesCount: Int,
    val totalClassesScanned: Int,
    val totalMethodsScanned: Int,
    val totalStringsScanned: Int,
    val obfuscatedClassRatio: Float,
    val findings: List<DexApiFinding>
)

private data class ParsedDexTables(
    val strings: List<String>,
    val classDescriptors: List<String>,
    val methodSignatures: List<String>
)

object DexBytecodeAnalyzer {

    private const val MAX_DEX_BYTES = 48 * 1024 * 1024
    private const val MAX_STRINGS_PER_DEX = 250_000
    private const val MAX_METHODS_PER_DEX = 250_000

    private val FRAMEWORK_PREFIXES = listOf(
        "Landroid/",
        "Landroidx/",
        "Ljava/",
        "Ljavax/",
        "Lkotlin/",
        "Lkotlinx/",
        "Lcom/google/",
        "Ldalvik/",
        "Lorg/intellij/",
        "Lorg/jetbrains/"
    )

    fun analyzeApk(apkPath: String): DexAnalysisResult {
        val file = File(apkPath)
        if (!file.exists() || !file.isFile) {
            return DexAnalysisResult(0, 0, 0, 0, 0f, emptyList())
        }

        val allStrings = LinkedHashSet<String>(4096)
        val allClasses = LinkedHashSet<String>(1024)
        val allMethods = LinkedHashSet<String>(4096)
        var dexCount = 0

        runCatching {
            ZipFile(file).use { zip ->
                val entries = zip.entries()
                while (entries.hasMoreElements()) {
                    val entry = entries.nextElement()
                    val name = entry.name
                    if (!entry.isDirectory &&
                        name.startsWith("classes") &&
                        name.endsWith(".dex") &&
                        !name.contains("/")
                    ) {
                        val size = entry.size
                        if (size in 112..MAX_DEX_BYTES.toLong() || size == -1L) {
                            val bytes = zip.getInputStream(entry).use { stream ->
                                readBoundedBytes(stream, MAX_DEX_BYTES)
                            }
                            if (bytes != null) {
                                parseDexBytes(bytes)?.let { parsed ->
                                    dexCount++
                                    allStrings.addAll(parsed.strings)
                                    allClasses.addAll(parsed.classDescriptors)
                                    allMethods.addAll(parsed.methodSignatures)
                                }
                            }
                        }
                    }
                }
            }
        }

        return analyzeSignals(
            dexFilesCount = dexCount,
            classDescriptors = allClasses,
            methodSignatures = allMethods,
            strings = allStrings
        )
    }

    fun analyzeSignals(
        dexFilesCount: Int = 1,
        classDescriptors: Collection<String> = emptyList(),
        methodSignatures: Collection<String> = emptyList(),
        strings: Collection<String> = emptyList()
    ): DexAnalysisResult {
        val findings = mutableListOf<DexApiFinding>()

        val methodList = methodSignatures.toList()
        val stringList = strings.toList()
        val classList = classDescriptors.toList()

        // --- 1. DATA EXFILTRATION PATTERNS ---
        val smsSendMatches = matchMethods(
            methodList,
            "SmsManager;->sendTextMessage",
            "SmsManager;->sendMultipartTextMessage",
            "SmsManager;->sendDataMessage"
        )
        if (smsSendMatches.isNotEmpty()) {
            findings.add(
                DexApiFinding(
                    id = "DEX_SMS_SEND",
                    category = DexPatternCategory.DATA_EXFILTRATION,
                    title = BilingualText(
                        "Code Can Silently Send SMS",
                        "ಕೋಡ್ ರಹಸ್ಯವಾಗಿ ಎಸ್‌ಎಂಎಸ್ ಕಳುಹಿಸಬಲ್ಲದು"
                    ),
                    plainMeaning = BilingualText(
                        "The app's compiled code directly calls Android text-messaging APIs.",
                        "ಆ್ಯಪ್‌ನ ಕೋಡ್‌ನಲ್ಲಿ ನೇರವಾಗಿ ಎಸ್‌ಎಂಎಸ್ ಕಳುಹಿಸುವ ಆಂಡ್ರಾಯ್ಡ್ API ಬಳಸಲಾಗಿದೆ."
                    ),
                    possibleDamage = BilingualText(
                        "Can forward bank alerts or subscribe you to paid premium SMS services without asking.",
                        "ನಿಮ್ಮ ಅನುಮತಿ ಇಲ್ಲದೆ ಬ್ಯಾಂಕ್ ಸಂದೇಶಗಳನ್ನು ಕಳುಹಿಸಬಹುದು ಅಥವಾ ಹಣ ಕಡಿತವಾಗುವ ಎಸ್‌ಎಂಎಸ್ ಕಳುಹಿಸಬಹುದು."
                    ),
                    matchedApis = smsSendMatches,
                    weight = 12,
                    isSevere = true
                )
            )
        }

        val deviceIdMatches = matchMethods(
            methodList,
            "TelephonyManager;->getDeviceId",
            "TelephonyManager;->getImei",
            "TelephonyManager;->getSubscriberId",
            "TelephonyManager;->getSimSerialNumber",
            "TelephonyManager;->getLine1Number"
        )
        val networkMatches = matchMethods(
            methodList,
            "HttpURLConnection;",
            "URL;->openConnection",
            "OkHttpClient;",
            "java/net/Socket;->",
            "DatagramSocket;"
        ) + matchClasses(
            classList,
            "Ljava/net/HttpURLConnection;",
            "Lokhttp3/OkHttpClient;",
            "Ljava/net/Socket;"
        )
        if (deviceIdMatches.isNotEmpty() && networkMatches.isNotEmpty()) {
            findings.add(
                DexApiFinding(
                    id = "DEX_DEVICE_ID_EXFIL",
                    category = DexPatternCategory.DATA_EXFILTRATION,
                    title = BilingualText(
                        "Collects Phone ID & Uses Network",
                        "ಫೋನ್ ಗುರುತು ಸಂಗ್ರಹಿಸಿ ನೆಟ್‌ವರ್ಕ್ ಬಳಸುತ್ತದೆ"
                    ),
                    plainMeaning = BilingualText(
                        "Reads unique hardware/SIM identifiers (IMEI/IMSI) alongside internet socket or HTTP APIs.",
                        "ಫೋನ್ IMEI/SIM ಗುರುತನ್ನು ಓದುವ ಕೋಡ್ ಜೊತೆಗೆ ಇಂಟರ್ನೆಟ್ ಕಳುಹಿಸುವ API ಗಳಿವೆ."
                    ),
                    possibleDamage = BilingualText(
                        "Your phone's unique identity and SIM details can be sent to a remote tracking server.",
                        "ನಿಮ್ಮ ಫೋನ್ ಮತ್ತು ಸಿಮ್‌ನ ಗುರುತಿನ ಮಾಹಿತಿಯನ್ನು ಹೊರಗಿನ ಸರ್ವರ್‌ಗೆ ಕಳುಹಿಸಬಹುದು."
                    ),
                    matchedApis = (deviceIdMatches + networkMatches).distinct().take(6),
                    weight = 10,
                    isSevere = true
                )
            )
        }

        val contentQueryMatches = matchMethods(
            methodList,
            "ContentResolver;->query"
        )
        val sensitiveUriStrings = matchStrings(
            stringList,
            "content://sms",
            "content://call_log",
            "com.android.contacts"
        )
        if (contentQueryMatches.isNotEmpty() && sensitiveUriStrings.isNotEmpty() && networkMatches.isNotEmpty()) {
            findings.add(
                DexApiFinding(
                    id = "DEX_SENSITIVE_DB_EXFIL",
                    category = DexPatternCategory.DATA_EXFILTRATION,
                    title = BilingualText(
                        "Reads Private SMS/Contacts & Connects Online",
                        "ಖಾಸಗಿ ಎಸ್‌ಎಂಎಸ್/ಸಂಪರ್ಕ ಓದಿ ಆನ್‌ಲೈನ್‌ಗೆ ಕಳುಹಿಸಬಲ್ಲದು"
                    ),
                    plainMeaning = BilingualText(
                        "Code queries private message, call-log, or contact databases and also opens network connections.",
                        "ಎಸ್‌ಎಂಎಸ್, ಕರೆ ಪಟ್ಟಿ ಅಥವಾ ಸಂಪರ್ಕ ಡೇಟಾಬೇಸ್ ಓದುವ ಕೋಡ್ ಮತ್ತು ನೆಟ್‌ವರ್ಕ್ ಸಂಪರ್ಕ ಒಟ್ಟಿಗಿದೆ."
                    ),
                    possibleDamage = BilingualText(
                        "Classic data-exfiltration pattern used to upload OTPs, messages, and phonebooks.",
                        "ನಿಮ್ಮ ಓಟಿಪಿ, ಸಂದೇಶ ಮತ್ತು ಸಂಪರ್ಕ ಸಂಖ್ಯೆಗಳನ್ನು ಹ್ಯಾಕರ್ ಸರ್ವರ್‌ಗೆ ಕಳುಹಿಸುವ ಅಪಾಯವಿದೆ."
                    ),
                    matchedApis = (contentQueryMatches + sensitiveUriStrings + networkMatches.take(2)).distinct().take(6),
                    weight = 12,
                    isSevere = true
                )
            )
        }

        val clipboardScreenMatches = matchMethods(
            methodList,
            "ClipboardManager;->getPrimaryClip",
            "MediaProjectionManager;->createScreenCaptureIntent",
            "MediaProjection;->createVirtualDisplay"
        )
        if (clipboardScreenMatches.isNotEmpty()) {
            findings.add(
                DexApiFinding(
                    id = "DEX_CLIPBOARD_OR_SCREEN",
                    category = DexPatternCategory.DATA_EXFILTRATION,
                    title = BilingualText(
                        "Can Read Clipboard or Record Screen",
                        "ಕ್ಲಿಪ್‌ಬೋರ್ಡ್ ಓದಬಲ್ಲದು ಅಥವಾ ಪರದೆ ರೆಕಾರ್ಡ್ ಮಾಡಬಲ್ಲದು"
                    ),
                    plainMeaning = BilingualText(
                        "Compiled code uses clipboard-reading or live screen-capture APIs.",
                        "ನೀವು ಕಾಪಿ ಮಾಡಿದ ಪಠ್ಯವನ್ನು ಓದುವ ಅಥವಾ ಪರದೆಯನ್ನು ರೆಕಾರ್ಡ್ ಮಾಡುವ API ಕೋಡ್‌ನಲ್ಲಿದೆ."
                    ),
                    possibleDamage = BilingualText(
                        "Copied passwords, UPI IDs, or banking screens could be captured silently.",
                        "ನೀವು ಕಾಪಿ ಮಾಡಿದ ಪಾಸ್‌ವರ್ಡ್, ಯುಪಿಐ ವಿವರ ಅಥವಾ ಬ್ಯಾಂಕ್ ಪರದೆಯನ್ನು ಕದಿಯಬಹುದು."
                    ),
                    matchedApis = clipboardScreenMatches,
                    weight = 8,
                    isSevere = false
                )
            )
        }

        // --- 2. PRIVILEGE ESCALATION / SYSTEM ABUSE PATTERNS ---
        val shellMatches = matchMethods(
            methodList,
            "Runtime;->exec",
            "ProcessBuilder;->start"
        )
        val rootStrings = matchStrings(
            stringList,
            "/system/bin/su",
            "/system/xbin/su",
            "sbin/su",
            "pm install",
            "chmod 777"
        )
        if (shellMatches.isNotEmpty() && rootStrings.isNotEmpty()) {
            findings.add(
                DexApiFinding(
                    id = "DEX_ROOT_SHELL_ESCALATION",
                    category = DexPatternCategory.PRIVILEGE_ESCALATION,
                    title = BilingualText(
                        "Tries to Run Root / System Shell Commands",
                        "ಫೋನ್‌ನಲ್ಲಿ ರೂಟ್ ಅಥವಾ ಸಿಸ್ಟಮ್ ಕಮಾಂಡ್ ನಡೆಸಲು ಯತ್ನಿಸುತ್ತದೆ"
                    ),
                    plainMeaning = BilingualText(
                        "Code invokes native OS command execution alongside root ('su') or system install strings.",
                        "ಕೋಡ್ ಒಳಗೆ ಸಿಸ್ಟಮ್ ಕಮಾಂಡ್ ಮತ್ತು ರೂಟ್ ('su') ಪ್ರವೇಶಕ್ಕೆ ಸಂಬಂಧಿಸಿದ ಸೂಚನೆಗಳಿವೆ."
                    ),
                    possibleDamage = BilingualText(
                        "Can attempt privilege escalation to bypass Android security sandboxes and alter system files.",
                        "ಆಂಡ್ರಾಯ್ಡ್ ಸುರಕ್ಷತಾ ಗೋಡೆಗಳನ್ನು ದಾಟಿ ಫೋನ್ ಮೇಲೆ ಪೂರ್ಣ ನಿಯಂತ್ರಣ ಪಡೆಯಲು ಪ್ರಯತ್ನಿಸಬಹುದು."
                    ),
                    matchedApis = (shellMatches + rootStrings).distinct().take(6),
                    weight = 14,
                    isSevere = true
                )
            )
        } else if (shellMatches.isNotEmpty()) {
            findings.add(
                DexApiFinding(
                    id = "DEX_SHELL_EXEC",
                    category = DexPatternCategory.PRIVILEGE_ESCALATION,
                    title = BilingualText(
                        "Runs Hidden OS Shell Commands",
                        "ಗುಪ್ತ ಸಿಸ್ಟಮ್ ಕಮಾಂಡ್‌ಗಳನ್ನು ನಡೆಸಬಲ್ಲದು"
                    ),
                    plainMeaning = BilingualText(
                        "Uses Runtime.exec or ProcessBuilder to launch low-level Android shell commands.",
                        "ಸಾಮಾನ್ಯ ಆ್ಯಪ್‌ಗಳ ಬದಲು ನೇರವಾಗಿ ಆಂಡ್ರಾಯ್ಡ್ ಶೆಲ್ ಕಮಾಂಡ್ ನಡೆಸುವ ಕೋಡ್ ಇದೆ."
                    ),
                    possibleDamage = BilingualText(
                        "Can probe device files, kill background processes, or execute hidden binaries.",
                        "ಫೋನ್ ಫೈಲ್‌ಗಳನ್ನು ಪರಿಶೀಲಿಸಬಹುದು ಅಥವಾ ಗುಪ್ತ ಪ್ರೋಗ್ರಾಂಗಳನ್ನು ನಡೆಸಬಹುದು."
                    ),
                    matchedApis = shellMatches,
                    weight = 8,
                    isSevere = false
                )
            )
        }

        val adminMatches = matchMethods(
            methodList,
            "DevicePolicyManager;->lockNow",
            "DevicePolicyManager;->wipeData",
            "DevicePolicyManager;->resetPassword",
            "DevicePolicyManager;->resetPasswordWithToken"
        )
        if (adminMatches.isNotEmpty()) {
            findings.add(
                DexApiFinding(
                    id = "DEX_DEVICE_ADMIN_ABUSE",
                    category = DexPatternCategory.PRIVILEGE_ESCALATION,
                    title = BilingualText(
                        "Code Can Lock or Wipe Phone",
                        "ಕೋಡ್ ನಿಮ್ಮ ಫೋನ್ ಲಾಕ್ ಅಥವಾ ಡೇಟಾ ಅಳಿಸಬಲ್ಲದು"
                    ),
                    plainMeaning = BilingualText(
                        "Contains DevicePolicyManager calls that lock the screen, reset PINs, or erase the phone.",
                        "ಪರದೆ ಲಾಕ್ ಮಾಡುವ, ಪಾಸ್‌ವರ್ಡ್ ಬದಲಿಸುವ ಅಥವಾ ಫೋನ್ ಅಳಿಸುವ Device Admin API ಗಳಿವೆ."
                    ),
                    possibleDamage = BilingualText(
                        "Ransomware uses these APIs to lock users out of their own phones and demand payment.",
                        "ರಾನ್ಸಮ್‌ವೇರ್ ಆ್ಯಪ್‌ಗಳು ಇದನ್ನು ಬಳಸಿ ಫೋನ್ ಲಾಕ್ ಮಾಡಿ ಹಣಕ್ಕಾಗಿ ಬೇಡಿಕೆ ಇಡಬಹುದು."
                    ),
                    matchedApis = adminMatches,
                    weight = 12,
                    isSevere = true
                )
            )
        }

        val accessibilityActionMatches = matchMethods(
            methodList,
            "AccessibilityService;->performGlobalAction",
            "AccessibilityNodeInfo;->performAction"
        )
        if (accessibilityActionMatches.isNotEmpty()) {
            findings.add(
                DexApiFinding(
                    id = "DEX_ACCESSIBILITY_AUTO_CONTROL",
                    category = DexPatternCategory.PRIVILEGE_ESCALATION,
                    title = BilingualText(
                        "Code Can Tap Buttons Automatically",
                        "ಕೋಡ್ ತಾನಾಗಿಯೇ ಪರದೆಯ ಬಟನ್ ಒತ್ತಬಲ್ಲದು"
                    ),
                    plainMeaning = BilingualText(
                        "Uses Accessibility automation calls capable of clicking UI buttons without your finger.",
                        "ನಿಮ್ಮ ಬೆರಳು ಸ್ಪರ್ಶವಿಲ್ಲದೆಯೇ ಬೇರೆ ಆ್ಯಪ್‌ಗಳ ಬಟನ್ ಒತ್ತುವ ಕೋಡ್ ಇದೆ."
                    ),
                    possibleDamage = BilingualText(
                        "Banking trojans abuse this to grant themselves extra permissions or confirm fraudulent transfers.",
                        "ವಂಚಕ ಆ್ಯಪ್‌ಗಳು ತಮಗೆ ತಾವೇ ಅನುಮತಿ ಕೊಟ್ಟುಕೊಳ್ಳಲು ಅಥವಾ ಹಣ ಕಳುಹಿಸಲು ಇದನ್ನು ಬಳಸಬಹುದು."
                    ),
                    matchedApis = accessibilityActionMatches,
                    weight = 12,
                    isSevere = true
                )
            )
        }

        val packageInstallerMatches = matchMethods(
            methodList,
            "PackageInstaller;->createSession",
            "PackageInstaller;->openSession",
            "PackageInstaller\$Session;->commit"
        )
        if (packageInstallerMatches.isNotEmpty()) {
            findings.add(
                DexApiFinding(
                    id = "DEX_PACKAGE_INSTALLER",
                    category = DexPatternCategory.PRIVILEGE_ESCALATION,
                    title = BilingualText(
                        "Code Triggers App Installations",
                        "ಕೋಡ್ ಬೇರೆ ಆ್ಯಪ್ ಇನ್‌ಸ್ಟಾಲ್ ಮಾಡಲು ಪ್ರಚೋದಿಸುತ್ತದೆ"
                    ),
                    plainMeaning = BilingualText(
                        "Calls Android's PackageInstaller session APIs to install additional APKs.",
                        "ಹೊಸ APK ಫೈಲ್‌ಗಳನ್ನು ಇನ್‌ಸ್ಟಾಲ್ ಮಾಡುವ PackageInstaller API ಬಳಸಲಾಗಿದೆ."
                    ),
                    possibleDamage = BilingualText(
                        "Dropper malware uses this to install secondary spyware payloads after initial launch.",
                        "ಮೊದಲು ಸಾಮಾನ್ಯ ಆ್ಯಪ್‌ನಂತೆ ಬಂದು ನಂತರ ಗುಪ್ತವಾಗಿ ಬೇರೆ ವೈರಸ್ ಆ್ಯಪ್ ಇನ್‌ಸ್ಟಾಲ್ ಮಾಡಬಹುದು."
                    ),
                    matchedApis = packageInstallerMatches,
                    weight = 9,
                    isSevere = false
                )
            )
        }

        // --- 3. OBFUSCATION & DYNAMIC EVASION PATTERNS ---
        val dynamicLoadMatches = matchMethods(
            methodList,
            "DexClassLoader;",
            "InMemoryDexClassLoader;",
            "PathClassLoader;",
            "DexFile;->loadDex"
        ) + matchClasses(
            classList,
            "Ldalvik/system/DexClassLoader;",
            "Ldalvik/system/InMemoryDexClassLoader;"
        )
        if (dynamicLoadMatches.isNotEmpty()) {
            findings.add(
                DexApiFinding(
                    id = "DEX_DYNAMIC_CODE_LOADING",
                    category = DexPatternCategory.OBFUSCATION,
                    title = BilingualText(
                        "Loads Hidden Code at Runtime",
                        "ಆ್ಯಪ್ ಚಾಲನೆಯಲ್ಲಿದ್ದಾಗ ಗುಪ್ತ ಕೋಡ್ ಲೋಡ್ ಮಾಡುತ್ತದೆ"
                    ),
                    plainMeaning = BilingualText(
                        "Uses DexClassLoader / InMemoryDexClassLoader to load extra executable code dynamically.",
                        "ಆ್ಯಪ್ ಇನ್‌ಸ್ಟಾಲ್ ಆದ ನಂತರ ಹೊರಗಿನ ಅಥವಾ ಅಡಗಿಸಿದ ಕೋಡ್ ಅನ್ನು ಲೋಡ್ ಮಾಡುವ API ಇದೆ."
                    ),
                    possibleDamage = BilingualText(
                        "Malware hides its real harmful code inside encrypted assets or downloads it later to fool scanners.",
                        "ಸ್ಕ್ಯಾನರ್‌ಗಳನ್ನು ಮೋಸಗೊಳಿಸಲು ನಿಜವಾದ ವೈರಸ್ ಕೋಡ್ ಅನ್ನು ಅಡಗಿಸಿ ನಂತರ ಚಾಲನೆ ಮಾಡಬಹುದು."
                    ),
                    matchedApis = dynamicLoadMatches.distinct().take(6),
                    weight = 10,
                    isSevere = true
                )
            )
        }

        val reflectionMatches = matchMethods(
            methodList,
            "java/lang/Class;->forName",
            "java/lang/reflect/Method;->invoke"
        )
        val cryptoBase64Matches = matchMethods(
            methodList,
            "javax/crypto/Cipher;->doFinal",
            "android/util/Base64;->decode"
        )
        if (reflectionMatches.size >= 2 && cryptoBase64Matches.isNotEmpty()) {
            findings.add(
                DexApiFinding(
                    id = "DEX_REFLECTION_AND_ENCRYPTED_PAYLOAD",
                    category = DexPatternCategory.OBFUSCATION,
                    title = BilingualText(
                        "Hides Actions Using Reflection & Decryption",
                        "ಗುಪ್ತ ವಿಧಾನ ಮತ್ತು ಡಿಕ್ರಿಪ್ಶನ್ ಮೂಲಕ ಕೋಡ್ ಮರೆಮಾಡುತ್ತದೆ"
                    ),
                    plainMeaning = BilingualText(
                        "Combines Java reflection (Class.forName / Method.invoke) with Base64/Cipher decryption.",
                        "ಕೋಡ್ ಏನು ಮಾಡುತ್ತಿದೆ ಎಂದು ಮರೆಮಾಡಲು Reflection ಮತ್ತು Base64/Cipher ಬಳಸಲಾಗಿದೆ."
                    ),
                    possibleDamage = BilingualText(
                        "Used to conceal suspicious API names, C2 server URLs, and hidden commands from static inspection.",
                        "ಅಪಾಯಕಾರಿ ಕೋಡ್ ಮತ್ತು ರಹಸ್ಯ ಸರ್ವರ್ ವಿಳಾಸಗಳನ್ನು ಕಣ್ಣಿನಿಂದ ಮರೆಮಾಡಲು ಇದನ್ನು ಬಳಸುತ್ತಾರೆ."
                    ),
                    matchedApis = (reflectionMatches + cryptoBase64Matches).distinct().take(6),
                    weight = 9,
                    isSevere = true
                )
            )
        }

        val antiAnalysisMatches = matchMethods(
            methodList,
            "android/os/Debug;->isDebuggerConnected",
            "android/os/Debug;->waitForDebugger"
        )
        if (antiAnalysisMatches.isNotEmpty()) {
            findings.add(
                DexApiFinding(
                    id = "DEX_ANTI_DEBUG",
                    category = DexPatternCategory.OBFUSCATION,
                    title = BilingualText(
                        "Includes Anti-Inspection Checks",
                        "ತಪಾಸಣೆ ತಪ್ಪಿಸುವ (Anti-Debug) ಕೋಡ್ ಹೊಂದಿದೆ"
                    ),
                    plainMeaning = BilingualText(
                        "Checks whether a security debugger or inspection tool is attached.",
                        "ಯಾರಾದರೂ ಆ್ಯಪ್ ಪರಿಶೀಲಿಸುತ್ತಿದ್ದಾರೆಯೇ ಎಂದು ಪತ್ತೆಹಚ್ಚುವ ಕೋಡ್ ಇದರಲ್ಲಿದೆ."
                    ),
                    possibleDamage = BilingualText(
                        "Often used by malicious apps to hide harmful behavior when researchers test them.",
                        "ಸುರಕ್ಷತಾ ತಜ್ಞರು ಪರೀಕ್ಷಿಸುವಾಗ ತನ್ನ ಕೆಟ್ಟ ವರ್ತನೆಯನ್ನು ಮರೆಮಾಡಲು ಇದನ್ನು ಬಳಸಬಹುದು."
                    ),
                    matchedApis = antiAnalysisMatches,
                    weight = 6,
                    isSevere = false
                )
            )
        }

        // Measure obfuscated identifier ratio among non-framework classes
        val appClasses = classList.filter { desc ->
            FRAMEWORK_PREFIXES.none { desc.startsWith(it) }
        }
        val shortObfuscatedCount = appClasses.count { isObfuscatedDescriptor(it) }
        val obfRatio = if (appClasses.isNotEmpty()) {
            shortObfuscatedCount.toFloat() / appClasses.size.toFloat()
        } else {
            0f
        }
        if (appClasses.size >= 15 && obfRatio >= 0.35f) {
            val pct = (obfRatio * 100).toInt()
            findings.add(
                DexApiFinding(
                    id = "DEX_HEAVY_OBFUSCATION",
                    category = DexPatternCategory.OBFUSCATION,
                    title = BilingualText(
                        "Heavily Scrambled Code Names ($pct%)",
                        "ಕೋಡ್ ಹೆಸರುಗಳು ಹೆಚ್ಚು ಗೊಂದಲಮಯವಾಗಿವೆ ($pct%)"
                    ),
                    plainMeaning = BilingualText(
                        "$shortObfuscatedCount of ${appClasses.size} app classes use 1–2 letter scrambled names (e.g. a.b.c).",
                        "ಆ್ಯಪ್‌ನ ${appClasses.size} ಭಾಗಗಳಲ್ಲಿ $shortObfuscatedCount ಭಾಗಗಳು ಅರ್ಥವಾಗದ ಅಕ್ಷರಗಳಲ್ಲಿವೆ."
                    ),
                    possibleDamage = BilingualText(
                        "Makes code much harder to inspect; common in both commercial protectors and hidden malware.",
                        "ಆ್ಯಪ್‌ನ ಒಳಗಿನ ಕೋಡ್ ಏನು ಮಾಡುತ್ತಿದೆ ಎಂದು ಓದುವುದನ್ನು ಕಷ್ಟಕರವಾಗಿಸುತ್ತದೆ."
                    ),
                    matchedApis = appClasses.filter { isObfuscatedDescriptor(it) }.take(5),
                    weight = 6,
                    isSevere = false
                )
            )
        }

        return DexAnalysisResult(
            dexFilesCount = dexFilesCount,
            totalClassesScanned = classList.size,
            totalMethodsScanned = methodList.size,
            totalStringsScanned = stringList.size,
            obfuscatedClassRatio = obfRatio,
            findings = findings
        )
    }

    private fun isObfuscatedDescriptor(descriptor: String): Boolean {
        val inner = descriptor.removePrefix("L").removeSuffix(";")
        val segments = inner.split("/")
        val leaf = segments.lastOrNull()?.substringBefore('$') ?: return false
        return leaf.length <= 2 && leaf.all { it.isLetterOrDigit() }
    }

    private fun matchMethods(methods: List<String>, vararg needles: String): List<String> {
        val out = LinkedHashSet<String>()
        for (needle in needles) {
            methods.firstOrNull { it.contains(needle) }?.let { out.add(it) }
        }
        return out.toList()
    }

    private fun matchClasses(classes: List<String>, vararg needles: String): List<String> {
        val out = LinkedHashSet<String>()
        for (needle in needles) {
            classes.firstOrNull { it.contains(needle) }?.let { out.add(it) }
        }
        return out.toList()
    }

    private fun matchStrings(strings: List<String>, vararg needles: String): List<String> {
        val out = LinkedHashSet<String>()
        for (needle in needles) {
            strings.firstOrNull { it.contains(needle, ignoreCase = true) }?.let { out.add(it) }
        }
        return out.toList()
    }

    private fun readBoundedBytes(stream: java.io.InputStream, maxBytes: Int): ByteArray? {
        val buffer = ByteArray(16 * 1024)
        val out = java.io.ByteArrayOutputStream()
        var total = 0
        while (true) {
            val read = stream.read(buffer)
            if (read <= 0) break
            total += read
            if (total > maxBytes) return null
            out.write(buffer, 0, read)
        }
        return out.toByteArray()
    }

    private fun parseDexBytes(bytes: ByteArray): ParsedDexTables? {
        if (bytes.size < 112) return null
        // Magic: "dex\n"
        if (bytes[0] != 'd'.code.toByte() ||
            bytes[1] != 'e'.code.toByte() ||
            bytes[2] != 'x'.code.toByte() ||
            bytes[3] != '\n'.code.toByte()
        ) {
            return null
        }

        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val stringIdsSize = buf.getInt(0x38).coerceIn(0, MAX_STRINGS_PER_DEX)
        val stringIdsOff = buf.getInt(0x3C)
        val typeIdsSize = buf.getInt(0x40).coerceIn(0, MAX_STRINGS_PER_DEX)
        val typeIdsOff = buf.getInt(0x44)
        val methodIdsSize = buf.getInt(0x58).coerceIn(0, MAX_METHODS_PER_DEX)
        val methodIdsOff = buf.getInt(0x5C)

        if (stringIdsOff < 0 || stringIdsOff.toLong() + stringIdsSize * 4L > bytes.size) {
            return null
        }

        val strings = ArrayList<String>(stringIdsSize)
        for (i in 0 until stringIdsSize) {
            val dataOff = buf.getInt(stringIdsOff + i * 4)
            strings.add(readMutf8String(bytes, dataOff))
        }

        val typeDescriptors = ArrayList<String>(typeIdsSize)
        if (typeIdsOff >= 0 && typeIdsOff.toLong() + typeIdsSize * 4L <= bytes.size) {
            for (i in 0 until typeIdsSize) {
                val strIdx = buf.getInt(typeIdsOff + i * 4)
                typeDescriptors.add(strings.getOrElse(strIdx) { "" })
            }
        }

        val methodSigs = ArrayList<String>(methodIdsSize)
        if (methodIdsOff >= 0 && methodIdsOff.toLong() + methodIdsSize * 8L <= bytes.size) {
            for (i in 0 until methodIdsSize) {
                val base = methodIdsOff + i * 8
                val classIdx = buf.getShort(base).toInt() and 0xFFFF
                val nameIdx = buf.getInt(base + 4)
                val classDesc = typeDescriptors.getOrElse(classIdx) { "" }
                val methodName = strings.getOrElse(nameIdx) { "" }
                if (classDesc.isNotEmpty() && methodName.isNotEmpty()) {
                    methodSigs.add("$classDesc->$methodName")
                }
            }
        }

        return ParsedDexTables(
            strings = strings,
            classDescriptors = typeDescriptors.filter { it.startsWith("L") },
            methodSignatures = methodSigs
        )
    }

    private fun readMutf8String(bytes: ByteArray, offset: Int): String {
        if (offset < 0 || offset >= bytes.size) return ""
        var pos = offset
        // Skip ULEB128 utf16_size (max 5 bytes)
        var count = 0
        while (pos < bytes.size && count < 5) {
            val b = bytes[pos++].toInt() and 0xFF
            count++
            if ((b and 0x80) == 0) break
        }
        val start = pos
        val limit = minOf(bytes.size, start + 512)
        while (pos < limit && bytes[pos] != 0.toByte()) {
            pos++
        }
        return runCatching {
            String(bytes, start, pos - start, Charsets.UTF_8)
        }.getOrDefault("")
    }
}
