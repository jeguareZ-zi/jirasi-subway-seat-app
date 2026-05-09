package com.jirashi.app

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.*
import android.view.animation.AnimationUtils
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.firebase.firestore.FirebaseFirestore
import com.jirashi.app.databinding.FragmentHomeBinding
import com.jirashi.app.model.BoardItem

class HomeFragment : Fragment() {

    private lateinit var binding: FragmentHomeBinding
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var userViewModel: UserViewModel
    private val handler = Handler(Looper.getMainLooper())

    private var popularPost: BoardItem? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    @SuppressLint("MissingPermission")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        childFragmentManager.beginTransaction()
            .replace(R.id.headerFragmentContainer, HeaderFragment())
            .commit()

        userViewModel = ViewModelProvider(requireActivity())[UserViewModel::class.java]
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext())

        setupPopularPost()
        setupRecommendedSeat()
        requestLocationPermission()

        binding.seatMarketBanner.setOnClickListener {
            ifNotLoggedIn(
                action = { startActivity(Intent(requireContext(), LoginActivity::class.java)) },
                elseAction = {
                    parentFragmentManager.beginTransaction()
                        .replace(R.id.fragmentContainer, SeatMarketFragment())
                        .addToBackStack(null)
                        .commit()
                }
            )
        }

        binding.btnRegisterSeat.setOnClickListener {
            ifNotLoggedIn(
                action = { startActivity(Intent(requireContext(), LoginActivity::class.java)) },
                elseAction = {
                    parentFragmentManager.beginTransaction()
                        .replace(R.id.fragmentContainer, SeatRegisterFragment())
                        .addToBackStack(null)
                        .commit()
                }
            )
        }

        binding.fabFortune.setOnClickListener {
            ifNotLoggedIn(
                action = { startActivity(Intent(requireContext(), LoginActivity::class.java)) },
                elseAction = {
                    parentFragmentManager.beginTransaction()
                        .replace(R.id.fragmentContainer, FortuneSelectFragment())
                        .addToBackStack(null)
                        .commit()
                }
            )
        }

        view.alpha = 0f
        view.animate().alpha(1f).setDuration(600).start()
        val fadeIn = AnimationUtils.loadAnimation(context, android.R.anim.fade_in)
        binding.recommendedSeatCard.startAnimation(fadeIn)
    }

    private fun setupPopularPost() {
        BoardRepository.fetchPopularPosts { posts ->
            if (posts.isNotEmpty()) {
                val post = posts.first()
                popularPost = post
                binding.popularPostContent.text = "• ${post.title}"
            } else {
                binding.popularPostContent.text = "오늘은 인기글이 없어요 🥲"
            }
        }

        binding.popularPostContent.setOnClickListener {
            popularPost?.let { post ->
                ifNotLoggedIn(
                    action = { startActivity(Intent(requireContext(), LoginActivity::class.java)) },
                    elseAction = {
                        val fragment = PostDetailFragment().apply {
                            arguments = Bundle().apply {
                                putString("postId", post.id)
                                putString("authorId", post.authorId)
                                putString("nickname", post.nickname)
                                putString("title", post.title)
                                putString("content", post.content)
                                putLong("timestamp", post.timestamp)
                                putInt("likeCount", post.likeCount)
                            }
                        }
                        parentFragmentManager.beginTransaction()
                            .replace(R.id.fragmentContainer, fragment)
                            .addToBackStack(null)
                            .commit()
                    }
                )
            }
        }
    }

    private fun setupRecommendedSeat() {
        FirebaseFirestore.getInstance().collection("seats")
            .whereEqualTo("isRecommended", true)
            .limit(1)
            .get()
            .addOnSuccessListener { documents ->
                if (!documents.isEmpty) {
                    val document = documents.documents[0]
                    val seat = document.toObject(SeatItem::class.java)?.copy(id = document.id)
                    binding.recommendedSeatInfo.text = seat?.let {
                        "${it.line} ${it.carNumber}칸 ${it.groupNumber}묵음 ${it.seatIndex}번 자리\n${it.price}원\n혹지도: ${it.congestionLevel}"
                    } ?: "추천할 자리가 없습니다."
                } else {
                    binding.recommendedSeatInfo.text = "추천할 자리가 없습니다."
                }
            }
            .addOnFailureListener { e ->
                Log.w("HomeFragment", "Error getting recommended seat.", e)
            }
    }

    private fun requestLocationPermission() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(requireActivity(), arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 1000)
        } else {
            getCurrentLocation()
        }
    }

    @SuppressLint("MissingPermission")
    private fun getCurrentLocation() {
        fusedLocationClient.lastLocation.addOnSuccessListener { }
    }

    private inline fun ifNotLoggedIn(crossinline action: () -> Unit, crossinline elseAction: () -> Unit = {}) {
        if (userViewModel.isLoggedIn.value == true) {
            elseAction()
        } else {
            AlertDialog.Builder(requireContext())
                .setTitle("로그인이 필요합니다")
                .setMessage("이 기능을 사용하려면 로그인해야 합니다.")
                .setPositiveButton("로그인하러 가기") { _, _ -> action() }
                .setNegativeButton("취소", null)
                .show()
        }
    }
}
