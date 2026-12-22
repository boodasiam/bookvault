package com.bookvault.books

import android.content.Intent
import android.os.Bundle
import android.os.Environment
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import okhttp3.*
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class BookReaderActivity : AppCompatActivity() {
    private val client = OkHttpClient()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val url = intent.getStringExtra("url") ?: ""
        val title = intent.getStringExtra("title") ?: "book"

        if (url.isEmpty()) {
            Toast.makeText(this, "الكتاب غير متاح", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        Toast.makeText(this, "جاري تحميل الكتاب...", Toast.LENGTH_SHORT).show()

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

                val body = response.body ?: return
                val safeName = title.replace(Regex("[^a-zA-Z0-9]"), "_") + ".pdf"
                val file = File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), safeName)

                try {
                    FileOutputStream(file).use { out ->
                        body.byteStream().use { input ->
                            input.copyTo(out)
                        }
                    }
                    runOnUiThread {
                        openPdf(file)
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

    private fun openPdf(file: File) {
        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "مفيش قارئ PDF متاح", Toast.LENGTH_LONG).show()
        }
        finish()
    }
}
