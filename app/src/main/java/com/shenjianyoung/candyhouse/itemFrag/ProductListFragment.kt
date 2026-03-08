package com.shenjianyoung.candyhouse.itemFrag

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.shenjianyoung.candyhouse.R
import com.shenjianyoung.candyhouse.adapter.ProductAdapter
import com.shenjianyoung.candyhouse.dataoperation.ProductRepository
import com.shenjianyoung.candyhouse.utils.ToastUtils
import com.shenjianyoung.candyhouse.viewmodel.ProductListViewModel
import java.text.SimpleDateFormat
import java.util.*

class ProductListFragment : Fragment(R.layout.fragment_product_list) {

    private lateinit var recyclerView: RecyclerView
    private val adapter = ProductAdapter(mutableListOf()) {
        if (it != null) {
            val apply = Bundle().apply { putLong("product_id", it) }
            findNavController().navigate(R.id.action_list_to_modify, apply)
        }
    }

    //访问时创建
    private val viewModel by viewModels<ProductListViewModel>()

    private lateinit var loadingView: View

    //从其他页面返回，会触发onViewCreated
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadingView = view.findViewById(R.id.loadingMask)

        recyclerView = view.findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        startObserve()

        tryLoading()

    }

    private fun tryLoading() {
        loadingView.visibility = View.VISIBLE
        viewModel.loadProductList()
    }

    private fun startObserve() {
        //viewLifecycleOwner,destoryView时即移除监听者
        viewModel.productList.observe(viewLifecycleOwner) {
            adapter.setData(it)
            loadingView.visibility = View.GONE
        }
        viewModel.error.observe(viewLifecycleOwner) {
            ToastUtils.showShort(it)
            loadingView.visibility = View.GONE
        }
    }


    private fun formatTime(time: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:MM:SS", Locale.getDefault())
        return sdf.format(Date(time))
    }
}
