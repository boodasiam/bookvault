package com.bookvault.notes

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class NotesAdapter(
    private val context: Context,
    private val notes: List<Note>,
    private val onClick: (Note) -> Unit
) : RecyclerView.Adapter<NotesAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.noteTitle)
        val card: View = view.findViewById(R.id.noteCard)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(context).inflate(R.layout.item_note, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val note = notes[position]
        holder.title.text = note.title

        val color = try { Color.parseColor(note.color) } catch (e: Exception) { Color.BLUE }
        holder.card.background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(color, Color.parseColor("#141B2D"))
        ).apply {
            cornerRadius = 24f
        }

        holder.itemView.setOnClickListener { onClick(note) }
    }

    override fun getItemCount() = notes.size
}
