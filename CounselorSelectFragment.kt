package com.jirashi.app

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class CounselorSelectFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: CounselorAdapter
    private val counselorList = mutableListOf<Counselor>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_counselor_select, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 🚇 공통 헤더 프래그먼트 삽입
        childFragmentManager.beginTransaction()
            .replace(R.id.headerFragmentContainer, HeaderFragment())
            .commit()

        recyclerView = view.findViewById(R.id.counselorRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        adapter = CounselorAdapter(counselorList) {
            val intent = Intent(requireContext(), FortuneChatActivity::class.java)
            startActivity(intent)
        }
        recyclerView.adapter = adapter

        loadCounselors()
    }

    /** 상담사 목록 Firestore에서 로드 */
    private fun loadCounselors() {
        val db = FirebaseFirestore.getInstance()
        db.collection("counselors")
            .get()
            .addOnSuccessListener { result ->
                counselorList.clear()
                for (doc in result) {
                    counselorList.add(
                        Counselor(
                            name = doc.getString("name") ?: "",
                            specialty = doc.getString("specialty") ?: "",
                            description = doc.getString("description") ?: "",
                            imageUrl = doc.getString("imageUrl") ?: ""
                        )
                    )
                }
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                it.printStackTrace()
            }
    }
}
