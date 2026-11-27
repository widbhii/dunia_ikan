package com.widya.duniaikan

import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

object GlobalNavbar {

    private const val PREF_THEME = "dunia_ikan_theme"
    private const val KEY_LIGHT = "light"

    private const val ACTIVE_CYAN = "#55C9ED"

    // =====================================================
    // HELPER DP
    // =====================================================

    private fun dp(activity: Activity, value: Int): Int {
        return (
                value * activity.resources.displayMetrics.density
                ).toInt()
    }

    // =====================================================
    // TEMA
    // =====================================================

    fun isLightTheme(activity: Activity): Boolean {
        return activity.getSharedPreferences(
            PREF_THEME,
            Activity.MODE_PRIVATE
        ).getBoolean(KEY_LIGHT, false)
    }

    fun setup(
        activity: Activity,
        currentPage: String
    ) {
        setupTop(activity, currentPage)
        setupBottom(activity, currentPage)
    }

    // =====================================================
    // NAVBAR ATAS
    // =====================================================

    private fun setupTop(
        activity: Activity,
        currentPage: String
    ) {

        val topNav = activity.findViewById<View>(
            R.id.globalTopNav
        ) ?: return

        val logo = topNav.findViewById<ImageView>(
            R.id.homeLogo
        )

        val search = topNav.findViewById<ImageView>(
            R.id.btnSearch
        )

        val theme = topNav.findViewById<ImageView>(
            R.id.btnTheme
        )

        val cart = topNav.findViewById<ImageView>(
            R.id.btnCart
        )

        val register = topNav.findViewById<TextView>(
            R.id.btnDaftarHeader
        )

        val menu = topNav.findViewById<ImageView>(
            R.id.btnMenu
        )

        val light = isLightTheme(activity)

        val foreground = if (light) {
            Color.rgb(38, 50, 74)
        } else {
            Color.WHITE
        }

        // BACKGROUND NAVBAR

        topNav.background = GradientDrawable().apply {

            setColor(
                if (light) {
                    Color.argb(218, 255, 255, 255)
                } else {
                    Color.argb(166, 7, 14, 27)
                }
            )

            setStroke(
                dp(activity, 1),
                if (light) {
                    Color.argb(95, 255, 255, 255)
                } else {
                    Color.argb(65, 255, 255, 255)
                }
            )
        }

        topNav.elevation = 0f

        // LOGO

        logo?.apply {

            setImageResource(
                if (light) {
                    R.drawable.brand_logo_dark
                } else {
                    R.drawable.brand_logo_white
                }
            )

            scaleType = ImageView.ScaleType.FIT_CENTER

            setOnClickListener {
                navigate(activity, "home", currentPage)
            }
        }

        // SEARCH

        search?.apply {

            setColorFilter(foreground)

            setOnClickListener {
                showSearchDialog(activity)
            }
        }

        // THEME

        theme?.apply {

            setImageResource(
                if (light) {
                    R.drawable.ic_moon
                } else {
                    R.drawable.ic_sun
                }
            )

            setColorFilter(foreground)

            setOnClickListener {
                toggleTheme(activity)
            }
        }

        // CART

        cart?.apply {

            setColorFilter(foreground)

            setOnClickListener {
                navigate(activity, "cart", currentPage)
            }
        }

        // DAFTAR

        register?.apply {

            text = "Daftar"
            isAllCaps = false
            gravity = Gravity.CENTER
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD

            setTextColor(Color.WHITE)

            setBackgroundResource(
                R.drawable.bg_global_register
            )

            setOnClickListener {
                navigate(activity, "register", currentPage)
            }
        }

        // MENU SIDEBAR

        menu?.apply {

            setColorFilter(foreground)

            setOnClickListener {

                DuniaIkanNavigation.showSidebar(
                    activity,
                    { isLightTheme(activity) },
                    { toggleTheme(activity) },
                    currentPage
                )
            }
        }
    }

    // =====================================================
    // DROPDOWN SEARCH GLOBAL
    // =====================================================

