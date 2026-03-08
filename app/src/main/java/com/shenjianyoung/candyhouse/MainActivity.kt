package com.shenjianyoung.candyhouse

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.navigation.NavOptions
import androidx.navigation.findNavController
import com.shenjianyoung.candyhouse.dataoperation.LoginStateManager
import com.shenjianyoung.candyhouse.logUtils.LogFileWriter

class MainActivity : AppCompatActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        LoginStateManager.observeLogout(this){
            navigateToSplash()
        }
    }
    private fun navigateToSplash(){
        val navController = findNavController(R.id.nav_host)
        //clear task
        navController.navigate(
            R.id.splashFragment,
            null,
            NavOptions.Builder()
                .setPopUpTo(navController.graph.startDestination, true)
                .build()
        )
    }

    override fun onStop() {
        super.onStop()
        LogFileWriter.flushToFile()
    }
}
