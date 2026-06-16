package com.elevatenote.app.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.elevatenote.app.R
import com.elevatenote.app.data.entity.Note
import com.elevatenote.app.util.NoteColors
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import java.text.SimpleDateFormat
import java.util.*

class NoteAdapter(
    private val onNoteClick: (Note) -> Unit,
    private val onNoteLongClick: (Note) -> Unit,
    private val onPinClick: (Note) -> Unit,
    private val onFavoriteClick: (Note) -> Unit
) : ListAdapter<Note, NoteAdapter.NoteViewHolder>(NoteDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = getItem(position)
        holder.bind(note)
    }

    inner class NoteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val noteCard: MaterialCardView = itemView.findViewById(R.id.noteCard)
        private val noteTitle: TextView = itemView.findViewById(R.id.noteTitle)
        private val noteContent: TextView = itemView.findViewById(R.id.noteContent)
        private val noteDate: TextView = itemView.findViewById(R.id.noteDate)
        private val noteCategory: TextView = itemView.findViewById(R.id.noteCategory)
        private val pinIndicator: ImageView = itemView.findViewById(R.id.pinIndicator)
        private val favoriteIndicator: ImageView = itemView.findViewById(R.id.favoriteIndicator)
        private val tagChipGroup: ChipGroup = itemView.findViewById(R.id.tagChipGroup)

        fun bind(note: Note) {
            noteTitle.text = note.title.ifEmpty { "Untitled" }
            noteContent.text = note.plainText.ifEmpty { note.content }

            val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            noteDate.text = sdf.format(Date(note.updatedAt))

            pinIndicator.visibility = if (note.isPinned) View.VISIBLE else View.GONE
            favoriteIndicator.visibility = if (note.isFavorite) View.VISIBLE else View.GONE

            if (note.color != NoteColors.COLOR_NONE) {
                val bgColor = NoteColors.getColorResource(note.color)
                noteCard.setCardBackgroundColor(bgColor)
            } else {
                noteCard.setCardBackgroundColor(
                    itemView.context.getColor(R.color.card_background)
                )
            }

            if (note.tags.isNotEmpty()) {
                tagChipGroup.visibility = View.VISIBLE
                tagChipGroup.removeAllViews()
                val tags = note.tags.split(",").filter { it.isNotBlank() }
                tags.take(3).forEach { tagName ->
                    val chip = Chip(itemView.context).apply {
                        text = tagName.trim()
                        isClickable = false
                        textSize = 10f
                        setChipBackgroundColorResource(R.color.primary)
                        setTextColor(itemView.context.getColor(R.color.on_primary))
                    }
                    tagChipGroup.addView(chip)
                }
                if (tags.size > 3) {
                    val chip = Chip(itemView.context).apply {
                        text = "+${tags.size - 3}"
                        isClickable = false
                        textSize = 10f
                    }
                    tagChipGroup.addView(chip)
                }
            } else {
                tagChipGroup.visibility = View.GONE
            }

            noteCard.setOnClickListener { onNoteClick(note) }
            noteCard.setOnLongClickListener {
                onNoteLongClick(note)
                true
            }
            pinIndicator.setOnClickListener { onPinClick(note) }
            favoriteIndicator.setOnClickListener { onFavoriteClick(note) }
        }
    }

    class NoteDiffCallback : DiffUtil.ItemCallback<Note>() {
        override fun areItemsTheSame(oldItem: Note, newItem: Note): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Note, newItem: Note): Boolean {
            return oldItem == newItem
        }
    }
}
