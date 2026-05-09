package com.jirashi.app.util

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.firebase.firestore.FirebaseFirestore

/**
 * 📚 최근 검색 기록을 관리하는 유틸리티
 * - Firestore에 사용자별 최근 검색 기록 저장 및 조회
 */
object RecentSearchManager {

    private val firestore = FirebaseFirestore.getInstance()

    /**
     * ✅ 최근 검색어 저장
     * @param stationName 저장할 역 이름
     * @param userId 현재 사용자 ID
     */
    fun saveSearch(stationName: String, userId: String) {
        val recentSearchRef = firestore.collection("recentSearches")
            .document(userId)

        recentSearchRef.get()
            .addOnSuccessListener { document ->
                val currentList = document?.get("stationList") as? List<String> ?: emptyList()
                val updatedList = currentList.toMutableList()

                // 중복 제거 후 맨 앞에 추가
                updatedList.remove(stationName)
                updatedList.add(0, stationName)

                // 최대 10개까지만 저장
                val trimmedList = updatedList.take(10)

                // 업데이트 or 새로 저장
                recentSearchRef.set(mapOf("stationList" to trimmedList))
            }
            .addOnFailureListener {
                // 실패시에도 새로 문서 생성
                val newList = listOf(stationName)
                recentSearchRef.set(mapOf("stationList" to newList))
            }
    }

    /**
     * ✅ 최근 검색어 가져오기 (LiveData로 반환)
     * @param userId 현재 사용자 ID
     * @return 최근 검색어 목록 LiveData
     */
    fun getRecentSearches(userId: String): LiveData<List<String>> {
        val recentSearchesLiveData = MutableLiveData<List<String>>()

        firestore.collection("recentSearches")
            .document(userId)
            .get()
            .addOnSuccessListener { document ->
                val recentSearchList = document?.get("stationList") as? List<String> ?: emptyList()
                recentSearchesLiveData.value = recentSearchList
            }
            .addOnFailureListener {
                recentSearchesLiveData.value = emptyList()
            }

        return recentSearchesLiveData
    }
}
