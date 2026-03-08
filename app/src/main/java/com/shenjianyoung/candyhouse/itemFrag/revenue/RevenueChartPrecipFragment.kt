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
import com.shenjianyoung.candyhouse.databinding.FragmentRevenuePrecipBinding
import com.shenjianyoung.candyhouse.logUtils.Logger
import com.shenjianyoung.candyhouse.utils.TimeUtils
import com.shenjianyoung.candyhouse.utils.ToastUtils
import com.shenjianyoung.candyhouse.viewmodel.RevenueViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class RevenueChartPrecipFragment : RevenueChartBaseFragment(R.layout.fragment_revenue_precip) {
    private val TAG = "RevenueChartPrecipFragment"

    private var __binding: FragmentRevenuePrecipBinding? = null
    private val binding get() = __binding!!

    // 与parentFragment共享
    private val viewModel by viewModels<RevenueViewModel>({ requireParentFragment() })

    private var currentYear = TimeUtils.getYesterdayYear()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        __binding = FragmentRevenuePrecipBinding.inflate(inflater, container, false)
        return binding.root
    }

    private var debounceJob: Job? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.precipRevenueList.observe(viewLifecycleOwner) { revenueList ->
            binding.loadingMask.isVisible = false
            renderRevenue()
            binding.tvMaxRevenue.isVisible = false
            binding.tvMinRevenue.isVisible = false
            binding.tvTotalRevenue.isVisible = false
            if (revenueList.isNotEmpty()) {
                val maxByOrNull = revenueList.maxByOrNull { it.avg_revenue }
                val minByOrNull = revenueList.minByOrNull { it.avg_revenue }
                if (maxByOrNull != null) {
                    binding.tvMaxRevenue.isVisible = true
                    binding.tvMaxRevenue.text =
                        "最高平均营收的降雨量：${maxByOrNull.precip_round} mm，平均营收： ￥${maxByOrNull.avg_revenue}，天数： ${maxByOrNull.days}天"
                }
                if (minByOrNull != null) {
                    binding.tvMinRevenue.isVisible = true
                    binding.tvMinRevenue.text =
                        "最低平均营收的降雨量：${minByOrNull.precip_round} mm，平均营收： ￥${minByOrNull.avg_revenue}，天数： ${minByOrNull.days}天"
                }
                val total = revenueList.sumOf { it.avg_revenue.toDouble() * it.days }.toFloat()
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

    override fun markerViewText(entry: Entry?): String {
        if (entry != null) {
            val find = viewModel.precipRevenueList.value?.find { precipRevenue ->
                precipRevenue.precip_round == entry.x.toInt()
            }
            if (find != null) {
                return "¥${entry.y}，${find.days}天"
            }
        }
        return "暂无数据"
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
        viewModel.loadPrecip(year)
    }

    private fun updateTitle() {
        binding.tvYear.text = "${currentYear}年"
    }

    override fun getValueFormatter(): ValueFormatter {
        return object : ValueFormatter() {
            override fun getFormattedValue(value: Float) = "${value.toInt()}mm"
        }
    }


    override fun getEntryList(): List<Entry> {
        val map = viewModel.precipRevenueList.value?.map {
            Entry(it.precip_round.toFloat(), it.avg_revenue)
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