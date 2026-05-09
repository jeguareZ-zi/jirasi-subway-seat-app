package com.jirashi.app

import com.jirashi.app.model.Comment
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.toObject
import kotlinx.coroutines.tasks.await

object CommentStorage {

    private val db = FirebaseFirestore.getInstance()

    /** 댓글 저장 (Firestore에 저장) */
    suspend fun saveComments(postId: String, comments: List<Comment>) {
        val commentsRef = db.collection("posts").document(postId).collection("comments")

        for (comment in comments) {
            commentsRef.document(comment.commentId)
                .set(comment)
                .await()
        }
    }

    /** 댓글 불러오기 (Firestore에서 불러오기) */
    suspend fun loadComments(postId: String): MutableList<Comment> {
        val commentsRef = db.collection("posts").document(postId).collection("comments")

        val querySnapshot = commentsRef.get().await()
        val comments = mutableListOf<Comment>()

        for (document in querySnapshot.documents) {
            val comment = document.toObject<Comment>()
            comment?.let { comments.add(it) }
        }

        return comments
    }
}
