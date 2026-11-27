package com.widya.duniaikan

import android.content.Intent
import android.os.Bundle
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity

class RegisterActivity : ComponentActivity() {

    private var accountType = "buyer"
    private var passwordVisible = false
    private var confirmationVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)
        setupAuthTheme()

        val etNama = findViewById<EditText>(R.id.etNama)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etKonfirmasi = findViewById<EditText>(R.id.etKonfirmasi)
        val etNamaToko = findViewById<EditText>(R.id.etNamaToko)
        val layoutSellerFields = findViewById<LinearLayout>(R.id.layoutSellerFields)
        val cardPembeli = findViewById<LinearLayout>(R.id.cardPembeli)
        val cardPenjual = findViewById<LinearLayout>(R.id.cardPenjual)
        val description = findViewById<TextView>(R.id.tvRegisterDescription)
        val btnDaftar = findViewById<Button>(R.id.btnDaftar)

        fun selectAccountType(type: String) {
            accountType = type
            val isSeller = type == "seller"
            cardPembeli.setBackgroundResource(
                if (isSeller) R.drawable.bg_auth_option else R.drawable.bg_auth_buyer_selected
            )
            cardPenjual.setBackgroundResource(
                if (isSeller) R.drawable.bg_auth_buyer_selected else R.drawable.bg_auth_option
            )
            layoutSellerFields.visibility = if (isSeller) View.VISIBLE else View.GONE
            description.text = if (isSeller) {
                "Ajukan akun penjual untuk membuka toko. Admin akan memverifikasi pengajuan Anda."
            } else {
                "Daftar gratis sebagai pembeli untuk memesan ikan dan menyimpan riwayat konsultasi."
            }
            btnDaftar.text = if (isSeller) "Daftar & Ajukan Penjual" else "Buat Akun"
        }

        cardPembeli.setOnClickListener { selectAccountType("buyer") }
        cardPenjual.setOnClickListener { selectAccountType("seller") }

        findViewById<TextView>(R.id.tvTogglePassword).setOnClickListener {
            val cursor = etPassword.selectionStart
            passwordVisible = !passwordVisible
            etPassword.transformationMethod = if (passwordVisible) {
                HideReturnsTransformationMethod.getInstance()
            } else {
                PasswordTransformationMethod.getInstance()
            }
            etPassword.setSelection(cursor.coerceAtLeast(0))
        }

        findViewById<TextView>(R.id.tvToggleKonfirmasi).setOnClickListener {
            val cursor = etKonfirmasi.selectionStart
            confirmationVisible = !confirmationVisible
            etKonfirmasi.transformationMethod = if (confirmationVisible) {
                HideReturnsTransformationMethod.getInstance()
            } else {
                PasswordTransformationMethod.getInstance()
            }
            etKonfirmasi.setSelection(cursor.coerceAtLeast(0))
        }

        btnDaftar.setOnClickListener {
            val nama = etNama.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()
            val konfirmasi = etKonfirmasi.text.toString()

            when {
                nama.isEmpty() -> {
                    etNama.error = "Nama lengkap wajib diisi"
                    etNama.requestFocus()
                }
                email.isEmpty() -> {
                    etEmail.error = "Email wajib diisi"
                    etEmail.requestFocus()
                }
                !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                    etEmail.error = "Format email tidak valid"
                    etEmail.requestFocus()
                }
                accountType == "seller" && etNamaToko.text.toString().trim().isEmpty() -> {
                    etNamaToko.error = "Nama toko/farm wajib diisi"
                    etNamaToko.requestFocus()
                }
                password.length < 8 -> {
                    etPassword.error = "Kata sandi minimal 8 karakter"
                    etPassword.requestFocus()
                }
                konfirmasi.isEmpty() -> {
                    etKonfirmasi.error = "Konfirmasi kata sandi wajib diisi"
                    etKonfirmasi.requestFocus()
                }
                password != konfirmasi -> {
                    etKonfirmasi.error = "Kata sandi tidak sama"
                    etKonfirmasi.requestFocus()
                }
                else -> {
                    Toast.makeText(
                        this,
                        if (accountType == "seller") "Pengajuan penjual berhasil disiapkan." else "Pendaftaran berhasil disiapkan.",
                        Toast.LENGTH_SHORT
                    ).show()

                    // Sprint 1: kembali ke Login; belum menyimpan akun ke server/database.
                    val loginIntent = Intent(this, LoginActivity::class.java).apply {
                        putExtra("registered_email", email)
                    }
                    startActivity(loginIntent)
                    finish()
                }
            }
        }

        findViewById<TextView>(R.id.tvLogin).setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        findViewById<TextView>(R.id.tvBeranda).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        findViewById<TextView>(R.id.btnGoogle).setOnClickListener {
            Toast.makeText(this, "Daftar Google belum dihubungkan.", Toast.LENGTH_SHORT).show()
        }
        findViewById<TextView>(R.id.btnFacebook).setOnClickListener {
            Toast.makeText(this, "Daftar Facebook belum dihubungkan.", Toast.LENGTH_SHORT).show()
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
