package com.jirashi.app.dialog

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.jirashi.app.databinding.FragmentShareBottomSheetBinding

class ShareBottomSheetDialogFragment(
    private val postId: String,
    private val postTitle: String,
    private val postContent: String
) : BottomSheetDialogFragment() {

    private var _binding: FragmentShareBottomSheetBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentShareBottomSheetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val shareUrl = "https://jirashi.app/post/$postId"

        // 🔗 링크 복사
        binding.btnCopyLink.setOnClickListener {
            val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("게시글 링크", shareUrl))
            Toast.makeText(requireContext(), "링크가 복사되었습니다!", Toast.LENGTH_SHORT).show()
            dismiss()
        }

        // 📤 기본 공유
        binding.btnShareApp.setOnClickListener {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "[지라시 공유] $postTitle")
                putExtra(Intent.EXTRA_TEXT, "$postTitle\n\n$postContent\n\n🔗 $shareUrl")
            }
            startActivity(Intent.createChooser(intent, "앱으로 공유하기"))
            dismiss()
        }

        // 💬 카카오 공유 (추후 연동)
        binding.btnKakaoShare.setOnClickListener {
            Toast.makeText(requireContext(), "카카오 공유는 준비 중입니다!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
