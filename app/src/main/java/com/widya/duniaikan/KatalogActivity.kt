package com.widya.duniaikan

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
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
        const val EXTRA_SEX = "sex"
        const val EXTRA_CITY = "city"
        const val EXTRA_SORT = "sort"
        const val EXTRA_MIN_PRICE = "min_price"
        const val EXTRA_MAX_PRICE = "max_price"
    }

    private lateinit var adapter: KatalogAdapter
    private lateinit var search: EditText
    private lateinit var count: TextView
    private lateinit var sectionTitle: TextView
    private lateinit var bannerTitle: TextView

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

    private val categoryOptions = mutableListOf<Pair<String, String>>()
    private val cityOptions = mutableListOf<String>()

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
        val views: Int,
        val isLocalCatalog: Boolean = false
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

        isLight = GlobalNavbar.isLightTheme(this)

        search = findViewById(R.id.etCariProduk)
        count = findViewById(R.id.tvJumlahProduk)
        sectionTitle = findViewById(R.id.tvJudulSectionKatalog)
        bannerTitle = findViewById(R.id.tvBannerTitle)

        categoryOptions.add("Semua Kategori" to "")

        // Memulihkan filter dari Intent jika berpindah katalog.
        water = intent.getStringExtra(EXTRA_WATER_TYPE) ?: ""
        category = intent.getStringExtra(EXTRA_CATEGORY) ?: ""
        sex = intent.getStringExtra(EXTRA_SEX) ?: ""
        city = intent.getStringExtra(EXTRA_CITY) ?: ""
        sort = intent.getStringExtra(EXTRA_SORT) ?: "newest"
        minPrice = intent.getStringExtra(EXTRA_MIN_PRICE) ?: ""
        maxPrice = intent.getStringExtra(EXTRA_MAX_PRICE) ?: ""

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
        applyTheme()

        GlobalNavbar.setup(this, "catalog")

        updatePageTitles()
        loadProducts()
    }

    // =========================================================
    // LISTENER
    // =========================================================

    private fun setupListeners() {

        // SEARCH OTOMATIS SAAT MENGETIK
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

        // TOMBOL CARI
        findViewById<TextView>(
            R.id.btnCariProduk
        ).setOnClickListener {
            searchRunnable?.let {
                handler.removeCallbacks(it)
            }

            hideKeyboard()
            page = 1
            loadProducts()
        }

        // SEARCH DARI KEYBOARD
        search.setOnEditorActionListener { _, actionId, _ ->

            if (
                actionId == EditorInfo.IME_ACTION_SEARCH ||
                actionId == EditorInfo.IME_ACTION_DONE
            ) {
                searchRunnable?.let {
                    handler.removeCallbacks(it)
                }

                hideKeyboard()
                page = 1
                loadProducts()
                true
            } else {
                false
            }
        }

        // FILTER
        findViewById<TextView>(
            R.id.btnFilterKategori
        ).setOnClickListener {
            showFilterDialog()
        }

        // AIR TAWAR
        findViewById<View>(
            R.id.btnAirTawar
        ).setOnClickListener {
            openWaterCatalog("freshwater")
        }

        // AIR LAUT
        findViewById<View>(
            R.id.btnAirLaut
        ).setOnClickListener {
            openWaterCatalog("saltwater")
        }

        // HALAMAN SEBELUMNYA
        findViewById<View>(
            R.id.btnPrevPage
        ).setOnClickListener {
            if (page > 1) {
                page--
                loadProducts()
                scrollToProducts()
            }
        }

        // HALAMAN BERIKUTNYA
        findViewById<View>(
            R.id.btnNextPage
        ).setOnClickListener {
            if (page < lastPage) {
                page++
                loadProducts()
                scrollToProducts()
            }
        }
    }

    // =========================================================
    // NAVIGASI
    // =========================================================

    private fun openWaterCatalog(type: String) {

        val intent = Intent(
            this,
            KatalogActivity::class.java
        )

        // Pertahankan kata kunci dan filter lainnya.
        intent.putExtra(EXTRA_WATER_TYPE, type)
        intent.putExtra(EXTRA_CATEGORY, category)
        intent.putExtra(EXTRA_QUERY, search.text.toString())
        intent.putExtra(EXTRA_SEX, sex)
        intent.putExtra(EXTRA_CITY, city)
        intent.putExtra(EXTRA_SORT, sort)
        intent.putExtra(EXTRA_MIN_PRICE, minPrice)
        intent.putExtra(EXTRA_MAX_PRICE, maxPrice)

        startActivity(intent)
    }

    private fun scrollToProducts() {

        val scroll = findViewById<ScrollView>(
            R.id.katalogScroll
        )

        val target = findViewById<View>(
            R.id.tvProdukTersedia
        )

        scroll.post {

            val rect = Rect()
            target.getDrawingRect(rect)

            scroll.offsetDescendantRectToMyCoords(
                target,
                rect
            )

            scroll.smoothScrollTo(
                0,
                rect.top
            )
        }
    }

    // =========================================================
    // KATALOG LOKAL
    // =========================================================

    private fun buildLocalFishCatalog(
        snapshot: FilterSnapshot
    ): List<Product> {

        data class FishSeed(
            val id: Int,
            val name: String,
            val image: String,
            val water: String
        )

        val allFish = listOf(

            FishSeed(
                -1001,
                "Arwana Super Red",
                "prod_arwana_red",
                "freshwater"
            ),

            FishSeed(
                -1002,
                "Arwana",
                "prod_arwana",
                "freshwater"
            ),

            FishSeed(
                -1003,
                "Channa Auranti",
                "channa_auranti",
                "freshwater"
            ),

            FishSeed(
                -1004,
                "Channa Maru",
                "channa_maru",
                "freshwater"
            ),

            FishSeed(
                -1005,
                "Cupang Halfmoon",
                "cupang_halfmoon",
                "freshwater"
            ),

            FishSeed(
                -1006,
                "Cupang Plakat",
                "cupang_plakat",
                "freshwater"
            ),

            FishSeed(
                -1007,
                "Cupang Fancy",
                "prod_cupang_fancy",
                "freshwater"
            ),

            FishSeed(
                -1008,
                "Cupang Hias",
                "prod_cupang",
                "freshwater"
            ),

            FishSeed(
                -1009,
                "Discus Pigeon",
                "discus_pigeon",
                "freshwater"
            ),

            FishSeed(
                -1010,
                "Discus",
                "prod_discus",
                "freshwater"
            ),

            FishSeed(
                -1011,
                "Guppy Albino",
                "guppy_albino",
                "freshwater"
            ),

            FishSeed(
                -1012,
                "Mas Koki Oranda",
                "mas_koki_oranda",
                "freshwater"
            ),

            FishSeed(
                -1013,
                "Neon Tetra",
                "neon_tetra",
                "freshwater"
            ),

            FishSeed(
                -1014,
                "Botia Macan",
                "prod_botia_macan",
                "freshwater"
            ),

            FishSeed(
                -1015,
                "Firefish Goby",
                "prod_firefish_goby",
                "saltwater"
            ),

            FishSeed(
                -1016,
                "Ikan Kiper",
                "prod_jkan_kiper",
                "brackish"
            ),

            FishSeed(
                -1017,
                "Mandarin Fish",
                "prod_mandarinfish",
                "saltwater"
            ),

            FishSeed(
                -1018,
                "Royal Gramma",
                "prod_royal_gramma",
                "saltwater"
            ),

            FishSeed(
                -1019,
                "Zebra Danio",
                "prod_zebra_danlo",
                "freshwater"
            ),

            FishSeed(
                -1020,
                "Mono Sebae",
                "product_mono_sebae",
                "brackish"
            ),

            FishSeed(
                -1021,
                "Zebra Pleco",
                "product_zebra_pleco",
                "freshwater"
            ),

            FishSeed(
                -1022,
                "Blue Tang",
                "cat_blue_tang",
                "saltwater"
            ),

            FishSeed(
                -1023,
                "Ikan Badut / Clownfish",
                "cat_clownfish",
                "saltwater"
            ),

            FishSeed(
                -1024,
                "Ikan Koi",
                "cat_koi",
                "freshwater"
            )
        )

        val query = snapshot.query.trim()

        val selectedCategory = categoryOptions
            .firstOrNull {
                it.second == snapshot.category
            }?.first
            ?: snapshot.category.replace("-", " ")

        return allFish.asSequence()

            .filter { fish ->

                query.isBlank() ||
                        fish.name.contains(
                            query,
                            ignoreCase = true
                        )
            }

            .filter { fish ->

                snapshot.water.isBlank() ||
                        fish.water == snapshot.water
            }

            .filter { fish ->

                selectedCategory.isBlank() ||
                        selectedCategory.equals(
                            "Ikan Hias",
                            ignoreCase = true
                        ) ||
                        fish.name.contains(
                            selectedCategory,
                            ignoreCase = true
                        )
            }

            // Katalog lokal tidak mempunyai data harga,
            // kota penjual, dan jenis kelamin.
            .filter {

                snapshot.sex.isBlank() &&
                        snapshot.city.isBlank() &&
                        snapshot.minPrice.isBlank() &&
                        snapshot.maxPrice.isBlank()
            }

            .map { fish ->

                Product(
                    id = fish.id,
                    name = fish.name,
                    price = 0L,
                    stock = 0,
                    imageUrl = "local:${fish.image}",
                    category = "Ikan Hias",
                    city = "Katalog jenis ikan",

                    water = when (fish.water) {
                        "saltwater" -> "Air Laut"
                        "brackish" -> "Air Payau"
                        else -> "Air Tawar"
                    },

                    sex = "",
                    views = 0,
                    isLocalCatalog = true
                )
            }

            .toList()
    }

    // =========================================================
    // API DAN PENGGABUNGAN KATALOG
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

        count.text = "Memuat katalog ikan..."

        executor.execute {

            try {

                val apiProducts = mutableListOf<Product>()

                var totalPages = 1

                var categories =
                    emptyList<Pair<String, String>>()

                var cities = emptyList<String>()

                var apiPage = 1

                do {

                    val endpoint =
                        "$BASE_URL/api/v1/products?page=$apiPage&per_page=12"

                    val connection =
                        URL(endpoint).openConnection()
                                as HttpURLConnection

                    val response = try {

                        connection.requestMethod = "GET"
                        connection.connectTimeout = 20000
                        connection.readTimeout = 20000

                        connection.setRequestProperty(
                            "Accept",
                            "application/json"
                        )

                        val responseCode = connection.responseCode

                        if (responseCode !in 200..299) {
                            throw Exception(
                                "Server memberikan kode $responseCode"
                            )
                        }

                        connection.inputStream
                            .bufferedReader()
                            .use {
                                it.readText()
                            }

                    } finally {
                        connection.disconnect()
                    }

                    val json = JSONObject(response)

                    val data = json.optJSONArray("data")
                        ?: JSONArray()

                    val meta = json.optJSONObject("meta")

                    if (apiPage == 1) {

                        totalPages = (
                                meta?.optInt("last_page", 1) ?: 1
                                ).coerceAtLeast(1)

                        val filters = json.optJSONObject("filters")

                        categories = parseCategories(
                            filters?.optJSONArray("categories")
                        )

                        cities = parseCities(
                            filters?.optJSONArray("cities")
                        )
                    }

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
                            fishObject?.optString(
                                "water_type",
                                ""
                            )
                        ) {
                            "freshwater" -> "Air Tawar"
                            "saltwater" -> "Air Laut"
                            "brackish" -> "Air Payau"
                            else -> ""
                        }

                        val sexValue = when (
                            fishObject?.optString(
                                "sex",
                                ""
                            )
                        ) {
                            "male" -> "Jantan"
                            "female" -> "Betina"
                            "pair" -> "Sepasang"
                            else -> ""
                        }

                        apiProducts.add(
                            Product(

                                id = item.optInt("id"),

                                name = item.optString(
                                    "name",
                                    "Produk"
                                ),

                                price = item.optDouble(
                                    "price",
                                    0.0
                                ).toLong(),

                                stock = item.optInt("stock"),

                                imageUrl = item.optString(
                                    "image_url",
                                    ""
                                ),

                                category = categoryObject
                                    ?.optString("name", "Produk")
                                    ?: "Produk",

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

                    apiPage++

                } while (apiPage <= totalPages)

                // KATALOG LOKAL
                val localProducts =
                    buildLocalFishCatalog(snapshot)

                // Hindari produk lokal dengan nama yang sama
                // dengan produk dari API.
                val apiNames = apiProducts.map {
                    it.name.trim().lowercase(Locale.ROOT)
                }.toSet()

                val uniqueLocalProducts =
                    localProducts.filter {
                        it.name.trim()
                            .lowercase(Locale.ROOT) !in apiNames
                    }

                val combinedProducts =
                    (apiProducts + uniqueLocalProducts)
                        .filter { product ->

                            // SEARCH
                            val queryMatch =
                                snapshot.query.isBlank() ||
                                        product.name.contains(
                                            snapshot.query,
                                            ignoreCase = true
                                        ) ||
                                        product.category.contains(
                                            snapshot.query,
                                            ignoreCase = true
                                        ) ||
                                        product.city.contains(
                                            snapshot.query,
                                            ignoreCase = true
                                        )

                            // FILTER TIPE AIR
                            val selectedWater = when (
                                snapshot.water
                            ) {
                                "freshwater" -> "Air Tawar"
                                "saltwater" -> "Air Laut"
                                "brackish" -> "Air Payau"
                                else -> ""
                            }

                            val waterMatch =
                                selectedWater.isBlank() ||
                                        product.water == selectedWater

                            // FILTER KATEGORI
                            val selectedCategory =
                                categoryOptions.firstOrNull {
                                    it.second == snapshot.category
                                }?.first
                                    ?: snapshot.category.replace(
                                        "-",
                                        " "
                                    )

                            val categoryMatch =
                                snapshot.category.isBlank() ||
                                        selectedCategory.equals(
                                            "Ikan Hias",
                                            ignoreCase = true
                                        ) ||
                                        product.category.contains(
                                            selectedCategory,
                                            ignoreCase = true
                                        ) ||
                                        product.name.contains(
                                            selectedCategory,
                                            ignoreCase = true
                                        )

                            // FILTER JENIS KELAMIN
                            val selectedSex = when (
                                snapshot.sex
                            ) {
                                "male" -> "Jantan"
                                "female" -> "Betina"
                                "pair" -> "Sepasang"
                                else -> ""
                            }

                            val sexMatch =
                                selectedSex.isBlank() ||
                                        product.sex == selectedSex

                            // FILTER KOTA
                            val cityMatch =
                                snapshot.city.isBlank() ||
                                        product.city.contains(
                                            snapshot.city,
                                            ignoreCase = true
                                        )

                            // FILTER HARGA
                            val min =
                                snapshot.minPrice.toLongOrNull()

                            val max =
                                snapshot.maxPrice.toLongOrNull()

                            val minMatch =
                                min == null ||
                                        product.price >= min

                            val maxMatch =
                                max == null ||
                                        product.price <= max

                            queryMatch &&
                                    waterMatch &&
                                    categoryMatch &&
                                    sexMatch &&
                                    cityMatch &&
                                    minMatch &&
                                    maxMatch
                        }

                // SORTING
                val sortedProducts = when (snapshot.sort) {

                    "popular" ->
                        combinedProducts.sortedByDescending {
                            it.views
                        }

                    "price_asc" ->
                        combinedProducts.sortedBy {
                            it.price
                        }

                    "price_desc" ->
                        combinedProducts.sortedByDescending {
                            it.price
                        }

                    else ->
                        combinedProducts.sortedByDescending {
                            it.id
                        }
                }

                // PAGINATION
                val pageSize = 12

                val calculatedLastPage =
                    (
                            (sortedProducts.size + pageSize - 1) /
                                    pageSize
                            ).coerceAtLeast(1)

                val safePage = snapshot.page.coerceIn(
                    1,
                    calculatedLastPage
                )

                val startIndex =
                    (safePage - 1) * pageSize

                val visibleProducts = sortedProducts
                    .drop(startIndex)
                    .take(pageSize)

                runOnUiThread {

                    if (currentRequest != requestId.get()) {
                        return@runOnUiThread
                    }

                    if (isFinishing || isDestroyed) {
                        return@runOnUiThread
                    }

                    page = safePage
                    lastPage = calculatedLastPage
                    totalProducts = sortedProducts.size

                    // PERBARUI KATEGORI DARI API
                    if (categories.isNotEmpty()) {

                        categoryOptions.clear()

                        categoryOptions.add(
                            "Semua Kategori" to ""
                        )

                        categoryOptions.addAll(categories)
                    }

                    // PERBARUI KOTA DARI API
                    if (cities.isNotEmpty()) {

                        cityOptions.clear()
                        cityOptions.addAll(cities)
                    }

                    updatePageTitles()

                    adapter.update(visibleProducts)

                    count.text =
                        "Menampilkan ${visibleProducts.size} dari " +
                                "$totalProducts produk tersedia"

                    updatePagination()

                    findViewById<TextView>(
                        R.id.tvProdukKosong
                    ).apply {

                        text =
                            "Produk tidak ditemukan. Coba ubah kata kunci atau filter."

                        visibility =
                            if (visibleProducts.isEmpty()) {
                                View.VISIBLE
                            } else {
                                View.GONE
                            }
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

                    // FALLBACK KATALOG LOKAL
                    val localProducts =
                        buildLocalFishCatalog(snapshot)

                    val pageSize = 12

                    val calculatedLastPage =
                        (
                                (localProducts.size + pageSize - 1) /
                                        pageSize
                                ).coerceAtLeast(1)

                    val safePage = snapshot.page.coerceIn(
                        1,
                        calculatedLastPage
                    )

                    val visibleProducts = localProducts
                        .drop((safePage - 1) * pageSize)
                        .take(pageSize)

                    page = safePage
                    lastPage = calculatedLastPage
                    totalProducts = localProducts.size

                    adapter.update(visibleProducts)

                    count.text =
                        "Menampilkan ${visibleProducts.size} dari " +
                                "${localProducts.size} jenis ikan lokal"

                    findViewById<TextView>(
                        R.id.tvProdukKosong
                    ).apply {

                        text =
                            "Tidak ada ikan yang cocok dengan pencarian atau filter."

                        visibility =
                            if (visibleProducts.isEmpty()) {
                                View.VISIBLE
                            } else {
                                View.GONE
                            }
                    }

                    updatePagination()

                    Toast.makeText(
                        this,
                        "Gagal memuat API. Katalog lokal tetap ditampilkan.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    // =========================================================
    // PARSING DATA API
    // =========================================================

    private fun parseCategories(
        array: JSONArray?
    ): List<Pair<String, String>> {

        if (array == null) return emptyList()

        val result = mutableListOf<Pair<String, String>>()

        for (i in 0 until array.length()) {

            val item = array.optJSONObject(i)
                ?: continue

            val name = item.optString("name", "")
            val slug = item.optString("slug", "")

            if (name.isNotBlank()) {
                result.add(name to slug)
            }
        }

        return result
    }

    private fun parseCities(
        array: JSONArray?
    ): List<String> {

        if (array == null) return emptyList()

        val result = mutableListOf<String>()

        for (i in 0 until array.length()) {

            val item = array.optString(i)

            if (item.isNotBlank()) {
                result.add(item)
            }
        }

        return result
    }

    // =========================================================
    // PAGINATION
    // =========================================================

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

                    setTypeface(
                        null,
                        Typeface.BOLD
                    )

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

        val selectedWaterName =
            waterOptions.firstOrNull {
                it.second == water
            }?.first ?: "Semua"

        val waterSpinner = addSpinner(
            "Tipe Air",
            waterOptions.map { it.first },
            selectedWaterName
        )

        val selectedSexName =
            sexOptions.firstOrNull {
                it.second == sex
            }?.first ?: "Semua"

        val sexSpinner = addSpinner(
            "Jenis Kelamin",
            sexOptions.map { it.first },
            selectedSexName
        )

        val cityLabels = mutableListOf("Semua Kota")
        cityLabels.addAll(cityOptions)

        val citySpinner = addSpinner(
            "Kota Penjual",
            cityLabels,
            if (city.isBlank()) {
                "Semua Kota"
            } else {
                city
            }
        )

        val selectedSortName =
            sortOptions.firstOrNull {
                it.second == sort
            }?.first ?: "Terbaru"

        val sortSpinner = addSpinner(
            "Urutkan",
            sortOptions.map { it.first },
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

                category = categoryOptions.firstOrNull {
                    it.first == selectedCategory
                }?.second ?: ""

                val selectedWater =
                    waterSpinner.selectedItem.toString()

                water = waterOptions.firstOrNull {
                    it.first == selectedWater
                }?.second ?: ""

                val selectedSex =
                    sexSpinner.selectedItem.toString()

                sex = sexOptions.firstOrNull {
                    it.first == selectedSex
                }?.second ?: ""

                val selectedCity =
                    citySpinner.selectedItem.toString()

                city = if (
                    selectedCity == "Semua Kota"
                ) {
                    ""
                } else {
                    selectedCity
                }

                val selectedSort =
                    sortSpinner.selectedItem.toString()

                sort = sortOptions.firstOrNull {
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
    // JUDUL HALAMAN
    // =========================================================

    private fun updatePageTitles() {

        val selectedCategoryName =
            categoryOptions.firstOrNull {
                it.second == category
            }?.first

        categoryName =
            selectedCategoryName ?: "Semua Kategori"

        sectionTitle.text = when {

            category.isNotBlank() ->
                categoryName

            water == "freshwater" ->
                "Air Tawar"

            water == "saltwater" ->
                "Air Laut"

            water == "brackish" ->
                "Air Payau"

            else ->
                "Semua Produk"
        }

        bannerTitle.text = when {

            water == "freshwater" ->
                "Ikan Air Tawar"

            water == "saltwater" ->
                "Ikan Air Laut"

            water == "brackish" ->
                "Ikan Air Payau"

            category.isNotBlank() ->
                categoryName

            else ->
                "Katalog"
        }

        findViewById<TextView>(
            R.id.btnFilterKategori
        ).text = "☷   Filter & Kategori Produk"
    }

    // =========================================================
    // THEME
    // =========================================================

    private fun toggleTheme() {
        GlobalNavbar.toggleTheme(this)
    }

    private fun applyTheme() {

        val pageBg = pageColor()

        findViewById<View>(
            R.id.katalogRoot
        ).setBackgroundColor(pageBg)

        findViewById<View>(
            R.id.katalogContent
        ).setBackgroundColor(pageBg)

        findViewById<View>(
            R.id.globalTopNav
        ).background = GradientDrawable().apply {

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

        (findViewById<View>(
            R.id.navHome
        ).parent as? View)?.setBackgroundColor(
            surfaceColor()
        )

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
            R.id.tvThemeLabel
        ).apply {

            text = if (isLight) {
                "Mode gelap"
            } else {
                "Mode terang"
            }

            setTextColor(textSecondary())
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
                0x77051120.toInt()
            }
        )

        GlobalNavbar.setup(this, "catalog")

        if (::adapter.isInitialized) {
            adapter.setTheme(isLight)
        }
    }

    // =========================================================
    // KEYBOARD DAN UTILITAS
    // =========================================================

    private fun hideKeyboard() {

        (getSystemService(
            INPUT_METHOD_SERVICE
        ) as InputMethodManager)
            .hideSoftInputFromWindow(
                search.windowToken,
                0
            )
    }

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

    override fun getItemCount(): Int =
        items.size

    override fun onBindViewHolder(
        holder: Holder,
        position: Int
    ) {

        val product = items[position]
        val context = holder.itemView.context

        val primary = if (isLight) {
            Color.rgb(20, 51, 93)
        } else {
            Color.WHITE
        }

        val secondary = if (isLight) {
            Color.rgb(100, 116, 139)
        } else {
            Color.rgb(170, 184, 204)
        }

        holder.category.text = product.category
        holder.name.text = product.name

        holder.price.text =
            if (product.isLocalCatalog) {
                "Katalog jenis ikan"
            } else {
                rupiah.format(product.price)
                    .replace(",00", "")
            }

        holder.city.text =
            if (product.isLocalCatalog) {
                "⌖ ${product.water}"
            } else {
                "⌖ ${product.city}"
            }

        holder.stock.text =
            if (product.isLocalCatalog) {
                "Foto koleksi"
            } else {
                "Stok ${product.stock}"
            }

        holder.name.setTextColor(primary)
        holder.city.setTextColor(secondary)
        holder.stock.setTextColor(secondary)

        holder.category.setTextColor(Color.WHITE)

        holder.price.setTextColor(
            if (isLight) {
                Color.rgb(0, 90, 157)
            } else {
                Color.rgb(96, 194, 230)
            }
        )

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

        // PRODUK LOKAL
        if (product.isLocalCatalog) {

            holder.favorite.visibility = View.GONE
            holder.cart.visibility = View.GONE
            holder.buy.visibility = View.GONE

            holder.itemView.setOnClickListener {

                AlertDialog.Builder(context)
                    .setTitle(product.name)
                    .setMessage(
                        "${product.water}\n\n" +
                                "Ini adalah entri katalog jenis ikan " +
                                "dari koleksi gambar aplikasi. " +
                                "Harga, stok, dan penjual tidak tersedia."
                    )
                    .setPositiveButton("Tutup", null)
                    .show()
            }

        } else {

            holder.favorite.visibility = View.VISIBLE
            holder.cart.visibility = View.VISIBLE
            holder.buy.visibility = View.VISIBLE

            holder.itemView.setOnClickListener(null)
        }

        // FAVORIT
        holder.favorite.text =
            if (
                FavoritesStore.contains(
                    context,
                    product.id
                )
            ) {
                "♥"
            } else {
                "♡"
            }

        holder.favorite.setOnClickListener {

            if (product.isLocalCatalog) {
                return@setOnClickListener
            }

            val favoriteItem = FavoritesStore.Item(
                id = product.id,
                name = product.name,
                price = product.price,
                imageUrl = product.imageUrl,
                category = product.category,
                city = product.city
            )

            val added = FavoritesStore.toggle(
                context,
                favoriteItem
            )

            holder.favorite.text =
                if (added) "♥" else "♡"

            Toast.makeText(
                context,
                if (added) {
                    "Ditambahkan ke produk favorit"
                } else {
                    "Dihapus dari produk favorit"
                },
                Toast.LENGTH_SHORT
            ).show()
        }

        // KERANJANG
        holder.cart.setOnClickListener {

            if (product.isLocalCatalog) {
                return@setOnClickListener
            }

            CartStore.add(
                context,
                CartStore.Item(
                    id = product.id,
                    name = product.name,
                    price = product.price,
                    imageUrl = product.imageUrl,
                    category = product.category,
                    city = product.city
                )
            )

            Toast.makeText(
                context,
                "${product.name} ditambahkan ke keranjang",
                Toast.LENGTH_SHORT
            ).show()
        }

        // BELI
        holder.buy.setOnClickListener {

            if (product.isLocalCatalog) {
                return@setOnClickListener
            }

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

    // =========================================================
    // LOAD GAMBAR
    // =========================================================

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

        // GAMBAR DARI DRAWABLE LOKAL
        if (imageUrl.startsWith("local:")) {

            val resourceName =
                imageUrl.removePrefix("local:")

            val aliases = when (resourceName) {

                "prod_jkan_kiper" ->
                    listOf(
                        "prod_jkan_kiper",
                        "product_ikan_kiper"
                    )

                "prod_zebra_danlo" ->
                    listOf(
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

                else ->
                    listOf(resourceName)
            }

            val resourceId =
                aliases.firstNotNullOfOrNull { candidate ->

                    imageView.resources.getIdentifier(
                        candidate,
                        "drawable",
                        imageView.context.packageName
                    ).takeIf {
                        it != 0
                    }
                } ?: 0

            if (resourceId != 0) {
                imageView.setImageResource(resourceId)
            }

            return
        }

        // CACHE GAMBAR
        val cached = imageCache.get(imageUrl)

        if (cached != null) {
            imageView.setImageBitmap(cached)
            return
        }

        // DOWNLOAD GAMBAR API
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

                    imageCache.put(
                        imageUrl,
                        bitmap
                    )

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

    // =========================================================
    // UPDATE DATA
    // =========================================================

    fun update(
        data: List<KatalogActivity.Product>
    ) {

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
