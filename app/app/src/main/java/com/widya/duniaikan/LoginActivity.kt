package com.widya.duniaikan

import android.content.Intent
import android.os.Bundle
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity

class LoginActivity : ComponentActivity() {

    private var passwordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        setupAuthTheme()

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val cbRemember = findViewById<CheckBox>(R.id.cbRemember)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val tvDaftar = findViewById<TextView>(R.id.tvDaftar)
        val tvBeranda = findViewById<TextView>(R.id.tvBeranda)
        val tvLupaPassword = findViewById<TextView>(R.id.tvLupaPassword)
        val tvTogglePassword = findViewById<TextView>(R.id.tvTogglePassword)

        // Email dari halaman daftar akan otomatis ditampilkan di form login.
        etEmail.setText(intent.getStringExtra("registered_email") ?: "")

        tvTogglePassword.setOnClickListener {
            val cursor = etPassword.selectionStart
            passwordVisible = !passwordVisible
            etPassword.transformationMethod = if (passwordVisible) {
                HideReturnsTransformationMethod.getInstance()
            } else {
                PasswordTransformationMethod.getInstance()
            }
            etPassword.setSelection(cursor.coerceAtLeast(0))
            tvTogglePassword.text = if (passwordVisible) "◎" else "◉"
        }

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()

            when {
                email.isEmpty() -> {
                    etEmail.error = "Email wajib diisi"
                    etEmail.requestFocus()
                }
                !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                    etEmail.error = "Format email tidak valid"
                    etEmail.requestFocus()
                }
                password.isEmpty() -> {
                    etPassword.error = "Kata sandi wajib diisi"
                    etPassword.requestFocus()
                }
                else -> {
                    // Sprint 1: tombol dan alur navigasi prototipe, belum autentikasi server.
                    val homeIntent = Intent(this, MainActivity::class.java).apply {
                        putExtra("user_email", email)
                        putExtra("remember_me", cbRemember.isChecked)
                    }
                    startActivity(homeIntent)
                    finish()
                }
            }
        }

        tvDaftar.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        tvBeranda.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        tvLupaPassword.setOnClickListener {
            Toast.makeText(this, "Fitur lupa kata sandi akan dikembangkan.", Toast.LENGTH_SHORT).show()
        }

        findViewById<TextView>(R.id.btnGoogle).setOnClickListener {
            Toast.makeText(this, "Login Google belum dihubungkan.", Toast.LENGTH_SHORT).show()
        }
        findViewById<TextView>(R.id.btnFacebook).setOnClickListener {
            Toast.makeText(this, "Login Facebook belum dihubungkan.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        if (findViewById<View>(R.id.authRoot) != null) setupAuthTheme()
    }

    private fun setupAuthTheme() {
        val prefs = getSharedPreferences("dunia_ikan_theme", MODE_PRIVATE)
        var light = prefs.getBoolean("light", false)
        val root = findViewById<View>(R.id.authRoot)
        val card = findViewById<View>(R.id.authCard)
        val toggle = findViewById<TextView>(R.id.btnAuthTheme)
        fun apply() {
            root.setBackgroundColor(if (light) Color.rgb(239, 246, 255) else Color.rgb(7, 13, 27))
            card.background = GradientDrawable().apply {
                setColor(if (light) Color.WHITE else Color.rgb(17, 27, 45))
                cornerRadius = 24f
                setStroke(1, if (light) 0xFFDCEBFA.toInt() else 0xFF33465F.toInt())
            }
            toggle.text = if (light) "☾" else "☀"
            window.statusBarColor = if (light) Color.rgb(7, 48, 94) else Color.rgb(7, 13, 27)
            window.navigationBarColor = if (light) Color.rgb(239, 246, 255) else Color.rgb(7, 13, 27)
            window.decorView.systemUiVisibility = if (light) View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR else 0
        }
        apply()
        toggle.setOnClickListener {
            light = !light
            prefs.edit().putBoolean("light", light).apply()
            apply()
        }
    }
}
