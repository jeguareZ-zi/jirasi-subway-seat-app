package com.jirashi.app.model

// 🚇 채팅방 데이터 모델
data class ChatRoom(
    val id: String = "",           // 채팅방 ID (Firestore 문서 ID와 매칭)
    val name: String = "",          // 채팅방 이름 (좌석 정보 등)
    val lastMessage: String = "",   // 마지막 메시지 (미리보기용)
    val ownerId: String = "",       // 채팅방 생성자 (좌석 주인 ID)
    val stationCount: Int = 0       // 정거장 수 (좌석 이동 거리)
)
