package com.jirashi.app.share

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

class ShareBottomSheetFragment(
    private val postId: String,
    private val postTitle: String
) : BottomSheetDialogFragment() {

    private var _binding: FragmentShareBottomSheetBinding? = null
    private val binding get() = _binding!!

    private val shareUrl: String
        get() = "https://jirashi.app/post/$postId"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentShareBottomSheetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val shareText = "📢 $postTitle\n\n$shareUrl"

        // 🔗 링크 복사
        binding.btnCopyLink.setOnClickListener {
            val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("게시글 링크", shareText)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(requireContext(), "📋 링크가 복사되었어요!", Toast.LENGTH_SHORT).show()
            dismiss()
        }

        // 📤 시스템 공유
        binding.btnShareApp.setOnClickListener {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "지하철 이야기 공유")
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            startActivity(Intent.createChooser(intent, "앱으로 공유하기"))
            dismiss()
        }

        // 💬 카카오 공유
        binding.btnKakaoShare.setOnClickListener {
            Toast.makeText(requireContext(), "카카오 공유는 준비 중이에요!", Toast.LENGTH_SHORT).show()
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
