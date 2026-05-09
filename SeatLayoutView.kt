package com.jirashi.app.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import com.jirashi.app.SeatItem

// 🚇 좌석 배치 표시용 커스텀 View
class SeatLayoutView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var seatItem: SeatItem? = null
        set(value) {
            field = value
            invalidate() // 데이터 바뀌면 다시 그려!
        }

    private val seatPaint = Paint().apply {
        color = Color.LTGRAY
        style = Paint.Style.FILL
    }

    private val seatBorderPaint = Paint().apply {
        color = Color.DKGRAY
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        seatItem?.let {
            val widthPerSeat = width / 6f
            val heightPerSeat = height / 2f

            // 좌석 6개 그리기 (간단 예시)
            for (i in 0 until 6) {
                val left = i * widthPerSeat
                val top = 0f
                val right = left + widthPerSeat
                val bottom = heightPerSeat

                canvas.drawRect(left, top, right, bottom, seatPaint)
                canvas.drawRect(left, top, right, bottom, seatBorderPaint)
            }
        }
    }
}
