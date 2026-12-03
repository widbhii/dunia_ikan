package com.widya.duniaikan

import android.os.Bundle
import android.view.Gravity
import android.widget.TextView
import androidx.activity.ComponentActivity

class SellerDashboardActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val title = TextView(this).apply {
            text = "Dashboard Penjual DuniaIkan\n\nSelamat datang, ${UserSession.getName(this@SellerDashboardActivity) ?: "Penjual"}!"
            textSize = 20f
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
        }

        setContentView(title)
    }
}
