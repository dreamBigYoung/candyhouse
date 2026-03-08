package com.shenjianyoung.candyhouse

import android.app.Application
import android.content.Context
import com.shenjianyoung.candyhouse.dataoperation.TokenManager
import com.shenjianyoung.candyhouse.logUtils.CrashFileWriter
import com.shenjianyoung.candyhouse.logUtils.CrashHandler
import com.shenjianyoung.candyhouse.logUtils.CrashLogUploader
import com.shenjianyoung.candyhouse.logUtils.LogFileWriter

class CandyHouseApp : Application() {
    companion object {
        lateinit var context: Context
            private set
    }

    override fun onCreate() {
        super.onCreate()
        context=applicationContext

        TokenManager.init(this@CandyHouseApp)

        // 初始化日志文件系统
        LogFileWriter.init(this)
        // 注册崩溃处理器
        registerCrashHandler()

        // 记录崩溃日志
        CrashFileWriter.init(this)
        // 检查崩溃日志并上传
        CrashLogUploader.tryUpload(this)

    }

    private fun registerCrashHandler() {
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler(
            CrashHandler(defaultHandler)
        )
    }
}