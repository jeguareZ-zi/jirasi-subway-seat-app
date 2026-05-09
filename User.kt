package com.jirashi.app.model

data class User(
    val uid: String = "",               // Firestore에 저장된 유저 UID (문서 내부 필드)
    val nickname: String = "",         // 닉네임
    val email: String = "",            // 이메일
    val is_suspended: Boolean = false, // ✅ 활동 정지 여부

    @JvmField
    val id: String = ""                // ✅ Firestore 문서 ID (document.id)
)