    private fun showSearchDialog(activity: Activity) {

        if (activity.isFinishing || activity.isDestroyed) {
            return
        }

        val light = isLightTheme(activity)

        val primary = if (light) {
            Color.rgb(25, 52, 85)
        } else {
            Color.WHITE
        }

        val secondary = if (light) {
            Color.rgb(145, 158, 175)
        } else {
            Color.rgb(170, 184, 204)
        }

        val surface = if (light) {
            Color.WHITE
        } else {
            Color.rgb(16, 35, 60)
        }

        val chipColor = if (light) {
            Color.rgb(241, 244, 249)
        } else {
            Color.rgb(31, 51, 78)
        }

        val borderColor = if (light) {
            Color.rgb(220, 230, 238)
        } else {
            Color.rgb(55, 77, 105)
        }

        fun localDp(value: Int): Int {
            return dp(activity, value)
        }

        fun rounded(
            color: Int,
            radius: Int,
            stroke: Int = Color.TRANSPARENT
        ): GradientDrawable {

            return GradientDrawable().apply {

                setColor(color)
                cornerRadius = localDp(radius).toFloat()

                if (stroke != Color.TRANSPARENT) {
                    setStroke(localDp(1), stroke)
                }
            }
        }

        val dialog = Dialog(activity)

        // =================================================
        // DATA KATEGORI
        // =================================================

        val categories = linkedMapOf(

            "JENIS IKAN" to listOf(
                "Cupang",
                "Channa",
                "Arwana",
                "Koi",
                "Mas Koki",
                "Louhan",
                "Discus",
                "Guppy",
                "Tetra",
                "Oscar & Bass",
                "Manfish",
                "Botia & Pleco",
                "Rainbowfish",
                "Ikan Badut",
                "Blue & Yellow Tang",
                "Ikan Air Payau"
            ),

            "ALAT & KEBUTUHAN" to listOf(
                "Filter Aquarium",
                "Tank Aquarium",
                "Pakan & Pelet",
                "Perawatan Air"
            ),

            "TUMBUHAN & HIASAN" to listOf(
                "Tanaman Hias",
                "Anubias",
                "Bucephalandra"
            )
        )

        // =================================================
        // BUKA KATALOG
        // =================================================

        fun openCatalog(keyword: String) {

            val query = keyword.trim()

            if (query.isBlank()) {

                Toast.makeText(
                    activity,
                    "Masukkan kata pencarian terlebih dahulu",
                    Toast.LENGTH_SHORT
                ).show()

                return
            }

            dialog.dismiss()

            val intent = Intent(
                activity,
                KatalogActivity::class.java
            ).apply {

                putExtra(
                    KatalogActivity.EXTRA_QUERY,
                    query
                )
            }

            activity.startActivity(intent)
        }

        // =================================================
        // ROOT DIALOG
        // =================================================

        val container = LinearLayout(activity).apply {

            orientation = LinearLayout.VERTICAL

            setPadding(
                localDp(20),
                localDp(20),
                localDp(20),
                localDp(18)
            )

            background = rounded(
                surface,
                22,
                borderColor
            )

            elevation = localDp(8).toFloat()
        }

        // =================================================
        // BAR PENCARIAN
        // =================================================

        val searchRow = LinearLayout(activity).apply {

            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val inputWrapper = LinearLayout(activity).apply {

            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL

            setPadding(
                localDp(12),
                0,
                localDp(10),
                0
            )

            background = rounded(
                if (light) {
                    Color.WHITE
                } else {
                    Color.rgb(9, 24, 43)
                },
                15,
                Color.rgb(110, 195, 218)
            )
        }

        val searchIcon = TextView(activity).apply {

            text = "⌕"
            textSize = 27f

            gravity = Gravity.CENTER

            setTextColor(
                Color.rgb(55, 130, 150)
            )
        }

        val input = EditText(activity).apply {

            hint = "Carikan, filter, aquascape, tanaman"

            textSize = 14f

            setSingleLine(true)

            imeOptions = EditorInfo.IME_ACTION_SEARCH

            setTextColor(primary)

            setHintTextColor(
                if (light) {
                    Color.rgb(155, 165, 178)
                } else {
                    Color.rgb(145, 160, 180)
                }
            )

            background = null

            setPadding(
                localDp(10),
                0,
                localDp(4),
                0
            )
        }

        inputWrapper.addView(
            searchIcon,
            LinearLayout.LayoutParams(
                localDp(34),
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        )

        inputWrapper.addView(
            input,
            LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.MATCH_PARENT,
                1f
            )
        )

        val searchButton = TextView(activity).apply {

            text = "Cari"
            textSize = 14f

            typeface = Typeface.DEFAULT_BOLD

            gravity = Gravity.CENTER

            setTextColor(Color.WHITE)

            background = rounded(
                Color.rgb(24, 55, 94),
                14
            )

            isClickable = true
            isFocusable = true

            setOnClickListener {
                openCatalog(input.text.toString())
            }
        }

        searchRow.addView(
            inputWrapper,
            LinearLayout.LayoutParams(
                0,
                localDp(58),
                1f
            ).apply {
                marginEnd = localDp(10)
            }
        )

        searchRow.addView(
            searchButton,
            LinearLayout.LayoutParams(
                localDp(88),
                localDp(58)
            )
        )

        container.addView(searchRow)

        // =================================================
        // AREA KATEGORI
        // =================================================

        val categoryArea = LinearLayout(activity).apply {

            orientation = LinearLayout.VERTICAL
        }

        val scrollView = ScrollView(activity).apply {

            isFillViewport = false

            overScrollMode = View.OVER_SCROLL_NEVER

            addView(
                categoryArea,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT
                )
            )
        }

        container.addView(
            scrollView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                localDp(430)
            ).apply {
                topMargin = localDp(12)
            }
        )

