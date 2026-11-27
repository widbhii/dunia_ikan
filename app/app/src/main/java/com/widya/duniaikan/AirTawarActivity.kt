package com.widya.duniaikan

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity

class AirTawarActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val intent = Intent(this, KatalogActivity::class.java)
        intent.putExtra("water_type", "freshwater")

        startActivity(intent)
        finish()
    }
}
