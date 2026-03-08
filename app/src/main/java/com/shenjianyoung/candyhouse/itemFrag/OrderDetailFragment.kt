package com.shenjianyoung.candyhouse.itemFrag

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.shenjianyoung.candyhouse.R
import com.shenjianyoung.candyhouse.adapter.OrderProductAdapter
import com.shenjianyoung.candyhouse.beans.OrderInforBean
import com.shenjianyoung.candyhouse.beans.OrderStatus
import com.shenjianyoung.candyhouse.databinding.FragmentOrderDetailBinding
import com.shenjianyoung.candyhouse.dataoperation.OrderRepository
import com.shenjianyoung.candyhouse.utils.TimeUtils
import com.shenjianyoung.candyhouse.utils.ToastUtils
import com.shenjianyoung.candyhouse.viewmodel.OrderDetailViewModel

class OrderDetailFragment : Fragment(R.layout.fragment_order_detail) {
    private var __binding: FragmentOrderDetailBinding? = null
    private val binding get() = __binding!!

    //访问时创建
    private val viewModel by viewModels<OrderDetailViewModel>()

    private var curOrder: OrderInforBean? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        __binding = FragmentOrderDetailBinding.inflate(inflater, container, false)
        return binding.root
    }


    private val productAdapter = OrderProductAdapter(mutableListOf()) {
        if (it != null) {
            val bundle = Bundle().apply { putLong("product_id", it) }
            findNavController().navigate(R.id.action_order_detail_to_prd_detail, bundle)
        } else {
            ToastUtils.showShort(getString(R.string.network_error))
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val curActionId = arguments?.getInt("curActionId")
        val orderId = arguments?.getLong("order_id") ?: -1L
        if (curActionId == R.id.action_paid_to_orderdetail) {
            curOrder = OrderRepository.findPaidOrderById(orderId)
        } else if (curActionId == R.id.action_deleted_to_orderdetail) {
            curOrder = OrderRepository.findDeletedOrderById(orderId)
        } else {
            curOrder = OrderRepository.findUnhandledOrderById(orderId)
        }

        if (curOrder == null) {
            //不可操作，返回
            findNavController().popBackStack()
            ToastUtils.showShort(getString(R.string.network_error))
            return
        }
        //请求已购买商品列表
        viewModel.loading.postValue(true)
        viewModel.fetchProductList(curOrder!!, {
            viewModel.loading.postValue(false)
        }, {
            viewModel.loading.postValue(false)
            ToastUtils.showShort(getString(R.string.network_error))
            //不可操作，返回
            findNavController().popBackStack()
        })

        viewModel.loading.observe(viewLifecycleOwner) {
            if (it == true) {
                binding.root.findViewById<View>(R.id.loadingMask).visibility = View.VISIBLE
            } else {
                binding.root.findViewById<View>(R.id.loadingMask).visibility = View.GONE
            }
        }

        viewModel.products.observe(viewLifecycleOwner) {
            productAdapter.setData(it)
        }
        viewModel.originalPrice.observe(viewLifecycleOwner) {
            binding.root.findViewById<TextView>(R.id.tvOriginalPrice).setText("原价：¥${it}")
        }

        initView(curOrder!!)

    }

    private fun initView(curOrder: OrderInforBean) {
        binding.tvOrderNo.setText("订单号：${curOrder.order_no}")
        binding.tvCreateTime.setText("创建时间：${TimeUtils.formatSeconds(curOrder.created_at)}")
        binding.tvUserName.setText("用户名：${curOrder.order_detail.customer_name}")
        binding.tvAddress.setText("配送地址：${curOrder.order_detail.address}")
        binding.tvPhone.setText("手机号：${curOrder.phone}")

        binding.root.findViewById<EditText>(R.id.etFinalPrice)
            .setText(curOrder.final_price.toString())
        binding.root.findViewById<EditText>(R.id.etDiscountRemark)
            .setText(curOrder.remark)


        binding.btnCopyShipping.setOnClickListener {
            val buildShippingText = buildShippingText()
            copyToClipboard(buildShippingText)
        }

        val btnDelete = binding.root.findViewById<Button>(R.id.btnDelete)
        btnDelete.setOnClickListener() {
            showDeleteDialog()
        }

        val btnConfirm = binding.root.findViewById<Button>(R.id.btnConfirm)
        when (curOrder.getOrderStatus()) {
            OrderStatus.UN_PAID -> {
                btnConfirm.setText("确认付款")
                btnConfirm.setOnClickListener() {
                    showConfirmPaidDialog()
                }
            }
            OrderStatus.UN_SHIPPED -> {
                btnConfirm.setText("确认发货")
                btnConfirm.setOnClickListener() {
                    showConfirmShippedDialog()
                }
                binding.root.findViewById<EditText>(R.id.etFinalPrice).isEnabled = false
            }
            OrderStatus.COMPLETED -> {
                btnConfirm.visibility = View.INVISIBLE
                binding.root.findViewById<EditText>(R.id.etFinalPrice).isEnabled = false
            }
            OrderStatus.DELETED -> {
                binding.root.findViewById<EditText>(R.id.etFinalPrice).isEnabled = false
                binding.root.findViewById<EditText>(R.id.etDiscountRemark).isEnabled = false

                btnConfirm.visibility = View.INVISIBLE
                btnDelete.visibility = View.INVISIBLE
            }
        }

        val rvProducts = binding.root.findViewById<RecyclerView>(R.id.rv_products)
        rvProducts.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = productAdapter
        }
    }

    private fun buildShippingText(): String {
        //使用三引号，保持原文的换行
        return """
        收件人：${binding.tvUserName.text}
        手机号：${binding.tvPhone.text}
        地址：${binding.tvAddress.text}
        订单号：${binding.tvOrderNo.text}
    """.trimIndent()
    }

    private fun copyToClipboard(text: String) {
        val clipboard =
            requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

        val clip = ClipData.newPlainText("发货信息", text)
        clipboard.setPrimaryClip(clip)

        ToastUtils.showShort("发货信息已复制")
    }

    private fun showConfirmPaidDialog() {
        val finalPrice =
            binding.root.findViewById<TextView>(R.id.etFinalPrice).text.toString().toDouble()
        if (finalPrice < 0) {
            ToastUtils.showShort(getString(R.string.final_price_warning))
            return
        }
        val remark = binding.root.findViewById<EditText>(R.id.etDiscountRemark).text.toString()
        AlertDialog.Builder(requireContext())
            .setTitle("确认修改")
            .setMessage(buildConfirmPaidMessage())
            .setPositiveButton("确认") { _, _ ->
                // loading在submit之前执行
                viewModel.loading.value = true
                //refresh
                viewModel.refreshOrderStatus(
                    curOrder!!.id,
                    finalPrice,
                    1,
                    0,
                    remark,
                    order_no = curOrder!!.order_no,
                    onSuccess = {
                        viewModel.loading.value = false
                        ToastUtils.showShort(getString(R.string.order_update_success))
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

    private fun showConfirmShippedDialog() {
        val finalPrice =
            binding.root.findViewById<TextView>(R.id.etFinalPrice).text.toString().toDouble()
        if (finalPrice < 0) {
            ToastUtils.showShort(getString(R.string.final_price_warning))
            return
        }
        val remark = binding.root.findViewById<EditText>(R.id.etDiscountRemark).text.toString()
        AlertDialog.Builder(requireContext())
            .setTitle("确认修改")
            .setMessage(buildConfirmShippedMessage())
            .setPositiveButton("确认") { _, _ ->
                // loading在submit之前执行
                viewModel.loading.value = true
                // refresh
                viewModel.refreshOrderStatus(
                    curOrder!!.id,
                    finalPrice,
                    2,
                    0,
                    remark,
                    order_no = curOrder!!.order_no,
                    onSuccess = {
                        viewModel.loading.value = false
                        ToastUtils.showShort(getString(R.string.order_update_success))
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

    private fun showDeleteDialog() {
        val finalPrice =
            binding.root.findViewById<TextView>(R.id.etFinalPrice).text.toString().toDouble()
        if (finalPrice < 0) {
            ToastUtils.showShort(getString(R.string.final_price_warning))
            return
        }
        val remark = binding.root.findViewById<EditText>(R.id.etDiscountRemark).text.toString()

        AlertDialog.Builder(requireContext())
            .setTitle("确认删除")
            .setMessage(buildDeletedMessage())
            .setPositiveButton("确认") { _, _ ->
                // loading在submit之前执行
                viewModel.loading.value = true
                //refresh
                //删除后是未付款，因为营收统计原因，需要上传当前付款状态
                viewModel.refreshOrderStatus(
                    curOrder!!.id,
                    finalPrice,
                    curOrder!!.is_paid,
                    1,
                    remark,
                    order_no = curOrder!!.order_no,
                    onSuccess = {
                        viewModel.loading.value = false
                        ToastUtils.showShort(getString(R.string.order_update_success))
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


    fun buildConfirmPaidMessage(): String {
        return "目前成交价 ${binding.root.findViewById<TextView>(R.id.etFinalPrice).text}元,确定用户已付款了吗？"
    }

    fun buildConfirmShippedMessage(): String {
        return "确定已为用户发货了吗？"
    }

    fun buildDeletedMessage(): String {
        return "确定删除该订单吗？"
    }

    override fun onDestroy() {
        super.onDestroy()
        __binding = null
    }
}