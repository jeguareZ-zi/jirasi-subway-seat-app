package com.jirashi.app.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.jirashi.app.R
import com.jirashi.app.model.SeatRequestChatMessage
import java.text.SimpleDateFormat
import java.util.*

class SeatRequestChatAdapter(
    private val currentUserId: String,
    private var messages: List<SeatRequestChatMessage>
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_MY_MESSAGE = 0
        private const val TYPE_OTHER_MESSAGE = 1
    }

    override fun getItemViewType(position: Int): Int {
        val senderId = messages[position].senderId
        return if (senderId == currentUserId) TYPE_MY_MESSAGE else TYPE_OTHER_MESSAGE
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_MY_MESSAGE) {
            val view = inflater.inflate(R.layout.item_seat_request_chat_user, parent, false)
            MyMessageViewHolder(view)
        } else {
            val view = inflater.inflate(R.layout.item_seat_request_chat_other, parent, false)
            OtherMessageViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val msg = messages[position]
        val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(msg.timestamp))
        when (holder) {
            is MyMessageViewHolder -> holder.bind(msg.message, time)
            is OtherMessageViewHolder -> holder.bind(msg.message, time)
        }
    }

    override fun getItemCount(): Int = messages.size

    fun updateList(newMessages: List<SeatRequestChatMessage>) {
        messages = newMessages
        notifyDataSetChanged()
    }

    class MyMessageViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val msg: TextView = view.findViewById(R.id.userMessage)
        private val time: TextView = view.findViewById(R.id.userMessageTime)
        fun bind(text: String, t: String) {
            msg.text = text
            time.text = t
        }
    }

    class OtherMessageViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val msg: TextView = view.findViewById(R.id.otherMessage)
        private val time: TextView = view.findViewById(R.id.otherMessageTime)
        fun bind(text: String, t: String) {
            msg.text = text
            time.text = t
        }
    }
}
