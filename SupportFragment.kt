package com.jirashi.app

import android.animation.ObjectAnimator
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SupportFragment : Fragment() {

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_support, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ✅ 헤더 붙이기
        childFragmentManager.beginTransaction()
            .replace(R.id.headerFragmentContainer, HeaderFragment())
            .commit()

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        val accountText = view.findViewById<TextView>(R.id.accountText)
        val messageEditText = view.findViewById<EditText>(R.id.messageEditText)
        val amountEditText = view.findViewById<EditText>(R.id.amountEditText)
        val donateButton = view.findViewById<Button>(R.id.donateButton)
        val jiracongImage = view.findViewById<ImageView>(R.id.jiracongImage)

        val user = auth.currentUser

        // ✅ 열람 로그 기록
        user?.let {
            val nickname = it.displayName ?: "익명"
            val openedLog = hashMapOf(
                "userId" to it.uid,
                "nickname" to nickname,
                "openedAt" to System.currentTimeMillis()
            )
            firestore.collection("logs")
                .document("donation_logs")
                .collection("opened")
                .add(openedLog)
        }

        // ✅ 계좌 복사 시 기록
        accountText.setOnClickListener {
            val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("후원계좌", accountText.text.toString())
            clipboard.setPrimaryClip(clip)
            Toast.makeText(requireContext(), "계좌번호가 복사되었습니다!", Toast.LENGTH_SHORT).show()

            user?.let {
                val copyLog = hashMapOf(
                    "userId" to it.uid,
                    "copiedAt" to System.currentTimeMillis()
                )
                firestore.collection("logs")
                    .document("donation_logs")
                    .collection("copied")
                    .add(copyLog)
            }
        }

        // ✅ 후원 완료 버튼
        donateButton.setOnClickListener {
            if (user == null) {
                Toast.makeText(requireContext(), "로그인이 필요합니다", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val nickname = user.displayName ?: "익명"
            val message = messageEditText.text.toString()
            val amountText = amountEditText.text.toString()
            val amount = amountText.toIntOrNull()

            if (amount == null || amount <= 0) {
                Toast.makeText(requireContext(), "후원 금액을 정확히 입력해주세요!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val donation = hashMapOf(
                "userId" to user.uid,
                "nickname" to nickname,
                "amount" to amount,
                "message" to message,
                "timestamp" to System.currentTimeMillis(),
                "isDeleted" to false
            )

            firestore.collection("donations")
                .add(donation)
                .addOnSuccessListener {
                    Toast.makeText(requireContext(), "지라콩이 고개 숙여 감사드립니다 💛", Toast.LENGTH_LONG).show()
                    messageEditText.text.clear()
                    amountEditText.text.clear()

                    // ✅ 지라콩 애니메이션 실행
                    jiracongImage.visibility = View.VISIBLE
                    ObjectAnimator.ofFloat(jiracongImage, "translationX", -20f, 20f).apply {
                        duration = 300
                        repeatCount = 6 // 3번 왔다갔다
                        repeatMode = ObjectAnimator.REVERSE
                        start()
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(requireContext(), "후원 저장에 실패했어요 😢", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
