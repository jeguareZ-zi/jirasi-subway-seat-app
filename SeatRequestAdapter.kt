package com.jirashi.app.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.jirashi.app.R
import com.jirashi.app.model.SeatRequestItem
import java.text.SimpleDateFormat
import java.util.*

class SeatRequestAdapter(
    private var items: List<SeatRequestItem>,
    private val onHelpClick: (SeatRequestItem) -> Unit // 🟢 콜백 추가
) : RecyclerView.Adapter<SeatRequestAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nickname: TextView = view.findViewById(R.id.textNickname)
        val info: TextView = view.findViewById(R.id.textRequestInfo)
        val message: TextView = view.findViewById(R.id.textMessage)
        val helpButton: Button = view.findViewById(R.id.buttonHelp)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_seat_request, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.nickname.text = "👤 ${item.userNickname}"
        holder.info.text = "🚇 ${item.line}호선 ${item.carNumber}칸 / 🕓 ${
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(item.requestTime))
        }"
        holder.message.text = "💬 ${item.message}"

        // 🟢 도와주기 버튼 콜백
        holder.helpButton.setOnClickListener {
            onHelpClick(item)
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateList(newItems: List<SeatRequestItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}
