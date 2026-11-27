package com.widya.duniaikan

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import kotlin.math.ceil

class PanduanDetailActivity : ComponentActivity() {

    private var isLight = true

    private lateinit var contentContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_panduan_detail)

        isLight = getSharedPreferences("dunia_ikan_theme", MODE_PRIVATE)
            .getBoolean("light", false)

        val title = intent.getStringExtra("title").orEmpty()
        val fishType = intent.getStringExtra("fishType").orEmpty()
        val category = intent.getStringExtra("category").orEmpty()
        val symptoms = intent.getStringExtra("symptoms").orEmpty()
        val causes = intent.getStringExtra("causes").orEmpty()
        val care = intent.getStringExtra("care").orEmpty()
        val prevention = intent.getStringExtra("prevention").orEmpty()
        val imageRes = intent.getIntExtra("image", 0)

        val ivImage = findViewById<ImageView>(R.id.ivDetailPanduan)
        val tvCategory = findViewById<TextView>(R.id.tvDetailKategori)
        val tvFish = findViewById<TextView>(R.id.tvDetailJenisIkan)
        val tvTitle = findViewById<TextView>(R.id.tvDetailJudul)
        contentContainer = findViewById(R.id.containerIsiDetailPanduan)

        findViewById<TextView>(R.id.btnKembaliPanduan).setOnClickListener {
            finish()
        }

        if (imageRes != 0) {
            ivImage.setImageResource(imageRes)
        }

        tvCategory.text = category
        tvFish.text = fishType
        tvTitle.text = title

        applyTheme()
        setupArticleHeader(category, tvCategory)

        val readingMinutes = estimateReadingMinutes(
            title, symptoms, causes, care, prevention
        )

        addReadingInfo(readingMinutes, care)

        addSection(
            number = "01",
            title = "Gejala Klinis yang Terlihat",
            description = "Kenali tanda-tanda yang muncul pada ikan",
            content = symptoms,
            accent = Color.rgb(245, 158, 11)
        )

        addSection(
            number = "02",
            title = "Kemungkinan Penyebab",
            description = "Faktor yang dapat memicu kondisi tersebut",
            content = causes,
            accent = Color.rgb(34, 183, 207)
        )

        addSection(
            number = "03",
            title = "Langkah Penanganan Cepat",
            description = "Panduan tindakan yang dapat dilakukan",
            content = care,
            accent = Color.rgb(59, 151, 237)
        )

        addSection(
            number = "04",
            title = "Pencegahan & Karantina",
            description = "Cara menjaga ikan tetap sehat",
            content = prevention,
            accent = Color.rgb(34, 183, 130)
        )

        addDisclaimer()
    }

    override fun onResume() {
        super.onResume()
        val savedLight = getSharedPreferences("dunia_ikan_theme", MODE_PRIVATE)
            .getBoolean("light", false)
        if (savedLight != isLight && findViewById<View>(R.id.detailRoot) != null) {
            isLight = savedLight
            recreate()
        }
    }

    private fun applyTheme() {
        val primary = if (isLight) Color.rgb(20, 39, 63) else Color.WHITE
        val secondary = if (isLight) Color.rgb(100, 116, 139) else Color.rgb(158, 173, 194)

        findViewById<View>(R.id.detailRoot).setBackgroundColor(
            if (isLight) Color.rgb(248, 250, 252)
            else Color.rgb(7, 19, 38)
        )

        findViewById<View>(R.id.detailHeader).setBackgroundColor(
            if (isLight) Color.WHITE else Color.rgb(16, 35, 68)
        )

        findViewById<TextView>(R.id.btnKembaliPanduan).setTextColor(
            Color.rgb(96, 194, 230)
        )

        findViewById<TextView>(R.id.tvDetailBrand).setTextColor(primary)
        findViewById<TextView>(R.id.tvDetailJenisIkan).setTextColor(secondary)
        findViewById<TextView>(R.id.tvDetailJudul).setTextColor(primary)
    }

    private fun setupArticleHeader(category: String, categoryView: TextView) {
        categoryView.background = roundedBackground(
            if (isLight) Color.rgb(225, 242, 250)
            else Color.rgb(22, 58, 83),
            30
        )

        categoryView.setTextColor(
            if (isLight) Color.rgb(8, 100, 140)
            else Color.rgb(116, 211, 239)
        )

        categoryView.setPadding(dp(13), dp(7), dp(13), dp(7))
        categoryView.text = category
    }

    private fun addReadingInfo(minutes: Int, care: String) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(13), dp(14), dp(13))
            background = roundedBackground(
                if (isLight) Color.rgb(241, 247, 252)
                else Color.rgb(14, 31, 52),
                14
            )
        }

        val steps = care.lines().count {
            it.trim().matches(Regex("^\\d+[.)]\\s*.*"))
        }.coerceAtLeast(1)

        val reading = createInfoText(
            "◷  $minutes menit membaca",
            if (isLight) Color.rgb(71, 85, 105) else Color.rgb(190, 205, 222)
        )

        val stepText = createInfoText(
            "✓  $steps langkah perawatan",
            if (isLight) Color.rgb(71, 85, 105) else Color.rgb(190, 205, 222)
        )

        card.addView(reading, LinearLayout.LayoutParams(0, dp(24), 1f))
        card.addView(stepText, LinearLayout.LayoutParams(0, dp(24), 1f))

        contentContainer.addView(
            card,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(25)
            }
        )
    }

    private fun addSection(
        number: String,
        title: String,
        description: String,
        content: String,
        accent: Int
    ) {
        val section = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val headingRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val numberView = TextView(this).apply {
            text = number
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(accent)
            background = roundedBackground(
                withAlpha(accent, 35),
                10
            )
        }

        headingRow.addView(
            numberView,
            LinearLayout.LayoutParams(dp(42), dp(42))
        )

        val headingContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, 0, 0)
        }

        val heading = TextView(this).apply {
            text = title
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(
                if (isLight) Color.rgb(20, 39, 63)
                else Color.WHITE
            )
        }

        val subheading = TextView(this).apply {
            text = description
            textSize = 11f
            setTextColor(
                if (isLight) Color.rgb(100, 116, 139)
                else Color.rgb(158, 173, 194)
            )
            setPadding(0, dp(4), 0, 0)
        }

        headingContainer.addView(heading)
        headingContainer.addView(subheading)

        headingRow.addView(
            headingContainer,
            LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        )

        section.addView(headingRow)

        val body = TextView(this).apply {
            text = formatContent(content)
            textSize = 13f
            setTextColor(
                if (isLight) Color.rgb(65, 80, 100)
                else Color.rgb(218, 229, 241)
            )
            setLineSpacing(dp(5).toFloat(), 1f)
            setPadding(dp(14), dp(15), dp(14), dp(15))
            background = roundedBackground(
                if (isLight) Color.WHITE
                else Color.rgb(14, 20, 36),
                14
            )
        }

        section.addView(
            body,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(13)
            }
        )

        contentContainer.addView(
            section,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(27)
            }
        )
    }

    private fun formatContent(content: String): String {
        return content.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString("\n\n")
    }

    private fun addDisclaimer() {
        val disclaimer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = roundedBackground(
                if (isLight) Color.rgb(255, 247, 230)
                else Color.rgb(55, 42, 25),
                14
            )
        }

        val title = TextView(this).apply {
            text = "Catatan Penting"
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(
                if (isLight) Color.rgb(146, 90, 15)
                else Color.rgb(255, 204, 115)
            )
        }

        val message = TextView(this).apply {
            text = "Panduan ini bersifat edukatif dan bukan pengganti diagnosis dokter hewan akuatik. Perhatikan kondisi ikan dan kualitas air. Jika gejala berat atau terus memburuk, konsultasikan dengan tenaga profesional."
            textSize = 12f
            setTextColor(
                if (isLight) Color.rgb(120, 87, 42)
                else Color.rgb(231, 205, 163)
            )
            setLineSpacing(dp(4).toFloat(), 1f)
            setPadding(0, dp(8), 0, 0)
        }

        disclaimer.addView(title)
        disclaimer.addView(message)

        contentContainer.addView(
            disclaimer,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )
    }

    private fun createInfoText(text: String, color: Int): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = 10f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(color)
            gravity = Gravity.CENTER_VERTICAL
        }
    }

    private fun estimateReadingMinutes(vararg values: String): Int {
        val words = values.joinToString(" ")
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .size

        return ceil(words / 160.0).toInt().coerceAtLeast(1)
    }

    private fun roundedBackground(color: Int, radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun withAlpha(color: Int, alpha: Int): Int {
        return Color.argb(
            alpha.coerceIn(0, 255),
            Color.red(color),
            Color.green(color),
            Color.blue(color)
        )
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
