package com.jirashi.app.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.jirashi.app.model.SeatChatMessage
import com.jirashi.app.R

class SeatChatAdapter(
    private val currentUserId: String,
    private var messages: MutableList<SeatChatMessage> = mutableListOf()
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val VIEW_TYPE_MY_MESSAGE = 1
        private const val VIEW_TYPE_OTHER_MESSAGE = 2
    }

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].senderId == currentUserId) VIEW_TYPE_MY_MESSAGE else VIEW_TYPE_OTHER_MESSAGE
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == VIEW_TYPE_MY_MESSAGE) {
            val view = inflater.inflate(R.layout.item_chat_my_message, parent, false)
            MyMessageViewHolder(view)
        } else {
            val view = inflater.inflate(R.layout.item_chat_other_message, parent, false)
            OtherMessageViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = messages[position]
        when (holder) {
            is MyMessageViewHolder -> holder.bind(message)
            is OtherMessageViewHolder -> holder.bind(message)
        }
    }

    override fun getItemCount(): Int = messages.size

    fun submitList(newMessages: List<SeatChatMessage>) {
        messages = newMessages.toMutableList()
        notifyDataSetChanged()
    }

    inner class MyMessageViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val textView: TextView = view.findViewById(R.id.myMessageText)
        fun bind(message: SeatChatMessage) {
            textView.text = message.message
        }
    }

    inner class OtherMessageViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val textView: TextView = view.findViewById(R.id.otherMessageText)
        fun bind(message: SeatChatMessage) {
            textView.text = message.message
        }
    }
}
