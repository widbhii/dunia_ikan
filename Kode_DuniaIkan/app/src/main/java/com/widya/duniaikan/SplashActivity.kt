package com.widya.duniaikan

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity

class SplashActivity : ComponentActivity() {

    private val handler = Handler(Looper.getMainLooper())

    private val splashRunnable = Runnable {
        if (!isFinishing && !isDestroyed) {
            // Home sekarang menggunakan MainActivity native.
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Layout Splash tidak diubah.
        setContentView(R.layout.activity_splash)
        handler.postDelayed(splashRunnable, 2500)
    }

    override fun onDestroy() {
        handler.removeCallbacks(splashRunnable)
        super.onDestroy()
    }
}
