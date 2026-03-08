package com.shenjianyoung.candyhouse.itemFrag.revenue

import android.graphics.Color
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.TextView
import androidx.annotation.LayoutRes
import androidx.fragment.app.Fragment
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import com.github.mikephil.charting.highlight.Highlight
import com.shenjianyoung.candyhouse.R

abstract class RevenueChartBaseFragment(@LayoutRes contentLayoutId: Int) :
    Fragment(contentLayoutId) {

    abstract fun getValueFormatter(): ValueFormatter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        initRevenueChart(getLineChar())
    }


    fun initRevenueChart(chart: LineChart) {
        chart.description.isEnabled = false
        chart.legend.isEnabled = false
        chart.setTouchEnabled(true)
        chart.isDragEnabled = true
        chart.setScaleEnabled(false)
        chart.setPinchZoom(false)
        // 保证最后一个坐标的显示空间
        chart.setExtraOffsets(12f, 12f, 12f, 20f)

        chart.axisRight.isEnabled = false

        chart.axisLeft.apply {
            axisMinimum = 0f
            setDrawAxisLine(false)
            setDrawGridLines(true)
            gridColor = Color.parseColor("#F0F0F0")
            textColor = Color.parseColor("#8D6E63")
            textSize = 11f
        }

        chart.xAxis.apply {
            position = XAxis.XAxisPosition.BOTTOM
            granularity = 1f
            setDrawAxisLine(false)
            setDrawGridLines(false)
            textColor = Color.parseColor("#8D6E63")
            textSize = 11f
        }

        chart.setNoDataText("暂无营收数据")
        chart.setNoDataTextColor(Color.parseColor("#BCAAA4"))

        chart.xAxis.valueFormatter = getValueFormatter()

        val customMarkerView = object : CustomMarkerView(context, R.layout.marker_revenue, chart) {
            override fun refreshContent(e: Entry?, highlight: Highlight?) {
                findViewById<TextView>(R.id.tvValue).text = markerViewText(e)
                super.refreshContent(e, highlight)
            }
        }
        chart.marker = customMarkerView

        chart.setOnTouchListener { v, event ->

            when (event.action) {
                MotionEvent.ACTION_MOVE -> {
                    // 滑动中隐藏markerview
                    chart.highlightValues(null)
                }
            }

            false  // 不要拦截事件
        }

    }

    protected open fun markerViewText(e: Entry?) = "¥${e?.y}"

    // 必须提供已排序的数据
    abstract fun getEntryList(): List<Entry>

    abstract fun getLineChar(): LineChart

    fun renderRevenue() {
        val entries = getEntryList()
        val lineChart = getLineChar()
        if (entries.isNotEmpty()) {
            val dataSet = LineDataSet(entries, "").apply {
                color = Color.parseColor("#FF8A65")
                lineWidth = 2.5f
                mode = LineDataSet.Mode.LINEAR

                setDrawCircles(true)
                circleRadius = 4f
                setCircleColor(Color.parseColor("#FF7043"))
                setDrawCircleHole(false)

                setDrawValues(false)

                setDrawFilled(true)
                fillColor = Color.parseColor("#FFCCBC")
                fillAlpha = 90
            }

            lineChart.data = LineData(dataSet)

//            lineChart.xAxis.axisMinimum = 0f
            //留白，保证坐标的充分展示
            lineChart.xAxis.axisMaximum = entries.last().x + 0.5f

            // 👇 核心：X 轴滚动
            lineChart.setVisibleXRangeMaximum(7f)
            lineChart.moveViewToX(entries.last().x)
        } else {
            lineChart.data = null
        }
        lineChart.invalidate()
    }


}