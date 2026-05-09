package com.jirashi.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.jirashi.app.model.GoodsItem
import com.google.firebase.firestore.FirebaseFirestore
import com.bumptech.glide.Glide
import com.jirashi.app.databinding.FragmentGoodsDetailBinding

class GoodsDetailFragment : Fragment() {

    private var _binding: FragmentGoodsDetailBinding? = null
    private val binding get() = _binding!!

    private var quantity = 1
    private var unitPrice = 0
    private var isFavorite = false
    private var isInCart = false

    private lateinit var currentGoods: GoodsItem
    private val db = FirebaseFirestore.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGoodsDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 🚇 공통 헤더 추가
        childFragmentManager.beginTransaction()
            .replace(R.id.headerFragmentContainer, HeaderFragment())
            .commit()

        val goodsId = arguments?.getString("goodsId")
        if (goodsId != null) {
            loadGoodsDataFromFirestore(goodsId)
        }

        // ➕ 수량 증가
        binding.btnIncrease.setOnClickListener {
            quantity++
            updateQuantity()
            updateTotalPrice()
        }

        // ➖ 수량 감소
        binding.btnDecrease.setOnClickListener {
            if (quantity > 1) {
                quantity--
                updateQuantity()
                updateTotalPrice()
            }
        }

        // ❤️ 찜 토글
        binding.btnFavorite.setOnClickListener {
            isFavorite = !isFavorite
            currentGoods.isFavorite = isFavorite
            saveGoodsToFirestore(currentGoods)

            Toast.makeText(
                requireContext(),
                if (isFavorite) "찜 목록에 추가됐어요!" else "찜 목록에서 제거됐어요!",
                Toast.LENGTH_SHORT
            ).show()
        }

        // 🛒 장바구니 담기
        binding.btnAddCart.setOnClickListener {
            isInCart = true
            currentGoods.inCart = true
            currentGoods.quantity = quantity
            saveGoodsToFirestore(currentGoods)

            Toast.makeText(requireContext(), "🛒 ${quantity}개 장바구니에 담았습니다!", Toast.LENGTH_SHORT).show()
        }

        // 💳 구매하기 (구매 로직은 추후 연결)
        binding.buyButton.setOnClickListener {
            val totalPrice = unitPrice * quantity
            Toast.makeText(requireContext(), "₩${totalPrice} 결제 준비 중!", Toast.LENGTH_SHORT).show()
        }
    }

    /** 🔥 수량 표시 업데이트 */
    private fun updateQuantity() {
        binding.tvQuantity.text = quantity.toString()
    }

    /** 🔥 총 가격 표시 업데이트 */
    private fun updateTotalPrice() {
        binding.tvTotalPrice.text = "총 금액: ₩${unitPrice * quantity}"
    }

    /** 🔥 Firestore에서 굿즈 데이터 불러오기 */
    private fun loadGoodsDataFromFirestore(goodsId: String) {
        db.collection("goods").document(goodsId)
            .get()
            .addOnSuccessListener { document ->
                document?.let {
                    val item = GoodsItem(
                        id = it.id,
                        name = it.getString("name") ?: "",
                        description = it.getString("description") ?: "",
                        price = it.getLong("price")?.toInt() ?: 0,
                        imageUrl = it.getString("imageUrl") ?: "",
                        isFavorite = it.getBoolean("isFavorite") ?: false,
                        inCart = it.getBoolean("inCart") ?: false,
                        quantity = it.getLong("quantity")?.toInt() ?: 1
                    )
                    currentGoods = item

                    // UI 바인딩
                    binding.detailName.text = item.name
                    binding.detailDescription.text = item.description
                    binding.detailPrice.text = item.price.toString()
                    unitPrice = item.price
                    quantity = item.quantity.takeIf { q -> q > 0 } ?: 1
                    isFavorite = item.isFavorite
                    isInCart = item.inCart

                    updateQuantity()
                    updateTotalPrice()

                    // 이미지 로딩
                    Glide.with(requireContext())
                        .load(item.imageUrl)
                        .placeholder(R.drawable.ic_launcher_foreground)
                        .into(binding.detailImage)
                }
            }
            .addOnFailureListener { e ->
                println("Error loading goods data: $e")
            }
    }

    /** 🔥 Firestore에 굿즈 데이터 업데이트 */
    private fun saveGoodsToFirestore(item: GoodsItem) {
        val goodsRef = db.collection("goods").document(item.id)

        goodsRef.set(
            hashMapOf(
                "name" to item.name,
                "description" to item.description,
                "price" to item.price,
                "imageUrl" to item.imageUrl,
                "isFavorite" to item.isFavorite,
                "inCart" to item.inCart,
                "quantity" to item.quantity
            )
        ).addOnSuccessListener {
            println("Goods data successfully updated!")
        }.addOnFailureListener { e ->
            println("Error updating goods data: $e")
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(goodsId: String): GoodsDetailFragment {
            val fragment = GoodsDetailFragment()
            val bundle = Bundle().apply {
                putString("goodsId", goodsId)
            }
            fragment.arguments = bundle
            return fragment
        }
    }
}
