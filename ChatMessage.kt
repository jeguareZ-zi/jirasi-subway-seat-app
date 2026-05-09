package com.jirashi.app

import java.text.SimpleDateFormat
import java.util.*

/**
 * 채팅 발신자 타입
 */
enum class Sender {
    USER,        // 사용자
    COUNSELOR;   // 상담사

    fun toDisplayName(): String {
        return when (this) {
            USER -> "사용자"
            COUNSELOR -> "상담사"
        }
    }
}

/**
 * 채팅 메시지 데이터 클래스
 */
data class ChatMessage(
    val senderId: String = "", // ✅ 사용자 ID
    val sender: Sender = Sender.USER, // ✅ 발신자 타입
    val message: String = "", // ✅ 메시지 내용
    val timestamp: Long = System.currentTimeMillis() // ✅ 타임스탬프
) {
    fun getFormattedTimestamp(): String {
        return timeFormatter.format(Date(timestamp))
    }

    companion object {
        private val timeFormatter = SimpleDateFormat("HH:mm", Locale.getDefault())
    }
}
