package com.widya.duniaikan

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.NumberFormat
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

class KatalogActivity : ComponentActivity() {

    companion object {
        const val BASE_URL =
            "https://dunia-ikan-production.up.railway.app"

        const val EXTRA_WATER_TYPE = "water_type"
        const val EXTRA_CATEGORY = "category"
        const val EXTRA_QUERY = "query"
    }

    private lateinit var adapter: KatalogAdapter
    private lateinit var search: EditText
    private lateinit var count: TextView
    private lateinit var sectionTitle: TextView
    private lateinit var bannerTitle: TextView
    private lateinit var prefs: android.content.SharedPreferences

    private val executor = Executors.newSingleThreadExecutor()
    private val handler = Handler(Looper.getMainLooper())
    private val requestId = AtomicInteger(0)

    private var searchRunnable: Runnable? = null
    private var isLight = false

    private var category = ""
    private var categoryName = "Semua Kategori"
    private var water = ""
    private var sex = ""
    private var city = ""
    private var sort = "newest"
    private var minPrice = ""
    private var maxPrice = ""

    private var page = 1
    private var lastPage = 1
    private var totalProducts = 0

    private val categoryOptions =
        mutableListOf<Pair<String, String>>()

    private val cityOptions =
        mutableListOf<String>()

    private val waterOptions = listOf(
        "Semua" to "",
        "Air Tawar" to "freshwater",
        "Air Laut" to "saltwater",
        "Air Payau" to "brackish"
    )

    private val sexOptions = listOf(
        "Semua" to "",
        "Jantan" to "male",
        "Betina" to "female",
        "Sepasang" to "pair"
    )

    private val sortOptions = listOf(
        "Terbaru" to "newest",
        "Paling Populer" to "popular",
        "Harga Terendah" to "price_asc",
        "Harga Tertinggi" to "price_desc"
    )

    data class Product(
        val id: Int,
        val name: String,
        val price: Long,
        val stock: Int,
        val imageUrl: String,
        val category: String,
        val city: String,
        val water: String,
        val sex: String,
        val views: Int
    )

    private data class FilterSnapshot(
        val page: Int,
        val query: String,
        val category: String,
        val water: String,
        val sex: String,
        val city: String,
        val sort: String,
        val minPrice: String,
        val maxPrice: String
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_katalog)

        prefs = getSharedPreferences(
            "dunia_ikan_theme",
            Context.MODE_PRIVATE
        )

        isLight = prefs.getBoolean("light", false)

        search = findViewById(R.id.etCariProduk)
        count = findViewById(R.id.tvJumlahProduk)
        sectionTitle = findViewById(R.id.tvJudulSectionKatalog)
        bannerTitle = findViewById(R.id.tvBannerTitle)

        categoryOptions.add("Semua Kategori" to "")

        water = intent.getStringExtra(EXTRA_WATER_TYPE) ?: ""
        category = intent.getStringExtra(EXTRA_CATEGORY) ?: ""

        val initialQuery = intent.getStringExtra(EXTRA_QUERY)

        if (!initialQuery.isNullOrBlank()) {
            search.setText(initialQuery)
        }

        val recycler = findViewById<RecyclerView>(
            R.id.rvProdukKatalog
        )

        recycler.layoutManager = GridLayoutManager(this, 2)
        recycler.isNestedScrollingEnabled = false

        adapter = KatalogAdapter(emptyList())
        recycler.adapter = adapter

        setupListeners()
        setupFooter()

