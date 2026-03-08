package com.shenjianyoung.candyhouse.itemFrag

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.shenjianyoung.candyhouse.R
import com.shenjianyoung.candyhouse.databinding.FragmentShopStatusBinding
import com.shenjianyoung.candyhouse.utils.ToastUtils
import com.shenjianyoung.candyhouse.viewmodel.ShopSettingViewModel

class ShopStatusFragment : Fragment(R.layout.fragment_shop_status) {
    private var __binding: FragmentShopStatusBinding? = null
    private val binding get() = __binding!!

    private val viewModel by viewModels<ShopSettingViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        __binding = FragmentShopStatusBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.shopSetting.observe(viewLifecycleOwner) {
            if (it == null) {
                return@observe
            }
            binding.shopNote.setText(it.note)
            binding.switchShopOpen.isChecked = if (it.is_open == 1) true else false
        }

        viewModel.loading.observe(viewLifecycleOwner) {
            if (it) {
                binding.loadingMask.visibility = View.VISIBLE
            } else {
                binding.loadingMask.visibility = View.GONE
            }
        }
        binding.btnConfirm.setOnClickListener() {
            val note = binding.shopNote.text.toString()
            if (note.isNullOrEmpty()) {
                ToastUtils.showShort("闭店说明不可以为空")
                return@setOnClickListener
            }
            val isOpen = if (binding.switchShopOpen.isChecked) 1 else 0

            AlertDialog.Builder(requireContext())
                .setTitle("确认修改")
                .setMessage(buildConfirmMessage())
                .setPositiveButton("确认") { _, _ ->

                    // loading在submit之前执行
                    viewModel.loading.value = true
                    // refresh
                    viewModel.refreshSetting(
                        isOpen,
                        note,
                        onSuccess = {
                            viewModel.loading.value = false
                            ToastUtils.showShort("店铺更新成功")
                            findNavController().popBackStack()
                        },
                        onFailed = {
                            viewModel.loading.value = false
                            ToastUtils.showShort(getString(R.string.network_error))
                        })

                }
                .setNegativeButton("取消", null)
                .show()
        }

        tryLoading()
    }

    private fun tryLoading() {
        viewModel.fetchShopSetting {
            ToastUtils.showShort(getString(R.string.network_error))
            findNavController().popBackStack()
        }
    }

    private fun buildConfirmMessage(): String {
        if (binding.switchShopOpen.isChecked == true) {
            return "确认店铺状态为营业中吗？"
        }
        return "确认店铺状态为歇业中吗？"

    }

}