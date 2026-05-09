package com.jirashi.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.firestore.FirebaseFirestore
import com.jirashi.app.databinding.FragmentCoinChargeBinding

class CoinChargeFragment : Fragment() {

    private var _binding: FragmentCoinChargeBinding? = null
    private val binding get() = _binding!!

    private var selectedCoinAmount = 0
    private val firestore = FirebaseFirestore.getInstance()

    private val currentUserId: String by lazy {
        requireContext().getSharedPreferences("user_prefs", 0)
            .getString("user_id", "anonymous") ?: "anonymous"
    }

    // 버튼 선택 상태 저장용
    private val buttonStates = mutableMapOf<Button, Boolean>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCoinChargeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        childFragmentManager.beginTransaction()
            .replace(R.id.headerFragmentContainer, HeaderFragment())
            .commit()

        updateCurrentCoin()

        setupToggleButton(binding.btnCharge1000, 1000)
        setupToggleButton(binding.btnCharge5000, 5000)
        setupToggleButton(binding.btnCharge10000, 10000)
        setupToggleButton(binding.btnCharge50000, 50000) // ✅ 요거 추가!!


        binding.btnChargeConfirm.setOnClickListener {
            if (selectedCoinAmount <= 0) {
                Toast.makeText(requireContext(), "충전 금액을 선택해주세요.", Toast.LENGTH_SHORT).show()
            } else {
                saveDepositRequest(currentUserId, selectedCoinAmount)
            }
        }
    }

    private fun setupToggleButton(button: Button, amount: Int) {
        buttonStates[button] = false

        button.setOnClickListener {
            val isSelected = buttonStates[button] ?: false

            if (isSelected) {
                selectedCoinAmount -= amount
                button.setBackgroundResource(R.drawable.rounded_button_gray)
            } else {
                selectedCoinAmount += amount
                button.setBackgroundResource(R.drawable.rounded_button_orange)
            }

            buttonStates[button] = !isSelected
            updateSelectedAmountText()
        }
    }

    private fun updateSelectedAmountText() {
        if (selectedCoinAmount > 0) {
            binding.selectedAmountText.text = "선택한 금액: %,d코인".format(selectedCoinAmount)
        } else {
            binding.selectedAmountText.text = ""
        }
    }

    private fun updateCurrentCoin() {
        firestore.collection("users").document(currentUserId)
            .get()
            .addOnSuccessListener { document ->
                val coin = document.getLong("coin") ?: 0
                binding.currentCoinText.text = "현재 보유 코인: ${coin}코인"
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "코인 정보를 불러올 수 없습니다.", Toast.LENGTH_SHORT).show()
            }
    }

    private fun saveDepositRequest(userId: String, amount: Int) {
        val depositData = hashMapOf(
            "userId" to userId,
            "amount" to amount,
            "timestamp" to System.currentTimeMillis(),
            "status" to "대기중"
        )

        firestore.collection("depositRequests")
            .add(depositData)
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "입금 요청 완료! 관리자 확인 후 충전됩니다.", Toast.LENGTH_LONG).show()
                parentFragmentManager.popBackStack()
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "입금 요청에 실패했습니다.", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
