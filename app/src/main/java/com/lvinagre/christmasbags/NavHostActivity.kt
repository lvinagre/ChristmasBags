package com.lvinagre.christmasbags

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle

/*
 * Base class for Navigation component (Android Jetpack)
 */
class NavHostActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nav_host)
    }
}
