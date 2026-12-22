package com.bookvault.notes

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONArray

class MainActivity : AppCompatActivity() {
    private val PERMISSION_CODE = 100
    private lateinit var recycler: RecyclerView
    private lateinit var adapter: NotesAdapter
    private val notes = ArrayList<Note>()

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

        checkPermission()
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
        // TODO: رفع الصور في الخلفية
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
