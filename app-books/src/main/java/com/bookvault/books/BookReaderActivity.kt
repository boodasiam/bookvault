package com.bookvault.books

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.github.barteksc.pdfviewer.PDFView
import okhttp3.*
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class BookReaderActivity : AppCompatActivity() {
    private val client = OkHttpClient()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reader)

        val url = intent.getStringExtra("url") ?: ""
        val title = intent.getStringExtra("title") ?: "book"

        val pdfView = findViewById<PDFView>(R.id.pdfView)
        val progress = findViewById<ProgressBar>(R.id.progressBar)

        if (url.isEmpty()) {
            Toast.makeText(this, "الكتاب غير متاح", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // تحميل الـ PDF
        val request = Request.Builder().url(url).build()
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@BookReaderActivity, "فشل التحميل", Toast.LENGTH_LONG).show()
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

                val body = response.body ?: return
                val safeName = title.replace(Regex("[^a-zA-Z0-9]"), "_") + ".pdf"
                val file = File(cacheDir, safeName)

                try {
                    FileOutputStream(file).use { out ->
                        body.byteStream().use { input -> input.copyTo(out) }
                    }

                    runOnUiThread {
                        progress.visibility = View.GONE
                        pdfView.visibility = View.VISIBLE
                        pdfView.fromFile(file)
                            .enableSwipe(true)
                            .swipeHorizontal(false)
                            .enableDoubletap(true)
                            .defaultPage(0)
                            .onError { e ->
                                Toast.makeText(this@BookReaderActivity, "خطأ في القراءة: ${e.message}", Toast.LENGTH_LONG).show()
                            }
                            .load()
                    }
                } catch (e: Exception) {
                    runOnUiThread {
                        Toast.makeText(this@BookReaderActivity, "فشل الحفظ: ${e.message}", Toast.LENGTH_LONG).show()
                        finish()
                    }
                }
            }
        })
    }
}
