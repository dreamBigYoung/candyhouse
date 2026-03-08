package com.shenjianyoung.candyhouse.itemFrag.revenue

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.shenjianyoung.candyhouse.R
import com.shenjianyoung.candyhouse.adapter.RevenuePagrAdapter
import com.shenjianyoung.candyhouse.databinding.FragmentRevenueBinding

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import androidx.viewpager.widget.ViewPager

class RevenueFragment : Fragment(R.layout.fragment_revenue) {
    private var __binding: FragmentRevenueBinding? = null
    private val binding get() = __binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        __binding = FragmentRevenueBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.viewPager.adapter = RevenuePagrAdapter(fm = childFragmentManager)
        binding.tabLayout.setupWithViewPager(binding.viewPager)
    }

    override fun onDestroy() {
        super.onDestroy()
        __binding = null
    }
}


class NoScrollViewPager(context: Context, attrs: AttributeSet?) : ViewPager(context, attrs) {

    private var isScrollable = false // 默认为 false，禁止滑动

    override fun onTouchEvent(ev: MotionEvent?): Boolean {
        // 返回 false，表示不处理触摸事件
        return isScrollable && super.onTouchEvent(ev)
    }

    override fun onInterceptTouchEvent(ev: MotionEvent?): Boolean {
        // 返回 false，表示不拦截触摸事件，事件不会传递给滑动逻辑
        return isScrollable && super.onInterceptTouchEvent(ev)
    }

    fun setScrollable(scrollable: Boolean) {
        this.isScrollable = scrollable
    }
}

