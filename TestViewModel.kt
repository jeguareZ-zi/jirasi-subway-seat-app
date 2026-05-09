package com.jirashi.app

import android.widget.Toast
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.jirashi.app.model.AnswerOption
import com.jirashi.app.model.ZiraQuestion
import com.jirashi.app.model.ZiraType

class TestViewModel : ViewModel() {

    private val _questions = MutableLiveData<List<ZiraQuestion>>()
    val questions: LiveData<List<ZiraQuestion>> get() = _questions

    private val scores = mutableMapOf<ZiraType, Int>()
    private var finalResult: ZiraType? = null
    private var alreadyTestedToday = false

    init {
        if (_questions.value == null) {
            _questions.value = generateQuestions().shuffled().take(8)
        }
    }

    fun addScore(type: ZiraType) {
        scores[type] = (scores[type] ?: 0) + 1
        println("🧠 addScore: $type → ${scores[type]}점")
    }

    fun getResult(): ZiraType {
        println("💡 최종 점수: $scores")
        return scores.maxByOrNull { it.value }?.key ?: ZiraType.ZEN
    }

    fun getFinalResult(): ZiraType {
        return finalResult ?: ZiraType.ZEN
    }

    fun saveTestResults(onResult: (Boolean) -> Unit) {
        val result = getResult()
        finalResult = result

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return onResult(false)
        val db = FirebaseFirestore.getInstance()

        val today = System.currentTimeMillis() / (1000 * 60 * 60 * 24)
        val userRef = db.collection("users").document(uid)

        userRef.get().addOnSuccessListener { doc ->
            val lastTestDay = doc.getLong("lastZiraTestDay") ?: -1L
            if (lastTestDay == today) {
                println("⏱ 오늘 이미 테스트함. 저장 생략")
                alreadyTestedToday = true
                onResult(false)
                return@addOnSuccessListener
            }

            userRef.update(
                mapOf(
                    "ziraType" to getZiraTypeKorean(result),
                    "lastZiraTestDay" to today
                )
            ).addOnSuccessListener {
                println("✅ 지라콩 결과 저장 성공: $result")
                alreadyTestedToday = true
                onResult(true)
            }.addOnFailureListener {
                println("❌ 지라콩 결과 저장 실패: ${it.message}")
                onResult(false)
            }
        }.addOnFailureListener {
            onResult(false)
        }

        scores.clear()
    }

