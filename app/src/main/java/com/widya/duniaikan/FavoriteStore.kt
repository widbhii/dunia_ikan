package com.widya.duniaikan

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object FavoriteStore {

    private const val PREFS = "dunia_ikan_favorites"
    private const val KEY = "items"

    data class Item(
        val id: Int,
        val name: String,
        val price: Long,
        val imageUrl: String,
        val category: String,
        val city: String
    )

    @Synchronized
    fun getAll(context: Context): List<Item> {

        val raw = context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        ).getString(KEY, "[]") ?: "[]"

        val result = mutableListOf<Item>()

        try {
            val array = JSONArray(raw)

            for (i in 0 until array.length()) {

                val obj = array.optJSONObject(i) ?: continue

                result.add(
                    Item(
                        obj.optInt("id"),
                        obj.optString("name"),
                        obj.optLong("price"),
                        obj.optString("imageUrl"),
                        obj.optString("category"),
                        obj.optString("city")
                    )
                )
            }

        } catch (_: Exception) {
        }

        return result
    }

    fun contains(
        context: Context,
        id: Int
    ): Boolean {
        return getAll(context).any { it.id == id }
    }

    @Synchronized
    fun toggle(
        context: Context,
        item: Item
    ): Boolean {

        val items = getAll(context).toMutableList()

        val index = items.indexOfFirst {
            it.id == item.id
        }

        val added = index < 0

        if (added) {
            items.add(item)
        } else {
            items.removeAt(index)
        }

        save(context, items)

        return added
    }

    @Synchronized
    fun remove(
        context: Context,
        id: Int
    ) {
        save(
            context,
            getAll(context).filterNot { it.id == id }
        )
    }

    @Synchronized
    fun clear(context: Context) {
        save(context, emptyList())
    }

    private fun save(
        context: Context,
        items: List<Item>
    ) {

        val array = JSONArray()

        items.forEach { item ->

            array.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("name", item.name)
                    put("price", item.price)
                    put("imageUrl", item.imageUrl)
                    put("category", item.category)
                    put("city", item.city)
                }
            )
        }

        context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        ).edit()
            .putString(KEY, array.toString())
            .apply()
    }
}
