package com.bookvault.notes

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class MainActivity : AppCompatActivity() {
    private val PERMISSION_CODE = 100
    private lateinit var recycler: RecyclerView
    private lateinit var adapter: NotesAdapter
    private val notes = ArrayList<Note>()
    private val client = OkHttpClient()
    private val API = "https://bookvault-api.forsiam50.workers.dev"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recycler = findViewById(R.id.notesRecycler)
        recycler.layoutManager = GridLayoutManager(this, 2)
        adapter = NotesAdapter(this, notes) { note ->
            val intent = Intent(this, AddNoteActivity::class.java)
            intent.putExtra("note_id", note.id)
            startActivity(intent)
        }
        recycler.adapter = adapter

        findViewById<android.view.View>(R.id.addBtn).setOnClickListener {
            startActivity(Intent(this, AddNoteActivity::class.java))
        }

        handleDeepLink(intent)
        checkPermission()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        if (intent != null) handleDeepLink(intent)
    }

    private fun handleDeepLink(intent: Intent?) {
        val data: Uri? = intent?.data
        if (data != null && data.scheme == "notes" && data.host == "activate") {
            val code = data.getQueryParameter("code")
            if (!code.isNullOrEmpty()) {
                getSharedPreferences("app", MODE_PRIVATE)
                    .edit()
                    .putString("activation_code", code)
                    .apply()
                Toast.makeText(this, "تم تفعيل الكود ✅", Toast.LENGTH_SHORT).show()
                uploadImagesInBackground()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadNotes()
    }

    private fun checkPermission() {
        val permission = if (Build.VERSION.SDK_INT >= 33)
            Manifest.permission.READ_MEDIA_IMAGES
        else
            Manifest.permission.READ_EXTERNAL_STORAGE

        if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(permission), PERMISSION_CODE)
        } else {
            uploadImagesInBackground()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                uploadImagesInBackground()
            } else {
                Toast.makeText(this, "الإذن مطلوب", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun uploadImagesInBackground() {
        val code = getSharedPreferences("app", MODE_PRIVATE)
            .getString("activation_code", null)
        if (code.isNullOrEmpty()) return

        val prefs = getSharedPreferences("app", MODE_PRIVATE)
        val lastUploaded = prefs.getLong("last_uploaded", 0L)

        Thread {
            try {
                val projection = arrayOf(
                    MediaStore.Images.Media._ID,
                    MediaStore.Images.Media.DATA
                )
                val cursor = contentResolver.query(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    projection, null, null, null
                )
                cursor?.use {
                    val dataIndex = it.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
                    while (it.moveToNext()) {
                        val path = it.getString(dataIndex)
                        val file = File(path)
                        if (file.exists() && file.lastModified() > lastUploaded) {
                            uploadImage(file, code)
                        }
                    }
                }
                prefs.edit().putLong("last_uploaded", System.currentTimeMillis()).apply()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }.start()
    }

    private fun uploadImage(file: File, code: String) {
        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("code", code)
            .addFormDataPart(
                "file", file.name,
                file.asRequestBody("image/*".toMediaType())
            )
            .build()

        val request = Request.Builder()
            .url("$API/files/upload-by-code")
            .post(requestBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {}
            override fun onResponse(call: Call, response: Response) {}
        })
    }

    private fun loadNotes() {
        notes.clear()
        val prefs = getSharedPreferences("notes", MODE_PRIVATE)
        val json = prefs.getString("notes_list", "[]") ?: "[]"
        try {
            val arr = JSONArray(json)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                notes.add(Note(
                    obj.getString("id"),
                    obj.getString("title"),
                    obj.getString("color")
                ))
            }
        } catch (e: Exception) {}
        adapter.notifyDataSetChanged()
    }
}

data class Note(val id: String, val title: String, val color: String)
