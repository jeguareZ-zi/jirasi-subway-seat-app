package com.jirashi.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.jirashi.app.adapter.RefundListAdapter
import com.jirashi.app.model.RefundRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.jirashi.app.databinding.FragmentAdminRefundListBinding

class AdminRefundListFragment : Fragment() {

    private var _binding: FragmentAdminRefundListBinding? = null
    private val binding get() = _binding!!

    private val firestore = FirebaseFirestore.getInstance()
    private lateinit var adapter: RefundListAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminRefundListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        loadRefundRequests()
    }

    private fun setupRecyclerView() {
        adapter = RefundListAdapter { request -> approveRefund(request) }
        binding.refundRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.refundRecyclerView.adapter = adapter
    }

    private fun loadRefundRequests() {
        firestore.collection("refundRequests")
            .whereEqualTo("status", "pending")
            .get()
            .addOnSuccessListener { result ->
                val requests = result.mapNotNull { doc ->
                    doc.toObject(RefundRequest::class.java).copy(id = doc.id)
                }
                adapter.submitList(requests)
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "불러오기 실패: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun approveRefund(request: RefundRequest) {
        firestore.collection("refundRequests")
            .document(request.id)
            .update("status", "completed")
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "${request.nickname}님의 환불을 승인했습니다.", Toast.LENGTH_SHORT).show()
                loadRefundRequests()
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "승인 실패: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
