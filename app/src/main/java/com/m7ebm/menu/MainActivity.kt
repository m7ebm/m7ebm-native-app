package com.m7ebm.menu

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.ConsoleMessage
import android.webkit.JsResult
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private var webView: WebView? = null

    companion object {
        private const val HOME_HOST = "m7ebm.m7ebm.workers.dev"
    }

    @SuppressLint("SetJavaScriptEnabled")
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
            /* عشان روابط target="_blank" (زي زر الإرسال عبر واتساب) تمر على shouldOverrideUrlLoading */
            settings.setSupportMultipleWindows(false)
            wv.webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    return handleUrl(request?.url?.toString())
                }

                @Deprecated("Deprecated in Java")
                override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                    return handleUrl(url)
                }

                override fun onRenderProcessGone(view: WebView?, detail: RenderProcessGoneDetail?): Boolean {
                    CrashLogger.append(applicationContext, "onRenderProcessGone crashed=" + detail?.didCrash())
                    view?.destroy()
                    finish()
                    return true
                }
            }
            wv.webChromeClient = object : WebChromeClient() {
                override fun onConsoleMessage(m: ConsoleMessage?): Boolean {
                    if (m != null) CrashLogger.append(applicationContext, "console: " + m.message() + " @" + m.lineNumber())
                    return true
                }

                override fun onJsAlert(view: WebView?, url: String?, message: String?, result: JsResult?): Boolean {
                    showJsDialog(message, result, false)
                    return true
                }

                override fun onJsConfirm(view: WebView?, url: String?, message: String?, result: JsResult?): Boolean {
                    showJsDialog(message, result, true)
                    return true
                }
            }
            wv.setDownloadListener { url, _, _, _, _ ->
                if (!url.isNullOrBlank()) openExternally(url)
            }
            CrashLogger.append(this, "loading url")
            wv.loadUrl("https://$HOME_HOST/")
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

    /* أي رابط خارج موقع المنيو (واتساب، تحميل التطبيق...) يُفتح في المتصفح أو التطبيق المناسب */
    private fun handleUrl(url: String?): Boolean {
        val u = url ?: return false
        if (u.startsWith("https://$HOME_HOST") || u.startsWith("http://$HOME_HOST")) return false
        openExternally(u)
        return true
    }

    private fun openExternally(url: String) {
        try {
            val intent = if (url.startsWith("intent:")) {
                Intent.parseUri(url, Intent.URI_INTENT_SCHEME)
            } else {
                Intent(Intent.ACTION_VIEW, Uri.parse(url))
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        } catch (e: Throwable) {
            CrashLogger.append(applicationContext, "openExternally failed: " + url)
        }
    }

    private fun showJsDialog(message: String?, result: JsResult?, confirm: Boolean) {
        if (isFinishing) {
            result?.cancel()
            return
        }
        val builder = AlertDialog.Builder(this)
            .setMessage(message ?: "")
            .setOnCancelListener { result?.cancel() }
        if (confirm) {
            builder.setPositiveButton("موافق") { _, _ -> result?.confirm() }
            builder.setNegativeButton("إلغاء") { _, _ -> result?.cancel() }
        } else {
            builder.setPositiveButton("حسنًا") { _, _ -> result?.confirm() }
        }
        try {
            builder.show()
        } catch (_: Throwable) {
            result?.cancel()
        }
    }

    /* زر الرجوع: يقفل السلة لو مفتوحة، وبعدها يرجع في الصفحات، وبعدها يخرج */
    override fun onBackPressed() {
        val wv = webView
        if (wv == null) {
            super.onBackPressed()
            return
        }
        wv.evaluateJavascript("(function(){var d=document.getElementById('cartDrawer');return !!(d&&d.classList.contains('is-open'));})()") { value ->
            if (value == "true") {
                wv.evaluateJavascript("(function(){var d=document.getElementById('cartDrawer');if(d&&d.classList.contains('is-open')){var b=d.querySelector('[data-action=\"close-cart\"]');if(b)b.click();}})()", null)
            } else if (wv.canGoBack()) {
                wv.goBack()
            } else {
                finish()
            }
        }
    }
}
