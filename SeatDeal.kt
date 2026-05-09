package com.jirashi.app.model

import com.jirashi.app.model.DealStatus

data class SeatDeal(
    val id: String = "",
    val buyerId: String = "",
    val sellerId: String = "",
    val seatId: String = "",
    val dealStatus: DealStatus = DealStatus.PENDING,
    val timestamp: Long = System.currentTimeMillis()
)
