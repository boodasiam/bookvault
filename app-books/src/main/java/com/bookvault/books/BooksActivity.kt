package com.bookvault.books

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import okhttp3.*
import org.json.JSONObject
import java.io.IOException

class BooksActivity : AppCompatActivity() {
    private val client = OkHttpClient()
    private val API = "https://bookvault-api.forsiam50.workers.dev"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_books)

        val recycler = findViewById<RecyclerView>(R.id.booksRecycler)
        recycler.layoutManager = GridLayoutManager(this, 2)

        fetchBooks(recycler)
    }

    private fun fetchBooks(recycler: RecyclerView) {
        val request = Request.Builder().url("$API/books").build()
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@BooksActivity, "فشل الاتصال", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string() ?: return
                runOnUiThread {
                    try {
                        val arr = JSONObject(body).getJSONArray("books")
                        val list = ArrayList<Book>()
                        for (i in 0 until arr.length()) {
                            val obj = arr.getJSONObject(i)
                            list.add(Book(
                                obj.getString("title"),
                                obj.getString("url"),
                                obj.getString("color")
                            ))
                        }
                        recycler.adapter = BooksAdapter(this@BooksActivity, list) { book ->
                            val intent = Intent(this@BooksActivity, BookReaderActivity::class.java)
                            intent.putExtra("url", book.file)
                            intent.putExtra("title", book.title)
                            startActivity(intent)
                        }
                    } catch (e: Exception) {
                        Toast.makeText(this@BooksActivity, "خطأ: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        })
    }
}

data class Book(val title: String, val file: String, val color: String)
