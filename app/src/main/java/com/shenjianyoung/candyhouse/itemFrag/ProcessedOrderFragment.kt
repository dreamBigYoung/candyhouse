package com.shenjianyoung.candyhouse.itemFrag

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.shenjianyoung.candyhouse.R
import com.shenjianyoung.candyhouse.adapter.ProcessedOrderPagerAdapter
import com.shenjianyoung.candyhouse.databinding.FragmentProcessedOrderBinding

class ProcessedOrderFragment : Fragment(R.layout.fragment_processed_order) {

    private var __binding: FragmentProcessedOrderBinding? = null
    private val binding get() = __binding!!


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        __binding = FragmentProcessedOrderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewPager.adapter = ProcessedOrderPagerAdapter(childFragmentManager)
        binding.tabLayout.setupWithViewPager(binding.viewPager)


    }

}