package com.widya.duniaikan

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.ComponentActivity

class ProfileActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        GlobalNavbar.setup(this, "profile")

        setupProfile()
        applyTheme()
    }

    private fun setupProfile() {
        findViewById<TextView>(R.id.btnProfileLogin)
            .setOnClickListener {
                startActivity(
                    Intent(this, LoginActivity::class.java)
                )
            }

        findViewById<TextView>(R.id.btnProfileRegister)
            .setOnClickListener {
                startActivity(
                    Intent(this, RegisterActivity::class.java)
                )
            }
    }

    private fun applyTheme() {
        val light = GlobalNavbar.isLightTheme(this)

        val root = findViewById<View>(R.id.profileRoot)
        val hero = findViewById<View>(R.id.profileHero)
        val card = findViewById<View>(R.id.profileAccountCard)
        val avatar = findViewById<View>(R.id.profileAvatar)

        val title = findViewById<TextView>(R.id.tvProfileTitle)
        val subtitle = findViewById<TextView>(R.id.tvProfileSubtitle)
        val accountTitle = findViewById<TextView>(R.id.tvAccountTitle)
        val accountDescription =
            findViewById<TextView>(R.id.tvAccountDescription)
        val status = findViewById<TextView>(R.id.tvProfileStatus)
        val login = findViewById<TextView>(R.id.btnProfileLogin)
        val register = findViewById<TextView>(R.id.btnProfileRegister)
        val info = findViewById<TextView>(R.id.tvProfileInfo)

        root.setBackgroundColor(
            if (light) Color.rgb(246, 249, 253)
            else Color.rgb(7, 19, 38)
        )

        hero.background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            if (light) {
                intArrayOf(
                    Color.rgb(37, 139, 183),
                    Color.rgb(19, 67, 111)
                )
            } else {
                intArrayOf(
                    Color.rgb(10, 43, 75),
                    Color.rgb(5, 19, 39)
                )
            }
        )

        card.background = GradientDrawable().apply {
            cornerRadius = dp(20).toFloat()
            setColor(
                if (light) Color.WHITE
                else Color.rgb(15, 34, 59)
            )
            setStroke(
                dp(1),
                if (light) Color.rgb(225, 233, 243)
                else Color.rgb(38, 62, 91)
            )
        }

        avatar.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.rgb(85, 201, 237))
        }

        title.setTextColor(Color.WHITE)
        subtitle.setTextColor(Color.rgb(220, 237, 248))

        accountTitle.setTextColor(
            if (light) Color.rgb(29, 45, 68)
            else Color.WHITE
        )

        accountDescription.setTextColor(
            if (light) Color.rgb(100, 116, 139)
            else Color.rgb(177, 194, 215)
        )

        status.setTextColor(
            if (light) Color.rgb(30, 133, 104)
            else Color.rgb(111, 224, 183)
        )

        info.setTextColor(
            if (light) Color.rgb(100, 116, 139)
            else Color.rgb(158, 177, 201)
        )

        login.background = GradientDrawable().apply {
            cornerRadius = dp(12).toFloat()
            setColor(Color.rgb(43, 160, 207))
        }

        register.background = GradientDrawable().apply {
            cornerRadius = dp(12).toFloat()
            setColor(Color.TRANSPARENT)
            setStroke(
                dp(1),
                if (light) Color.rgb(43, 160, 207)
                else Color.rgb(85, 201, 237)
            )
        }

        login.setTextColor(Color.WHITE)
        register.setTextColor(
            if (light) Color.rgb(31, 125, 169)
            else Color.rgb(85, 201, 237)
        )
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
