package com.lvinagre.christmasbags

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.google.firebase.ktx.Firebase
import com.google.firebase.messaging.FirebaseMessaging

/*
 * Base class for Navigation component (Android Jetpack)
 */
class NavHostActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        FirebaseMessaging.getInstance().subscribeToTopic(getString(R.string.notification_default_topic))
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nav_host)
    }
}
