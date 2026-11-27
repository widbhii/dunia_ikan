package com.widya.duniaikan

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CommunityActivity : ComponentActivity() {

    private lateinit var page: LinearLayout
    private lateinit var feed: LinearLayout
    private lateinit var emptyState: LinearLayout
    private lateinit var input: EditText
    private lateinit var replyBar: TextView
    private lateinit var photoPreview: ImageView
    private lateinit var photoPreviewFrame: FrameLayout
    private lateinit var sendButton: TextView

    private val messages = mutableListOf<ChatMessage>()

    private var replyTarget: ChatMessage? = null
    private var selectedPhoto: Uri? = null
    private var lightTheme = true

    // PENGATURAN TEMA GLOBAL
    private val themePrefs by lazy {
        getSharedPreferences("dunia_ikan_theme", MODE_PRIVATE)
    }

    // PENYIMPANAN PESAN
    private val prefs by lazy {
        getSharedPreferences("dunia_ikan_community", MODE_PRIVATE)
    }

    // SESSION LOGIN
    private val session by lazy {
        getSharedPreferences("dunia_ikan_session", MODE_PRIVATE)
    }

    private data class ChatMessage(
        val id: Long,
        val sender: String,
        val body: String,
        val time: String,
        val photo: String? = null,
        val replyName: String? = null,
        val replyText: String? = null
    )

    private val pickPhoto =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                selectedPhoto = uri
                photoPreview.setImageURI(uri)
                photoPreviewFrame.visibility = View.VISIBLE
            }
        }

    // WARNA TEMA

    private val bg: Int
        get() = if (lightTheme) {
            Color.rgb(244, 249, 255)
        } else {
            Color.rgb(7, 11, 20)
        }

    private val card: Int
        get() = if (lightTheme) {
            Color.WHITE
        } else {
            Color.rgb(14, 20, 36)
        }

    private val ink: Int
        get() = if (lightTheme) {
            Color.rgb(20, 51, 93)
        } else {
            Color.WHITE
        }

    private val muted: Int
        get() = if (lightTheme) {
            Color.rgb(100, 116, 139)
        } else {
            Color.rgb(148, 163, 184)
        }

    private val blue: Int
        get() = if (lightTheme) {
            Color.rgb(0, 90, 157)
        } else {
            Color.rgb(96, 194, 230)
        }

    private val pale: Int
        get() = if (lightTheme) {
            Color.rgb(238, 246, 252)
        } else {
            Color.rgb(19, 34, 59)
        }

    // ON CREATE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        readGlobalTheme()

        loadMessages()
        buildScreen()
        renderMessages()
        setupBottomNavigation()

        applySystemBars()
    }

    // BACA TEMA GLOBAL

    private fun readGlobalTheme() {
        lightTheme = themePrefs.getBoolean("light", false)
    }

    // CEK TEMA SAAT KEMBALI KE HALAMAN

    override fun onResume() {
        super.onResume()

        val savedTheme = themePrefs.getBoolean("light", false)

        if (savedTheme != lightTheme) {
            lightTheme = savedTheme

            buildScreen()
            renderMessages()
            setupBottomNavigation()
            applySystemBars()
        }
    }

    // TERAPKAN WARNA STATUS BAR DAN NAVIGATION BAR

    private fun applySystemBars() {
        window.statusBarColor = Color.rgb(7, 48, 94)
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = 0
    }

    // GANTI TEMA DARI COMMUNITY

    private fun toggleTheme() {
        lightTheme = !lightTheme

        themePrefs.edit()
            .putBoolean("light", lightTheme)
            .apply()

        buildScreen()
        renderMessages()
        setupBottomNavigation()
        applySystemBars()
    }

    // BUILD SCREEN

    private fun buildScreen() {
        setContentView(R.layout.activity_community)

        page = findViewById(R.id.communityRoot)

        page.setBackgroundColor(bg)

        val hero = findViewById<FrameLayout>(R.id.communityHero)

        val workspace = findViewById<LinearLayout>(
            R.id.communityWorkspace
        )

        // HERO BANNER

        val heroImage = ImageView(this).apply {
            setImageResource(R.drawable.aquarium_poster_mobile)
            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = "Suasana akuarium Dunia Ikan"
        }

        hero.addView(
            heroImage,
            FrameLayout.LayoutParams(-1, -1)
        )

        hero.addView(
            View(this).apply {
                background = GradientDrawable(
                    GradientDrawable.Orientation.LEFT_RIGHT,
                    intArrayOf(
                        0xCC073366.toInt(),
                        0x990D5494.toInt(),
                        0x661486CC.toInt()
                    )
                )
            },
            FrameLayout.LayoutParams(-1, -1)
        )

        hero.addView(
            View(this).apply {
                background = GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    intArrayOf(
                        0x73062A54,
                        0x220E5A9E,
                        0xA6062D59.toInt()
                    )
                )
            },
            FrameLayout.LayoutParams(-1, -1)
        )

        // GLASS CONTAINER

        val glass = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL

            setPadding(
                dp(20),
                dp(18),
                dp(20),
                dp(18)
            )

            background = rounded(
                0x88206DB8.toInt(),
                24,
                0x66A1E1EF
            )
        }

        glass.addView(
            TextView(this).apply {
                text = "▣  OBROLAN KOMUNITAS"
                textSize = 11f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.rgb(232, 247, 255))

                background = rounded(
                    0x5560C2E6,
                    30,
                    0x77BAE6FD
                )

                setPadding(
                    dp(12),
                    dp(7),
                    dp(12),
                    dp(7)
                )
            },
            wrap()
        )

        glass.addView(
            TextView(this).apply {
                text = "Komunitas Dunia Ikan"
                textSize = 28f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.WHITE)

                setPadding(
                    0,
                    dp(13),
                    0,
                    dp(5)
                )

                letterSpacing = -0.025f
            }
        )

        glass.addView(
            TextView(this).apply {
                text =
                    "Diskusi, berbagi pengalaman, dan dapatkan tips seputar dunia ikan hias bersama sesama pecinta ikan."

                textSize = 13f
                setTextColor(Color.rgb(232, 247, 255))
                setLineSpacing(dp(3).toFloat(), 1f)
            }
        )

        // STATISTIK KOMUNITAS

        val stats = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(15), 0, 0)
        }

        stats.addView(
            statPill("♙  ${participantCount()}  Anggota"),
            LinearLayout.LayoutParams(
                0,
                dp(34),
                1f
            ).apply {
                marginEnd = dp(8)
            }
        )

        stats.addView(
            statPill("▤  ${messages.size}  Pesan"),
            LinearLayout.LayoutParams(
                0,
                dp(34),
                1f
            )
        )

        glass.addView(stats)

        // TOMBOL TEMA DI COMMUNITY

        val themeButton = TextView(this).apply {
            text = if (lightTheme) {
                "☾  Aktifkan Tema Gelap"
            } else {
                "☀  Aktifkan Tema Terang"
            }

            textSize = 11f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)

            gravity = Gravity.CENTER

            setPadding(
                dp(13),
                dp(9),
                dp(13),
                dp(9)
            )

            background = rounded(
                0x553B91C9,
                30,
                0x88B9E8FF.toInt()
            )

            isClickable = true
            isFocusable = true

            setOnClickListener {
                toggleTheme()
            }
        }

        glass.addView(
            themeButton,
            LinearLayout.LayoutParams(
                -2,
                -2
            ).apply {
                topMargin = dp(12)
            }
        )

        val menuButton = TextView(this).apply {
            text = "☰  Menu"
            textSize = 11f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(dp(13), dp(9), dp(13), dp(9))
            background = rounded(0x553B91C9, 30, 0x88B9E8FF.toInt())
            isClickable = true
            isFocusable = true
            setOnClickListener {
                DuniaIkanNavigation.showSidebar(
                    activity = this@CommunityActivity,
                    isLightTheme = { lightTheme },
                    toggleTheme = { toggleTheme() },
                    currentPage = "community"
                )
            }
        }
        glass.addView(
            menuButton,
            LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(8) }
        )

        val glassParams = FrameLayout.LayoutParams(
            -1,
            -2,
            Gravity.CENTER
        ).apply {
            setMargins(
                dp(18),
                dp(28),
                dp(18),
                dp(36)
            )
        }

        hero.addView(glass, glassParams)

        hero.addView(
            WaveView(),
            FrameLayout.LayoutParams(
                -1,
                dp(38),
                Gravity.BOTTOM
            )
        )

        // WORKSPACE

        workspace.background = rounded(
            card,
            25,
            if (lightTheme) {
                0xBBD7EAF7.toInt()
            } else {
                0xFF25334A.toInt()
            }
        )

        workspace.clipToOutline = true

        // HEADER RUANG OBROLAN

        val roomHeader = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL

            setPadding(
                dp(15),
                dp(13),
                dp(13),
                dp(13)
            )

            setBackgroundColor(card)
        }

        roomHeader.addView(
            TextView(this).apply {
                text = "▤"
                textSize = 22f
                gravity = Gravity.CENTER
                setTextColor(blue)

                background = rounded(
                    pale,
                    50,
                    0x6660C2E6
                )
            },
            LinearLayout.LayoutParams(
                dp(42),
                dp(42)
            )
        )

        val roomTexts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, dp(5), 0)
        }

        roomTexts.addView(
            TextView(this).apply {
                text = "Ruang Obrolan Komunitas"
                textSize = 14f
                setTypeface(null, Typeface.BOLD)
                setTextColor(ink)
            }
        )

        roomTexts.addView(
            TextView(this).apply {
                text =
                    "Diskusi ikan hias, tips perawatan, aquascape, dan jual beli"

                textSize = 10f
                setTextColor(muted)
                maxLines = 2
            }
        )

        roomHeader.addView(
            roomTexts,
            LinearLayout.LayoutParams(
                0,
                -2,
                1f
            )
        )

        // TOMBOL TANYA KIKO AI

        val kikoButton = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL

            setPadding(
                dp(5),
                dp(4),
                dp(10),
                dp(4)
            )

            background = rounded(
                pale,
                30,
                0x8860C2E6.toInt()
            )

            isClickable = true
            isFocusable = true

            setOnClickListener {
                startActivity(
                    Intent(
                        this@CommunityActivity,
                        KikoActivity::class.java
                    )
                )
            }
        }

        kikoButton.addView(
            ImageView(this).apply {
                setImageResource(R.drawable.kiko_avatar)
                scaleType = ImageView.ScaleType.FIT_CENTER
            },
            LinearLayout.LayoutParams(
                dp(29),
                dp(29)
            )
        )

        kikoButton.addView(
            TextView(this).apply {
                text = "Tanya Kiko AI"
                textSize = 10f
                setTypeface(null, Typeface.BOLD)
                setTextColor(ink)
                setPadding(dp(4), 0, 0, 0)
            }
        )

        roomHeader.addView(kikoButton)

        workspace.addView(roomHeader)
        workspace.addView(divider())

        // AREA PESAN

        val feedScroll = ScrollView(this).apply {
            isFillViewport = true
            overScrollMode = View.OVER_SCROLL_NEVER

            setBackgroundColor(
                if (lightTheme) {
                    Color.rgb(250, 253, 255)
                } else {
                    Color.rgb(11, 18, 32)
                }
            )
        }

        feed = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL

            setPadding(
                dp(15),
                dp(14),
                dp(15),
                dp(14)
            )
        }

        feedScroll.addView(feed)

        workspace.addView(
            feedScroll,
            LinearLayout.LayoutParams(
                -1,
                dp(400)
            )
        )

        workspace.addView(divider())

        // COMPOSER PESAN

        val composer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL

            setPadding(
                dp(13),
                dp(12),
                dp(13),
                dp(14)
            )

            setBackgroundColor(card)
        }

        // REPLY BAR

        replyBar = TextView(this).apply {
            visibility = View.GONE
            textSize = 11f
            setTextColor(blue)

            setPadding(
                dp(10),
                dp(8),
                dp(10),
                dp(8)
            )

            background = rounded(
                pale,
                12,
                0x5560C2E6
            )

            setOnClickListener {
                replyTarget = null
                visibility = View.GONE
            }
        }

        composer.addView(
            replyBar,
            LinearLayout.LayoutParams(
                -1,
                -2
            ).apply {
                bottomMargin = dp(8)
            }
        )

        // PHOTO PREVIEW

        photoPreviewFrame = FrameLayout(this).apply {
            visibility = View.GONE
        }

        photoPreview = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP

            background = rounded(
                pale,
                12,
                0x5560C2E6
            )
        }

        photoPreviewFrame.addView(
            photoPreview,
            FrameLayout.LayoutParams(
                dp(84),
                dp(70)
            )
        )

        photoPreviewFrame.addView(
            TextView(this).apply {
                text = "×"
                textSize = 18f
                gravity = Gravity.CENTER
                setTextColor(Color.WHITE)

                background = rounded(
                    Color.rgb(30, 41, 59),
                    30
                )

                setOnClickListener {
                    selectedPhoto = null
                    photoPreviewFrame.visibility = View.GONE
                }
            },
            FrameLayout.LayoutParams(
                dp(23),
                dp(23),
                Gravity.TOP or Gravity.END
            )
        )

        composer.addView(
            photoPreviewFrame,
            LinearLayout.LayoutParams(
                -1,
                dp(76)
            ).apply {
                bottomMargin = dp(8)
            }
        )

        // INPUT ROW

        val inputRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL

            setPadding(
                dp(5),
                dp(5),
                dp(5),
                dp(5)
            )

            background = rounded(
                if (lightTheme) {
                    Color.rgb(244, 249, 255)
                } else {
                    Color.rgb(19, 29, 51)
                },
                40,
                if (lightTheme) {
                    0xCCB9DFF2.toInt()
                } else {
                    0xFF334155.toInt()
                }
            )
        }

        // TOMBOL TAMBAH FOTO

        inputRow.addView(
            TextView(this).apply {
                text = "+"
                textSize = 24f
                gravity = Gravity.CENTER
                setTextColor(blue)

                background = rounded(
                    card,
                    40,
                    0x66B9DFF2
                )

                setOnClickListener {
                    pickPhoto.launch("image/*")
                }
            },
            LinearLayout.LayoutParams(
                dp(40),
                dp(40)
            )
        )

        // INPUT PESAN

        input = EditText(this).apply {
            hint = "Tulis pesan di sini..."
            textSize = 13f
            setTextColor(ink)
            setHintTextColor(muted)
            background = null

            maxLines = 3
            minHeight = dp(40)

            setPadding(
                dp(10),
                dp(7),
                dp(5),
                dp(7)
            )

            filters = arrayOf(
                android.text.InputFilter.LengthFilter(600)
            )
        }

        inputRow.addView(
            input,
            LinearLayout.LayoutParams(
                0,
                -2,
                1f
            )
        )

        // TOMBOL KIRIM

        sendButton = TextView(this).apply {
            text = "➤"
            textSize = 19f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)

            background = rounded(
                blue,
                40
            )

            setOnClickListener {
                sendMessage()
            }
        }

        inputRow.addView(
            sendButton,
            LinearLayout.LayoutParams(
                dp(40),
                dp(40)
            )
        )

        composer.addView(inputRow)
        workspace.addView(composer)
    }

    // NAVBAR BAWAH

    private fun setupBottomNavigation() {

        val bottomNav = findViewById<LinearLayout>(
            R.id.bottomNav
        ) ?: return

        val activeColor = if (lightTheme) Color.rgb(0, 119, 182) else Color.rgb(85, 201, 237)
        val inactiveColor = if (lightTheme) Color.rgb(100, 116, 139) else Color.rgb(170, 184, 204)

        bottomNav.setBackgroundColor(
            if (lightTheme) Color.WHITE else Color.rgb(16, 35, 68)
        )

        val navItems = listOf(
            Triple(
                R.id.navHome,
                R.id.iconNavHome,
                R.id.labelNavHome
            ),
            Triple(
                R.id.navCatalog,
                R.id.iconNavCatalog,
                R.id.labelNavCatalog
            ),
            Triple(
                R.id.navGuide,
                R.id.iconNavGuide,
                R.id.labelNavGuide
            ),
            Triple(
                R.id.navProfile,
                R.id.iconNavProfile,
                R.id.labelNavProfile
            )
        )

        val indicators = listOf(
            R.id.indicatorHome,
            R.id.indicatorCatalog,
            R.id.indicatorGuide,
            R.id.indicatorProfile
        )

        navItems.forEachIndexed { index, item ->

            val container = bottomNav.findViewById<View>(
                item.first
            )

            val icon = bottomNav.findViewById<TextView>(
                item.second
            )

            val label = bottomNav.findViewById<TextView>(
                item.third
            )

            val indicator = bottomNav.findViewById<View>(
                indicators[index]
            )

            icon.setTextColor(inactiveColor)
            label.setTextColor(inactiveColor)
            indicator.visibility = View.INVISIBLE

            indicator.setBackgroundColor(activeColor)

            container.setOnClickListener {

                val destination = when (index) {
                    0 -> MainActivity::class.java
                    1 -> KatalogActivity::class.java
                    2 -> PanduanActivity::class.java
                    3 -> LoginActivity::class.java
                    else -> null
                }

                if (destination != null) {
                    startActivity(
                        Intent(
                            this@CommunityActivity,
                            destination
                        )
                    )
                }
            }
        }
    }

    // RENDER PESAN

    private fun renderMessages() {
        feed.removeAllViews()

        if (messages.isEmpty()) {

            emptyState = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER

                setPadding(
                    dp(12),
                    dp(22),
                    dp(12),
                    dp(22)
                )
            }

            emptyState.addView(
                TextView(this).apply {
                    text = "🐟"
                    textSize = 52f
                    gravity = Gravity.CENTER
                }
            )

            emptyState.addView(
                TextView(this).apply {
                    text = "Belum ada diskusi nih!"
                    textSize = 16f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(ink)
                    gravity = Gravity.CENTER

                    setPadding(
                        0,
                        dp(9),
                        0,
                        dp(5)
                    )
                }
            )

            emptyState.addView(
                TextView(this).apply {
                    text =
                        "Mulai percakapan pertama dengan memilih topik di bawah atau tulis pesan langsung."

                    textSize = 12f
                    setTextColor(muted)
                    gravity = Gravity.CENTER
                }
            )

            val prompts = listOf(
                "Rekomendasi ikan pemula" to
                        "Halo teman-teman! Ada rekomendasi jenis ikan hias yang cantik dan tahan banting buat pemula?",

                "Tips perawatan & filter" to
                        "Ada rekomendasi filter atau rutinitas ganti air untuk akuarium 60cm biar air tetap jernih?",

                "Inspirasi aquascape" to
                        "Tanaman aquascape apa yang paling mudah dirawat tanpa CO2 tabung?",

                "Tanya stok & jual beli" to
                        "Ada penangkar atau toko di sini yang sedang ready stok Cupang Halfmoon atau Guppy indukan?"
            )

            val chips = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(0, dp(12), 0, 0)
            }

            prompts.forEach { (label, text) ->

                val chip = TextView(this).apply {
                    this.text = label
                    textSize = 11f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(ink)
                    gravity = Gravity.CENTER

                    setPadding(
                        dp(12),
                        dp(9),
                        dp(12),
                        dp(9)
                    )

                    background = rounded(
                        card,
                        30,
                        if (lightTheme) {
                            0xCCB9DFF2.toInt()
                        } else {
                            0xFF334155.toInt()
                        }
                    )

                    setOnClickListener {
                        if (!isLoggedIn()) {
                            Toast.makeText(
                                this@CommunityActivity,
                                "Masuk dulu untuk ikut mengirim pesan.",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            input.setText(text)
                            input.setSelection(input.text.length)
                        }
                    }
                }

                chips.addView(
                    chip,
                    LinearLayout.LayoutParams(
                        -1,
                        -2
                    ).apply {
                        bottomMargin = dp(7)
                    }
                )
            }

            emptyState.addView(chips)

            feed.addView(
                emptyState,
                LinearLayout.LayoutParams(
                    -1,
                    -1
                )
            )

            return
        }

        // DAFTAR PESAN

        messages.forEach { message ->

            val mine = message.sender == currentSender()

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.TOP

                setPadding(
                    0,
                    0,
                    0,
                    dp(12)
                )
            }

            if (mine) {
                row.gravity = Gravity.TOP or Gravity.END
            }

            if (!mine) {
                val avatar = avatarView(message.sender)

                row.addView(
                    avatar,
                    LinearLayout.LayoutParams(
                        dp(32),
                        dp(32)
                    ).apply {
                        marginEnd = dp(8)
                    }
                )
            }

            val bubbleColumn = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL

                gravity = if (mine) {
                    Gravity.END
                } else {
                    Gravity.START
                }
            }

            // META PESAN

            val meta = TextView(this).apply {
                text = (if (mine) "Kamu" else message.sender) +
                        "  ·  " + message.time

                textSize = 10f
                setTypeface(null, Typeface.BOLD)
                setTextColor(muted)

                setPadding(
                    dp(3),
                    0,
                    dp(3),
                    dp(4)
                )
            }

            bubbleColumn.addView(meta)

            // BUBBLE PESAN

            val bubble = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL

                setPadding(
                    dp(13),
                    dp(10),
                    dp(13),
                    dp(10)
                )

                background = rounded(
                    if (mine) blue else pale,
                    18
                )
            }

            // BALASAN

            if (message.replyText != null) {

                bubble.addView(
                    TextView(this).apply {
                        text =
                            "${message.replyName}: ${message.replyText}"

                        textSize = 10f

                        setTextColor(
                            if (mine) {
                                0xFFDDF4FF.toInt()
                            } else {
                                muted
                            }
                        )

                        setPadding(
                            0,
                            0,
                            0,
                            dp(5)
                        )
                    }
                )
            }

            // FOTO PESAN

            if (!message.photo.isNullOrBlank()) {

                try {
                    val photoView = ImageView(this).apply {
                        setImageURI(
                            Uri.parse(message.photo)
                        )

                        scaleType = ImageView.ScaleType.CENTER_CROP

                        background = rounded(
                            pale,
                            12
                        )
                    }

                    bubble.addView(
                        photoView,
                        LinearLayout.LayoutParams(
                            dp(190),
                            dp(140)
                        ).apply {
                            bottomMargin = dp(6)
                        }
                    )

                } catch (_: Exception) {
                }
            }

            // TEKS PESAN

            bubble.addView(
                TextView(this).apply {
                    text = message.body
                    textSize = 13f

                    setTextColor(
                        if (mine) {
                            Color.WHITE
                        } else {
                            ink
                        }
                    )
                }
            )

            bubbleColumn.addView(bubble)

            // ACTION PESAN

            val actions = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL

                gravity = if (mine) {
                    Gravity.END
                } else {
                    Gravity.START
                }
            }

            // TOMBOL BALAS

            val reply = TextView(this).apply {
                text = "Balas"
                textSize = 10f
                setTextColor(blue)

                setPadding(
                    dp(5),
                    dp(5),
                    dp(10),
                    dp(3)
                )

                setOnClickListener {
                    replyTarget = message

                    replyBar.text =
                        "Membalas ${message.sender}: ${message.body.take(70)}   ×"

                    replyBar.visibility = View.VISIBLE
                    input.requestFocus()
                }
            }

            actions.addView(reply)

            // TOMBOL HAPUS

            val delete = TextView(this).apply {
                text = "Hapus"
                textSize = 10f
                setTextColor(Color.rgb(220, 70, 85))

                setPadding(
                    dp(5),
                    dp(5),
                    dp(5),
                    dp(3)
                )

                setOnClickListener {
                    messages.remove(message)
                    saveMessages()
                    renderMessages()
                }
            }

            if (mine) {
                actions.addView(delete)
            }

            bubbleColumn.addView(actions)

            row.addView(
                bubbleColumn,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    -2
                ).apply {
                    weight = 0f
                }
            )

            if (mine) {
                row.addView(
                    avatarView(message.sender),
                    LinearLayout.LayoutParams(
                        dp(32),
                        dp(32)
                    ).apply {
                        marginStart = dp(8)
                    }
                )
            }

            feed.addView(
                row,
                LinearLayout.LayoutParams(
                    -1,
                    -2
                )
            )
        }
    }

    // AVATAR PENGGUNA

    private fun avatarView(name: String): TextView =
        TextView(this).apply {

            text = name.firstOrNull()
                ?.uppercaseChar()
                ?.toString() ?: "U"

            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setTextColor(blue)

            background = rounded(
                if (lightTheme) {
                    Color.rgb(220, 239, 251)
                } else {
                    Color.rgb(18, 38, 69)
                },
                50,
                0x6660C2E6
            )
        }

    // KIRIM PESAN

    private fun sendMessage() {

        val text = input.text.toString().trim()

        if (text.isEmpty() && selectedPhoto == null) {
            input.error = "Tulis pesan atau pilih foto dulu"
            return
        }

        if (!isLoggedIn()) {
            Toast.makeText(
                this,
                "Silakan login terlebih dahulu untuk berdiskusi.",
                Toast.LENGTH_LONG
            ).show()

            startActivity(
                Intent(
                    this,
                    LoginActivity::class.java
                )
            )

            return
        }

        val reply = replyTarget
        val photoText = selectedPhoto?.toString()

        val message = ChatMessage(
            id = System.currentTimeMillis(),
            sender = currentSender(),
            body = text,
            time = SimpleDateFormat(
                "HH:mm",
                Locale.getDefault()
            ).format(Date()),
            photo = photoText,
            replyName = reply?.sender,
            replyText = reply?.body?.take(70)
        )

        messages.add(message)

        saveMessages()

        input.text.clear()

        selectedPhoto = null
        photoPreviewFrame.visibility = View.GONE

        replyTarget = null
        replyBar.visibility = View.GONE

        renderMessages()
    }

    // STATUS LOGIN

    private fun isLoggedIn(): Boolean {
        return session.getBoolean(
            "is_logged_in",
            false
        )
    }

    // NAMA PENGGUNA

    private fun currentSender(): String {

        val email = session.getString(
            "user_email",
            ""
        ) ?: ""

        return email.substringBefore("@")
            .ifBlank { "Pengguna" }
    }

    // JUMLAH ANGGOTA

    private fun participantCount(): Int {
        return messages
            .map { it.sender }
            .distinct()
            .size
    }

    // LOAD PESAN

    private fun loadMessages() {

        messages.clear()

        val raw = prefs.getString(
            "messages",
            "[]"
        ) ?: "[]"

        try {

            val arr = org.json.JSONArray(raw)

            for (i in 0 until arr.length()) {

                val o = arr.getJSONObject(i)

                messages.add(
                    ChatMessage(
                        id = o.optLong("id", 0L),
                        sender = o.optString("sender"),
                        body = o.optString("message"),
                        time = o.optString("time"),
                        photo = o.optString("photo")
                            .ifBlank { null },
                        replyName = o.optString("replyName")
                            .ifBlank { null },
                        replyText = o.optString("replyText")
                            .ifBlank { null }
                    )
                )
            }

        } catch (_: Exception) {
            messages.clear()
        }
    }

    // SIMPAN PESAN

    private fun saveMessages() {

        val arr = org.json.JSONArray()

        messages.forEach { m ->

            val o = org.json.JSONObject()

            o.put("id", m.id)
            o.put("sender", m.sender)
            o.put("message", m.body)
            o.put("time", m.time)
            o.put("photo", m.photo ?: "")
            o.put("replyName", m.replyName ?: "")
            o.put("replyText", m.replyText ?: "")

            arr.put(o)
        }

        prefs.edit()
            .putString("messages", arr.toString())
            .apply()
    }

    // STATISTIK PILL

    private fun statPill(textValue: String) =
        TextView(this).apply {

            text = textValue
            textSize = 10f
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)

            background = rounded(
                0x6609386B,
                30,
                0x66A1E1EF
            )
        }

    // DIVIDER

    private fun divider(): View =
        View(this).apply {

            setBackgroundColor(
                if (lightTheme) {
                    Color.rgb(235, 241, 247)
                } else {
                    Color.rgb(35, 48, 68)
                }
            )

            layoutParams = LinearLayout.LayoutParams(
                -1,
                dp(1)
            )
        }

    // ROUNDED BACKGROUND

    private fun rounded(
        color: Int,
        radius: Int,
        stroke: Int? = null
    ): GradientDrawable =
        GradientDrawable().apply {

            setColor(color)
            cornerRadius = dp(radius).toFloat()

            if (stroke != null) {
                setStroke(
                    dp(1),
                    stroke
                )
            }
        }

    // WRAP CONTENT

    private fun wrap() =
        LinearLayout.LayoutParams(
            -2,
            -2
        )

    // DP CONVERTER

    private fun dp(v: Int): Int {
        return (
                v * resources.displayMetrics.density
                ).toInt()
    }

    // WAVE VIEW

    private inner class WaveView :
        View(this@CommunityActivity) {

        private val paint =
            android.graphics.Paint(
                android.graphics.Paint.ANTI_ALIAS_FLAG
            ).apply {
                color = bg
                style = android.graphics.Paint.Style.FILL
            }

        private val path = android.graphics.Path()

        override fun onDraw(
            canvas: android.graphics.Canvas
        ) {
            super.onDraw(canvas)

            val w = width.toFloat()
            val h = height.toFloat()

            path.reset()

            path.moveTo(
                0f,
                h * .42f
            )

            path.cubicTo(
                w * .22f,
                h * .05f,
                w * .35f,
                h * .95f,
                w * .55f,
                h * .52f
            )

            path.cubicTo(
                w * .72f,
                h * .16f,
                w * .84f,
                h * .22f,
                w,
                h * .48f
            )

            path.lineTo(w, h)
            path.lineTo(0f, h)
            path.close()

            canvas.drawPath(
                path,
                paint
            )
        }
    }
}
