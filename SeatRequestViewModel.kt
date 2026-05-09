// SeatRequestViewModel.kt
package com.jirashi.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.jirashi.app.model.SeatRequestItem

class SeatRequestViewModel : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()
    private val _requests = MutableLiveData<List<SeatRequestItem>>()
    val requests: LiveData<List<SeatRequestItem>> get() = _requests

    fun loadRequests() {
        firestore.collection("seat_requests")
            .whereEqualTo("matched", false)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(SeatRequestItem::class.java)?.copy(id = doc.id)
                    }
                    _requests.value = list
                }
            }
    }

    fun submitRequest(item: SeatRequestItem) {
        firestore.collection("seat_requests").add(item)
    }
}
