package com.jirashi.app.repository

import com.google.firebase.firestore.FirebaseFirestore

/**
 * 🚇 역 정보를 관리하는 레포지토리
 * - Firestore에서 지하철 역 리스트를 가져옴
 * - 임시 static 데이터도 제공
 */
object StationRepository {

    private val firestore = FirebaseFirestore.getInstance()

    /**
     * ✅ Firestore에서 실시간 역 목록 가져오기
     * @param onComplete 완료 시 콜백 (역 이름 리스트 반환)
     */
    fun getStationList(onComplete: (List<String>) -> Unit) {
        firestore.collection("stations")
            .get()
            .addOnSuccessListener { documents ->
                val stationList = documents.mapNotNull { document ->
                    document.getString("name") // Firestore 문서에서 "name" 필드 읽기
                }
                onComplete(stationList) // 정상적으로 가져오면 리스트 반환
            }
            .addOnFailureListener { exception ->
                // 실패 시 빈 리스트 반환
                onComplete(emptyList())
            }
    }

    /**
     * ✅ 임시로 사용할 고정 역 목록
     * (나중에 Firestore 대신 사용 가능)
     */
    fun getStationListStatic(): List<String> {
        return listOf(
            "강남", "홍대입구", "서울역",
            "신도림", "잠실", "연신내", "노량진"
        )
    }
}
