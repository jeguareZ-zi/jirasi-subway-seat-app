package com.jirashi.app

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.jirashi.app.model.Donation

class SupportHistoryFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: DonationAdapter
    private val donationList = mutableListOf<Donation>()
    private val firestore = FirebaseFirestore.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_support_history, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ✅ 헤더 프래그먼트 삽입
        childFragmentManager.beginTransaction()
            .replace(R.id.headerFragmentContainer, HeaderFragment())
            .commit()

        recyclerView = view.findViewById(R.id.donationRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        adapter = DonationAdapter(donationList)
        recyclerView.adapter = adapter

        loadDonations()
    }

    private fun loadDonations() {
        firestore.collection("donations")
            .orderBy("timestamp")
            .get()
            .addOnSuccessListener { result ->
                donationList.clear()
                for (doc in result) {
                    val donation = Donation(
                        nickname = doc.getString("nickname") ?: "익명",
                        amount = doc.getLong("amount")?.toInt() ?: 0,
                        message = doc.getString("message") ?: "",
                        timestamp = doc.getLong("timestamp") ?: 0L
                    )
                    donationList.add(donation)
                }
                adapter.notifyDataSetChanged()
            }
    }
}
