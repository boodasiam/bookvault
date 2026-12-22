package com.bookvault.notes

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class AddNoteActivity : AppCompatActivity() {
    private var noteId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_note)

        val titleInput = findViewById<EditText>(R.id.titleInput)
        val contentInput = findViewById<EditText>(R.id.contentInput)
        val saveBtn = findViewById<Button>(R.id.saveBtn)
        val copyBtn = findViewById<Button>(R.id.copyBtn)

        noteId = intent.getStringExtra("note_id")

        // لو تعديل، حمّل الملاحظة
        if (noteId != null) {
            val prefs = getSharedPreferences("notes", MODE_PRIVATE)
            val arr = JSONArray(prefs.getString("notes_list", "[]"))
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                if (obj.getString("id") == noteId) {
                    titleInput.setText(obj.getString("title"))
                    contentInput.setText(obj.optString("content", ""))
                    break
                }
            }
        }

        // زرار النسخ
        copyBtn.setOnClickListener {
            val text = contentInput.text.toString()
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("note", text))
            Toast.makeText(this, "تم النسخ ✅", Toast.LENGTH_SHORT).show()
        }

        // زرار الحفظ
        saveBtn.setOnClickListener {
            val title = titleInput.text.toString().trim()
            val content = contentInput.text.toString().trim()

            if (title.isEmpty()) {
                Toast.makeText(this, "اكتب عنوان الملاحظة", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val prefs = getSharedPreferences("notes", MODE_PRIVATE)
            val arr = JSONArray(prefs.getString("notes_list", "[]"))

            if (noteId != null) {
                // تعديل
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    if (obj.getString("id") == noteId) {
                        obj.put("title", title)
                        obj.put("content", content)
                        break
                    }
                }
            } else {
                // إضافة جديدة
                val obj = JSONObject()
                obj.put("id", UUID.randomUUID().toString())
                obj.put("title", title)
                obj.put("content", content)
                obj.put("color", "#3B82F6")
                arr.put(obj)
            }

            prefs.edit().putString("notes_list", arr.toString()).apply()
            Toast.makeText(this, "تم الحفظ", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
