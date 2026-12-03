package com.widya.duniaikan

import android.app.Activity
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView

object AuthTheme {

    private const val PREF_NAME = "dunia_ikan_theme"
    private const val KEY_LIGHT = "light"

    fun isLight(activity: Activity): Boolean {
        return activity.getSharedPreferences(
            PREF_NAME,
            Activity.MODE_PRIVATE
        ).getBoolean(KEY_LIGHT, true)
    }

    fun toggle(activity: Activity) {
        val newValue = !isLight(activity)

        activity.getSharedPreferences(
            PREF_NAME,
            Activity.MODE_PRIVATE
        ).edit()
            .putBoolean(KEY_LIGHT, newValue)
            .apply()

        activity.recreate()
    }

    fun apply(
        activity: Activity,
        root: View,
        card: ViewGroup,
        themeButton: ImageView
    ) {
        val light = isLight(activity)

        val outerStart = if (light) Color.rgb(235, 244, 255)
        else Color.rgb(5, 17, 35)

        val outerEnd = if (light) Color.rgb(222, 238, 250)
        else Color.rgb(12, 29, 49)

        root.background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(outerStart, outerEnd)
        )

        val cardColor = if (light) Color.WHITE
        else Color.rgb(17, 32, 52)

        val cardStroke = if (light) Color.rgb(226, 232, 240)
        else Color.rgb(49, 70, 96)

        card.background = rounded(
            cardColor,
            22f,
            cardStroke
        )

        themeButton.setImageResource(
            if (light) R.drawable.ic_moon
            else R.drawable.ic_sun
        )

        themeButton.imageTintList = ColorStateList.valueOf(Color.WHITE)

        // Header gambar tetap dipertahankan.
        // Bagian form berada setelah header pada authCard.
        if (card.childCount > 1) {
            val form = card.getChildAt(1)
            applyToForm(form, light)
        }
    }

    private fun applyToForm(view: View, light: Boolean) {
        val primary = if (light) {
            Color.rgb(16, 24, 40)
        } else {
            Color.rgb(241, 245, 249)
        }

        val secondary = if (light) {
            Color.rgb(100, 116, 139)
        } else {
            Color.rgb(183, 197, 216)
        }

        val label = if (light) {
            Color.rgb(52, 64, 84)
        } else {
            Color.rgb(211, 222, 237)
        }

        val inputBackground = if (light) {
            Color.WHITE
        } else {
            Color.rgb(27, 44, 66)
        }

        val inputStroke = if (light) {
            Color.rgb(218, 226, 238)
        } else {
            Color.rgb(67, 89, 116)
        }

        when (view) {
            is EditText -> {
                view.setTextColor(primary)
                view.setHintTextColor(secondary)
                view.background = rounded(
                    inputBackground,
                    9f,
                    inputStroke
                )
            }

            is TextView -> {
                val oldColor = view.currentTextColor

                when (oldColor) {
                    Color.rgb(16, 24, 40),
                    Color.rgb(52, 64, 84) -> {
                        view.setTextColor(label)
                    }

                    Color.rgb(100, 116, 139),
                    Color.rgb(148, 163, 184) -> {
                        view.setTextColor(secondary)
                    }

                    Color.rgb(36, 72, 245) -> {
                        view.setTextColor(
                            if (light) Color.rgb(36, 72, 245)
                            else Color.rgb(126, 166, 255)
                        )
                    }

                    Color.rgb(146, 91, 19) -> {
                        view.setTextColor(
                            if (light) Color.rgb(146, 91, 19)
                            else Color.rgb(244, 200, 121)
                        )
                    }
                }

                if (view.id == R.id.tvLogin ||
                    view.id == R.id.tvDaftar
                ) {
                    view.setTextColor(
                        if (light) Color.rgb(36, 72, 245)
                        else Color.rgb(126, 166, 255)
                    )
                }
            }
        }

        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                applyToForm(view.getChildAt(i), light)
            }
        }

        // Card pilihan pembeli dan penjual.
        if (view.id == R.id.cardPembeli ||
            view.id == R.id.cardPenjual
        ) {
            view.background = rounded(
                if (light) Color.rgb(248, 250, 252)
                else Color.rgb(28, 47, 70),
                10f,
                if (light) Color.rgb(226, 232, 240)
                else Color.rgb(67, 89, 116)
            )
        }

        // Panel informasi penjual.
        if (view.id == R.id.layoutSellerFields) {
            view.background = rounded(
                if (light) Color.rgb(248, 250, 252)
                else Color.rgb(28, 47, 70),
                10f,
                if (light) Color.rgb(226, 232, 240)
                else Color.rgb(67, 89, 116)
            )
        }

        // Tombol utama tetap memakai warna biru dari drawable XML.
        if (view.id == R.id.btnLogin ||
            view.id == R.id.btnDaftar
        ) {
            view.setBackgroundResource(
                R.drawable.bg_auth_primary_button
            )
        }
    }

    private fun rounded(
        color: Int,
        radiusDp: Float,
        strokeColor: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radiusDp *
                    android.content.res.Resources.getSystem()
                        .displayMetrics.density
            setStroke(1, strokeColor)
        }
    }
}
