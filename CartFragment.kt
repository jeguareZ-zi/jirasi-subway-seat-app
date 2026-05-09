package com.jirashi.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.jirashi.app.model.GoodsItem
import com.google.firebase.firestore.FirebaseFirestore
import com.jirashi.app.databinding.FragmentCartBinding
import java.text.DecimalFormat

class CartFragment : Fragment() {

    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!

    private lateinit var cartAdapter: CartAdapter
    private val firestore = FirebaseFirestore.getInstance()

    private val userId: String by lazy {
        requireContext().getSharedPreferences("user_prefs", 0)
            .getString("user_id", "anonymous") ?: "anonymous"
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 🚇 공통 헤더 삽입
        childFragmentManager.beginTransaction()
            .replace(R.id.headerFragmentContainer, HeaderFragment())
            .commit()

        setupRecyclerView()
        fetchCartItemsFromFirebase()

        // 🛒 결제 버튼 클릭
        binding.checkoutButton.setOnClickListener {
            if (cartAdapter.itemCount == 0) {
                Toast.makeText(requireContext(), "장바구니가 비어있어요!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "결제 기능은 아직 준비 중이에요!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupRecyclerView() {
        cartAdapter = CartAdapter(mutableListOf(), userId) { updateTotalPrice() }
        binding.cartRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.cartRecyclerView.adapter = cartAdapter
    }

    // 🔥 Firestore에서 실시간 장바구니 데이터 가져오기
    private fun fetchCartItemsFromFirebase() {
        firestore.collection("cart").document(userId).collection("items")
            .addSnapshotListener { snapshot, exception ->
                if (exception != null) {
                    Toast.makeText(requireContext(), "장바구니를 불러오는 데 실패했습니다.", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                val cartItems = snapshot?.toObjects(GoodsItem::class.java) ?: emptyList()
                cartAdapter.updateList(cartItems) // 🔥 여기!
                updateTotalPrice()
            }
    }

    // 🧮 총 결제 금액 업데이트
    private fun updateTotalPrice() {
        val total = cartAdapter.getTotalPrice()
        binding.totalPriceText.text = "총 결제 금액: ₩${DecimalFormat("#,###").format(total)}"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
