package com.jirashi.app.util

import android.content.Context
import android.widget.Toast
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

object CoinManager {

    private const val PREF_NAME = "user_coin_prefs"
    private const val KEY_COIN = "user_coin"
    private const val KEY_DATE = "last_coin_date"
    private const val KEY_DAILY_COUNT = "daily_coin_count"
    private const val DAILY_LIMIT = 3

    // ✅ 현재 보유 코인 조회
    fun getCoin(context: Context): Int {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_COIN, 0)
    }

    // ✅ 코인 사용
    fun useCoin(context: Context, amount: Int): Boolean {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val current = prefs.getInt(KEY_COIN, 0)
        return if (current >= amount) {
            prefs.edit().putInt(KEY_COIN, current - amount).apply()
            true
        } else false
    }

    // ✅ 하루 3회까지만 코인 지급
    fun tryAddCoin(context: Context, amount: Int) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val today = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())

        val lastDate = prefs.getString(KEY_DATE, "")
        val currentCount = if (today == lastDate) prefs.getInt(KEY_DAILY_COUNT, 0) else 0

        if (currentCount < DAILY_LIMIT) {
            val currentCoin = prefs.getInt(KEY_COIN, 0)
            prefs.edit().apply {
                putInt(KEY_COIN, currentCoin + amount)
                putString(KEY_DATE, today)
                putInt(KEY_DAILY_COUNT, currentCount + 1)
            }.apply()
        }
    }

    // ✅ 관리자 전용 코인 지급 함수
    fun giveCoinByAdmin(
        context: Context,
        adminUid: String,
        targetUserId: String,
        amount: Int,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        val db = FirebaseFirestore.getInstance()

        // 1. 사용자 코인 증가
        db.collection("users").document(targetUserId)
            .update("coin", FieldValue.increment(amount.toLong()))
            .addOnSuccessListener {
                // 2. coin_logs 컬렉션에 자동 로그 저장
                val log = hashMapOf(
                    "adminId" to adminUid,
                    "targetUserId" to targetUserId,
                    "amount" to amount,
                    "timestamp" to System.currentTimeMillis()
                )

                db.collection("coin_logs")
                    .add(log)
                    .addOnSuccessListener {
                        Toast.makeText(context, "✅ ${targetUserId}님에게 ${amount}코인 지급 완료!", Toast.LENGTH_SHORT).show()
                        onSuccess()
                    }
                    .addOnFailureListener {
                        Toast.makeText(context, "코인 지급됐지만 로그 저장 실패: ${it.message}", Toast.LENGTH_SHORT).show()
                        onFailure("코인 지급됐지만 로그 저장 실패: ${it.message}")
                    }
            }
            .addOnFailureListener {
                Toast.makeText(context, "🚨 코인 지급 실패: ${it.message}", Toast.LENGTH_SHORT).show()
                onFailure("코인 지급 실패: ${it.message}")
            }
    }
}
