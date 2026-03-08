package com.shenjianyoung.candyhouse.itemFrag.revenue

import android.content.Context
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.MarkerView
import com.github.mikephil.charting.utils.MPPointF


open class CustomMarkerView(context: Context?, layoutResource: Int, chart: LineChart) :
    MarkerView(context, layoutResource) {
    init {
        chartView = chart
    }

    override fun getOffsetForDrawingAtPoint(posX: Float, posY: Float): MPPointF? {
        // 获取 Marker 的宽度
        val width = width.toFloat()
        val offset = offset // 获取构造函数设置的默认偏移

        // 如果当前 X 坐标 + Marker 宽度超过了图表宽度，则向左偏移
        if (posX + width + offset.x > chartView.width) {
            offset.x = -width // 完全反向展示
        } else {
            offset.x = -(width / 2) // 居中展示
        }


        return offset
    }

}