package com.jirashi.app

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.google.firebase.auth.FirebaseAuth
import com.jirashi.app.ui.EmergencyReportFragment  // ← Fragment 위치에 맞게 import

class HeaderFragment : Fragment() {

    private lateinit var menuButton: ImageButton
    private lateinit var supportButton: TextView
    private lateinit var titleText: TextView
    private lateinit var menuLogin: TextView
    private lateinit var menuLogout: TextView
    private lateinit var menuMypage: TextView
    private lateinit var menuContainer: LinearLayout
    private lateinit var menuHowToUse: Button
    private lateinit var menuEmergency: Button  // ✅ 추가

    private val userViewModel: UserViewModel by activityViewModels()
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        Log.d("HeaderFragment", "✅ 헤더 프래그먼트 onCreateView 호출됨!")
        return inflater.inflate(R.layout.layout_header, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews(view)
        setupListeners()
        observeLoginState()
    }

    private fun initViews(view: View) {
        menuButton = view.findViewById(R.id.menuButton)
        supportButton = view.findViewById(R.id.supportButton)
        titleText = view.findViewById(R.id.titleText)
        menuContainer = view.findViewById(R.id.menuContainer)
        menuLogin = view.findViewById(R.id.menuLogin)
        menuLogout = view.findViewById(R.id.menuLogout)
        menuMypage = view.findViewById(R.id.menuMypage)
        menuHowToUse = view.findViewById(R.id.menuHowToUse)
        menuEmergency = view.findViewById(R.id.menuEmergency)  // ✅ 추가
    }

    private fun setupListeners() {
        menuButton.setOnClickListener { toggleMenu() }

        supportButton.setOnClickListener {
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, SupportFragment())
                .addToBackStack(null)
                .commit()
            hideMenu()
        }

        menuLogin.setOnClickListener {
            startActivity(Intent(requireContext(), LoginActivity::class.java))
            hideMenu()
        }

        menuLogout.setOnClickListener {
            auth.signOut()
            userViewModel.logout()
            Toast.makeText(requireContext(), "로그아웃 되었습니다.", Toast.LENGTH_SHORT).show()
            hideMenu()
            activity?.recreate()
        }

        menuMypage.setOnClickListener {
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, MyPageFragment())
                .addToBackStack(null)
                .commit()
            hideMenu()
        }

        menuHowToUse.setOnClickListener {
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, HowToUseFragment())
                .addToBackStack(null)
                .commit()
            hideMenu()
        }

        // ✅ 긴급신고 이동 연결
        menuEmergency.setOnClickListener {
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, EmergencyReportFragment())
                .addToBackStack(null)
                .commit()
            hideMenu()
        }
    }

    private fun toggleMenu() {
        menuContainer.visibility =
            if (menuContainer.visibility == View.VISIBLE) View.GONE else View.VISIBLE
    }

    private fun hideMenu() {
        menuContainer.visibility = View.GONE
    }

    private fun observeLoginState() {
        userViewModel.isLoggedIn.observe(viewLifecycleOwner) { loggedIn ->
            menuLogin.visibility = if (loggedIn) View.GONE else View.VISIBLE
            menuLogout.visibility = if (loggedIn) View.VISIBLE else View.GONE
            menuMypage.visibility = if (loggedIn) View.VISIBLE else View.GONE
            supportButton.visibility = if (loggedIn) View.VISIBLE else View.GONE
        }
    }

    override fun onResume() {
        super.onResume()
        userViewModel.setLoginState(auth.currentUser != null)
    }
}
