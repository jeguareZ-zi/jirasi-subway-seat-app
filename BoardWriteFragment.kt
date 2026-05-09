package com.jirashi.app

import android.os.Bundle
import android.view.*
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.jirashi.app.databinding.FragmentBoardWriteBinding
import com.jirashi.app.model.BoardItem
import com.jirashi.app.util.FirebaseUtil
import java.util.*

class BoardWriteFragment : Fragment() {

    private var _binding: FragmentBoardWriteBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBoardWriteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        childFragmentManager.beginTransaction()
            .replace(R.id.headerFragmentContainer, HeaderFragment())
            .commit()

        binding.btnSave.setOnClickListener {
            val title = binding.editTitle.text.toString().trim()
            val content = binding.editContent.text.toString().trim()

            if (title.isEmpty() || content.isEmpty()) {
                Toast.makeText(requireContext(), "제목과 내용을 입력해주세요", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val currentUser = FirebaseAuth.getInstance().currentUser
            val uid = currentUser?.uid ?: ""
            val nickname = FirebaseUtil.currentUser?.nickname ?: "익명"

            val post = BoardItem(
                id = UUID.randomUUID().toString(),
                title = title,
                content = content,
                authorId = uid,
                nickname = nickname,
                timestamp = System.currentTimeMillis(),
                commentCount = 0
            )

            BoardRepository.addPost(post) { success ->
                if (success) {
                    Toast.makeText(requireContext(), "게시글이 등록되었습니다", Toast.LENGTH_SHORT).show()
                    parentFragmentManager.popBackStack()
                } else {
                    Toast.makeText(requireContext(), "등록 실패", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
