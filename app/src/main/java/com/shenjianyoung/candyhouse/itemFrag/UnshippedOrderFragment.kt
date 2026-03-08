package com.shenjianyoung.candyhouse.itemFrag

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.shenjianyoung.candyhouse.R
import com.shenjianyoung.candyhouse.adapter.OrderAdapter
import com.shenjianyoung.candyhouse.viewmodel.UnhandledOrderListViewModel

class UnshippedOrderFragment : Fragment(R.layout.fragment_unshipped_order) {
    // 与parentFragment共享
    private val viewModel by viewModels<UnhandledOrderListViewModel>({ requireParentFragment() })

    private val adapter = OrderAdapter(mutableListOf(), { orderId ->
        val bundle = Bundle().apply { putLong("order_id", orderId!!) }
        findNavController().navigate(R.id.action_unshipped_to_orderdetail, bundle)
    })

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        viewModel.unshippedList.observe(viewLifecycleOwner) {
            adapter.setData(it)
        }
    }

}
