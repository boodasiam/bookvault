package com.bookvault.books

import android.os.Bundle
import android.util.Base64
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import okhttp3.*
import java.io.IOException

class BookReaderActivity : AppCompatActivity() {
    private val client = OkHttpClient()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reader)

        val url = intent.getStringExtra("url") ?: ""
        val title = intent.getStringExtra("title") ?: "book"

        val webView = findViewById<WebView>(R.id.webView)
        val progress = findViewById<ProgressBar>(R.id.progressBar)

        if (url.isEmpty()) {
            Toast.makeText(this, "الكتاب غير متاح", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.webViewClient = WebViewClient()

        val request = Request.Builder().url(url).build()
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@BookReaderActivity, "فشل التحميل: ${e.message}", Toast.LENGTH_LONG).show()
                    finish()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                if (!response.isSuccessful) {
                    runOnUiThread {
                        Toast.makeText(this@BookReaderActivity, "خطأ: ${response.code}", Toast.LENGTH_LONG).show()
                        finish()
                    }
                    return
                }

                val contentType = response.header("Content-Type") ?: ""
                val bytes = response.body?.bytes() ?: return

                val isPdf = bytes.size > 4 && bytes[0] == '%'.toByte() && bytes[1] == 'P'.toByte() && bytes[2] == 'D'.toByte() && bytes[3] == 'F'.toByte()

                if (!isPdf) {
                    val preview = String(bytes, 0, minOf(bytes.size, 200))
                    runOnUiThread {
                        Toast.makeText(this@BookReaderActivity, "الملف مش PDF!\nContent-Type: $contentType\nPreview: $preview", Toast.LENGTH_LONG).show()
                        finish()
                    }
                    return
                }

                val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)

                runOnUiThread {
                    progress.visibility = View.GONE
                    webView.loadUrl("file:///android_asset/pdf_viewer.html")
                    webView.webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                            view?.evaluateJavascript("renderPdf('$base64')", null)
                        }
                    }
                }
            }
        })
    }
}
