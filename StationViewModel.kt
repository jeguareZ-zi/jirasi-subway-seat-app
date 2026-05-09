package com.jirashi.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore

class StationViewModel : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()

    // ✅ 선택된 역
    private val _selectedStation = MutableLiveData<String>()
    val selectedStation: LiveData<String> get() = _selectedStation

    // ✅ 전체 역 리스트
    private val _stations = MutableLiveData<List<String>>()
    val stations: LiveData<List<String>> get() = _stations

    init {
        // 뷰모델 초기화 시 자동으로 역 목록 불러오기
        fetchStations()
    }

    // ✅ Firestore에서 역 목록 가져오기
    fun fetchStations() {
        firestore.collection("stations")
            .get()
            .addOnSuccessListener { documents ->
                val stationList = documents.mapNotNull { it.getString("name") }
                _stations.value = stationList
            }
            .addOnFailureListener {
                _stations.value = emptyList()
            }
    }

    // ✅ 외부에서 observe할 때 사용
    fun loadStations(): LiveData<List<String>> {
        return stations
    }

    // ✅ 역 선택
    fun selectStation(name: String) {
        _selectedStation.value = name
        updateSelectedStationInFirestore(name)
    }

    // ✅ Firestore에 선택된 역 업데이트
    private fun updateSelectedStationInFirestore(name: String) {
        firestore.collection("stations")
            .document(name)
            .update("isSelected", true)
            .addOnSuccessListener {
                // 업데이트 성공 (필요시 처리 가능)
            }
            .addOnFailureListener {
                // 실패 처리
            }
    }
}
