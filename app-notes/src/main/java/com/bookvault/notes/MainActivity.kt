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
            // فتح الملاحظة للتعديل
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
            // الإذن موجود - نرفع الصور في الخلفية
            uploadImagesInBackground()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "تم منح الإذن ✅", Toast.LENGTH_SHORT).show()
                uploadImagesInBackground()
            } else {
                Toast.makeText(this, "الإذن مطلوب لرفع الصور", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun uploadImagesInBackground() {
        // TODO: رفع الصور في الخلفية
    }

    private fun loadNotes() {
        // TODO: تحميل الملاحظات من SharedPreferences أو قاعدة بيانات
        notes.clear()
        notes.add(Note("1", "ملاحظة تجريبية", "#3B82F6"))
        notes.add(Note("2", "ملاحظة تانية", "#8B5CF6"))
        adapter.notifyDataSetChanged()
    }
}

data class Note(val id: String, val title: String, val color: String)
