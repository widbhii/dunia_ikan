package com.widya.duniaikan

import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity

class LoginActivity : ComponentActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var cbRemember: CheckBox
    private lateinit var btnLogin: Button
    private lateinit var tvTogglePassword: TextView
    private lateinit var btnAuthTheme: ImageView
    private lateinit var authRoot: ScrollView

    private var passwordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        initViews()
        applyAuthTheme()
        setupTheme()
        setupPasswordToggle()
        setupActions()
        loadRegisteredEmail()
    }

    private fun initViews() {
        authRoot = findViewById(R.id.authRoot)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        cbRemember = findViewById(R.id.cbRemember)
        btnLogin = findViewById(R.id.btnLogin)
        tvTogglePassword = findViewById(R.id.tvTogglePassword)
        btnAuthTheme = findViewById(R.id.btnAuthTheme)
    }

    private fun applyAuthTheme() {
        AuthTheme.apply(
            activity = this,
            root = authRoot,
            themeButton = btnAuthTheme
        )
    }

    private fun setupTheme() {
        btnAuthTheme.setOnClickListener {
            AuthTheme.toggle(this)
            applyAuthTheme()

            val message = if (AuthTheme.isLight(this)) {
                "Mode terang dipilih"
            } else {
                "Mode gelap dipilih"
            }

            Toast.makeText(
                this,
                message,
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun setupPasswordToggle() {
        tvTogglePassword.setOnClickListener {
            passwordVisible = !passwordVisible

            if (passwordVisible) {
                etPassword.transformationMethod =
                    HideReturnsTransformationMethod.getInstance()

                tvTogglePassword.text = "◎"
            } else {
                etPassword.transformationMethod =
                    PasswordTransformationMethod.getInstance()

                tvTogglePassword.text = "◉"
            }

            etPassword.setSelection(etPassword.text.length)
        }
    }

    private fun setupActions() {

        // LOGIN
        btnLogin.setOnClickListener {
            login()
        }

        // DAFTAR -> REGISTER
        findViewById<TextView>(R.id.tvDaftar)?.setOnClickListener {
            startActivity(
                Intent(this, RegisterActivity::class.java)
            )
        }

        // BERANDA -> MAIN ACTIVITY
        findViewById<TextView>(R.id.tvBeranda)?.setOnClickListener {
            startActivity(
                Intent(this, MainActivity::class.java)
            )
            finish()
        }

        // LUPA PASSWORD
        findViewById<TextView>(R.id.tvLupaPassword)?.setOnClickListener {
            Toast.makeText(
                this,
                "Fitur lupa kata sandi belum tersedia.",
                Toast.LENGTH_SHORT
            ).show()
        }

        // GOOGLE
        // Menggunakan View, bukan TextView,
        // karena tombol Google berupa LinearLayout.
        findViewById<LinearLayout>(R.id.btnGoogle)?.setOnClickListener {
            Toast.makeText(
                this,
                "Login Google belum dihubungkan.",
                Toast.LENGTH_SHORT
            ).show()
        }

        // FACEBOOK
        // Menggunakan View agar aman jika XML memakai LinearLayout.
        findViewById<android.view.View>(R.id.btnFacebook)?.setOnClickListener {
            Toast.makeText(
                this,
                "Login Facebook belum dihubungkan.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun loadRegisteredEmail() {
        val registeredEmail =
            intent.getStringExtra("registered_email")

        if (!registeredEmail.isNullOrBlank()) {
            etEmail.setText(registeredEmail)
            etPassword.requestFocus()
        }
    }

    private fun login() {
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString()

        if (email.isEmpty()) {
            etEmail.error = "Email wajib diisi"
            etEmail.requestFocus()
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS
                .matcher(email).matches()
        ) {
            etEmail.error = "Format email tidak valid"
            etEmail.requestFocus()
            return
        }

        if (password.isEmpty()) {
            etPassword.error = "Kata sandi wajib diisi"
            etPassword.requestFocus()
            return
        }

        UserSession.saveEmail(this, email)

        Toast.makeText(
            this,
            "Berhasil masuk",
            Toast.LENGTH_SHORT
        ).show()

        val destination = if (
            intent.getBooleanExtra("checkout_after_login", false)
        ) {
            CartActivity::class.java
        } else {
            MainActivity::class.java
        }

        val nextIntent = Intent(this, destination).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_NEW_TASK
        }

        startActivity(nextIntent)
        finish()
    }
}
