package com.example.apkshield

object PermissionCatalog {

    private val extraHighRiskSpecs: Map<String, PermissionTextSpec> = mapOf(
        "BIND_NOTIFICATION_LISTENER_SERVICE" to PermissionTextSpec(
            title = BilingualText("Read All Notifications", "ಎಲ್ಲಾ ನೋಟಿಫಿಕೇಶನ್ ಓದುವುದು"),
            category = BilingualText("Notifications", "ಸೂಚನೆಗಳು"),
            simpleMeaning = BilingualText(
                "Lets the app read notifications from every other app on your phone, including bank alerts and chats.",
                "ಬ್ಯಾಂಕ್ ಸಂದೇಶ ಮತ್ತು ಚಾಟ್ ಸೇರಿದಂತೆ ನಿಮ್ಮ ಫೋನ್‌ನ ಎಲ್ಲಾ ಆ್ಯಪ್‌ಗಳ ನೋಟಿಫಿಕೇಶನ್ ಓದಬಲ್ಲದು."
            ),
            possibleDamage = BilingualText(
                "Can steal bank OTPs, WhatsApp messages, and email codes shown in notification pop-ups.",
                "ನೋಟಿಫಿಕೇಶನ್‌ನಲ್ಲಿ ಬರುವ ಬ್ಯಾಂಕ್ ಓಟಿಪಿ, ವಾಟ್ಸಾಪ್ ಸಂದೇಶ ಮತ್ತು ಪಾಸ್‌ವರ್ಡ್ ಕೋಡ್ ಕದಿಯಬಹುದು."
            )
        ),
        "USE_FULL_SCREEN_INTENT" to PermissionTextSpec(
            title = BilingualText("Take Over Full Screen", "ಪೂರ್ಣ ಪರದೆ ಆವರಿಸುವುದು"),
            category = BilingualText("Screen Overlay", "ಪರದೆ ನಿಯಂತ್ರಣ"),
            simpleMeaning = BilingualText(
                "Lets the app pop up over your entire screen even when the phone is locked.",
                "ಫೋನ್ ಲಾಕ್ ಆಗಿದ್ದರೂ ಪೂರ್ಣ ಪರದೆಯ ಮೇಲೆ ತನ್ನ ಪರದೆ ತೋರಿಸಲು ಅನುಮತಿಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Adware or fake apps abuse this to force full-screen ads or deceptive pop-ups.",
                "ಜಾಹೀರಾತು ಅಥವಾ ವಂಚಕ ಆ್ಯಪ್‌ಗಳು ಅನಿರೀಕ್ಷಿತವಾಗಿ ಪೂರ್ಣ ಪರದೆಯ ಪಾಪ್-ಅಪ್ ತೋರಿಸಬಹುದು."
            )
        ),
        "GET_TASKS" to PermissionTextSpec(
            title = BilingualText("See Running Apps", "ಚಾಲನೆಯಲ್ಲಿರುವ ಆ್ಯಪ್‌ಗಳನ್ನು ನೋಡುವುದು"),
            category = BilingualText("Usage Tracking", "ಬಳಕೆ ನಿಗಾ"),
            simpleMeaning = BilingualText(
                "Legacy permission to check which apps are currently open or recently used.",
                "ಈಗ ಯಾವ ಆ್ಯಪ್‌ಗಳು ತೆರೆದಿವೆ ಅಥವಾ ಇತ್ತೀಚೆಗೆ ಬಳಸಲಾಗಿದೆ ಎಂದು ನೋಡಬಲ್ಲದು."
            ),
            possibleDamage = BilingualText(
                "Used by older spyware and overlay trojans to detect when you launch a banking app.",
                "ನೀವು ಬ್ಯಾಂಕ್ ಆ್ಯಪ್ ತೆರೆದಾಗ ಪತ್ತೆಹಚ್ಚಲು ಹಳೆಯ ವಂಚಕ ಆ್ಯಪ್‌ಗಳು ಇದನ್ನು ಬಳಸುತ್ತವೆ."
            )
        )
    )

