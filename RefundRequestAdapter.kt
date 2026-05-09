package com.jirashi.app.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.jirashi.app.R
import com.jirashi.app.model.RefundRequest
import java.text.SimpleDateFormat
import java.util.*

class RefundRequestAdapter(
    private val onApproveClick: (RefundRequest) -> Unit,
    private val onRejectClick: (RefundRequest) -> Unit
) : RecyclerView.Adapter<RefundRequestAdapter.ViewHolder>() {

    private val items = mutableListOf<RefundRequest>()

    fun submitList(newList: List<RefundRequest>) {
        items.clear()
        items.addAll(newList)
        notifyDataSetChanged()
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val nicknameText: TextView = view.findViewById(R.id.tvNickname)
        private val reasonText: TextView = view.findViewById(R.id.tvReason)
        private val accountText: TextView = view.findViewById(R.id.tvAccount)
        private val coinText: TextView = view.findViewById(R.id.tvCoin)
        private val approveButton: Button = view.findViewById(R.id.btnApproveRefund)
        private val rejectButton: Button = view.findViewById(R.id.btnRejectRefund)

        fun bind(item: RefundRequest) {
            nicknameText.text = item.nickname
            reasonText.text = "사유: ${item.reason}"
            accountText.text = "계좌: ${item.accountInfo}"
            coinText.text = "환불 코인: ${item.coin}개 (₩${item.amount})"

            approveButton.setOnClickListener { onApproveClick(item) }
            rejectButton.setOnClickListener { onRejectClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_refund_request, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }
}
