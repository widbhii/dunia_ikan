package com.widya.duniaikan

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object OrderStore {

    private const val PREF_NAME = "dunia_ikan_orders"
    private const val KEY_ORDERS = "orders"

    data class OrderItem(
        val id: Int,
        val name: String,
        val price: Long,
        val imageUrl: String,
        val category: String,
        val city: String,
        val quantity: Int
    )

    data class Order(
        val id: String,
        val buyerEmail: String,
        val createdAt: Long,
        val status: String,
        val items: List<OrderItem>,
        val buyerName: String = "",
        val buyerPhone: String = "",
        val shippingAddress: String = "",
        val paymentMethod: String = "Belum dipilih"
    ) {
        val total: Long
            get() = items.sumOf {
                it.price * it.quantity
            }
    }

    @Synchronized
    fun getAll(
        context: Context,
        email: String? = null
    ): List<Order> {

        val raw = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        ).getString(KEY_ORDERS, "[]") ?: "[]"

        val result = mutableListOf<Order>()

        try {
            val array = JSONArray(raw)

            for (i in 0 until array.length()) {

                val obj = array.optJSONObject(i) ?: continue

                val itemArray = obj.optJSONArray("items")
                    ?: JSONArray()

                val items = mutableListOf<OrderItem>()

                for (j in 0 until itemArray.length()) {

                    val item = itemArray.optJSONObject(j)
                        ?: continue

                    items.add(
                        OrderItem(
                            id = item.optInt("id"),
                            name = item.optString("name"),
                            price = item.optLong("price"),
                            imageUrl = item.optString("imageUrl"),
                            category = item.optString("category"),
                            city = item.optString("city"),
                            quantity = item.optInt(
                                "quantity",
                                1
                            ).coerceAtLeast(1)
                        )
                    )
                }

                val order = Order(
                    id = obj.optString("id"),
                    buyerEmail = obj.optString("buyerEmail"),
                    createdAt = obj.optLong("createdAt"),
                    status = obj.optString(
                        "status",
                        "Menunggu Pembayaran"
                    ),
                    items = items,
                    buyerName = obj.optString("buyerName"),
                    buyerPhone = obj.optString("buyerPhone"),
                    shippingAddress = obj.optString("shippingAddress"),
                    paymentMethod = obj.optString(
                        "paymentMethod",
                        "Belum dipilih"
                    )
                )

                if (
                    email == null ||
                    order.buyerEmail.equals(email, true)
                ) {
                    result.add(order)
                }
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }

        return result.sortedByDescending {
            it.createdAt
        }
    }

    @Synchronized
    fun create(
        context: Context,
        email: String,
        cartItems: List<CartStore.Item>,
        buyerName: String,
        buyerPhone: String,
        shippingAddress: String,
        paymentMethod: String
    ): Order? {

        if (cartItems.isEmpty()) return null

        if (
            buyerName.isBlank() ||
            buyerPhone.isBlank() ||
            shippingAddress.isBlank() ||
            paymentMethod.isBlank()
        ) {
            return null
        }

        val orderItems = cartItems.map {
            OrderItem(
                id = it.id,
                name = it.name,
                price = it.price,
                imageUrl = it.imageUrl,
                category = it.category,
                city = it.city,
                quantity = it.quantity
            )
        }

        val timestamp = System.currentTimeMillis()

        val order = Order(
            id = "DI${timestamp.toString().takeLast(8)}",
            buyerEmail = email,
            createdAt = timestamp,
            status = "Menunggu Pembayaran",
            items = orderItems,
            buyerName = buyerName,
            buyerPhone = buyerPhone,
            shippingAddress = shippingAddress,
            paymentMethod = paymentMethod
        )

        val orders = getAll(context).toMutableList()

        orders.add(0, order)

        save(context, orders)

        return order
    }

    @Synchronized
    fun cancel(
        context: Context,
        orderId: String
    ): Boolean {

        val orders = getAll(context).toMutableList()

        val index = orders.indexOfFirst {
            it.id == orderId
        }

        if (index < 0) return false

        val order = orders[index]

        if (order.status != "Menunggu Pembayaran") {
            return false
        }

        orders[index] = order.copy(
            status = "Dibatalkan"
        )

        save(context, orders)

        return true
    }

    private fun save(
        context: Context,
        orders: List<Order>
    ) {

        val array = JSONArray()

        orders.forEach { order ->

            val itemArray = JSONArray()

            order.items.forEach { item ->

                itemArray.put(
                    JSONObject().apply {
                        put("id", item.id)
                        put("name", item.name)
                        put("price", item.price)
                        put("imageUrl", item.imageUrl)
                        put("category", item.category)
                        put("city", item.city)
                        put("quantity", item.quantity)
                    }
                )
            }

            array.put(
                JSONObject().apply {
                    put("id", order.id)
                    put("buyerEmail", order.buyerEmail)
                    put("createdAt", order.createdAt)
                    put("status", order.status)

                    put("buyerName", order.buyerName)
                    put("buyerPhone", order.buyerPhone)
                    put("shippingAddress", order.shippingAddress)

                    put("paymentMethod", order.paymentMethod)

                    put("items", itemArray)
                }
            )
        }

        context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        ).edit()
            .putString(KEY_ORDERS, array.toString())
            .apply()
    }
}
