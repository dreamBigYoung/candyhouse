package com.shenjianyoung.candyhouse.itemFrag

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.shenjianyoung.candyhouse.R
import com.shenjianyoung.candyhouse.databinding.FragmentOrderProductDetailBinding
import com.shenjianyoung.candyhouse.dataoperation.OrderRepository
import com.shenjianyoung.candyhouse.utils.ToastUtils

class OrderPrdDetailFragment : Fragment(R.layout.fragment_order_product_detail) {
    private var __binding: FragmentOrderProductDetailBinding? = null
    private val binding get() = __binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        __binding = FragmentOrderProductDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val productId = arguments?.getLong("product_id") ?: -1L
        var curProdcut = OrderRepository.findOrderPrdById(productId)
        if (curProdcut == null) {
            ToastUtils.showShort(getString(R.string.network_error))
            findNavController().popBackStack()
            return
        }


        Glide.with(this)
            .load(curProdcut.imageUrl)
            .into(binding.productDetail.ivProductImage)

        binding.tvCreateTime.text="初次上架时间：  ${curProdcut.createdAt}"
        binding.productDetail.etName.setText(curProdcut.name)
        binding.productDetail.etPrice.setText(curProdcut.price.toString())
        binding.productDetail.etIngredients.setText(curProdcut.ingredients)
        binding.productDetail.etDesc.setText(curProdcut.description)

        binding.productDetail.switchDeprecated.isChecked = curProdcut.discarded
        binding.productDetail.switchSoldOut.isChecked = curProdcut.soldOut
        binding.productDetail.switchOnSale.isChecked = curProdcut.onSale

        binding.productDetail.ivProductImage.isEnabled = false
        binding.productDetail.etName.isEnabled = false
        binding.productDetail.etPrice.isEnabled = false
        binding.productDetail.etIngredients.isEnabled = false
        binding.productDetail.etDesc.isEnabled = false

        binding.productDetail.onsaleLayout.isVisible = true
        binding.productDetail.switchOnSale.isEnabled = false

        binding.productDetail.soldoutLayout.isVisible = true
        binding.productDetail.switchSoldOut.isEnabled = false

        binding.productDetail.deprecatedLayout.isVisible = true
        binding.productDetail.switchDeprecated.isEnabled = false

        binding.productDetail.btnSubmit.isVisible = false
    }

    override fun onDestroy() {
        super.onDestroy()
        __binding = null
    }
}