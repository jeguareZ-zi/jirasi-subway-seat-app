package com.jirashi.app

import java.io.Serializable

data class GoodsItem(
    val id: String,
    val name: String,
    val description: String,
    val price: Int,                  // 가격은 Int로 유지!
    val imageResId: Int = 0,
    val imageUrl: String? = null,
    var isFavorite: Boolean = false,
    var inCart: Boolean = false,
    var quantity: Int = 1             // ✨ 수량 (장바구니용) 추가!
) : Serializable
