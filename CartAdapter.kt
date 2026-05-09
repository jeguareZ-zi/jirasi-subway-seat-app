package com.jirashi.app

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.jirashi.app.model.GoodsItem
import com.google.firebase.firestore.FirebaseFirestore
import com.jirashi.app.databinding.ItemCartGoodsBinding
import java.text.DecimalFormat

class CartAdapter(
    private val cartList: MutableList<GoodsItem>,
    private val userId: String, // 로그인된 사용자 ID 받아옴
    private val onTotalChanged: (Int) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    private val firestore = FirebaseFirestore.getInstance()
    private val cartCollectionRef = firestore.collection("cart") // 🔥 Firestore cart 컬렉션

    inner class CartViewHolder(private val binding: ItemCartGoodsBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: GoodsItem) = with(binding) {
            // 🖼 이미지, 텍스트 바인딩
            cartGoodsImage.setImageResource(item.imageResId)
            cartGoodsName.text = item.name
            cartGoodsDesc.text = item.description

            val formattedPrice = DecimalFormat("#,###").format(item.price)
            cartGoodsPrice.text = "$formattedPrice 원"
            cartQuantity.text = item.quantity.toString()

            // ➕ 수량 증가
            btnCartPlus.setOnClickListener {
                item.quantity++
                cartQuantity.text = item.quantity.toString()
                notifyItemChanged(adapterPosition)
                updateCartInFirebase(item)
                updateTotalPrice()
            }

            // ➖ 수량 감소
            btnCartMinus.setOnClickListener {
                if (item.quantity > 1) {
                    item.quantity--
                    cartQuantity.text = item.quantity.toString()
                    notifyItemChanged(adapterPosition)
                    updateCartInFirebase(item)
                    updateTotalPrice()
                } else {
                    Toast.makeText(root.context, "최소 수량은 1개입니다.", Toast.LENGTH_SHORT).show()
                }
            }

            // 🗑️ 삭제
            btnCartDelete.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    val removedItem = cartList.removeAt(position)
                    notifyItemRemoved(position)
                    deleteCartItemFromFirebase(removedItem)
                    updateTotalPrice()
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemCartGoodsBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CartViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(cartList[position])
    }

    override fun getItemCount(): Int = cartList.size

    // 🛒 장바구니 전체 가격 계산
    fun getTotalPrice(): Int {
        return cartList.sumOf { item -> item.price * item.quantity }
    }

    private fun updateTotalPrice() {
        onTotalChanged(getTotalPrice())
    }

    // 🛒 Firestore에서 장바구니 데이터 가져오기
    fun fetchCartData() {
        cartCollectionRef.document(userId).collection("items")
            .addSnapshotListener { snapshot, exception ->
                if (exception != null) {
                    return@addSnapshotListener
                }

                val updatedList = snapshot?.toObjects(GoodsItem::class.java) ?: emptyList()
                cartList.clear()
                cartList.addAll(updatedList)
                notifyDataSetChanged()
                updateTotalPrice()
            }
    }

    // ➕ 수량 업데이트 → Firestore에 저장
    private fun updateCartInFirebase(item: GoodsItem) {
        cartCollectionRef.document(userId)
            .collection("items")
            .document(item.id)
            .set(item)
            .addOnSuccessListener {
                // 성공
            }
            .addOnFailureListener {
                // 실패
            }
    }
    // 🆕 새로운 장바구니 리스트로 교체하는 함수
    fun updateList(newList: List<GoodsItem>) {
        cartList.clear()
        cartList.addAll(newList)
        notifyDataSetChanged()
        updateTotalPrice()
    }

    // 🗑️ 아이템 삭제 → Firestore에서도 삭제
    private fun deleteCartItemFromFirebase(item: GoodsItem) {
        cartCollectionRef.document(userId)
            .collection("items")
            .document(item.id)
            .delete()
            .addOnSuccessListener {
                // 성공
            }
            .addOnFailureListener {
                // 실패
            }
    }
}
