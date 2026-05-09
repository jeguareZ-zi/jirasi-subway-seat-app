package com.jirashi.app

import android.os.Bundle
import android.view.*
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.jirashi.app.databinding.FragmentAdminCoinMenuBinding
import com.jirashi.app.util.CoinManager  // 유틸 패키지로 분리된 Manager 사용

class AdminCoinMenuFragment : Fragment() {

    private var _binding: FragmentAdminCoinMenuBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminCoinMenuBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 🚇 공통 헤더 삽입
        childFragmentManager.beginTransaction()
            .replace(R.id.headerFragmentContainer, HeaderFragment())
            .commit()

        // 🚀 코인 수동 지급 버튼 클릭 이벤트
        binding.btnGiveCoin.setOnClickListener {
            val targetUserId = binding.editUserId.text.toString().trim()
            val coinAmount = binding.editCoinAmount.text.toString().toIntOrNull() ?: 0

            if (targetUserId.isBlank() || coinAmount <= 0) {
                Toast.makeText(requireContext(), "닉네임과 코인 수를 올바르게 입력해주세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val adminUid = FirebaseAuth.getInstance().currentUser?.uid ?: return@setOnClickListener

            CoinManager.giveCoinByAdmin(
                context = requireContext(),
                adminUid = adminUid,
                targetUserId = targetUserId,
                amount = coinAmount,
                onSuccess = {
                    Toast.makeText(
                        requireContext(),
                        "✅ ${targetUserId}님에게 ${coinAmount}코인 지급 완료!",
                        Toast.LENGTH_SHORT
                    ).show()
                    binding.editUserId.text.clear()
                    binding.editCoinAmount.text.clear()
                },
                onFailure = {
                    Toast.makeText(requireContext(), "🚨 지급 실패: $it", Toast.LENGTH_LONG).show()
                }
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
