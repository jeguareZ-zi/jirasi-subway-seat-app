package com.jirashi.app.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.jirashi.app.HeaderFragment
import com.jirashi.app.R
import com.jirashi.app.databinding.FragmentAdminCoinLogBinding
import java.text.SimpleDateFormat
import java.util.*

class AdminCoinLogFragment : Fragment() {

    private var _binding: FragmentAdminCoinLogBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: CoinLogAdapter
    private val logList = mutableListOf<CoinLog>()
    private var listenerRegistration: ListenerRegistration? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminCoinLogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 헤더 붙이기
        childFragmentManager.beginTransaction()
            .replace(R.id.headerFragmentContainer, HeaderFragment())
            .commit()

        adapter = CoinLogAdapter(logList)
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        listenToCoinLogs()
    }

    private fun listenToCoinLogs() {
        listenerRegistration = FirebaseFirestore.getInstance().collection("coin_logs")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(100)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Toast.makeText(requireContext(), "코인 로그 실시간 수신 실패: ${error.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    logList.clear()
                    for (doc in snapshot.documents) {
                        val adminId = doc.getString("adminId") ?: continue
                        val targetUserId = doc.getString("targetUserId") ?: continue
                        val coin = doc.getLong("amount")?.toInt() ?: continue
                        val timestamp = doc.getLong("timestamp") ?: continue
                        logList.add(CoinLog(adminId, targetUserId, coin, timestamp))
                    }

                    binding.emptyLogText.visibility = if (logList.isEmpty()) View.VISIBLE else View.GONE
                    adapter.notifyDataSetChanged()
                }
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        listenerRegistration?.remove()
        _binding = null
    }

    data class CoinLog(
        val adminId: String,
        val targetUserId: String,
        val coin: Int,
        val timestamp: Long
    )

    class CoinLogAdapter(private val items: List<CoinLog>) : RecyclerView.Adapter<CoinLogAdapter.ViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_coin_log, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.bind(items[position])
        }

        override fun getItemCount(): Int = items.size

        class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val textFromAdmin: TextView = itemView.findViewById(R.id.textFromAdmin)
            private val textToUser: TextView = itemView.findViewById(R.id.textToUser)
            private val textAmount: TextView = itemView.findViewById(R.id.textAmount)
            private val textTimestamp: TextView = itemView.findViewById(R.id.textTimestamp)

            fun bind(log: CoinLog) {
                val date = Date(log.timestamp)
                val formatted = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(date)

                textFromAdmin.text = "👤 관리자: ${log.adminId}"
                textToUser.text = "👥 유저: ${log.targetUserId}"
                textAmount.text = "💰 ${log.coin} 코인"
                textTimestamp.text = "🕒 $formatted"
            }
        }
    }
}
