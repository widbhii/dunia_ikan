package com.widya.duniaikan

import android.app.Activity
import android.content.Intent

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
                navigateTo(
                    activity,
                    destination,
                    currentPage
                )
            }
        ).show()
    }

    fun navigateTo(
        activity: Activity,
        destination: String,
        currentPage: String
    ) {
        val target = when (destination) {
            "home" -> MainActivity::class.java
            "catalog" -> KatalogActivity::class.java
            "freshwater" -> AirTawarActivity::class.java
            "saltwater" -> AirLautActivity::class.java
            "guide" -> PanduanActivity::class.java
            "community" -> CommunityActivity::class.java
            "orders" -> OrdersActivity::class.java
            "cart" -> CartActivity::class.java
            "favorites" -> FavoriteActivity::class.java
            "kiko" -> KikoActivity::class.java
            "login" -> LoginActivity::class.java
            "register" -> RegisterActivity::class.java
            "profile" -> ProfileActivity::class.java
            else -> null
        } ?: return

        if (
            destination.equals(currentPage, ignoreCase = true) ||
            activity.javaClass == target
        ) {
            return
        }

        activity.startActivity(
            Intent(activity, target)
        )
    }
}
