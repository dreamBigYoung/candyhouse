package com.shenjianyoung.candyhouse.itemFrag

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.shenjianyoung.candyhouse.R
import com.shenjianyoung.candyhouse.beans.ProductBean
import com.shenjianyoung.candyhouse.databinding.FragmentModifyProductBinding
import com.shenjianyoung.candyhouse.dataoperation.ProductRepository
import com.shenjianyoung.candyhouse.utils.IMGUtils
import com.shenjianyoung.candyhouse.utils.ToastUtils
import com.shenjianyoung.candyhouse.viewmodel.ModifyProductViewModel

class ModifyProductFragment : Fragment(R.layout.fragment_modify_product) {

    private var _binding: FragmentModifyProductBinding? = null
    private val binding get() = _binding!!

    //访问时创建
    private val viewModel by viewModels<ModifyProductViewModel>()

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
        _binding = FragmentModifyProductBinding.inflate(inflater, container, false)

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        val productId = arguments?.getLong("product_id") ?: -1L
        var curProdcut: ProductBean?

        if (viewModel.curProduct != null) {
            //防止页面旋转，触发的onViewCreated
            curProdcut = viewModel.curProduct
        } else {
            // 首次进入，从productlist中拿数据
            curProdcut = ProductRepository.findProduct(productId)
            viewModel.setCurrentProduct(curProdcut)
        }

        if (curProdcut == null) {
            //onViewCreated之后调用
            findNavController().popBackStack()
            return
        }

        initView(curProdcut)

        binding.productDetail.ivProductImage.setOnClickListener {
            //try to select img
            pickImageLauncher.launch("image/*")
        }

        binding.productDetail.btnSubmit.setOnClickListener {
            showConfirmDialog()
        }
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

    private fun showConfirmDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("确认修改")
            .setMessage(buildConfirmMessage())
            .setPositiveButton("确认") { _, _ ->
                // loading在submit之前执行
                viewModel.loading.value = true
                submitUpdate()
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun buildConfirmMessage(): String {
        val onSale = binding.productDetail.switchOnSale.isChecked
        val soldOut = binding.productDetail.switchSoldOut.isChecked
        val deprecated = binding.productDetail.switchDeprecated.isChecked

        return when {
            deprecated -> "该商品将被标记为【已废弃】，确认继续？"
            !onSale -> "该商品将被【下架】，确认继续？"
            soldOut -> "该商品将被标记为【已售罄】，确认继续？"
            else -> "确认保存商品修改？"
        }
    }


    private fun initView(curProdcut: ProductBean) {
        //switch button
        binding.productDetail.soldoutLayout.visibility = View.VISIBLE
        binding.productDetail.deprecatedLayout.visibility = View.VISIBLE

        // 先设置listener
        binding.productDetail.switchDeprecated.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.productDetail.switchOnSale.isChecked = false
                binding.productDetail.switchSoldOut.isChecked = false

                binding.productDetail.switchOnSale.isEnabled = false
                binding.productDetail.switchSoldOut.isEnabled = false
            } else {
                binding.productDetail.switchOnSale.isEnabled = true
                binding.productDetail.switchSoldOut.isEnabled = true
            }
        }
        binding.productDetail.switchOnSale.setOnCheckedChangeListener { _, isChecked ->
            if (!isChecked) {
                binding.productDetail.switchSoldOut.isChecked = false
            }
        }
        binding.productDetail.switchSoldOut.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.productDetail.switchOnSale.isChecked = true
            }
        }
        // 后赋值，利用listener
        binding.productDetail.switchDeprecated.isChecked = curProdcut.discarded
        binding.productDetail.switchSoldOut.isChecked = curProdcut.soldOut
        binding.productDetail.switchOnSale.isChecked = curProdcut.onSale

        Glide.with(this)
            .load(curProdcut.imageUrl)
            .into(binding.productDetail.ivProductImage)

        binding.productDetail.etName.setText(curProdcut.name)
        binding.productDetail.etPrice.setText(curProdcut.price.toString())
        binding.productDetail.etIngredients.setText(curProdcut.ingredients)
        binding.productDetail.etDesc.setText(curProdcut.description)
    }

    private fun submitUpdate() {
        val name = binding.productDetail.etName.text.toString().trim()
        val price = binding.productDetail.etPrice.text.toString().toDoubleOrNull()
        val ingredients = binding.productDetail.etIngredients.text.toString().trim()
        val desc = binding.productDetail.etDesc.text.toString().trim()

        viewModel.modifyProduct(
            name,
            price,
            ingredients,
            desc,
            onSale = binding.productDetail.switchOnSale.isChecked,
            soldOut = binding.productDetail.switchSoldOut.isChecked,
            discarded = binding.productDetail.switchDeprecated.isChecked,
            {
                ToastUtils.showShort("修改成功")
                viewModel.loading.value = false

                //返回时触发刷新上一页面的onCreatedView
                //删除已废弃商品
                ProductRepository.removeProduct(viewModel.curProduct?.id ?: -1)
                //该商品已不可编辑，退回上一页
                findNavController().popBackStack()

            },
            {
                ToastUtils.showShort("修改失败")
                viewModel.loading.value = false
            }
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

}