package com.jirashi.app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.jirashi.app.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private val binding by lazy { ActivityLoginBinding.inflate(layoutInflater) }
    private val userViewModel: UserViewModel by viewModels()

    private lateinit var auth: FirebaseAuth
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        binding.loginSubmitButton.setOnClickListener {
            val inputId = binding.editTextId.text.toString().trim()
            val inputPw = binding.editTextPw.text.toString().trim()

            if (inputId.isNotBlank() && inputPw.isNotBlank()) {
                login(inputId, inputPw)
            } else {
                Toast.makeText(this, "아이디와 비밀번호를 모두 입력해주세요.", Toast.LENGTH_SHORT).show()
            }
        }

        binding.signupText.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }
    }

    private fun login(email: String, pw: String) {
        auth.signInWithEmailAndPassword(email, pw)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    val prefs = getSharedPreferences("user_prefs", MODE_PRIVATE).edit()

                    if (user != null) {
                        db.collection("users").document(user.uid)
                            .get()
                            .addOnSuccessListener { document ->
                                if (document.exists()) {
                                    val name = document.getString("name") ?: ""
                                    val nickname = document.getString("nickname") ?: ""
                                    val email = document.getString("email") ?: ""
                                    val isAdmin = document.getBoolean("is_admin") ?: false

                                    // ✅ SharedPreferences 저장
                                    prefs.putBoolean("is_logged_in", true)
                                    prefs.putString("user_id", user.uid)
                                    prefs.putBoolean("is_admin", isAdmin)
                                    prefs.putString("username", name)
                                    prefs.putString("user_email", email)
                                    prefs.putString("user_nickname", nickname)
                                    prefs.apply()

                                    // ✅ ViewModel에 닉네임 전달
                                    userViewModel.login(nickname, email)

                                    showWelcomeDialog(nickname)
                                } else {
                                    Toast.makeText(this, "유저 정보를 찾을 수 없습니다.", Toast.LENGTH_SHORT).show()
                                }
                            }
                            .addOnFailureListener { e ->
                                Toast.makeText(this, "유저 정보 로딩 실패: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                    }
                } else {
                    Toast.makeText(this, "아이디 또는 비밀번호가 틀렸습니다.", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun showWelcomeDialog(nickname: String) {
        AlertDialog.Builder(this)
            .setTitle("🚇 탑승 완료!")
            .setMessage("👑 $nickname 님, 환영합니다!")
            .setPositiveButton("메인으로 가기") { dialog, _ ->
                dialog.dismiss()
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
            .show()
    }
}
