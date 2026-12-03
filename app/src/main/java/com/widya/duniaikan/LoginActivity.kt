package com.widya.duniaikan

import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity

class LoginActivity : ComponentActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var cbRemember: CheckBox
    private lateinit var tvTogglePassword: TextView
    private lateinit var tvLupaPassword: TextView
    private lateinit var tvDaftar: TextView
    private lateinit var tvBeranda: TextView
    private lateinit var btnAuthTheme: ImageView
    private lateinit var btnGoogle: LinearLayout
    private lateinit var btnFacebook: TextView

    private var isPasswordVisible = false
    private var isLoading = false

    private val loginPreferences by lazy {
        getSharedPreferences(
            "login_preferences",
            MODE_PRIVATE
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_login)

        initViews()
        applyAuthTheme()
        loadSavedEmail()
        setupListeners()
    }

    private fun initViews() {
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        cbRemember = findViewById(R.id.cbRemember)

        tvTogglePassword =
            findViewById(R.id.tvTogglePassword)

        tvLupaPassword =
            findViewById(R.id.tvLupaPassword)

        tvDaftar = findViewById(R.id.tvDaftar)
        tvBeranda = findViewById(R.id.tvBeranda)

        btnAuthTheme =
            findViewById(R.id.btnAuthTheme)

        btnGoogle = findViewById(R.id.btnGoogle)
        btnFacebook = findViewById(R.id.btnFacebook)
    }

    private fun applyAuthTheme() {
        val root = findViewById<View>(
            R.id.authRoot
        )

        val card = findViewById<ViewGroup>(
            R.id.authCard
        )

        AuthTheme.apply(
            activity = this,
            root = root,
            card = card,
            themeButton = btnAuthTheme
        )
    }

    private fun setupListeners() {

        btnLogin.setOnClickListener {
            performLogin()
        }

        tvTogglePassword.setOnClickListener {
            togglePassword()
        }

        tvDaftar.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    RegisterActivity::class.java
                )
            )
        }

        // Beranda menuju MainActivity.
        tvBeranda.setOnClickListener {
            val intent = Intent(
                this,
                MainActivity::class.java
            ).apply {
                flags =
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
            }

            startActivity(intent)
            finish()
        }

        tvLupaPassword.setOnClickListener {
            Toast.makeText(
                this,
                "Fitur lupa password belum tersedia.",
                Toast.LENGTH_SHORT
            ).show()
        }

        btnGoogle.setOnClickListener {
            Toast.makeText(
                this,
                "Login Google belum terintegrasi.",
                Toast.LENGTH_SHORT
            ).show()
        }

        btnFacebook.setOnClickListener {
            Toast.makeText(
                this,
                "Login Facebook belum terintegrasi.",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Tombol gelap dan terang.
        btnAuthTheme.setOnClickListener {
            AuthTheme.toggle(this)
        }
    }

    private fun loadSavedEmail() {
        val savedEmail = loginPreferences.getString(
            "remembered_email",
            ""
        ).orEmpty()

        if (savedEmail.isNotBlank()) {
            etEmail.setText(savedEmail)
            cbRemember.isChecked = true
        }
    }

    private fun togglePassword() {
        isPasswordVisible = !isPasswordVisible

        if (isPasswordVisible) {
            etPassword.transformationMethod =
                HideReturnsTransformationMethod.getInstance()

            tvTogglePassword.text = "Sembunyikan"
        } else {
            etPassword.transformationMethod =
                PasswordTransformationMethod.getInstance()

            tvTogglePassword.text = "Tampilkan"
        }

        etPassword.setSelection(
            etPassword.text.length
        )
    }

    private fun performLogin() {

        if (isLoading) return

        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString()

        if (email.isBlank()) {
            etEmail.error = "Email harus diisi"
            etEmail.requestFocus()
            return
        }

        if (password.isBlank()) {
            etPassword.error = "Password harus diisi"
            etPassword.requestFocus()
            return
        }

        if (
            !android.util.Patterns.EMAIL_ADDRESS
                .matcher(email)
                .matches()
        ) {
            etEmail.error = "Format email tidak valid"
            etEmail.requestFocus()
            return
        }

        isLoading = true
        btnLogin.isEnabled = false
        btnLogin.alpha = 0.6f
        btnLogin.text = "Memproses..."

        ApiClient.login(
            email,
            password,
            object : ApiClient.ApiCallback {

                override fun onResult(
                    result: ApiClient.ApiResult
                ) {
                    runOnUiThread {

                        isLoading = false

                        btnLogin.isEnabled = true
                        btnLogin.alpha = 1f
                        btnLogin.text = "Masuk"

                        if (!result.success) {
                            Toast.makeText(
                                this@LoginActivity,
                                result.message,
                                Toast.LENGTH_LONG
                            ).show()

                            return@runOnUiThread
                        }

                        val responseData = result.data

                        val token = responseData
                            ?.optString("token")
                            .orEmpty()

                        val user = responseData
                            ?.optJSONObject("user")

                        if (token.isBlank() || user == null) {
                            Toast.makeText(
                                this@LoginActivity,
                                "Data login dari server tidak lengkap.",
                                Toast.LENGTH_LONG
                            ).show()

                            return@runOnUiThread
                        }

                        val name = user.optString(
                            "name",
                            ""
                        )

                        val userEmail = user.optString(
                            "email",
                            email
                        )

                        val role = user.optString(
                            "role",
                            "buyer"
                        )

                        val sellerStatus = user.optString(
                            "seller_status",
                            "none"
                        )

                        // Simpan sesi pengguna.
                        UserSession.saveSession(
                            context = this@LoginActivity,
                            token = token,
                            email = userEmail,
                            name = name,
                            role = role,
                            sellerStatus = sellerStatus
                        )

                        // Remember Me.
                        if (cbRemember.isChecked) {
                            loginPreferences.edit()
                                .putString(
                                    "remembered_email",
                                    userEmail
                                )
                                .apply()
                        } else {
                            loginPreferences.edit()
                                .remove("remembered_email")
                                .apply()
                        }

                        Toast.makeText(
                            this@LoginActivity,
                            "Login berhasil. Selamat datang, $name!",
                            Toast.LENGTH_SHORT
                        ).show()

                        navigateAfterLogin(role)
                    }
                }
            }
        )
    }

    private fun navigateAfterLogin(role: String) {

        val checkoutAfterLogin =
            intent.getBooleanExtra(
                "checkout_after_login",
                false
            )

        if (checkoutAfterLogin) {

            val cartIntent = Intent(
                this,
                CartActivity::class.java
            ).apply {
                putExtra(
                    "continue_checkout",
                    true
                )
            }

            startActivity(cartIntent)
            finish()
            return
        }

        val destination = if (
            role.equals("seller", ignoreCase = true)
        ) {
            SellerDashboardActivity::class.java
        } else {
            MainActivity::class.java
        }

        startActivity(
            Intent(this, destination)
        )

        finish()
    }
}
