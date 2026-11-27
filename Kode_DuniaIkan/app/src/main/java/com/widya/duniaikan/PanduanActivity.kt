package com.widya.duniaikan

import android.os.Bundle
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast
import android.view.inputmethod.InputMethodManager
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class PanduanActivity : ComponentActivity() {
    private lateinit var adapter: PanduanAdapter
    private var activeCategory = "Semua"
    private var keyword = ""
    private var isLight = false
    private lateinit var prefs: android.content.SharedPreferences

    private val guides = listOf(
        PanduanItem(1, "Pencegahan & Pengobatan White Spot (Ich / Bintik Putih)", "Semua Ikan Air Tawar", "Penyakit Parasit", "Muncul bintik-bintik putih kecil mirip taburan garam di badan, ekor, dan sirip. Ikan tampak gelisah dan sering menggesekkan badan ke batu, substrat, atau kaca.", "Infeksi protozoa ektoparasit Ichthyophthirius multifiliis yang dapat terpicu perubahan suhu drastis atau stres setelah pergantian air besar.", "1. Naikkan suhu air bertahap menjadi 29–30°C menggunakan heater.\n2. Gunakan garam ikan non-yodium sesuai takaran yang aman untuk spesies.\n3. Sifon kotoran dasar dan ganti air secara berkala.\n4. Tingkatkan aerasi oksigen.", "Jaga suhu stabil dan karantina ikan baru minimal 7–10 hari.", R.drawable.cupang_halfmoon),
        PanduanItem(2, "Mengatasi Penyakit Busuk Sirip (Fin Rot) & Ekor Robek", "Ikan Cupang, Guppy, Channa, Ikan Hias", "Infeksi Bakteri / Jamur", "Tepi sirip atau ekor terlihat terkikis, berjumbai, berwarna putih kusam atau kemerahan. Ikan tampak kurang aktif.", "Bakteri Aeromonas atau Pseudomonas dapat berkembang saat kualitas air menurun, amonia menumpuk, atau ikan mengalami luka.", "1. Pindahkan ikan ke wadah karantina berair bersih.\n2. Jaga kualitas air dan kebersihan wadah.\n3. Gunakan perawatan yang sesuai dengan penyebab dan anjuran ahli ikan.\n4. Pantau kondisi sirip setiap hari.", "Sifon sisa kotoran secara berkala dan hindari memberi makan berlebihan.", R.drawable.cupang_plakat),
        PanduanItem(3, "Gangguan Kantung Kemih (Swim Bladder Disorder)", "Ikan Mas Koki, Cupang, Guppy", "Gangguan Pencernaan & Organ", "Ikan berenang miring atau terbalik, sulit menyelam, selalu terdorong ke permukaan, atau diam tenggelam di dasar tank.", "Dapat berkaitan dengan konstipasi, pakan kering yang mengembang, udara yang tertelan saat makan, atau gangguan organ dalam.", "1. Amati pola makan dan perilaku ikan.\n2. Pastikan kualitas air tetap stabil.\n3. Berikan pakan sesuai jenis ikan dan hindari overfeeding.\n4. Jika gejala menetap, konsultasikan dengan tenaga berpengalaman.", "Rendam pelet kering sebelum diberikan bila sesuai jenis pakan dan variasikan diet secara tepat.", R.drawable.mas_koki_oranda),
        PanduanItem(4, "Kualitas Air Buruk & Keracunan Amonia", "Semua Ikan Air Tawar & Aquascape", "Kualitas Air & Filter", "Ikan megap-megap di permukaan, insang bergerak cepat, lesu, atau kehilangan nafsu makan.", "Penumpukan amonia dapat terjadi akibat filtrasi biologis belum matang, sisa pakan, kotoran, atau kepadatan ikan terlalu tinggi.", "1. Uji kadar amonia, nitrit, dan pH air.\n2. Lakukan penggantian air sebagian dengan air yang sudah diberi dechlorinator.\n3. Kurangi pemberian pakan sementara.\n4. Pastikan filter dan aerasi bekerja baik.", "Rawat filter secara benar, jangan mencuci media biologis dengan air keran berklorin, dan jangan memberi pakan berlebihan.", R.drawable.channa_auranti)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_panduan)

        prefs = getSharedPreferences("dunia_ikan_theme", Context.MODE_PRIVATE)
        isLight = prefs.getBoolean("light", false)

        val list = findViewById<RecyclerView>(R.id.rvPanduan)
        list.layoutManager = LinearLayoutManager(this)
        adapter = PanduanAdapter(emptyList()) { showDetail(it) }
        list.adapter = adapter
        list.isNestedScrollingEnabled = false

        findViewById<TextView>(R.id.tvJumlahPanduan).text = "${guides.size} panduan aktif"
        findViewById<EditText>(R.id.etCariPanduan).addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                keyword = s?.toString()?.trim().orEmpty()
                applyFilter()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })

        val categories = listOf("Semua", "Penyakit Parasit", "Infeksi Bakteri / Jamur", "Gangguan Pencernaan & Organ", "Kualitas Air & Filter")
        val chipContainer = findViewById<LinearLayout>(R.id.containerKategoriPanduan)
        categories.forEach { category ->
            val chip = Button(this).apply {
                text = category
                isAllCaps = false
                textSize = 11f
                setTextColor(if (isLight) Color.rgb(20, 51, 93) else Color.WHITE)
                setPadding(dp(12), 0, dp(12), 0)
                background = getDrawable(if (category == activeCategory) R.drawable.bg_panduan_chip_active else R.drawable.bg_panduan_chip)
                setOnClickListener {
                    activeCategory = category
                    for (i in 0 until chipContainer.childCount) {
                        val child = chipContainer.getChildAt(i) as Button
                        child.background = getDrawable(if (child.text.toString() == activeCategory) R.drawable.bg_panduan_chip_active else R.drawable.bg_panduan_chip)
                        child.setTextColor(if (isLight) Color.rgb(20, 51, 93) else Color.WHITE)
                    }
                    applyFilter()
                }
            }
            chipContainer.addView(chip, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(38)).apply { marginEnd = dp(7) })
        }
        setupHeaderAndNavigation()
        applyTheme()
        applyFilter()
    }

    private fun setupHeaderAndNavigation() {
        findViewById<View>(R.id.btnBackPanduan).setOnClickListener { finish() }
        findViewById<View>(R.id.btnTheme).setOnClickListener {
            isLight = !isLight
            prefs.edit().putBoolean("light", isLight).apply()
            applyTheme()
        }
        findViewById<View>(R.id.btnSearchHeader).setOnClickListener {
            val field = findViewById<EditText>(R.id.etCariPanduan)
            field.requestFocus()
            (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager)
                .showSoftInput(field, InputMethodManager.SHOW_IMPLICIT)
            findViewById<ScrollView>(R.id.panduanScroll).smoothScrollTo(0, 0)
        }
        findViewById<View>(R.id.btnDaftarHeader).setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
        findViewById<View>(R.id.btnCartHeader).setOnClickListener {
            Toast.makeText(this, "Silakan masuk untuk melihat keranjang.", Toast.LENGTH_SHORT).show()
        }
        findViewById<View>(R.id.btnMenuPanduan).setOnClickListener {
            val options = arrayOf("Beranda", "Katalog", "Panduan", "Komunitas", "Masuk")
            androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Menu Dunia Ikan")
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> startActivity(Intent(this, MainActivity::class.java))
                        1 -> startActivity(Intent(this, KatalogActivity::class.java))
                        2 -> findViewById<ScrollView>(R.id.panduanScroll).smoothScrollTo(0, 0)
                        3 -> startActivity(Intent(this, CommunityActivity::class.java))
                        4 -> startActivity(Intent(this, LoginActivity::class.java))
                    }
                }.show()
        }

        findViewById<View>(R.id.navHome).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java)); finish()
        }
        findViewById<View>(R.id.navCatalog).setOnClickListener {
            startActivity(Intent(this, KatalogActivity::class.java))
        }
        findViewById<View>(R.id.navGuide).setOnClickListener {
            findViewById<ScrollView>(R.id.panduanScroll).smoothScrollTo(0, 0)
        }
        findViewById<View>(R.id.navProfile).setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }

    private fun applyTheme() {
        val root = findViewById<View>(R.id.panduanRoot)
        val content = findViewById<View>(R.id.panduanContent)
        val header = findViewById<View>(R.id.panduanHeader)
        val bottom = findViewById<View>(R.id.bottomNav)
        val primary = if (isLight) Color.rgb(20, 51, 93) else Color.WHITE
        val secondary = if (isLight) Color.rgb(100, 116, 139) else Color.rgb(170, 184, 204)
        val page = if (isLight) Color.rgb(249, 247, 255) else Color.rgb(7, 19, 38)
        val surface = if (isLight) Color.WHITE else Color.rgb(16, 35, 68)

        root.setBackgroundColor(page)
        content.setBackgroundColor(page)
        findViewById<View>(R.id.panduanSection).setBackgroundColor(page)
        header.background = GradientDrawable().apply {
            setColor(if (isLight) Color.argb(224, 255, 255, 255) else Color.argb(166, 7, 14, 27))
            setStroke(dp(1), if (isLight) Color.argb(100, 255, 255, 255) else Color.argb(65, 255, 255, 255))
        }
        bottom.setBackgroundColor(surface)
        findViewById<ImageView>(R.id.logoPanduan).setImageResource(
            if (isLight) R.drawable.brand_logo_dark else R.drawable.brand_logo_white
        )
        findViewById<TextView>(R.id.btnBackPanduan).setTextColor(primary)
        findViewById<TextView>(R.id.btnSearchHeader).setTextColor(primary)
        findViewById<TextView>(R.id.btnTheme).apply {
            text = if (isLight) "☀" else "☾"
            setTextColor(primary)
        }
        findViewById<TextView>(R.id.tvThemeLabel).apply {
            text = if (isLight) "Mode gelap" else "Mode terang"
            setTextColor(secondary)
        }
        findViewById<TextView>(R.id.btnCartHeader).setTextColor(primary)
        findViewById<TextView>(R.id.btnMenuPanduan).setTextColor(primary)
        findViewById<TextView>(R.id.tvTopikPanduan).setTextColor(primary)
        findViewById<TextView>(R.id.tvSemuaPanduan).setTextColor(primary)
        findViewById<TextView>(R.id.tvHasilPanduan).setTextColor(secondary)
        findViewById<TextView>(R.id.tvKosongPanduan).setTextColor(secondary)
        val chips = findViewById<LinearLayout>(R.id.containerKategoriPanduan)
        for (i in 0 until chips.childCount) {
            (chips.getChildAt(i) as? Button)?.setTextColor(if (isLight) Color.rgb(20, 51, 93) else Color.WHITE)
        }
        adapter.setLightTheme(isLight)

        val navIds = listOf(
            Triple(R.id.iconNavHome, R.id.labelNavHome, R.id.indicatorHome),
            Triple(R.id.iconNavCatalog, R.id.labelNavCatalog, R.id.indicatorCatalog),
            Triple(R.id.iconNavGuide, R.id.labelNavGuide, R.id.indicatorGuide),
            Triple(R.id.iconNavProfile, R.id.labelNavProfile, R.id.indicatorProfile)
        )
        navIds.forEachIndexed { index, ids ->
            val color = if (index == 2) Color.rgb(85, 201, 237) else secondary
            findViewById<TextView>(ids.first).setTextColor(color)
            findViewById<TextView>(ids.second).setTextColor(color)
            findViewById<View>(ids.third).setBackgroundColor(
                if (index == 2) Color.rgb(85, 201, 237) else Color.TRANSPARENT
            )
        }
    }

    private fun applyFilter() {
        val filtered = guides.filter { item ->
            val categoryMatch = activeCategory == "Semua" || item.category == activeCategory
            val q = keyword.lowercase()
            val textMatch = q.isBlank() || listOf(item.title, item.fishType, item.category, item.symptoms, item.causes).any { it.lowercase().contains(q) }
            categoryMatch && textMatch
        }
        adapter.submit(filtered)
        findViewById<TextView>(R.id.tvHasilPanduan).text = "Menampilkan ${filtered.size} dari ${guides.size} panduan"
        findViewById<TextView>(R.id.tvKosongPanduan).visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun showDetail(item: PanduanItem) {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(12))
        }
        fun addSection(title: String, body: String) {
            content.addView(TextView(this).apply {
                text = title
                textSize = 14f
                setTextColor(android.graphics.Color.rgb(96, 194, 230))
                setTypeface(null, android.graphics.Typeface.BOLD)
                setPadding(0, dp(12), 0, dp(4))
            })
            content.addView(TextView(this).apply {
                text = body
                textSize = 13f
                setTextColor(if (isLight) Color.rgb(51, 65, 85) else Color.WHITE)
                setLineSpacing(dp(3).toFloat(), 1f)
            })
        }
        addSection("Gejala", item.symptoms)
        addSection("Kemungkinan Penyebab", item.causes)
        addSection("Langkah Perawatan", item.care)
        addSection("Pencegahan", item.prevention)
        val scroll = android.widget.ScrollView(this).apply { addView(content) }
        val dialog = AlertDialog.Builder(this)
            .setTitle(item.title)
            .setView(scroll)
            .setPositiveButton("Tutup", null)
            .show()
        dialog.window?.setBackgroundDrawable(
            GradientDrawable().apply {
                setColor(if (isLight) Color.WHITE else Color.rgb(14, 27, 48))
                cornerRadius = dp(18).toFloat()
            }
        )
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}

