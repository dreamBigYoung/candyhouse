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
import com.shenjianyoung.candyhouse.databinding.FragmentRevenueDailyBinding
import com.shenjianyoung.candyhouse.logUtils.Logger
import com.shenjianyoung.candyhouse.utils.TimeUtils
import com.shenjianyoung.candyhouse.utils.ToastUtils
import com.shenjianyoung.candyhouse.viewmodel.RevenueViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate

class RevenueChartDailyFragment : RevenueChartBaseFragment(R.layout.fragment_revenue_daily) {
    private val TAG = "RevenueChartDailyFragment"

    private var __binding: FragmentRevenueDailyBinding? = null
    private val binding get() = __binding!!

    // 与parentFragment共享
    private val viewModel by viewModels<RevenueViewModel>({ requireParentFragment() })

    //今日信息明日展示
    private var currentYear = TimeUtils.getYesterdayYear()
    private var currentMonth = TimeUtils.getYesterdayMonth()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        __binding = FragmentRevenueDailyBinding.inflate(inflater, container, false)
        return binding.root
    }

    private var debounceJob: Job? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.dailyRevenueList.observe(viewLifecycleOwner) { revenueList ->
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
                    binding.tvMaxRevenue.text = "本月最高营收：${maxByOrNull.day}日，￥${maxByOrNull.amount}"
                }
                if (minByOrNull != null) {
                    binding.tvMinRevenue.isVisible = true
                    binding.tvMinRevenue.text = "本月最低营收：${minByOrNull.day}日，￥${minByOrNull.amount}"
                }
                val total = revenueList.sumOf { it.amount.toDouble() }.toFloat()
                binding.tvTotalRevenue.isVisible = true
                binding.tvTotalRevenue.text = "本月总计营收：￥${total}"
            }
        }
        binding.btnPrev.setOnClickListener() {
            // 取消上一个任务，防止短时间内重复点击
            debounceJob?.cancel()
            debounceJob = lifecycleScope.launch {
                delay(500)
                changeMonth(-1)
            }
        }

        binding.btnNext.setOnClickListener() {
            debounceJob?.cancel()
            debounceJob = lifecycleScope.launch {
                delay(500)
                changeMonth(1)
            }
        }

        binding.tvMonth.setOnClickListener {
            showMonthPicker()
        }

        updateTitle()

        tryLoading(currentYear, currentMonth)
    }

    private fun showMonthPicker() {
        val datePicker = DatePickerDialog(
            requireContext(),
            { _, year, month, _ ->
                if ((year > TimeUtils.getYesterdayYear()) || (year == TimeUtils.getYesterdayYear() && (month + 1) > TimeUtils.getYesterdayMonth())) {
                    ToastUtils.showShort("暂无数据")
                    return@DatePickerDialog
                }

                currentYear = year
                currentMonth = month + 1
                updateTitle()
                tryLoading(currentYear, currentMonth)
            },
            currentYear,
            currentMonth - 1,
            1
        )

        datePicker.show()
    }


    private fun changeMonth(offset: Int) {
        val newDate = LocalDate.of(currentYear, currentMonth, 1)
            .plusMonths(offset.toLong())

        val yesterday = LocalDate.now().minusDays(1)

        if (newDate.isAfter(yesterday.withDayOfMonth(1))) {
            // 不允许查看查看超过昨天的月份
            ToastUtils.showShort("暂无数据")
            return
        }

        currentYear = newDate.year
        currentMonth = newDate.monthValue

        updateTitle()
        tryLoading(currentYear, currentMonth)
    }


    private fun updateTitle() {
        binding.tvMonth.text = "${currentYear}年${currentMonth}月"
    }

    fun tryLoading(year: Int, month: Int) {
        binding.loadingMask.isVisible = true
        viewModel.loadDaily(month, year)
    }


    override fun getValueFormatter(): ValueFormatter {
        return object : ValueFormatter() {
            override fun getFormattedValue(value: Float) = "${value.toInt()}日"
        }
    }


    override fun getEntryList(): List<Entry> {
        val map = viewModel.dailyRevenueList.value?.map {
            Entry(it.day.toFloat(), it.amount)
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