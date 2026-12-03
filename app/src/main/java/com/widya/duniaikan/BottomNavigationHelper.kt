package com.widya.duniaikan

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.view.View
import android.widget.TextView

object BottomNavigationHelper {

    fun setup(
        activity: Activity,
        bottomNav: View,
        activeTab: String,
        lightTheme: Boolean
    ) {
        val activeColor = if (lightTheme) {
            Color.rgb(0, 119, 182)
        } else {
            Color.rgb(85, 201, 237)
        }

        val inactiveColor = if (lightTheme) {
            Color.rgb(100, 116, 139)
        } else {
            Color.rgb(170, 184, 204)
        }

        val backgroundColor = if (lightTheme) {
            Color.WHITE
        } else {
            Color.rgb(16, 35, 68)
        }

        bottomNav.setBackgroundColor(backgroundColor)

        val tabs = listOf(
            Tab(
                "home",
                R.id.navHome,
                R.id.iconNavHome,
                R.id.labelNavHome,
                R.id.indicatorHome
            ),
            Tab(
                "catalog",
                R.id.navCatalog,
                R.id.iconNavCatalog,
                R.id.labelNavCatalog,
                R.id.indicatorCatalog
            ),
            Tab(
                "guide",
                R.id.navGuide,
                R.id.iconNavGuide,
                R.id.labelNavGuide,
                R.id.indicatorGuide
            ),
            Tab(
                "profile",
                R.id.navProfile,
                R.id.iconNavProfile,
                R.id.labelNavProfile,
                R.id.indicatorProfile
            )
        )

        tabs.forEach { tab ->

            val selected = tab.key == activeTab
            val color = if (selected) activeColor else inactiveColor

            bottomNav.findViewById<TextView>(tab.iconId)
                ?.setTextColor(color)

            bottomNav.findViewById<TextView>(tab.labelId)
                ?.setTextColor(color)

            bottomNav.findViewById<View>(tab.indicatorId)
                ?.apply {
                    visibility = if (selected) {
                        View.VISIBLE
                    } else {
                        View.INVISIBLE
                    }
                    setBackgroundColor(activeColor)
                }

            bottomNav.findViewById<View>(tab.containerId)
                ?.setOnClickListener {

                    when (tab.key) {
                        "home" -> {
                            if (activity !is MainActivity) {
                                activity.startActivity(
                                    Intent(activity, MainActivity::class.java)
                                )
                            }
                        }

                        "catalog" -> {
                            if (activity !is KatalogActivity) {
                                activity.startActivity(
                                    Intent(activity, KatalogActivity::class.java)
                                )
                            }
                        }

                        "guide" -> {
                            if (activity !is PanduanActivity) {
                                activity.startActivity(
                                    Intent(activity, PanduanActivity::class.java)
                                )
                            }
                        }

                        "profile" -> {
                            if (activity !is ProfileActivity) {
                                activity.startActivity(
                                    Intent(activity, ProfileActivity::class.java)
                                )
                            }
                        }
                    }
                }
        }
    }

    private data class Tab(
        val key: String,
        val containerId: Int,
        val iconId: Int,
        val labelId: Int,
        val indicatorId: Int
    )
}
