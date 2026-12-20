package com.m7ebm.menu

import android.app.AlertDialog
import android.os.Bundle
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private var webView: WebView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            setContentView(R.layout.activity_main)
            val wv = findViewById<WebView>(R.id.webview)
            webView = wv
            val settings: WebSettings = wv.settings
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            wv.webViewClient = WebViewClient()
            wv.loadUrl("https://m7ebm.m7ebm.workers.dev/")
        } catch (e: Throwable) {
            AlertDialog.Builder(this)
                .setTitle("Crash")
                .setMessage(e.toString() + "\n\n" + android.util.Log.getStackTraceString(e))
                .setPositiveButton("OK", null)
                .show()
        }
    }

    override fun onBackPressed() {
        val wv = webView
        if (wv != null && wv.canGoBack()) wv.goBack() else super.onBackPressed()
    }
}
