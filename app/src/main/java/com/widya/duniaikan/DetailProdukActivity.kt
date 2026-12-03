package com.widya.duniaikan

import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import java.net.HttpURLConnection
import java.net.URL
import java.text.NumberFormat
import java.util.Locale
import java.util.concurrent.Executors

class DetailProdukActivity : ComponentActivity() {

    private val imageExecutor = Executors.newSingleThreadExecutor()

    private val rupiah =
        NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply {
            maximumFractionDigits = 0
        }

    private var productId = -1
    private var productName = ""
    private var productPrice = 0L
    private var productImage = ""
    private var productCategory = ""
    private var productCity = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_produk)

        applySavedTheme()

        productId = intent.getIntExtra(EXTRA_ID, -1)

        productName = intent.getStringExtra(EXTRA_NAME)
            .orEmpty()
            .ifBlank { "Produk DuniaIkan" }

        productPrice = intent.getLongExtra(EXTRA_PRICE, 0L)

        val stock = intent.getIntExtra(EXTRA_STOCK, 0)

        productImage = intent.getStringExtra(EXTRA_IMAGE).orEmpty()

        productCategory = intent.getStringExtra(EXTRA_CATEGORY)
            .orEmpty()
            .ifBlank { "Ikan hias" }

        productCity = intent.getStringExtra(EXTRA_CITY)
            .orEmpty()
            .ifBlank { "Lokasi penjual belum tersedia" }

        val water = intent.getStringExtra(EXTRA_WATER).orEmpty()
        val sex = intent.getStringExtra(EXTRA_SEX).orEmpty()

        val description = intent.getStringExtra(EXTRA_DESCRIPTION)
            .orEmpty()
            .ifBlank {
                "Deskripsi produk belum ditambahkan oleh penjual. " +
                        "Pastikan kondisi produk, kebutuhan perawatan, " +
                        "dan kesesuaian lingkungan akuarium sebelum membeli."
            }

        val isLocalCatalog =
            intent.getBooleanExtra(EXTRA_IS_LOCAL, false)

        findViewById<View>(R.id.btnDetailBack).setOnClickListener {
            finish()
        }

        findViewById<TextView>(R.id.tvDetailName).text = productName

        findViewById<TextView>(R.id.tvDetailPrice).text =
            if (isLocalCatalog) {
                "Katalog koleksi"
            } else {
                rupiah.format(productPrice).replace(",00", "")
            }

        findViewById<TextView>(R.id.tvDetailCategory).text = productCategory

        findViewById<TextView>(R.id.tvDetailStock).text =
            if (isLocalCatalog) {
                "Koleksi katalog aplikasi"
            } else {
                "Stok tersedia: $stock"
            }

        findViewById<TextView>(R.id.tvDetailLocation).text = productCity

        findViewById<TextView>(R.id.tvDetailWater).text =
            water.ifBlank { "Informasi jenis air belum tersedia" }

        findViewById<TextView>(R.id.tvDetailSex).text =
            sex.ifBlank { "Informasi jenis kelamin belum tersedia" }

        findViewById<TextView>(R.id.tvDetailDescription).text = description

        loadProductImage(productImage)

        val btnAddCart =
            findViewById<TextView>(R.id.btnDetailAddCart)

        val btnBuy =
            findViewById<TextView>(R.id.btnDetailBuy)

        if (isLocalCatalog) {
            btnAddCart.visibility = View.GONE
            btnBuy.visibility = View.GONE
        } else {
            btnAddCart.visibility = View.VISIBLE
            btnBuy.visibility = View.VISIBLE

            // TAMBAH KERANJANG
            btnAddCart.setOnClickListener {
                if (!checkLogin()) return@setOnClickListener

                if (productId < 0) {
                    Toast.makeText(
                        this,
                        "Data produk tidak lengkap.",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }

                CartStore.add(
                    this,
                    createCartItem()
                )

                Toast.makeText(
                    this,
                    "$productName ditambahkan ke keranjang",
                    Toast.LENGTH_SHORT
                ).show()
            }

            // BELI SEKARANG
            btnBuy.setOnClickListener {
                if (!checkLogin()) return@setOnClickListener

                if (productId < 0) {
                    Toast.makeText(
                        this,
                        "Data produk tidak lengkap.",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }

                CartStore.add(
                    this,
                    createCartItem()
                )

                Toast.makeText(
                    this,
                    "Produk masuk keranjang. Lanjutkan melalui halaman Keranjang.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // CEK LOGIN SEBELUM MELAKUKAN AKSI
    private fun checkLogin(): Boolean {
        if (UserSession.isLoggedIn(this)) {
            return true
        }

        Toast.makeText(
            this,
            "Silakan login terlebih dahulu untuk melanjutkan.",
            Toast.LENGTH_LONG
        ).show()

        val loginIntent = Intent(
            this,
            LoginActivity::class.java
        ).apply {
            putExtra("login_from_detail", true)
        }

        startActivity(loginIntent)

        return false
    }

    private fun createCartItem(): CartStore.Item {
        return CartStore.Item(
            productId,
            productName,
            productPrice,
            productImage,
            productCategory,
            productCity
        )
    }

    // MEMUAT GAMBAR PRODUK
    private fun loadProductImage(imageUrl: String) {
        val image =
            findViewById<ImageView>(R.id.ivDetailProduct)

        image.setImageResource(R.drawable.katalog_hero)

        if (imageUrl.startsWith("local:")) {
            val resourceName = imageUrl.removePrefix("local:")

            val aliases = when (resourceName) {
                "prod_ikan_kiper" ->
                    listOf(
                        "prod_ikan_kiper",
                        "prod_jkan_kiper",
                        "product_ikan_kiper"
                    )

                "prod_zebra_danio" ->
                    listOf(
                        "prod_zebra_danio",
                        "prod_zebra_danlo",
                        "product_zebra_danio"
                    )

                "prod_botia_macan" ->
                    listOf(
                        "prod_botia_macan",
                        "product_botia_macan"
                    )

                "prod_firefish_goby" ->
                    listOf(
                        "prod_firefish_goby",
                        "product_firefish_goby"
                    )

                "prod_mandarinfish" ->
                    listOf(
                        "prod_mandarinfish",
                        "product_mandarinfish"
                    )

                "prod_royal_gramma" ->
                    listOf(
                        "prod_royal_gramma",
                        "product_royal_gramma"
                    )

                else -> listOf(resourceName)
            }

            val resourceId =
                aliases.firstNotNullOfOrNull { candidate ->
                    resources.getIdentifier(
                        candidate,
                        "drawable",
                        packageName
                    ).takeIf { it != 0 }
                } ?: 0

            if (resourceId != 0) {
                image.setImageResource(resourceId)
            }

            return
        }

        if (imageUrl.isBlank()) return

        imageExecutor.execute {
            try {
                val connection =
                    URL(imageUrl).openConnection() as HttpURLConnection

                val bitmap = try {
                    connection.connectTimeout = 10000
                    connection.readTimeout = 10000
                    connection.doInput = true
                    connection.connect()

                    connection.inputStream.use {
                        BitmapFactory.decodeStream(it)
                    }
                } finally {
                    connection.disconnect()
                }

                if (bitmap != null) {
                    runOnUiThread {
                        if (!isFinishing && !isDestroyed) {
                            image.setImageBitmap(bitmap)
                        }
                    }
                }
            } catch (_: Exception) {
                // Gambar default tetap digunakan.
            }
        }
    }

    // TEMA TERANG DAN GELAP
    private fun applySavedTheme() {
        val light = getSharedPreferences(
            "dunia_ikan_theme",
            MODE_PRIVATE
        ).getBoolean("light", false)

        val bg = if (light) {
            Color.rgb(244, 248, 252)
        } else {
            Color.rgb(8, 20, 38)
        }

        val surface = if (light) {
            Color.WHITE
        } else {
            Color.rgb(16, 35, 60)
        }

        val ink = if (light) {
            Color.rgb(23, 54, 93)
        } else {
            Color.WHITE
        }

        val muted = if (light) {
            Color.rgb(66, 86, 109)
        } else {
            Color.rgb(184, 198, 216)
        }

        findViewById<ScrollView>(R.id.detailScroll)
            ?.setBackgroundColor(bg)

        findViewById<View>(R.id.detailInfoCard)
            ?.background = rounded(surface)

        listOf(
            R.id.tvDetailName,
            R.id.tvDetailPrice,
            R.id.tvDetailStock,
            R.id.tvDetailLocation,
            R.id.tvDetailWater,
            R.id.tvDetailSex,
            R.id.tvDetailDescription,
            R.id.tvDetailHeader
        ).forEach { viewId ->

            val isMuted =
                viewId == R.id.tvDetailDescription ||
                        viewId == R.id.tvDetailStock ||
                        viewId == R.id.tvDetailLocation ||
                        viewId == R.id.tvDetailWater ||
                        viewId == R.id.tvDetailSex

            findViewById<TextView>(viewId)
                ?.setTextColor(if (isMuted) muted else ink)
        }

        findViewById<TextView>(R.id.tvDetailCategory)
            ?.setTextColor(
                if (light) {
                    Color.rgb(22, 115, 184)
                } else {
                    Color.rgb(96, 194, 230)
                }
            )

        findViewById<TextView>(R.id.btnDetailBack)
            ?.setTextColor(ink)

        findViewById<TextView>(R.id.btnDetailAddCart)?.apply {
            setTextColor(
                if (light) {
                    Color.rgb(18, 103, 157)
                } else {
                    Color.rgb(190, 226, 248)
                }
            )

            background = rounded(
                if (light) {
                    Color.rgb(226, 241, 250)
                } else {
                    Color.rgb(24, 62, 91)
                }
            )
        }

        findViewById<TextView>(R.id.btnDetailBuy)?.apply {
            background = rounded(Color.rgb(18, 103, 157))
            setTextColor(Color.WHITE)
        }
    }

    private fun rounded(color: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius =
                12f * resources.displayMetrics.density
        }
    }

    override fun onResume() {
        super.onResume()

        if (findViewById<View>(R.id.detailScroll) != null) {
            applySavedTheme()
        }
    }

    override fun onDestroy() {
        imageExecutor.shutdownNow()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_ID = "detail_product_id"
        const val EXTRA_NAME = "detail_product_name"
        const val EXTRA_PRICE = "detail_product_price"
        const val EXTRA_STOCK = "detail_product_stock"
        const val EXTRA_IMAGE = "detail_product_image"
        const val EXTRA_CATEGORY = "detail_product_category"
        const val EXTRA_CITY = "detail_product_city"
        const val EXTRA_WATER = "detail_product_water"
        const val EXTRA_SEX = "detail_product_sex"
        const val EXTRA_DESCRIPTION = "detail_product_description"
        const val EXTRA_IS_LOCAL = "detail_product_is_local"
    }
}
