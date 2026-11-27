package com.widya.duniaikan

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import java.text.NumberFormat
import java.util.Locale

class FavoritesActivity : ComponentActivity() {

    private lateinit var list: LinearLayout

    private val money = NumberFormat.getCurrencyInstance(
        Locale("in", "ID")
    ).apply {
        maximumFractionDigits = 0
    }

    private var light = false

    private val ink: Int
        get() = if (light) Color.rgb(20, 51, 93) else Color.WHITE

    private val muted: Int
        get() = if (light) {
            Color.rgb(100, 116, 139)
        } else {
            Color.rgb(170, 184, 204)
        }

    private val surface: Int
        get() = if (light) {
            Color.WHITE
        } else {
            Color.rgb(16, 35, 60)
        }

    private val pageBackground: Int
        get() = if (light) {
            Color.rgb(248, 250, 253)
        } else {
            Color.rgb(8, 20, 38)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        light = GlobalNavbar.isLightTheme(this)

        setContentView(R.layout.activity_favorites)

        list = findViewById(R.id.favoritesList)

        findViewById<View>(R.id.btnBackFavorites).setOnClickListener {
            finish()
        }

        findViewById<View>(R.id.btnExploreFavorites).setOnClickListener {
            startActivity(
                Intent(this, KatalogActivity::class.java)
            )
        }

        findViewById<View>(R.id.btnClearFavorites).setOnClickListener {
            FavoritesStore.clear(this)

            Toast.makeText(
                this,
                "Daftar favorit dikosongkan",
                Toast.LENGTH_SHORT
            ).show()

            render()
        }

        applyTheme()
        render()

        // NAVBAR GLOBAL
        GlobalNavbar.setup(this, "favorites")
    }

    override fun onResume() {
        super.onResume()

        if (!::list.isInitialized) return

        val newTheme = GlobalNavbar.isLightTheme(this)

        if (newTheme != light) {
            light = newTheme
            applyTheme()
        }

        render()

        GlobalNavbar.setup(this, "favorites")
    }

    // =====================================================
    // THEME
    // =====================================================

    private fun applyTheme() {

        findViewById<View>(R.id.favoritesRoot)
            .setBackgroundColor(pageBackground)

        findViewById<TextView>(R.id.tvFavoriteTitle)
            .setTextColor(ink)

        findViewById<TextView>(R.id.tvFavoriteSubtitle)
            .setTextColor(muted)

        findViewById<TextView>(R.id.tvFavoriteCount)
            .setTextColor(muted)

        findViewById<TextView>(R.id.btnBackFavorites)
            .setTextColor(ink)

        findViewById<TextView>(R.id.btnClearFavorites)
            .setTextColor(Color.rgb(220, 65, 65))

        findViewById<TextView>(R.id.btnExploreFavorites).apply {
            setTextColor(Color.WHITE)
            background = rounded(
                Color.rgb(49, 87, 183),
                12
            )
        }
    }

    // =====================================================
    // RENDER
    // =====================================================

    private fun render() {

        list.removeAllViews()

        val items = FavoritesStore.getAll(this)

        findViewById<TextView>(R.id.tvFavoriteCount).text =
            "${items.size} produk tersimpan"

        findViewById<View>(R.id.btnClearFavorites).visibility =
            if (items.isEmpty()) View.GONE else View.VISIBLE

        if (items.isEmpty()) {
            showEmptyState()
            return
        }

        items.forEach { item ->

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL

                setPadding(
                    dp(16),
                    dp(14),
                    dp(16),
                    dp(14)
                )

                background = rounded(surface, 16)

                elevation = dp(2).toFloat()
            }

            card.addView(
                TextView(this).apply {
                    text = item.name
                    textSize = 16f
                    setTextColor(ink)
                    typeface = Typeface.DEFAULT_BOLD
                }
            )

            card.addView(
                TextView(this).apply {
                    text = "${item.category} • ${item.city}"
                    textSize = 12f
                    setTextColor(muted)

                    setPadding(
                        0,
                        dp(5),
                        0,
                        dp(7)
                    )
                }
            )

            val row = LinearLayout(this).apply {
                gravity = Gravity.CENTER_VERTICAL
            }

            row.addView(
                TextView(this).apply {
                    text = money.format(item.price)
                    textSize = 15f
                    setTextColor(Color.rgb(0, 119, 182))
                    typeface = Typeface.DEFAULT_BOLD
                },
                LinearLayout.LayoutParams(
                    0,
                    -2,
                    1f
                )
            )

            val removeButton = TextView(this).apply {
                text = "Hapus ♡"
                textSize = 13f
                setTextColor(Color.rgb(220, 65, 65))

                setPadding(
                    dp(12),
                    dp(8),
                    dp(4),
                    dp(8)
                )

                setOnClickListener {
                    FavoritesStore.remove(
                        this@FavoritesActivity,
                        item.id
                    )

                    Toast.makeText(
                        this@FavoritesActivity,
                        "Produk dihapus dari favorit",
                        Toast.LENGTH_SHORT
                    ).show()

                    render()
                }
            }

            row.addView(removeButton)
            card.addView(row)

            val params = LinearLayout.LayoutParams(
                -1,
                -2
            ).apply {
                bottomMargin = dp(12)
            }

            list.addView(card, params)
        }
    }

    // =====================================================
    // EMPTY STATE
    // =====================================================

    private fun showEmptyState() {

        val empty = TextView(this).apply {
            text = "♡\n\nBelum ada produk favorit\n\nTekan ikon hati pada produk di katalog untuk menyimpannya."
            textSize = 15f
            setTextColor(muted)
            gravity = Gravity.CENTER

            setPadding(
                dp(22),
                dp(70),
                dp(22),
                dp(70)
            )
        }

        list.addView(
            empty,
            LinearLayout.LayoutParams(
                -1,
                -2
            )
        )
    }

    // =====================================================
    // DRAWABLE
    // =====================================================

    private fun rounded(
        color: Int,
        radius: Int
    ): GradientDrawable {

        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun dp(value: Int): Int {
        return (
                value * resources.displayMetrics.density
                ).toInt()
    }
}
