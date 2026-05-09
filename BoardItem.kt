package com.jirashi.app.model

import android.os.Parcelable
import com.google.firebase.firestore.IgnoreExtraProperties
import kotlinx.parcelize.Parcelize

@IgnoreExtraProperties        // 👉 Firestore에 여분 필드(stability 등) 있어도 무시
@Parcelize
data class BoardItem(
    var id: String = "",
    var title: String = "",
    var content: String = "",
    var authorId: String = "",
    var nickname: String = "",
    var timestamp: Long = 0L,
    var commentCount: Int = 0,
    val likeCount: Int = 0 // ❤️ 추가!

) : Parcelable
