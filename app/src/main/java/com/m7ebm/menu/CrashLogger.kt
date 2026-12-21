package com.m7ebm.menu

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.webkit.WebView
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CrashLogger {
    private const val FILE_NAME = "m7ebm-log.txt"

    @Synchronized
    fun append(ctx: Context, line: String) {
        try {
            val ts = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US).format(Date())
            val dir = ctx.getExternalFilesDir(null) ?: ctx.filesDir
            File(dir, FILE_NAME).appendText("$ts  $line\n")
        } catch (_: Throwable) { }
    }

    fun dump(ctx: Context, throwable: Throwable): String {
        val sb = StringBuilder()
        sb.append("Device: ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL).append('\n')
        sb.append("Android: ").append(Build.VERSION.RELEASE).append(" (SDK ").append(Build.VERSION.SDK_INT).append(")\n")
        sb.append("WebView: ")
        try {
            if (Build.VERSION.SDK_INT >= 26) {
                sb.append(WebView.getCurrentWebViewPackage()?.versionName ?: "unknown")
            } else {
                sb.append("n/a")
            }
        } catch (_: Throwable) { sb.append("err") }
        sb.append("\n\n")
        sb.append(throwable.toString()).append('\n')
        sb.append(android.util.Log.getStackTraceString(throwable)).append('\n')
        val log = sb.toString()
        append(ctx, "CRASH " + log.replace("\n", " | "))
        saveToDownloads(ctx, log)
        return log
    }

    private fun saveToDownloads(ctx: Context, text: String) {
        try {
            val ts = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
            val name = "m7ebm-crash-$ts.txt"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, name)
                    put(MediaStore.Downloads.MIME_TYPE, "text/plain")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val resolver = ctx.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return
                resolver.openOutputStream(uri)?.use { it.write(text.toByteArray()) }
            } else {
                val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                File(dir, name).writeText(text)
            }
        } catch (_: Throwable) { }
    }
}
