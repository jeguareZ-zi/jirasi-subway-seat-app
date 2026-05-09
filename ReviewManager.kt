package com.jirashi.app.manager

import android.content.Context
import android.widget.Toast
import com.jirashi.app.model.ReviewItem
import com.google.firebase.firestore.FirebaseFirestore

object ReviewManager {

    private val firestore = FirebaseFirestore.getInstance()

    // ✅ Context 기반 리뷰 저장 (성공/실패 토스트까지)
    fun saveReview(context: Context, review: ReviewItem) {
        val reviewData = hashMapOf(
            "authorId" to review.authorId,
            "content" to review.content,
            "timestamp" to review.timestamp,
            "rating" to review.rating,
            "tradeId" to review.tradeId,
            "targetId" to review.targetId
        )

        firestore.collection("reviews")
            .add(reviewData)
            .addOnSuccessListener {
                Toast.makeText(context, "리뷰가 성공적으로 저장되었습니다! 🎉", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { exception ->
                exception.printStackTrace()
                Toast.makeText(context, "리뷰 저장 실패: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
    }

    // ✅ 기본 saveReview (Context 없이 - 옛날 버전)
    fun saveReview(review: ReviewItem) {
        val reviewData = hashMapOf(
            "authorId" to review.authorId,
            "content" to review.content,
            "timestamp" to review.timestamp,
            "rating" to review.rating,
            "tradeId" to review.tradeId,
            "targetId" to review.targetId
        )

        firestore.collection("reviews")
            .add(reviewData)
            .addOnSuccessListener {
                // 저장 성공 시 추가 처리 없음 (필요하면 수정 가능)
            }
            .addOnFailureListener { exception ->
                exception.printStackTrace()
            }
    }

    // ✅ 모든 리뷰 가져오기
    fun getAllReviews(onComplete: (List<ReviewItem>) -> Unit) {
        firestore.collection("reviews")
            .get()
            .addOnSuccessListener { documents ->
                val reviews = documents.mapNotNull { it.toObject(ReviewItem::class.java) }
                onComplete(reviews)
            }
            .addOnFailureListener {
                onComplete(emptyList())
            }
    }

    // ✅ 내가 작성한 리뷰 가져오기
    fun getMyReviews(myUserId: String, onComplete: (List<ReviewItem>) -> Unit) {
        firestore.collection("reviews")
            .whereEqualTo("authorId", myUserId)
            .get()
            .addOnSuccessListener { documents ->
                val reviews = documents.mapNotNull { it.toObject(ReviewItem::class.java) }
                onComplete(reviews)
            }
            .addOnFailureListener {
                onComplete(emptyList())
            }
    }

    // ✅ 내가 받은 리뷰 가져오기
    fun getReceivedReviews(myUserId: String, onComplete: (List<ReviewItem>) -> Unit) {
        firestore.collection("reviews")
            .whereEqualTo("targetId", myUserId)
            .get()
            .addOnSuccessListener { documents ->
                val reviews = documents.mapNotNull { it.toObject(ReviewItem::class.java) }
                onComplete(reviews)
            }
            .addOnFailureListener {
                onComplete(emptyList())
            }
    }
}
