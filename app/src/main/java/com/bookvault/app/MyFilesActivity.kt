package com.bookvault.app

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import okhttp3.*
import org.json.JSONObject
import java.io.IOException

class MyFilesActivity : AppCompatActivity() {
    private val client = OkHttpClient()
    private val API = "https://bookvault-api.forsiam50.workers.dev"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_files)

        val prefs = getSharedPreferences("app", MODE_PRIVATE)
        val token = prefs.getString("token", "") ?: ""

        val recycler = findViewById<RecyclerView>(R.id.filesRecycler)
        recycler.layoutManager = GridLayoutManager(this, 3)

        loadFiles(token, recycler)
    }

    private fun loadFiles(token: String, recycler: RecyclerView) {
        val request = Request.Builder()
            .url("$API/files")
            .header("Authorization", "Bearer $token")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread { Toast.makeText(this@MyFilesActivity, "خطأ: ${e.message}", Toast.LENGTH_SHORT).show() }
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string() ?: return
                runOnUiThread {
                    try {
                        val arr = JSONObject(body).getJSONArray("files")
                        val files = ArrayList<FileItem>()
                        for (i in 0 until arr.length()) {
                            val obj = arr.getJSONObject(i)
                            files.add(FileItem(
                                obj.getString("id"),
                                obj.getString("filename")
                            ))
                        }
                        recycler.adapter = FilesAdapter(this@MyFilesActivity, files, token, API)
                    } catch (e: Exception) {
                        Toast.makeText(this@MyFilesActivity, "خطأ: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        })
    }
}

data class FileItem(val id: String, val filename: String)
