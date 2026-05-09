package com.jirashi.app.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.jirashi.app.model.DepositRequest
import com.jirashi.app.R
import java.text.SimpleDateFormat
import java.util.*

class DepositRequestAdapter(
    private val onApproveClick: (DepositRequest) -> Unit,
    private val onRejectClick: (DepositRequest) -> Unit
) : RecyclerView.Adapter<DepositRequestAdapter.ViewHolder>() {

    private val items = mutableListOf<DepositRequest>()

    fun submitList(newList: List<DepositRequest>) {
        items.clear()
        items.addAll(newList)
        notifyDataSetChanged()
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val userIdText: TextView = view.findViewById(R.id.userIdText)
        private val amountText: TextView = view.findViewById(R.id.amountText)
        private val dateText: TextView = view.findViewById(R.id.dateText)
        private val approveButton: Button = view.findViewById(R.id.btnApproveCoin)
        private val rejectButton: Button = view.findViewById(R.id.btnRejectCoin)

        fun bind(item: DepositRequest) {
            userIdText.text = "👤 ${item.userId}"
            amountText.text = "💰 ${item.amount}원 ➔ ${item.amount} 코인"
            dateText.text = "🕒 ${formatDate(item.timestamp)}"

            approveButton.setOnClickListener { onApproveClick(item) }
            rejectButton.setOnClickListener { onRejectClick(item) }
        }

        private fun formatDate(timestamp: Long): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            return sdf.format(Date(timestamp))
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_deposit_request_card, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }
}
