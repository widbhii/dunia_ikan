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

class FavoriteActivity : ComponentActivity() {

 private lateinit var list: LinearLayout

 private var light = false

 private val backgroundColor: Int
  get() = if (light) {
   Color.rgb(249, 247, 255)
  } else {
   Color.rgb(7, 19, 38)
  }

 private val surfaceColor: Int
  get() = if (light) {
   Color.WHITE
  } else {
   Color.rgb(16, 30, 53)
  }

 private val primaryColor: Int
  get() = if (light) {
   Color.rgb(20, 51, 93)
  } else {
   Color.WHITE
  }

 private val secondaryColor: Int
  get() = if (light) {
   Color.rgb(100, 116, 139)
  } else {
   Color.rgb(170, 184, 204)
  }

 private val money = NumberFormat.getCurrencyInstance(
  Locale("in", "ID")
 ).apply {
  maximumFractionDigits = 0
 }

 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)

  light = GlobalNavbar.isLightTheme(this)

  setContentView(R.layout.activity_favorites)

  list = findViewById(R.id.favoritesList)

  findViewById<View>(R.id.btnClearFavorites)
   .setOnClickListener {
    clearFavorites()
   }

  findViewById<View>(R.id.btnExploreFavorites)
   .setOnClickListener {
    startActivity(
     Intent(this, KatalogActivity::class.java)
    )
   }

  applyTheme()
  renderFavorites()

  GlobalNavbar.setup(this, "favorites")
 }

 override fun onResume() {
  super.onResume()

  if (!::list.isInitialized) return

  val savedTheme = GlobalNavbar.isLightTheme(this)

  if (savedTheme != light) {
   light = savedTheme
   applyTheme()
  }

  renderFavorites()
  GlobalNavbar.setup(this, "favorites")
 }

 // =====================================================
 // LOGIN CHECK
 // =====================================================

 private fun checkLogin(): Boolean {
  if (UserSession.isLoggedIn(this)) {
   return true
  }

  Toast.makeText(
   this,
   "Silakan login terlebih dahulu untuk menambahkan produk ke keranjang.",
   Toast.LENGTH_LONG
  ).show()

  startActivity(
   Intent(this, LoginActivity::class.java).apply {
    putExtra("login_from_favorites_cart", true)
   }
  )

  return false
 }

 // =====================================================
 // THEME
 // =====================================================

 private fun applyTheme() {

  findViewById<View>(R.id.favoritesRoot)
   .setBackgroundColor(backgroundColor)

  findViewById<TextView>(R.id.tvFavoriteTitle)
   .setTextColor(primaryColor)

  findViewById<TextView>(R.id.tvFavoriteSubtitle)
   .setTextColor(secondaryColor)

  findViewById<TextView>(R.id.tvFavoriteCount)
   .setTextColor(secondaryColor)

  findViewById<TextView>(R.id.btnClearFavorites)
   .setTextColor(Color.rgb(220, 75, 75))

  findViewById<TextView>(R.id.btnExploreFavorites).apply {
   setTextColor(Color.WHITE)

   background = rounded(
    Color.rgb(49, 87, 183),
    14
   )
  }
 }

 // =====================================================
 // RENDER FAVORIT
 // =====================================================

 private fun renderFavorites() {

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
   addFavoriteCard(item)
  }
 }

 // =====================================================
 // EMPTY STATE
 // =====================================================

 private fun showEmptyState() {

  val emptyContainer = LinearLayout(this).apply {
   orientation = LinearLayout.VERTICAL
   gravity = Gravity.CENTER

   setPadding(
    dp(24),
    dp(65),
    dp(24),
    dp(65)
   )
  }

  emptyContainer.addView(
   TextView(this).apply {
    text = "♡"
    textSize = 62f
    gravity = Gravity.CENTER
    setTextColor(Color.rgb(100, 150, 190))
   }
  )

  emptyContainer.addView(
   TextView(this).apply {
    text = "Belum Ada Produk Favorit"
    textSize = 18f
    gravity = Gravity.CENTER
    setTypeface(null, Typeface.BOLD)
    setTextColor(primaryColor)

    setPadding(
     0,
     dp(12),
     0,
     dp(8)
    )
   }
  )

  emptyContainer.addView(
   TextView(this).apply {
    text = "Produk yang kamu tandai dengan ikon hati akan muncul di sini."
    textSize = 13f
    gravity = Gravity.CENTER
    setTextColor(secondaryColor)
   }
  )

  list.addView(
   emptyContainer,
   LinearLayout.LayoutParams(
    -1,
    -2
   )
  )
 }

 // =====================================================
 // FAVORITE CARD
 // =====================================================

 private fun addFavoriteCard(
  item: FavoritesStore.Item
 ) {

  val card = LinearLayout(this).apply {
   orientation = LinearLayout.VERTICAL

   setPadding(
    dp(16),
    dp(16),
    dp(16),
    dp(16)
   )

   background = rounded(
    surfaceColor,
    18
   )

   elevation = dp(2).toFloat()
  }

  // Nama produk
  card.addView(
   TextView(this).apply {
    text = item.name
    textSize = 16f
    setTextColor(primaryColor)
    setTypeface(null, Typeface.BOLD)
   }
  )

  // Kategori dan lokasi
  card.addView(
   TextView(this).apply {
    text = "${item.category} • ${item.city}"
    textSize = 12f
    setTextColor(secondaryColor)

    setPadding(
     0,
     dp(6),
     0,
     dp(10)
    )
   }
  )

  // Harga
  card.addView(
   TextView(this).apply {
    text = money.format(item.price)
    textSize = 17f
    setTextColor(Color.rgb(48, 160, 205))
    setTypeface(null, Typeface.BOLD)
   }
  )

  // Tombol aksi
  val actions = LinearLayout(this).apply {
   orientation = LinearLayout.HORIZONTAL
   gravity = Gravity.CENTER_VERTICAL

   setPadding(
    0,
    dp(15),
    0,
    0
   )
  }

  // Tombol keranjang
  val cartButton = TextView(this).apply {
   text = "+ Keranjang"
   textSize = 12f
   setTextColor(Color.WHITE)
   setTypeface(null, Typeface.BOLD)
   gravity = Gravity.CENTER

   setPadding(
    dp(15),
    dp(10),
    dp(15),
    dp(10)
   )

   background = rounded(
    Color.rgb(49, 87, 183),
    10
   )

   setOnClickListener {

    // WAJIB LOGIN SEBELUM MENAMBAHKAN KERANJANG
    if (!checkLogin()) {
     return@setOnClickListener
    }

    CartStore.add(
     this@FavoriteActivity,
     CartStore.Item(
      item.id,
      item.name,
      item.price,
      item.imageUrl,
      item.category,
      item.city
     )
    )

    Toast.makeText(
     this@FavoriteActivity,
     "Produk ditambahkan ke keranjang",
     Toast.LENGTH_SHORT
    ).show()
   }
  }

  val spacer = View(this)

  // Tombol hapus satu produk
  val removeButton = TextView(this).apply {
   text = "Hapus ♡"
   textSize = 12f
   setTextColor(Color.rgb(220, 75, 75))
   setTypeface(null, Typeface.BOLD)

   setPadding(
    dp(12),
    dp(10),
    dp(4),
    dp(10)
   )

   setOnClickListener {

    FavoritesStore.remove(
     this@FavoriteActivity,
     item.id
    )

    Toast.makeText(
     this@FavoriteActivity,
     "Produk dihapus dari favorit",
     Toast.LENGTH_SHORT
    ).show()

    renderFavorites()
   }
  }

  actions.addView(cartButton)

  actions.addView(
   spacer,
   LinearLayout.LayoutParams(
    0,
    1,
    1f
   )
  )

  actions.addView(removeButton)

  card.addView(
   actions,
   LinearLayout.LayoutParams(
    -1,
    -2
   )
  )

  list.addView(
   card,
   LinearLayout.LayoutParams(
    -1,
    -2
   ).apply {
    bottomMargin = dp(14)
   }
  )
 }

 // =====================================================
 // HAPUS SEMUA
 // =====================================================

 private fun clearFavorites() {

  FavoritesStore.clear(this)

  Toast.makeText(
   this,
   "Daftar favorit berhasil dikosongkan",
   Toast.LENGTH_SHORT
  ).show()

  renderFavorites()
 }

 // =====================================================
 // DRAWABLE & DP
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
