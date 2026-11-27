package com.widya.duniaikan

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HomeActivity : ComponentActivity() {
    private val ink = Color.rgb(20, 35, 48)
    private val teal = Color.rgb(0, 143, 150)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(7, 35, 48)
        window.navigationBarColor = Color.WHITE
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        setContentView(R.layout.activity_home)

        findViewById<RecyclerView>(R.id.categoryRecycler).apply {
            layoutManager = LinearLayoutManager(this@HomeActivity, RecyclerView.HORIZONTAL, false)
            adapter = HomeCardAdapter(listOf(
                HomeCard("Cupang", R.drawable.cat_cupang), HomeCard("Channa", R.drawable.cat_channa),
                HomeCard("Arwana", R.drawable.cat_arwana), HomeCard("Koi", R.drawable.cat_koi),
                HomeCard("Mas Koki", R.drawable.cat_mas_koki), HomeCard("Louhan", R.drawable.cat_louhan),
                HomeCard("Discus", R.drawable.cat_discus), HomeCard("Guppy", R.drawable.cat_guppy)
            ), false) { openWebsite("/katalog") }
        }
        findViewById<RecyclerView>(R.id.productRecycler).apply {
            layoutManager = LinearLayoutManager(this@HomeActivity, RecyclerView.HORIZONTAL, false)
            adapter = HomeCardAdapter(listOf(
                HomeCard("Cupang Halfmoon", R.drawable.prod_cupang, "Ikan hias air tawar"),
                HomeCard("Arwana Super Red", R.drawable.prod_arwana, "Ikan hias premium"),
                HomeCard("Discus Pigeon Blood", R.drawable.prod_discus, "Ikan hias air tawar")
            ), true) { openWebsite("/katalog") }
        }
        findViewById<View>(R.id.btnCatalog).setOnClickListener { openWebsite("/katalog") }
        findViewById<View>(R.id.btnRegister).setOnClickListener { openWebsite("/register") }
        findViewById<View>(R.id.btnAllProducts).setOnClickListener { openWebsite("/katalog") }
        findViewById<View>(R.id.btnLogin).setOnClickListener { openWebsite("/login") }
    }
    private fun openWebsite(path: String) {
        startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://dunia-ikan-production.up.railway.app$path")))
    }
}

data class HomeCard(val title: String, val image: Int, val subtitle: String = "")

class HomeCardAdapter(
    private val items: List<HomeCard>, private val product: Boolean,
    private val onClick: () -> Unit
) : RecyclerView.Adapter<HomeCardAdapter.Holder>() {
    class Holder(val root: LinearLayout, val image: ImageView, val title: TextView, val subtitle: TextView) : RecyclerView.ViewHolder(root)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val context = parent.context
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 18, 0)
            layoutParams = RecyclerView.LayoutParams(if (product) dp(190) else dp(112), ViewGroup.LayoutParams.WRAP_CONTENT)
        }
        val image = ImageView(context).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(if (product) 130 else 100))
            clipToOutline = true
        }
        val title = TextView(context).apply { setTextColor(Color.rgb(25, 42, 52)); textSize = 14f; setPadding(0, 8, 0, 0); setTypeface(null, android.graphics.Typeface.BOLD) }
        val subtitle = TextView(context).apply { setTextColor(Color.GRAY); textSize = 11f; setPadding(0, 3, 0, 0) }
        root.addView(image); root.addView(title); root.addView(subtitle)
        return Holder(root, image, title, subtitle)
    }
    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = items[position]
        holder.image.setImageResource(item.image)
        holder.title.text = item.title
        holder.subtitle.text = item.subtitle
        holder.subtitle.visibility = if (product) View.VISIBLE else View.GONE
        holder.root.setOnClickListener { onClick() }
    }
    override fun getItemCount() = items.size
    private fun dp(value: Int): Int = (value * android.content.res.Resources.getSystem().displayMetrics.density).toInt()
}
