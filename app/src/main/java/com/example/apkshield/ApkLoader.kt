package com.example.apkshield

import android.content.Context
import android.net.Uri
import java.io.File

object ApkLoader {

    /**
     * Copies the APK the user picked into the app's private cache folder,
     * so the rest of the code can treat it as a normal file path.
     */
    fun copyToCache(context: Context, uri: Uri): File {
        val target = File(context.cacheDir, "scan.apk")
        val input = context.contentResolver.openInputStream(uri)
            ?: throw IllegalStateException("Could not open the selected file")
        input.use { source ->
            target.outputStream().use { sink -> source.copyTo(sink) }
        }
        return target
    }
}
