package com.jirashi.app

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.jirashi.app.databinding.FragmentShopBinding
import com.jirashi.app.model.GoodsItem

class GoodsMarketFragment : Fragment() {

    private var _binding: FragmentShopBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: GoodsAdapter
    private lateinit var goodsViewModel: GoodsViewModel
    private var isAdmin: Boolean = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentShopBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupHeader()
        loadUserRole()
        setupRecyclerView()
        setupViewModel()
        setupRegisterButton()
    }

    private fun setupHeader() {
        childFragmentManager.beginTransaction()
            .replace(R.id.headerFragmentContainer, HeaderFragment())
            .commit()
    }

    private fun loadUserRole() {
        val prefs = requireContext().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        isAdmin = prefs.getBoolean("is_admin", false)
        Log.d("GoodsMarketFragment", "isAdmin = $isAdmin")
    }

    private fun setupRecyclerView() {
        adapter = GoodsAdapter(
            goodsList = emptyList(),
            isAdmin = isAdmin,
            onEditClick = { goodsItem -> goToEditGoods(goodsItem) },
            onDeleteClick = { goodsItem -> confirmDeleteGoods(goodsItem) }
        )
        binding.goodsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.goodsRecyclerView.adapter = adapter
    }

    private fun setupViewModel() {
        goodsViewModel = ViewModelProvider(requireActivity())[GoodsViewModel::class.java]

        // ViewModel에서 goodsList 감시
        goodsViewModel.goodsList.observe(viewLifecycleOwner) { goods ->
            adapter.updateList(goods)
        }
    }

    private fun setupRegisterButton() {
        binding.btnRegisterGoods.visibility = if (isAdmin) View.VISIBLE else View.GONE

        binding.btnRegisterGoods.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, GoodsRegisterFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    private fun goToEditGoods(item: GoodsItem) {
        val fragment = GoodsRegisterFragment.newInstance(item)
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .addToBackStack(null)
            .commit()
    }

    private fun confirmDeleteGoods(item: GoodsItem) {
        AlertDialog.Builder(requireContext())
            .setTitle("굿즈 삭제")
            .setMessage("정말 이 굿즈를 삭제하시겠습니까?")
            .setPositiveButton("삭제") { _, _ ->
                goodsViewModel.deleteGoods(item.id)
                Toast.makeText(requireContext(), "굿즈가 삭제되었습니다.", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("취소", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
