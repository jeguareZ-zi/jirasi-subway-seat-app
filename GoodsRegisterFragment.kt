package com.jirashi.app

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.jirashi.app.model.GoodsItem
import com.google.firebase.storage.FirebaseStorage
import com.jirashi.app.databinding.FragmentGoodsRegisterBinding
import java.util.*

class GoodsRegisterFragment : Fragment() {

    private var _binding: FragmentGoodsRegisterBinding? = null
    private val binding get() = _binding!!

    private var selectedImageUri: Uri? = null
    private lateinit var goodsViewModel: GoodsViewModel
    private lateinit var storage: FirebaseStorage
    private val storageReference by lazy { FirebaseStorage.getInstance().reference }

    private var editMode: Boolean = false
    private var editingGoodsItem: GoodsItem? = null

    companion object {
        private const val REQUEST_CODE_SELECT_IMAGE = 1001
        private const val ARG_GOODS_ITEM = "goods_item"

        fun newInstance(item: GoodsItem): GoodsRegisterFragment {
            val fragment = GoodsRegisterFragment()
            val bundle = Bundle().apply {
                putSerializable(ARG_GOODS_ITEM, item)
            }
            fragment.arguments = bundle
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGoodsRegisterBinding.inflate(inflater, container, false)
        storage = FirebaseStorage.getInstance()
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        goodsViewModel = ViewModelProvider(requireActivity())[GoodsViewModel::class.java]

        // 수정 모드 체크
        arguments?.getSerializable(ARG_GOODS_ITEM)?.let { item ->
            editingGoodsItem = item as GoodsItem
            editMode = true
            fillExistingData(item)
        }

        binding.selectImageButton.setOnClickListener {
            selectImage()
        }

        binding.registerGoodsButton.setOnClickListener {
            if (editMode) {
                updateGoods()
            } else {
                registerGoods()
            }
        }
    }

    private fun fillExistingData(item: GoodsItem) {
        binding.goodsNameEditText.setText(item.name)
        binding.goodsDescriptionEditText.setText(item.description)
        binding.goodsPriceEditText.setText(item.price.toString())

        Glide.with(this)
            .load(item.imageUrl)
            .placeholder(R.drawable.ic_launcher_foreground)
            .into(binding.selectedImageView)
    }

    private fun selectImage() {
        val intent = Intent(Intent.ACTION_PICK).apply {
            type = "image/*"
        }
        startActivityForResult(intent, REQUEST_CODE_SELECT_IMAGE)
    }

    private fun registerGoods() {
        val name = binding.goodsNameEditText.text.toString()
        val description = binding.goodsDescriptionEditText.text.toString()
        val priceText = binding.goodsPriceEditText.text.toString()
        val price = priceText.toIntOrNull()

        if (name.isBlank() || description.isBlank() || price == null || selectedImageUri == null) {
            Toast.makeText(requireContext(), "모든 항목을 입력해주세요.", Toast.LENGTH_SHORT).show()
            return
        }

        uploadImageAndSave(name, description, price)
    }

    private fun updateGoods() {
        val name = binding.goodsNameEditText.text.toString()
        val description = binding.goodsDescriptionEditText.text.toString()
        val priceText = binding.goodsPriceEditText.text.toString()
        val price = priceText.toIntOrNull()

        if (name.isBlank() || description.isBlank() || price == null) {
            Toast.makeText(requireContext(), "모든 항목을 입력해주세요.", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedImageUri != null) {
            uploadImageAndSave(name, description, price, isUpdate = true)
        } else {
            val updatedGoods = editingGoodsItem!!.copy(
                name = name,
                description = description,
                price = price
            )
            goodsViewModel.updateGoods(updatedGoods)
            Toast.makeText(requireContext(), "굿즈 수정이 완료되었습니다!", Toast.LENGTH_SHORT).show()
            parentFragmentManager.popBackStack()
        }
    }

    private fun uploadImageAndSave(name: String, description: String, price: Int, isUpdate: Boolean = false) {
        val imageRef = storageReference.child("goods_images/${UUID.randomUUID()}.jpg")

        selectedImageUri?.let { uri ->
            imageRef.putFile(uri)
                .addOnSuccessListener {
                    imageRef.downloadUrl.addOnSuccessListener { downloadUri ->
                        if (isUpdate) {
                            val updatedGoods = editingGoodsItem!!.copy(
                                name = name,
                                description = description,
                                price = price,
                                imageUrl = downloadUri.toString()
                            )
                            goodsViewModel.updateGoods(updatedGoods)
                            Toast.makeText(requireContext(), "굿즈 수정이 완료되었습니다!", Toast.LENGTH_SHORT).show()
                        } else {
                            val newGoods = GoodsItem(
                                id = UUID.randomUUID().toString(),
                                name = name,
                                description = description,
                                price = price,
                                imageResId = R.drawable.default_goods_image,
                                imageUrl = downloadUri.toString(),
                                isFavorite = false,
                                inCart = false
                            )
                            goodsViewModel.addGoods(newGoods)
                            Toast.makeText(requireContext(), "굿즈 등록이 완료되었습니다!", Toast.LENGTH_SHORT).show()
                        }
                        parentFragmentManager.popBackStack()
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(requireContext(), "이미지 업로드 실패", Toast.LENGTH_SHORT).show()
                }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_SELECT_IMAGE && resultCode == Activity.RESULT_OK) {
            selectedImageUri = data?.data
            binding.selectedImageView.setImageURI(selectedImageUri)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
