package com.jirashi.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.jirashi.app.model.ChatRoom
import com.jirashi.app.model.DealStatus
import com.jirashi.app.model.SeatChatMessage
import com.jirashi.app.SeatItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SeatChatViewModel : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()
    private val currentUserId = FirebaseAuth.getInstance().currentUser?.uid

    // ✅ 채팅 메시지 관리
    private val _chatMessagesMap = mutableMapOf<String, MutableLiveData<List<SeatChatMessage>>>()
    fun getChatMessages(roomId: String): LiveData<List<SeatChatMessage>> {
        return _chatMessagesMap.getOrPut(roomId) { MutableLiveData(emptyList()) }
    }

    // ✅ 거래 상태 관리
    private val _dealStatusMap = mutableMapOf<String, MutableLiveData<DealStatus>>()
    fun getDealStatus(roomId: String): LiveData<DealStatus> {
        return _dealStatusMap.getOrPut(roomId) { MutableLiveData(DealStatus.PENDING) }
    }

    // ✅ 채팅방 목록
    private val _chatRooms = MutableLiveData<List<ChatRoom>>(emptyList())
    val chatRooms: LiveData<List<ChatRoom>> get() = _chatRooms

    // ✅ Firestore에서 채팅방 불러오기
    fun loadChatRooms() {
        currentUserId ?: return
        firestore.collection("seatChatRooms")
            .whereArrayContains("participants", currentUserId)
            .get()
            .addOnSuccessListener { result ->
                val rooms = result.map { doc ->
                    doc.toObject(ChatRoom::class.java).copy(id = doc.id)
                }
                _chatRooms.value = rooms
            }
            .addOnFailureListener {
                _chatRooms.value = emptyList()
            }
    }

    // ✅ 채팅 전송 (임시 ViewModel용)
    fun sendMessage(roomId: String, senderId: String, message: String) {
        val list = _chatMessagesMap.getOrPut(roomId) { MutableLiveData(emptyList()) }
        val updatedList = list.value.orEmpty() + SeatChatMessage(message, senderId)
        list.value = updatedList
    }

    // ✅ 거래 상태 업데이트
    fun updateDealStatus(roomId: String, status: DealStatus) {
        _dealStatusMap.getOrPut(roomId) { MutableLiveData(DealStatus.PENDING) }.value = status

        // 상태 변경 시 마지막 메시지 반영
        _chatRooms.value = _chatRooms.value?.map { room ->
            if (room.id == roomId) {
                val lastMessage = when (status) {
                    DealStatus.REQUESTED -> "🛒 구매 요청 중"
                    DealStatus.RECEIVED -> "📦 판매자 전달 완료"
                    DealStatus.CONFIRM_WAIT -> "🔍 구매자 확인 대기 중"
                    DealStatus.CONFIRMED -> "✅ 거래 완료"
                    DealStatus.DISPUTED -> "❌ 이의 제기됨"
                    else -> room.lastMessage
                }
                room.copy(lastMessage = lastMessage)
            } else room
        }
    }

    // ✅ 거래 확정 처리
    fun confirmDeal(roomId: String, buyerId: String, seatItem: SeatItem) {
        sendMessage(roomId, "system", "✅ 거래가 확정되었습니다. 좌석이 예약되었습니다!")

        // SeatItem 업데이트
        seatItem.isSold = true
        seatItem.buyerId = buyerId
        seatItem.dealTimestamp = System.currentTimeMillis()
        updateDealStatus(roomId, DealStatus.CONFIRMED)

        // Firestore 업데이트
        firestore.collection("seats").document(seatItem.id)
            .update(
                mapOf(
                    "isSold" to true,
                    "buyerId" to buyerId,
                    "dealTimestamp" to seatItem.dealTimestamp
                )
            )

        firestore.collection("seatChatRooms").document(roomId)
            .update("dealStatus", DealStatus.CONFIRMED.name)
    }

    // ✅ 채팅방 추가 (필요 시)
    fun addChatRoom(chatRoom: ChatRoom) {
        val updated = _chatRooms.value.orEmpty().toMutableList()
        updated.add(chatRoom)
        _chatRooms.value = updated
    }
}