        // =================================================
        // CHIP KATEGORI
        // =================================================

        fun createChip(name: String): TextView {

            return TextView(activity).apply {

                text = name

                textSize = 13f

                gravity = Gravity.CENTER

                setTextColor(primary)

                setPadding(
                    localDp(15),
                    localDp(9),
                    localDp(15),
                    localDp(9)
                )

                background = rounded(
                    chipColor,
                    30
                )

                isClickable = true
                isFocusable = true

                setOnClickListener {
                    openCatalog(name)
                }
            }
        }

        // =================================================
        // CHIP WRAP OTOMATIS
        // =================================================

        fun addChipSection(
            sectionTitle: String,
            names: List<String>
        ) {

            if (names.isEmpty()) return

            val section = LinearLayout(activity).apply {

                orientation = LinearLayout.VERTICAL
            }

            val label = TextView(activity).apply {

                text = sectionTitle

                textSize = 11f

                typeface = Typeface.DEFAULT_BOLD

                setTextColor(secondary)

                setPadding(
                    localDp(8),
                    localDp(14),
                    0,
                    localDp(10)
                )
            }

            section.addView(label)

            val availableWidth =
                activity.resources.displayMetrics.widthPixels -
                        localDp(80)

            var currentRow = LinearLayout(activity).apply {

                orientation = LinearLayout.HORIZONTAL

                gravity = Gravity.CENTER_VERTICAL
            }

            var usedWidth = 0

            names.forEach { name ->

                val chip = createChip(name)

                chip.measure(
                    View.MeasureSpec.makeMeasureSpec(
                        0,
                        View.MeasureSpec.UNSPECIFIED
                    ),
                    View.MeasureSpec.makeMeasureSpec(
                        0,
                        View.MeasureSpec.UNSPECIFIED
                    )
                )

                val chipWidth = chip.measuredWidth + localDp(8)

                if (
                    usedWidth + chipWidth > availableWidth &&
                    currentRow.childCount > 0
                ) {

                    section.addView(
                        currentRow,
                        LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                    )

                    currentRow = LinearLayout(activity).apply {

                        orientation = LinearLayout.HORIZONTAL

                        gravity = Gravity.CENTER_VERTICAL
                    }

                    usedWidth = 0
                }

                currentRow.addView(
                    chip,
                    LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        localDp(42)
                    ).apply {

                        marginEnd = localDp(6)
                        bottomMargin = localDp(6)
                    }
                )

                usedWidth += chipWidth
            }

            if (currentRow.childCount > 0) {

                section.addView(
                    currentRow,
                    LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                )
            }

