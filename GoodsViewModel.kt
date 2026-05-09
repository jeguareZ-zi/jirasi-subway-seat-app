package com.jirashi.app

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.jirashi.app.model.GoodsItem
import com.google.firebase.firestore.FirebaseFirestore

class GoodsViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _goodsList = MutableLiveData<List<GoodsItem>>(emptyList())
    val goodsList: LiveData<List<GoodsItem>> get() = _goodsList

    companion object {
        private const val TAG = "GoodsViewModel"
        private const val COLLECTION_GOODS = "goods"
    }

    init {
        fetchGoodsList()
    }

    /** 🛒 Firestore에서 굿즈 목록 가져오기 */
    private fun fetchGoodsList() {
        db.collection(COLLECTION_GOODS)
            .get()
            .addOnSuccessListener { documents ->
                val goods = documents.map { doc ->
                    doc.toObject(GoodsItem::class.java).copy(id = doc.id)
                }
                _goodsList.value = goods
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "굿즈 목록 불러오기 실패: ", e)
            }
    }

    /** ➕ 굿즈 추가 (Firestore 저장 + 목록 새로고침) */
    fun addGoods(item: GoodsItem) {
        val newDocRef = db.collection(COLLECTION_GOODS).document()
        val newItem = item.copy(id = newDocRef.id)

        newDocRef.set(newItem)
            .addOnSuccessListener {
                Log.d(TAG, "굿즈 추가 성공: ${newItem.name}")
                fetchGoodsList()
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "굿즈 추가 실패: ", e)
            }
    }

    /** ✏️ 굿즈 수정 (Firestore 업데이트 + 목록 새로고침) */
    fun updateGoods(item: GoodsItem) {
        db.collection(COLLECTION_GOODS)
            .document(item.id)
            .set(item)
            .addOnSuccessListener {
                Log.d(TAG, "굿즈 수정 성공: ${item.name}")
                fetchGoodsList()
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "굿즈 수정 실패: ", e)
            }
    }

    /** 🗑️ 굿즈 삭제 (Firestore 삭제 + 목록 새로고침) */
    fun deleteGoods(itemId: String) {
        db.collection(COLLECTION_GOODS)
            .document(itemId)
            .delete()
            .addOnSuccessListener {
                Log.d(TAG, "굿즈 삭제 성공: $itemId")
                fetchGoodsList()
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "굿즈 삭제 실패: ", e)
            }
    }
}
