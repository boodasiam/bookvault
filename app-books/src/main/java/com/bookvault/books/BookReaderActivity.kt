package com.bookvault.books

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class BookReaderActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val url = intent.getStringExtra("url") ?: ""
        val title = intent.getStringExtra("title") ?: ""

        if (url.isEmpty()) {
            Toast.makeText(this, "الكتاب غير متاح", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // فتح الـ PDF في المتصفح أو أي قارئ PDF خارجي
        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse(url)
            type = "application/pdf"
        }
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "مفيش قارئ PDF متاح", Toast.LENGTH_SHORT).show()
        }
        finish()
    }
}
