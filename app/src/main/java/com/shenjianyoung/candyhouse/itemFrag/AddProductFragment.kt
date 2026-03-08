package com.shenjianyoung.candyhouse.itemFrag

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.shenjianyoung.candyhouse.R
import com.shenjianyoung.candyhouse.databinding.FragmentAddProductBinding
import com.shenjianyoung.candyhouse.utils.IMGUtils
import com.shenjianyoung.candyhouse.utils.ToastUtils
import com.shenjianyoung.candyhouse.viewmodel.AddProductViewModel

class AddProductFragment : Fragment(R.layout.fragment_add_product) {

    private var _binding: FragmentAddProductBinding? = null
    private val binding get() = _binding!!

    //访问时创建
    private val viewModel by viewModels<AddProductViewModel>()

    //registerForActivityResult，低版本下不可用
    val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            if (!IMGUtils.isImageSizeValid(requireContext(), uri, 3)) {
                ToastUtils.showShort(requireContext().getString(R.string.img_size_3MB_tip))
            } else {
                // 存到 ViewModel
                viewModel.setImageUri(it)
                binding.productDetail.ivProductImage.setImageURI(uri)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentAddProductBinding.inflate(inflater, container, false)

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.productDetail.ivProductImage.setOnClickListener {
            //try to select img
            pickImageLauncher.launch("image/*")
        }

        binding.productDetail.btnSubmit.setOnClickListener {
            submit()
            viewModel.loading.value = true
        }
        //onViewCreated中监听，需要使用viewlifecycleOwner，防止onViewCreated重复执行,
        viewModel.imageUri.observe(viewLifecycleOwner) {
            binding.productDetail.ivProductImage.setImageURI(it)
        }
        viewModel.observeLoading(viewLifecycleOwner) {
            if (it) {
                binding.loadingMask.visibility = View.VISIBLE
            } else {
                binding.loadingMask.visibility = View.GONE
            }

        }

    }

    private fun submit() {
        val name = binding.productDetail.etName.text.toString().trim()
        val price = binding.productDetail.etPrice.text.toString().toDoubleOrNull()
        val ingredients = binding.productDetail.etIngredients.text.toString().trim()
        val desc = binding.productDetail.etDesc.text.toString().trim()

        viewModel.addProduct(
            name,
            price,
            ingredients,
            desc,
            binding.productDetail.switchOnSale.isChecked,
            {
                ToastUtils.showShort("你成功添加了一个宝藏")
                binding.productDetail.etName.text.clear()
                binding.productDetail.etPrice.text.clear()
                binding.productDetail.etIngredients.text.clear()
                binding.productDetail.etDesc.text.clear()
                viewModel.loading.value = false
                viewModel.setImageUri(null)
            },
            {
                ToastUtils.showShort("添加失败")
                viewModel.loading.value = false
            }
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

}