            categoryArea.addView(
                section,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )
        }

        // =================================================
        // FILTER KATEGORI SAAT MENGETIK
        // =================================================

        fun updateCategories(query: String) {

            categoryArea.removeAllViews()

            val keyword = query.trim()

            categories.forEach { (title, items) ->

                val filtered = if (keyword.isBlank()) {

                    items

                } else {

                    items.filter {
                        it.contains(
                            keyword,
                            ignoreCase = true
                        )
                    }
                }

                if (filtered.isNotEmpty()) {

                    addChipSection(
                        title,
                        filtered
                    )
                }
            }

            if (categoryArea.childCount == 0) {

                val empty = TextView(activity).apply {

                    text = "Kategori tidak ditemukan"

                    textSize = 13f

                    setTextColor(secondary)

                    gravity = Gravity.CENTER

                    setPadding(
                        0,
                        localDp(25),
                        0,
                        localDp(25)
                    )
                }

                categoryArea.addView(empty)
            }
        }

        updateCategories("")

        // =================================================
        // LISTENER INPUT
        // =================================================

        input.addTextChangedListener(
            object : android.text.TextWatcher {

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

                    updateCategories(
                        s?.toString() ?: ""
                    )
                }

                override fun afterTextChanged(
                    s: android.text.Editable?
                ) = Unit
            }
        )

        // =================================================
        // ENTER KEYBOARD
        // =================================================

        input.setOnEditorActionListener { _, actionId, _ ->

            if (
                actionId == EditorInfo.IME_ACTION_SEARCH ||
                actionId == EditorInfo.IME_ACTION_DONE
            ) {

                openCatalog(
                    input.text.toString()
                )

                true

            } else {
                false
            }
        }

        // =================================================
        // WRAPPER AGAR PANEL PUNYA MARGIN KIRI-KANAN
        // =================================================

        val dialogRoot = FrameLayout(activity).apply {

            setPadding(
                localDp(20),
                0,
                localDp(20),
                0
            )

            setBackgroundColor(Color.TRANSPARENT)

            addView(
                container,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT
                )
            )
        }

        dialog.setContentView(dialogRoot)

        dialog.setCancelable(true)
        dialog.setCanceledOnTouchOutside(true)

        dialog.show()

        dialog.window?.apply {

            setBackgroundDrawableResource(
                android.R.color.transparent
            )

            addFlags(
                WindowManager.LayoutParams.FLAG_DIM_BEHIND
            )

            setDimAmount(0.35f)

            setLayout(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT
            )

            attributes = attributes.apply {

                gravity = Gravity.TOP

                y = localDp(75)
            }

            setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
            )
        }

        // Fokus input tanpa memaksa keyboard langsung muncul

        input.post {

            if (dialog.isShowing) {
                input.requestFocus()
            }
        }
    }

    // =====================================================
    // NAVBAR BAWAH
    // =====================================================

    private data class NavItem(
        val containerId: Int,
        val indicatorId: Int,
        val iconId: Int,
        val labelId: Int,
        val destination: String
    )

    private fun setupBottom(
        activity: Activity,
        currentPage: String
    ) {

        val bottomNav = activity.findViewById<View>(
            R.id.bottomNav
        ) ?: return

        val light = isLightTheme(activity)

        val selectedColor = Color.parseColor(ACTIVE_CYAN)

        val normalColor = if (light) {
            Color.rgb(100, 116, 139)
        } else {
            Color.rgb(170, 184, 204)
        }

        // BACKGROUND NAVBAR BAWAH

        bottomNav.setBackgroundColor(
            if (light) {
                Color.WHITE
            } else {
                Color.rgb(8, 20, 38)
            }
        )

        val items = listOf(

            NavItem(
                R.id.navHome,
                R.id.indicatorHome,
                R.id.iconNavHome,
                R.id.labelNavHome,
                "home"
            ),

            NavItem(
                R.id.navCatalog,
                R.id.indicatorCatalog,
                R.id.iconNavCatalog,
                R.id.labelNavCatalog,
                "catalog"
            ),

            NavItem(
                R.id.navGuide,
                R.id.indicatorGuide,
                R.id.iconNavGuide,
                R.id.labelNavGuide,
                "guide"
            ),

            NavItem(
                R.id.navProfile,
                R.id.indicatorProfile,
                R.id.iconNavProfile,
                R.id.labelNavProfile,
                "profile"
            )
        )

        items.forEach { item ->

            val container = bottomNav.findViewById<View>(
                item.containerId
            ) ?: return@forEach

            val indicator = bottomNav.findViewById<View>(
                item.indicatorId
            )

            val icon = bottomNav.findViewById<ImageView>(
                item.iconId
            )

            val label = bottomNav.findViewById<TextView>(
                item.labelId
            )

            val selected = currentPage.equals(
                item.destination,
                ignoreCase = true
            )

            val color = if (selected) {
                selectedColor
            } else {
                normalColor
            }

            // INDIKATOR AKTIF

            indicator?.apply {

                visibility = if (selected) {
                    View.VISIBLE
                } else {
                    View.INVISIBLE
                }

                setBackgroundColor(selectedColor)
            }

            // WARNA ICON

            icon?.setColorFilter(color)

            // WARNA LABEL

            label?.apply {

                setTextColor(color)

                typeface = if (selected) {
                    Typeface.DEFAULT_BOLD
                } else {
                    Typeface.DEFAULT
                }
            }

            // KLIK MENU

            container.setOnClickListener {

                navigate(
                    activity,
                    item.destination,
                    currentPage
                )
            }
        }
    }

    // =====================================================
    // NAVIGASI
    // =====================================================

    private fun navigate(
        activity: Activity,
        destination: String,
        currentPage: String
    ) {

        if (
            destination.equals(
                currentPage,
                ignoreCase = true
            )
        ) {
            return
        }

        DuniaIkanNavigation.navigateTo(
            activity,
            destination,
            currentPage
        )
    }

    // =====================================================
    // GANTI TEMA
    // =====================================================

    fun toggleTheme(activity: Activity) {

        val prefs = activity.getSharedPreferences(
            PREF_THEME,
            Activity.MODE_PRIVATE
        )

        val currentLight = prefs.getBoolean(
            KEY_LIGHT,
            false
        )

        prefs.edit()
            .putBoolean(KEY_LIGHT, !currentLight)
            .apply()

        activity.recreate()
    }
}
