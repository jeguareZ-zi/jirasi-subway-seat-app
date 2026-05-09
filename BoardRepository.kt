package com.jirashi.app

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import com.jirashi.app.model.BoardItem
import com.jirashi.app.model.Comment

object BoardRepository {

    private val firestore = FirebaseFirestore.getInstance()

    fun fetchPosts(callback: (List<BoardItem>) -> Unit) {
        firestore.collection("posts")
            .orderBy("timestamp")
            .get()
            .addOnSuccessListener { result ->
                val postList = result.mapNotNull { doc ->
                    val id = doc.id
                    val title = doc.getString("title") ?: return@mapNotNull null
                    val content = doc.getString("content") ?: ""
                    val authorId = doc.getString("authorId") ?: ""
                    val nickname = doc.getString("nickname") ?: "익명"
                    val timestamp = doc.getLong("timestamp") ?: 0L
                    val commentCount = doc.getLong("commentCount")?.toInt() ?: 0
                    val likeCount = doc.getLong("likeCount")?.toInt() ?: 0

                    BoardItem(id, title, content, authorId, nickname, timestamp, commentCount, likeCount)
                }
                callback(postList)
            }
            .addOnFailureListener {
                Log.e("BoardRepository", "게시글 전체 조회 실패", it)
                callback(emptyList())
            }
    }

    fun fetchPopularPosts(callback: (List<BoardItem>) -> Unit) {
        firestore.collection("posts")
            .get()
            .addOnSuccessListener { result ->
                val postList = result.mapNotNull { doc ->
                    val id = doc.id
                    val title = doc.getString("title") ?: return@mapNotNull null
                    val content = doc.getString("content") ?: ""
                    val authorId = doc.getString("authorId") ?: ""
                    val nickname = doc.getString("nickname") ?: "익명"
                    val timestamp = doc.getLong("timestamp") ?: 0L
                    val commentCount = doc.getLong("commentCount")?.toInt() ?: 0
                    val likeCount = doc.getLong("likeCount")?.toInt() ?: 0

                    BoardItem(id, title, content, authorId, nickname, timestamp, commentCount, likeCount)
                }.sortedByDescending { it.commentCount + it.likeCount }
                callback(postList)
            }
            .addOnFailureListener {
                Log.e("BoardRepository", "🔥 인기글 로딩 실패", it)
                callback(emptyList())
            }
    }

    fun addPost(post: BoardItem, callback: (Boolean) -> Unit) {
        val docRef = firestore.collection("posts").document(post.id)
        docRef.set(post)
            .addOnSuccessListener { callback(true) }
            .addOnFailureListener {
                Log.e("BoardRepository", "게시글 등록 실패", it)
                callback(false)
            }
    }

    fun updatePost(postId: String, newTitle: String, newContent: String, callback: (Boolean) -> Unit) {
        firestore.collection("posts").document(postId)
            .update(mapOf(
                "title" to newTitle,
                "content" to newContent
            ))
            .addOnSuccessListener { callback(true) }
            .addOnFailureListener {
                Log.e("BoardRepository", "게시글 수정 실패", it)
                callback(false)
            }
    }

    fun deletePost(postId: String, callback: (Boolean) -> Unit) {
        firestore.collection("posts").document(postId)
            .delete()
            .addOnSuccessListener { callback(true) }
            .addOnFailureListener {
                Log.e("BoardRepository", "게시글 삭제 실패", it)
                callback(false)
            }
    }

    fun fetchComments(postId: String, callback: (List<Comment>) -> Unit) {
        firestore.collection("posts").document(postId)
            .collection("comments")
            .orderBy("timestamp")
            .get()
            .addOnSuccessListener { result ->
                val comments = result.mapNotNull { doc ->
                    val id = doc.getString("commentId") ?: return@mapNotNull null
                    val content = doc.getString("content") ?: ""
                    val authorId = doc.getString("authorId") ?: ""
                    val nickname = doc.getString("nickname") ?: "익명"
                    val timestamp = doc.getLong("timestamp") ?: 0L
                    Comment(id, content, authorId, nickname, timestamp)
                }
                callback(comments)
            }
            .addOnFailureListener {
                Log.e("BoardRepository", "댓글 로드 실패", it)
                callback(emptyList())
            }
    }

    fun addComment(postId: String, comment: Comment, callback: (Boolean) -> Unit) {
        val commentRef = firestore.collection("posts").document(postId).collection("comments")
        val postRef = firestore.collection("posts").document(postId)

        firestore.runBatch { batch ->
            val commentDoc = commentRef.document(comment.commentId)
            batch.set(commentDoc, comment)
            batch.update(postRef, "commentCount", FieldValue.increment(1))
        }.addOnSuccessListener {
            callback(true)
        }.addOnFailureListener {
            Log.e("BoardRepository", "댓글 등록 실패", it)
            callback(false)
        }
    }

    fun updateComment(postId: String, commentId: String, newContent: String, callback: (Boolean) -> Unit) {
        firestore.collection("posts").document(postId)
            .collection("comments").document(commentId)
            .update("content", newContent)
            .addOnSuccessListener { callback(true) }
            .addOnFailureListener {
                Log.e("BoardRepository", "댓글 수정 실패", it)
                callback(false)
            }
    }

    fun deleteComment(postId: String, commentId: String, callback: (Boolean) -> Unit) {
        val postRef = firestore.collection("posts").document(postId)
        val commentRef = postRef.collection("comments").document(commentId)

        firestore.runTransaction { transaction ->
            val snapshot = transaction.get(postRef)
            val currentCount = snapshot.getLong("commentCount") ?: 1

            transaction.delete(commentRef)
            transaction.update(postRef, "commentCount", (currentCount - 1).coerceAtLeast(0))
        }.addOnSuccessListener {
            Log.d("BoardRepository", "✅ 댓글 삭제 완료")
            callback(true)
        }.addOnFailureListener { e ->
            Log.e("BoardRepository", "❌ 댓글 삭제 실패", e)
            callback(false)
        }
    }

    fun toggleLike(postId: String, userId: String, callback: (Boolean, Boolean) -> Unit) {
        val postRef = firestore.collection("posts").document(postId)
        val likeRef = postRef.collection("likes").document(userId)

        firestore.runTransaction { transaction ->
            val likeSnapshot = transaction.get(likeRef)
            val postSnapshot = transaction.get(postRef)
            val currentLikeCount = postSnapshot.getLong("likeCount") ?: 0

            if (likeSnapshot.exists()) {
                transaction.delete(likeRef)
                transaction.update(postRef, "likeCount", (currentLikeCount - 1).coerceAtLeast(0))
                false
            } else {
                transaction.set(likeRef, mapOf("likedAt" to System.currentTimeMillis()))
                transaction.update(postRef, "likeCount", currentLikeCount + 1)
                true
            }
        }.addOnSuccessListener { isLiked ->
            callback(true, isLiked)
        }.addOnFailureListener {
            Log.e("BoardRepository", "좋아요 토글 실패", it)
            callback(false, false)
        }
    }
}
