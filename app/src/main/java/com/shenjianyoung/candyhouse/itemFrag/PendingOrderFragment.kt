package com.shenjianyoung.candyhouse.itemFrag

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.viewpager.widget.ViewPager
import com.google.android.material.tabs.TabLayout
import com.shenjianyoung.candyhouse.R
import com.shenjianyoung.candyhouse.adapter.PendingOrderPagerAdapter
import com.shenjianyoung.candyhouse.databinding.FragmentPendingOrderBinding
import com.shenjianyoung.candyhouse.viewmodel.UnhandledOrderListViewModel

class PendingOrderFragment : Fragment(R.layout.fragment_pending_order) {
    // 访问时创建
    private val viewModel by viewModels<UnhandledOrderListViewModel>()

    private var __binding: FragmentPendingOrderBinding? = null
    private val binding get() = __binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        __binding = FragmentPendingOrderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.viewPager.adapter = PendingOrderPagerAdapter(childFragmentManager)
        binding.tabLayout.setupWithViewPager(binding.viewPager)

        tryLoding()
    }

    private fun tryLoding() {
        binding.loadingMask.visibility = View.VISIBLE
        viewModel.fetchUnhandledList({
            binding.loadingMask.visibility = View.GONE
        },
            {
                binding.loadingMask.visibility = View.GONE
            }
        )
    }
}
