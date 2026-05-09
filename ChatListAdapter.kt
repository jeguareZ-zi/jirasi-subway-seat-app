// ChatListAdapter.kt
package com.jirashi.app.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.jirashi.app.model.ChatRoom
import com.google.firebase.firestore.FirebaseFirestore
import com.jirashi.app.databinding.ItemChatRoomBinding

/**
 * 채팅방 목록을 표시하는 RecyclerView 어댑터
 *
 * - Firestore → `chatRooms` 컬렉션을 읽어와 최근순(timestamp 정렬)으로 표시
 * - 항목 클릭 시 콜백으로 선택된 `ChatRoom`을 전달
 */
class ChatListAdapter(
    private val onChatRoomClick: (ChatRoom) -> Unit
) : RecyclerView.Adapter<ChatListAdapter.ChatRoomViewHolder>() {

    private val firestore = FirebaseFirestore.getInstance()
    private var chatRooms: List<ChatRoom> = emptyList()

    /** Firestore에서 채팅방 목록 불러오기 */
    fun fetchChatRooms() {
        firestore.collection("chatRooms")
            .orderBy("timestamp")          // 필요하면 .limit() 등 추가
            .get()
            .addOnSuccessListener { docs ->
                val rooms = docs.mapNotNull { doc ->
                    doc.toObject(ChatRoom::class.java)?.copy(id = doc.id)
                }
                submitList(rooms)
            }
            .addOnFailureListener { it.printStackTrace() }
    }

    /** 외부에서 새 리스트 적용 */
    fun submitList(newList: List<ChatRoom>) {
        chatRooms = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatRoomViewHolder {
        val binding = ItemChatRoomBinding
            .inflate(LayoutInflater.from(parent.context), parent, false)
        return ChatRoomViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ChatRoomViewHolder, position: Int) {
        holder.bind(chatRooms[position])
    }

    override fun getItemCount(): Int = chatRooms.size

    /** ViewHolder */
    inner class ChatRoomViewHolder(
        private val binding: ItemChatRoomBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(chatRoom: ChatRoom) = with(binding) {
            chatRoomName.text = chatRoom.name
            lastMessage.text  = chatRoom.lastMessage

            root.setOnClickListener { onChatRoomClick(chatRoom) }
        }
    }
}
