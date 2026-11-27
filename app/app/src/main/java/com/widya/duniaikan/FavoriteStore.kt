package com.widya.duniaikan

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object FavoriteStore {
    private const val PREFS = "dunia_ikan_favorites"
    private const val KEY = "items"
    data class Item(val id:Int, val name:String, val price:Long, val imageUrl:String, val category:String, val city:String)
    @Synchronized fun getAll(context:Context):List<Item> {
        val raw=context.getSharedPreferences(PREFS,Context.MODE_PRIVATE).getString(KEY,"[]") ?: "[]"
        val out= mutableListOf<Item>()
        try { val a=JSONArray(raw); for(i in 0 until a.length()){ val o=a.optJSONObject(i) ?: continue; out.add(Item(o.optInt("id"),o.optString("name"),o.optLong("price"),o.optString("imageUrl"),o.optString("category"),o.optString("city"))) } } catch (_:Exception) {}
        return out
    }
    @Synchronized fun contains(context:Context,id:Int)=getAll(context).any { it.id==id }
    @Synchronized fun toggle(context:Context,item:Item):Boolean { val list=getAll(context).toMutableList(); val removed=list.removeAll { it.id==item.id }; if(!removed) list.add(item); save(context,list); return !removed }
    @Synchronized fun remove(context:Context,id:Int)=save(context,getAll(context).filterNot { it.id==id })
    @Synchronized fun clear(context:Context)=save(context, emptyList())
    private fun save(context:Context,list:List<Item>) { val a=JSONArray(); list.forEach { p-> a.put(JSONObject().apply { put("id",p.id); put("name",p.name); put("price",p.price); put("imageUrl",p.imageUrl); put("category",p.category); put("city",p.city) }) }; context.getSharedPreferences(PREFS,Context.MODE_PRIVATE).edit().putString(KEY,a.toString()).apply() }
}
