package com.widya.duniaikan

import android.content.Context

object UserSession {

    private const val PREF_NAME = "dunia_ikan_session"

    private const val KEY_TOKEN = "token"
    private const val KEY_EMAIL = "email"
    private const val KEY_NAME = "name"
    private const val KEY_ROLE = "role"
    private const val KEY_SELLER_STATUS = "seller_status"

    private fun prefs(context: Context) =
        context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

    fun saveSession(
        context: Context,
        token: String,
        email: String,
        name: String,
        role: String,
        sellerStatus: String?
    ) {
        prefs(context).edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_EMAIL, email)
            .putString(KEY_NAME, name)
            .putString(KEY_ROLE, role)
            .putString(KEY_SELLER_STATUS, sellerStatus)
            .apply()
    }

    fun getToken(context: Context): String? {
        return prefs(context).getString(KEY_TOKEN, null)
    }

    fun getEmail(context: Context): String? {
        return prefs(context).getString(KEY_EMAIL, null)
    }

    fun getName(context: Context): String? {
        return prefs(context).getString(KEY_NAME, null)
    }

    fun getRole(context: Context): String? {
        return prefs(context).getString(KEY_ROLE, null)
    }

    fun getSellerStatus(context: Context): String? {
        return prefs(context).getString(KEY_SELLER_STATUS, null)
    }

    // Simpan email saja
    fun saveEmail(context: Context, email: String) {
        prefs(context).edit()
            .putString(KEY_EMAIL, email)
            .apply()
    }

    // Simpan nama saja
    fun saveName(context: Context, name: String) {
        prefs(context).edit()
            .putString(KEY_NAME, name)
            .apply()
    }

    // Simpan nama dan email sekaligus
    fun saveProfile(
        context: Context,
        name: String,
        email: String
    ) {
        prefs(context).edit()
            .putString(KEY_NAME, name)
            .putString(KEY_EMAIL, email)
            .apply()
    }

    fun clearSession(context: Context) {
        prefs(context).edit()
            .clear()
            .apply()
    }

    fun isLoggedIn(context: Context): Boolean {
        return !getToken(context).isNullOrBlank()
    }
}
