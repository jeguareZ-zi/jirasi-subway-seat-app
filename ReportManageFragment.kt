package com.jirashi.app.admin

import android.os.Bundle
import android.view.*
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import com.jirashi.app.adapter.ReportAdapter
import com.jirashi.app.databinding.FragmentReportManageBinding
import com.jirashi.app.model.ReportItem
import com.jirashi.app.HeaderFragment
import com.jirashi.app.R
import com.jirashi.app.PostDetailFragment
import com.jirashi.app.admin.SuspendedUserManageFragment

class ReportManageFragment : Fragment() {

    private var _binding: FragmentReportManageBinding? = null
    private val binding get() = _binding!!

    private val firestore = FirebaseFirestore.getInstance()
    private val reportList = mutableListOf<ReportItem>()
    private lateinit var adapter: ReportAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReportManageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // 🚇 공통 헤더
        childFragmentManager.beginTransaction()
            .replace(R.id.headerFragmentContainer, HeaderFragment())
            .commit()

        // ✅ 어댑터 초기화: 정지 + 글보기 연결
        adapter = ReportAdapter(
            reportList,
            onSuspendClick = { userId, position -> toggleUserSuspension(userId, position) },
            onPostClick = { postId -> navigateToPostDetail(postId) }
        )

        binding.reportRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.reportRecyclerView.adapter = adapter

        // ✅ 정지 유저 관리 버튼
        binding.btnGoToSuspendedList.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, SuspendedUserManageFragment())
                .addToBackStack(null)
                .commit()
        }

        loadReports()
    }

    private fun loadReports() {
        firestore.collection("reports")
            .orderBy("reportedAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { result ->
                reportList.clear()
                for (doc in result) {
                    val item = doc.toObject(ReportItem::class.java)
                    item.documentId = doc.id // 🔑 삭제용 ID 저장
                    reportList.add(item)
                }
                adapter.notifyDataSetChanged()
            }
    }

    // ✅ 유저 활동 정지 + 카드 삭제
    private fun toggleUserSuspension(userId: String, position: Int) {
        val userRef = firestore.collection("users").document(userId)

        userRef.get().addOnSuccessListener { doc ->
            val isSuspended = doc.getBoolean("is_suspended") == true
            if (!isSuspended) {
                userRef.update("is_suspended", true)
                    .addOnSuccessListener {
                        deleteReportCard(position)
                        Toast.makeText(requireContext(), "🚫 유저 활동 정지 완료", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(requireContext(), "❌ 정지 실패", Toast.LENGTH_SHORT).show()
                    }
            } else {
                Toast.makeText(requireContext(), "이미 정지된 유저입니다", Toast.LENGTH_SHORT).show()
            }
        }.addOnFailureListener {
            Toast.makeText(requireContext(), "❌ 유저 정보 조회 실패", Toast.LENGTH_SHORT).show()
        }
    }

    // ✅ 카드 삭제 처리
    private fun deleteReportCard(position: Int) {
        val item = reportList[position]
        val docId = item.documentId ?: return

        firestore.collection("reports").document(docId)
            .delete()
            .addOnSuccessListener {
                reportList.removeAt(position)
                adapter.notifyItemRemoved(position)
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "삭제 실패ㅠㅠ", Toast.LENGTH_SHORT).show()
            }
    }

    // ✅ 게시글 상세 이동
    private fun navigateToPostDetail(postId: String) {
        val fragment = PostDetailFragment().apply {
            arguments = Bundle().apply {
                putString("postId", postId)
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
