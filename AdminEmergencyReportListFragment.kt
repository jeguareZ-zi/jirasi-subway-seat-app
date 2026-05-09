package com.jirashi.app.admin

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.jirashi.app.R
import com.jirashi.app.adapter.EmergencyReportAdapter
import com.jirashi.app.model.EmergencyReport
import com.jirashi.app.HeaderFragment

class AdminEmergencyReportListFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: EmergencyReportAdapter
    private val reportList = mutableListOf<EmergencyReport>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_admin_emergency_reports, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ✅ 헤더 프래그먼트 삽입
        childFragmentManager.beginTransaction()
            .replace(R.id.headerFragmentContainer, HeaderFragment())
            .commit()

        // ✅ 리사이클러뷰 초기화
        recyclerView = view.findViewById(R.id.recyclerEmergencyReports)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        adapter = EmergencyReportAdapter(reportList)
        recyclerView.adapter = adapter

        // ✅ Firestore 데이터 로드
        loadReports()
    }

    private fun loadReports() {
        FirebaseFirestore.getInstance()
            .collection("emergencyReports")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { result ->
                reportList.clear()
                for (doc in result) {
                    val item = EmergencyReport(
                        situation = doc.getString("situation") ?: "알 수 없음",
                        content = doc.getString("content") ?: "",
                        location = doc.getString("location") ?: "",
                        timestamp = doc.getTimestamp("timestamp")
                    )
                    reportList.add(item)
                }
                adapter.notifyDataSetChanged()
            }
    }
}
