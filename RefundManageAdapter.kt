package com.jirashi.app.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.jirashi.app.model.RefundRequest
import com.jirashi.app.databinding.ItemRefundRequestBinding

class RefundManageAdapter(
    private val refundList: List<RefundRequest>,
    private val onApproveClick: (RefundRequest) -> Unit,
    private val onRejectClick: (RefundRequest) -> Unit
) : RecyclerView.Adapter<RefundManageAdapter.RefundViewHolder>() {

    inner class RefundViewHolder(val binding: ItemRefundRequestBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(refund: RefundRequest) {
            binding.tvNickname.text = refund.nickname
            binding.tvReason.text = refund.reason
            binding.tvAccount.text = refund.accountInfo
            binding.tvCoin.text = "환불 코인: ${refund.coin}개 (₩${refund.coin})"

            binding.btnApproveRefund.setOnClickListener {
                onApproveClick(refund)
            }

            binding.btnRejectRefund.setOnClickListener {
                onRejectClick(refund)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RefundViewHolder {
        val binding = ItemRefundRequestBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RefundViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RefundViewHolder, position: Int) {
        holder.bind(refundList[position])
    }

    override fun getItemCount(): Int = refundList.size
}
