package com.widya.duniaikan

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OrdersActivity : ComponentActivity() {

    private var isLight = false

    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout

    private val rupiah =
        NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply {
            maximumFractionDigits = 0
        }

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

    private val accent = Color.rgb(49, 87, 183)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        isLight = getSharedPreferences(
            "dunia_ikan_theme",
            MODE_PRIVATE
        ).getBoolean("light", false)

        buildScreen()
        renderOrders()
    }

    override fun onResume() {
        super.onResume()

        if (::root.isInitialized) {

            val savedLight = getSharedPreferences(
                "dunia_ikan_theme",
                MODE_PRIVATE
            ).getBoolean("light", false)

            if (savedLight != isLight) {
                isLight = savedLight
                buildScreen()
            }

            renderOrders()
        }
    }

    private fun buildScreen() {

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }

        val topNav = layoutInflater.inflate(
            R.layout.view_top_nav,
            root,
            false
        )

        root.addView(
            topNav,
            LinearLayout.LayoutParams(-1, -2)
        )

        val scroll = ScrollView(this).apply {
            clipToPadding = false
            isFillViewport = true
        }

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                dp(20),
                dp(22),
                dp(20),
                dp(24)
            )
        }

        scroll.addView(content)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        val bottomNav = layoutInflater.inflate(
            R.layout.view_bottom_nav,
            root,
            false
        )

        root.addView(
            bottomNav,
            LinearLayout.LayoutParams(-1, -2)
        )

        setContentView(root)

        GlobalNavbar.setup(this, "orders")
    }

    private fun renderOrders() {

        content.removeAllViews()

        val email = UserSession.getEmail(this)

        content.addView(
            text(
                "Pesanan Saya",
                25,
                primary,
                true
            )
        )

        content.addView(
            text(
                "Pantau dan kelola semua pesanan ikan hiasmu.",
                13,
                secondary
            ).apply {
                setPadding(0, dp(5), 0, dp(20))
            }
        )

        if (email.isNullOrBlank()) {

            showEmpty(
                "Silakan login terlebih dahulu",
                "Login untuk melihat riwayat pesananmu."
            )

            addActionButton("Login Sekarang") {
                startActivity(
                    Intent(
                        this,
                        LoginActivity::class.java
                    )
                )
            }

            return
        }

        val orders = OrderStore.getAll(this, email)

        if (orders.isEmpty()) {

            showEmpty(
                "Belum Ada Pesanan",
                "Pesanan yang kamu buat akan muncul di halaman ini."
            )

            addActionButton("Mulai Belanja") {
                DuniaIkanNavigation.navigateTo(
                    this,
                    "catalog",
                    "orders"
                )
            }

            return
        }

        val pending = orders.count {
            it.status == "Menunggu Pembayaran"
        }

        val summary = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(
                dp(15),
                dp(15),
                dp(15),
                dp(15)
            )
            background = rounded(surface, 15)
        }

        val summaryText = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        summaryText.addView(
            text(
                "${orders.size} Pesanan",
                16,
                primary,
                true
            )
        )

        summaryText.addView(
            text(
                "$pending menunggu pembayaran",
                12,
                secondary
            )
        )

        summary.addView(
            summaryText,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        content.addView(
            summary,
            LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = dp(18)
            }
        )

        content.addView(
            text(
                "Riwayat Pesanan",
                17,
                primary,
                true
            ).apply {
                setPadding(0, 0, 0, dp(12))
            }
        )

        orders.forEach { order ->
            content.addView(
                createOrderCard(order),
                LinearLayout.LayoutParams(-1, -2).apply {
                    bottomMargin = dp(14)
                }
            )
        }
    }

    private fun createOrderCard(
        order: OrderStore.Order
    ): LinearLayout {

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                dp(15),
                dp(15),
                dp(15),
                dp(15)
            )
            background = rounded(surface, 16)
        }

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val orderTitle = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        orderTitle.addView(
            text(
                "Pesanan #${order.id}",
                14,
                primary,
                true
            )
        )

        val date = SimpleDateFormat(
            "dd MMM yyyy, HH:mm",
            Locale("id", "ID")
        ).format(Date(order.createdAt))

        orderTitle.addView(
            text(
                date,
                11,
                secondary
            ).apply {
                setPadding(0, dp(4), 0, 0)
            }
        )

        top.addView(
            orderTitle,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val statusColor = when (order.status) {
            "Menunggu Pembayaran" -> Color.rgb(217, 119, 6)
            "Diproses" -> Color.rgb(37, 99, 235)
            "Dikirim" -> Color.rgb(8, 145, 178)
            "Selesai" -> Color.rgb(22, 163, 74)
            else -> Color.rgb(220, 65, 65)
        }

        val status = TextView(this).apply {
            text = order.status
            textSize = 10f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(statusColor)
            setPadding(
                dp(9),
                dp(6),
                dp(9),
                dp(6)
            )
            background = rounded(
                if (isLight) {
                    Color.rgb(239, 246, 255)
                } else {
                    Color.rgb(28, 49, 77)
                },
                20
            )
        }

        top.addView(status)
        card.addView(top)

        addDivider(card)

        order.items.forEach { item ->

            val itemRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(7), 0, dp(7))
            }

            val itemInfo = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
            }

            itemInfo.addView(
                text(
                    item.name,
                    14,
                    primary,
                    true
                )
            )

            itemInfo.addView(
                text(
                    "${item.category} • ${item.city}",
                    11,
                    secondary
                ).apply {
                    setPadding(0, dp(3), 0, 0)
                }
            )

            itemRow.addView(
                itemInfo,
                LinearLayout.LayoutParams(0, -2, 1f)
            )

            itemRow.addView(
                text(
                    "x${item.quantity}",
                    12,
                    secondary
                )
            )

            card.addView(itemRow)
        }

        addDivider(card)

        // METODE PEMBAYARAN
        val paymentInfo = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                0,
                dp(5),
                0,
                dp(5)
            )
        }

        paymentInfo.addView(
            text(
                "Metode Pembayaran",
                12,
                secondary
            )
        )

        paymentInfo.addView(
            text(
                order.paymentMethod,
                14,
                primary,
                true
            ).apply {
                setPadding(0, dp(4), 0, 0)
            }
        )

        card.addView(paymentInfo)

        addDivider(card)

        val totalRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        totalRow.addView(
            text(
                "Total Belanja",
                13,
                secondary
            ),
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        totalRow.addView(
            text(
                rupiah.format(order.total),
                17,
                accent,
                true
            )
        )

        card.addView(totalRow)

        if (order.status == "Menunggu Pembayaran") {

            val cancelButton = TextView(this).apply {
                text = "Batalkan Pesanan"
                gravity = Gravity.CENTER
                textSize = 13f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.rgb(220, 65, 65))
                setPadding(0, dp(12), 0, dp(12))

                background = rounded(
                    if (isLight) {
                        Color.rgb(255, 241, 242)
                    } else {
                        Color.rgb(65, 30, 40)
                    },
                    10
                )

                setOnClickListener {
                    confirmCancel(order)
                }
            }

            card.addView(
                cancelButton,
                LinearLayout.LayoutParams(-1, -2).apply {
                    topMargin = dp(14)
                }
            )
        }

        return card
    }

    private fun confirmCancel(
        order: OrderStore.Order
    ) {

        AlertDialog.Builder(this)
            .setTitle("Batalkan Pesanan?")
            .setMessage(
                "Apakah kamu yakin ingin membatalkan pesanan #${order.id}?"
            )
            .setNegativeButton("Tidak", null)
            .setPositiveButton("Ya, Batalkan") { _, _ ->

                val success = OrderStore.cancel(
                    this,
                    order.id
                )

                if (success) {
                    renderOrders()
                }

                Toast.makeText(
                    this,
                    if (success) {
                        "Pesanan berhasil dibatalkan"
                    } else {
                        "Pesanan tidak dapat dibatalkan"
                    },
                    Toast.LENGTH_SHORT
                ).show()
            }
            .show()
    }

    private fun showEmpty(
        title: String,
        description: String
    ) {

        val empty = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(
                dp(15),
                dp(55),
                dp(15),
                dp(35)
            )
        }

        empty.addView(
            text("📦", 48, secondary).apply {
                gravity = Gravity.CENTER
            }
        )

        empty.addView(
            text(
                title,
                18,
                primary,
                true
            ).apply {
                gravity = Gravity.CENTER
                setPadding(0, dp(14), 0, dp(7))
            }
        )

        empty.addView(
            text(
                description,
                13,
                secondary
            ).apply {
                gravity = Gravity.CENTER
            }
        )

        content.addView(empty)
    }

    private fun addActionButton(
        label: String,
        action: () -> Unit
    ) {

        val button = TextView(this).apply {
            text = label
            gravity = Gravity.CENTER
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setPadding(0, dp(14), 0, dp(14))
            background = rounded(accent, 12)

            setOnClickListener {
                action()
            }
        }

        content.addView(
            button,
            LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = dp(12)
            }
        )
    }

    private fun addDivider(parent: LinearLayout) {

        val divider = View(this).apply {
            setBackgroundColor(
                if (isLight) {
                    Color.rgb(230, 235, 243)
                } else {
                    Color.rgb(48, 67, 91)
                }
            )
        }

        parent.addView(
            divider,
            LinearLayout.LayoutParams(-1, dp(1)).apply {
                topMargin = dp(12)
                bottomMargin = dp(12)
            }
        )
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
