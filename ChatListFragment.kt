package com.jirashi.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.jirashi.app.adapter.ChatListAdapter
import com.jirashi.app.databinding.FragmentChatListBinding
import com.jirashi.app.viewmodel.SeatChatViewModel

class ChatListFragment : Fragment() {

    private var _binding: FragmentChatListBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: ChatListAdapter
    private val chatViewModel: SeatChatViewModel by activityViewModels()

    private val userId: String by lazy {
        requireContext().getSharedPreferences("user_prefs", 0)
            .getString("user_id", "anonymous") ?: "anonymous"
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChatListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 🚇 공통 헤더
        childFragmentManager.beginTransaction()
            .replace(R.id.headerFragmentContainer, HeaderFragment())
            .commit()

        // 🥯 일반 유저 차단
        if (userId !in listOf("admin", "devadmin", "master")) {
            Toast.makeText(requireContext(), "🥯 해당 기능은 준비 중입니다!", Toast.LENGTH_SHORT).show()
            parentFragmentManager.popBackStack()
            return
        }

        setupRecyclerView()
        observeChatRooms()
    }

    private fun setupRecyclerView() {
        adapter = ChatListAdapter { chatRoom ->
            val chatFragment = SeatSellChatFragment.newInstance(
                seatId = chatRoom.id,
                seatOwnerId = chatRoom.ownerId,
                seatTitle = chatRoom.name,
                stationCount = chatRoom.stationCount
            )
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, chatFragment)
                .addToBackStack(null)
                .commit()
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter
    }

    private fun observeChatRooms() {
        chatViewModel.chatRooms.observe(viewLifecycleOwner) { chatRooms ->
            adapter.submitList(chatRooms)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
