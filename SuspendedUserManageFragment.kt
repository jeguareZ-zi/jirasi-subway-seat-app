package com.jirashi.app.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import com.jirashi.app.HeaderFragment
import com.jirashi.app.adapter.SuspendedUserAdapter
import com.jirashi.app.databinding.FragmentSuspendedUserBinding
import com.jirashi.app.model.User

class SuspendedUserManageFragment : Fragment() {

    private var _binding: FragmentSuspendedUserBinding? = null
    private val binding get() = _binding!!

    private val firestore = FirebaseFirestore.getInstance()
    private val userList = mutableListOf<User>()
    private lateinit var adapter: SuspendedUserAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSuspendedUserBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        childFragmentManager.beginTransaction()
            .replace(binding.headerFragmentContainer.id, HeaderFragment())
            .commit()

        adapter = SuspendedUserAdapter(userList) { uid, position ->
            unSuspendUser(uid, position)
        }

        binding.suspendedUserRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.suspendedUserRecyclerView.adapter = adapter

        loadSuspendedUsers()
    }

    private fun loadSuspendedUsers() {
        firestore.collection("users")
            .whereEqualTo("is_suspended", true)
            .get()
            .addOnSuccessListener { result ->
                userList.clear()
                for (doc in result) {
                    val id = doc.id
                    val nickname = doc.getString("nickname") ?: "익명"
                    userList.add(User(id, nickname))
                }
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "불러오기 실패", Toast.LENGTH_SHORT).show()
            }
    }

    private fun unSuspendUser(uid: String, position: Int) {
        firestore.collection("users").document(uid)
            .update("is_suspended", false)
            .addOnSuccessListener {
                adapter.removeAt(position)
                Toast.makeText(requireContext(), "정지 해제 완료", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "해제 실패", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
