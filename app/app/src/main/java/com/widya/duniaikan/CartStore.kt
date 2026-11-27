package com.widya.duniaikan

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object CartStore {
    private const val PREF_NAME = "dunia_ikan_cart"
    private const val KEY_ITEMS = "cart_items"

    data class Item(
        val id: Int,
        val name: String,
        val price: Long,
        val imageUrl: String,
        val category: String,
        val city: String,
        val quantity: Int = 1
    )

    @Synchronized
    fun getAll(context: Context): List<Item> {
        val raw = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ITEMS, "[]") ?: "[]"
        val result = mutableListOf<Item>()
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val o = array.optJSONObject(i) ?: continue
                result.add(Item(
                    id = o.optInt("id"),
                    name = o.optString("name"),
                    price = o.optLong("price"),
                    imageUrl = o.optString("imageUrl"),
                    category = o.optString("category"),
                    city = o.optString("city"),
                    quantity = o.optInt("quantity", 1).coerceAtLeast(1)
                ))
            }
        } catch (_: Exception) { }
        return result
    }

    @Synchronized
    fun add(context: Context, item: Item) {
        val items = getAll(context).toMutableList()
        val index = items.indexOfFirst { it.id == item.id }
        if (index >= 0) items[index] = items[index].copy(quantity = items[index].quantity + 1)
        else items.add(item.copy(quantity = 1))
        save(context, items)
    }

    @Synchronized
    fun changeQuantity(context: Context, id: Int, delta: Int) {
        val items = getAll(context).mapNotNull {
            if (it.id != id) it
            else it.copy(quantity = it.quantity + delta).takeIf { updated -> updated.quantity > 0 }
        }
        save(context, items)
    }

    @Synchronized
    fun remove(context: Context, id: Int) = save(context, getAll(context).filterNot { it.id == id })

    @Synchronized
    fun clear(context: Context) = save(context, emptyList())

    private fun save(context: Context, items: List<Item>) {
        val array = JSONArray()
        items.forEach { item ->
            array.put(JSONObject().apply {
                put("id", item.id)
                put("name", item.name)
                put("price", item.price)
                put("imageUrl", item.imageUrl)
                put("category", item.category)
                put("city", item.city)
                put("quantity", item.quantity)
            })
        }
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_ITEMS, array.toString()).apply()
    }
}
