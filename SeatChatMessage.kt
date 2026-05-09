package com.jirashi.app.model

// 🚇 좌석 거래 채팅 메시지 모델
data class SeatChatMessage(
    val message: String,            // 메시지 내용
    val senderId: String,            // 보낸 사람 ID
    val timestamp: Long = System.currentTimeMillis() // 메시지 보낸 시간 (기본값: 현재시간)
)