    private val extraDangerousSpecs: Map<String, PermissionTextSpec> = mapOf(
        "NEARBY_WIFI_DEVICES" to PermissionTextSpec(
            title = BilingualText("Find Nearby Wi-Fi Devices", "ಹತ್ತಿರದ ವೈ-ಫೈ ಸಾಧನಗಳನ್ನು ಹುಡುಕುವುದು"),
            category = BilingualText("Connectivity", "ಸಂಪರ್ಕ"),
            simpleMeaning = BilingualText(
                "Allows discovering and connecting directly to nearby Wi-Fi printers, TVs, or phones.",
                "ಹತ್ತಿರದ ವೈ-ಫೈ ಪ್ರಿಂಟರ್, ಟಿವಿ ಅಥವಾ ಫೋನ್‌ಗಳನ್ನು ಹುಡುಕಿ ಸಂಪರ್ಕಿಸಲು ಬಳಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Could reveal which nearby Wi-Fi devices are around your home or office.",
                "ನಿಮ್ಮ ಮನೆ ಅಥವಾ ಕಚೇರಿ ಸುತ್ತಲಿನ ವೈ-ಫೈ ಸಾಧನಗಳ ಮಾಹಿತಿಯನ್ನು ತಿಳಿಯಬಹುದು."
            )
        ),
        "READ_MEDIA_VISUAL_USER_SELECTED" to PermissionTextSpec(
            title = BilingualText("Access Selected Photos Only", "ನೀವು ಆಯ್ಕೆಮಾಡಿದ ಫೋಟೋಗಳನ್ನು ಮಾತ್ರ ನೋಡುವುದು"),
            category = BilingualText("Storage", "ಸಂಗ್ರಹಣೆ (Storage)"),
            simpleMeaning = BilingualText(
                "Lets the app see only the specific photos or videos you manually pick.",
                "ನೀವು ಕೈಯಾರೆ ಆಯ್ಕೆಮಾಡಿದ ಫೋಟೋ ಮತ್ತು ವಿಡಿಯೋಗಳನ್ನು ಮಾತ್ರ ನೋಡಲು ಅನುಮತಿಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Low risk — safer Android option that hides the rest of your gallery.",
                "ಕಡಿಮೆ ಅಪಾಯ — ಗ್ಯಾಲರಿಯ ಉಳಿದ ಫೋಟೋಗಳನ್ನು ಆ್ಯಪ್‌ನಿಂದ ಮರೆಮಾಡಿ ಸುರಕ್ಷಿತವಾಗಿಡುತ್ತದೆ."
            )
        ),
        "READ_BASIC_PHONE_STATE" to PermissionTextSpec(
            title = BilingualText("Check Basic Network Info", "ಮೂಲ ನೆಟ್‌ವರ್ಕ್ ಮಾಹಿತಿ ನೋಡುವುದು"),
            category = BilingualText("Phone Calls", "ಫೋನ್ ಕರೆಗಳು"),
            simpleMeaning = BilingualText(
                "Reads basic cellular network type (4G/5G) without seeing your phone number or calls.",
                "ನಿಮ್ಮ ಫೋನ್ ನಂಬರ್ ಅಥವಾ ಕರೆಗಳನ್ನು ನೋಡದೆ ಕೇವಲ 4G/5G ನೆಟ್‌ವರ್ಕ್ ಮಾಹಿತಿ ನೋಡುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Low risk — safer than full phone-state access.",
                "ಕಡಿಮೆ ಅಪಾಯ — ಕೇವಲ ನೆಟ್‌ವರ್ಕ್ ಮಾಹಿತಿ ಮಾತ್ರ ನೋಡುತ್ತದೆ."
            )
        ),
        "HIGH_SAMPLING_RATE_SENSORS" to PermissionTextSpec(
            title = BilingualText("Read High-Speed Motion Sensors", "ಅತಿ ವೇಗದ ಚಲನೆ ಸೆನ್ಸರ್ ಓದುವುದು"),
            category = BilingualText("Sensors", "ಸೆನ್ಸರ್‌ಗಳು"),
            simpleMeaning = BilingualText(
                "Reads phone gyroscope and accelerometer sensors very rapidly (used by VR, games, or step trackers).",
                "ಫೋನ್ ಚಲನೆಯ ಸೆನ್ಸರ್‌ಗಳನ್ನು ವೇಗವಾಗಿ ಓದುತ್ತದೆ (ಗೇಮ್ಸ್ ಅಥವಾ ವಿಆರ್ ಆ್ಯಪ್‌ಗಳಲ್ಲಿ ಬಳಸಲಾಗುತ್ತದೆ)."
            ),
            possibleDamage = BilingualText(
                "Mostly safe, though researchers warn extreme sensor sampling can hint at screen-tap vibrations.",
                "ಸಾಮಾನ್ಯವಾಗಿ ಸುರಕ್ಷಿತ, ಆದರೆ ಅತಿಯಾದ ಸೆನ್ಸರ್ ಡೇಟಾ ಬಳಕೆದಾರರ ಚಲನವಲನ ಅಂದಾಜಿಸಬಹುದು."
            )
        )
    )

