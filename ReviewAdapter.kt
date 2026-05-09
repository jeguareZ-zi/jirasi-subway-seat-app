package com.jirashi.app.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.jirashi.app.model.ReviewItem
import com.jirashi.app.databinding.ItemReviewBinding
import java.text.SimpleDateFormat
import java.util.*

// 🚇 리뷰 리스트를 표시하는 어댑터
class ReviewAdapter(
    private var reviewList: List<ReviewItem> = emptyList()
) : RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder>() {

    inner class ReviewViewHolder(private val binding: ItemReviewBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ReviewItem) {
            binding.reviewAuthor.text = item.authorId
            binding.reviewContent.text = item.content
            binding.reviewDate.text = formatDate(item.timestamp)
            binding.reviewRating.rating = item.rating
        }

        private fun formatDate(timestamp: Long): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            return sdf.format(Date(timestamp))
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReviewViewHolder {
        val binding = ItemReviewBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ReviewViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ReviewViewHolder, position: Int) {
        holder.bind(reviewList[position])
    }

    override fun getItemCount(): Int = reviewList.size

    // ✅ 새 데이터로 갱신하는 메서드
    fun submitList(newList: List<ReviewItem>) {
        reviewList = newList
        notifyDataSetChanged()
    }
}