        applyTheme()
        updatePageTitles()
        loadProducts()
    }

    // =========================================================
    // LISTENER
    // =========================================================

    private fun setupListeners() {

        search.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) = Unit

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                page = 1

                searchRunnable?.let {
                    handler.removeCallbacks(it)
                }

                searchRunnable = Runnable {
                    loadProducts()
                }

                handler.postDelayed(searchRunnable!!, 450)
            }

            override fun afterTextChanged(s: Editable?) = Unit
        })

        findViewById<TextView>(R.id.btnCariProduk)
            .setOnClickListener {
                hideKeyboard()
                page = 1
                loadProducts()
            }

        findViewById<TextView>(R.id.btnFilterKategori)
            .setOnClickListener {
                showFilterDialog()
            }

        findViewById<View>(R.id.btnBackKatalog)
            .setOnClickListener {
                finish()
            }

        findViewById<View>(R.id.btnTheme)
            .setOnClickListener {
                toggleTheme()
            }

        findViewById<View>(R.id.btnDaftarHeader)
            .setOnClickListener {
                startActivity(
                    Intent(this, RegisterActivity::class.java)
                )
            }

        findViewById<View>(R.id.btnCartHeader)
            .setOnClickListener {
                Toast.makeText(
                    this,
                    "Silakan masuk untuk melihat keranjang.",
                    Toast.LENGTH_SHORT
                ).show()
            }

        findViewById<View>(R.id.btnMenu)
            .setOnClickListener {
                showNavigationDialog()
            }

        findViewById<View>(R.id.btnSearchHeader)
            .setOnClickListener {
                search.requestFocus()

                (getSystemService(INPUT_METHOD_SERVICE)
                        as InputMethodManager).showSoftInput(
                    search,
                    InputMethodManager.SHOW_IMPLICIT
                )
            }

        findViewById<View>(R.id.btnAirTawar)
            .setOnClickListener {
                openWaterCatalog("freshwater")
            }

        findViewById<View>(R.id.btnAirLaut)
            .setOnClickListener {
                openWaterCatalog("saltwater")
            }

        findViewById<View>(R.id.btnPrevPage)
            .setOnClickListener {
                if (page > 1) {
                    page--
                    loadProducts()
                    scrollToProducts()
                }
            }

        findViewById<View>(R.id.btnNextPage)
            .setOnClickListener {
                if (page < lastPage) {
                    page++
                    loadProducts()
                    scrollToProducts()
                }
            }

        findViewById<View>(R.id.navHome)
            .setOnClickListener {
                startActivity(
                    Intent(this, MainActivity::class.java)
                )
                finish()
            }

        findViewById<View>(R.id.navCatalog)
            .setOnClickListener {
                findViewById<ScrollView>(
                    R.id.katalogScroll
                ).smoothScrollTo(0, 0)
            }

        findViewById<View>(R.id.navGuide)
            .setOnClickListener {
                startActivity(
                    Intent(this, PanduanActivity::class.java)
                )
            }

        findViewById<View>(R.id.navProfile)
            .setOnClickListener {
                startActivity(
                    Intent(this, LoginActivity::class.java)
                )
            }
    }

    // =========================================================
    // FOOTER
    // =========================================================

    private fun setupFooter() {

        val content = findViewById<LinearLayout>(
            R.id.katalogContent
        )

        content.addView(createFooterView())
    }

    private fun createFooterView(): View {

        return FooterView.create(
            this,
            isLight
        ) { target, value ->

            when (target) {

                "water" -> {
                    openWaterCatalog(value)
                }

                "category" -> {
                    openCatalog(categoryValue = value)
                }

                "search" -> {
                    openCatalog(
                        queryValue = value,
                        categoryValue = "ikan-hias"
                    )
                }

                "community" -> {
                    startActivity(
                        Intent(this, CommunityActivity::class.java)
                    )
                }

                "guide" -> {
                    startActivity(
                        Intent(this, PanduanActivity::class.java)
                    )
                }

                "social" -> {
                    try {
                        startActivity(
                            Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse(value)
                            )
                        )
                    } catch (_: Exception) {
                        Toast.makeText(
                            this,
                            "Tidak dapat membuka tautan.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }.apply {
            tag = "dunia_ikan_footer"
        }
    }

    // =========================================================
    // NAVIGASI KATALOG
    // =========================================================

    private fun openWaterCatalog(type: String) {
        openCatalog(waterValue = type)
    }

    private fun openCatalog(
        waterValue: String = "",
        categoryValue: String = "",
        queryValue: String = ""
    ) {

        val intent = Intent(
            this,
            KatalogActivity::class.java
        )

        intent.putExtra(EXTRA_WATER_TYPE, waterValue)
        intent.putExtra(EXTRA_CATEGORY, categoryValue)
        intent.putExtra(EXTRA_QUERY, queryValue)

        startActivity(intent)
    }

    private fun scrollToProducts() {

        val scroll = findViewById<ScrollView>(
            R.id.katalogScroll
        )

        scroll.post {
            scroll.smoothScrollTo(
                0,
                findViewById<TextView>(
                    R.id.tvProdukTersedia
                ).top
            )
        }
    }

    // =========================================================
    // API PRODUK
    // =========================================================

    private fun loadProducts() {

        val snapshot = FilterSnapshot(
            page = page,
            query = search.text.toString().trim(),
            category = category,
            water = water,
            sex = sex,
            city = city,
            sort = sort,
            minPrice = minPrice,
            maxPrice = maxPrice
        )

        val currentRequest = requestId.incrementAndGet()

        findViewById<TextView>(
            R.id.tvProdukKosong
        ).visibility = View.GONE

        count.text = "Memuat produk..."

        executor.execute {

            var connection: HttpURLConnection? = null

            try {

                val params = mutableListOf<String>()

                params.add("page=${snapshot.page}")
                params.add("per_page=12")
                params.add("sort=${encode(snapshot.sort)}")

                if (snapshot.query.isNotBlank()) {
                    params.add("q=${encode(snapshot.query)}")
                }

                if (snapshot.category.isNotBlank()) {
                    params.add(
                        "category=${encode(snapshot.category)}"
                    )
                }

                if (snapshot.water.isNotBlank()) {
                    params.add(
                        "water_type=${encode(snapshot.water)}"
                    )
                }

                if (snapshot.sex.isNotBlank()) {
                    params.add(
                        "sex=${encode(snapshot.sex)}"
                    )
                }

                if (snapshot.city.isNotBlank()) {
                    params.add(
                        "city=${encode(snapshot.city)}"
                    )
                }

                if (snapshot.minPrice.isNotBlank()) {
                    params.add(
                        "min_price=${encode(snapshot.minPrice)}"
                    )
                }

                if (snapshot.maxPrice.isNotBlank()) {
                    params.add(
                        "max_price=${encode(snapshot.maxPrice)}"
                    )
                }

                val endpoint =
                    "$BASE_URL/api/v1/products?" +
                            params.joinToString("&")

                connection = URL(endpoint).openConnection()
                        as HttpURLConnection

                connection.requestMethod = "GET"
                connection.connectTimeout = 20000
                connection.readTimeout = 20000

                connection.setRequestProperty(
                    "Accept",
                    "application/json"
                )

                val responseCode = connection.responseCode

                if (responseCode !in 200..299) {

                    val errorMessage = connection.errorStream
                        ?.bufferedReader()
                        ?.use { it.readText() }

                    throw Exception(
                        errorMessage
                            ?: "Server memberikan kode $responseCode"
                    )
                }

                val response = connection.inputStream
                    .bufferedReader()
                    .use { it.readText() }

                val json = JSONObject(response)

                val data = json.optJSONArray("data")
                    ?: JSONArray()

                val products = mutableListOf<Product>()

                for (i in 0 until data.length()) {

                    val item = data.optJSONObject(i)
                        ?: continue

                    val categoryObject =
                        item.optJSONObject("category")

                    val storeObject =
                        item.optJSONObject("store")

                    val fishObject =
                        item.optJSONObject("fish_detail")

                    val waterValue = when (
                        fishObject?.optString("water_type", "")
                    ) {
                        "freshwater" -> "Air Tawar"
                        "saltwater" -> "Air Laut"
                        "brackish" -> "Air Payau"
                        else -> ""
                    }

                    val sexValue = when (
                        fishObject?.optString("sex", "")
                    ) {
                        "male" -> "Jantan"
                        "female" -> "Betina"
                        "pair" -> "Sepasang"
                        else -> ""
                    }

                    val imageValue =
                        if (item.isNull("image_url")) {
                            ""
                        } else {
                            item.optString("image_url", "")
                        }

                    products.add(
                        Product(
                            id = item.optInt("id"),
                            name = item.optString("name", "Produk"),
                            price = item.optDouble(
                                "price",
                                0.0
                            ).toLong(),
                            stock = item.optInt("stock"),
                            imageUrl = imageValue,
                            category = categoryObject?.optString(
                                "name",
                                "Produk"
                            ) ?: "Produk",
                            city = storeObject?.optString(
                                "city",
                                "Lokasi tidak tersedia"
                            ) ?: "Lokasi tidak tersedia",
                            water = waterValue,
                            sex = sexValue,
                            views = item.optInt("views")
                        )
                    )
                }

                val meta = json.optJSONObject("meta")

                val receivedLastPage =
                    meta?.optInt("last_page", 1) ?: 1

                val receivedTotal =
                    meta?.optInt("total", products.size)
                        ?: products.size

                val filters = json.optJSONObject("filters")

                val receivedCategories =
                    filters?.optJSONArray("categories")

                val receivedCities =
                    filters?.optJSONArray("cities")

                val newCategories =
                    parseCategories(receivedCategories)

                val newCities =
                    parseCities(receivedCities)

                runOnUiThread {

                    if (currentRequest != requestId.get()) {
                        return@runOnUiThread
                    }

                    if (isFinishing || isDestroyed) {
                        return@runOnUiThread
                    }

                    lastPage =
                        receivedLastPage.coerceAtLeast(1)

                    totalProducts = receivedTotal

                    if (newCategories.isNotEmpty()) {
                        categoryOptions.clear()
                        categoryOptions.add(
                            "Semua Kategori" to ""
                        )
                        categoryOptions.addAll(newCategories)
                    }

                    if (newCities.isNotEmpty()) {
                        cityOptions.clear()
                        cityOptions.addAll(newCities)
                    }

                    adapter.update(products)

                    count.text =
                        "Menampilkan ${products.size} dari " +
                                "$totalProducts produk tersedia"

                    updatePagination()

                    findViewById<TextView>(
                        R.id.tvProdukKosong
                    ).visibility =
                        if (products.isEmpty()) {
                            View.VISIBLE
                        } else {
                            View.GONE
                        }
                }

            } catch (e: Exception) {

                runOnUiThread {

                    if (currentRequest != requestId.get()) {
                        return@runOnUiThread
                    }

                    if (isFinishing || isDestroyed) {
                        return@runOnUiThread
                    }

                    count.text = "Gagal memuat produk."

                    findViewById<TextView>(
                        R.id.tvProdukKosong
                    ).apply {

                        text =
                            "Tidak dapat mengambil data produk. " +
                                    "Periksa koneksi internet dan coba lagi."

                        visibility = View.VISIBLE
                    }

                    Toast.makeText(
                        this,
                        "Gagal mengambil data: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } finally {
                connection?.disconnect()
            }
        }
    }

    private fun parseCategories(
        array: JSONArray?
    ): List<Pair<String, String>> {

        val result = mutableListOf<Pair<String, String>>()

        if (array == null) return result

        for (i in 0 until array.length()) {

            val item = array.optJSONObject(i)
                ?: continue

            val name = item.optString("name", "")
            val slug = item.optString("slug", "")

            if (name.isNotBlank() && slug.isNotBlank()) {
                result.add(name to slug)
            }
        }

        return result
    }

    private fun parseCities(
        array: JSONArray?
    ): List<String> {

        val result = mutableListOf<String>()

        if (array == null) return result

        for (i in 0 until array.length()) {

            val value = array.optString(i, "")

            if (value.isNotBlank()) {
                result.add(value)
            }
        }

        return result.distinct()
    }

    private fun updatePagination() {

        findViewById<TextView>(
            R.id.tvPageNumber
        ).text = "$page / $lastPage"

        val previous = findViewById<View>(
            R.id.btnPrevPage
        )

        val next = findViewById<View>(
            R.id.btnNextPage
        )

        previous.isEnabled = page > 1
        next.isEnabled = page < lastPage

        previous.alpha =
            if (page > 1) 1f else 0.35f

        next.alpha =
            if (page < lastPage) 1f else 0.35f
    }

    private fun encode(value: String): String {
        return URLEncoder.encode(value, "UTF-8")
    }

    // =========================================================
    // FILTER
    // =========================================================

    private fun showFilterDialog() {

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                dp(20),
                dp(8),
                dp(20),
                dp(8)
            )
        }

        fun addLabel(value: String) {

            panel.addView(
                TextView(this).apply {
                    text = value
                    textSize = 12f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(textPrimary())

                    setPadding(
                        0,
                        dp(12),
                        0,
                        dp(5)
                    )
                }
            )
        }

        fun addSpinner(
            label: String,
            options: List<String>,
            selected: String
        ): Spinner {

            addLabel(label)

            val spinner = Spinner(this)

            val spinnerAdapter = ArrayAdapter(
                this,
                android.R.layout.simple_spinner_item,
                options
            )

            spinnerAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
            )

            spinner.adapter = spinnerAdapter

            spinner.setSelection(
                options.indexOf(selected).coerceAtLeast(0)
            )

            panel.addView(
                spinner,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    dp(44)
                )
            )

            return spinner
        }

        val categoryLabels =
            categoryOptions.map { it.first }

        val selectedCategoryName =
            categoryOptions.firstOrNull {
                it.second == category
            }?.first ?: "Semua Kategori"

        val categorySpinner = addSpinner(
            "Kategori",
            categoryLabels,
            selectedCategoryName
        )

        val waterLabels =
            waterOptions.map { it.first }

        val selectedWaterName =
            waterOptions.firstOrNull {
                it.second == water
            }?.first ?: "Semua"

        val waterSpinner = addSpinner(
            "Tipe Air",
            waterLabels,
            selectedWaterName
        )

        val sexLabels =
            sexOptions.map { it.first }

        val selectedSexName =
            sexOptions.firstOrNull {
                it.second == sex
            }?.first ?: "Semua"

        val sexSpinner = addSpinner(
            "Jenis Kelamin",
            sexLabels,
            selectedSexName
        )

        val cityLabels = mutableListOf("Semua Kota")
        cityLabels.addAll(cityOptions)

        val selectedCityName =
            if (city.isBlank()) "Semua Kota" else city

        val citySpinner = addSpinner(
            "Kota Penjual",
            cityLabels,
            selectedCityName
        )

        val sortLabels =
            sortOptions.map { it.first }

        val selectedSortName =
            sortOptions.firstOrNull {
                it.second == sort
            }?.first ?: "Terbaru"

        val sortSpinner = addSpinner(
            "Urutkan",
            sortLabels,
            selectedSortName
        )

        addLabel("Rentang Harga (Rp)")

        val priceRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val minInput = createPriceInput(
            "Min. harga",
            minPrice
        )

        val maxInput = createPriceInput(
            "Maks. harga",
            maxPrice
        )

        priceRow.addView(
            minInput,
            LinearLayout.LayoutParams(
                0,
                dp(44),
                1f
            ).apply {
                marginEnd = dp(6)
            }
        )

        priceRow.addView(
            maxInput,
            LinearLayout.LayoutParams(
                0,
                dp(44),
                1f
            ).apply {
                marginStart = dp(6)
            }
        )

        panel.addView(priceRow)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Filter & Kategori")
            .setView(
                ScrollView(this).apply {
                    addView(panel)
                }
            )
            .setPositiveButton("Terapkan", null)
            .setNegativeButton("Tutup", null)
            .setNeutralButton("Reset", null)
            .create()

        dialog.setOnShowListener {

            dialog.getButton(
                AlertDialog.BUTTON_POSITIVE
            ).setOnClickListener {

                val selectedCategory =
                    categorySpinner.selectedItem.toString()

                category =
                    categoryOptions.firstOrNull {
                        it.first == selectedCategory
                    }?.second ?: ""

                val selectedWater =
                    waterSpinner.selectedItem.toString()

                water =
                    waterOptions.firstOrNull {
                        it.first == selectedWater
                    }?.second ?: ""

                val selectedSex =
                    sexSpinner.selectedItem.toString()

                sex =
                    sexOptions.firstOrNull {
                        it.first == selectedSex
                    }?.second ?: ""

                val selectedCity =
                    citySpinner.selectedItem.toString()

                city =
                    if (selectedCity == "Semua Kota") {
                        ""
                    } else {
                        selectedCity
                    }

                val selectedSort =
                    sortSpinner.selectedItem.toString()

                sort =
                    sortOptions.firstOrNull {
                        it.first == selectedSort
                    }?.second ?: "newest"

                minPrice = minInput.text.toString().trim()
                maxPrice = maxInput.text.toString().trim()

                page = 1

                updatePageTitles()
                loadProducts()

                dialog.dismiss()
            }

            dialog.getButton(
                AlertDialog.BUTTON_NEUTRAL
            ).setOnClickListener {

                category = ""
                water = ""
                sex = ""
                city = ""
                sort = "newest"
                minPrice = ""
                maxPrice = ""

                search.setText("")
                page = 1

                updatePageTitles()
                loadProducts()

                dialog.dismiss()
            }
        }

        dialog.show()
    }

    private fun createPriceInput(
        hintValue: String,
        currentValue: String
    ): EditText {

        return EditText(this).apply {

            hint = hintValue

            inputType =
                android.text.InputType.TYPE_CLASS_NUMBER

            setText(currentValue)
            textSize = 13f
            setTextColor(textPrimary())
            setHintTextColor(textSecondary())

            background = rounded(
                surfaceColor(),
                10,
                borderColor()
            )

            setPadding(
                dp(10),
                0,
                dp(10),
                0
            )
        }
    }

    // =========================================================
    // JUDUL DAN NAVIGASI
    // =========================================================

    private fun updatePageTitles() {

        val selectedCategoryName =
            categoryOptions.firstOrNull {
                it.second == category
            }?.first

        categoryName =
            selectedCategoryName ?: "Semua Kategori"

        sectionTitle.text = when {

            category.isNotBlank() -> categoryName

            water == "freshwater" -> "Air Tawar"

            water == "saltwater" -> "Air Laut"

            water == "brackish" -> "Air Payau"

            else -> "Semua Produk"
        }

        bannerTitle.text = when {

            water == "freshwater" -> "Ikan Air Tawar"

            water == "saltwater" -> "Ikan Air Laut"

            water == "brackish" -> "Ikan Air Payau"

            category.isNotBlank() -> categoryName

            else -> "Katalog"
        }

        findViewById<TextView>(
            R.id.btnFilterKategori
        ).text = "☷   Filter & Kategori"
    }

    private fun showNavigationDialog() {

        val options = arrayOf(
            "Beranda",
            "Katalog",
            "Panduan",
            "Komunitas",
            "Kiko AI",
            "Masuk"
        )

        AlertDialog.Builder(this)
            .setItems(options) { _, which ->

                when (which) {

                    0 -> {
                        startActivity(
                            Intent(this, MainActivity::class.java)
                        )
                    }

                    1 -> {
                        findViewById<ScrollView>(
                            R.id.katalogScroll
                        ).smoothScrollTo(0, 0)
                    }

                    2 -> {
                        startActivity(
                            Intent(this, PanduanActivity::class.java)
                        )
                    }

                    3 -> {
                        startActivity(
                            Intent(this, CommunityActivity::class.java)
                        )
                    }

                    4 -> {
                        startActivity(
                            Intent(this, KikoActivity::class.java)
                        )
                    }

                    5 -> {
                        startActivity(
                            Intent(this, LoginActivity::class.java)
                        )
                    }
                }
            }
            .show()
    }

    // =========================================================
    // THEME
    // =========================================================

    private fun toggleTheme() {

        isLight = !isLight

        prefs.edit()
            .putBoolean("light", isLight)
            .apply()

        applyTheme()
    }

    private fun applyTheme() {

        val pageBg = pageColor()

        findViewById<View>(
            R.id.katalogRoot
        ).setBackgroundColor(pageBg)

        findViewById<View>(
            R.id.katalogContent
        ).setBackgroundColor(pageBg)

        // Navbar glass: transparan agar banner tetap terlihat di belakang header.
        findViewById<View>(R.id.katalogHeader).background =
            GradientDrawable().apply {
                setColor(
                    if (isLight) {
                        Color.argb(224, 255, 255, 255)
                    } else {
                        Color.argb(166, 7, 19, 38)
                    }
                )
                setStroke(
                    dp(1),
                    if (isLight) {
                        Color.argb(150, 255, 255, 255)
                    } else {
                        Color.argb(75, 255, 255, 255)
                    }
                )
            }

        findViewById<View>(
            R.id.bottomNav
        ).setBackgroundColor(surfaceColor())

        findViewById<TextView>(
            R.id.tvJudulSectionKatalog
        ).setTextColor(textPrimary())

        findViewById<TextView>(
            R.id.tvJumlahProduk
        ).setTextColor(textSecondary())

        findViewById<TextView>(
            R.id.tvProdukTersedia
        ).setTextColor(textPrimary())

        findViewById<TextView>(
            R.id.tvProdukKosong
        ).setTextColor(textSecondary())

        findViewById<TextView>(
            R.id.btnFilterKategori
        ).apply {

            setTextColor(textPrimary())

            background = rounded(
                surfaceColor(),
                13,
                borderColor()
            )
        }

        search.apply {
            setTextColor(textPrimary())
            setHintTextColor(textSecondary())
        }

        findViewById<View>(
            R.id.searchContainer
        ).background = rounded(
            surfaceColor(),
            30,
            borderColor()
        )

        findViewById<TextView>(
            R.id.btnCariProduk
        ).apply {

            setTextColor(Color.WHITE)

            background = rounded(
                Color.rgb(20, 90, 140),
                30,
                Color.TRANSPARENT
            )
        }

        findViewById<ImageView>(
            R.id.homeLogo
        ).setImageResource(
            if (isLight) {
                R.drawable.brand_logo_dark
            } else {
                R.drawable.brand_logo_white
            }
        )

        findViewById<Button>(
            R.id.btnAirTawar
        ).apply {

            setTextColor(textPrimary())

            backgroundTintList =
                ColorStateList.valueOf(surfaceColor())
        }

        findViewById<Button>(
            R.id.btnAirLaut
        ).apply {

            setTextColor(textPrimary())

            backgroundTintList =
                ColorStateList.valueOf(surfaceColor())
        }

        findViewById<TextView>(
            R.id.btnTheme
        ).apply {

            text = if (isLight) "☀" else "☾"
            setTextColor(textPrimary())
        }

        findViewById<TextView>(
            R.id.tvThemeLabel
        ).apply {

            text =
                if (isLight) "Mode gelap" else "Mode terang"

            setTextColor(textSecondary())
        }

        findViewById<TextView>(
            R.id.btnBackKatalog
        ).setTextColor(textPrimary())

        findViewById<TextView>(
            R.id.btnMenu
        ).setTextColor(textPrimary())

        findViewById<TextView>(
            R.id.btnSearchHeader
        ).setTextColor(textPrimary())

        findViewById<TextView>(
            R.id.btnCartHeader
        ).setTextColor(textPrimary())

        findViewById<TextView>(
            R.id.btnDaftarHeader
        ).apply {

            setTextColor(Color.WHITE)

            background = rounded(
                Color.rgb(20, 51, 93),
                10,
                Color.TRANSPARENT
            )
        }

        findViewById<TextView>(
            R.id.tvBannerTitle
        ).setTextColor(Color.WHITE)

        findViewById<View>(
            R.id.bannerOverlay
        ).setBackgroundColor(
            if (isLight) {
                0x55051120
            } else {
                0x77051120
            }.toInt()
        )

        styleBottomNav()

        adapter.setTheme(isLight)

        // Footer mengikuti tema yang sedang aktif.
        val content = findViewById<LinearLayout>(
            R.id.katalogContent
        )

        val oldFooter = content.findViewWithTag<View>(
            "dunia_ikan_footer"
        )

        if (oldFooter != null) {

            val index = content.indexOfChild(oldFooter)

            content.removeView(oldFooter)

            content.addView(
                createFooterView(),
                index.coerceAtLeast(0)
            )
        }
    }

    private fun styleBottomNav() {

        val active = Color.rgb(85, 201, 237)
        val inactive = textSecondary()

        val ids = listOf(
            Triple(
                R.id.iconNavHome,
                R.id.labelNavHome,
                R.id.indicatorHome
            ),
            Triple(
                R.id.iconNavCatalog,
                R.id.labelNavCatalog,
                R.id.indicatorCatalog
            ),
            Triple(
                R.id.iconNavGuide,
                R.id.labelNavGuide,
                R.id.indicatorGuide
            ),
            Triple(
                R.id.iconNavProfile,
                R.id.labelNavProfile,
                R.id.indicatorProfile
            )
        )

        ids.forEachIndexed { index, item ->

            val color =
                if (index == 1) active else inactive

            findViewById<TextView>(
                item.first
            ).setTextColor(color)

            findViewById<TextView>(
                item.second
            ).setTextColor(color)

            findViewById<View>(
                item.third
            ).setBackgroundColor(
                if (index == 1) {
                    active
                } else {
                    Color.TRANSPARENT
                }
            )
        }
    }

    // =========================================================
    // KEYBOARD
    // =========================================================

    private fun hideKeyboard() {

        (getSystemService(INPUT_METHOD_SERVICE)
                as InputMethodManager)
            .hideSoftInputFromWindow(
                search.windowToken,
                0
            )
    }

    // =========================================================
    // WARNA DAN BENTUK
    // =========================================================

    private fun pageColor(): Int =
        if (isLight) {
            Color.rgb(249, 247, 255)
        } else {
            Color.rgb(7, 19, 38)
        }

    private fun surfaceColor(): Int =
        if (isLight) {
            Color.WHITE
        } else {
            Color.rgb(16, 35, 68)
        }

    private fun textPrimary(): Int =
        if (isLight) {
            Color.rgb(20, 51, 93)
        } else {
            Color.WHITE
        }

    private fun textSecondary(): Int =
        if (isLight) {
            Color.rgb(100, 116, 139)
        } else {
            Color.rgb(170, 184, 204)
        }

    private fun borderColor(): Int =
        if (isLight) {
            Color.rgb(226, 232, 240)
        } else {
            Color.rgb(48, 68, 95)
        }

    private fun rounded(
        color: Int,
        radius: Int,
        stroke: Int
    ): GradientDrawable {

        return GradientDrawable().apply {

            setColor(color)

            cornerRadius = dp(radius).toFloat()

            if (stroke != Color.TRANSPARENT) {
                setStroke(dp(1), stroke)
            }
        }
    }

    private fun dp(value: Int): Int {
        return (
                value * resources.displayMetrics.density
                ).toInt()
    }

    override fun onDestroy() {

        searchRunnable?.let {
            handler.removeCallbacks(it)
        }

        requestId.incrementAndGet()

        if (::adapter.isInitialized) {
            adapter.close()
        }

        executor.shutdownNow()

        super.onDestroy()
    }
}

