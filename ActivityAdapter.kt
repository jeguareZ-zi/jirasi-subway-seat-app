package com.jirashi.app

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.jirashi.app.databinding.ItemActivityBinding

class ActivityAdapter(private val items: MutableList<ActivityItem>) :
    RecyclerView.Adapter<ActivityAdapter.ActivityViewHolder>() {

    private val firestore = FirebaseFirestore.getInstance()

    inner class ActivityViewHolder(private val binding: ItemActivityBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ActivityItem) {
            binding.activityTitle.text = item.title
            binding.activityDescription.text = item.description
            binding.activityDate.text = item.date
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ActivityViewHolder {
        val binding = ItemActivityBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ActivityViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ActivityViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    // 🔥 Firestore에서 활동 내역 가져오는 함수
    fun fetchActivities() {
        firestore.collection("activities")
            .get()
            .addOnSuccessListener { documents ->
                val activityList = documents.mapNotNull { document ->
                    document.toObject(ActivityItem::class.java)
                }
                items.clear()
                items.addAll(activityList)
                notifyDataSetChanged()
            }
            .addOnFailureListener { exception ->
                // 실패 처리 필요하면 여기 추가!
            }
    }
}