data class PanduanItem(
    val id: Int, val title: String, val fishType: String, val category: String,
    val symptoms: String, val causes: String, val care: String, val prevention: String,
    val imageRes: Int
)

class PanduanAdapter(
    private var items: List<PanduanItem>,
    private val onClick: (PanduanItem) -> Unit
) : RecyclerView.Adapter<PanduanAdapter.GuideHolder>() {
    private var lightTheme = false
    fun setLightTheme(light: Boolean) { lightTheme = light; notifyDataSetChanged() }
    class GuideHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.ivPanduan)
        val category: TextView = view.findViewById(R.id.tvKategoriPanduan)
        val fish: TextView = view.findViewById(R.id.tvJenisIkanPanduan)
        val title: TextView = view.findViewById(R.id.tvJudulPanduan)
        val symptoms: TextView = view.findViewById(R.id.tvGejalaPanduan)
        val steps: TextView = view.findViewById(R.id.tvLangkahPanduan)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GuideHolder = GuideHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_panduan, parent, false))
    override fun getItemCount(): Int = items.size
    override fun onBindViewHolder(holder: GuideHolder, position: Int) {
        val item = items[position]
        holder.image.setImageResource(item.imageRes)
        val context = holder.itemView.context
        val primary = if (lightTheme) Color.rgb(20, 51, 93) else Color.WHITE
        val secondary = if (lightTheme) Color.rgb(100, 116, 139) else Color.rgb(170, 184, 204)
        holder.itemView.background = GradientDrawable().apply {
            setColor(if (lightTheme) Color.WHITE else Color.rgb(16, 30, 53))
            cornerRadius = 18f * context.resources.displayMetrics.density
            setStroke(1, if (lightTheme) Color.rgb(226, 232, 240) else Color.rgb(38, 57, 84))
        }
        holder.category.text = item.category
        holder.fish.text = item.fishType
        holder.title.text = item.title
        holder.title.setTextColor(primary)
        holder.fish.setTextColor(secondary)
        holder.symptoms.text = item.symptoms
        holder.symptoms.setTextColor(secondary)
        holder.steps.text = "Panduan perawatan lengkap  •  Baca selengkapnya  →"
        holder.steps.setTextColor(Color.rgb(48, 160, 205))
        holder.itemView.setOnClickListener { onClick(item) }
    }
    fun submit(newItems: List<PanduanItem>) { items = newItems; notifyDataSetChanged() }
}
