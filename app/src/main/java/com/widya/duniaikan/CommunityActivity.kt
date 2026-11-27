package com.widya.duniaikan

import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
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

    private val messages = mutableListOf<ChatMessage>()

    private var replyTarget: ChatMessage? = null
    private var selectedPhoto: Uri? = null
    private var lightTheme = false

    private val themePrefs by lazy {
        getSharedPreferences("dunia_ikan_theme", MODE_PRIVATE)
    }

    private val prefs by lazy {
        getSharedPreferences("dunia_ikan_community", MODE_PRIVATE)
    }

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

            if (uri != null &&
                ::photoPreview.isInitialized &&
                ::photoPreviewFrame.isInitialized
            ) {
                selectedPhoto = uri

                try {
                    photoPreview.setImageURI(uri)
                    photoPreviewFrame.visibility = View.VISIBLE
                } catch (_: Exception) {
                    selectedPhoto = null

                    Toast.makeText(
                        this,
                        "Foto tidak dapat dibuka.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

    // =====================================================
    // WARNA TEMA
    // =====================================================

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

    // =====================================================
    // LIFECYCLE
    // =====================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        readGlobalTheme()
        loadMessages()
        buildScreen()
        renderMessages()

        GlobalNavbar.setup(this, "community")
        applySystemBars()
    }

    private fun readGlobalTheme() {
        lightTheme = themePrefs.getBoolean("light", false)
    }

    override fun onResume() {
        super.onResume()

        val savedTheme = themePrefs.getBoolean("light", false)

        if (savedTheme != lightTheme) {
            lightTheme = savedTheme
            refreshScreen()
        } else {
            GlobalNavbar.setup(this, "community")
        }
    }

    private fun refreshScreen() {
        buildScreen()
        renderMessages()

        GlobalNavbar.setup(this, "community")
        applySystemBars()
    }

    private fun applySystemBars() {
        window.statusBarColor = Color.rgb(7, 48, 94)
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = 0
    }

    // =====================================================
    // BUILD SCREEN
    // =====================================================

    private fun buildScreen() {

        setContentView(R.layout.activity_community)

        page = findViewById(R.id.communityRoot)
        page.setBackgroundColor(bg)

        val hero = findViewById<FrameLayout>(R.id.communityHero)
        val workspace = findViewById<LinearLayout>(R.id.communityWorkspace)

        hero.removeAllViews()
        workspace.removeAllViews()

        // HERO IMAGE

        hero.addView(
            ImageView(this).apply {
                setImageResource(R.drawable.aquarium_poster_mobile)
                scaleType = ImageView.ScaleType.CENTER_CROP
                contentDescription = "Suasana akuarium Dunia Ikan"
            },
            FrameLayout.LayoutParams(-1, -1)
        )

        // HERO OVERLAY

        hero.addView(
            View(this).apply {
                background = GradientDrawable(
                    GradientDrawable.Orientation.LEFT_RIGHT,
                    intArrayOf(
                        0xCC073366.toInt(),
                        0x990D5494.toInt(),
                        0x661486CC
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
                        0x73062A54.toInt(),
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

        // BADGE KOMUNITAS

        val communityBadge = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL

            setPadding(
                dp(12),
                dp(7),
                dp(14),
                dp(7)
            )

            background = rounded(
                0x5560C2E6,
                30,
                0x77BAE6FD
            )
        }

        communityBadge.addView(
            VectorIconView(IconType.BADGE, Color.WHITE),
            LinearLayout.LayoutParams(
                dp(15),
                dp(15)
            ).apply {
                marginEnd = dp(6)
            }
        )

        communityBadge.addView(
            TextView(this).apply {
                text = "OBROLAN KOMUNITAS"
                textSize = 11f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.rgb(232, 247, 255))
            }
        )

        glass.addView(communityBadge, wrap())

        // JUDUL HERO

        glass.addView(
            TextView(this).apply {
                text = "Komunitas Dunia Ikan"
                textSize = 28f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.WHITE)
                letterSpacing = -0.025f

                setPadding(
                    0,
                    dp(13),
                    0,
                    dp(5)
                )
            }
        )

        // DESKRIPSI HERO

        glass.addView(
            TextView(this).apply {
                text = "Diskusi, berbagi pengalaman, dan dapatkan tips seputar dunia ikan hias bersama sesama pecinta ikan."
                textSize = 13f
                setTextColor(Color.rgb(232, 247, 255))
                setLineSpacing(dp(3).toFloat(), 1f)
            }
        )

        // STATISTIK

        val stats = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL

            setPadding(
                0,
                dp(15),
                0,
                0
            )
        }

        stats.addView(
            iconStatPill(
                IconType.PEOPLE,
                "${participantCount()}  Anggota"
            ),
            LinearLayout.LayoutParams(0, dp(34), 1f).apply {
                marginEnd = dp(8)
            }
        )

        stats.addView(
            iconStatPill(
                IconType.MESSAGE,
                "${messages.size}  Pesan"
            ),
            LinearLayout.LayoutParams(0, dp(34), 1f)
        )

        glass.addView(stats)

        hero.addView(
            glass,
            FrameLayout.LayoutParams(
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
        )

        // GELOMBANG HERO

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
            VectorIconView(IconType.ROOM, blue).apply {
                background = rounded(
                    pale,
                    50,
                    0x6660C2E6
                )

                setPadding(
                    dp(10),
                    dp(10),
                    dp(10),
                    dp(10)
                )
            },
            LinearLayout.LayoutParams(
                dp(42),
                dp(42)
            )
        )

        val roomTexts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL

            setPadding(
                dp(10),
                0,
                dp(5),
                0
            )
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
                text = "Diskusi ikan hias, tips perawatan, aquascape, dan jual beli"
                textSize = 10f
                setTextColor(muted)
                maxLines = 2
            }
        )

        roomHeader.addView(
            roomTexts,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        // KIKO AI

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

        // COMPOSER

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
            LinearLayout.LayoutParams(-1, -2).apply {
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
                    photoPreview.setImageDrawable(null)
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
            VectorIconView(IconType.PHOTO, blue).apply {
                background = rounded(
                    card,
                    40,
                    0x66B9DFF2
                )

                setPadding(
                    dp(10),
                    dp(10),
                    dp(10),
                    dp(10)
                )

                contentDescription = "Tambah foto"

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

        val sendButton = VectorIconView(
            IconType.SEND,
            Color.WHITE
        ).apply {
            background = rounded(blue, 40)
            contentDescription = "Kirim pesan"

            setPadding(
                dp(10),
                dp(10),
                dp(10),
                dp(10)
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

    // =====================================================
    // RENDER PESAN
    // =====================================================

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

            // ILUSTRASI IKAN VECTOR

            emptyState.addView(
                VectorIconView(
                    IconType.FISH,
                    blue
                ).apply {
                    contentDescription = "Ilustrasi ikan"
                },
                LinearLayout.LayoutParams(
                    dp(100),
                    dp(76)
                ).apply {
                    bottomMargin = dp(5)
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
                    text = "Mulai percakapan pertama dengan memilih topik di bawah atau tulis pesan langsung."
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

                setPadding(
                    0,
                    dp(12),
                    0,
                    0
                )
            }

            prompts.forEach { (label, messageText) ->

                val chip = TextView(this).apply {
                    text = label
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
                            input.setText(messageText)
                            input.setSelection(input.text.length)
                        }
                    }
                }

                chips.addView(
                    chip,
                    LinearLayout.LayoutParams(-1, -2).apply {
                        bottomMargin = dp(7)
                    }
                )
            }

            emptyState.addView(chips)

            feed.addView(
                emptyState,
                LinearLayout.LayoutParams(-1, -1)
            )

            return
        }

        // DAFTAR PESAN

        messages.forEach { message ->

            val mine = message.sender == currentSender()

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL

                gravity = if (mine) {
                    Gravity.TOP or Gravity.END
                } else {
                    Gravity.TOP
                }

                setPadding(
                    0,
                    0,
                    0,
                    dp(12)
                )
            }

            if (!mine) {
                row.addView(
                    avatarView(message.sender),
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

            bubbleColumn.addView(
                TextView(this).apply {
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
            )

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

            if (message.replyText != null) {
                bubble.addView(
                    TextView(this).apply {
                        text = "${message.replyName}: ${message.replyText}"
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

            if (!message.photo.isNullOrBlank()) {
                try {
                    val photoView = ImageView(this).apply {
                        setImageURI(Uri.parse(message.photo))
                        scaleType = ImageView.ScaleType.CENTER_CROP
                        background = rounded(pale, 12)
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
                    // Pesan tetap tampil jika foto gagal dibuka.
                }
            }

            bubble.addView(
                TextView(this).apply {
                    text = message.body
                    textSize = 13f
                    setTextColor(
                        if (mine) Color.WHITE else ink
                    )
                }
            )

            bubbleColumn.addView(bubble)

            // AKSI PESAN

            val actions = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL

                gravity = if (mine) {
                    Gravity.END
                } else {
                    Gravity.START
                }
            }

            actions.addView(
                TextView(this).apply {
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
            )

            if (mine) {
                actions.addView(
                    TextView(this).apply {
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
                )
            }

            bubbleColumn.addView(actions)

            row.addView(
                bubbleColumn,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    -2
                )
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
                LinearLayout.LayoutParams(-1, -2)
            )
        }
    }

    // =====================================================
    // VECTOR ICON VIEW
    // =====================================================

    private object IconType {
        const val BADGE = 1
        const val PEOPLE = 2
        const val MESSAGE = 3
        const val ROOM = 4
        const val FISH = 5
        const val PHOTO = 6
        const val SEND = 7
    }

    private inner class VectorIconView(
        private val iconType: Int,
        private val iconColor: Int
    ) : View(this@CommunityActivity) {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = iconColor
            style = Paint.Style.FILL
            strokeWidth = 1.8f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        private val path = Path()

        private fun fill(c: Canvas, p: Path) {
            paint.style = Paint.Style.FILL
            c.drawPath(p, paint)
        }

        private fun stroke(c: Canvas, p: Path) {
            paint.style = Paint.Style.STROKE
            c.drawPath(p, paint)
            paint.style = Paint.Style.FILL
        }

        private fun line(
            c: Canvas,
            x1: Float,
            y1: Float,
            x2: Float,
            y2: Float
        ) {
            paint.style = Paint.Style.STROKE
            c.drawLine(x1, y1, x2, y2, paint)
            paint.style = Paint.Style.FILL
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val size = minOf(width, height).toFloat()
            if (size <= 0f) return

            val scale = size / 24f

            canvas.save()
            canvas.translate(
                (width - size) / 2f,
                (height - size) / 2f
            )
            canvas.scale(scale, scale)

            paint.color = iconColor
            paint.strokeWidth = 1.7f

            when (iconType) {

                // BADGE KOMUNITAS

                IconType.BADGE -> {
                    path.reset()
                    path.moveTo(4f, 3f)
                    path.lineTo(20f, 3f)
                    path.quadTo(22f, 3f, 22f, 5f)
                    path.lineTo(22f, 16f)
                    path.quadTo(22f, 18f, 20f, 18f)
                    path.lineTo(9f, 18f)
                    path.lineTo(4f, 22f)
                    path.lineTo(4f, 18f)
                    path.quadTo(2f, 18f, 2f, 16f)
                    path.lineTo(2f, 5f)
                    path.quadTo(2f, 3f, 4f, 3f)
                    path.close()
                    fill(canvas, path)

                    paint.color = Color.rgb(25, 95, 145)
                    canvas.drawRect(6f, 7f, 18f, 8.5f, paint)
                    canvas.drawRect(6f, 11f, 16f, 12.5f, paint)
                }

                // PEOPLE

                IconType.PEOPLE -> {
                    canvas.drawCircle(9f, 8f, 3.2f, paint)
                    canvas.drawCircle(17f, 9f, 2.5f, paint)

                    path.reset()
                    path.moveTo(2f, 20f)
                    path.lineTo(2f, 17.5f)
                    path.quadTo(2f, 13f, 9f, 13f)
                    path.quadTo(16f, 13f, 16f, 17.5f)
                    path.lineTo(16f, 20f)
                    path.close()
                    fill(canvas, path)

                    path.reset()
                    path.moveTo(16f, 14f)
                    path.quadTo(22f, 14f, 22f, 18f)
                    path.lineTo(22f, 20f)
                    path.lineTo(18f, 20f)
                    path.lineTo(18f, 17.5f)
                    path.quadTo(18f, 15f, 16f, 14f)
                    path.close()
                    fill(canvas, path)
                }

                // MESSAGE COUNT

                IconType.MESSAGE,
                IconType.ROOM -> {
                    path.reset()
                    path.moveTo(4f, 3f)
                    path.lineTo(20f, 3f)
                    path.quadTo(22f, 3f, 22f, 5f)
                    path.lineTo(22f, 17f)
                    path.quadTo(22f, 19f, 20f, 19f)
                    path.lineTo(8f, 19f)
                    path.lineTo(3f, 22f)
                    path.lineTo(3f, 5f)
                    path.quadTo(3f, 3f, 4f, 3f)
                    path.close()
                    fill(canvas, path)

                    paint.color = if (iconType == IconType.ROOM) {
                        Color.rgb(238, 246, 252)
                    } else {
                        Color.rgb(25, 95, 145)
                    }

                    canvas.drawRect(7f, 7f, 18f, 8.3f, paint)
                    canvas.drawRect(7f, 11f, 18f, 12.3f, paint)
                    canvas.drawRect(7f, 15f, 15f, 16.3f, paint)
                }

                // FISH

                IconType.FISH -> {
                    paint.color = Color.rgb(38, 143, 207)

                    path.reset()
                    path.moveTo(3f, 12f)
                    path.cubicTo(7f, 3f, 17f, 4f, 20f, 12f)
                    path.cubicTo(17f, 20f, 7f, 21f, 3f, 12f)
                    path.close()
                    fill(canvas, path)

                    path.reset()
                    path.moveTo(19f, 12f)
                    path.lineTo(24f, 6f)
                    path.lineTo(23f, 12f)
                    path.lineTo(24f, 18f)
                    path.close()
                    fill(canvas, path)

                    paint.color = Color.rgb(176, 229, 250)

                    path.reset()
                    path.moveTo(5f, 12f)
                    path.cubicTo(9f, 7f, 15f, 7f, 18f, 11f)
                    path.cubicTo(15f, 16f, 10f, 18f, 5f, 12f)
                    path.close()
                    fill(canvas, path)

                    paint.color = Color.rgb(23, 91, 143)
                    canvas.drawCircle(8f, 10f, 1.3f, paint)

                    paint.color = Color.WHITE
                    canvas.drawCircle(7.6f, 9.6f, 0.45f, paint)

                    paint.color = Color.rgb(23, 91, 143)
                    paint.strokeWidth = 1f
                    line(canvas, 12f, 7f, 12f, 17f)
                }

                // PHOTO

                IconType.PHOTO -> {
                    paint.style = Paint.Style.STROKE
                    paint.strokeWidth = 1.8f

                    val rect = RectF(2f, 5f, 22f, 21f)
                    canvas.drawRoundRect(rect, 3f, 3f, paint)

                    paint.style = Paint.Style.FILL
                    canvas.drawCircle(8f, 10f, 1.8f, paint)

                    path.reset()
                    path.moveTo(4f, 18f)
                    path.lineTo(10f, 12f)
                    path.lineTo(13f, 15f)
                    path.lineTo(16f, 11f)
                    path.lineTo(21f, 17f)
                    path.close()
                    fill(canvas, path)

                    paint.style = Paint.Style.STROKE
                    canvas.drawLine(12f, 1f, 12f, 7f, paint)
                    canvas.drawLine(9f, 4f, 15f, 4f, paint)
                    paint.style = Paint.Style.FILL
                }

                // SEND

                IconType.SEND -> {
                    path.reset()
                    path.moveTo(2f, 2f)
                    path.lineTo(23f, 12f)
                    path.lineTo(2f, 22f)
                    path.lineTo(2f, 14f)
                    path.lineTo(16f, 12f)
                    path.lineTo(2f, 10f)
                    path.close()
                    fill(canvas, path)
                }
            }

            canvas.restore()
        }
    }

    // =====================================================
    // AVATAR
    // =====================================================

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

    // =====================================================
    // KIRIM PESAN
    // =====================================================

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
        photoPreview.setImageDrawable(null)
        photoPreviewFrame.visibility = View.GONE

        replyTarget = null
        replyBar.visibility = View.GONE

        renderMessages()
    }

    // =====================================================
    // LOGIN
    // =====================================================

    private fun isLoggedIn(): Boolean {
        return session.getBoolean("is_logged_in", false)
    }

    private fun currentSender(): String {

        val email = session.getString(
            "user_email",
            ""
        ) ?: ""

        return email.substringBefore("@")
            .ifBlank {
                "Pengguna"
            }
    }

    // =====================================================
    // JUMLAH ANGGOTA
    // =====================================================

    private fun participantCount(): Int {
        return messages
            .map { it.sender }
            .distinct()
            .size
    }

    // =====================================================
    // LOAD PESAN
    // =====================================================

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
                        photo = o.optString("photo").ifBlank { null },
                        replyName = o.optString("replyName").ifBlank { null },
                        replyText = o.optString("replyText").ifBlank { null }
                    )
                )
            }

        } catch (_: Exception) {
            messages.clear()
        }
    }

    // =====================================================
    // SIMPAN PESAN
    // =====================================================

    private fun saveMessages() {

        val arr = org.json.JSONArray()

        messages.forEach { message ->

            val o = org.json.JSONObject()

            o.put("id", message.id)
            o.put("sender", message.sender)
            o.put("message", message.body)
            o.put("time", message.time)
            o.put("photo", message.photo ?: "")
            o.put("replyName", message.replyName ?: "")
            o.put("replyText", message.replyText ?: "")

            arr.put(o)
        }

        prefs.edit()
            .putString("messages", arr.toString())
            .apply()
    }

    // =====================================================
    // STATISTIK DENGAN VECTOR ICON
    // =====================================================

    private fun iconStatPill(
        iconType: Int,
        textValue: String
    ): LinearLayout {

        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER

            setPadding(
                dp(8),
                dp(5),
                dp(8),
                dp(5)
            )

            background = rounded(
                0x6609386B,
                30,
                0x66A1E1EF
            )

            addView(
                VectorIconView(iconType, Color.WHITE),
                LinearLayout.LayoutParams(
                    dp(13),
                    dp(13)
                ).apply {
                    marginEnd = dp(5)
                }
            )

            addView(
                TextView(this@CommunityActivity).apply {
                    text = textValue
                    textSize = 10f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(Color.WHITE)
                    gravity = Gravity.CENTER
                }
            )
        }
    }

    // =====================================================
    // DIVIDER
    // =====================================================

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

    // =====================================================
    // ROUNDED BACKGROUND
    // =====================================================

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

    private fun wrap(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(-2, -2)
    }

    private fun dp(value: Int): Int {
        return (
                value * resources.displayMetrics.density
                ).toInt()
    }

    // =====================================================
    // WAVE VIEW
    // =====================================================

    private inner class WaveView :
        View(this@CommunityActivity) {

        private val paint = Paint(
            Paint.ANTI_ALIAS_FLAG
        ).apply {
            color = bg
            style = Paint.Style.FILL
        }

        private val path = Path()

        override fun onDraw(canvas: Canvas) {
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

            canvas.drawPath(path, paint)
        }
    }
}
