package com.jirashi.app.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.jirashi.app.model.RefundRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.jirashi.app.R

class RefundListAdapter(
    private val onApproveClick: (RefundRequest) -> Unit
) : RecyclerView.Adapter<RefundListAdapter.RefundViewHolder>() {

    private var refundList: List<RefundRequest> = emptyList()
    private val firestore = FirebaseFirestore.getInstance()

    fun submitList(list: List<RefundRequest>) {
        refundList = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RefundViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_refund_request, parent, false)
        return RefundViewHolder(view)
    }

    override fun onBindViewHolder(holder: RefundViewHolder, position: Int) {
        holder.bind(refundList[position])
    }

    override fun getItemCount(): Int = refundList.size

    inner class RefundViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nickname: TextView = itemView.findViewById(R.id.tvNickname)
        private val reason: TextView = itemView.findViewById(R.id.tvReason)
        private val account: TextView = itemView.findViewById(R.id.tvAccount)
        private val coin: TextView = itemView.findViewById(R.id.tvCoin)
        private val approveBtn: Button = itemView.findViewById(R.id.btnApproveRefund)

        fun bind(item: RefundRequest) {
            nickname.text = "👤 ${item.nickname}"
            reason.text = "사유: ${item.reason}"
            account.text = "계좌: ${item.accountInfo}"
            coin.text = "환불 코인: ${item.coin}개 (₩${item.coin})"

            approveBtn.setOnClickListener {
                // 1. 환불 요청 상태 업데이트
                firestore.collection("refundRequests")
                    .document(item.id)
                    .update("status", "completed")
                    .addOnSuccessListener {
                        // 2. 유저 코인 차감 처리
                        val userDoc = firestore.collection("users").document(item.userId)
                        firestore.runTransaction { transaction ->
                            val snapshot = transaction.get(userDoc)
                            val currentCoin = snapshot.getLong("coin") ?: 0L
                            val updatedCoin = (currentCoin - item.coin).coerceAtLeast(0)
                            transaction.update(userDoc, "coin", updatedCoin)
                        }.addOnSuccessListener {
                            Toast.makeText(itemView.context, "${item.nickname}님의 환불을 승인하고 코인을 차감했습니다!", Toast.LENGTH_SHORT).show()
                            onApproveClick(item)
                        }.addOnFailureListener {
                            Toast.makeText(itemView.context, "코인 차감 실패: ${it.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                    .addOnFailureListener {
                        Toast.makeText(itemView.context, "승인 실패: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }
}
