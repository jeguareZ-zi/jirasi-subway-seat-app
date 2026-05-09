package com.jirashi.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import com.jirashi.app.PsychologyTestFragment


class FortuneSelectFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_fortune_select, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 🚇 공통 헤더 삽입
        childFragmentManager.beginTransaction()
            .replace(R.id.headerFragmentContainer, HeaderFragment())
            .commit()

        // "오늘의 운세 보기" 버튼 클릭
        view.findViewById<Button>(R.id.btnTodayFortune).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, FortuneFragment())
                .addToBackStack(null)
                .commit()
        }

        // "심리테스트 보기" 버튼 클릭
        view.findViewById<Button>(R.id.btnPsychologyTest).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, PsychologyTestFragment())
                .addToBackStack(null)
                .commit()
        }
    }
}
