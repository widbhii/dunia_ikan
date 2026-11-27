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
import androidx.activity.ComponentActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : ComponentActivity(), TextureView.SurfaceTextureListener {

    private lateinit var prefs: SharedPreferences

    private var isLightTheme = false
    private var showAllCategories = false
    private var selectedProductFilter = "Semua"

    private lateinit var categoryAdapter: CategoryAdapter

    private var heroPlayer: MediaPlayer? = null
    private var heroSurface: Surface? = null
    private var heroPrepared = false
    private var activityResumed = false

    private data class BottomNavItem(
        val iconId: Int,
        val labelId: Int,
        val indicatorId: Int
    )

    private data class FishCategory(
        val name: String,
        val image: Int
    )

    private data class FishProduct(
        val name: String,
        val price: String,
        val location: String,
        val image: Int,
        val water: String,
        val sex: String = ""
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
            FishCategory("Filter Aquarium", R.drawable.cat_filter_aquarium),
            FishCategory("Tank Aquarium", R.drawable.cat_tank_aquarium),
            FishCategory("Pakan & Pelet", R.drawable.cat_pakan_ikan),
            FishCategory("Perawatan Air", R.drawable.cat_perawatan_air),
            FishCategory("Anubias", R.drawable.cat_anubias),
            FishCategory("Bucephalandra", R.drawable.cat_bucephalandra),
            FishCategory("Tanaman Hias", R.drawable.cat_tanaman_hias)
        )
    }

    private val products by lazy {
        listOf(
            FishProduct("Zebra Danio Klasik", "Rp 24.000", "Jakarta Barat", R.drawable.prod_zebra_danio, "Air Tawar", "Jantan"),
            FishProduct("Red Firefish Goby", "Rp 125.000", "Kota Denpasar", R.drawable.prod_firefish_goby, "Air Laut"),
            FishProduct("Royal Gramma Basslet", "Rp 260.000", "Kota Denpasar", R.drawable.prod_royal_gramma, "Air Laut"),
            FishProduct("Ikan Kiper / Green Scat", "Rp 65.000", "Kota Bandung", R.drawable.prod_ikan_kiper, "Air Payau"),
            FishProduct("Botia Macan", "Rp 85.000", "Jakarta Barat", R.drawable.prod_botia_macan, "Air Tawar"),
            FishProduct("Mandarinfish", "Rp 275.000", "Kota Denpasar", R.drawable.prod_mandarinfish, "Air Laut"),
            FishProduct("Cupang Fancy Red", "Rp 150.000", "Kota Bandung", R.drawable.prod_cupang_fancy, "Air Tawar", "Jantan"),
            FishProduct("Arwana Super Red", "Rp 2.500.000", "Jakarta Selatan", R.drawable.prod_arwana_red, "Air Tawar")
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = getSharedPreferences("dunia_ikan_theme", MODE_PRIVATE)
        isLightTheme = prefs.getBoolean("light", false)

        setupCategories()
        setupProducts()
        setupStores()
        setupFaq()
        setupActions()
        styleBottomNav()
        setupHeroVideo()
        applyTheme()
    }

    // KATEGORI

    private fun setupCategories() {
        val recycler = findViewById<RecyclerView>(R.id.rvCategories)

        recycler.layoutManager = GridLayoutManager(this, 2)
        recycler.isNestedScrollingEnabled = false

        categoryAdapter = CategoryAdapter(categories.take(12)) {
            openCatalog(it)
        }

        recycler.adapter = categoryAdapter

        findViewById<TextView>(R.id.btnShowAllCategories)
            .setOnClickListener { view ->
                showAllCategories = !showAllCategories

                categoryAdapter.updateItems(
                    if (showAllCategories) categories else categories.take(12)
                )

                (view as TextView).text =
                    if (showAllCategories) "Tampilkan Lebih Sedikit"
                    else "Lihat Semua 18 Kategori"
            }
    }

    // PRODUK DAN FILTER

    private fun setupProducts() {
        val filters = findViewById<LinearLayout>(R.id.productFilters)

        val labels = listOf(
            "Semua", "Air Tawar", "Air Laut",
            "Air Payau", "Jantan", "Betina"
        )

        filters.removeAllViews()

        labels.forEach { label ->
            val chip = TextView(this).apply {
                text = label
                textSize = 11f
                gravity = Gravity.CENTER
                setPadding(dp(14), 0, dp(14), 0)
                minHeight = dp(34)
                typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)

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
        val grid = findViewById<GridLayout>(R.id.productGrid)
        grid.removeAllViews()

        val filtered = products.filter { product ->
            when (selectedProductFilter) {
                "Semua" -> true
                "Jantan", "Betina" -> product.sex == selectedProductFilter
                else -> product.water == selectedProductFilter
            }
        }.take(8)

        val filters = findViewById<LinearLayout>(R.id.productFilters)

        for (i in 0 until filters.childCount) {
            val chip = filters.getChildAt(i) as TextView
            val active = chip.text.toString() == selectedProductFilter

            chip.setTextColor(if (active) Color.WHITE else textPrimary())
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
                columnSpec = GridLayout.spec(index % 2, 1f)
                rowSpec = GridLayout.spec(index / 2)
                setMargins(dp(4), dp(5), dp(4), dp(9))
            }

            grid.addView(card, params)
        }

        findViewById<TextView>(R.id.tvProductsEmpty).visibility =
            if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun createProductCard(product: FishProduct): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(surfaceColor(), dp(15).toFloat(), borderColor())
            clipToOutline = true
            elevation = dp(2).toFloat()
        }

        val imageFrame = FrameLayout(this)

        val image = ImageView(this).apply {
            setImageResource(product.image)
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = rounded(Color.WHITE, dp(12).toFloat())
        }

        imageFrame.addView(image, FrameLayout.LayoutParams(-1, -1))

        val heart = TextView(this).apply {
            text = "♡"
            textSize = 23f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = rounded(Color.argb(120, 5, 12, 28), dp(18).toFloat())

            setOnClickListener {
                text = if (text == "♡") "♥" else "♡"
            }
        }

        val heartLp = FrameLayout.LayoutParams(
            dp(32), dp(32), Gravity.TOP or Gravity.END
        ).apply {
            topMargin = dp(8)
            marginEnd = dp(8)
        }

        imageFrame.addView(heart, heartLp)
        card.addView(imageFrame, LinearLayout.LayoutParams(-1, dp(135)))

        val name = TextView(this).apply {
            text = product.name
            textSize = 12f
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(textPrimary())
            setPadding(dp(10), dp(8), dp(8), 0)
        }
        card.addView(name)

        val location = TextView(this).apply {
            text = "⌖ ${product.location}"
            textSize = 10f
            setTextColor(textSecondary())
            setPadding(dp(10), dp(3), dp(8), 0)
        }
        card.addView(location)

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(10), dp(5), dp(8), dp(8))
        }

        val price = TextView(this).apply {
            text = product.price
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(
                if (isLightTheme) Color.rgb(0, 90, 157)
                else Color.rgb(96, 194, 230)
            )
        }

        bottom.addView(price, LinearLayout.LayoutParams(0, dp(32), 1f))

        val buy = TextView(this).apply {
            text = "🛒"
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = rounded(accentColor(), dp(10).toFloat())
            setOnClickListener { openCatalog(product.name) }
        }

        bottom.addView(buy, LinearLayout.LayoutParams(dp(40), dp(34)))
        card.addView(bottom)

        card.setOnClickListener { openCatalog(product.name) }
        return card
    }

    // TOKO

    private fun setupStores() {
        val grid = findViewById<GridLayout>(R.id.storesGrid)
        grid.removeAllViews()

        val stores = listOf(
            "Aquatic Heritage Farm",
            "Nusantara Aquascape",
            "Coral Reef Nusantara"
        )
        val initials = listOf("A", "N", "C")

        stores.forEachIndexed { i, name ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = rounded(surfaceColor(), dp(14).toFloat(), borderColor())
                clipToOutline = true
            }

            val logo = TextView(this).apply {
                text = initials[i]
                textSize = 34f
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                setTextColor(textPrimary())
                background = rounded(
                    if (isLightTheme) Color.rgb(245, 249, 255)
                    else Color.rgb(22, 34, 60),
                    dp(12).toFloat()
                )
            }

            card.addView(logo, LinearLayout.LayoutParams(-1, dp(112)))

            val title = TextView(this).apply {
                text = name
                textSize = 11f
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(textPrimary())
                setPadding(dp(9), dp(9), dp(9), dp(10))
            }

            card.addView(title)

            val params = GridLayout.LayoutParams().apply {
                width = 0
                height = dp(158)
                columnSpec = GridLayout.spec(i % 2, 1f)
                rowSpec = GridLayout.spec(i / 2)
                setMargins(dp(4), dp(5), dp(4), dp(8))
            }

            grid.addView(card, params)
        }
    }

    // FAQ

    private fun setupFaq() {
        val faqContainer = findViewById<LinearLayout>(R.id.faqItems)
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
                background = rounded(surfaceColor(), dp(14).toFloat(), borderColor())
                setPadding(dp(15), dp(14), dp(15), dp(14))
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
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            )

            val toggle = TextView(this).apply {
                text = if (index == 0) "−" else "+"
                textSize = 20f
                gravity = Gravity.CENTER
                setTextColor(textSecondary())
            }

            row.addView(toggle, LinearLayout.LayoutParams(dp(26), dp(28)))

            val answer = TextView(this).apply {
                text = pair.second
                textSize = 11f
                setTextColor(textSecondary())
                setLineSpacing(dp(3).toFloat(), 1f)
                visibility = if (index == 0) View.VISIBLE else View.GONE
                setPadding(0, dp(10), dp(25), 0)
            }

            row.setOnClickListener {
                val open = answer.visibility != View.VISIBLE
                answer.visibility = if (open) View.VISIBLE else View.GONE
                toggle.text = if (open) "−" else "+"
            }

            item.addView(row)
            item.addView(answer)

            val lp = LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT)
            lp.bottomMargin = dp(9)
            faqContainer.addView(item, lp)
        }
    }

    // NAVIGASI

    private fun setupActions() {
        findViewById<View>(R.id.btnMenu).setOnClickListener { openSidebar() }
        findViewById<View>(R.id.btnTheme).setOnClickListener { toggleTheme() }
        findViewById<View>(R.id.btnExplore).setOnClickListener { openCatalog() }
        findViewById<View>(R.id.btnBrowseCatalog).setOnClickListener { openCatalog() }
        findViewById<View>(R.id.btnSeeProducts).setOnClickListener { openCatalog() }
        findViewById<View>(R.id.btnSearch).setOnClickListener { openCatalog() }
        findViewById<View>(R.id.btnCart).setOnClickListener { openCatalog() }
        findViewById<View>(R.id.btnDaftarHeader).setOnClickListener { openRegister() }
        findViewById<View>(R.id.btnCreateAccount).setOnClickListener { openRegister() }
        findViewById<View>(R.id.btnFarm).setOnClickListener { openRegister() }

        findViewById<View>(R.id.btnFaq).setOnClickListener {
            scrollTo(R.id.sectionFaq)
        }

        findViewById<View>(R.id.navHome).setOnClickListener {
            findViewById<ScrollView>(R.id.homeScroll).smoothScrollTo(0, 0)
            styleBottomNav(0)
        }

        findViewById<View>(R.id.navCatalog).setOnClickListener {
            styleBottomNav(1)
            openCatalog()
        }

        findViewById<View>(R.id.navGuide).setOnClickListener {
            styleBottomNav(2)
            startActivity(Intent(this, PanduanActivity::class.java))
        }

        findViewById<View>(R.id.navProfile).setOnClickListener {
            styleBottomNav(3)
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }

    // STYLE NAVBAR BAWAH

    private fun styleBottomNav(selectedIndex: Int = 0) {
        val activeColor = Color.rgb(85, 201, 237)
        val inactiveColor = Color.rgb(170, 184, 204)

        val items = listOf(
            BottomNavItem(R.id.iconNavHome, R.id.labelNavHome, R.id.indicatorHome),
            BottomNavItem(R.id.iconNavCatalog, R.id.labelNavCatalog, R.id.indicatorCatalog),
            BottomNavItem(R.id.iconNavGuide, R.id.labelNavGuide, R.id.indicatorGuide),
            BottomNavItem(R.id.iconNavProfile, R.id.labelNavProfile, R.id.indicatorProfile)
        )

        items.forEachIndexed { index, item ->
            val selected = index == selectedIndex
            val color = if (selected) activeColor else inactiveColor

            val iconView = findViewById<ImageView>(item.iconId)
            iconView.setColorFilter(color)
            findViewById<TextView>(item.labelId).setTextColor(color)

            findViewById<View>(item.indicatorId).setBackgroundColor(
                if (selected) activeColor else Color.TRANSPARENT
            )
        }
    }

    // VIDEO HERO

    private fun setupHeroVideo() {
        findViewById<TextureView>(R.id.videoHero).surfaceTextureListener = this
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

    override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
        releaseHeroVideo()
        return true
    }

    override fun onSurfaceTextureUpdated(surface: SurfaceTexture) = Unit

    private fun startHeroVideo(surface: Surface) {
        releaseHeroVideo()
        heroSurface = surface

        try {
            val descriptor = resources.openRawResourceFd(R.raw.video_ikan)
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

            player.setOnVideoSizeChangedListener { _, videoWidth, videoHeight ->
                val texture = findViewById<TextureView>(R.id.videoHero)
                updateVideoTransform(
                    texture.width,
                    texture.height,
                    videoWidth,
                    videoHeight
                )
            }

            player.setOnPreparedListener {
                heroPrepared = true
                if (activityResumed) it.start()

                findViewById<View>(R.id.heroPoster)
                    .animate()
                    .alpha(0f)
                    .setDuration(450)
                    .start()
            }

            player.setOnErrorListener { _, _, _ -> true }

            heroPlayer = player
            player.prepareAsync()
        } catch (_: Exception) {
            findViewById<View>(R.id.videoHero).visibility = View.GONE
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

        val scale = maxOf(viewWidth / vw, viewHeight / vh)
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

        findViewById<TextureView>(R.id.videoHero).setTransform(matrix)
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
            if (heroPlayer?.isPlaying == true) heroPlayer?.pause()
        } catch (_: Exception) {
        }

        super.onPause()
    }

    override fun onDestroy() {
        releaseHeroVideo()
        super.onDestroy()
    }

    // PINDAH HALAMAN

    private fun openCatalog(category: String? = null) {
        val intent = Intent(this, KatalogActivity::class.java)

        if (!category.isNullOrBlank()) {
            intent.putExtra("category_query", category)
        }

        startActivity(intent)
    }

    private fun openRegister() {
        startActivity(Intent(this, RegisterActivity::class.java))
    }

    private fun scrollTo(viewId: Int) {
        val target = findViewById<View>(viewId)
        val scroll = findViewById<ScrollView>(R.id.homeScroll)

        scroll.post {
            scroll.smoothScrollTo(0, target.top)
        }
    }

    // TEMA TERANG / GELAP

    private fun toggleTheme() {
        isLightTheme = !isLightTheme

        prefs.edit()
            .putBoolean("light", isLightTheme)
            .apply()

        applyTheme()
        renderProducts()
        setupStores()
        setupFaq()
        categoryAdapter.notifyDataSetChanged()
        styleBottomNav()
    }

    // SIDEBAR

    private fun openSidebar() {
        val dialog = Dialog(this)

        val bg = if (isLightTheme) Color.WHITE else Color.rgb(14, 20, 36)
        val primary = textPrimary()
        val secondary = textSecondary()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(16), dp(18))
            setBackgroundColor(bg)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val logo = ImageView(this).apply {
            setImageResource(
                if (isLightTheme) R.drawable.brand_logo_dark
                else R.drawable.brand_logo_white
            )
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        header.addView(logo, LinearLayout.LayoutParams(dp(145), dp(48)))

        val close = TextView(this).apply {
            text = "×"
            textSize = 30f
            gravity = Gravity.CENTER
            setTextColor(secondary)
        }

        header.addView(close, LinearLayout.LayoutParams(0, dp(45), 1f))
        root.addView(header)

        addDivider(root)

        addMenuItem(root, R.drawable.ic_home, "Beranda", primary) {
            dialog.dismiss()
            findViewById<ScrollView>(R.id.homeScroll).smoothScrollTo(0, 0)
        }

        addMenuItem(root, R.drawable.ic_grid, "Katalog", primary) {
            dialog.dismiss()
            openCatalog()
        }

        addMenuItem(root, R.drawable.ic_fish, "Air Tawar", primary) {
            dialog.dismiss()
            openCatalog("Air Tawar")
        }

        addMenuItem(root, R.drawable.ic_fish, "Air Laut", primary) {
            dialog.dismiss()
            openCatalog("Air Laut")
        }

        addMenuItem(root, R.drawable.ic_book, "Panduan", primary) {
            dialog.dismiss()
            startActivity(Intent(this, PanduanActivity::class.java))
        }

        // MENU KOMUNITAS: BUKA HALAMAN KOMUNITAS
        addMenuItem(root, R.drawable.ic_chat, "Komunitas", primary) {
            dialog.dismiss()
            startActivity(Intent(this, CommunityActivity::class.java))
        }

        addDivider(root)

        addMenuItem(root, R.drawable.ic_heart, "Produk Favorit", primary) {
            dialog.dismiss()
            openCatalog()
        }

        addMenuItem(root, R.drawable.ic_chat, "Tanya Kiko", primary) {
            dialog.dismiss()
            startActivity(Intent(this, KikoActivity::class.java))
        }

        addMenuItem(root, R.drawable.ic_user_plus, "Buka Toko", primary) {
            dialog.dismiss()
            openRegister()
        }

        addMenuItem(root, R.drawable.ic_grid, "Pengaturan", primary) {
            dialog.dismiss()
            startActivity(Intent(this, LoginActivity::class.java))
        }

        addDivider(root)

        val language = TextView(this).apply {
            text = "◎    Bahasa Indonesia"
            textSize = 13f
            setTextColor(secondary)
            setPadding(0, dp(14), 0, dp(14))
        }

        language.setOnClickListener {
            language.text =
                if (language.text.contains("Indonesia")) "◎    English"
                else "◎    Bahasa Indonesia"
        }

        root.addView(language)

        val theme = TextView(this).apply {
            text = if (isLightTheme) "☾    Mode Gelap" else "☀    Mode Terang"
            textSize = 14f
            setTextColor(primary)
            setPadding(0, dp(14), 0, dp(14))

            setOnClickListener {
                dialog.dismiss()
                toggleTheme()
            }
        }

        root.addView(theme)
        addDivider(root)

        addMenuItem(root, R.drawable.ic_login, "Masuk", primary) {
            dialog.dismiss()
            startActivity(Intent(this, LoginActivity::class.java))
        }

        addMenuItem(root, R.drawable.ic_user_plus, "Daftar", primary) {
            dialog.dismiss()
            openRegister()
        }

        close.setOnClickListener { dialog.dismiss() }

        dialog.setContentView(root)
        dialog.setCancelable(true)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()

        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.82f).toInt(),
            WindowManager.LayoutParams.MATCH_PARENT
        )

        dialog.window?.setGravity(Gravity.START or Gravity.TOP)
    }

    private fun addMenuItem(
        parent: LinearLayout,
        iconRes: Int,
        title: String,
        color: Int,
        action: () -> Unit
    ) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(2), 0, 0, 0)
        }

        val iconView = ImageView(this).apply {
            setImageResource(iconRes)
            setColorFilter(color)
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = title
        }

        row.addView(iconView, LinearLayout.LayoutParams(dp(34), dp(38)))

        val titleView = TextView(this).apply {
            text = title
            textSize = 14f
            setTextColor(color)
            setPadding(dp(10), 0, 0, 0)
        }

        row.addView(titleView, LinearLayout.LayoutParams(0, dp(42), 1f))
        parent.addView(row, LinearLayout.LayoutParams(-1, dp(42)))

        row.setOnClickListener { action() }
    }

    private fun addDivider(parent: LinearLayout) {
        val line = View(this).apply {
            setBackgroundColor(borderColor())
        }

        val lp = LinearLayout.LayoutParams(-1, dp(1)).apply {
            topMargin = dp(9)
            bottomMargin = dp(9)
        }

        parent.addView(line, lp)
    }

    // APPLY THEME

    private fun applyTheme() {
        val bg = pageColor()

        findViewById<View>(R.id.homeRoot).setBackgroundColor(bg)

        // Navbar glass: transparan agar hero tetap terlihat di belakang header.
        findViewById<View>(R.id.homeHeader).background = GradientDrawable().apply {
            setColor(
                if (isLightTheme) Color.argb(218, 255, 255, 255)
                else Color.argb(166, 7, 14, 27)
            )
            setStroke(
                dp(1),
                if (isLightTheme) Color.argb(95, 255, 255, 255)
                else Color.argb(65, 255, 255, 255)
            )
        }

        findViewById<View>(R.id.bottomNav).setBackgroundColor(Color.rgb(5, 17, 42))

        listOf(
            R.id.sectionCategories,
            R.id.sectionProducts,
            R.id.sectionStores,
            R.id.sectionFaq,
            R.id.sectionFooter
        ).forEach { findViewById<View>(it).setBackgroundColor(bg) }

        findViewById<ImageView>(R.id.homeLogo).setImageResource(
            if (isLightTheme) R.drawable.brand_logo_dark
            else R.drawable.brand_logo_white
        )

        findViewById<ImageView>(R.id.footerLogo).setImageResource(
            if (isLightTheme) R.drawable.brand_logo_dark
            else R.drawable.brand_logo_white
        )

        listOf(R.id.btnSearch, R.id.btnTheme, R.id.btnCart, R.id.btnMenu).forEach { id ->
            val iconView = findViewById<TextView>(id)
            iconView.setTextColor(textPrimary())
            iconView.compoundDrawablesRelative.forEach { drawable ->
                drawable?.mutate()?.setTint(textPrimary())
            }
        }

        findViewById<TextView>(R.id.tvThemeLabel).setTextColor(textSecondary())

        findViewById<View>(R.id.sectionFaq).background = rounded(
            if (isLightTheme) Color.rgb(240, 247, 252)
            else Color.rgb(12, 28, 51),
            dp(24).toFloat(),
            borderColor()
        )

        findViewById<TextView>(R.id.tvThemeLabel).text =
            if (isLightTheme) "Mode terang" else "Mode gelap"

        findViewById<TextView>(R.id.btnTheme).apply {
            text = ""
            setCompoundDrawablesWithIntrinsicBounds(
                null,
                getDrawable(if (isLightTheme) R.drawable.ic_moon else R.drawable.ic_sun)?.mutate()?.apply { setTint(textPrimary()) },
                null, null
            )
        }

        listOf(
            R.id.tvCategoryTitle,
            R.id.tvProductsTitle,
            R.id.tvStoresTitle,
            R.id.tvFaqTitle,
            R.id.tvFooterDescription
        ).forEach {
            findViewById<TextView>(it).setTextColor(textPrimary())
        }

        listOf(
            R.id.btnBrowseCatalog,
            R.id.tvProductsHint,
            R.id.tvFooterStats,
            R.id.tvFooterLinks,
            R.id.tvFaqDescription
        ).forEach {
            findViewById<TextView>(it).setTextColor(textSecondary())
        }

        findViewById<TextView>(R.id.btnShowAllCategories).apply {
            setTextColor(textPrimary())
            background = rounded(surfaceColor(), dp(22).toFloat(), borderColor())
        }

        findViewById<TextView>(R.id.btnBrowseCatalog).setTextColor(
            if (isLightTheme) Color.rgb(71, 85, 105)
            else Color.rgb(203, 213, 225)
        )

        findViewById<TextView>(R.id.btnSeeProducts).setTextColor(
            if (isLightTheme) Color.rgb(0, 90, 157)
            else Color.rgb(96, 194, 230)
        )

        findViewById<TextView>(R.id.btnDaftarHeader).background =
            rounded(Color.rgb(0, 90, 157), dp(18).toFloat())

        findViewById<TextView>(R.id.tvProductsEmpty).setTextColor(textSecondary())

        styleBottomNav()
    }

    // ADAPTER KATEGORI

    private inner class CategoryAdapter(
        private var items: List<FishCategory>,
        private val onClick: (String) -> Unit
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
            val container = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(8), dp(8), dp(8), dp(8))
                background = rounded(surfaceColor(), dp(15).toFloat(), borderColor())
                elevation = dp(1).toFloat()
            }

            val image = ImageView(this@MainActivity).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
                background = rounded(Color.WHITE, dp(11).toFloat())
                setPadding(dp(3), dp(3), dp(3), dp(3))
            }

            container.addView(image, LinearLayout.LayoutParams(-1, dp(122)))

            val title = TextView(this@MainActivity).apply {
                textSize = 12f
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                setPadding(0, dp(7), 0, 0)
                setTextColor(textPrimary())
            }

            container.addView(title, LinearLayout.LayoutParams(-1, dp(26)))

            return CategoryViewHolder(container, image, title)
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
                onClick(item.name)
            }

            val layoutParams: ViewGroup.LayoutParams =
                holder.container.layoutParams
                    ?: RecyclerView.LayoutParams(-1, dp(164))

            layoutParams.width = ViewGroup.LayoutParams.MATCH_PARENT
            layoutParams.height = dp(164)

            if (layoutParams is ViewGroup.MarginLayoutParams) {
                layoutParams.setMargins(dp(5), dp(5), dp(5), dp(7))
            }

            holder.container.layoutParams = layoutParams
        }

        override fun getItemCount(): Int = items.size

        fun updateItems(newItems: List<FishCategory>) {
            items = newItems
            notifyDataSetChanged()
        }
    }

    // WARNA DAN HELPER

    private fun pageColor(): Int =
        if (isLightTheme) Color.rgb(248, 252, 254)
        else Color.rgb(7, 14, 27)

    private fun surfaceColor(): Int =
        if (isLightTheme) Color.WHITE
        else Color.rgb(15, 26, 47)

    private fun textPrimary(): Int =
        if (isLightTheme) Color.rgb(20, 51, 93)
        else Color.WHITE

    private fun textSecondary(): Int =
        if (isLightTheme) Color.rgb(100, 116, 139)
        else Color.rgb(160, 174, 195)

    private fun accentColor(): Int = Color.rgb(0, 90, 157)

    private fun borderColor(): Int =
        if (isLightTheme) Color.rgb(226, 232, 240)
        else Color.rgb(35, 49, 73)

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
    ): GradientDrawable = rounded(color, radius, stroke)

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
