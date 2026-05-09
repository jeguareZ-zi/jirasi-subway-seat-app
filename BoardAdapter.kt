package com.jirashi.app

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.jirashi.app.databinding.ItemPostBinding
import com.jirashi.app.model.BoardItem
import java.text.SimpleDateFormat
import java.util.*

class BoardAdapter(
    private val onItemClick: (BoardItem) -> Unit
) : RecyclerView.Adapter<BoardAdapter.BoardViewHolder>() {

    private val items = mutableListOf<BoardItem>()

    fun updateFromFirestore(newList: List<BoardItem>) {
        items.clear()
        items.addAll(newList)
        notifyDataSetChanged()
    }

    inner class BoardViewHolder(private val binding: ItemPostBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: BoardItem) = with(binding) {
            postTitle.text = item.title
            postContent.text = item.content
            commentCountText.text = "💬 댓글 ${item.commentCount}개"
            tvPostLikeCount.text = "좋아요 ${item.likeCount}개"
            tvMeta.text = "${item.nickname} · ${item.timestamp.toDateString()}"

            root.setOnClickListener { onItemClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BoardViewHolder {
        val binding = ItemPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BoardViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BoardViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}

private fun Long.toDateString(): String {
    return try {
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(this))
    } catch (e: Exception) {
        "-"
    }
}
