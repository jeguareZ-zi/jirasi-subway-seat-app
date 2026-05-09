package com.jirashi.app.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.jirashi.app.HeaderFragment
import com.jirashi.app.R

class EmergencyReportFragment : Fragment() {

    private lateinit var spinner: Spinner
    private lateinit var guideText: TextView
    private lateinit var contentInput: EditText
    private lateinit var locationCheckbox: CheckBox
    private lateinit var submitButton: Button
    private lateinit var callButton: Button

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val situationList = listOf("상황을 선택해주세요", "불법촬영", "폭력/난동", "실신/응급", "성추행", "기타")
    private val situationGuideMap = mapOf(
        "불법촬영" to "\uD83D\uDCF8 몰카 발견 시 철도경찰 182로 신고하고 증거를 보존하세요.",
        "폭력/난동" to "\uD83D\uDC4A 주변 승객과 함께 피신하고 182 또는 112에 신고하세요.",
        "실신/응급" to "\uD83E\uDDEA 의식 확인 후, 인근 도움 요청 및 119에 신고하세요.",
        "성추행" to "\uD83D\uDEA8 피해 사실을 외치고 즉시 경찰 또는 승무원 호출하세요.",
        "기타" to "❗ 상황을 최대한 구체적으로 적어주세요."
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.emergency_report_fragment, container, false)

        childFragmentManager.beginTransaction()
            .replace(R.id.headerFragmentContainer, HeaderFragment())
            .commit()

        spinner = view.findViewById(R.id.situationSpinner)
        guideText = view.findViewById(R.id.textSituationGuide)
        contentInput = view.findViewById(R.id.editContent)
        locationCheckbox = view.findViewById(R.id.checkboxLocation)
        submitButton = view.findViewById(R.id.btnSubmitReport)
        callButton = view.findViewById(R.id.btnCallPolice)

        setupSpinner()
        setupButtonListeners()

        return view
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, situationList)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val selected = situationList[position]
                guideText.text = situationGuideMap[selected] ?: ""
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                guideText.text = ""
            }
        }
    }

    private fun setupButtonListeners() {
        submitButton.setOnClickListener {
            val uid = auth.currentUser?.uid ?: "unknown"
            val nickname = auth.currentUser?.displayName ?: "익명"
            val situation = spinner.selectedItem.toString()
            val content = contentInput.text.toString()
            val location = if (locationCheckbox.isChecked) "서울역 3호선 (예시)" else ""

            if (situation == situationList[0]) {
                Toast.makeText(requireContext(), "상황을 선택해주세요!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (content.isBlank()) {
                Toast.makeText(requireContext(), "신고 내용을 입력해주세요!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val report = hashMapOf(
                "uid" to uid,
                "nickname" to nickname,
                "situation" to situation,
                "content" to content,
                "location" to location,
                "timestamp" to Timestamp.now()
            )

            firestore.collection("emergencyReports")
                .add(report)
                .addOnSuccessListener {
                    Toast.makeText(requireContext(), "신고가 접수되었습니다. 빠르게 조치하겠습니다.", Toast.LENGTH_SHORT).show()
                    contentInput.text.clear()
                    spinner.setSelection(0)
                    locationCheckbox.isChecked = false
                }
                .addOnFailureListener {
                    Toast.makeText(requireContext(), "신고 전송에 실패했습니다. 다시 시도해주세요.", Toast.LENGTH_SHORT).show()
                }
        }

        callButton.setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:182")
            }
            startActivity(intent)
        }
    }
}