// =============================================================
// ADAPTER PRODUK
// =============================================================

private class KatalogAdapter(
    private var items: List<KatalogActivity.Product>
) : RecyclerView.Adapter<KatalogAdapter.Holder>() {

    companion object {

        private val imageCache =
            object : android.util.LruCache<String, Bitmap>(24) {}
    }

    private val rupiah =
        NumberFormat.getCurrencyInstance(
            Locale("in", "ID")
        ).apply {
            maximumFractionDigits = 0
        }

    private val favorites = mutableSetOf<Int>()

    private val imageExecutor =
        Executors.newFixedThreadPool(3)

    private var isLight = false

    class Holder(v: View) :
        RecyclerView.ViewHolder(v) {

        val image: ImageView =
            v.findViewById(R.id.ivProduct)

        val category: TextView =
            v.findViewById(R.id.tvProductCategory)

        val name: TextView =
            v.findViewById(R.id.tvProductName)

        val price: TextView =
            v.findViewById(R.id.tvProductPrice)

        val city: TextView =
            v.findViewById(R.id.tvProductCity)

        val stock: TextView =
            v.findViewById(R.id.tvProductStock)

        val cart: TextView =
            v.findViewById(R.id.btnProductCart)

        val buy: TextView =
            v.findViewById(R.id.btnProductBuy)

        val favorite: TextView =
            v.findViewById(R.id.btnProductFavorite)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): Holder {

        val view =
            android.view.LayoutInflater.from(parent.context)
                .inflate(
                    R.layout.item_katalog_product,
                    parent,
                    false
                )

        return Holder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(
        holder: Holder,
        position: Int
    ) {

        val product = items[position]
        val context = holder.itemView.context

        val primary =
            if (isLight) {
                Color.rgb(20, 51, 93)
            } else {
                Color.WHITE
            }

        val secondary =
            if (isLight) {
                Color.rgb(100, 116, 139)
            } else {
                Color.rgb(170, 184, 204)
            }

        holder.category.text = product.category
        holder.name.text = product.name

        holder.price.text =
            rupiah.format(product.price)
                .replace(",00", "")

        holder.city.text = "⌖ ${product.city}"
        holder.stock.text = "Stok ${product.stock}"

        holder.name.setTextColor(primary)
        holder.city.setTextColor(secondary)
        holder.stock.setTextColor(secondary)

        holder.price.setTextColor(
            if (isLight) {
                Color.rgb(0, 90, 157)
            } else {
                Color.rgb(96, 194, 230)
            }
        )

        holder.category.setTextColor(Color.WHITE)

        holder.itemView.background =
            GradientDrawable().apply {

                setColor(
                    if (isLight) {
                        Color.WHITE
                    } else {
                        Color.rgb(15, 23, 42)
                    }
                )

                cornerRadius =
                    15f * context.resources.displayMetrics.density

                setStroke(
                    dp(context, 1),
                    if (isLight) {
                        Color.rgb(226, 232, 240)
                    } else {
                        Color.rgb(38, 48, 67)
                    }
                )
            }

        holder.favorite.text =
            if (favorites.contains(product.id)) {
                "♥"
            } else {
                "♡"
            }

        holder.favorite.setOnClickListener {

            if (!favorites.add(product.id)) {
                favorites.remove(product.id)
            }

            holder.favorite.text =
                if (favorites.contains(product.id)) {
                    "♥"
                } else {
                    "♡"
                }
        }

        holder.cart.setOnClickListener {

            Toast.makeText(
                context,
                "Silakan masuk untuk menambahkan produk ke keranjang.",
                Toast.LENGTH_SHORT
            ).show()
        }

        holder.buy.setOnClickListener {

            context.startActivity(
                Intent(
                    context,
                    LoginActivity::class.java
                )
            )
        }

        holder.cart.setTextColor(primary)

        holder.cart.background =
            GradientDrawable().apply {

                setColor(
                    if (isLight) {
                        Color.WHITE
                    } else {
                        Color.rgb(16, 35, 68)
                    }
                )

                cornerRadius = 40f

                setStroke(
                    dp(context, 1),
                    if (isLight) {
                        Color.rgb(203, 213, 225)
                    } else {
                        Color.rgb(55, 65, 81)
                    }
                )
            }

        holder.buy.background =
            GradientDrawable().apply {

                setColor(
                    if (isLight) {
                        Color.rgb(20, 51, 93)
                    } else {
                        Color.rgb(96, 194, 230)
                    }
                )

                cornerRadius = 40f
            }

        holder.buy.setTextColor(
            if (isLight) {
                Color.WHITE
            } else {
                Color.rgb(20, 51, 93)
            }
        )

        loadImage(
            holder.image,
            product.imageUrl,
            product.id
        )
    }

    private fun loadImage(
        imageView: ImageView,
        imageUrl: String,
        productId: Int
    ) {

        val imageTag = "$productId|$imageUrl"

        imageView.tag = imageTag

        imageView.setImageResource(
            R.drawable.katalog_hero
        )

        if (imageUrl.isBlank()) return

        val cached = imageCache.get(imageUrl)

        if (cached != null) {
            imageView.setImageBitmap(cached)
            return
        }

        imageExecutor.execute {

            try {

                val connection =
                    URL(imageUrl).openConnection()
                            as HttpURLConnection

                connection.connectTimeout = 12000
                connection.readTimeout = 12000
                connection.doInput = true

                val bitmap = try {
                    connection.inputStream.use {
                        BitmapFactory.decodeStream(it)
                    }
                } finally {
                    connection.disconnect()
                }

                if (bitmap != null) {

                    imageCache.put(imageUrl, bitmap)

                    imageView.post {

                        if (imageView.tag == imageTag) {
                            imageView.setImageBitmap(bitmap)
                        }
                    }
                }

            } catch (_: Exception) {
                // Gambar default tetap digunakan.
            }
        }
    }

    fun update(data: List<KatalogActivity.Product>) {
        items = data
        notifyDataSetChanged()
    }

    fun setTheme(light: Boolean) {
        isLight = light
        notifyDataSetChanged()
    }

    fun close() {
        imageExecutor.shutdownNow()
    }

    private fun dp(
        context: Context,
        value: Int
    ): Int {

        return (
                value * context.resources.displayMetrics.density
                ).toInt()
    }
}

