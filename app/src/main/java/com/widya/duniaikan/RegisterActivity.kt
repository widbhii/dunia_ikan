package com.widya.duniaikan

import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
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

    private lateinit var layoutSellerFields: LinearLayout
    private lateinit var cardPembeli: LinearLayout
    private lateinit var cardPenjual: LinearLayout

    private lateinit var tvRegisterDescription: TextView
    private lateinit var tvTogglePassword: TextView
    private lateinit var tvToggleKonfirmasi: TextView

    private lateinit var btnAuthTheme: ImageView
    private lateinit var btnDaftar: Button
    private lateinit var authRoot: ScrollView

    private var selectedRole = "pembeli"
    private var passwordVisible = false
    private var confirmationVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        initViews()
        setupTheme()
        setupAccountType()
        setupPasswordToggle()
        setupActions()
    }

    private fun initViews() {
        authRoot = findViewById(R.id.authRoot)

        etNama = findViewById(R.id.etNama)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        etKonfirmasi = findViewById(R.id.etKonfirmasi)
        etNamaToko = findViewById(R.id.etNamaToko)
        etCatatanAdmin = findViewById(R.id.etCatatanAdmin)

        layoutSellerFields = findViewById(R.id.layoutSellerFields)
        cardPembeli = findViewById(R.id.cardPembeli)
        cardPenjual = findViewById(R.id.cardPenjual)

        tvRegisterDescription =
            findViewById(R.id.tvRegisterDescription)

        tvTogglePassword =
            findViewById(R.id.tvTogglePassword)

        tvToggleKonfirmasi =
            findViewById(R.id.tvToggleKonfirmasi)

        btnAuthTheme = findViewById(R.id.btnAuthTheme)
        btnDaftar = findViewById(R.id.btnDaftar)
    }

    private fun applyAuthTheme() {
        AuthTheme.apply(
            activity = this,
            root = authRoot,
            themeButton = btnAuthTheme,
            selectedRole = selectedRole
        )
    }

    private fun setupTheme() {
        applyAuthTheme()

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

    private fun setupAccountType() {
        cardPembeli.setOnClickListener {
            selectBuyer()
        }

        cardPenjual.setOnClickListener {
            selectSeller()
        }

        selectBuyer()
    }

    private fun selectBuyer() {
        selectedRole = "pembeli"

        layoutSellerFields.visibility = View.GONE

        tvRegisterDescription.text =
            "Daftar gratis sebagai pembeli untuk memesan ikan dan menyimpan riwayat konsultasi."

        btnDaftar.text = "Buat Akun"

        applyAuthTheme()
    }

    private fun selectSeller() {
        selectedRole = "penjual"

        layoutSellerFields.visibility = View.VISIBLE

        tvRegisterDescription.text =
            "Ajukan akun penjual untuk mulai menawarkan ikan hias di Dunia Ikan."

        btnDaftar.text = "Ajukan Akun Penjual"

        applyAuthTheme()
    }

    private fun setupPasswordToggle() {

        // Tampilkan / sembunyikan password.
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

        // Tampilkan / sembunyikan konfirmasi password.
        tvToggleKonfirmasi.setOnClickListener {
            confirmationVisible = !confirmationVisible

            if (confirmationVisible) {
                etKonfirmasi.transformationMethod =
                    HideReturnsTransformationMethod.getInstance()

                tvToggleKonfirmasi.text = "◎"
            } else {
                etKonfirmasi.transformationMethod =
                    PasswordTransformationMethod.getInstance()

                tvToggleKonfirmasi.text = "◉"
            }

            etKonfirmasi.setSelection(etKonfirmasi.text.length)
        }
    }

    private fun setupActions() {

        // DAFTAR
        btnDaftar.setOnClickListener {
            register()
        }

        // SUDAH PUNYA AKUN -> LOGIN
        // Gunakan View agar tidak bergantung pada tipe XML.
        findViewById<View>(R.id.tvLogin)?.setOnClickListener {
            openLogin()
        }

        // BERANDA -> MAIN ACTIVITY
        findViewById<View>(R.id.tvBeranda)?.setOnClickListener {
            startActivity(
                Intent(this, MainActivity::class.java)
            )
            finish()
        }

        // GOOGLE
        // Aman jika btnGoogle berupa LinearLayout.
        findViewById<View>(R.id.btnGoogle)?.setOnClickListener {
            Toast.makeText(
                this,
                "Pendaftaran Google belum dihubungkan.",
                Toast.LENGTH_SHORT
            ).show()
        }

        // FACEBOOK
        // Aman jika btnFacebook berupa LinearLayout atau Button.
        findViewById<View>(R.id.btnFacebook)?.setOnClickListener {
            Toast.makeText(
                this,
                "Pendaftaran Facebook belum dihubungkan.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun register() {

        val nama = etNama.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString()
        val konfirmasi = etKonfirmasi.text.toString()
        val namaToko = etNamaToko.text.toString().trim()

        // Validasi nama.
        if (nama.isEmpty()) {
            etNama.error = "Nama lengkap wajib diisi"
            etNama.requestFocus()
            return
        }

        // Validasi email.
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

        // Validasi nama toko khusus penjual.
        if (selectedRole == "penjual" && namaToko.isEmpty()) {
            etNamaToko.error = "Nama toko wajib diisi"
            etNamaToko.requestFocus()
            return
        }

        // Validasi password.
        if (password.length < 8) {
            etPassword.error = "Kata sandi minimal 8 karakter"
            etPassword.requestFocus()
            return
        }

        // Validasi konfirmasi password.
        if (konfirmasi.isEmpty()) {
            etKonfirmasi.error =
                "Konfirmasi kata sandi wajib diisi"
            etKonfirmasi.requestFocus()
            return
        }

        if (password != konfirmasi) {
            etKonfirmasi.error =
                "Kata sandi tidak sama"
            etKonfirmasi.requestFocus()
            return
        }

        val message = if (selectedRole == "penjual") {
            "Pengajuan akun penjual berhasil disiapkan. Silakan masuk."
        } else {
            "Pendaftaran berhasil. Silakan masuk."
        }

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()

        // Setelah daftar, kembali ke Login.
        // Email otomatis diisi pada halaman Login.
        val nextIntent = Intent(
            this,
            LoginActivity::class.java
        ).apply {
            putExtra("registered_email", email)
        }

        startActivity(nextIntent)
        finish()
    }

    private fun openLogin() {
        startActivity(
            Intent(this, LoginActivity::class.java)
        )
        finish()
    }
}
