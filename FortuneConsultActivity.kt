package com.jirashi.app

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class FortuneConsultActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_fortune_consult)

        val editQuestion = findViewById<EditText>(R.id.editQuestion)
        val saveButton = findViewById<Button>(R.id.btnSaveQuestion)
        val consultText = findViewById<TextView>(R.id.consultContent)

        // Firestore에서 저장된 질문 불러오기
        loadLatestQuestion { savedQuestion ->
            consultText.text = if (savedQuestion.isNotEmpty()) {
                "📝 저장된 질문:\n$savedQuestion"
            } else {
                "❓ 아직 저장된 질문이 없습니다."
            }
        }

        // 버튼 클릭 → 질문 저장
        saveButton.setOnClickListener {
            val question = editQuestion.text.toString().trim()
            if (question.isNotEmpty()) {
                saveQuestion(question)
                consultText.text = "📝 저장된 질문:\n$question"
                Toast.makeText(this, "질문이 저장되었습니다!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "질문을 입력해주세요!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    /** ✨ Firestore에 질문 저장 */
    private fun saveQuestion(question: String) {
        val questionData = hashMapOf(
            "question" to question,
            "timestamp" to System.currentTimeMillis()
        )

        db.collection("consultQuestions")
            .add(questionData)
            .addOnSuccessListener { documentReference ->
                println("Question saved with ID: ${documentReference.id}")
            }
            .addOnFailureListener { e ->
                e.printStackTrace()
            }
    }

    /** ✨ 가장 최근 질문을 Firestore에서 가져오기 */
    private fun loadLatestQuestion(callback: (String) -> Unit) {
        db.collection("consultQuestions")
            .orderBy("timestamp")
            .limit(1)
            .get()
            .addOnSuccessListener { result ->
                if (result.documents.isNotEmpty()) {
                    val question = result.documents[0].getString("question") ?: ""
                    callback(question)
                } else {
                    callback("")
                }
            }
            .addOnFailureListener { e ->
                e.printStackTrace()
                callback("")
            }
    }
}
