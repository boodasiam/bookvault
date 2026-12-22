package com.bookvault.notes

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class AddNoteActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_note)

        val titleInput = findViewById<EditText>(R.id.titleInput)
        val contentInput = findViewById<EditText>(R.id.contentInput)
        val saveBtn = findViewById<Button>(R.id.saveBtn)

        saveBtn.setOnClickListener {
            val title = titleInput.text.toString().trim()
            val content = contentInput.text.toString().trim()

            if (title.isEmpty()) {
                Toast.makeText(this, "اكتب عنوان الملاحظة", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val prefs = getSharedPreferences("notes", MODE_PRIVATE)
            val current = prefs.getString("notes_list", "[]") ?: "[]"
            val arr = JSONArray(current)

            val obj = JSONObject()
            obj.put("id", UUID.randomUUID().toString())
            obj.put("title", title)
            obj.put("content", content)
            obj.put("color", "#3B82F6")
            arr.put(obj)

            prefs.edit().putString("notes_list", arr.toString()).apply()
            Toast.makeText(this, "تم الحفظ", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
