package com.jirashi.app

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore

class UserViewModel : ViewModel() {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

    private val _isLoggedIn = MutableLiveData(false)
    val isLoggedIn: LiveData<Boolean> get() = _isLoggedIn

    private val _userName = MutableLiveData<String?>()
    val userName: LiveData<String?> get() = _userName

    private val _userEmail = MutableLiveData<String?>()
    val userEmail: LiveData<String?> get() = _userEmail

    private val _currentUser = MutableLiveData(auth.currentUser)
    val currentUser: LiveData<FirebaseUser?> get() = _currentUser

    private val _isAdmin = MutableLiveData(false)
    val isAdmin: LiveData<Boolean> get() = _isAdmin

    init {
        checkUserLoggedIn()
    }

    fun setLoginState(isLoggedIn: Boolean) {
        _isLoggedIn.value = isLoggedIn
    }

    fun login(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    updateUserInfo()
                } else {
                    clearUserInfo()
                }
            }
    }

    fun register(email: String, password: String, displayName: String) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val profileUpdates = UserProfileChangeRequest.Builder()
                        .setDisplayName(displayName)
                        .build()

                    auth.currentUser?.updateProfile(profileUpdates)?.addOnCompleteListener { updateTask ->
                        if (updateTask.isSuccessful) {
                            updateUserInfo()
                        } else {
                            clearUserInfo()
                        }
                    }
                } else {
                    clearUserInfo()
                }
            }
    }

    fun logout() {
        auth.signOut()
        clearUserInfo()
    }

    private fun checkUserLoggedIn() {
        val user = auth.currentUser
        if (user != null) {
            updateUserInfo()
            checkAdmin(user.uid)
        } else {
            clearUserInfo()
        }
    }

    private fun updateUserInfo() {
        _isLoggedIn.value = true
        _userName.value = auth.currentUser?.displayName
        _userEmail.value = auth.currentUser?.email
        _currentUser.value = auth.currentUser
        auth.currentUser?.uid?.let { checkAdmin(it) }
    }

    private fun clearUserInfo() {
        _isLoggedIn.value = false
        _userName.value = null
        _userEmail.value = null
        _currentUser.value = null
        _isAdmin.value = false
    }

    /** ✅ 관리자 여부 Firestore에서 확인 */
    fun checkAdmin(uid: String) {
        firestore.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { document ->
                val adminFlag = document.getBoolean("is_admin") ?: false
                _isAdmin.value = adminFlag
            }
            .addOnFailureListener {
                _isAdmin.value = false
            }
    }
}
