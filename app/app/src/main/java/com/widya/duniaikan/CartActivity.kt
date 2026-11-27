package com.widya.duniaikan

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.activity.ComponentActivity
import java.text.NumberFormat
import java.util.Locale

class CartActivity : ComponentActivity() {
    private val rupiah = NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply {
        maximumFractionDigits = 0
    }
    private var isLight = true
    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout
    private lateinit var totalText: TextView

    private val bg get() = if (isLight) Color.rgb(248, 250, 253) else Color.rgb(8, 20, 38)
    private val surface get() = if (isLight) Color.WHITE else Color.rgb(16, 35, 60)
    private val primary get() = if (isLight) Color.rgb(20, 51, 93) else Color.WHITE
    private val secondary get() = if (isLight) Color.rgb(100, 116, 139) else Color.rgb(170, 184, 204)
    private val accent = Color.rgb(0, 119, 182)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("dunia_ikan_theme", MODE_PRIVATE)
        isLight = prefs.getBoolean("light", false)
        buildScreen()
        renderItems()
    }

    override fun onResume() {
        super.onResume()
        val savedLight = getSharedPreferences("dunia_ikan_theme", MODE_PRIVATE)
            .getBoolean("light", false)
        if (::root.isInitialized && savedLight != isLight) {
            isLight = savedLight
            buildScreen()
        }
        if (::content.isInitialized) renderItems()
    }

    private fun buildScreen() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(20))
            setBackgroundColor(bg)
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val back = text("‹", 34, primary).apply {
            gravity = Gravity.CENTER
            setOnClickListener { finish() }
        }
        header.addView(back, LinearLayout.LayoutParams(dp(42), dp(48)))
        val title = text("Keranjang Saya", 22, primary, true)
        header.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        val clear = text("Kosongkan", 13, accent, true).apply {
            setOnClickListener {
                CartStore.clear(this@CartActivity)
                renderItems()
                Toast.makeText(this@CartActivity, "Keranjang dikosongkan", Toast.LENGTH_SHORT).show()
            }
        }
        header.addView(clear)
        root.addView(header)
        root.addView(text("Periksa kembali pilihan ikan hiasmu", 13, secondary).apply {
            setPadding(dp(42), 0, 0, dp(18))
        })
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val footer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = rounded(surface, 18)
        }
        footer.addView(text("Total Belanja", 13, secondary))
        totalText = text("Rp0", 22, primary, true)
        footer.addView(totalText)
        val checkout = TextView(this).apply {
            text = "Lanjutkan Pembelian"
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            background = rounded(accent, 12)
            setPadding(0, dp(14), 0, dp(14))
            setOnClickListener {
                if (CartStore.getAll(this@CartActivity).isEmpty()) {
                    Toast.makeText(this@CartActivity, "Keranjang masih kosong", Toast.LENGTH_SHORT).show()
                } else {
                    startActivity(android.content.Intent(this@CartActivity, LoginActivity::class.java))
                }
            }
        }
        val lp = LinearLayout.LayoutParams(-1, -2)
        lp.topMargin = dp(12)
        footer.addView(checkout, lp)
        val footerLp = LinearLayout.LayoutParams(-1, -2)
        footerLp.topMargin = dp(12)
        root.addView(footer, footerLp)
        setContentView(root)
    }

    private fun renderItems() {
        content.removeAllViews()
        val items = CartStore.getAll(this)
        if (items.isEmpty()) {
            val empty = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(20), dp(65), dp(20), dp(65))
            }
            empty.addView(text("🛒", 48, secondary).apply { gravity = Gravity.CENTER })
            empty.addView(text("Keranjang masih kosong", 18, primary, true).apply {
                gravity = Gravity.CENTER
                setPadding(0, dp(12), 0, dp(6))
            })
            empty.addView(text("Yuk, temukan ikan hias favoritmu di katalog.", 13, secondary).apply { gravity = Gravity.CENTER })
            content.addView(empty)
            totalText.text = rupiah.format(0)
            return
        }
        var total = 0L
        items.forEach { item ->
            total += item.price * item.quantity
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(15), dp(14), dp(15), dp(14))
                background = rounded(surface, 16)
            }
            card.addView(text(item.name, 16, primary, true))
            card.addView(text("${item.category} • ${item.city}", 12, secondary).apply {
                setPadding(0, dp(4), 0, dp(7))
            })
            card.addView(text(rupiah.format(item.price), 15, accent, true))
            val controls = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            val minus = smallButton("−") { CartStore.changeQuantity(this@CartActivity, item.id, -1); renderItems() }
            val qty = text(item.quantity.toString(), 15, primary, true).apply {
                gravity = Gravity.CENTER
            }
            val plus = smallButton("+") { CartStore.changeQuantity(this@CartActivity, item.id, 1); renderItems() }
            controls.addView(minus, LinearLayout.LayoutParams(dp(38), dp(36)))
            controls.addView(qty, LinearLayout.LayoutParams(dp(42), dp(36)))
            controls.addView(plus, LinearLayout.LayoutParams(dp(38), dp(36)))
            val spacer = View(this)
            controls.addView(spacer, LinearLayout.LayoutParams(0, 1, 1f))
            val remove = text("Hapus", 13, Color.rgb(220, 65, 65), true).apply {
                setOnClickListener { CartStore.remove(this@CartActivity, item.id); renderItems() }
            }
            controls.addView(remove)
            val controlLp = LinearLayout.LayoutParams(-1, -2)
            controlLp.topMargin = dp(12)
            card.addView(controls, controlLp)
            val lp = LinearLayout.LayoutParams(-1, -2)
            lp.bottomMargin = dp(12)
            content.addView(card, lp)
        }
        totalText.text = rupiah.format(total)
    }

    private fun smallButton(label: String, action: () -> Unit) = TextView(this).apply {
        text = label
        textSize = 20f
        gravity = Gravity.CENTER
        setTextColor(primary)
        background = rounded(bg, 9)
        setOnClickListener { action() }
    }

    private fun text(value: String, size: Int, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = value
        textSize = size.toFloat()
        setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
