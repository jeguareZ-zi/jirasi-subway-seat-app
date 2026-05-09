package com.jirashi.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.jirashi.app.model.Comment
import java.text.SimpleDateFormat
import java.util.*

class CommentAdapter(
    private val comments: MutableList<Comment>,
    private val currentUserId: String,
    private val postId: String,
    private val onEdit: (Comment) -> Unit,
    private val onDelete: (Comment) -> Unit
) : RecyclerView.Adapter<CommentAdapter.CommentViewHolder>() {

    private var isAdmin: Boolean = false

    /** 외부에서 관리자 여부 전달 가능 */
    fun setAdmin(admin: Boolean) {
        this.isAdmin = admin
    }

    inner class CommentViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val commentText: TextView = view.findViewById(R.id.commentText)
        val commentMeta: TextView = view.findViewById(R.id.commentMeta)
        val editButton: ImageButton = view.findViewById(R.id.editButton)
        val deleteButton: ImageButton = view.findViewById(R.id.deleteButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_comment, parent, false)
        return CommentViewHolder(view)
    }

    override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
        val comment = comments[position]
        val formattedDate = comment.timestamp.toDateString()

        holder.commentText.text = comment.content
        holder.commentMeta.text = "${comment.nickname} · $formattedDate"

        val canModify = (currentUserId == comment.authorId || isAdmin)
        holder.editButton.visibility = if (canModify) View.VISIBLE else View.GONE
        holder.deleteButton.visibility = if (canModify) View.VISIBLE else View.GONE

        holder.editButton.setOnClickListener { onEdit(comment) }
        holder.deleteButton.setOnClickListener { onDelete(comment) }
    }

    override fun getItemCount(): Int = comments.size

    private fun Long.toDateString(): String {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            sdf.format(Date(this))
        } catch (e: Exception) {
            "-"
        }
    }
}
