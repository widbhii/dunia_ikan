package com.widya.duniaikan

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.flexbox.FlexboxLayout

class PanduanActivity : ComponentActivity() {

    private lateinit var adapter: PanduanAdapter
    private lateinit var prefs: android.content.SharedPreferences

    private var activeCategory = "Semua"
    private var keyword = ""
    private var isLight = false

    private val guides = listOf(

        PanduanItem(
            1,
            "Pencegahan & Pengobatan White Spot (Ich / Bintik Putih)",
            "Semua Ikan Air Tawar",
            "Penyakit Parasit",
            "Muncul bintik-bintik putih kecil mirip taburan garam di badan, ekor, dan sirip. Ikan tampak gelisah dan sering menggesekkan badan ke batu, substrat, atau kaca.",
            "Infeksi protozoa ektoparasit Ichthyophthirius multifiliis yang dapat terpicu perubahan suhu drastis atau stres setelah pergantian air besar.",
            "1. Naikkan suhu air bertahap menjadi 29–30°C menggunakan heater.\n2. Gunakan garam ikan non-yodium sesuai takaran yang aman untuk spesies.\n3. Sifon kotoran dasar dan ganti air secara berkala.\n4. Tingkatkan aerasi oksigen.",
            "Jaga suhu stabil dan karantina ikan baru minimal 7–10 hari.",
            R.drawable.cupang_halfmoon
        ),

        PanduanItem(
            2,
            "Mengatasi Penyakit Busuk Sirip (Fin Rot) & Ekor Robek",
            "Ikan Cupang, Guppy, Channa, Ikan Hias",
            "Infeksi Bakteri / Jamur",
            "Tepi sirip atau ekor terlihat terkikis, berjumbai, berwarna putih kusam atau kemerahan. Ikan tampak kurang aktif.",
            "Bakteri Aeromonas atau Pseudomonas dapat berkembang saat kualitas air menurun, amonia menumpuk, atau ikan mengalami luka.",
            "1. Pindahkan ikan ke wadah karantina berair bersih.\n2. Jaga kualitas air dan kebersihan wadah.\n3. Gunakan perawatan yang sesuai dengan penyebab dan anjuran ahli ikan.\n4. Pantau kondisi sirip setiap hari.",
            "Sifon sisa kotoran secara berkala dan hindari memberi makan berlebihan.",
            R.drawable.cupang_plakat
        ),

        PanduanItem(
            3,
            "Gangguan Kantung Kemih (Swim Bladder Disorder)",
            "Ikan Mas Koki, Cupang, Guppy",
            "Gangguan Pencernaan & Organ",
            "Ikan berenang miring atau terbalik, sulit menyelam, selalu terdorong ke permukaan, atau diam tenggelam di dasar tank.",
            "Dapat berkaitan dengan konstipasi, pakan kering yang mengembang, udara yang tertelan saat makan, atau gangguan organ dalam.",
            "1. Amati pola makan dan perilaku ikan.\n2. Pastikan kualitas air tetap stabil.\n3. Berikan pakan sesuai jenis ikan dan hindari overfeeding.\n4. Jika gejala menetap, konsultasikan dengan tenaga berpengalaman.",
            "Rendam pelet kering sebelum diberikan bila sesuai jenis pakan dan variasikan diet secara tepat.",
            R.drawable.mas_koki_oranda
        ),

        PanduanItem(
            4,
            "Kualitas Air Buruk & Keracunan Amonia",
            "Semua Ikan Air Tawar & Aquascape",
            "Kualitas Air & Filter",
            "Ikan megap-megap di permukaan, insang bergerak cepat, lesu, atau kehilangan nafsu makan.",
            "Penumpukan amonia dapat terjadi akibat filtrasi biologis belum matang, sisa pakan, kotoran, atau kepadatan ikan terlalu tinggi.",
            "1. Uji kadar amonia, nitrit, dan pH air.\n2. Lakukan penggantian air sebagian dengan air yang sudah diberi dechlorinator.\n3. Kurangi pemberian pakan sementara.\n4. Pastikan filter dan aerasi bekerja baik.",
            "Rawat filter secara benar, jangan mencuci media biologis dengan air keran berklorin, dan jangan memberi pakan berlebihan.",
            R.drawable.channa_auranti
        )
    )

