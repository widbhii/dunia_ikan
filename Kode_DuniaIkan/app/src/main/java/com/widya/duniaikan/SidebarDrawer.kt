package com.widya.duniaikan

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.ViewCompat

/** Drawer native Android yang meniru Sidebar.jsx website Dunia Ikan. */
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
        val bg = if (dark) Color.rgb(14, 20, 36) else Color.WHITE
        val primary = if (dark) Color.WHITE else Color.rgb(0, 20, 84)
        val muted = if (dark) Color.rgb(160, 171, 193) else Color.rgb(100, 116, 139)
        val line = if (dark) Color.rgb(35, 45, 65) else Color.rgb(235, 239, 245)
        val blue = Color.rgb(2, 103, 193)

        val d = Dialog(activity)
        dialog = d
        d.requestWindowFeature(Window.FEATURE_NO_TITLE)

        val overlay = FrameLayout(activity).apply {
            setBackgroundColor(Color.TRANSPARENT)
            isClickable = true
        }
        val shade = View(activity).apply {
            setBackgroundColor(0x66001454)
            setOnClickListener { d.dismiss() }
        }
        overlay.addView(shade, FrameLayout.LayoutParams(-1, -1))

        val drawer = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            elevation = dp(16).toFloat()
        }
        val drawerWidth = minOf(dp(280), (activity.resources.displayMetrics.widthPixels * 0.82f).toInt())
        val drawerParams = FrameLayout.LayoutParams(drawerWidth, -1, Gravity.START)
        overlay.addView(drawer, drawerParams)

        // Header: wordmark + close button.
        val header = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(24), dp(22), dp(16), dp(18))
        }
        val logo = TextView(activity).apply {
            text = "◉ DUNIA\n   IKAN AQUATIC"
            setTextColor(primary)
            textSize = 17f
            setTypeface(null, Typeface.BOLD)
            letterSpacing = -0.03f
            setLineSpacing(-dp(3).toFloat(), 1f)
        }
        header.addView(logo, LinearLayout.LayoutParams(0, dp(44), 1f))
        val close = TextView(activity).apply {
            text = "×"
            textSize = 27f
            gravity = Gravity.CENTER
            setTextColor(muted)
            background = rounded(line, dp(10), Color.TRANSPARENT, dp(1))
            setOnClickListener { d.dismiss() }
        }
        header.addView(close, LinearLayout.LayoutParams(dp(40), dp(40)))
        drawer.addView(header)

        val scroll = android.widget.ScrollView(activity).apply {
            isFillViewport = false
            overScrollMode = View.OVER_SCROLL_NEVER
        }
        val menuColumn = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(menuColumn)
        drawer.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        fun addRow(label: String, icon: String, key: String, topGap: Int = 0, dividerBefore: Boolean = false) {
            if (dividerBefore) {
                val divider = View(activity).apply { setBackgroundColor(line) }
                val lp = LinearLayout.LayoutParams(-1, dp(1))
                lp.setMargins(dp(24), dp(12), dp(24), dp(12))
                menuColumn.addView(divider, lp)
            }
            val row = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(24), 0, dp(18), 0)
                isClickable = true
                isFocusable = true
                background = android.util.TypedValue().let {
                    val out = android.util.TypedValue()
                    activity.theme.resolveAttribute(android.R.attr.selectableItemBackground, out, true)
                    if (out.resourceId != 0) activity.getDrawable(out.resourceId) else null
                }
                setOnClickListener {
                    d.dismiss()
                    onNavigate(key)
                }
            }
            if (topGap > 0) {
                val spacer = View(activity)
                menuColumn.addView(spacer, LinearLayout.LayoutParams(1, dp(topGap)))
            }
            val glyph = TextView(activity).apply {
                text = icon
                textSize = 22f
                gravity = Gravity.CENTER
                setTextColor(muted)
            }
            row.addView(glyph, LinearLayout.LayoutParams(dp(30), dp(52)))
            val title = TextView(activity).apply {
                text = label
                textSize = 14f
                setTextColor(muted)
                setPadding(dp(12), 0, 0, 0)
            }
            row.addView(title, LinearLayout.LayoutParams(-1, dp(52)))
            menuColumn.addView(row)
        }

        addRow("Beranda", "⌂", "home")
        addRow("Katalog", "▦", "catalog")
        addRow("Air Tawar", "♧", "freshwater")
        addRow("Air Laut", "≋", "saltwater")
        addRow("Panduan", "▢", "guide")
        addRow("Komunitas", "▤", "community")
        addRow("Pesanan", "▣", "orders")
        addRow("Produk Favorit", "♡", "favorites", dividerBefore = true)
        addRow("Tanya Kiko", "▢", "kiko")
        addRow("Masuk", "⇥", "login")
        addRow("Daftar", "♙", "register")

        // Footer language and theme controls.
        val footer = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(14), dp(24), dp(18))
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(bg)
                setStroke(dp(1), line)
            }
        }
        val langRow = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val langLabel = TextView(activity).apply {
            text = "Bahasa"
            textSize = 12f
            setTextColor(muted)
        }
        langRow.addView(langLabel, LinearLayout.LayoutParams(0, dp(38), 1f))
        val lang = TextView(activity).apply {
            text = " ID   EN "
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(primary)
            background = rounded(if (dark) Color.rgb(35, 42, 57) else Color.rgb(242, 244, 247), dp(24), line, dp(1))
            setPadding(dp(8), 0, dp(8), 0)
            setOnClickListener { Toast.makeText(activity, "Pilihan bahasa belum dihubungkan", Toast.LENGTH_SHORT).show() }
        }
        langRow.addView(lang, LinearLayout.LayoutParams(dp(82), dp(34)))
        footer.addView(langRow)

        val themeRow = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(12), 0, 0)
            isClickable = true
            setOnClickListener { d.dismiss(); onToggleTheme() }
        }
        val toggle = TextView(activity).apply {
            text = if (dark) "●     " else "○     "
            textSize = 19f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = rounded(if (dark) blue else Color.GRAY, dp(30), Color.TRANSPARENT, 0)
        }
        themeRow.addView(toggle, LinearLayout.LayoutParams(dp(52), dp(30)))
        val themeLabel = TextView(activity).apply {
            text = if (dark) "Mode Terang" else "Mode Gelap"
            textSize = 14f
            setTextColor(muted)
            setPadding(dp(12), 0, 0, 0)
        }
        themeRow.addView(themeLabel)
        footer.addView(themeRow)
        drawer.addView(footer)

        d.setContentView(overlay)
        d.setCanceledOnTouchOutside(true)
        d.setOnShowListener {
            drawer.translationX = -drawerWidth.toFloat()
            drawer.animate().translationX(0f).setDuration(220).setInterpolator(DecelerateInterpolator()).start()
        }
        d.window?.apply {
            setBackgroundDrawableResource(android.R.color.transparent)
            setLayout(-1, -1)
            setDimAmount(0f)
            addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            navigationBarColor = bg
            statusBarColor = bg
        }
        d.show()
        d.window?.setLayout(-1, -1)
    }

    fun close() { dialog?.dismiss() }

    private fun dp(value: Int): Int = (value * activity.resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, radius: Int, stroke: Int, strokeWidth: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()
            if (strokeWidth > 0) setStroke(strokeWidth, stroke)
        }
}
