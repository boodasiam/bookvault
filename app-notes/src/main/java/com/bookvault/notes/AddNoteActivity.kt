package com.bookvault.notes

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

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

            // TODO: حفظ الملاحظة
            Toast.makeText(this, "تم حفظ الملاحظة ✅", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