    private val categories = listOf(
        "Semua",
        "Penyakit Parasit",
        "Infeksi Bakteri / Jamur",
        "Gangguan Pencernaan & Organ",
        "Kualitas Air & Filter"
    )

    // =========================================================
    // LIFECYCLE
    // =========================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_panduan)

        prefs = getSharedPreferences(
            "dunia_ikan_theme",
            Context.MODE_PRIVATE
        )

        isLight = prefs.getBoolean("light", false)

        val list = findViewById<RecyclerView>(R.id.rvPanduan)

        list.layoutManager = LinearLayoutManager(this)
        list.isNestedScrollingEnabled = false

        adapter = PanduanAdapter(emptyList()) {
            showDetail(it)
        }

        list.adapter = adapter

        findViewById<TextView>(R.id.tvJumlahPanduan).text =
            "${guides.size} panduan aktif"

        setupSearch()
        setupCategoryChips()
        setupGlobalSearchButton()

        applyTheme()
        applyFilter()

        GlobalNavbar.setup(this, "guide")
    }

    override fun onResume() {
        super.onResume()

        if (!::prefs.isInitialized || !::adapter.isInitialized) return

        val savedLight = prefs.getBoolean("light", false)

        if (savedLight != isLight) {
            isLight = savedLight
            applyTheme()
        }

        GlobalNavbar.setup(this, "guide")
    }

    // =========================================================
    // SEARCH
    // =========================================================

    private fun setupSearch() {
        findViewById<EditText>(R.id.etCariPanduan)
            .addTextChangedListener(object : TextWatcher {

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
                    keyword = s?.toString()?.trim().orEmpty()
                    applyFilter()
                }

                override fun afterTextChanged(s: Editable?) = Unit
            })
    }

    private fun setupGlobalSearchButton() {
        findViewById<View>(R.id.btnSearch)?.setOnClickListener {

            val field = findViewById<EditText>(R.id.etCariPanduan)

            field.requestFocus()

            findViewById<ScrollView>(R.id.panduanScroll)
                .smoothScrollTo(0, 0)

            field.post {
                val keyboard = getSystemService(
                    INPUT_METHOD_SERVICE
                ) as InputMethodManager

                keyboard.showSoftInput(
                    field,
                    InputMethodManager.SHOW_IMPLICIT
                )
            }
        }
    }

    // =========================================================
    // CATEGORY CHIPS
    // =========================================================

    private fun setupCategoryChips() {

        val section = findViewById<View>(R.id.panduanSection)
        val title = findViewById<TextView>(R.id.tvTopikPanduan)

        val chipContainer = findViewById<FlexboxLayout>(
            R.id.containerKategoriPanduan
        )

        section.visibility = View.VISIBLE
        title.visibility = View.VISIBLE
        chipContainer.visibility = View.VISIBLE

        chipContainer.removeAllViews()

        categories.forEach { category ->

            val chip = Button(this).apply {

                text = category
                isAllCaps = false
                textSize = 11f

                setPadding(
                    dp(12),
                    0,
                    dp(12),
                    0
                )

                minHeight = dp(38)
                minimumHeight = dp(38)
                minWidth = 0
                stateListAnimator = null

                setOnClickListener {
                    activeCategory = category
                    updateCategoryChips()
                    applyFilter()
                }
            }

            val params = FlexboxLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                dp(38)
            ).apply {
                setMargins(
                    0,
                    0,
                    dp(8),
                    dp(8)
                )
            }

            chipContainer.addView(chip, params)
        }

        updateCategoryChips()

        chipContainer.requestLayout()
        section.requestLayout()
    }

    private fun updateCategoryChips() {

        val container = findViewById<FlexboxLayout>(
            R.id.containerKategoriPanduan
        )

        for (i in 0 until container.childCount) {

            val chip = container.getChildAt(i) as? Button
                ?: continue

            val selected = chip.text.toString() == activeCategory

            val chipBackground = GradientDrawable().apply {

                cornerRadius = dp(20).toFloat()

                setColor(
                    when {
                        isLight && selected ->
                            Color.rgb(20, 51, 93)

                        isLight ->
                            Color.rgb(226, 235, 247)

                        selected ->
                            Color.rgb(48, 160, 205)

                        else ->
                            Color.rgb(24, 43, 68)
                    }
                )
            }

            chip.background = chipBackground

            chip.setTextColor(
                when {
                    isLight && selected -> Color.WHITE
                    isLight -> Color.rgb(20, 51, 93)
                    else -> Color.WHITE
                }
            )
        }
    }

    // =========================================================
    // THEME
    // =========================================================

    private fun applyTheme() {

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

        val page = if (isLight) {
            Color.rgb(249, 247, 255)
        } else {
            Color.rgb(7, 19, 38)
        }

        findViewById<View>(R.id.panduanRoot)
            .setBackgroundColor(page)

        findViewById<View>(R.id.panduanScroll)
            .setBackgroundColor(page)

        findViewById<View>(R.id.panduanContent)
            .setBackgroundColor(page)

        findViewById<View>(R.id.panduanSection)
            .apply {
                visibility = View.VISIBLE
                setBackgroundColor(page)
            }

        findViewById<View>(R.id.rvPanduan)
            .setBackgroundColor(page)

        findViewById<TextView>(R.id.tvTopikPanduan)
            .apply {
                visibility = View.VISIBLE
                setTextColor(primary)
            }

        findViewById<TextView>(R.id.tvSemuaPanduan)
            .setTextColor(primary)

        findViewById<TextView>(R.id.tvHasilPanduan)
            .setTextColor(secondary)

        findViewById<TextView>(R.id.tvKosongPanduan)
            .setTextColor(secondary)

        findViewById<TextView>(R.id.tvJumlahPanduan)
            .setTextColor(Color.rgb(214, 231, 246))

        findViewById<EditText>(R.id.etCariPanduan).apply {

            setTextColor(
                if (isLight) {
                    Color.rgb(16, 35, 61)
                } else {
                    Color.WHITE
                }
            )

            setHintTextColor(
                if (isLight) {
                    Color.rgb(117, 132, 154)
                } else {
                    Color.rgb(170, 184, 204)
                }
            )
        }

        updateCategoryChips()

        if (::adapter.isInitialized) {
            adapter.setLightTheme(isLight)
        }
    }

    // =========================================================
    // FILTER
    // =========================================================

    private fun applyFilter() {

        val query = keyword.lowercase()

        val filtered = guides.filter { item ->

            val categoryMatch =
                activeCategory == "Semua" ||
                        item.category == activeCategory

            val textMatch =
                query.isBlank() ||
                        listOf(
                            item.title,
                            item.fishType,
                            item.category,
                            item.symptoms,
                            item.causes,
                            item.care,
                            item.prevention
                        ).any {
                            it.lowercase().contains(query)
                        }

            categoryMatch && textMatch
        }

        adapter.submit(filtered)

        findViewById<TextView>(R.id.tvHasilPanduan).text =
            "Menampilkan ${filtered.size} dari ${guides.size} panduan"

        findViewById<TextView>(R.id.tvKosongPanduan).visibility =
            if (filtered.isEmpty()) {
                View.VISIBLE
            } else {
                View.GONE
            }
    }

    // =========================================================
    // DETAIL PANDUAN
    // =========================================================

    private fun showDetail(item: PanduanItem) {

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL

            setPadding(
                dp(20),
                dp(8),
                dp(20),
                dp(12)
            )
        }

        fun addSection(
            title: String,
            body: String
        ) {

            content.addView(
                TextView(this).apply {
                    text = title
                    textSize = 14f

                    setTextColor(
                        Color.rgb(96, 194, 230)
                    )

                    setTypeface(
                        null,
                        Typeface.BOLD
                    )

                    setPadding(
                        0,
                        dp(12),
                        0,
                        dp(4)
                    )
                }
            )

            content.addView(
                TextView(this).apply {
                    text = body
                    textSize = 13f

                    setTextColor(
                        if (isLight) {
                            Color.rgb(51, 65, 85)
                        } else {
                            Color.WHITE
                        }
                    )

                    setLineSpacing(
                        dp(3).toFloat(),
                        1f
                    )
                }
            )
        }

        addSection("Jenis Ikan", item.fishType)
        addSection("Kategori", item.category)
        addSection("Gejala", item.symptoms)
        addSection("Kemungkinan Penyebab", item.causes)
        addSection("Langkah Perawatan", item.care)
        addSection("Pencegahan", item.prevention)

        val scroll = ScrollView(this).apply {
            addView(content)
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle(item.title)
            .setView(scroll)
            .setPositiveButton("Tutup", null)
            .create()

        dialog.setOnShowListener {

            dialog.window?.setBackgroundDrawable(
                GradientDrawable().apply {

                    setColor(
                        if (isLight) {
                            Color.WHITE
                        } else {
                            Color.rgb(14, 27, 48)
                        }
                    )

                    cornerRadius = dp(18).toFloat()
                }
            )

            dialog.getButton(
                AlertDialog.BUTTON_POSITIVE
            )?.setTextColor(
                if (isLight) {
                    Color.rgb(20, 51, 93)
                } else {
                    Color.rgb(96, 194, 230)
                }
            )
        }

        dialog.show()
    }

    // =========================================================
    // UTILITY
    // =========================================================

    private fun dp(value: Int): Int {
        return (
                value * resources.displayMetrics.density
                ).toInt()
    }
}

