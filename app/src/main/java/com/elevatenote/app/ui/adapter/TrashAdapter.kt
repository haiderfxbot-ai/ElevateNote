package com.elevatenote.app.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.elevatenote.app.R
import com.elevatenote.app.data.entity.Note
import java.text.SimpleDateFormat
import java.util.*

class TrashAdapter(
    private val onRestoreClick: (Note) -> Unit,
    private val onDeleteClick: (Note) -> Unit
) : ListAdapter<Note, TrashAdapter.TrashViewHolder>(TrashDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrashViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_trash_note, parent, false)
        return TrashViewHolder(view)
    }

    override fun onBindViewHolder(holder: TrashViewHolder, position: Int) {
        val note = getItem(position)
        holder.bind(note)
    }

    inner class TrashViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val noteTitle: TextView = itemView.findViewById(R.id.noteTitle)
        private val notePreview: TextView = itemView.findViewById(R.id.notePreview)
        private val deleteDate: TextView = itemView.findViewById(R.id.deleteDate)
        private val btnRestore: ImageButton = itemView.findViewById(R.id.btnRestore)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)

        fun bind(note: Note) {
            noteTitle.text = note.title.ifEmpty { "Untitled" }
            notePreview.text = note.plainText.ifEmpty { note.content }

            note.deletedAt?.let { deletedAt ->
                val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
                deleteDate.text = "Deleted: ${sdf.format(Date(deletedAt))}"
            }

            btnRestore.setOnClickListener { onRestoreClick(note) }
            btnDelete.setOnClickListener { onDeleteClick(note) }
        }
    }

    class TrashDiffCallback : DiffUtil.ItemCallback<Note>() {
        override fun areItemsTheSame(oldItem: Note, newItem: Note): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Note, newItem: Note): Boolean {
            return oldItem == newItem
        }
    }
}
