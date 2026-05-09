package com.jirashi.app.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class SeatRequestItem(
    val id: String = "",
    val userId: String = "",
    val userNickname: String = "",
    val line: Int = 0,
    val carNumber: Int = 1,
    val requestTime: Long = System.currentTimeMillis(),
    val message: String = "",
    val matched: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) : Parcelable
