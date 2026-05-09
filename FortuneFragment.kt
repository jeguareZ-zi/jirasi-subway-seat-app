package com.jirashi.app

import android.os.Bundle
import android.util.Log
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import com.google.firebase.firestore.FirebaseFirestore

class FortuneFragment : Fragment() {

    private val db = FirebaseFirestore.getInstance()
    private var currentCategory = "general"
    private val fortuneMap = mutableMapOf<String, String>()  // 카테고리별 운세 저장
    private var hasRetried = false  // 🔒 다시 뽑기 1회 제한

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_fortune, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 🚇 공통 헤더 삽입
        childFragmentManager.beginTransaction()
            .replace(R.id.headerFragmentContainer, HeaderFragment())
            .commit()

        val fortuneText: TextView = view.findViewById(R.id.fortuneText)
        val zodiacImage: ImageView = view.findViewById(R.id.zodiacImage)
        val deepButton: Button = view.findViewById(R.id.btnFortuneDeep)
        val retryButton: Button = view.findViewById(R.id.btnRetry)

        val btnGeneral: Button = view.findViewById(R.id.btnGeneral)
        val btnLove: Button = view.findViewById(R.id.btnLove)
        val btnMoney: Button = view.findViewById(R.id.btnMoney)

        zodiacImage.setImageResource(R.drawable.ic_zodiac)

        // ✅ 첫 로딩 시 운세 가져오기
        loadIfEmpty(fortuneText, currentCategory)

        // 🔁 다시 뽑기 1회만 가능
        retryButton.setOnClickListener {
            if (hasRetried) {
                Toast.makeText(requireContext(), "🔁 다시 뽑기는 하루 한 번만 가능해요!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            loadFortuneFromFirestore(currentCategory) { fortune ->
                fortuneMap[currentCategory] = fortune
                fortuneText.text = fortune
                hasRetried = true  // 🔐 한 번만 허용
            }
        }

        // 🧠 심층 상담 이동
        deepButton.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, CounselorSelectFragment())
                .addToBackStack(null)
                .commit()
        }

        // 📌 카테고리 선택 시 기존 운세 유지
        btnGeneral.setOnClickListener {
            currentCategory = "general"
            loadIfEmpty(fortuneText, currentCategory)
        }

        btnLove.setOnClickListener {
            currentCategory = "love"
            loadIfEmpty(fortuneText, currentCategory)
        }

        btnMoney.setOnClickListener {
            currentCategory = "money"
            loadIfEmpty(fortuneText, currentCategory)
        }
    }

    /** 📦 이미 본 운세가 있으면 그대로 보여주고, 없으면 로드 */
    private fun loadIfEmpty(fortuneText: TextView, category: String) {
        val saved = fortuneMap[category]
        if (saved != null) {
            fortuneText.text = saved
        } else {
            loadFortuneFromFirestore(category) { fortune ->
                fortuneMap[category] = fortune
                fortuneText.text = fortune
            }
        }
    }

    /** 🔮 Firestore에서 카테고리별 랜덤 운세 하나 가져오기 */
    private fun loadFortuneFromFirestore(category: String, callback: (String) -> Unit) {
        db.collection("fortunes")
            .document(category)
            .get()
            .addOnSuccessListener { doc ->
                val list = doc.get("list") as? List<*>
                val fortune = list?.randomOrNull()?.toString()
                callback(fortune ?: "❓ 운세가 없습니다.")
                Log.d("fortune_debug", "🔥 $category → $fortune")
            }
            .addOnFailureListener {
                callback("❓ 운세를 불러오는 데 실패했어요.")
            }
    }
}