    private val extraNormalSpecs: Map<String, PermissionTextSpec> = mapOf(
        "REORDER_TASKS" to PermissionTextSpec(
            title = BilingualText("Bring App Window Forward", "ಆ್ಯಪ್ ಪರದೆಯನ್ನು ಮುಂದೆ ತರುವುದು"),
            category = BilingualText("Display", "ಪರದೆ"),
            simpleMeaning = BilingualText(
                "Allows the app to bring its own open screen back to the front.",
                "ಈ ಆ್ಯಪ್ ತನ್ನದೇ ತೆರೆದ ಪರದೆಯನ್ನು ಮತ್ತೆ ಮುಂಭಾಗಕ್ಕೆ ತರಲು ಬಳಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Low risk — can occasionally jump back on screen unexpectedly.",
                "ಕಡಿಮೆ ಅಪಾಯ — ಕೆಲವೊಮ್ಮೆ ಆ್ಯಪ್ ಪರದೆ ತಾನಾಗಿಯೇ ಮುಂದೆ ಬರಬಹುದು."
            )
        ),
        "ACCESS_LOCATION_EXTRA_COMMANDS" to PermissionTextSpec(
            title = BilingualText("Refresh GPS Signal", "ಜಿಪಿಎಸ್ ಸಿಗ್ನಲ್ ನವೀಕರಿಸುವುದು"),
            category = BilingualText("Location", "ಸ್ಥಳ"),
            simpleMeaning = BilingualText(
                "Lets maps or navigation apps ask the phone's GPS chip for extra calibration updates.",
                "ನಕ್ಷೆ ಆ್ಯಪ್‌ಗಳು ಜಿಪಿಎಸ್ ಚಿಪ್‌ನಿಂದ ಸಿಗ್ನಲ್ ಸರಿಪಡಿಸಲು ಬಳಸುತ್ತದೆ."
            ),
            possibleDamage = BilingualText(
                "Safe by itself — cannot read GPS location without location permission.",
                "ಇದರಿಂದ ಮಾತ್ರ ಸ್ಥಳ ತಿಳಿಯಲು ಸಾಧ್ಯವಿಲ್ಲ; ಸುರಕ್ಷಿತವಾಗಿದೆ."
            )
        )
    )

    fun findKnownSpec(
        fullName: String,
        shortName: String
    ): Pair<PermLevel, PermissionTextSpec>? {
        AppLocalization.highRiskSpecs[shortName]?.let { return PermLevel.HIGH_RISK to it }
        extraHighRiskSpecs[shortName]?.let { return PermLevel.HIGH_RISK to it }

        AppLocalization.dangerousSpecs[shortName]?.let { return PermLevel.DANGEROUS to it }
        extraDangerousSpecs[shortName]?.let { return PermLevel.DANGEROUS to it }

        AppLocalization.findNormalSpec(fullName, shortName)?.let { return PermLevel.NORMAL to it }
        extraNormalSpecs[shortName]?.let { return PermLevel.NORMAL to it }

        return null
    }

