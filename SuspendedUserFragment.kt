package com.jirashi.app.admin

import android.os.Bundle
import android.view.*
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import com.jirashi.app.HeaderFragment
import com.jirashi.app.adapter.SuspendedUserAdapter
import com.jirashi.app.databinding.FragmentSuspendedUserBinding
import com.jirashi.app.model.User

class SuspendedUserFragment : Fragment() {

    private var _binding: FragmentSuspendedUserBinding? = null
    private val binding get() = _binding!!

    private val firestore = FirebaseFirestore.getInstance()
    private val suspendedList = mutableListOf<User>()
    private lateinit var adapter: SuspendedUserAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSuspendedUserBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // ✅ 헤더 삽입
        childFragmentManager.beginTransaction()
            .replace(binding.headerFragmentContainer.id, HeaderFragment())
            .commit()

        // ✅ 어댑터 설정
        adapter = SuspendedUserAdapter(suspendedList) { userId, position ->
            unblockUser(userId, position)
        }

        binding.suspendedUserRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.suspendedUserRecyclerView.adapter = adapter

        // ✅ 정지된 유저 목록 불러오기
        loadSuspendedUsers()
    }

    private fun loadSuspendedUsers() {
        firestore.collection("users")
            .whereEqualTo("is_suspended", true)
            .get()
            .addOnSuccessListener { result ->
                suspendedList.clear()
                for (doc in result) {
                    val user = User(
                        id = doc.id,
                        nickname = doc.getString("nickname") ?: "익명"
                    )
                    suspendedList.add(user)
                }
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "정지된 유저 목록 불러오기 실패 😢", Toast.LENGTH_SHORT).show()
            }
    }

    private fun unblockUser(userId: String, position: Int) {
        firestore.collection("users").document(userId)
            .update("is_suspended", false)
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "✅ 활동 정지 해제됨", Toast.LENGTH_SHORT).show()
                adapter.removeAt(position)
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "❌ 해제 실패", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
