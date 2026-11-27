package com.widya.duniaikan

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.activity.ComponentActivity
import java.text.NumberFormat
import java.util.Locale

class FavoriteActivity:ComponentActivity(){
 private var light=true; private lateinit var list:LinearLayout; private lateinit var root:LinearLayout
 private val bg get()=if(light) Color.rgb(247,250,253) else Color.rgb(8,20,38)
 private val surface get()=if(light) Color.WHITE else Color.rgb(16,35,60)
 private val ink get()=if(light) Color.rgb(20,51,93) else Color.WHITE
 private val muted get()=if(light) Color.rgb(100,116,139) else Color.rgb(170,184,204)
 private val money=NumberFormat.getCurrencyInstance(Locale("in","ID")).apply{maximumFractionDigits=0}
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);light=getSharedPreferences("dunia_ikan_theme",MODE_PRIVATE).getBoolean("light",false); build(); render()}
 override fun onResume(){super.onResume();val saved=getSharedPreferences("dunia_ikan_theme",MODE_PRIVATE).getBoolean("light",false);if(::root.isInitialized&&saved!=light){light=saved;build()};if(::list.isInitialized)render()}
 private fun build(){root=LinearLayout(this).apply{orientation=1;setPadding(d(20),d(18),d(20),d(20));setBackgroundColor(bg)}
 val header=LinearLayout(this).apply{orientation=0;gravity=Gravity.CENTER_VERTICAL}; header.addView(label("‹",34,ink,true).apply{gravity=Gravity.CENTER;setOnClickListener{finish()}},LinearLayout.LayoutParams(d(42),d(48))); header.addView(label("Produk Favorit",22,ink,true),LinearLayout.LayoutParams(0,-2,1f)); header.addView(label("Hapus semua",12,Color.rgb(0,119,182),true).apply{setOnClickListener{FavoriteStore.clear(this@FavoriteActivity);render()}});root.addView(header);root.addView(label("Koleksi ikan hias yang kamu sukai",13,muted).apply{setPadding(d(42),0,0,d(18))})
 val scroll=ScrollView(this);list=LinearLayout(this).apply{orientation=1};scroll.addView(list);root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f));setContentView(root)}
 private fun render(){list.removeAllViews();val items=FavoriteStore.getAll(this);if(items.isEmpty()){list.addView(LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER;setPadding(d(20),d(70),d(20),d(70));addView(label("♡",54,muted).apply{gravity=Gravity.CENTER});addView(label("Belum ada produk favorit",18,ink,true).apply{gravity=Gravity.CENTER;setPadding(0,d(12),0,d(6))});addView(label("Tekan ikon hati pada produk di katalog untuk menyimpannya.",13,muted).apply{gravity=Gravity.CENTER})});return}
 items.forEach{p->val card=LinearLayout(this).apply{orientation=1;setPadding(d(16),d(14),d(16),d(14));background=round(surface,16)};card.addView(label(p.name,16,ink,true));card.addView(label("${p.category} • ${p.city}",12,muted).apply{setPadding(0,d(5),0,d(8))});card.addView(label(money.format(p.price),15,Color.rgb(0,119,182),true));val row=LinearLayout(this).apply{orientation=0;gravity=Gravity.CENTER_VERTICAL};row.addView(label("+ Keranjang",13,Color.WHITE,true).apply{gravity=Gravity.CENTER;background=round(Color.rgb(0,119,182),10);setPadding(d(14),d(10),d(14),d(10));setOnClickListener{CartStore.add(this@FavoriteActivity,CartStore.Item(p.id,p.name,p.price,p.imageUrl,p.category,p.city));Toast.makeText(this@FavoriteActivity,"Ditambahkan ke keranjang",Toast.LENGTH_SHORT).show()}});row.addView(View(this),LinearLayout.LayoutParams(0,1,1f));row.addView(label("Hapus",13,Color.rgb(220,65,65),true).apply{setOnClickListener{FavoriteStore.remove(this@FavoriteActivity,p.id);render()}});card.addView(row,LinearLayout.LayoutParams(-1,-2).apply{topMargin=d(12)});list.addView(card,LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=d(12)})}}
 private fun label(s:String,size:Int,c:Int,b:Boolean=false)=TextView(this).apply{text=s;textSize=size.toFloat();setTextColor(c);if(b)typeface=Typeface.DEFAULT_BOLD}
 private fun round(c:Int,r:Int)=GradientDrawable().apply{setColor(c);cornerRadius=d(r).toFloat()}
 private fun d(v:Int)=(v*resources.displayMetrics.density).toInt()
}