    fun buildSmartFallbackSpec(
        fullName: String,
        shortName: String,
        osLabel: String?,
        osDescription: String?,
        isDangerous: Boolean
    ): PermissionTextSpec {
        val leaf = fullName.substringAfterLast('.').ifBlank { shortName }
        val formattedName = formatIdentifier(leaf)
        val cleanOsLabel = osLabel
            ?.takeIf { it.isNotBlank() && !it.contains('.') && it.length <= 60 }
            ?.replaceFirstChar { it.uppercase() }

        val titleEn = cleanOsLabel ?: formattedName
        val upper = "${fullName.uppercase()} ${shortName.uppercase()}"

        val category = when {
            containsAny(upper, "SMS", "MMS", "MESSAGE", "WAP") ->
                BilingualText("Messages", "ಸಂದೇಶಗಳು")
            containsAny(upper, "CALL", "PHONE", "TELEPHONY", "VOICEMAIL", "SIM") ->
                BilingualText("Phone Calls", "ಫೋನ್ ಕರೆಗಳು")
            containsAny(upper, "LOCATION", "GPS", "GEOFENCE") ->
                BilingualText("Location", "ಸ್ಥಳ")
            containsAny(upper, "CAMERA", "VIDEO", "PHOTO") ->
                BilingualText("Camera & Media", "ಕ್ಯಾಮೆರಾ ಮತ್ತು ಚಿತ್ರ")
            containsAny(upper, "AUDIO", "MIC", "RECORD", "SPEAKER") ->
                BilingualText("Audio & Mic", "ಧ್ವನಿ ಮತ್ತು ಮೈಕ್")
            containsAny(upper, "STORAGE", "MEDIA", "FILE", "EXTERNAL") ->
                BilingualText("Storage", "ಸಂಗ್ರಹಣೆ (Storage)")
            containsAny(upper, "WIFI", "NETWORK", "INTERNET", "BLUETOOTH", "NFC", "UWB") ->
                BilingualText("Connectivity", "ಸಂಪರ್ಕ")
            containsAny(upper, "NOTIFICATION", "BADGE", "PUSH", "C2DM", "GCM") ->
                BilingualText("Notifications", "ಸೂಚನೆಗಳು")
            containsAny(upper, "ALARM", "BOOT", "BACKGROUND", "SERVICE", "SYNC", "JOB") ->
                BilingualText("Background", "ಹಿನ್ನೆಲೆ")
            containsAny(upper, "SENSOR", "BIOMETRIC", "FINGERPRINT", "HEALTH", "ACTIVITY") ->
                BilingualText("Sensors & Health", "ಸೆನ್ಸರ್ ಮತ್ತು ಆರೋಗ್ಯ")
            else -> BilingualText("App Feature", "ಆ್ಯಪ್ ವೈಶಿಷ್ಟ್ಯ")
        }

        val cleanOsDesc = osDescription
            ?.trim()
            ?.takeIf { it.isNotBlank() }

        val meaningEn = cleanOsDesc ?: inferPlainMeaningEn(fullName, formattedName, upper, isDangerous)
        val meaningKn = if (fullName.startsWith("android.permission.")) {
            "ಆಂಡ್ರಾಯ್ಡ್ ಸಿಸ್ಟಮ್‌ನ '$titleEn' ಸೌಲಭ್ಯವನ್ನು ಬಳಸಲು ಈ ಅನುಮತಿ ಕೇಳಲಾಗಿದೆ."
        } else {
            "ಈ ಆ್ಯಪ್ ತನ್ನ '$titleEn' ಆಂತರಿಕ ಅಥವಾ ಪಾಲುದಾರ ಸೌಲಭ್ಯವನ್ನು ನಡೆಸಲು ಇದನ್ನು ಬಳಸುತ್ತದೆ."
        }

        val damageEn = if (isDangerous) {
            "Marked by Android as a sensitive permission — review whether '$titleEn' matches what this app should do."
        } else if (fullName.startsWith("android.permission.")) {
            "Standard Android capability for $titleEn. Generally low privacy risk on its own."
        } else {
            "App-specific or library permission — cannot access system SMS, contacts, or camera unless paired with dangerous permissions."
        }

        val damageKn = if (isDangerous) {
            "ಇದು ಸೂಕ್ಷ್ಮ ಅನುಮತಿಯಾಗಿದೆ — ಈ ಆ್ಯಪ್‌ಗೆ '$titleEn' ನಿಜವಾಗಿಯೂ ಬೇಕೇ ಎಂದು ಪರಿಶೀಲಿಸಿ."
        } else {
            "ಸಾಮಾನ್ಯ ಆ್ಯಪ್ ಸೌಲಭ್ಯ — ಇದರಿಂದ ನಿಮ್ಮ ಖಾಸಗಿ ಫೈಲ್ ಅಥವಾ ಸಂದೇಶಗಳಿಗೆ ನೇರ ಅಪಾಯ ಕಡಿಮೆ."
        }

        return PermissionTextSpec(
            title = BilingualText(titleEn, titleEn),
            category = category,
            simpleMeaning = BilingualText(meaningEn, meaningKn),
            possibleDamage = BilingualText(damageEn, damageKn)
        )
    }

