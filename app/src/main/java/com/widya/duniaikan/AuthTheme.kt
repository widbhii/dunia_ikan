package com.widya.duniaikan

import android.app.Activity
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.ScrollView
import android.widget.TextView

object AuthTheme {

    private const val PREF_NAME = "dunia_ikan_theme"
    private const val KEY_LIGHT = "light"

    fun isLight(context: Context): Boolean {
        return context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        ).getBoolean(KEY_LIGHT, false)
    }

    fun toggle(context: Context): Boolean {
        val newValue = !isLight(context)

        context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        ).edit()
            .putBoolean(KEY_LIGHT, newValue)
            .apply()

        return newValue
    }

    private fun rounded(
        color: Int,
        radius: Float,
        strokeColor: Int = Color.TRANSPARENT,
        strokeWidth: Int = 0
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius

            if (strokeWidth > 0) {
                setStroke(strokeWidth, strokeColor)
            }
        }
    }

    private fun backgroundGradient(light: Boolean): GradientDrawable {
        return GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            if (light) {
                intArrayOf(
                    Color.rgb(239, 246, 255),
                    Color.rgb(248, 250, 255),
                    Color.rgb(235, 244, 255)
                )
            } else {
                intArrayOf(
                    Color.rgb(7, 15, 32),
                    Color.rgb(13, 25, 48),
                    Color.rgb(9, 20, 39)
                )
            }
        )
    }

    fun apply(
        activity: Activity,
        root: ScrollView,
        themeButton: ImageView,
        selectedRole: String = "pembeli"
    ) {
        val light = isLight(activity)

        val primary = if (light) {
            Color.rgb(16, 24, 40)
        } else {
            Color.rgb(235, 242, 252)
        }

        val secondary = if (light) {
            Color.rgb(100, 116, 139)
        } else {
            Color.rgb(166, 181, 204)
        }

        val accent = if (light) {
            Color.rgb(36, 72, 245)
        } else {
            Color.rgb(126, 160, 255)
        }

        val cardColor = if (light) {
            Color.WHITE
        } else {
            Color.rgb(20, 32, 53)
        }

        val inputColor = if (light) {
            Color.WHITE
        } else {
            Color.rgb(12, 24, 43)
        }

        val inputStroke = if (light) {
            Color.rgb(218, 228, 242)
        } else {
            Color.rgb(57, 76, 105)
        }

        // Background halaman autentikasi.
        root.background = backgroundGradient(light)

        // Background kartu utama.
        val authCard = activity.findViewById<View>(
            R.id.authCard
        )

        authCard?.background = rounded(
            cardColor,
            22f
        )

        // Ikon tema.
        themeButton.setImageResource(
            if (light) {
                R.drawable.ic_moon
            } else {
                R.drawable.ic_sun
            }
        )

        themeButton.imageTintList =
            ColorStateList.valueOf(Color.WHITE)

        themeButton.contentDescription =
            if (light) {
                "Aktifkan mode gelap"
            } else {
                "Aktifkan mode terang"
            }

        // Styling bagian form tanpa mengubah header.
        val formContainer = authCard?.let {
            if (it is ViewGroup && it.childCount > 1) {
                it.getChildAt(1) as? ViewGroup
            } else {
                null
            }
        }

        formContainer?.let {
            styleViews(
                group = it,
                light = light,
                primary = primary,
                secondary = secondary,
                accent = accent,
                inputColor = inputColor,
                inputStroke = inputStroke
            )
        }

        // Kartu pilihan pembeli dan penjual.
        val buyer = activity.findViewById<View>(
            R.id.cardPembeli
        )

        val seller = activity.findViewById<View>(
            R.id.cardPenjual
        )

        val selectedBackground = if (light) {
            Color.rgb(239, 244, 255)
        } else {
            Color.rgb(31, 52, 91)
        }

        val normalBackground = if (light) {
            Color.WHITE
        } else {
            Color.rgb(25, 39, 62)
        }

        val selectedStroke = if (light) {
            Color.rgb(36, 72, 245)
        } else {
            Color.rgb(112, 151, 255)
        }

        buyer?.background = rounded(
            if (selectedRole == "pembeli") {
                selectedBackground
            } else {
                normalBackground
            },
            13f,
            if (selectedRole == "pembeli") {
                selectedStroke
            } else {
                inputStroke
            },
            2
        )

        seller?.background = rounded(
            if (selectedRole == "penjual") {
                selectedBackground
            } else {
                normalBackground
            },
            13f,
            if (selectedRole == "penjual") {
                selectedStroke
            } else {
                inputStroke
            },
            2
        )

        buyer?.let {
            styleRoleIcon(it, accent)
        }

        seller?.let {
            styleRoleIcon(it, accent)
        }

        // Panel informasi penjual.
        val sellerPanel = activity.findViewById<View>(
            R.id.layoutSellerFields
        )

        sellerPanel?.background = rounded(
            if (light) {
                Color.rgb(255, 248, 235)
            } else {
                Color.rgb(55, 43, 31)
            },
            12f,
            if (light) {
                Color.rgb(245, 220, 176)
            } else {
                Color.rgb(111, 83, 48)
            },
            1
        )

        // Checkbox ingat saya.
        activity.findViewById<CheckBox>(
            R.id.cbRemember
        )?.apply {
            setTextColor(secondary)
            buttonTintList = ColorStateList.valueOf(accent)
        }

        // Warna tulisan tombol utama.
        activity.findViewById<Button>(
            R.id.btnLogin
        )?.setTextColor(Color.WHITE)

        activity.findViewById<Button>(
            R.id.btnDaftar
        )?.setTextColor(Color.WHITE)
    }

    // Styling logo dan tulisan Google.
    // ImageView logo tidak diberi tint agar warna asli tetap terlihat.
    private fun styleGoogleButton(view: View) {

        view.setBackgroundResource(
            R.drawable.bg_auth_google_button
        )

        if (view is TextView) {
            view.setTextColor(
                Color.rgb(32, 33, 36)
            )
        }

        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                val child = view.getChildAt(i)

                if (child is TextView) {
                    child.setTextColor(
                        Color.rgb(32, 33, 36)
                    )
                } else if (child is ViewGroup) {
                    styleGoogleButtonChildren(child)
                }
            }
        }
    }

    private fun styleGoogleButtonChildren(group: ViewGroup) {
        for (i in 0 until group.childCount) {
            val child = group.getChildAt(i)

            when (child) {
                is TextView -> {
                    child.setTextColor(
                        Color.rgb(32, 33, 36)
                    )
                }

                is ViewGroup -> {
                    styleGoogleButtonChildren(child)
                }
            }
        }
    }

    private fun styleRoleIcon(
        view: View,
        accent: Int
    ) {
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                styleRoleIcon(
                    view.getChildAt(i),
                    accent
                )
            }
        } else if (view is TextView) {
            val value = view.text.toString().trim()

            if (value == "▣" || value == "♙") {
                view.setTextColor(accent)
            }
        }
    }

    private fun styleViews(
        group: ViewGroup,
        light: Boolean,
        primary: Int,
        secondary: Int,
        accent: Int,
        inputColor: Int,
        inputStroke: Int
    ) {
        for (index in 0 until group.childCount) {
            val view = group.getChildAt(index)

            // Google ditangani terlebih dahulu agar tidak
            // tertimpa warna teks dari tema.
            if (view.id == R.id.btnGoogle) {
                styleGoogleButton(view)
                continue
            }

            when (view) {

                is EditText -> {
                    view.setTextColor(primary)
                    view.setHintTextColor(secondary)

                    view.background = rounded(
                        inputColor,
                        10f,
                        inputStroke,
                        1
                    )
                }

                is CheckBox -> {
                    view.setTextColor(secondary)
                    view.buttonTintList =
                        ColorStateList.valueOf(accent)
                }

                is Button -> {
                    view.setTextColor(Color.WHITE)
                }

                is TextView -> {
                    when (view.id) {

                        R.id.tvLupaPassword,
                        R.id.tvDaftar,
                        R.id.tvLogin -> {
                            view.setTextColor(accent)
                        }

                        R.id.tvRegisterDescription -> {
                            view.setTextColor(secondary)
                        }

                        R.id.btnFacebook -> {
                            view.setTextColor(Color.WHITE)
                        }

                        R.id.tvTogglePassword,
                        R.id.tvToggleKonfirmasi -> {
                            view.setTextColor(accent)
                        }

                        else -> {
                            val value = view.text.toString()

                            when {
                                value.startsWith("atau ") ||
                                        value.startsWith("Belum punya akun") ||
                                        value.startsWith("Sudah punya akun") ||
                                        value == "Belanja langsung" ||
                                        value == "Perlu acc admin" -> {
                                    view.setTextColor(secondary)
                                }

                                value.contains("admin") &&
                                        value.contains("Fitur penjual") -> {
                                    view.setTextColor(
                                        if (light) {
                                            Color.rgb(146, 91, 19)
                                        } else {
                                            Color.rgb(255, 205, 125)
                                        }
                                    )
                                }

                                else -> {
                                    view.setTextColor(primary)
                                }
                            }
                        }
                    }
                }

                is ViewGroup -> {
                    styleViews(
                        group = view,
                        light = light,
                        primary = primary,
                        secondary = secondary,
                        accent = accent,
                        inputColor = inputColor,
                        inputStroke = inputStroke
                    )
                }
            }
        }
    }
}
