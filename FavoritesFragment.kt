package com.jirashi.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.jirashi.app.model.GoodsItem
import com.google.firebase.firestore.FirebaseFirestore
import com.jirashi.app.databinding.FragmentFavoritesBinding

class FavoritesFragment : Fragment() {

    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: GoodsAdapter
    private val db = FirebaseFirestore.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFavoritesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 🚇 헤더 프래그먼트 추가
        childFragmentManager.beginTransaction()
            .replace(R.id.headerFragmentContainer, HeaderFragment())
            .commit()

        adapter = GoodsAdapter(
            goodsList = emptyList(),
            isAdmin = false,
            onEditClick = {},
            onDeleteClick = {}
        )

        binding.favoriteRecyclerView.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.favoriteRecyclerView.adapter = adapter

        loadFavoriteItems()
    }

    /** Firestore에서 찜한 아이템 불러오기 */
    private fun loadFavoriteItems() {
        db.collection("goods")
            .whereEqualTo("isFavorite", true)
            .get()
            .addOnSuccessListener { result ->
                val favoriteItems = result.map { document ->
                    document.toObject(GoodsItem::class.java)
                }
                adapter.updateList(favoriteItems) // ✅ 여기 포인트
            }
            .addOnFailureListener { exception ->
                exception.printStackTrace()
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
