package com.jirashi.app

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class FortuneChatActivity : AppCompatActivity() {

    private lateinit var chatRecyclerView: RecyclerView
    private lateinit var messageAdapter: ChatAdapter
    private val chatList = mutableListOf<ChatMessage>()
    private val db = FirebaseFirestore.getInstance()
    private var listener: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_fortune_chat)

        chatRecyclerView = findViewById(R.id.chatRecyclerView)
        val editMessage = findViewById<EditText>(R.id.editMessage)
        val btnSend = findViewById<ImageButton>(R.id.btnSendMessage)

        messageAdapter = ChatAdapter(chatList)
        chatRecyclerView.adapter = messageAdapter
        chatRecyclerView.layoutManager = LinearLayoutManager(this)

        // ✨ Firestore에서 실시간 메시지 수신 시작
        loadMessages()

        btnSend.setOnClickListener {
            val message = editMessage.text.toString().trim()
            if (message.isNotEmpty()) {
                sendMessage(message)
                editMessage.text.clear()
            }
        }
    }

    /** 🔥 Firestore에서 실시간으로 메시지 받아오기 */
    private fun loadMessages() {
        listener = db.collection("chatMessages")
            .orderBy("timestamp")
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    e.printStackTrace()
                    return@addSnapshotListener
                }

                snapshot?.let {
                    chatList.clear()
                    for (document in it) {
                        val chatMessage = document.toObject(ChatMessage::class.java)
                        chatList.add(chatMessage)
                    }
                    messageAdapter.notifyDataSetChanged()
                    chatRecyclerView.scrollToPosition(chatList.size - 1)
                }
            }
    }

    /** ✨ Firestore에 메시지 보내기 */
    private fun sendMessage(message: String) {
        val chatMessage = ChatMessage(
            senderId = "user", // 또는 로그인한 사용자 ID
            message = message,
            timestamp = System.currentTimeMillis()
        )

        db.collection("chatMessages")
            .add(chatMessage)
            .addOnSuccessListener {
                // 성공 시 입력창 클리어는 이미 처리됨
            }
            .addOnFailureListener { e ->
                e.printStackTrace()
            }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Firestore 리스너 정리
        listener?.remove()
    }
}
