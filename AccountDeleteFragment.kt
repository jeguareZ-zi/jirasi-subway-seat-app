package com.jirashi.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.jirashi.app.databinding.FragmentAccountDeleteBinding

class AccountDeleteFragment : Fragment() {

    private var _binding: FragmentAccountDeleteBinding? = null
    private val binding get() = _binding!!

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAccountDeleteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnDeleteAccount.setOnClickListener {
            val user = auth.currentUser
            if (user != null) {
                val uid = user.uid

                // Firestore에서 사용자 정보 삭제
                db.collection("users").document(uid).delete()

                // Firebase Authentication 탈퇴
                user.delete()
                    .addOnSuccessListener {
                        Toast.makeText(requireContext(), "계정이 삭제되었습니다.", Toast.LENGTH_SHORT).show()
                        requireActivity().finish() // 앱 종료 or 로그인 화면으로 이동해도 됨
                    }
                    .addOnFailureListener {
                        Toast.makeText(requireContext(), "삭제 실패: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
