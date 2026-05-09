package com.jirashi.app

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.jirashi.app.databinding.FragmentBoardListBinding
import com.jirashi.app.model.BoardItem

class BoardListFragment : Fragment() {

    private var _binding: FragmentBoardListBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: BoardAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBoardListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        childFragmentManager.beginTransaction()
            .replace(R.id.headerFragmentContainer, HeaderFragment())
            .commit()

        adapter = BoardAdapter { post: BoardItem ->
            val fragment = PostDetailFragment().apply {
                arguments = Bundle().apply {
                    putString("postId", post.id)
                    putString("authorId", post.authorId)
                    putString("nickname", post.nickname)
                    putString("title", post.title)
                    putString("content", post.content)
                    putLong("timestamp", post.timestamp)
                }
            }
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .addToBackStack(null)
                .commit()
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        binding.fabWrite.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, BoardWriteFragment())
                .addToBackStack(null)
                .commit()
        }

        fetchBoardItems()
    }

    private fun fetchBoardItems() {
        BoardRepository.fetchPosts { fetchedList ->
            adapter.updateFromFirestore(fetchedList)
            binding.tvEmptyMessage.visibility = if (fetchedList.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
