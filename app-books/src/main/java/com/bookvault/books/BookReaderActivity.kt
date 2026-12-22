package com.bookvault.books

import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class BookReaderActivity : AppCompatActivity() {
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

        // نستخدم Google Docs Viewer لعرض PDF
        val viewerUrl = "https://docs.google.com/gview?embedded=true&url=${android.net.Uri.encode(url)}"

        webView.settings.javaScriptEnabled = true
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                progress.visibility = android.view.View.GONE
            }
        }
        webView.loadUrl(viewerUrl)
    }
}
