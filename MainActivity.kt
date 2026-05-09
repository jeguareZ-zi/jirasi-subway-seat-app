package com.jirashi.app

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import android.content.pm.PackageManager
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import com.jirashi.app.databinding.ActivityMainBinding
import com.jirashi.app.model.BoardItem
import com.jirashi.app.model.Comment
import com.jirashi.app.model.GoodsItem
import com.jirashi.app.util.FirebaseUtil

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var firestore: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var userViewModel: UserViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firestore = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()
        userViewModel = ViewModelProvider(this)[UserViewModel::class.java]

        // ✅ 유저 정보 로드
        FirebaseUtil.fetchCurrentUser {
            Log.d("FirebaseUtil", "✅ 유저 정보 로드 완료: ${FirebaseUtil.currentUser?.nickname}")
        }

        // ✅ 알림 권한 요청 (TIRAMISU 이상)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    1001
                )
            }
        }

        // ✅ FCM 토큰 출력
        FirebaseMessaging.getInstance().token.addOnCompleteListener {
            if (it.isSuccessful) {
                Log.d("FCM", "🔥 아이디템 토큰: ${it.result}")
            } else {
                Log.e("FCM", "❌ 토큰 가져오기 실패", it.exception)
            }
        }

        // ✅ FCM 토픽 구독
        subscribeToTopicWithLog("all")
        subscribeToTopicWithLog("seat")
        subscribeToTopicWithLog("shop")
        subscribeToTopicWithLog("location")
        subscribeToTopicWithLog("board")

        // ✅ intent 로 바로 특정 탭으로 이동
        val target = intent.getStringExtra("target")
        if (target != null) {
            when (target) {
                "seat" -> loadFragment(SeatMarketFragment())
                "location" -> loadFragment(LocationFragment())
                "shop" -> loadFragment(GoodsMarketFragment())
                "board" -> loadFragment(BoardFragment()) // ✅ 수정됨
                else -> loadFragment(HomeFragment())
            }
        } else {
            if (savedInstanceState == null) {
                loadFragment(HomeFragment())
            }
        }

        setupBottomNavigation()
        loadGoodsData()
    }

    private fun subscribeToTopicWithLog(topic: String) {
        FirebaseMessaging.getInstance().subscribeToTopic(topic)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    Log.d("FCM", "✅ [$topic] 토픽 구독 성공")
                } else {
                    Log.e("FCM", "❌ [$topic] 토픽 구독 실패", it.exception)
                }
            }
    }

    private fun checkLogin() {
        if (auth.currentUser == null) {
            Toast.makeText(this, "로그인이 필요합니다.", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun loadGoodsData() {
        firestore.collection("goods")
            .get()
            .addOnSuccessListener { result ->
                val loadedGoodsList = mutableListOf<GoodsItem>()
                for (document in result) {
                    val goods = document.toObject(GoodsItem::class.java)
                    loadedGoodsList.add(goods)
                }
                goodsList = loadedGoodsList
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "굿즈 로딩 실패: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigationView.setOnItemSelectedListener { item ->
            val requiresLogin = item.itemId != R.id.nav_home
            val user = auth.currentUser

            if (requiresLogin && user == null) {
                Toast.makeText(this, "로그인이 필요합니다.", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, LoginActivity::class.java))
                return@setOnItemSelectedListener false
            }

            val fragment: Fragment = when (item.itemId) {
                R.id.nav_home -> HomeFragment()
                R.id.nav_board -> BoardFragment() // ✅ 여기 수정됨
                R.id.nav_seat -> SeatMarketFragment()
                R.id.nav_location -> LocationFragment()
                R.id.nav_shop -> GoodsMarketFragment()
                else -> HomeFragment()
            }

            loadFragment(fragment)
            true
        }
    }

    fun loadFragment(fragment: Fragment) {
        val transaction = supportFragmentManager.beginTransaction()
        transaction.replace(R.id.fragmentContainer, fragment)
        transaction.addToBackStack(null)
        transaction.commit()
    }

    companion object {
        var goodsList = mutableListOf<GoodsItem>()
        var commentMap = mutableMapOf<String, MutableList<Comment>>()
    }
}
