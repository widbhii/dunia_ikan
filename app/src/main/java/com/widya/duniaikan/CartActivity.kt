
package com.widya.duniaikan

import android.content.Intent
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

    private val rupiah =
        NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply {
            maximumFractionDigits = 0
        }

    private var isLight = false
    private var isCheckoutInProgress = false

    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout
    private lateinit var totalText: TextView
    private lateinit var checkoutButton: TextView

    private val bg
        get() = if (isLight) {
            Color.rgb(248, 250, 253)
        } else {
            Color.rgb(8, 20, 38)
        }

    private val surface
        get() = if (isLight) {
            Color.WHITE
        } else {
            Color.rgb(16, 35, 60)
        }

    private val primary
        get() = if (isLight) {
            Color.rgb(20, 51, 93)
        } else {
            Color.WHITE
        }

    private val secondary
        get() = if (isLight) {
            Color.rgb(100, 116, 139)
        } else {
            Color.rgb(170, 184, 204)
        }

    private val accent = Color.rgb(0, 119, 182)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        isLight = getSharedPreferences(
            "dunia_ikan_theme",
            MODE_PRIVATE
        ).getBoolean("light", false)

        buildScreen()
        renderItems()

        if (intent.getBooleanExtra("continue_checkout", false)) {
            intent.removeExtra("continue_checkout")

            root.post {
                placeOrder()
            }
        }
    }

    override fun onResume() {
        super.onResume()

        val savedLight = getSharedPreferences(
            "dunia_ikan_theme",
            MODE_PRIVATE
        ).getBoolean("light", false)

        if (::root.isInitialized && savedLight != isLight) {
            isLight = savedLight
            buildScreen()
        }

        if (::content.isInitialized) {
            renderItems()
        }
    }

    private fun buildScreen() {

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }

        // NAVBAR ATAS
        val topNav = layoutInflater.inflate(
            R.layout.view_top_nav,
            root,
            false
        )

        root.addView(
            topNav,
            LinearLayout.LayoutParams(
                -1,
                -2
            )
        )

        // KONTEN UTAMA
        val pageContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                dp(20),
                dp(18),
                dp(20),
                dp(12)
            )
            setBackgroundColor(bg)
        }

        // HEADER HALAMAN
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val title = text(
            "Keranjang Saya",
            22,
            primary,
            true
        )

        header.addView(
            title,
            LinearLayout.LayoutParams(
                0,
                -2,
                1f
            )
        )

        val clear = text(
            "Kosongkan",
            13,
            accent,
            true
        ).apply {
            setPadding(
                dp(8),
                dp(8),
                0,
                dp(8)
            )

            setOnClickListener {
                if (CartStore.getAll(this@CartActivity).isEmpty()) {
                    Toast.makeText(
                        this@CartActivity,
                        "Keranjang sudah kosong",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }

                CartStore.clear(this@CartActivity)
                renderItems()

                Toast.makeText(
                    this@CartActivity,
                    "Keranjang dikosongkan",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        header.addView(clear)
        pageContent.addView(header)

        pageContent.addView(
            text(
                "Periksa kembali pilihan ikan hiasmu",
                13,
                secondary
            ).apply {
                setPadding(
                    0,
                    dp(5),
                    0,
                    dp(16)
                )
            }
        )

        // DAFTAR PRODUK
        val scroll = ScrollView(this).apply {
            clipToPadding = false
            isFillViewport = true
        }

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        scroll.addView(content)

        pageContent.addView(
            scroll,
            LinearLayout.LayoutParams(
                -1,
                0,
                1f
            )
        )

        // FOOTER TOTAL BELANJA
        val footer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                dp(16),
                dp(14),
                dp(16),
                dp(14)
            )
            background = rounded(surface, 18)
        }

        footer.addView(
            text(
                "Total Belanja",
                13,
                secondary
            )
        )

        totalText = text(
            rupiah.format(0),
            22,
            primary,
            true
        )

        footer.addView(totalText)

        checkoutButton = TextView(this).apply {
            text = "Lanjutkan Pembelian"
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            background = rounded(accent, 12)

            setPadding(
                0,
                dp(14),
                0,
                dp(14)
            )

            setOnClickListener {
                placeOrder()
            }
        }

        val checkoutLp = LinearLayout.LayoutParams(
            -1,
            -2
        )

        checkoutLp.topMargin = dp(12)

        footer.addView(
            checkoutButton,
            checkoutLp
        )

        val footerLp = LinearLayout.LayoutParams(
            -1,
            -2
        )

        footerLp.topMargin = dp(12)

        pageContent.addView(
            footer,
            footerLp
        )

        root.addView(
            pageContent,
            LinearLayout.LayoutParams(
                -1,
                0,
                1f
            )
        )

        // NAVBAR BAWAH
        val bottomNav = layoutInflater.inflate(
            R.layout.view_bottom_nav,
            root,
            false
        )

        root.addView(
            bottomNav,
            LinearLayout.LayoutParams(
                -1,
                -2
            )
        )

        setContentView(root)

        // AKTIFKAN NAVBAR GLOBAL
        GlobalNavbar.setup(this, "cart")
    }

    private fun placeOrder() {

        if (isCheckoutInProgress) return

        val items = CartStore.getAll(this)

        if (items.isEmpty()) {
            Toast.makeText(
                this,
                "Keranjang masih kosong",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val email = UserSession.getEmail(this)

        // LOGIN DIPERLUKAN SEBELUM CHECKOUT
        if (email.isNullOrBlank()) {

            isCheckoutInProgress = true
            checkoutButton.isEnabled = false

            val loginIntent = Intent(
                this,
                LoginActivity::class.java
            ).apply {
                putExtra("checkout_after_login", true)
            }

            startActivity(loginIntent)
            return
        }

        isCheckoutInProgress = true
        checkoutButton.isEnabled = false
        checkoutButton.alpha = 0.6f

        val order = OrderStore.create(
            this,
            email,
            items
        )

        if (order == null) {
            isCheckoutInProgress = false
            checkoutButton.isEnabled = true
            checkoutButton.alpha = 1f

            Toast.makeText(
                this,
                "Gagal membuat pesanan",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        // KERANJANG DIKOSONGKAN SETELAH PESANAN TERSIMPAN
        CartStore.clear(this)

        Toast.makeText(
            this,
            "Pesanan berhasil dibuat!",
            Toast.LENGTH_SHORT
        ).show()

        startActivity(
            Intent(
                this,
                OrdersActivity::class.java
            )
        )

        finish()
    }

    private fun renderItems() {

        content.removeAllViews()

        val items = CartStore.getAll(this)

        if (items.isEmpty()) {

            val empty = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER

                setPadding(
                    dp(20),
                    dp(65),
                    dp(20),
                    dp(65)
                )
            }

            empty.addView(
                text(
                    "🛒",
                    48,
                    secondary
                ).apply {
                    gravity = Gravity.CENTER
                }
            )

            empty.addView(
                text(
                    "Keranjang masih kosong",
                    18,
                    primary,
                    true
                ).apply {
                    gravity = Gravity.CENTER

                    setPadding(
                        0,
                        dp(12),
                        0,
                        dp(6)
                    )
                }
            )

            empty.addView(
                text(
                    "Yuk, temukan ikan hias favoritmu di katalog.",
                    13,
                    secondary
                ).apply {
                    gravity = Gravity.CENTER
                }
            )

            content.addView(empty)

            totalText.text = rupiah.format(0)
            checkoutButton.isEnabled = true
            checkoutButton.alpha = 1f

            return
        }

        var total = 0L

        items.forEach { item ->

            total += item.price * item.quantity

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL

                setPadding(
                    dp(15),
                    dp(14),
                    dp(15),
                    dp(14)
                )

                background = rounded(surface, 16)
            }

            card.addView(
                text(
                    item.name,
                    16,
                    primary,
                    true
                )
            )

            card.addView(
                text(
                    "${item.category} • ${item.city}",
                    12,
                    secondary
                ).apply {
                    setPadding(
                        0,
                        dp(4),
                        0,
                        dp(7)
                    )
                }
            )

            card.addView(
                text(
                    rupiah.format(item.price),
                    15,
                    accent,
                    true
                )
            )

            val controls = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val minus = smallButton("−") {

                CartStore.changeQuantity(
                    this@CartActivity,
                    item.id,
                    -1
                )

                renderItems()
            }

            val qty = text(
                item.quantity.toString(),
                15,
                primary,
                true
            ).apply {
                gravity = Gravity.CENTER
            }

            val plus = smallButton("+") {

                CartStore.changeQuantity(
                    this@CartActivity,
                    item.id,
                    1
                )

                renderItems()
            }

            controls.addView(
                minus,
                LinearLayout.LayoutParams(
                    dp(38),
                    dp(36)
                )
            )

            controls.addView(
                qty,
                LinearLayout.LayoutParams(
                    dp(42),
                    dp(36)
                )
            )

            controls.addView(
                plus,
                LinearLayout.LayoutParams(
                    dp(38),
                    dp(36)
                )
            )

            controls.addView(
                View(this),
                LinearLayout.LayoutParams(
                    0,
                    1,
                    1f
                )
            )

            val remove = text(
                "Hapus",
                13,
                Color.rgb(220, 65, 65),
                true
            ).apply {
                setPadding(
                    dp(8),
                    dp(8),
                    0,
                    dp(8)
                )

                setOnClickListener {

                    CartStore.remove(
                        this@CartActivity,
                        item.id
                    )

                    renderItems()
                }
            }

            controls.addView(remove)

            val controlLp = LinearLayout.LayoutParams(
                -1,
                -2
            )

            controlLp.topMargin = dp(12)

            card.addView(
                controls,
                controlLp
            )

            val cardLp = LinearLayout.LayoutParams(
                -1,
                -2
            )

            cardLp.bottomMargin = dp(12)

            content.addView(
                card,
                cardLp
            )
        }

        totalText.text = rupiah.format(total)

        checkoutButton.isEnabled = true
        checkoutButton.alpha = 1f
    }

    private fun smallButton(
        label: String,
        action: () -> Unit
    ) = TextView(this).apply {

        text = label
        textSize = 20f
        gravity = Gravity.CENTER
        setTextColor(primary)
        background = rounded(bg, 9)

        setOnClickListener {
            action()
        }
    }

    private fun text(
        value: String,
        size: Int,
        color: Int,
        bold: Boolean = false
    ) = TextView(this).apply {

        text = value
        textSize = size.toFloat()
        setTextColor(color)

        if (bold) {
            typeface = Typeface.DEFAULT_BOLD
        }
    }

    private fun rounded(
        color: Int,
        radius: Int
    ) = GradientDrawable().apply {

        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun dp(value: Int): Int {
        return (
                value * resources.displayMetrics.density
                ).toInt()
    }
}
