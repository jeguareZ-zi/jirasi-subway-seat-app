package com.jirashi.app.model

data class Comment(
    var commentId: String = "",       // 댓글 문서 ID (Firestore에서 사용할 경우 직접 지정 가능)
    var content: String = "",         // 댓글 내용
    var authorId: String = "",        // 작성자 UID (권한 판별용)
    var nickname: String = "",        // 작성자 닉네임 (화면 표시용)
    var timestamp: Long = 0L          // 작성 시간 (System.currentTimeMillis())
)
