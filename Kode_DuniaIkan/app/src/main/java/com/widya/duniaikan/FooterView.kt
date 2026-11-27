package com.widya.duniaikan

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

object FooterView {

    fun create(
        context: Context,
        isLight: Boolean,
        onNavigate: (String, String) -> Unit
    ): View {

        val density =
            context.resources.displayMetrics.density

        fun dp(value: Int): Int =
            (value * density).toInt()

        val primary =
            if (isLight) Color.rgb(25, 30, 40)
            else Color.WHITE

        val secondary =
            if (isLight) Color.rgb(100, 100, 110)
            else Color.rgb(170, 184, 204)

        val background = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            if (isLight) {
                intArrayOf(
                    Color.rgb(251, 248, 255),
                    Color.WHITE,
                    Color.rgb(241, 247, 254)
                )
            } else {
                intArrayOf(
                    Color.rgb(7, 11, 20),
                    Color.rgb(8, 15, 31),
                    Color.rgb(9, 20, 43)
                )
            }
        )

        val footer = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                dp(16),
                dp(45),
                dp(16),
                0
            )
            this.background = background
            tag = "dunia_ikan_footer"
        }

        // -----------------------------------------------------
        // BRAND
        // -----------------------------------------------------

        val logo = android.widget.ImageView(context).apply {
            setImageResource(
                if (isLight) {
                    R.drawable.brand_logo_dark
                } else {
                    R.drawable.brand_logo_white
                }
            )

            scaleType =
                android.widget.ImageView.ScaleType.FIT_START

            contentDescription = "Dunia Ikan"

            layoutParams = LinearLayout.LayoutParams(
                dp(125),
                dp(48)
            )
        }

        footer.addView(logo)

        val description = TextView(context).apply {
            text =
                "Marketplace ikan hias & mutasi genetik " +
                        "(morph) captive-bred pertama di Indonesia " +
                        "dengan garansi ikan hidup 100% sampai tujuan."

            textSize = 12f
            setTextColor(secondary)
            setLineSpacing(dp(3).toFloat(), 1f)

            layoutParams =
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = dp(12)
                }
        }

        footer.addView(description)

        // -----------------------------------------------------
        // STATISTIK PENGUNJUNG
        // -----------------------------------------------------

        val visitorTitle = TextView(context).apply {
            text = "Pengunjung Website"
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(primary)
        }

        footer.addView(
            visitorTitle,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(20)
            }
        )

        fun visitorRow(label: String): View {

            val row = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val labelView = TextView(context).apply {
                text = label
                textSize = 12f
                setTextColor(secondary)
            }

            val valueView = TextView(context).apply {
                text = "—"
                textSize = 12f
                setTextColor(primary)
                gravity = Gravity.END
            }

            row.addView(
                labelView,
                LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            )

            row.addView(valueView)

            return row
        }

        val visitorRows = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
        }

        visitorRows.addView(
            visitorRow("Pengunjung Hari ini :")
        )

        visitorRows.addView(
            visitorRow("Pengunjung Bulan ini :")
        )

        visitorRows.addView(
            visitorRow("Pengunjung Tahun ini :")
        )

        footer.addView(
            visitorRows,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(8)
            }
        )

        // -----------------------------------------------------
        // SECTION HELPER
        // -----------------------------------------------------

        fun makeSection(
            title: String,
            links: List<Pair<String, () -> Unit>>
        ): LinearLayout {

            val section = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
            }

            val heading = TextView(context).apply {
                text = title.uppercase()
                textSize = 12f
                setTypeface(null, Typeface.BOLD)
                setTextColor(primary)
            }

            section.addView(heading)

            links.forEach { item ->

                val link = TextView(context).apply {
                    text = item.first
                    textSize = 13f
                    setTextColor(secondary)
                    setPadding(0, dp(7), 0, dp(7))

                    setOnClickListener {
                        item.second.invoke()
                    }
                }

                section.addView(link)
            }

            return section
        }

        fun addColumn(
            row: LinearLayout,
            section: View,
            first: Boolean
        ) {
            row.addView(
                section,
                LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                ).apply {
                    if (!first) {
                        marginStart = dp(12)
                    }
                }
            )
        }

        // -----------------------------------------------------
        // KOLEKSI + NEWSLETTER
        // -----------------------------------------------------

        val firstRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val collection = makeSection(
            "Koleksi",
            listOf(
                "Air Tawar" to {
                    onNavigate("water", "freshwater")
                },
                "Air Laut" to {
                    onNavigate("water", "saltwater")
                },
                "Air Payau" to {
                    onNavigate("water", "brackish")
                },
                "Arwana & Predator" to {
                    onNavigate("search", "arwana")
                },
                "Cupang & Channa" to {
                    onNavigate("search", "cupang")
                },
                "Aquascape" to {
                    onNavigate("category", "aquascape")
                }
            )
        )

        val newsletter = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
        }

        val newsletterTitle = TextView(context).apply {
            text = "NEWSLETTER"
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(primary)
        }

        newsletter.addView(newsletterTitle)

        val email = EditText(context).apply {
            hint = "Masukkan Alamat Email"
            textSize = 12f
            setSingleLine(true)
            setTextColor(primary)
            setHintTextColor(secondary)
            setPadding(
                dp(8),
                dp(5),
                dp(4),
                dp(5)
            )
            setBackgroundColor(Color.TRANSPARENT)
        }

        val emailLine = View(context).apply {
            setBackgroundColor(
                if (isLight) {
                    Color.rgb(210, 210, 215)
                } else {
                    Color.rgb(70, 80, 100)
                }
            )
        }

        newsletter.addView(
            email,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(42)
            ).apply {
                topMargin = dp(10)
            }
        )

        newsletter.addView(
            emailLine,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(1)
            )
        )

        val signup = TextView(context).apply {
            text = "Daftar"
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(primary)
            setPadding(0, dp(10), 0, dp(8))

            setOnClickListener {

                if (
                    email.text.toString().trim().isBlank() ||
                    !android.util.Patterns.EMAIL_ADDRESS
                        .matcher(email.text.toString().trim())
                        .matches()
                ) {
                    email.error = "Masukkan alamat email yang valid"
                } else {
                    Toast.makeText(
                        context,
                        "Terima kasih telah mendaftar!",
                        Toast.LENGTH_SHORT
                    ).show()

                    email.setText("")
                }
            }
        }

        newsletter.addView(signup)

        addColumn(firstRow, collection, true)
        addColumn(firstRow, newsletter, false)

        footer.addView(
            firstRow,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(48)
            }
        )

        // -----------------------------------------------------
        // TERHUBUNG + BANTUAN
        // -----------------------------------------------------

        val secondRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val connect = makeSection(
            "Terhubung",
            listOf(
                "Instagram" to {
                    onNavigate(
                        "social",
                        "https://instagram.com"
                    )
                },
                "Facebook" to {
                    onNavigate(
                        "social",
                        "https://facebook.com"
                    )
                },
                "Twitter" to {
                    onNavigate(
                        "social",
                        "https://twitter.com"
                    )
                },
                "TikTok" to {
                    onNavigate(
                        "social",
                        "https://tiktok.com"
                    )
                }
            )
        )

        val support = makeSection(
            "Bantuan",
            listOf(
                "Chat Global Komunitas" to {
                    onNavigate("community", "")
                },
                "Layanan 24/7" to {
                    onNavigate("guide", "")
                },
                "Garansi Ikan Hidup" to {
                    onNavigate("guide", "")
                },
                "Syarat & Ketentuan" to {
                    onNavigate("guide", "")
                },
                "Kebijakan Privasi" to {
                    onNavigate("guide", "")
                }
            )
        )

        addColumn(secondRow, connect, true)
        addColumn(secondRow, support, false)

        footer.addView(
            secondRow,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(40)
                bottomMargin = dp(48)
            }
        )

        // -----------------------------------------------------
        // GARIS PEMBATAS
        // -----------------------------------------------------

        footer.addView(
            View(context).apply {
                setBackgroundColor(
                    if (isLight) {
                        Color.rgb(225, 228, 235)
                    } else {
                        Color.rgb(40, 52, 72)
                    }
                )
            },
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(1)
            )
        )

        // -----------------------------------------------------
        // COPYRIGHT
        // -----------------------------------------------------

        val copyright = TextView(context).apply {
            text =
                "© Copyright 2026. Dunia Ikan All Rights Reserved."

            textSize = 12f
            setTextColor(secondary)
            gravity = Gravity.CENTER
        }

        footer.addView(
            copyright,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(28)
            }
        )

        val powered = TextView(context).apply {
            text = "Powered By duniaikan.com"
            textSize = 12f
            setTextColor(secondary)
            gravity = Gravity.CENTER
        }

        footer.addView(
            powered,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(12)
                bottomMargin = dp(35)
            }
        )

        // -----------------------------------------------------
        // WORDMARK BESAR DI BAGIAN PALING BAWAH
        // -----------------------------------------------------

        val wordmark = TextView(context).apply {
            text = "Duniaikan"
            textSize = 73f
            setTypeface(
                Typeface.create(
                    "sans-serif",
                    Typeface.NORMAL
                )
            )

            gravity = Gravity.CENTER
            maxLines = 1
            includeFontPadding = false

            setTextColor(
                if (isLight) {
                    Color.rgb(218, 221, 229)
                } else {
                    Color.rgb(35, 48, 70)
                }
            )

            alpha = 0.75f
        }

        footer.addView(
            wordmark,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(100)
            )
        )

        return footer
    }
}
