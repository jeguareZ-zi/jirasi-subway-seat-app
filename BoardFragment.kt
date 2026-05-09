package com.jirashi.app

import android.os.Bundle
import android.util.Log
import android.view.*
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.jirashi.app.databinding.FragmentBoardListBinding
import com.jirashi.app.model.BoardItem

class BoardFragment : Fragment() {

    private var _binding: FragmentBoardListBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: BoardAdapter
    private var popularPost: BoardItem? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBoardListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ✅ 헤더 설정
        childFragmentManager.beginTransaction()
            .replace(R.id.headerFragmentContainer, HeaderFragment())
            .commit()

        // ✅ 레이아웃 겹침 방지 테스트
        binding.recyclerView.visibility = View.VISIBLE
        binding.tvEmptyMessage.visibility = View.GONE

        // ✅ 카드 크기 로그
        binding.popularPostCard.post {
            Log.d("🔥 카드뷰 사이즈", "width: ${binding.popularPostCard.width}, height: ${binding.popularPostCard.height}")
        }

        // ✅ 터치 이벤트 로그 테스트
        binding.popularPostCard.setOnTouchListener { _, event ->
            Log.d("🔥🔥🔥 터치됨", "event: ${event.action}")
            false
        }

        // ✅ 인기글 카드 클릭 이벤트
        binding.popularPostCard.setOnClickListener {
            if (popularPost == null) {
                Toast.makeText(requireContext(), "인기글 정보가 아직 로딩되지 않았습니다", Toast.LENGTH_SHORT).show()
                Log.e("🔥 인기글 클릭", "popularPost가 null이야..")
                return@setOnClickListener
            }

            Log.d("🔥 인기글 클릭됨", "post: ${popularPost?.title}")
            navigateToPostDetail(popularPost!!)
        }

        // ✅ 어댑터 설정
        adapter = BoardAdapter { post: BoardItem ->
            navigateToPostDetail(post)
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        // ✅ 글쓰기 버튼
        binding.fabWrite.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, BoardWriteFragment())
                .addToBackStack(null)
                .commit()
        }

        // ✅ 게시글 목록 로드
        fetchBoardItems()
    }

    private fun fetchBoardItems() {
        BoardRepository.fetchPosts { fetchedList ->
            adapter.updateFromFirestore(fetchedList)
            binding.tvEmptyMessage.isVisible = fetchedList.isEmpty()

            // 🔥 인기글 UI 갱신
            val popular = fetchedList.maxByOrNull { it.likeCount + it.commentCount }
            if (popular != null) {
                Log.d("🔥 인기글 확인", "제목: ${popular.title}, 댓글: ${popular.commentCount}, 좋아요: ${popular.likeCount}")
                popularPost = popular
                binding.tvPopularTitle.text = "🔥 오늘의 인기글"
                binding.tvPopularContent.text = popular.title
            } else {
                binding.tvPopularContent.text = "오늘은 인기글이 없어요 🥲"
                popularPost = null
            }
        }
    }

    private fun navigateToPostDetail(post: BoardItem) {
        Log.d("🔥 인기글 이동", "postId: ${post.id}")
        val fragment = PostDetailFragment().apply {
            arguments = Bundle().apply {
                putString("postId", post.id)
                putString("authorId", post.authorId)
                putString("nickname", post.nickname)
                putString("title", post.title)
                putString("content", post.content)
                putLong("timestamp", post.timestamp)
                putInt("likeCount", post.likeCount)
            }
        }
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .addToBackStack(null)
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
