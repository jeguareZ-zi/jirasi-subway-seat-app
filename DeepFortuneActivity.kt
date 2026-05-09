package com.jirashi.app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class DeepFortuneActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_deep_fortune)

        val consultButton = findViewById<Button>(R.id.btnRequestConsult)
        consultButton.setOnClickListener {
            Toast.makeText(this, "상담 페이지로 이동합니다", Toast.LENGTH_SHORT).show()

            // 상담 주제 예시 (필요하면 다른 값으로도 바꿀 수 있음)
            val consultationTopic = "연애 상담"

            // FortuneConsultActivity로 이동 + 데이터 전달
            val intent = Intent(this, FortuneConsultActivity::class.java).apply {
                putExtra("topic", consultationTopic)
            }
            startActivity(intent)

            // 페이지 전환 애니메이션 적용
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
    }
}
