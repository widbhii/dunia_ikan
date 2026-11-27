
package com.widya.duniaikan

import android.app.Activity
import android.app.Dialog
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

/**
 * Drawer native Android yang meniru Sidebar.jsx website Dunia Ikan.
 * Semua ikon menggunakan Android Vector Drawable XML.
 */
class SidebarDrawer(
    private val activity: Activity,
    private val isDark: () -> Boolean,
    private val onToggleTheme: () -> Unit,
    private val onNavigate: (String) -> Unit
) {

    private var dialog: Dialog? = null

    fun show() {
        if (dialog?.isShowing == true) return

        val dark = isDark()

        val bg = if (dark) {
            Color.rgb(14, 20, 36)
        } else {
            Color.WHITE
        }

        val primary = if (dark) {
            Color.WHITE
        } else {
            Color.rgb(0, 20, 84)
        }

        val muted = if (dark) {
            Color.rgb(160, 171, 193)
        } else {
            Color.rgb(100, 116, 139)
        }

        val line = if (dark) {
            Color.rgb(35, 45, 65)
        } else {
            Color.rgb(235, 239, 245)
        }

        val blue = Color.rgb(2, 103, 193)

        val d = Dialog(activity)
        dialog = d
        d.requestWindowFeature(Window.FEATURE_NO_TITLE)

        // Overlay
        val overlay = FrameLayout(activity).apply {
            setBackgroundColor(Color.TRANSPARENT)
            isClickable = true
        }

        val shade = View(activity).apply {
            setBackgroundColor(0x66001454)
            setOnClickListener {
                d.dismiss()
            }
        }

        overlay.addView(
            shade,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        // Drawer container
        val drawer = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            elevation = dp(16).toFloat()
        }

        val drawerWidth = minOf(
            dp(280),
            (activity.resources.displayMetrics.widthPixels * 0.82f).toInt()
        )

        val drawerParams = FrameLayout.LayoutParams(
            drawerWidth,
            FrameLayout.LayoutParams.MATCH_PARENT,
            Gravity.START
        )

        overlay.addView(drawer, drawerParams)

        // Header
        val header = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(24), dp(22), dp(16), dp(18))
        }

        val logo = ImageView(activity).apply {
            setImageResource(
                if (dark) {
                    R.drawable.brand_logo_white
                } else {
                    R.drawable.brand_logo_dark
                }
            )
            contentDescription = "Logo Dunia Ikan"
            scaleType = ImageView.ScaleType.FIT_START
        }

        header.addView(
            logo,
            LinearLayout.LayoutParams(0, dp(48), 1f)
        )

        // Tombol close menggunakan vector drawable
        val close = ImageView(activity).apply {
            setImageResource(R.drawable.ic_close)
            imageTintList = ColorStateList.valueOf(muted)
            contentDescription = "Tutup sidebar"
            scaleType = ImageView.ScaleType.CENTER
            setPadding(dp(10), dp(10), dp(10), dp(10))
            background = rounded(
                line,
                dp(10),
                Color.TRANSPARENT,
                dp(1)
            )
            setOnClickListener {
                d.dismiss()
            }
        }

        header.addView(
            close,
            LinearLayout.LayoutParams(dp(40), dp(40))
        )

        drawer.addView(header)

        // Scroll menu
        val scroll = android.widget.ScrollView(activity).apply {
            isFillViewport = false
            overScrollMode = View.OVER_SCROLL_NEVER
        }

        val menuColumn = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
        }

        scroll.addView(menuColumn)

        drawer.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        /**
         * Membuat satu baris menu.
         * Icon menggunakan ImageView + Vector Drawable.
         */
        fun addRow(
            label: String,
            iconRes: Int,
            key: String,
            topGap: Int = 0,
            dividerBefore: Boolean = false
        ) {

            if (dividerBefore) {
                val divider = View(activity).apply {
                    setBackgroundColor(line)
                }

                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(1)
                )

                lp.setMargins(
                    dp(24),
                    dp(12),
                    dp(24),
                    dp(12)
                )

                menuColumn.addView(divider, lp)
            }

            if (topGap > 0) {
                val spacer = View(activity)
                menuColumn.addView(
                    spacer,
                    LinearLayout.LayoutParams(1, dp(topGap))
                )
            }

            val row = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(24), 0, dp(18), 0)
                isClickable = true
                isFocusable = true

                val out = android.util.TypedValue()

                activity.theme.resolveAttribute(
                    android.R.attr.selectableItemBackground,
                    out,
                    true
                )

                background = if (out.resourceId != 0) {
                    activity.getDrawable(out.resourceId)
                } else {
                    null
                }

                setOnClickListener {
                    d.dismiss()
                    onNavigate(key)
                }
            }

            // Vector icon
            val icon = ImageView(activity).apply {
                setImageResource(iconRes)
                imageTintList = ColorStateList.valueOf(muted)
                scaleType = ImageView.ScaleType.CENTER_INSIDE
                contentDescription = label
            }

            row.addView(
                icon,
                LinearLayout.LayoutParams(dp(30), dp(52))
            )

            // Menu label
            val title = TextView(activity).apply {
                text = label
                textSize = 14f
                setTextColor(muted)
                setPadding(dp(12), 0, 0, 0)
                gravity = Gravity.CENTER_VERTICAL
            }

            row.addView(
                title,
                LinearLayout.LayoutParams(
                    0,
                    dp(52),
                    1f
                )
            )

            menuColumn.addView(row)
        }

        // Menu utama: seluruh ikon menggunakan vector drawable
        addRow(
            "Beranda",
            R.drawable.ic_nav_home,
            "home"
        )

        addRow(
            "Katalog",
            R.drawable.ic_nav_catalog,
            "catalog"
        )

        addRow(
            "Air Tawar",
            R.drawable.ic_nav_freshwater,
            "freshwater"
        )

        addRow(
            "Air Laut",
            R.drawable.ic_nav_saltwater,
            "saltwater"
        )

        addRow(
            "Panduan",
            R.drawable.ic_nav_guide,
            "guide"
        )

        addRow(
            "Komunitas",
            R.drawable.ic_nav_community,
            "community"
        )

        addRow(
            "Pesanan",
            R.drawable.ic_nav_orders,
            "orders"
        )

        addRow(
            "Produk Favorit",
            R.drawable.ic_nav_favorite,
            "favorites",
            dividerBefore = true
        )

        addRow(
            "Tanya Kiko",
            R.drawable.ic_nav_kiko,
            "kiko"
        )

        addRow(
            "Masuk",
            R.drawable.ic_nav_profile,
            "login"
        )

        addRow(
            "Daftar",
            R.drawable.ic_nav_profile,
            "register"
        )

        // Footer
        val footer = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(14), dp(24), dp(18))

            background = GradientDrawable().apply {
                setColor(bg)
                setStroke(dp(1), line)
            }
        }

        // Language row
        val langRow = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val langLabel = TextView(activity).apply {
            text = "Bahasa"
            textSize = 12f
            setTextColor(muted)
        }

        langRow.addView(
            langLabel,
            LinearLayout.LayoutParams(0, dp(38), 1f)
        )

        val lang = TextView(activity).apply {
            text = " ID   EN "
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(primary)

            background = rounded(
                if (dark) {
                    Color.rgb(35, 42, 57)
                } else {
                    Color.rgb(242, 244, 247)
                },
                dp(24),
                line,
                dp(1)
            )

            setPadding(dp(8), 0, dp(8), 0)

            setOnClickListener {
                Toast.makeText(
                    activity,
                    "Pilihan bahasa belum dihubungkan",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        langRow.addView(
            lang,
            LinearLayout.LayoutParams(dp(82), dp(34))
        )

        footer.addView(langRow)

        // Theme row
        val themeRow = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(12), 0, 0)
            isClickable = true

            setOnClickListener {
                d.dismiss()
                onToggleTheme()
            }
        }

        // Theme toggle menggunakan vector drawable
        val toggle = ImageView(activity).apply {
            setImageResource(
                if (dark) {
                    R.drawable.ic_sun
                } else {
                    R.drawable.ic_moon
                }
            )

            imageTintList = ColorStateList.valueOf(Color.WHITE)
            scaleType = ImageView.ScaleType.CENTER_INSIDE
            setPadding(dp(8), dp(6), dp(8), dp(6))

            background = rounded(
                if (dark) blue else Color.GRAY,
                dp(30),
                Color.TRANSPARENT,
                0
            )

            contentDescription = "Ganti tema"
        }

        themeRow.addView(
            toggle,
            LinearLayout.LayoutParams(dp(52), dp(30))
        )

        val themeLabel = TextView(activity).apply {
            text = if (dark) "Mode Terang" else "Mode Gelap"
            textSize = 14f
            setTextColor(muted)
            setPadding(dp(12), 0, 0, 0)
        }

        themeRow.addView(themeLabel)

        footer.addView(themeRow)
        drawer.addView(footer)

        // Dialog setup
        d.setContentView(overlay)
        d.setCanceledOnTouchOutside(true)

        d.setOnShowListener {
            drawer.translationX = -drawerWidth.toFloat()

            drawer.animate()
                .translationX(0f)
                .setDuration(220)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }

        d.window?.apply {
            setBackgroundDrawableResource(android.R.color.transparent)
            setLayout(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT
            )
            setDimAmount(0f)
            addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            navigationBarColor = bg
            statusBarColor = bg
        }

        d.show()

        d.window?.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT
        )
    }

    fun close() {
        dialog?.dismiss()
    }

    private fun dp(value: Int): Int {
        return (
                value * activity.resources.displayMetrics.density
                ).toInt()
    }

    private fun rounded(
        color: Int,
        radius: Int,
        stroke: Int,
        strokeWidth: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()

            if (strokeWidth > 0) {
                setStroke(strokeWidth, stroke)
            }
        }
    }
}
