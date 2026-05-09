package com.jirashi.app.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.jirashi.app.databinding.ItemCoinLogBinding
import com.jirashi.app.model.CoinLog
import java.text.SimpleDateFormat
import java.util.*

class CoinLogAdapter(private val logList: List<CoinLog>) :
    RecyclerView.Adapter<CoinLogAdapter.LogViewHolder>() {

    inner class LogViewHolder(val binding: ItemCoinLogBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LogViewHolder {
        val binding = ItemCoinLogBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LogViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LogViewHolder, position: Int) {
        val item = logList[position]
        holder.binding.apply {
            textFromAdmin.text = "👤 관리자: ${item.fromAdmin}"
            textToUser.text = "👥 유저: ${item.toUser}"
            textAmount.text = "💰 ${item.amount} 코인"
            textTimestamp.text = "🕒 ${formatTime(item.timestamp)}"
        }
    }

    override fun getItemCount(): Int = logList.size

    private fun formatTime(timestamp: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}
