package com.jirashi.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.jirashi.app.model.GoodsItem
import com.google.firebase.firestore.FirebaseFirestore
import com.jirashi.app.databinding.ItemGoodsBinding

class GoodsAdapter(
    private var goodsList: List<GoodsItem>,
    private val isAdmin: Boolean,
    private val onEditClick: (GoodsItem) -> Unit,
    private val onDeleteClick: (GoodsItem) -> Unit
) : RecyclerView.Adapter<GoodsAdapter.GoodsViewHolder>() {

    private val db = FirebaseFirestore.getInstance()

    inner class GoodsViewHolder(private val binding: ItemGoodsBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: GoodsItem) {
            val context = binding.root.context

            // 🖼 이미지 + 텍스트 바인딩
            binding.goodsName.text = item.name
            binding.goodsDesc.text = item.description
            binding.goodsPrice.text = "${item.price}원"

            Glide.with(context)
                .load(item.imageUrl)
                .placeholder(R.drawable.ic_launcher_foreground)
                .into(binding.goodsImage)

            // ✏️ 수정, 삭제 버튼 (관리자만 보여줌)
            binding.editButton.visibility = if (isAdmin) View.VISIBLE else View.GONE
            binding.deleteButton.visibility = if (isAdmin) View.VISIBLE else View.GONE

            binding.editButton.setOnClickListener { onEditClick(item) }
            binding.deleteButton.setOnClickListener { onDeleteClick(item) }

            // 🛒 상세 페이지 이동
            binding.root.setOnClickListener {
                val fragment = GoodsDetailFragment.newInstance(item.id)
                (context as? FragmentActivity)?.supportFragmentManager?.beginTransaction()
                    ?.replace(R.id.fragmentContainer, fragment)
                    ?.addToBackStack(null)
                    ?.commit()
            }

            // 📌 길게 눌러서 '찜' 상태 토글
            binding.root.setOnLongClickListener {
                item.isFavorite = !item.isFavorite
                notifyItemChanged(adapterPosition)
                updateFavoriteStatusInFirestore(item)
                Toast.makeText(context, "📌 찜 상태가 변경되었습니다.", Toast.LENGTH_SHORT).show()
                true
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GoodsViewHolder {
        val binding = ItemGoodsBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return GoodsViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GoodsViewHolder, position: Int) {
        holder.bind(goodsList[position])
    }

    override fun getItemCount(): Int = goodsList.size

    /** ✨ 외부에서 데이터 갱신할 때 사용하는 함수 */
    fun updateList(newList: List<GoodsItem>) {
        goodsList = newList
        notifyDataSetChanged()
    }

    /** 🔥 Firestore에 찜 상태 업데이트 */
    private fun updateFavoriteStatusInFirestore(item: GoodsItem) {
        db.collection("goods")
            .document(item.id)
            .update("isFavorite", item.isFavorite)
            .addOnSuccessListener { println("찜 상태 업데이트 성공") }
            .addOnFailureListener { e -> println("찜 상태 업데이트 실패: $e") }
    }
}
