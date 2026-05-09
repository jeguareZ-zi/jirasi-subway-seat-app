package com.jirashi.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class CounselorAdapter(
    private val counselorList: List<Counselor>,
    private val onClick: (Counselor) -> Unit
) : RecyclerView.Adapter<CounselorAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.counselorImage)
        val nameText: TextView = view.findViewById(R.id.counselorName)
        val specialtyText: TextView = view.findViewById(R.id.counselorSpecialty)
        val descriptionText: TextView = view.findViewById(R.id.counselorDescription)

        init {
            view.setOnClickListener {
                onClick(counselorList[adapterPosition])
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_counselor, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val counselor = counselorList[position]

        holder.nameText.text = counselor.name
        holder.specialtyText.text = counselor.specialty
        holder.descriptionText.text = counselor.description

        // 🖼️ Glide로 이미지 로딩
        Glide.with(holder.itemView.context)
            .load(counselor.imageUrl) // 상담사 이미지 URL
            .placeholder(R.drawable.ic_profile_placeholder) // 로딩 중 기본 이미지
            .into(holder.image)
    }

    override fun getItemCount(): Int = counselorList.size
}
