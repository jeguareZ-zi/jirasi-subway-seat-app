package com.jirashi.app.manager

import android.content.Context
import android.widget.Toast
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

object CoinApprovalManager {

    /** 🔴 충전 요청 거절 */
    fun rejectDepositRequest(context: Context, requestDocId: String) {
        val db = FirebaseFirestore.getInstance()
        db.collection("depositRequests").document(requestDocId)
            .update("status", "거절됨")
            .addOnSuccessListener {
                Toast.makeText(context, "입금 요청이 거절되었습니다.", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(context, "거절 실패: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    /** 🟢 충전 요청 승인 및 코인 지급 */
    fun approveDepositRequest(context: Context, userId: String, amount: Int, requestDocId: String) {
        val db = FirebaseFirestore.getInstance()

        db.collection("users").document(userId)
            .update("coin", FieldValue.increment((amount).toLong()))
            .addOnSuccessListener {
                db.collection("depositRequests").document(requestDocId)
                    .update("status", "승인됨")

                val log = hashMapOf(
                    "admin" to "system",
                    "amount" to amount,
                    "coin" to (amount),
                    "userId" to userId,
                    "timestamp" to System.currentTimeMillis()
                )
                db.collection("users").document(userId)
                    .collection("coin_logs")
                    .add(log)

                Toast.makeText(context, "코인이 지급되었습니다!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(context, "코인 지급 실패: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    /** 👑 수동 지급 (관리자가 닉네임으로 직접 지급) */
    fun manualGiveCoinToUser(context: Context, userId: String, amount: Int) {
        val db = FirebaseFirestore.getInstance()
        db.collection("users").document(userId)
            .update("coin", FieldValue.increment((amount).toLong()))
            .addOnSuccessListener {
                val log = hashMapOf(
                    "admin" to "manual",
                    "amount" to amount,
                    "coin" to (amount),
                    "userId" to userId,
                    "timestamp" to System.currentTimeMillis()
                )
                db.collection("users").document(userId)
                    .collection("coin_logs")
                    .add(log)

                Toast.makeText(context, "✅ $userId 님에게 코인 지급 완료", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(context, "🚨 지급 실패: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
