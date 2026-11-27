package com.widya.duniaikan

import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.ComponentActivity
import java.net.HttpURLConnection
import java.net.URL
import java.text.NumberFormat
import java.util.Locale
import java.util.concurrent.Executors

class DetailProdukActivity : ComponentActivity() {
    private val imageExecutor = Executors.newSingleThreadExecutor()
    private val rupiah = NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply { maximumFractionDigits = 0 }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_produk)
        applySavedTheme()

        val id = intent.getIntExtra(EXTRA_ID, -1)
        val name = intent.getStringExtra(EXTRA_NAME).orEmpty().ifBlank { "Produk DuniaIkan" }
        val price = intent.getLongExtra(EXTRA_PRICE, 0L)
        val stock = intent.getIntExtra(EXTRA_STOCK, 0)
        val imageUrl = intent.getStringExtra(EXTRA_IMAGE).orEmpty()
        val category = intent.getStringExtra(EXTRA_CATEGORY).orEmpty().ifBlank { "Ikan hias" }
        val city = intent.getStringExtra(EXTRA_CITY).orEmpty().ifBlank { "Lokasi penjual belum tersedia" }
        val water = intent.getStringExtra(EXTRA_WATER).orEmpty()
        val sex = intent.getStringExtra(EXTRA_SEX).orEmpty()

        findViewById<View>(R.id.btnDetailBack).setOnClickListener { finish() }
        findViewById<TextView>(R.id.tvDetailName).text = name
        findViewById<TextView>(R.id.tvDetailPrice).text = rupiah.format(price).replace(",00", "")
        findViewById<TextView>(R.id.tvDetailCategory).text = category
        findViewById<TextView>(R.id.tvDetailStock).text = "Stok tersedia: $stock"
        findViewById<TextView>(R.id.tvDetailLocation).text = city
        findViewById<TextView>(R.id.tvDetailWater).text = water.ifBlank { "Informasi jenis air belum tersedia" }
        findViewById<TextView>(R.id.tvDetailSex).text = sex.ifBlank { "Informasi jenis kelamin belum tersedia" }
        findViewById<TextView>(R.id.tvDetailDescription).text =
            "Lihat informasi produk sebelum membeli. Pastikan kondisi ikan, kebutuhan perawatan, dan kesesuaian lingkungan akuarium dengan penjual. Hubungi penjual untuk memastikan detail dan ketersediaan terbaru."

        val image = findViewById<ImageView>(R.id.ivDetailProduct)
        if (imageUrl.isNotBlank()) imageExecutor.execute {
            try {
                val connection = URL(imageUrl).openConnection() as HttpURLConnection
                connection.connectTimeout = 10000
                connection.readTimeout = 10000
                connection.doInput = true
                connection.connect()
                val bitmap = connection.inputStream.use { BitmapFactory.decodeStream(it) }
                connection.disconnect()
                if (bitmap != null) runOnUiThread { image.setImageBitmap(bitmap) }
            } catch (_: Exception) { }
        }

        findViewById<TextView>(R.id.btnDetailAddCart).setOnClickListener {
            if (id < 0) {
                Toast.makeText(this, "Data produk tidak lengkap.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            CartStore.add(this, CartStore.Item(id, name, price, imageUrl, category, city))
            Toast.makeText(this, "$name ditambahkan ke keranjang", Toast.LENGTH_SHORT).show()
        }
        findViewById<TextView>(R.id.btnDetailBuy).setOnClickListener {
            if (id >= 0) CartStore.add(this, CartStore.Item(id, name, price, imageUrl, category, city))
            Toast.makeText(this, "Produk masuk keranjang. Lanjutkan melalui halaman Keranjang.", Toast.LENGTH_LONG).show()
        }
    }

    private fun applySavedTheme() {
        val light = getSharedPreferences("dunia_ikan_theme", MODE_PRIVATE)
            .getBoolean("light", false)
        val bg = if (light) Color.rgb(244, 248, 252) else Color.rgb(8, 20, 38)
        val surface = if (light) Color.WHITE else Color.rgb(16, 35, 60)
        val ink = if (light) Color.rgb(23, 54, 93) else Color.WHITE
        val muted = if (light) Color.rgb(66, 86, 109) else Color.rgb(184, 198, 216)
        val scroll = findViewById<ScrollView>(R.id.detailScroll)
        scroll?.setBackgroundColor(bg)
        findViewById<View>(R.id.detailInfoCard)?.setBackgroundColor(surface)
        listOf(R.id.tvDetailName, R.id.tvDetailPrice, R.id.tvDetailStock,
            R.id.tvDetailLocation, R.id.tvDetailWater, R.id.tvDetailSex,
            R.id.tvDetailDescription, R.id.tvDetailHeader).forEach { id ->
            runCatching { findViewById<TextView>(id)?.setTextColor(if (id == R.id.tvDetailDescription || id == R.id.tvDetailStock || id == R.id.tvDetailLocation || id == R.id.tvDetailWater || id == R.id.tvDetailSex) muted else ink) }
        }
        findViewById<TextView>(R.id.btnDetailBack)?.setTextColor(ink)
        findViewById<TextView>(R.id.btnDetailAddCart)?.setTextColor(if (light) Color.rgb(18, 103, 157) else Color.rgb(190, 226, 248))
        findViewById<TextView>(R.id.btnDetailAddCart)?.background = rounded(if (light) Color.rgb(226, 241, 250) else Color.rgb(24, 62, 91))
        findViewById<TextView>(R.id.btnDetailBuy)?.background = rounded(Color.rgb(18, 103, 157))
    }

    private fun rounded(color: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = 12f * resources.displayMetrics.density
    }

    override fun onResume() {
        super.onResume()
        if (findViewById<View>(R.id.detailScroll) != null) applySavedTheme()
    }

    override fun onDestroy() { imageExecutor.shutdownNow(); super.onDestroy() }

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
    }
}
