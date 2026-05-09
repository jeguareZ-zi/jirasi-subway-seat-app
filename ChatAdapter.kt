package com.jirashi.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class ChatAdapter(
    private val messages: List<ChatMessage> // 🔥 메시지 리스트
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val VIEW_TYPE_USER = 1
        private const val VIEW_TYPE_COUNSELOR = 2
    }

    // ⏰ SimpleDateFormat 캐싱
    private val timeFormatter = ThreadLocal.withInitial {
        SimpleDateFormat("HH:mm", Locale.getDefault())
    }

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].sender == Sender.USER) VIEW_TYPE_USER else VIEW_TYPE_COUNSELOR
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            VIEW_TYPE_USER -> UserViewHolder(inflater.inflate(R.layout.item_chat_user, parent, false))
            VIEW_TYPE_COUNSELOR -> CounselorViewHolder(inflater.inflate(R.layout.item_chat_counselor, parent, false))
            else -> throw IllegalArgumentException("Invalid view type")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = messages[position]
        val formattedTime = timeFormatter.get().format(Date(message.timestamp))

        when (holder) {
            is UserViewHolder -> holder.bind(message.message, formattedTime)
            is CounselorViewHolder -> holder.bind(message.message, formattedTime)
        }
    }

    override fun getItemCount(): Int = messages.size

    // 👤 유저 메시지 ViewHolder
    inner class UserViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val messageText: TextView = view.findViewById(R.id.userMessage)
        private val timeText: TextView = view.findViewById(R.id.userMessageTime)

        fun bind(message: String, time: String) {
            messageText.text = message
            timeText.text = time
        }
    }

    // 🎯 상담사 메시지 ViewHolder
    inner class CounselorViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val messageText: TextView = view.findViewById(R.id.counselorMessage)
        private val timeText: TextView = view.findViewById(R.id.counselorMessageTime)

        fun bind(message: String, time: String) {
            messageText.text = message
            timeText.text = time
        }
    }
}
