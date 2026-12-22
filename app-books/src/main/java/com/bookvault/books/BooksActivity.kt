package com.bookvault.books

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class BooksActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_books)

        val books = listOf(
            Book("كليلة ودمنة", "books/kalila.pdf"),
            Book("ألف ليلة وليلة", "books/alf_laila.pdf"),
            Book("رحلات ابن بطوطة", "books/ibn_battuta.pdf"),
            Book("مقدمة ابن خلدون", "books/ibn_khaldun.pdf"),
            Book("جزيرة الكنز", "books/treasure_island.pdf")
        )

        val recycler = findViewById<RecyclerView>(R.id.booksRecycler)
        recycler.layoutManager = GridLayoutManager(this, 2)
        recycler.adapter = BooksAdapter(this, books) { book ->
            // TODO: فتح الكتاب
        }
    }
}

data class Book(val title: String, val file: String)