    private fun inferPlainMeaningEn(
        fullName: String,
        formattedName: String,
        upper: String,
        isDangerous: Boolean
    ): String {
        val actionHint = when {
            containsAny(upper, "BADGE") -> "Updates unread notification number badges on the app launcher icon."
            containsAny(upper, "PUSH", "C2DM", "GCM", "MESSAGING") -> "Lets the app receive push alerts from messaging servers."
            containsAny(upper, "SHORTCUT", "LAUNCHER") -> "Lets the app manage its icon or shortcuts on your home screen."
            containsAny(upper, "WAKE", "LOCK", "KEEP_SCREEN") -> "Helps keep the app awake briefly while finishing a task."
            containsAny(upper, "SENSOR", "STEP", "MOTION") -> "Reads device hardware sensor readings for motion or orientation."
            containsAny(upper, "WIFI", "NETWORK", "BLUETOOTH", "NFC") -> "Helps the app check or connect to nearby networks or wireless accessories."
            containsAny(upper, "STORAGE", "MEDIA", "FILE") -> "Lets the app work with media or files permitted by Android."
            containsAny(upper, "CALL", "PHONE", "TELEPHONY") -> "Interacts with phone call status or calling features."
            containsAny(upper, "FOREGROUND_SERVICE") -> "Allows running an ongoing background task while showing a notification."
            else -> null
        }

        if (actionHint != null) return actionHint

        return when {
            fullName.startsWith("android.permission.") && isDangerous ->
                "Requests Android runtime permission \"$formattedName\" to access protected device data or hardware."
            fullName.startsWith("android.permission.") ->
                "Requests standard Android system capability \"$formattedName\"."
            else ->
                "Custom app or SDK permission (\"$formattedName\") used internally by this app or its libraries."
        }
    }

    private fun formatIdentifier(raw: String): String {
        val parts = raw.split('_', '-', '.')
            .filter { it.isNotBlank() }
        if (parts.isEmpty()) return raw
        return parts.joinToString(" ") { token ->
            when (token.uppercase()) {
                "WIFI" -> "Wi-Fi"
                "SMS" -> "SMS"
                "MMS" -> "MMS"
                "GPS" -> "GPS"
                "NFC" -> "NFC"
                "ID" -> "ID"
                "UI" -> "UI"
                "API" -> "API"
                "BLE" -> "BLE"
                else -> token.lowercase().replaceFirstChar { it.uppercase() }
            }
        }
    }

    private fun containsAny(haystack: String, vararg needles: String): Boolean =
        needles.any { haystack.contains(it) }
}