    fun canRetakeTest(onChecked: (Boolean) -> Unit) {
        val today = System.currentTimeMillis() / (1000 * 60 * 60 * 24)
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return onChecked(false)
        val db = FirebaseFirestore.getInstance()

        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                val lastTestDay = doc.getLong("lastZiraTestDay") ?: -1L
                onChecked(lastTestDay != today)
            }
            .addOnFailureListener {
                onChecked(false)
            }
    }

    fun restartTestIfAllowed(onRestarted: (Boolean) -> Unit) {
        canRetakeTest { canRestart ->
            if (canRestart) {
                _questions.value = generateQuestions().shuffled().take(8)
                scores.clear()
                finalResult = null
                onRestarted(true)
            } else {
                println("⛔ 오늘 이미 테스트를 완료했습니다. 재시작 차단.")
                onRestarted(false)
            }
        }
    }

    private fun getZiraTypeKorean(type: ZiraType): String {
        return when (type) {
            ZiraType.HUNTER -> "헌터"
            ZiraType.KIND -> "착함"
            ZiraType.ZEN -> "젠"
            ZiraType.OBSERVER -> "관찰자"
            ZiraType.OPTIMIST -> "낙천주의"
            ZiraType.CREW -> "승무원"
            ZiraType.ZOMBIE -> "좀비"
            ZiraType.STRATEGIST -> "전략가"
        }
    }

    private fun generateQuestions(): List<ZiraQuestion> {
        return listOf(
            ZiraQuestion(
                "🚇 자리가 없다! 당신의 선택은?",
                listOf(
                    AnswerOption("주변을 분석하며 빈자리를 노린다", ZiraType.OBSERVER),
                    AnswerOption("눈치 싸움 후 재빠르게 돌진!", ZiraType.HUNTER),
                    AnswerOption("그냥 조용히 서 있다", ZiraType.ZEN),
                    AnswerOption("다른 사람 앉게 양보한다", ZiraType.KIND)
                )
            ),
            ZiraQuestion(
                "🎧 이어폰을 꺼내는데 음악이 뭔가 허전해… 당신은?",
                listOf(
                    AnswerOption("아무 노래나 틀고 긍정 에너지 ON!", ZiraType.OPTIMIST),
                    AnswerOption("지하철 소리 감상하며 명상 시작", ZiraType.ZEN),
                    AnswerOption("주변 사람의 플레이리스트가 궁금하다", ZiraType.OBSERVER),
                    AnswerOption("승무원 방송을 따라 말한다", ZiraType.CREW)
                )
            ),
            ZiraQuestion(
                "💼 출근길이 너무 피곤해… 이럴 땐?",
                listOf(
                    AnswerOption("좀비처럼 눈감고 버틴다", ZiraType.ZOMBIE),
                    AnswerOption("내릴 역 계산하면서 전략적으로 쉰다", ZiraType.STRATEGIST),
                    AnswerOption("걍 체념하고 선다…", ZiraType.ZEN),
                    AnswerOption("그럴 땐 누군가를 웃게 해본다!", ZiraType.OPTIMIST)
                )
            ),
            ZiraQuestion(
                "📱 지하철에서 이상한 알림이 왔다…?",
                listOf(
                    AnswerOption("무시하고 멍때리기", ZiraType.ZEN),
                    AnswerOption("바로 앱 분석에 들어간다", ZiraType.STRATEGIST),
                    AnswerOption("누가 보낼지 상상하며 웃는다", ZiraType.OPTIMIST),
                    AnswerOption("혹시 주변에 도움이 필요한 사람이 있나 살핀다", ZiraType.KIND)
                )
            ),
            ZiraQuestion(
                "🪑 자리가 1개 남았을 때 내 앞에 3명 있다!",
                listOf(
                    AnswerOption("계산 시작: 누가 먼저 앉을지 예측한다", ZiraType.STRATEGIST),
                    AnswerOption("그냥 포기함. 인생은 그런 것", ZiraType.ZEN),
                    AnswerOption("눈치싸움 가동!", ZiraType.HUNTER),
                    AnswerOption("뒤에 어르신 계시니까 양보한다", ZiraType.KIND)
                )
            ),
            ZiraQuestion(
                "🧳 갑자기 짐을 많이 든 사람이 탄다면?",
                listOf(
                    AnswerOption("나 대신 앉으시라고 제안한다", ZiraType.KIND),
                    AnswerOption("무심하게 시선만 준다", ZiraType.ZEN),
                    AnswerOption("나 말고 다른 사람이 도와주겠지~", ZiraType.OPTIMIST),
                    AnswerOption("짐 위치랑 동선 분석 시작", ZiraType.OBSERVER)
                )
            ),
            ZiraQuestion(
                "🪐 외계인이 지하철에 탔다면?",
                listOf(
                    AnswerOption("질서 지켜주세요! (승무원 모드)", ZiraType.CREW),
                    AnswerOption("관찰 후 바로 노트에 기록", ZiraType.OBSERVER),
                    AnswerOption("어차피 지하철은 원래 혼란함", ZiraType.ZEN),
                    AnswerOption("셀카 같이 찍자고 함", ZiraType.OPTIMIST)
                )
            ),
            ZiraQuestion(
                "📊 내릴 때가 다가오는데 자리가 비었어!",
                listOf(
                    AnswerOption("내려야 하니까 안 앉음", ZiraType.STRATEGIST),
                    AnswerOption("그래도 앉는다! 찰나의 행복도 중요함", ZiraType.OPTIMIST),
                    AnswerOption("양보하며 미소 지음", ZiraType.KIND),
                    AnswerOption("내릴 때 계산하며 타이밍 재고 있음", ZiraType.HUNTER)
                )
            )
        )
    }
}
