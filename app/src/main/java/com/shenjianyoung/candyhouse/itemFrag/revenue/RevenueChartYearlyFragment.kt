package com.shenjianyoung.candyhouse.itemFrag.revenue

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.formatter.ValueFormatter
import com.shenjianyoung.candyhouse.R
import com.shenjianyoung.candyhouse.databinding.FragmentRevenueYearlyBinding
import com.shenjianyoung.candyhouse.logUtils.Logger
import com.shenjianyoung.candyhouse.viewmodel.RevenueViewModel

class RevenueChartYearlyFragment : RevenueChartBaseFragment(R.layout.fragment_revenue_yearly) {
    private val TAG = "RevenueChartYearlyFragment"

    private var __binding: FragmentRevenueYearlyBinding? = null
    private val binding get() = __binding!!

    // 与parentFragment共享
    private val viewModel by viewModels<RevenueViewModel>({ requireParentFragment() })

    private var year: Int? = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        __binding = FragmentRevenueYearlyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.yearlyRevenueList.observe(viewLifecycleOwner) { revenueList ->
            binding.loadingMask.isVisible = false
            renderRevenue()
            binding.tvMaxRevenue.isVisible = false
            binding.tvMinRevenue.isVisible = false
            binding.tvTotalRevenue.isVisible = false
            if (revenueList.isNotEmpty()) {
                val maxByOrNull = revenueList.maxByOrNull { it.amount }
                val minByOrNull = revenueList.minByOrNull { it.amount }
                if (maxByOrNull != null) {
                    binding.tvMaxRevenue.isVisible = true
                    binding.tvMaxRevenue.text = "最高年营收：${maxByOrNull.year}年，￥${maxByOrNull.amount}"
                }
                if (minByOrNull != null) {
                    binding.tvMinRevenue.isVisible = true
                    binding.tvMinRevenue.text = "最低年营收：${minByOrNull.year}年，￥${minByOrNull.amount}"
                }
                val total = revenueList.sumOf { it.amount.toDouble() }.toFloat()
                binding.tvTotalRevenue.isVisible = true
                binding.tvTotalRevenue.text = "五年总计营收：￥${total}"
            }
        }

        tryLoading()
    }

    fun tryLoading() {
        binding.loadingMask.isVisible = true
        viewModel.loadYearly()
    }


    override fun getValueFormatter(): ValueFormatter {
        return object : ValueFormatter() {
            override fun getFormattedValue(value: Float) = "${value.toInt()}年"
        }
    }


    override fun getEntryList(): List<Entry> {
        val map = viewModel.yearlyRevenueList.value?.map {
            Entry(it.year.toFloat(), it.amount)
        }
        Logger.i(TAG, map?.size.toString())
        if (map == null) {
            return mutableListOf()
        }
        return map
    }

    override fun getLineChar(): LineChart {
        return binding.lineChart
    }

    override fun onDestroy() {
        super.onDestroy()
        __binding = null
    }
}