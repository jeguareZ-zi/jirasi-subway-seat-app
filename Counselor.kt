package com.jirashi.app

data class Counselor(
    val name: String,
    val specialty: String,
    val description: String,
    val imageUrl: String = "" // Firebase Storage에서 불러올 이미지 URL 추가
)
