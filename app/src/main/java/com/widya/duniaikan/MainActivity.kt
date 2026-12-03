package com.widya.duniaikan

import android.app.AlertDialog
import android.app.Dialog
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.MediaPlayer
import android.os.Bundle
import android.view.Gravity
import android.view.Surface
import android.view.TextureView
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : ComponentActivity(), TextureView.SurfaceTextureListener {

    private lateinit var prefs: SharedPreferences

    private var isLightTheme = true
    private var showAllCategories = false
    private var selectedProductFilter = "Semua"

    private lateinit var categoryAdapter: CategoryAdapter

    private var heroPlayer: MediaPlayer? = null
    private var heroSurface: Surface? = null
    private var heroPrepared = false
    private var activityResumed = false

    private data class FishCategory(
        val name: String,
        val image: Int,
        val query: String = name
    )

    private data class FishProduct(
        val id: Int,
        val name: String,
        val price: String,
        val location: String,
        val image: Int,
        val water: String,
        val sex: String = "",
        val description: String
    )

    private val categories by lazy {
        listOf(
            FishCategory("Cupang", R.drawable.cat_cupang),
            FishCategory("Channa", R.drawable.cat_channa),
            FishCategory("Arwana", R.drawable.cat_arwana),
            FishCategory("Koi", R.drawable.cat_koi),
            FishCategory("Mas Koki", R.drawable.cat_mas_koki),
            FishCategory("Louhan", R.drawable.cat_louhan),
            FishCategory("Discus", R.drawable.cat_discus),
            FishCategory("Guppy", R.drawable.cat_guppy),
            FishCategory("Neon Tetra", R.drawable.cat_neon_tetra),
            FishCategory("Ikan Badut", R.drawable.cat_clownfish),
            FishCategory("Blue Tang", R.drawable.cat_blue_tang),

            FishCategory(
                "Filter Aquarium",
                R.drawable.cat_filter_aquarium
            ),
            FishCategory(
                "Tank Aquarium",
                R.drawable.cat_tank_aquarium
            ),
            FishCategory(
                "Pakan & Pelet",
                R.drawable.cat_pakan_ikan
            ),
            FishCategory(
                "Perawatan Air",
                R.drawable.cat_perawatan_air
            ),
            FishCategory("Anubias", R.drawable.cat_anubias),
            FishCategory(
                "Bucephalandra",
                R.drawable.cat_bucephalandra
            ),
            FishCategory(
                "Tanaman Hias",
                R.drawable.cat_tanaman_hias
            )
        )
    }

    private val products by lazy {
        listOf(
            FishProduct(
                id = -2001,
                name = "Zebra Danio Klasik",
                price = "Rp 24.000",
                location = "Jakarta Barat",
                image = R.drawable.prod_zebra_danio,
                water = "Air Tawar",
                sex = "Jantan",
                description = "Zebra Danio merupakan ikan hias air tawar yang aktif dan memiliki corak garis horizontal khas pada tubuhnya. Ikan ini cocok dipelihara dalam akuarium komunitas dengan ruang berenang yang cukup. Perhatikan kualitas air dan kondisi akuarium agar ikan tetap sehat."
            ),
            FishProduct(
                id = -2002,
                name = "Red Firefish Goby",
                price = "Rp 125.000",
                location = "Kota Denpasar",
                image = R.drawable.prod_firefish_goby,
                water = "Air Laut",
                description = "Red Firefish Goby memiliki warna tubuh cerah dengan bentuk tubuh ramping dan sirip yang menarik. Ikan laut ini cocok untuk akuarium air asin yang sudah stabil. Sediakan tempat berlindung dan pastikan penutup akuarium terpasang dengan baik."
            ),
            FishProduct(
                id = -2003,
                name = "Royal Gramma Basslet",
                price = "Rp 260.000",
                location = "Kota Denpasar",
                image = R.drawable.prod_royal_gramma,
                water = "Air Laut",
                description = "Royal Gramma Basslet dikenal dengan perpaduan warna ungu dan kuning yang mencolok. Ikan ini menjadi salah satu pilihan menarik untuk akuarium laut. Sediakan area bebatuan dan celah untuk bersembunyi serta jaga kestabilan parameter air."
            ),
            FishProduct(
                id = -2004,
                name = "Ikan Kiper / Green Scat",
                price = "Rp 65.000",
                location = "Kota Bandung",
                image = R.drawable.prod_ikan_kiper,
                water = "Air Payau",
                description = "Green Scat atau ikan kiper memiliki bentuk tubuh pipih dengan corak bintik yang khas. Ikan ini umumnya dipelihara pada lingkungan air payau. Pastikan kadar salinitas disesuaikan dengan kebutuhan ikan dan dijaga secara bertahap."
            ),
            FishProduct(
                id = -2005,
                name = "Botia Macan",
                price = "Rp 85.000",
                location = "Jakarta Barat",
                image = R.drawable.prod_botia_macan,
                water = "Air Tawar",
                description = "Botia Macan merupakan ikan hias air tawar dengan pola garis menyerupai loreng. Ikan ini menyukai area dasar akuarium yang memiliki tempat berlindung. Gunakan substrat yang tidak tajam dan jaga kualitas air secara rutin."
            ),
            FishProduct(
                id = -2006,
                name = "Mandarinfish",
                price = "Rp 275.000",
                location = "Kota Denpasar",
                image = R.drawable.prod_mandarinfish,
                water = "Air Laut",
                description = "Mandarinfish terkenal dengan kombinasi warna dan pola tubuhnya yang sangat indah. Ikan laut ini membutuhkan akuarium matang dengan sumber makanan alami yang memadai. Pastikan kebutuhan pakannya terpenuhi sebelum memeliharanya."
            ),
            FishProduct(
                id = -2007,
                name = "Cupang Fancy Red",
                price = "Rp 150.000",
                location = "Kota Bandung",
                image = R.drawable.prod_cupang_fancy,
                water = "Air Tawar",
                sex = "Jantan",
                description = "Cupang Fancy Red memiliki warna merah yang menarik dengan bentuk sirip yang indah. Ikan ini cocok dipelihara dalam wadah atau akuarium khusus dengan kualitas air yang terjaga. Hindari mencampurkan cupang jantan dengan ikan cupang jantan lainnya."
            ),
            FishProduct(
                id = -2008,
                name = "Arwana Super Red",
                price = "Rp 2.500.000",
                location = "Jakarta Selatan",
                image = R.drawable.prod_arwana_red,
                water = "Air Tawar",
                description = "Arwana Super Red merupakan ikan hias air tawar yang dikenal dengan warna merahnya yang menarik dan bentuk tubuh yang elegan. Ikan ini membutuhkan akuarium berukuran besar, sistem filtrasi memadai, dan perawatan kualitas air secara konsisten."
            )
        )
    }

    // =========================================================
    // ON CREATE
    // =========================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = getSharedPreferences(
            "dunia_ikan_theme",
            MODE_PRIVATE
        )

        isLightTheme = prefs.getBoolean("light", true)

        GlobalNavbar.setup(this, "home")

        setupCategories()
        setupProducts()
        setupStores()
        setupFaq()
        setupActions()
        setupHeroVideo()

        applyTheme()
    }

    // =========================================================
    // KATEGORI
    // =========================================================


    private fun setupCategories() {
        val recycler = findViewById<RecyclerView>(R.id.rvCategories)
        val btnShowAll = findViewById<TextView>(R.id.btnShowAllCategories)

        recycler.layoutManager = GridLayoutManager(this, 2)
        recycler.isNestedScrollingEnabled = false
        recycler.setHasFixedSize(false)
        recycler.overScrollMode = View.OVER_SCROLL_NEVER

        categoryAdapter = CategoryAdapter(categories) { category ->
            // Kirim nama kategori sebagai String ke halaman Katalog.
            openCatalog(category.name)
        }

        recycler.adapter = categoryAdapter

        // Tampilkan seluruh 18 kategori sejak halaman dibuka.
        showAllCategories = true
        categoryAdapter.updateItems(categories)

        fun updateCategoryHeight(itemCount: Int) {
            val rowCount = (itemCount + 1) / 2

            // Tinggi kartu 174dp + margin atas dan bawah 12dp.
            val rowHeight = dp(186)

            recycler.layoutParams = recycler.layoutParams.apply {
                height = rowCount * rowHeight
            }

            recycler.requestLayout()
        }

        updateCategoryHeight(categories.size)

        btnShowAll.text = "Tampilkan Lebih Sedikit"

        btnShowAll.setOnClickListener {
            showAllCategories = !showAllCategories

            val visibleCategories = if (showAllCategories) {
                categories
            } else {
                categories.take(6)
            }

            categoryAdapter.updateItems(visibleCategories)
            updateCategoryHeight(visibleCategories.size)

            btnShowAll.text = if (showAllCategories) {
                "Tampilkan Lebih Sedikit"
            } else {
                "Tampilkan Lebih Banyak"
            }
        }
    }

    // =========================================================
    // PRODUK DAN FILTER
    // =========================================================

    private fun setupProducts() {
        val filters = findViewById<LinearLayout>(
            R.id.productFilters
        )

        val labels = listOf(
            "Semua",
            "Air Tawar",
            "Air Laut",
            "Air Payau",
            "Jantan",
            "Betina"
        )

        filters.removeAllViews()

        labels.forEach { label ->

            val chip = TextView(this).apply {
                text = label
                textSize = 11f
                gravity = Gravity.CENTER

                setPadding(
                    dp(14),
                    0,
                    dp(14),
                    0
                )

                minHeight = dp(34)

                typeface = Typeface.create(
                    "sans-serif-medium",
                    Typeface.NORMAL
                )

                setOnClickListener {
                    selectedProductFilter = label
                    renderProducts()
                }
            }

            val lp = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                dp(34)
            )

            lp.marginEnd = dp(7)
            filters.addView(chip, lp)
        }

        renderProducts()
    }

    private fun renderProducts() {
        val grid = findViewById<GridLayout>(
            R.id.productGrid
        )

        grid.removeAllViews()

        val filtered = products.filter { product ->
            when (selectedProductFilter) {
                "Semua" -> true

                "Jantan", "Betina" ->
                    product.sex == selectedProductFilter

                else ->
                    product.water == selectedProductFilter
            }
        }

        val filters = findViewById<LinearLayout>(
            R.id.productFilters
        )

        for (i in 0 until filters.childCount) {
            val chip = filters.getChildAt(i) as TextView

            val active =
                chip.text.toString() == selectedProductFilter

            chip.setTextColor(
                if (active) Color.WHITE else textPrimary()
            )

            chip.background = pill(
                if (active) accentColor() else surfaceColor(),
                dp(10).toFloat(),
                if (active) accentColor() else borderColor()
            )
        }

        filtered.forEachIndexed { index, product ->

            val card = createProductCard(product)

            val params = GridLayout.LayoutParams().apply {
                width = 0
                height = dp(236)

                columnSpec = GridLayout.spec(
                    index % 2,
                    1f
                )

                rowSpec = GridLayout.spec(index / 2)

                setMargins(
                    dp(4),
                    dp(5),
                    dp(4),
                    dp(9)
                )
            }

            grid.addView(card, params)
        }

        findViewById<TextView>(
            R.id.tvProductsEmpty
        ).visibility =
            if (filtered.isEmpty()) {
                View.VISIBLE
            } else {
                View.GONE
            }
    }

    private fun requireLogin(): Boolean {
        if (UserSession.isLoggedIn(this)) {
            return true
        }

        Toast.makeText(
            this,
            "Silakan login terlebih dahulu untuk menggunakan fitur ini.",
            Toast.LENGTH_LONG
        ).show()

        startActivity(
            Intent(this, LoginActivity::class.java)
        )

        return false
    }

    // =========================================================
    // FAVORIT DAN KERANJANG
    // =========================================================

    private fun productImagePath(
        product: FishProduct
    ): String {
        val resourceName =
            resources.getResourceEntryName(product.image)

        return "local:$resourceName"
    }

    private fun productPriceValue(
        product: FishProduct
    ): Long {
        return product.price
            .filter { it.isDigit() }
            .toLongOrNull() ?: 0L
    }

    private fun createFavoriteItem(
        product: FishProduct
    ): FavoritesStore.Item {
        return FavoritesStore.Item(
            id = product.id,
            name = product.name,
            price = productPriceValue(product),
            imageUrl = productImagePath(product),
            category = product.water,
            city = product.location
        )
    }

    private fun createCartItem(
        product: FishProduct
    ): CartStore.Item {
        return CartStore.Item(
            id = product.id,
            name = product.name,
            price = productPriceValue(product),
            imageUrl = productImagePath(product),
            category = product.water,
            city = product.location,
            quantity = 1
        )
    }

    private fun updateFavoriteButton(
        button: TextView,
        product: FishProduct
    ) {
        val isFavorite = FavoritesStore.contains(
            this,
            product.id
        )

        button.text =
            if (isFavorite) "♥" else "♡"

        button.setTextColor(
            if (isFavorite) {
                Color.rgb(255, 85, 115)
            } else {
                Color.WHITE
            }
        )
    }

    private fun toggleFavorite(
        button: TextView,
        product: FishProduct
    ) {
        // Wajib login sebelum menambah atau menghapus favorit.
        if (!requireLogin()) return

        val added = FavoritesStore.toggle(
            this,
            createFavoriteItem(product)
        )

        updateFavoriteButton(button, product)

        Toast.makeText(
            this,
            if (added) {
                "${product.name} ditambahkan ke favorit"
            } else {
                "${product.name} dihapus dari favorit"
            },
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun addProductToCart(
        product: FishProduct
    ) {
        // Wajib login sebelum menambah keranjang.
        if (!requireLogin()) return

        CartStore.add(
            this,
            createCartItem(product)
        )

        Toast.makeText(
            this,
            "${product.name} ditambahkan ke keranjang",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun openProductDetail(product: FishProduct) {
        val intent = Intent(
            this,
            DetailProdukActivity::class.java
        ).apply {
            putExtra(
                DetailProdukActivity.EXTRA_ID,
                product.id
            )

            putExtra(
                DetailProdukActivity.EXTRA_NAME,
                product.name
            )

            putExtra(
                DetailProdukActivity.EXTRA_PRICE,
                productPriceValue(product)
            )

            putExtra(
                DetailProdukActivity.EXTRA_STOCK,
                0
            )

            putExtra(
                DetailProdukActivity.EXTRA_IMAGE,
                productImagePath(product)
            )

            putExtra(
                DetailProdukActivity.EXTRA_CATEGORY,
                product.water
            )

            putExtra(
                DetailProdukActivity.EXTRA_CITY,
                product.location
            )

            putExtra(
                DetailProdukActivity.EXTRA_WATER,
                product.water
            )

            putExtra(
                DetailProdukActivity.EXTRA_SEX,
                product.sex
            )

            putExtra(
                DetailProdukActivity.EXTRA_DESCRIPTION,
                product.description
            )

            putExtra(
                DetailProdukActivity.EXTRA_IS_LOCAL,
                true
            )
        }

        startActivity(intent)
    }

    // =========================================================
    // KARTU PRODUK
    // =========================================================

    private fun createProductCard(
        product: FishProduct
    ): View {

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL

            background = rounded(
                surfaceColor(),
                dp(15).toFloat(),
                borderColor()
            )

            clipToOutline = true
            elevation = dp(2).toFloat()
        }

        val imageFrame = FrameLayout(this)

        val image = ImageView(this).apply {
            setImageResource(product.image)
            scaleType = ImageView.ScaleType.CENTER_CROP

            background = rounded(
                Color.WHITE,
                dp(12).toFloat()
            )
        }

        imageFrame.addView(
            image,
            FrameLayout.LayoutParams(-1, -1)
        )

        val heart = TextView(this).apply {
            textSize = 23f
            gravity = Gravity.CENTER

            background = rounded(
                Color.argb(150, 5, 12, 28),
                dp(18).toFloat()
            )

            updateFavoriteButton(this, product)

            setOnClickListener {
                toggleFavorite(this, product)
            }
        }

        val heartLp = FrameLayout.LayoutParams(
            dp(34),
            dp(34),
            Gravity.TOP or Gravity.END
        ).apply {
            topMargin = dp(8)
            marginEnd = dp(8)
        }

        imageFrame.addView(heart, heartLp)

        card.addView(
            imageFrame,
            LinearLayout.LayoutParams(-1, dp(135))
        )

        val name = TextView(this).apply {
            text = product.name
            textSize = 12f
            maxLines = 1
            ellipsize =
                android.text.TextUtils.TruncateAt.END

            typeface = Typeface.DEFAULT_BOLD
            setTextColor(textPrimary())

            setPadding(
                dp(10),
                dp(8),
                dp(8),
                0
            )
        }

        card.addView(name)

        val location = TextView(this).apply {
            text = "⌖ ${product.location}"
            textSize = 10f
            setTextColor(textSecondary())

            setPadding(
                dp(10),
                dp(3),
                dp(8),
                0
            )
        }

        card.addView(location)

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL

            setPadding(
                dp(10),
                dp(5),
                dp(8),
                dp(8)
            )
        }

        val price = TextView(this).apply {
            text = product.price
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD

            setTextColor(
                if (isLightTheme) {
                    Color.rgb(0, 90, 157)
                } else {
                    Color.rgb(96, 194, 230)
                }
            )
        }

        bottom.addView(
            price,
            LinearLayout.LayoutParams(0, dp(32), 1f)
        )

        val buy = TextView(this).apply {
            text = "🛒"
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)

            background = rounded(
                accentColor(),
                dp(10).toFloat()
            )

            setOnClickListener {
                addProductToCart(product)
            }
        }

        bottom.addView(
            buy,
            LinearLayout.LayoutParams(dp(40), dp(34))
        )

        card.addView(bottom)

        card.setOnClickListener {
            openProductDetail(product)
        }

        return card
    }

// =========================================================
// DESKRIPSI PRODUK
// =========================================================

    private fun showProductDescription(
        product: FishProduct
    ) {
        val message = buildString {
            append(product.description)

            append("\n\nJenis air: ")
            append(product.water)

            if (product.sex.isNotBlank()) {
                append("\nJenis kelamin: ")
                append(product.sex)
            }

            append("\nLokasi: ")
            append(product.location)

            append("\nHarga: ")
            append(product.price)
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle(product.name)
            .setMessage(message)
            .setPositiveButton("Tutup", null)
            .setNeutralButton("Tambah ke Keranjang") { _, _ ->
                addProductToCart(product)
            }
            .create()

        dialog.show()

        dialog.getButton(
            AlertDialog.BUTTON_POSITIVE
        )?.setTextColor(accentColor())

        dialog.getButton(
            AlertDialog.BUTTON_NEUTRAL
        )?.setTextColor(accentColor())
    }

    // =========================================================
    // TOKO REKOMENDASI
    // =========================================================

    private fun setupStores() {
        val grid = findViewById<GridLayout>(
            R.id.storesGrid
        )

        grid.removeAllViews()

        val stores = listOf(
            "Aquatic Heritage Farm",
            "Nusantara Aquascape",
            "Coral Reef Nusantara"
        )

        stores.forEachIndexed { index, name ->

            val initials = name
                .split(" ")
                .filter { it.isNotBlank() }
                .take(2)
                .joinToString("") {
                    it.first().uppercase()
                }

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL

                background = rounded(
                    surfaceColor(),
                    dp(14).toFloat(),
                    borderColor()
                )

                clipToOutline = true
            }

            val logo = TextView(this).apply {
                text = initials
                textSize = 34f
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                setTextColor(textPrimary())

                background = rounded(
                    if (isLightTheme) {
                        Color.rgb(245, 249, 255)
                    } else {
                        Color.rgb(22, 34, 60)
                    },
                    dp(12).toFloat()
                )
            }

            card.addView(
                logo,
                LinearLayout.LayoutParams(-1, dp(112))
            )

            val title = TextView(this).apply {
                text = name
                textSize = 11f
                maxLines = 1
                ellipsize =
                    android.text.TextUtils.TruncateAt.END

                typeface = Typeface.DEFAULT_BOLD
                setTextColor(textPrimary())

                setPadding(
                    dp(9),
                    dp(9),
                    dp(9),
                    dp(10)
                )
            }

            card.addView(title)

            val params = GridLayout.LayoutParams().apply {
                width = 0
                height = dp(158)

                columnSpec = GridLayout.spec(index % 2, 1f)
                rowSpec = GridLayout.spec(index / 2)

                setMargins(
                    dp(4),
                    dp(5),
                    dp(4),
                    dp(8)
                )
            }

            grid.addView(card, params)
        }
    }

    // =========================================================
    // FAQ
    // =========================================================

    private fun setupFaq() {
        val faqContainer = findViewById<LinearLayout>(
            R.id.faqItems
        )

        faqContainer.removeAllViews()

        val questions = listOf(
            "Apakah garansi ikan hidup 100% berlaku di seluruh Indonesia?" to
                    "Ya, setiap pengiriman ikan hias dari penangkar terverifikasi dilindungi garansi DOA (Dead on Arrival) dengan syarat melampirkan video unboxing tanpa jeda saat paket diterima.",

            "Bagaimana standar packing agar ikan tetap aman selama pengiriman?" to
                    "Penangkar memakai kantong oksigen ganda bertekanan, air kondisi stabil, serta boks styrofoam atau insulasi thermal sesuai jarak pengiriman.",

            "Bagaimana cara memilih ikan air tawar atau air laut di katalog?" to
                    "Pilih kategori Air Tawar atau Air Laut dari katalog. Anda juga dapat memakai filter tipe air untuk menemukan ikan yang sesuai.",

            "Kapan dana pembayaran diteruskan ke toko penangkar?" to
                    "Pembayaran ditahan sementara dan diteruskan setelah pesanan dikonfirmasi diterima dalam kondisi baik atau melewati batas waktu konfirmasi.",

            "Apakah penangkar atau toko aquascape bisa berjualan di sini?" to
                    "Bisa. Daftar akun lalu lengkapi profil toko melalui menu Buka Toko untuk mulai menawarkan ikan, tanaman, dan perlengkapan akuarium."
        )

        questions.forEachIndexed { index, pair ->

            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL

                background = rounded(
                    surfaceColor(),
                    dp(14).toFloat(),
                    borderColor()
                )

                setPadding(
                    dp(15),
                    dp(14),
                    dp(15),
                    dp(14)
                )
            }

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val question = TextView(this).apply {
                text = pair.first
                textSize = 12f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(textPrimary())
            }

            row.addView(
                question,
                LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    1f
                )
            )

            val toggle = TextView(this).apply {
                text = if (index == 0) "−" else "+"
                textSize = 20f
                gravity = Gravity.CENTER
                setTextColor(textSecondary())
            }

            row.addView(
                toggle,
                LinearLayout.LayoutParams(dp(26), dp(28))
            )

            val answer = TextView(this).apply {
                text = pair.second
                textSize = 11f
                setTextColor(textSecondary())

                setLineSpacing(dp(3).toFloat(), 1f)

                visibility =
                    if (index == 0) View.VISIBLE else View.GONE

                setPadding(
                    0,
                    dp(10),
                    dp(25),
                    0
                )
            }

            row.setOnClickListener {
                val open = answer.visibility != View.VISIBLE

                answer.visibility =
                    if (open) View.VISIBLE else View.GONE

                toggle.text = if (open) "−" else "+"
            }

            item.addView(row)
            item.addView(answer)

            val lp = LinearLayout.LayoutParams(
                -1,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )

            lp.bottomMargin = dp(9)

            faqContainer.addView(item, lp)
        }
    }

    // =========================================================
    // AKSI HALAMAN
    // =========================================================

    private fun setupActions() {

        findViewById<View>(R.id.btnExplore)
            .setOnClickListener {
                openCatalog()
            }

        findViewById<View>(R.id.btnBrowseCatalog)
            .setOnClickListener {
                openCatalog()
            }

        findViewById<View>(R.id.btnSeeProducts)
            .setOnClickListener {
                openCatalog()
            }

        findViewById<View>(R.id.btnCreateAccount)
            .setOnClickListener {
                openRegister()
            }

        findViewById<View>(R.id.btnFarm)
            .setOnClickListener {
                openRegister()
            }

        findViewById<View>(R.id.btnFaq)
            .setOnClickListener {
                scrollTo(R.id.sectionFaq)
            }
    }

    // =========================================================
    // VIDEO HERO
    // =========================================================

    private fun setupHeroVideo() {
        findViewById<TextureView>(
            R.id.videoHero
        ).surfaceTextureListener = this
    }

    override fun onSurfaceTextureAvailable(
        surface: SurfaceTexture,
        width: Int,
        height: Int
    ) {
        startHeroVideo(Surface(surface))
    }

    override fun onSurfaceTextureSizeChanged(
        surface: SurfaceTexture,
        width: Int,
        height: Int
    ) {
        updateVideoTransform(width, height)
    }

    override fun onSurfaceTextureDestroyed(
        surface: SurfaceTexture
    ): Boolean {
        releaseHeroVideo()
        return true
    }

    override fun onSurfaceTextureUpdated(
        surface: SurfaceTexture
    ) = Unit

    private fun startHeroVideo(surface: Surface) {
        releaseHeroVideo()
        heroSurface = surface

        try {
            val descriptor =
                resources.openRawResourceFd(R.raw.video_ikan)

            val player = MediaPlayer()

            player.setDataSource(
                descriptor.fileDescriptor,
                descriptor.startOffset,
                descriptor.length
            )

            descriptor.close()

            player.setSurface(surface)
            player.isLooping = true
            player.setVolume(0f, 0f)

            player.setOnVideoSizeChangedListener {
                    _,
                    videoWidth,
                    videoHeight ->

                val texture = findViewById<TextureView>(
                    R.id.videoHero
                )

                updateVideoTransform(
                    texture.width,
                    texture.height,
                    videoWidth,
                    videoHeight
                )
            }

            player.setOnPreparedListener {
                heroPrepared = true

                if (activityResumed) {
                    it.start()
                }

                findViewById<View>(
                    R.id.heroPoster
                ).animate()
                    .alpha(0f)
                    .setDuration(450)
                    .start()
            }

            player.setOnErrorListener { _, _, _ ->
                true
            }

            heroPlayer = player
            player.prepareAsync()

        } catch (_: Exception) {
            findViewById<View>(
                R.id.videoHero
            ).visibility = View.GONE
        }
    }

    private fun updateVideoTransform(
        viewWidth: Int,
        viewHeight: Int,
        videoWidth: Int = 0,
        videoHeight: Int = 0
    ) {
        heroPlayer ?: return

        if (videoWidth <= 0 || videoHeight <= 0) return
        if (viewWidth == 0 || viewHeight == 0) return

        val vw = videoWidth.toFloat()
        val vh = videoHeight.toFloat()

        val scale = maxOf(
            viewWidth / vw,
            viewHeight / vh
        )

        val scaledWidth = vw * scale
        val scaledHeight = vh * scale

        val matrix = Matrix().apply {
            setScale(
                scaledWidth / viewWidth,
                scaledHeight / viewHeight,
                viewWidth / 2f,
                viewHeight / 2f
            )
        }

        findViewById<TextureView>(
            R.id.videoHero
        ).setTransform(matrix)
    }

    private fun releaseHeroVideo() {
        try {
            heroPlayer?.setOnPreparedListener(null)
            heroPlayer?.release()
        } catch (_: Exception) {
        }

        heroPlayer = null
        heroPrepared = false

        try {
            heroSurface?.release()
        } catch (_: Exception) {
        }

        heroSurface = null
    }

    override fun onResume() {
        super.onResume()

        activityResumed = true

        val savedTheme = getSharedPreferences(
            "dunia_ikan_theme",
            MODE_PRIVATE
        ).getBoolean("light", true)

        if (savedTheme != isLightTheme) {
            isLightTheme = savedTheme

            applyTheme()
            setupStores()
            setupFaq()

            if (::categoryAdapter.isInitialized) {
                categoryAdapter.notifyDataSetChanged()
            }

            GlobalNavbar.setup(this, "home")
        }

        // Sinkronkan ulang status favorit setelah kembali
        // dari halaman Favorit atau Katalog.
        renderProducts()

        if (heroPrepared) {
            try {
                heroPlayer?.start()
            } catch (_: Exception) {
            }
        }
    }

    override fun onPause() {
        activityResumed = false

        try {
            if (heroPlayer?.isPlaying == true) {
                heroPlayer?.pause()
            }
        } catch (_: Exception) {
        }

        super.onPause()
    }

    override fun onDestroy() {
        releaseHeroVideo()
        super.onDestroy()
    }

    // =========================================================
    // PINDAH HALAMAN
    // =========================================================

    private fun openCatalog(category: String? = null) {
        val intent = Intent(
            this,
            KatalogActivity::class.java
        )

        if (!category.isNullOrBlank()) {
            // KatalogActivity membaca EXTRA_QUERY.
            // Jangan gunakan "category_query".
            intent.putExtra(
                KatalogActivity.EXTRA_QUERY,
                category
            )
        }

        startActivity(intent)
    }

    private fun openWaterCatalog(type: String) {
        val intent = Intent(
            this,
            KatalogActivity::class.java
        )

        intent.putExtra(
            KatalogActivity.EXTRA_WATER_TYPE,
            type
        )

        startActivity(intent)
    }

    private fun openRegister() {
        startActivity(
            Intent(this, RegisterActivity::class.java)
        )
    }

    private fun scrollTo(viewId: Int) {
        val target = findViewById<View>(viewId)
        val scroll = findViewById<ScrollView>(
            R.id.homeScroll
        )

        scroll.post {
            val location = IntArray(2)
            target.getLocationOnScreen(location)

            val scrollLocation = IntArray(2)
            scroll.getLocationOnScreen(scrollLocation)

            val y = scroll.scrollY +
                    location[1] -
                    scrollLocation[1]

            scroll.smoothScrollTo(0, y)
        }
    }

    // =========================================================
    // TEMA TERANG / GELAP
    // =========================================================

    private fun toggleTheme() {
        isLightTheme = !isLightTheme

        prefs.edit()
            .putBoolean("light", isLightTheme)
            .apply()

        applyTheme()

        renderProducts()
        setupStores()
        setupFaq()

        if (::categoryAdapter.isInitialized) {
            categoryAdapter.notifyDataSetChanged()
        }

        GlobalNavbar.setup(this, "home")
    }

    private fun applyTheme() {
        val bg = pageColor()

        findViewById<View>(
            R.id.homeRoot
        ).setBackgroundColor(bg)

        findViewById<HomeWaveView>(
            R.id.homeHeroWave
        ).setTheme(isLightTheme)

        listOf(
            R.id.sectionCategories,
            R.id.sectionProducts,
            R.id.sectionStores
        ).forEach { id ->
            findViewById<View>(id).setBackgroundColor(bg)
        }

        findViewById<View>(
            R.id.sectionFaq
        ).background = rounded(
            if (isLightTheme) {
                Color.rgb(240, 247, 252)
            } else {
                Color.rgb(12, 28, 51)
            },
            dp(24).toFloat(),
            borderColor()
        )

        findViewById<View>(
            R.id.farmBanner
        ).background = rounded(
            if (isLightTheme) {
                Color.rgb(232, 244, 251)
            } else {
                Color.rgb(17, 48, 77)
            },
            dp(18).toFloat(),
            borderColor()
        )

        listOf(
            R.id.tvCategoryTitle,
            R.id.tvProductsTitle,
            R.id.tvStoresTitle,
            R.id.tvFaqTitle,
            R.id.tvFarmTitle
        ).forEach { id ->
            findViewById<TextView>(id)
                .setTextColor(textPrimary())
        }

        listOf(
            R.id.tvProductsHint,
            R.id.tvFaqDescription,
            R.id.tvFarmDescription,
            R.id.tvProductsEmpty
        ).forEach { id ->
            findViewById<TextView>(id)
                .setTextColor(textSecondary())
        }

        findViewById<TextView>(
            R.id.btnShowAllCategories
        ).setTextColor(textPrimary())

        findViewById<TextView>(
            R.id.btnBrowseCatalog
        ).setTextColor(
            if (isLightTheme) {
                Color.rgb(71, 85, 105)
            } else {
                Color.rgb(203, 213, 225)
            }
        )

        findViewById<TextView>(
            R.id.btnSeeProducts
        ).setTextColor(
            if (isLightTheme) {
                Color.rgb(0, 90, 157)
            } else {
                Color.rgb(96, 194, 230)
            }
        )

        window.statusBarColor =
            if (isLightTheme) {
                Color.WHITE
            } else {
                Color.rgb(7, 14, 27)
            }

        window.decorView.systemUiVisibility =
            if (isLightTheme) {
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            } else {
                0
            }
    }

    // =========================================================
    // SIDEBAR
    // =========================================================

    private fun openSidebar() {
        val dialog = Dialog(this)

        val bg =
            if (isLightTheme) {
                Color.WHITE
            } else {
                Color.rgb(14, 20, 36)
            }

        val primary = textPrimary()
        val secondary = textSecondary()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL

            setPadding(
                dp(20),
                dp(22),
                dp(16),
                dp(18)
            )

            setBackgroundColor(bg)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val logo = ImageView(this).apply {
            setImageResource(
                if (isLightTheme) {
                    R.drawable.brand_logo_dark
                } else {
                    R.drawable.brand_logo_white
                }
            )

            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        header.addView(
            logo,
            LinearLayout.LayoutParams(dp(145), dp(48))
        )

        val close = TextView(this).apply {
            text = "×"
            textSize = 30f
            gravity = Gravity.CENTER
            setTextColor(secondary)
        }

        header.addView(
            close,
            LinearLayout.LayoutParams(0, dp(45), 1f)
        )

        root.addView(header)

        addDivider(root)

        addMenuItem(root, "⌂", "Beranda", primary) {
            dialog.dismiss()

            findViewById<ScrollView>(
                R.id.homeScroll
            ).smoothScrollTo(0, 0)
        }

        addMenuItem(root, "▦", "Katalog", primary) {
            dialog.dismiss()
            openCatalog()
        }

        addMenuItem(root, "🐟", "Air Tawar", primary) {
            dialog.dismiss()
            openWaterCatalog("freshwater")
        }

        addMenuItem(root, "🐠", "Air Laut", primary) {
            dialog.dismiss()
            openWaterCatalog("saltwater")
        }

        addMenuItem(root, "♧", "Panduan", primary) {
            dialog.dismiss()

            startActivity(
                Intent(this, PanduanActivity::class.java)
            )
        }

        addMenuItem(root, "◎", "Komunitas", primary) {
            dialog.dismiss()

            startActivity(
                Intent(this, CommunityActivity::class.java)
            )
        }

        addDivider(root)

        addMenuItem(root, "♡", "Produk Favorit", primary) {
            dialog.dismiss()

            startActivity(
                Intent(this, FavoriteActivity::class.java)
            )
        }

        addMenuItem(root, "✉", "Tanya Kiko", primary) {
            dialog.dismiss()

            startActivity(
                Intent(this, KikoActivity::class.java)
            )
        }

        addMenuItem(root, "＋", "Buka Toko", primary) {
            dialog.dismiss()
            openRegister()
        }

        addMenuItem(root, "⚙", "Pengaturan", primary) {
            dialog.dismiss()

            startActivity(
                Intent(this, LoginActivity::class.java)
            )
        }

        addDivider(root)

        val language = TextView(this).apply {
            text = "◎    Bahasa Indonesia"
            textSize = 13f
            setTextColor(secondary)

            setPadding(
                0,
                dp(14),
                0,
                dp(14)
            )
        }

        language.setOnClickListener {
            language.text =
                if (language.text.contains("Indonesia")) {
                    "◎    English"
                } else {
                    "◎    Bahasa Indonesia"
                }
        }

        root.addView(language)

        val theme = TextView(this).apply {
            text =
                if (isLightTheme) {
                    "☾    Mode Gelap"
                } else {
                    "☀    Mode Terang"
                }

            textSize = 14f
            setTextColor(primary)

            setPadding(
                0,
                dp(14),
                0,
                dp(14)
            )

            setOnClickListener {
                dialog.dismiss()
                toggleTheme()
            }
        }

        root.addView(theme)

        addDivider(root)

        addMenuItem(root, "♙", "Masuk", primary) {
            dialog.dismiss()

            startActivity(
                Intent(this, LoginActivity::class.java)
            )
        }

        addMenuItem(root, "＋", "Daftar", primary) {
            dialog.dismiss()
            openRegister()
        }

        close.setOnClickListener {
            dialog.dismiss()
        }

        dialog.setContentView(root)
        dialog.setCancelable(true)

        dialog.window?.setBackgroundDrawableResource(
            android.R.color.transparent
        )

        dialog.show()

        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.82f).toInt(),
            WindowManager.LayoutParams.MATCH_PARENT
        )

        dialog.window?.setGravity(
            Gravity.START or Gravity.TOP
        )
    }

    private fun addMenuItem(
        parent: LinearLayout,
        icon: String,
        title: String,
        color: Int,
        action: () -> Unit
    ) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val iconView = TextView(this).apply {
            text = icon
            textSize = 19f
            gravity = Gravity.CENTER
            setTextColor(color)
        }

        row.addView(
            iconView,
            LinearLayout.LayoutParams(dp(34), dp(38))
        )

        val titleView = TextView(this).apply {
            text = title
            textSize = 14f
            setTextColor(color)
        }

        row.addView(
            titleView,
            LinearLayout.LayoutParams(0, dp(38), 1f)
        )

        parent.addView(
            row,
            LinearLayout.LayoutParams(-1, dp(38))
        )

        row.setOnClickListener {
            action()
        }
    }

    private fun addDivider(parent: LinearLayout) {
        val line = View(this).apply {
            setBackgroundColor(borderColor())
        }

        val lp = LinearLayout.LayoutParams(
            -1,
            dp(1)
        ).apply {
            topMargin = dp(9)
            bottomMargin = dp(9)
        }

        parent.addView(line, lp)
    }

    // =========================================================
    // ADAPTER KATEGORI
    // =========================================================

    private inner class CategoryAdapter(
        private var items: List<FishCategory>,
        private val onClick: (FishCategory) -> Unit
    ) : RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>() {

        inner class CategoryViewHolder(
            val container: LinearLayout,
            val image: ImageView,
            val title: TextView
        ) : RecyclerView.ViewHolder(container)

        override fun onCreateViewHolder(
            parent: ViewGroup,
            viewType: Int
        ): CategoryViewHolder {

            val container = LinearLayout(
                this@MainActivity
            ).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER

                setPadding(
                    dp(8),
                    dp(8),
                    dp(8),
                    dp(8)
                )

                background = rounded(
                    surfaceColor(),
                    dp(15).toFloat(),
                    borderColor()
                )

                elevation = dp(1).toFloat()
            }

            val image = ImageView(
                this@MainActivity
            ).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER

                background = rounded(
                    Color.WHITE,
                    dp(11).toFloat()
                )

                setPadding(
                    dp(3),
                    dp(3),
                    dp(3),
                    dp(3)
                )
            }

            container.addView(
                image,
                LinearLayout.LayoutParams(-1, dp(130))
            )

            val title = TextView(
                this@MainActivity
            ).apply {
                textSize = 12f
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER

                setPadding(
                    0,
                    dp(7),
                    0,
                    0
                )

                setTextColor(textPrimary())
            }

            container.addView(
                title,
                LinearLayout.LayoutParams(-1, dp(26))
            )

            return CategoryViewHolder(
                container,
                image,
                title
            )
        }

        override fun onBindViewHolder(
            holder: CategoryViewHolder,
            position: Int
        ) {
            val item = items[position]

            holder.image.setImageResource(item.image)
            holder.title.text = item.name
            holder.title.setTextColor(textPrimary())

            holder.container.background = rounded(
                surfaceColor(),
                dp(15).toFloat(),
                borderColor()
            )

            holder.container.setOnClickListener {
                onClick(item)
            }

            val params: ViewGroup.LayoutParams =
                holder.container.layoutParams
                    ?: RecyclerView.LayoutParams(
                        -1,
                        dp(174)
                    )

            params.width = ViewGroup.LayoutParams.MATCH_PARENT
            params.height = dp(174)

            if (params is ViewGroup.MarginLayoutParams) {
                params.setMargins(
                    dp(5),
                    dp(5),
                    dp(5),
                    dp(7)
                )
            }

            holder.container.layoutParams = params
        }

        override fun getItemCount(): Int = items.size

        fun updateItems(newItems: List<FishCategory>) {
            items = newItems
            notifyDataSetChanged()
        }
    }

    // =========================================================
    // WARNA DAN HELPER
    // =========================================================

    private fun pageColor(): Int =
        if (isLightTheme) {
            Color.rgb(248, 252, 254)
        } else {
            Color.rgb(7, 14, 27)
        }

    private fun surfaceColor(): Int =
        if (isLightTheme) {
            Color.WHITE
        } else {
            Color.rgb(15, 26, 47)
        }

    private fun textPrimary(): Int =
        if (isLightTheme) {
            Color.rgb(20, 51, 93)
        } else {
            Color.WHITE
        }

    private fun textSecondary(): Int =
        if (isLightTheme) {
            Color.rgb(100, 116, 139)
        } else {
            Color.rgb(160, 174, 195)
        }

    private fun accentColor(): Int =
        Color.rgb(0, 90, 157)

    private fun borderColor(): Int =
        if (isLightTheme) {
            Color.rgb(226, 232, 240)
        } else {
            Color.rgb(35, 49, 73)
        }

    private fun rounded(
        color: Int,
        radius: Float,
        stroke: Int? = null
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius

            if (stroke != null) {
                setStroke(dp(1), stroke)
            }
        }
    }

    private fun pill(
        color: Int,
        radius: Float,
        stroke: Int? = null
    ): GradientDrawable {
        return rounded(color, radius, stroke)
    }

    private fun dp(value: Int): Int {
        return (
                value * resources.displayMetrics.density
                ).toInt()
    }
}
