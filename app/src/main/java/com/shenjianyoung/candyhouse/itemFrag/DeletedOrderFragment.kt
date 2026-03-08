package com.shenjianyoung.candyhouse.itemFrag

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.shenjianyoung.candyhouse.R
import com.shenjianyoung.candyhouse.adapter.FooterAdapter
import com.shenjianyoung.candyhouse.adapter.LoadState
import com.shenjianyoung.candyhouse.adapter.OrderProcessedAdater
import com.shenjianyoung.candyhouse.databinding.FragmentDeletedOrderBinding
import com.shenjianyoung.candyhouse.logUtils.Logger
import com.shenjianyoung.candyhouse.utils.ToastUtils
import com.shenjianyoung.candyhouse.viewmodel.DeletedOrderViewModel
import com.shenjianyoung.candyhouse.viewmodel.PAGE_SIZE
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class DeletedOrderFragment : Fragment(R.layout.fragment_deleted_order) {
    private val TAG = "DeletedOrderFragment"

    private var __binding: FragmentDeletedOrderBinding? = null
    private val binding get() = __binding!!

    // 访问时创建
    private val viewModel by viewModels<DeletedOrderViewModel>()

    // 初始化
    val contentAdapter = OrderProcessedAdater { orderId ->
        val bundle = Bundle().apply {
            putLong("order_id", orderId!!)
            putInt("curActionId", R.id.action_deleted_to_orderdetail)
        }
        findNavController().navigate(R.id.action_deleted_to_orderdetail, bundle)
    }
    val footerAdapter = FooterAdapter { fetchMoreData() } // 传入重试逻辑
    val concatAdapter = ConcatAdapter(contentAdapter, footerAdapter)

    // 逻辑触发示例
    fun fetchMoreData() {
        Logger.i(TAG, "start fetch data")
        footerAdapter.state = LoadState.Loading // 显示进度条

        viewModel.loadData(onSuccess = { data, pageNum ->
            if (pageNum == 0) {
                //重置标识
                contentAdapter.setData(data)
            } else {
                contentAdapter.addData(data)
            }

            if (viewModel.lastCount < PAGE_SIZE) {
                footerAdapter.state = LoadState.NoMore
            } else {
                footerAdapter.state = LoadState.Done // Footer ,完成隐藏
            }

        }, onFailed = {
            footerAdapter.state = LoadState.Error("加载失败") // 显示重试按钮
        })
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        __binding = FragmentDeletedOrderBinding.inflate(inflater, container, false)
        return binding.root
    }

    private var debounceJob: Job? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = concatAdapter
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    if (contentAdapter.itemCount <= 0) {
                        //暂无请求回来的数据，此时不是用户触发的滑动
                        return
                    }
                    val linearLayoutManager = recyclerView.layoutManager as LinearLayoutManager
                    val itemCount = linearLayoutManager.itemCount
                    val findLastVisibleItemPosition =
                        linearLayoutManager.findLastVisibleItemPosition()
                    if (findLastVisibleItemPosition != RecyclerView.NO_POSITION
                        && findLastVisibleItemPosition == (itemCount - 1)
                    ) {
                        //最后一个条目可见
                        if (footerAdapter.state != LoadState.NoMore
                            && !(footerAdapter.state is LoadState.Error)
                            && footerAdapter.state != LoadState.Loading
                        ) {
                            Logger.i(
                                TAG,
                                "scoll to call fetch, positon " + findLastVisibleItemPosition
                            )
                            // 取消上一个任务，防止短时间内重复执行
                            debounceJob?.cancel()
                            debounceJob = lifecycleScope.launch {
                                delay(500)
                                fetchMoreData()
                            }
                        }
                    }
                }
            })
        }

        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            // action id 来自键盘
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch()
                true
            } else {
                false
            }
        }

        binding.etSearch.doAfterTextChanged {
            if (it.isNullOrEmpty()) {
                //todo:
//                viewModel.loadAllOrders()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        Logger.i(TAG, "onResume called")
        //首次进入时加载数据
        if (contentAdapter.getItemCount() == 0
            && footerAdapter.state != LoadState.NoMore
            && !(footerAdapter.state is LoadState.Error)
            && footerAdapter.state != LoadState.Loading
        ) {
            Logger.i(TAG, "try to fetch data")
            fetchMoreData()
        }
    }

    private val KEYWORD_MIN_SIZE: Int = 4

    private fun performSearch() {
        if (footerAdapter.state == LoadState.Loading) {
            ToastUtils.showShort("上一个请求尚未完成，请稍后重试")
            return
        }

        val keyword = binding.etSearch.text?.toString()?.trim().orEmpty()
        if (keyword.isNullOrEmpty()) {
            viewModel.resetPageNum()
            viewModel.resetKeyword("")
            fetchMoreData()
            return
        }

        if (keyword.length < KEYWORD_MIN_SIZE) {
            ToastUtils.showShort("至少输入四位查询数字")
            return
        }
        viewModel.resetPageNum()
        viewModel.resetKeyword(keyword)
        fetchMoreData()

    }

    override fun onDestroy() {
        super.onDestroy()
        __binding = null
    }

}