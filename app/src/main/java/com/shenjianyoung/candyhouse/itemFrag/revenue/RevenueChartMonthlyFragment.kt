package com.shenjianyoung.candyhouse.itemFrag.revenue

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.formatter.ValueFormatter
import com.shenjianyoung.candyhouse.R
import com.shenjianyoung.candyhouse.databinding.FragmentRevenueMonthlyBinding
import com.shenjianyoung.candyhouse.logUtils.Logger
import com.shenjianyoung.candyhouse.utils.TimeUtils
import com.shenjianyoung.candyhouse.utils.ToastUtils
import com.shenjianyoung.candyhouse.viewmodel.RevenueViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class RevenueChartMonthlyFragment : RevenueChartBaseFragment(R.layout.fragment_revenue_monthly) {
    private val TAG = "RevenueChartMonthlyFragment"

    private var __binding: FragmentRevenueMonthlyBinding? = null
    private val binding get() = __binding!!

    // 与parentFragment共享
    private val viewModel by viewModels<RevenueViewModel>({ requireParentFragment() })

    private var currentYear = TimeUtils.getYesterdayYear()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        __binding = FragmentRevenueMonthlyBinding.inflate(inflater, container, false)
        return binding.root
    }

    private var debounceJob: Job? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.monthlyRevenueList.observe(viewLifecycleOwner) { revenueList ->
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
                    binding.tvMaxRevenue.text = "最高月营收：${maxByOrNull.month}月，￥${maxByOrNull.amount}"
                }
                if (minByOrNull != null) {
                    binding.tvMinRevenue.isVisible = true
                    binding.tvMinRevenue.text = "最低月营收：${minByOrNull.month}月，￥${minByOrNull.amount}"
                }
                val total = revenueList.sumOf { it.amount.toDouble() }.toFloat()
                binding.tvTotalRevenue.isVisible = true
                binding.tvTotalRevenue.text = "年度总计营收：￥${total}"
            }
        }

        binding.btnPrev.setOnClickListener() {
            // 取消上一个任务，防止短时间内重复点击
            debounceJob?.cancel()
            debounceJob = lifecycleScope.launch {
                delay(500)
                changeYear(-1)
            }
        }

        binding.tvYear.setOnClickListener() {
            showYearPicker()
        }

        binding.btnNext.setOnClickListener() {
            debounceJob?.cancel()
            debounceJob = lifecycleScope.launch {
                delay(500)
                changeYear(1)
            }
        }

        tryLoading(TimeUtils.getYesterdayYear())
    }

    private fun showYearPicker() {
        val datePicker = DatePickerDialog(
            requireContext(),
            { _, year, _, _ ->
                if (year > TimeUtils.getYesterdayYear()) {
                    ToastUtils.showShort("暂无数据")
                    return@DatePickerDialog
                }

                currentYear = year
                updateTitle()
                tryLoading(currentYear)
            },
            currentYear,
            0,
            1
        )

        datePicker.show()
    }


    private fun changeYear(offset: Int) {
        val newDate = currentYear + offset

        val yesterday = TimeUtils.getYesterdayYear()

        if (newDate > yesterday) {
            // 不允许查看查看超过昨天的年份
            ToastUtils.showShort("暂无数据")
            return
        }

        currentYear = newDate

        updateTitle()
        tryLoading(currentYear)
    }


    fun tryLoading(year: Int) {
        binding.loadingMask.isVisible = true
        viewModel.loadMonthly(year)
    }

    private fun updateTitle() {
        binding.tvYear.text = "${currentYear}年"
    }

    override fun getValueFormatter(): ValueFormatter {
        return object : ValueFormatter() {
            override fun getFormattedValue(value: Float) = "${value.toInt()}月"
        }
    }


    override fun getEntryList(): List<Entry> {
        val map = viewModel.monthlyRevenueList.value?.map {
            Entry(it.month.toFloat(), it.amount)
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