package com.bookvault.books

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class BooksAdapter(
    private val context: Context,
    private val books: List<Book>,
    private val onClick: (Book) -> Unit
) : RecyclerView.Adapter<BooksAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.bookTitle)
        val cover: ImageView = view.findViewById(R.id.bookCoverImage)
        val card: View = view.findViewById(R.id.cardContainer)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(context).inflate(R.layout.item_book, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val book = books[position]
        holder.title.text = book.title

        val color = try { Color.parseColor(book.color) } catch (e: Exception) { Color.BLUE }

        // خلفية الكارت زجاجية
        holder.card.background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(color, Color.parseColor("#141B2D"))
        ).apply {
            cornerRadius = 28f
            setStroke(2, Color.parseColor("#33FFFFFF"))
        }

        // صورة غلاف حقيقية من OpenLibrary
        val coverUrl = "https://covers.openlibrary.org/b/title/${android.net.Uri.encode(book.title)}-L.jpg"
        Glide.with(context)
            .load(coverUrl)
            .placeholder(R.drawable.ic_book)
            .error(R.drawable.ic_book)
            .into(holder.cover)

        holder.itemView.setOnClickListener { onClick(book) }
    }

    override fun getItemCount() = books.size
}
