package com.jirashi.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.jirashi.app.databinding.FragmentHowToUseBinding

class HowToUseFragment : Fragment() {

    private var _binding: FragmentHowToUseBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHowToUseBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.title.text = "🛠️ 지라시 사용법 안내"

        // ✅ 헤더 붙이기
        childFragmentManager.beginTransaction()
            .replace(binding.headerFragmentContainer.id, HeaderFragment())
            .commit()

        // ✅ 카드별 설명 넣기
        val card1 = view.findViewById<View>(R.id.card1)
        card1.findViewById<TextView>(R.id.howToTitle).text = "🚇 좌석 등록하는 법"
        card1.findViewById<TextView>(R.id.howToDesc).text =
            "하단바에서 좌석 거래 메뉴로 이동 → '좌석 팔기' 버튼 클릭 → 좌석 위치와 가격 입력 후 등록!"

        val card2 = view.findViewById<View>(R.id.card2)
        card2.findViewById<TextView>(R.id.howToTitle).text = "💬 채팅으로 거래하는 법"
        card2.findViewById<TextView>(R.id.howToDesc).text =
            "판매글에서 '채팅하기' 버튼 클릭 → 대화로 거래 조건 조율 → 거래 완료!"

        val card3 = view.findViewById<View>(R.id.card3)
        card3.findViewById<TextView>(R.id.howToTitle).text = "💖 후원하는 방법"
        card3.findViewById<TextView>(R.id.howToDesc).text =
            "헤더의 💛 후원 버튼을 누르면 계좌가 나와요! 개발자 응원은 사랑입니다~"

        val card4 = view.findViewById<View>(R.id.card4)
        card4.findViewById<TextView>(R.id.howToTitle).text = "📝 게시판 사용하는 법"
        card4.findViewById<TextView>(R.id.howToDesc).text =
            "홈 화면 또는 게시판 탭에서 글을 읽고 쓰고 댓글을 남길 수 있어요."

        val card5 = view.findViewById<View>(R.id.card5)
        card5.findViewById<TextView>(R.id.howToTitle).text = "⚠️ 주의사항"
        card5.findViewById<TextView>(R.id.howToDesc).text =
            "허위 등록, 허위 착석 등은 신고 대상이에요. 정직하게 이용해주세요!"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
