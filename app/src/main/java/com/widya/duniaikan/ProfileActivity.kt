package com.widya.duniaikan

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.Patterns
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.appcompat.app.AlertDialog

class ProfileActivity : ComponentActivity() {

    private lateinit var tvAccountTitle: TextView
    private lateinit var tvAccountDescription: TextView
    private lateinit var tvProfileStatus: TextView
    private lateinit var tvProfileAvatar: TextView
    private lateinit var tvProfileSubtitle: TextView

    private lateinit var btnLogin: TextView
    private lateinit var btnRegister: TextView
    private lateinit var btnEditProfile: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        GlobalNavbar.setup(this, "profile")

        initViews()
        setupProfile()
        applyTheme()
    }

    private fun initViews() {
        tvAccountTitle = findViewById(R.id.tvAccountTitle)
        tvAccountDescription = findViewById(R.id.tvAccountDescription)
        tvProfileStatus = findViewById(R.id.tvProfileStatus)
        tvProfileAvatar = findViewById(R.id.profileAvatar)
        tvProfileSubtitle = findViewById(R.id.tvProfileSubtitle)

        btnLogin = findViewById(R.id.btnProfileLogin)
        btnRegister = findViewById(R.id.btnProfileRegister)
        btnEditProfile = findViewById(R.id.btnProfileEdit)
    }

    override fun onResume() {
        super.onResume()

        if (::tvAccountTitle.isInitialized) {
            setupProfile()
            applyTheme()
        }
    }

    private fun setupProfile() {
        if (UserSession.isLoggedIn(this)) {
            showLoggedInProfile()
        } else {
            showGuestProfile()
        }
    }

    private fun showLoggedInProfile() {
        val name = UserSession.getName(this)
            ?.takeIf { it.isNotBlank() }
            ?: "Pengguna DuniaIkan"

        val email = UserSession.getEmail(this).orEmpty()

        val role = UserSession.getRole(this)
            ?.lowercase()
            ?: "buyer"

        val sellerStatus = UserSession.getSellerStatus(this)
            ?.lowercase()
            ?: "none"

        val roleLabel = when (role) {
            "seller", "penjual" -> "Penjual"
            "admin" -> "Admin"
            else -> "Pembeli"
        }

        tvAccountTitle.text = "Halo, $name!"

        tvAccountDescription.text = buildString {
            append("Email\n")
            append(if (email.isBlank()) "-" else email)

            append("\n\nJenis akun\n")
            append(roleLabel)

            if (role == "seller" || role == "penjual") {
                append("\n\nStatus penjual\n")
                append(
                    when (sellerStatus) {
                        "pending" -> "Menunggu persetujuan admin"
                        "rejected" -> "Pengajuan ditolak"
                        "approved" -> "Disetujui"
                        else -> "Belum ada pengajuan"
                    }
                )
            }
        }

        tvProfileStatus.text = "● Akun aktif • $roleLabel"
        tvProfileAvatar.text = getInitials(name)
        tvProfileSubtitle.text = "Senang melihatmu kembali!"

        btnEditProfile.visibility = View.VISIBLE
        btnLogin.visibility = View.VISIBLE
        btnRegister.visibility = View.GONE

        btnEditProfile.setOnClickListener {
            showEditProfileDialog()
        }

        btnLogin.text = "Keluar dari Akun"
        btnLogin.setOnClickListener {
            confirmLogout()
        }
    }

    private fun showGuestProfile() {
        tvAccountTitle.text = "Selamat datang!"

        tvAccountDescription.text =
            "Masuk ke akunmu untuk menikmati pengalaman DuniaIkan dan mengelola aktivitasmu."

        tvProfileStatus.text = "● Belum login"
        tvProfileAvatar.text = "DI"

        tvProfileSubtitle.text =
            "Kelola akun dan aktivitasmu di DuniaIkan"

        btnEditProfile.visibility = View.GONE
        btnLogin.visibility = View.VISIBLE
        btnRegister.visibility = View.VISIBLE

        btnLogin.text = "Masuk ke Akun"
        btnRegister.text = "Buat Akun Baru"

        btnLogin.setOnClickListener {
            startActivity(
                Intent(this, LoginActivity::class.java)
            )
        }

        btnRegister.setOnClickListener {
            startActivity(
                Intent(this, RegisterActivity::class.java)
            )
        }
    }

    // =========================================================
    // EDIT PROFIL
    // =========================================================

    private fun showEditProfileDialog() {

        val light = GlobalNavbar.isLightTheme(this)

        val currentName = UserSession.getName(this).orEmpty()
        val currentEmail = UserSession.getEmail(this).orEmpty()

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(12), dp(24), dp(8))
        }

        val nameLabel = createDialogLabel("Nama lengkap")
        val nameInput = EditText(this).apply {
            setText(currentName)
            hint = "Masukkan nama lengkap"
            setSingleLine(true)
            textSize = 14f
            setPadding(dp(14), 0, dp(14), 0)
            background = inputBackground(light)
        }

        val emailLabel = createDialogLabel("Alamat email")
        val emailInput = EditText(this).apply {
            setText(currentEmail)
            hint = "Masukkan alamat email"
            setSingleLine(true)
            textSize = 14f
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                    android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            setPadding(dp(14), 0, dp(14), 0)
            background = inputBackground(light)
        }

        container.addView(nameLabel)
        container.addView(nameInput, dialogInputParams())

        container.addView(emailLabel, dialogLabelParams())
        container.addView(emailInput, dialogInputParams())

        val dialog = AlertDialog.Builder(this)
            .setTitle("Edit Profil")
            .setMessage("Perbarui informasi akun DuniaIkan kamu.")
            .setView(container)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    val newName = nameInput.text.toString().trim()
                    val newEmail = emailInput.text.toString().trim()

                    when {
                        newName.isBlank() -> {
                            nameInput.error = "Nama tidak boleh kosong"
                            nameInput.requestFocus()
                        }

                        newEmail.isBlank() -> {
                            emailInput.error = "Email tidak boleh kosong"
                            emailInput.requestFocus()
                        }

                        !Patterns.EMAIL_ADDRESS.matcher(newEmail).matches() -> {
                            emailInput.error = "Format email tidak valid"
                            emailInput.requestFocus()
                        }

                        else -> {
                            UserSession.saveProfile(
                                this,
                                newName,
                                newEmail
                            )

                            setupProfile()
                            applyTheme()

                            Toast.makeText(
                                this,
                                "Profil berhasil diperbarui.",
                                Toast.LENGTH_SHORT
                            ).show()

                            dialog.dismiss()
                        }
                    }
                }
        }

        dialog.show()
    }

    private fun createDialogLabel(value: String): TextView {
        return TextView(this).apply {
            text = value
            textSize = 13f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(
                if (GlobalNavbar.isLightTheme(this@ProfileActivity)) {
                    Color.rgb(39, 57, 78)
                } else {
                    Color.WHITE
                }
            )
        }
    }

    private fun dialogInputParams(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(48)
        )
    }

    private fun dialogLabelParams(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = dp(16)
        }
    }

    private fun inputBackground(light: Boolean): GradientDrawable {
        return GradientDrawable().apply {
            cornerRadius = dp(12).toFloat()
            setColor(
                if (light) Color.rgb(246, 249, 253)
                else Color.rgb(22, 42, 68)
            )
            setStroke(
                dp(1),
                if (light) Color.rgb(220, 229, 239)
                else Color.rgb(55, 78, 105)
            )
        }
    }

    // =========================================================
    // LOGOUT
    // =========================================================

    private fun confirmLogout() {
        AlertDialog.Builder(this)
            .setTitle("Keluar dari akun?")
            .setMessage("Kamu yakin ingin keluar dari akun DuniaIkan?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Keluar") { _, _ ->
                logout()
            }
            .show()
    }

    private fun logout() {
        UserSession.clearSession(this)

        Toast.makeText(
            this,
            "Kamu berhasil keluar dari akun.",
            Toast.LENGTH_SHORT
        ).show()

        setupProfile()
        applyTheme()
    }

    // =========================================================
    // AVATAR
    // =========================================================

    private fun getInitials(name: String): String {
        val words = name.trim()
            .split("\\s+".toRegex())
            .filter { it.isNotBlank() }

        return when {
            words.isEmpty() -> "DI"
            words.size == 1 -> words[0].take(2).uppercase()
            else -> (
                    words[0].first().toString() +
                            words[1].first().toString()
                    ).uppercase()
        }
    }

    // =========================================================
    // THEME
    // =========================================================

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
        val edit = findViewById<TextView>(R.id.btnProfileEdit)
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
            cornerRadius = dp(22).toFloat()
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
            setStroke(dp(3), Color.WHITE)
        }

        title.setTextColor(Color.WHITE)
        subtitle.setTextColor(Color.rgb(220, 237, 248))
        tvProfileAvatar.setTextColor(Color.WHITE)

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
            cornerRadius = dp(13).toFloat()
            setColor(Color.rgb(43, 160, 207))
        }

        edit.background = GradientDrawable().apply {
            cornerRadius = dp(13).toFloat()
            setColor(
                if (light) Color.rgb(226, 244, 251)
                else Color.rgb(22, 63, 88)
            )
            setStroke(
                dp(1),
                Color.rgb(85, 201, 237)
            )
        }

        register.background = GradientDrawable().apply {
            cornerRadius = dp(13).toFloat()
            setColor(Color.TRANSPARENT)
            setStroke(
                dp(1),
                if (light) Color.rgb(43, 160, 207)
                else Color.rgb(85, 201, 237)
            )
        }

        login.setTextColor(Color.WHITE)

        edit.setTextColor(
            if (light) Color.rgb(25, 119, 157)
            else Color.rgb(125, 220, 245)
        )

        register.setTextColor(
            if (light) Color.rgb(31, 125, 169)
            else Color.rgb(85, 201, 237)
        )
    }

    private fun dp(value: Int): Int {
        return (
                value * resources.displayMetrics.density
                ).toInt()
    }
}
