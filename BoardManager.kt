// BoardManager.kt
package com.jirashi.app.manager

import com.jirashi.app.model.BoardItem
import com.google.firebase.firestore.FirebaseFirestore

object BoardManager {

    private val firestore = FirebaseFirestore.getInstance()

    fun fetchBoardItems(callback: (List<BoardItem>) -> Unit) {
        firestore.collection("board")
            .get()
            .addOnSuccessListener { result ->
                val list = result.mapNotNull { it.toObject(BoardItem::class.java) }
                callback(list)
            }
            .addOnFailureListener {
                callback(emptyList())
            }
    }
}