// =============================================================
// DATA MODEL
// =============================================================

data class PanduanItem(
    val id: Int,
    val title: String,
    val fishType: String,
    val category: String,
    val symptoms: String,
    val causes: String,
    val care: String,
    val prevention: String,
    val imageRes: Int
)

// =============================================================
// RECYCLER VIEW ADAPTER
// =============================================================

class PanduanAdapter(
    private var items: List<PanduanItem>,
    private val onClick: (PanduanItem) -> Unit
) : RecyclerView.Adapter<PanduanAdapter.GuideHolder>() {

    private var lightTheme = false

    fun setLightTheme(light: Boolean) {
        lightTheme = light
        notifyDataSetChanged()
    }

    class GuideHolder(view: View) :
        RecyclerView.ViewHolder(view) {

        val image: android.widget.ImageView =
            view.findViewById(R.id.ivPanduan)

        val category: TextView =
            view.findViewById(R.id.tvKategoriPanduan)

        val fish: TextView =
            view.findViewById(R.id.tvJenisIkanPanduan)

        val title: TextView =
            view.findViewById(R.id.tvJudulPanduan)

        val symptoms: TextView =
            view.findViewById(R.id.tvGejalaPanduan)

        val steps: TextView =
            view.findViewById(R.id.tvLangkahPanduan)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): GuideHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.item_panduan,
                parent,
                false
            )

        return GuideHolder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(
        holder: GuideHolder,
        position: Int
    ) {

        val item = items[position]
        val context = holder.itemView.context

        val primary = if (lightTheme) {
            Color.rgb(20, 51, 93)
        } else {
            Color.WHITE
        }

        val secondary = if (lightTheme) {
            Color.rgb(100, 116, 139)
        } else {
            Color.rgb(170, 184, 204)
        }

        holder.itemView.background =
            GradientDrawable().apply {

                setColor(
                    if (lightTheme) {
                        Color.WHITE
                    } else {
                        Color.rgb(16, 30, 53)
                    }
                )

                cornerRadius =
                    18f * context.resources.displayMetrics.density

                setStroke(
                    dp(context, 1),
                    if (lightTheme) {
                        Color.rgb(226, 232, 240)
                    } else {
                        Color.rgb(38, 57, 84)
                    }
                )
            }

        holder.image.setImageResource(item.imageRes)

        holder.category.text = item.category
        holder.fish.text = item.fishType
        holder.title.text = item.title
        holder.symptoms.text = item.symptoms

        holder.steps.text =
            "Panduan perawatan lengkap  •  Baca selengkapnya  →"

        holder.title.setTextColor(primary)
        holder.fish.setTextColor(secondary)
        holder.symptoms.setTextColor(secondary)

        holder.category.setTextColor(
            Color.rgb(48, 160, 205)
        )

        holder.steps.setTextColor(
            Color.rgb(48, 160, 205)
        )

        holder.itemView.setOnClickListener {
            onClick(item)
        }
    }

    fun submit(newItems: List<PanduanItem>) {
        items = newItems
        notifyDataSetChanged()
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
