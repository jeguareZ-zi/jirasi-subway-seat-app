package com.jirashi.app

import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.jirashi.app.model.ZiraType
import android.content.Intent

class TestResultFragment : Fragment() {

    private val viewModel: TestViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_test_result, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 🚇 헤더
        childFragmentManager.beginTransaction()
            .replace(R.id.headerFragmentContainer, HeaderFragment())
            .commit()

        val resultImage = view.findViewById<ImageView>(R.id.resultImage)
        val resultText = view.findViewById<TextView>(R.id.resultText)
        val restartButton = view.findViewById<Button>(R.id.btnRestartTest)
        val saveButton = view.findViewById<Button>(R.id.btnSaveResult)
        val shareButton = view.findViewById<Button>(R.id.btnShareResult)

        val resultType = viewModel.getFinalResult()
        val koreanType = getZiraTypeKorean(resultType)

        resultText.text = getResultDescription(resultType)
        resultImage.setImageResource(getResultImage(resultType))

        // ✅ 다시 테스트 (하루 1회 제한)
        restartButton.setOnClickListener {
            viewModel.restartTestIfAllowed { allowed ->
                if (allowed) {
                    parentFragmentManager.beginTransaction()
                        .replace(R.id.fragmentContainer, PsychologyTestFragment())
                        .addToBackStack(null)
                        .commit()
                } else {
                    Toast.makeText(requireContext(), "❗ 오늘은 이미 테스트를 완료했어요!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // ✅ 저장 버튼 (이미 저장됨)
        saveButton.setOnClickListener {
            Toast.makeText(requireContext(), "✅ 이미 저장된 결과예요!", Toast.LENGTH_SHORT).show()
        }

        // ✅ 공유하기
        shareButton.setOnClickListener {
            val shareText = "✨ 나의 지하철 유형은 [$koreanType 지라콩]!\n\n" +
                    "${getResultDescription(resultType)}\n\n👉 지금 나도 해보기! https://zira.app"

            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, shareText)
                type = "text/plain"
            }

            startActivity(Intent.createChooser(shareIntent, "친구에게 공유하기"))
        }
    }

    private fun getResultDescription(type: ZiraType): String {
        return when (type) {
            ZiraType.HUNTER -> "🎯 목표는 단 하나, 빈자리! 전방위 감지 능력 탑재형 사냥꾼 지라콩."
            ZiraType.KIND -> "🧡 배려왕! 자리 양보는 기본, 주변 사람을 늘 먼저 생각하는 따뜻한 지라콩."
            ZiraType.ZEN -> "🧘‍♀️ 무념무상 마스터. 세상의 소란 속에서도 고요함을 유지하는 지라콩."
            ZiraType.OBSERVER -> "🔍 모든 것을 관찰하고 분석하는 냉철한 관찰자 지라콩. 당신은 정보의 지배자!"
            ZiraType.OPTIMIST -> "🌈 언제나 긍정! 찰나의 행복도 놓치지 않는 낙천주의 지라콩."
            ZiraType.CREW -> "🚇 지하철 승무원이세요? 질서를 유지하며 모두를 챙기는 든든한 지라콩!"
            ZiraType.ZOMBIE -> "🧟‍♂️ 오늘도 기운이 없다… 무의식으로 움직이는 출근 좀비 지라콩."
            ZiraType.STRATEGIST -> "🧠 타이밍과 흐름을 꿰뚫는 전략가 지라콩. 인생도 지하철도 계산적으로!"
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

    private fun getResultImage(type: ZiraType): Int {
        return when (type) {
            ZiraType.HUNTER -> R.drawable.zira_hunter
            ZiraType.KIND -> R.drawable.zira_kind
            ZiraType.ZEN -> R.drawable.zira_zen
            ZiraType.OBSERVER -> R.drawable.zira_observer
            ZiraType.OPTIMIST -> R.drawable.zira_optimist
            ZiraType.CREW -> R.drawable.zira_crew
            ZiraType.ZOMBIE -> R.drawable.zira_zombie
            ZiraType.STRATEGIST -> R.drawable.zira_strategist
        }
    }
}
