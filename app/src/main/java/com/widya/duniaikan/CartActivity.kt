package com.widya.duniaikan

import android.app.AlertDialog
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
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

        val topNav = layoutInflater.inflate(
            R.layout.view_top_nav,
            root,
            false
        )

        root.addView(
            topNav,
            LinearLayout.LayoutParams(-1, -2)
        )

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
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val clear = text(
            "Kosongkan",
            13,
            accent,
            true
        ).apply {
            setPadding(dp(8), dp(8), 0, dp(8))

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
                setPadding(0, dp(5), 0, dp(16))
            }
        )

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
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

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
            text("Total Belanja", 13, secondary)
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

            setPadding(0, dp(14), 0, dp(14))

            setOnClickListener {
                placeOrder()
            }
        }

        footer.addView(
            checkoutButton,
            LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = dp(12)
            }
        )

        pageContent.addView(
            footer,
            LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = dp(12)
            }
        )

        root.addView(
            pageContent,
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

        GlobalNavbar.setup(this, "cart")
    }

    // =====================================================
    // PROSES CHECKOUT
    // =====================================================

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

        showCheckoutForm(email, items)
    }

    private fun showCheckoutForm(
        email: String,
        items: List<CartStore.Item>
    ) {

        val prefs = getSharedPreferences(
            "dunia_ikan_checkout",
            MODE_PRIVATE
        )

        val savedName = prefs.getString(
            "full_name",
            UserSession.getName(this) ?: ""
        ) ?: ""

        val savedPhone = prefs.getString("phone", "") ?: ""
        val savedAddress = prefs.getString("address", "") ?: ""

        val form = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(10), dp(22), dp(8))
        }

        fun addLabel(value: String) {
            form.addView(
                TextView(this).apply {
                    text = value
                    textSize = 13f
                    setTextColor(primary)
                    setTypeface(null, Typeface.BOLD)
                    setPadding(0, dp(12), 0, dp(6))
                }
            )
        }

        fun createInput(
            hintText: String,
            value: String,
            inputType: Int = InputType.TYPE_CLASS_TEXT
        ): EditText {

            return EditText(this).apply {
                hint = hintText
                setText(value)
                textSize = 14f
                setTextColor(primary)
                setHintTextColor(secondary)
                this.inputType = inputType

                setPadding(
                    dp(12),
                    dp(11),
                    dp(12),
                    dp(11)
                )

                background = rounded(
                    if (isLight) {
                        Color.rgb(242, 246, 250)
                    } else {
                        Color.rgb(27, 48, 73)
                    },
                    10
                )
            }
        }

        // NAMA LENGKAP
        addLabel("Nama Lengkap *")

        val nameInput = createInput(
            "Masukkan nama lengkap",
            savedName
        )

        nameInput.setSingleLine(true)

        form.addView(
            nameInput,
            LinearLayout.LayoutParams(-1, dp(52))
        )

        // NOMOR HP
        addLabel("Nomor HP *")

        val phoneInput = createInput(
            "Contoh: 081234567890",
            savedPhone,
            InputType.TYPE_CLASS_PHONE
        )

        phoneInput.setSingleLine(true)

        form.addView(
            phoneInput,
            LinearLayout.LayoutParams(-1, dp(52))
        )

        // ALAMAT LENGKAP
        addLabel("Alamat Lengkap *")

        val addressInput = createInput(
            "Nama jalan, nomor rumah, RT/RW, kecamatan, kota, dan kode pos",
            savedAddress,
            InputType.TYPE_CLASS_TEXT or
                    InputType.TYPE_TEXT_FLAG_MULTI_LINE
        ).apply {
            minLines = 3
            maxLines = 4
            gravity = Gravity.TOP or Gravity.START
        }

        form.addView(
            addressInput,
            LinearLayout.LayoutParams(-1, dp(105))
        )

        // METODE PEMBAYARAN
        addLabel("Metode Pembayaran *")

        val paymentGroup = RadioGroup(this).apply {
            orientation = RadioGroup.VERTICAL
        }

        val paymentOptions = listOf(
            "COD (Bayar di Tempat)",
            "Transfer Bank",
            "QRIS"
        )

        paymentOptions.forEachIndexed { index, method ->

            val radio = RadioButton(this).apply {
                id = View.generateViewId()
                text = method
                textSize = 14f
                setTextColor(primary)
                buttonTintList = ColorStateList.valueOf(accent)

                setPadding(
                    dp(4),
                    dp(8),
                    dp(4),
                    dp(8)
                )
            }

            paymentGroup.addView(radio)

            if (index == 0) {
                paymentGroup.check(radio.id)
            }
        }

        form.addView(
            paymentGroup,
            LinearLayout.LayoutParams(-1, -2)
        )

        form.addView(
            TextView(this).apply {
                text = "* Semua data wajib diisi untuk melanjutkan pembelian."
                textSize = 11f
                setTextColor(secondary)
                setPadding(0, dp(10), 0, 0)
            }
        )

        val dialog = AlertDialog.Builder(this)
            .setTitle("Data Pengiriman")
            .setMessage("Lengkapi informasi penerima pesananmu.")
            .setView(form)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Buat Pesanan", null)
            .create()

        dialog.setOnShowListener {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    val fullName = nameInput.text.toString().trim()
                    val phone = phoneInput.text.toString().trim()
                    val address = addressInput.text.toString().trim()

                    val phoneDigits = phone.filter {
                        it.isDigit()
                    }

                    if (fullName.length < 3) {
                        nameInput.error =
                            "Masukkan nama lengkap yang valid"
                        nameInput.requestFocus()
                        return@setOnClickListener
                    }

                    if (phoneDigits.length !in 9..15) {
                        phoneInput.error =
                            "Nomor HP harus terdiri dari 9-15 digit"
                        phoneInput.requestFocus()
                        return@setOnClickListener
                    }

                    if (address.length < 10) {
                        addressInput.error =
                            "Masukkan alamat lengkap"
                        addressInput.requestFocus()
                        return@setOnClickListener
                    }

                    val selectedPaymentId =
                        paymentGroup.checkedRadioButtonId

                    if (selectedPaymentId == -1) {
                        Toast.makeText(
                            this,
                            "Pilih metode pembayaran terlebih dahulu",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setOnClickListener
                    }

                    val selectedPayment = findViewById<RadioButton>(
                        selectedPaymentId
                    ).text.toString()

                    if (isCheckoutInProgress) {
                        return@setOnClickListener
                    }

                    isCheckoutInProgress = true
                    checkoutButton.isEnabled = false
                    checkoutButton.alpha = 0.6f

                    val order = OrderStore.create(
                        this,
                        email,
                        items,
                        fullName,
                        phone,
                        address,
                        selectedPayment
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

                        dialog.dismiss()
                        return@setOnClickListener
                    }

                    prefs.edit()
                        .putString("full_name", fullName)
                        .putString("phone", phone)
                        .putString("address", address)
                        .apply()

                    UserSession.saveName(this, fullName)

                    CartStore.clear(this)

                    Toast.makeText(
                        this,
                        "Pesanan berhasil dibuat!",
                        Toast.LENGTH_SHORT
                    ).show()

                    dialog.dismiss()

                    startActivity(
                        Intent(
                            this,
                            OrdersActivity::class.java
                        )
                    )

                    finish()
                }
        }

        dialog.show()
    }

    // =====================================================
    // TAMPILAN ITEM KERANJANG
    // =====================================================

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
                text("🛒", 48, secondary).apply {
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
                    setPadding(0, dp(12), 0, dp(6))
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
                    setPadding(0, dp(4), 0, dp(7))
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
                LinearLayout.LayoutParams(dp(38), dp(36))
            )

            controls.addView(
                qty,
                LinearLayout.LayoutParams(dp(42), dp(36))
            )

            controls.addView(
                plus,
                LinearLayout.LayoutParams(dp(38), dp(36))
            )

            controls.addView(
                View(this),
                LinearLayout.LayoutParams(0, 1, 1f)
            )

            val remove = text(
                "Hapus",
                13,
                Color.rgb(220, 65, 65),
                true
            ).apply {
                setPadding(dp(8), dp(8), 0, dp(8))

                setOnClickListener {
                    CartStore.remove(
                        this@CartActivity,
                        item.id
                    )
                    renderItems()
                }
            }

            controls.addView(remove)

            card.addView(
                controls,
                LinearLayout.LayoutParams(-1, -2).apply {
                    topMargin = dp(12)
                }
            )

            content.addView(
                card,
                LinearLayout.LayoutParams(-1, -2).apply {
                    bottomMargin = dp(12)
                }
            )
        }

        totalText.text = rupiah.format(total)

        checkoutButton.isEnabled = true
        checkoutButton.alpha = 1f
    }

    // =====================================================
    // KOMPONEN TAMPILAN
    // =====================================================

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
