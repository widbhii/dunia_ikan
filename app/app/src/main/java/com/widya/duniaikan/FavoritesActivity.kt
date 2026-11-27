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
    private val money = NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply { maximumFractionDigits = 0 }
    private var light = true
    private val ink get() = if (light) Color.rgb(20, 51, 93) else Color.WHITE
    private val muted get() = if (light) Color.rgb(100, 116, 139) else Color.rgb(170, 184, 204)
    private val surface get() = if (light) Color.WHITE else Color.rgb(16, 35, 60)
    private val background get() = if (light) Color.rgb(248, 250, 253) else Color.rgb(8, 20, 38)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        light = getSharedPreferences("dunia_ikan_theme", MODE_PRIVATE).getBoolean("light", false)
        setContentView(R.layout.activity_favorites)
        findViewById<View>(R.id.favoritesRoot).setBackgroundColor(background)
        list = findViewById(R.id.favoritesList)
        findViewById<View>(R.id.btnBackFavorites).setOnClickListener { finish() }
        findViewById<View>(R.id.btnExploreFavorites).setOnClickListener {
            startActivity(Intent(this, KatalogActivity::class.java))
        }
        findViewById<View>(R.id.btnClearFavorites).setOnClickListener {
            FavoritesStore.clear(this); render()
            Toast.makeText(this, "Daftar favorit dikosongkan", Toast.LENGTH_SHORT).show()
        }
        render()
    }

    override fun onResume() { super.onResume(); if (::list.isInitialized) render() }

    private fun render() {
        list.removeAllViews()
        val items = FavoritesStore.getAll(this)
        if (items.isEmpty()) {
            val empty = TextView(this).apply {
                text = "♡\n\nBelum ada produk favorit\n\nTekan ikon hati pada produk di katalog untuk menyimpannya."
                textSize = 15f; setTextColor(muted); gravity = Gravity.CENTER
                setPadding(dp(22), dp(70), dp(22), dp(70))
            }
            list.addView(empty); return
        }
        items.forEach { item ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(14), dp(16), dp(14))
                background = GradientDrawable().apply { setColor(surface); cornerRadius = dp(16).toFloat() }
            }
            card.addView(TextView(this).apply { text = item.name; textSize = 16f; setTextColor(ink); typeface = Typeface.DEFAULT_BOLD })
            card.addView(TextView(this).apply {
                text = "${item.category} • ${item.city}"; textSize = 12f; setTextColor(muted)
                setPadding(0, dp(5), 0, dp(7))
            })
            val row = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
            row.addView(TextView(this).apply { text = money.format(item.price); textSize = 15f; setTextColor(Color.rgb(0,119,182)); typeface = Typeface.DEFAULT_BOLD }, LinearLayout.LayoutParams(0, -2, 1f))
            row.addView(TextView(this).apply {
                text = "Hapus ♡"; textSize = 13f; setTextColor(Color.rgb(220,65,65)); setOnClickListener {
                    FavoritesStore.remove(this@FavoritesActivity, item.id); render()
                }
            })
            card.addView(row)
            val lp = LinearLayout.LayoutParams(-1, -2); lp.bottomMargin = dp(12); list.addView(card, lp)
        }
    }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
