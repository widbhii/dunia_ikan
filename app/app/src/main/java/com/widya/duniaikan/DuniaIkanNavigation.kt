package com.widya.duniaikan

import android.app.Activity
import android.content.Intent

/** Satu pintu navigasi untuk drawer di seluruh halaman utama. */
object DuniaIkanNavigation {
    fun showSidebar(
        activity: Activity,
        isLightTheme: () -> Boolean,
        toggleTheme: () -> Unit,
        currentPage: String
    ) {
        SidebarDrawer(
            activity = activity,
            isDark = { !isLightTheme() },
            onToggleTheme = toggleTheme,
            onNavigate = { destination ->
                navigate(activity, destination, currentPage)
            }
        ).show()
    }

    private fun navigate(activity: Activity, destination: String, currentPage: String) {
        val target = when (destination) {
            "home" -> MainActivity::class.java
            "catalog" -> KatalogActivity::class.java
            "freshwater" -> AirTawarActivity::class.java
            "saltwater" -> AirLautActivity::class.java
            "guide" -> PanduanActivity::class.java
            "community" -> CommunityActivity::class.java
            "orders" -> CartActivity::class.java
            "favorites" -> FavoriteActivity::class.java
            "kiko" -> KikoActivity::class.java
            "login" -> LoginActivity::class.java
            "register" -> RegisterActivity::class.java
            else -> null
        } ?: return

        if (destination == currentPage || activity.javaClass == target) return
        activity.startActivity(Intent(activity, target))
    }
}
