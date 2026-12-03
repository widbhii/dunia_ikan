package com.widya.duniaikan

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity

class RegisterActivity : ComponentActivity() {

    private lateinit var etNama: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etKonfirmasi: EditText
    private lateinit var etNamaToko: EditText
    private lateinit var etCatatanAdmin: EditText

    private lateinit var layoutSellerFields: View
    private lateinit var cardPembeli: View
    private lateinit var cardPenjual: View

    private lateinit var tvRegisterDescription: TextView
    private lateinit var tvTogglePassword: TextView
    private lateinit var tvToggleKonfirmasi: TextView
    private lateinit var tvLogin: TextView
    private lateinit var tvBeranda: TextView

    private lateinit var btnDaftar: Button
    private lateinit var btnAuthTheme: ImageView

    private var selectedRole = "pembeli"
    private var passwordVisible = false
    private var confirmationVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_register)

        initViews()
        applyAuthTheme()
        setupRoleSelection()
        setupPasswordToggle()
        setupActions()
        updateRoleUI()

        btnAuthTheme.setOnClickListener {
            AuthTheme.toggle(this)
        }
    }

    private fun initViews() {
        etNama = findViewById(R.id.etNama)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        etKonfirmasi = findViewById(R.id.etKonfirmasi)
        etNamaToko = findViewById(R.id.etNamaToko)
        etCatatanAdmin = findViewById(R.id.etCatatanAdmin)

        layoutSellerFields =
            findViewById(R.id.layoutSellerFields)

        cardPembeli = findViewById(R.id.cardPembeli)
        cardPenjual = findViewById(R.id.cardPenjual)

        tvRegisterDescription =
            findViewById(R.id.tvRegisterDescription)

        tvTogglePassword =
            findViewById(R.id.tvTogglePassword)

        tvToggleKonfirmasi =
            findViewById(R.id.tvToggleKonfirmasi)

        tvLogin = findViewById(R.id.tvLogin)
        tvBeranda = findViewById(R.id.tvBeranda)

        btnDaftar = findViewById(R.id.btnDaftar)

        btnAuthTheme = findViewById(R.id.btnAuthTheme)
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

    private fun setupRoleSelection() {

        cardPembeli.setOnClickListener {
            selectedRole = "pembeli"
            updateRoleUI()
        }

        cardPenjual.setOnClickListener {
            selectedRole = "penjual"
            updateRoleUI()
        }
    }

    private fun updateRoleUI() {
        val isSeller = selectedRole == "penjual"

        layoutSellerFields.visibility =
            if (isSeller) {
                View.VISIBLE
            } else {
                View.GONE
            }

        tvRegisterDescription.text =
            if (isSeller) {
                "Lengkapi informasi toko untuk mendaftar sebagai penjual."
            } else {
                "Buat akun untuk mulai menjelajahi DuniaIkan."
            }

        cardPembeli.alpha =
            if (isSeller) 0.65f else 1f

        cardPenjual.alpha =
            if (isSeller) 1f else 0.65f
    }

    private fun setupPasswordToggle() {

        tvTogglePassword.setOnClickListener {
            passwordVisible = !passwordVisible

            etPassword.inputType =
                if (passwordVisible) {
                    InputType.TYPE_CLASS_TEXT or
                            InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                } else {
                    InputType.TYPE_CLASS_TEXT or
                            InputType.TYPE_TEXT_VARIATION_PASSWORD
                }

            etPassword.setSelection(
                etPassword.text.length
            )

            tvTogglePassword.text =
                if (passwordVisible) {
                    "Sembunyikan"
                } else {
                    "Lihat"
                }
        }

        tvToggleKonfirmasi.setOnClickListener {
            confirmationVisible = !confirmationVisible

            etKonfirmasi.inputType =
                if (confirmationVisible) {
                    InputType.TYPE_CLASS_TEXT or
                            InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                } else {
                    InputType.TYPE_CLASS_TEXT or
                            InputType.TYPE_TEXT_VARIATION_PASSWORD
                }

            etKonfirmasi.setSelection(
                etKonfirmasi.text.length
            )

            tvToggleKonfirmasi.text =
                if (confirmationVisible) {
                    "Sembunyikan"
                } else {
                    "Lihat"
                }
        }
    }

    private fun setupActions() {

        btnDaftar.setOnClickListener {
            register()
        }

        tvLogin.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    LoginActivity::class.java
                )
            )

            finish()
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
    }

    private fun register() {

        val name = etNama.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString()
        val confirmation = etKonfirmasi.text.toString()
        val shopName = etNamaToko.text.toString().trim()

        if (name.isEmpty()) {
            etNama.error = "Nama wajib diisi"
            etNama.requestFocus()
            return
        }

        if (email.isEmpty()) {
            etEmail.error = "Email wajib diisi"
            etEmail.requestFocus()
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

        if (password.length < 8) {
            etPassword.error = "Password minimal 8 karakter"
            etPassword.requestFocus()
            return
        }

        if (confirmation != password) {
            etKonfirmasi.error = "Konfirmasi password tidak sama"
            etKonfirmasi.requestFocus()
            return
        }

        // Backend belum menyediakan endpoint pengajuan penjual.
        if (selectedRole == "penjual") {

            if (shopName.isEmpty()) {
                etNamaToko.error = "Nama toko wajib diisi"
                etNamaToko.requestFocus()
                return
            }

            Toast.makeText(
                this,
                "Pendaftaran penjual belum tersedia. Silakan daftar sebagai pembeli terlebih dahulu.",
                Toast.LENGTH_LONG
            ).show()

            return
        }

        btnDaftar.isEnabled = false
        btnDaftar.text = "Mendaftarkan..."

        ApiClient.register(
            name = name,
            email = email,
            password = password,
            callback = object : ApiClient.ApiCallback {

                override fun onResult(
                    result: ApiClient.ApiResult
                ) {

                    runOnUiThread {

                        btnDaftar.isEnabled = true
                        btnDaftar.text = "Buat Akun"

                        if (!result.success) {
                            Toast.makeText(
                                this@RegisterActivity,
                                result.message,
                                Toast.LENGTH_LONG
                            ).show()

                            return@runOnUiThread
                        }

                        val response = result.data

                        val token = response
                            ?.optString("token")
                            .orEmpty()

                        val user = response
                            ?.optJSONObject("user")

                        if (token.isBlank() || user == null) {
                            Toast.makeText(
                                this@RegisterActivity,
                                "Respons registrasi dari server tidak lengkap.",
                                Toast.LENGTH_LONG
                            ).show()

                            return@runOnUiThread
                        }

                        UserSession.saveSession(
                            context = this@RegisterActivity,
                            token = token,
                            email = user.optString(
                                "email",
                                email
                            ),
                            name = user.optString(
                                "name",
                                name
                            ),
                            role = user.optString(
                                "role",
                                "buyer"
                            ),
                            sellerStatus = user.optString(
                                "seller_status",
                                "none"
                            )
                        )

                        Toast.makeText(
                            this@RegisterActivity,
                            "Registrasi berhasil! Selamat datang di DuniaIkan.",
                            Toast.LENGTH_LONG
                        ).show()

                        val intent = Intent(
                            this@RegisterActivity,
                            MainActivity::class.java
                        ).apply {
                            flags =
                                Intent.FLAG_ACTIVITY_NEW_TASK or
                                        Intent.FLAG_ACTIVITY_CLEAR_TASK
                        }

                        startActivity(intent)
                        finish()
                    }
                }
            }
        )
    }
}
