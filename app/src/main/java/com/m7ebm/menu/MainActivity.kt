package com.m7ebm.menu

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private var webView: WebView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        try {
            super.onCreate(savedInstanceState)
            CrashLogger.append(this, "onCreate start")
            setContentView(R.layout.activity_main)
            val wv = findViewById<WebView>(R.id.webview)
            webView = wv
            val settings: WebSettings = wv.settings
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            wv.webViewClient = object : WebViewClient() {
                override fun onRenderProcessGone(view: WebView?, detail: RenderProcessGoneDetail?): Boolean {
                    CrashLogger.append(applicationContext, "onRenderProcessGone crashed=" + detail?.didCrash())
                    view?.destroy()
                    finish()
                    return true
                }
            }
            CrashLogger.append(this, "loading url")
            wv.loadUrl("https://m7ebm.m7ebm.workers.dev/")
        } catch (e: Throwable) {
            val log = CrashLogger.dump(this, e)
            try {
                AlertDialog.Builder(this)
                    .setTitle("خطأ في التطبيق")
                    .setMessage(log.take(1500))
                    .setPositiveButton("مشاركة") { _, _ ->
                        val i = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, log)
                        }
                        startActivity(Intent.createChooser(i, "إرسال سجل الخطأ"))
                    }
                    .setNegativeButton("إغلاق", null)
                    .show()
            } catch (_: Throwable) { }
        }
    }

    override fun onBackPressed() {
        val wv = webView
        if (wv != null && wv.canGoBack()) wv.goBack() else super.onBackPressed()
    }
}
