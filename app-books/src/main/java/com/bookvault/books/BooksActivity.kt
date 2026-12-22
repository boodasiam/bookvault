package com.bookvault.books

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class BooksActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_books)

        val books = listOf(
            Book("كليلة ودمنة", "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf", "#3B82F6"),
            Book("ألف ليلة وليلة", "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf", "#8B5CF6"),
            Book("رحلات ابن بطوطة", "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf", "#EC4899"),
            Book("مقدمة ابن خلدون", "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf", "#F59E0B"),
            Book("جزيرة الكنز", "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf", "#10B981"),
            Book("البخلاء", "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf", "#06B6D4"),
            Book("حي بن يقظان", "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf", "#EF4444"),
            Book("رسالة الغفران", "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf", "#6366F1"),
            Book("الأيام", "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf", "#14B8A6"),
            Book("زقاق المدق", "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf", "#F43F5E"),
            Book("موسم الهجرة إلى الشمال", "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf", "#A855F7"),
            Book("الفيل الأزرق", "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf", "#0EA5E9"),
            Book("يوتوبيا", "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf", "#22C55E"),
            Book("عزازيل", "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf", "#FB923C"),
            Book("ذاكرة الجسد", "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf", "#E879F9")
        )

        val recycler = findViewById<RecyclerView>(R.id.booksRecycler)
        recycler.layoutManager = GridLayoutManager(this, 2)
        recycler.adapter = BooksAdapter(this, books) { book ->
            val intent = Intent(this, BookReaderActivity::class.java)
            intent.putExtra("url", book.file)
            intent.putExtra("title", book.title)
            startActivity(intent)
        }
    }
}

data class Book(val title: String, val file: String, val color: String)
