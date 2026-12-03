package com.widya.duniaikan

import android.os.Handler
import android.os.Looper
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

object ApiClient {

    private const val BASE_URL =
        "https://dunia-ikan-production.up.railway.app/api/v1/"

    private val JSON_MEDIA_TYPE =
        "application/json; charset=utf-8".toMediaType()

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    data class ApiResult(
        val success: Boolean,
        val statusCode: Int,
        val data: JSONObject?,
        val message: String
    )

    interface ApiCallback {
        fun onResult(result: ApiResult)
    }

    private val mainHandler = Handler(Looper.getMainLooper())

    private fun request(
        endpoint: String,
        method: String,
        body: JSONObject?,
        token: String?,
        callback: ApiCallback
    ) {
        val builder = Request.Builder()
            .url(BASE_URL + endpoint)
            .header("Accept", "application/json")

        if (!token.isNullOrBlank()) {
            builder.header("Authorization", "Bearer $token")
        }

        val requestBody = body?.toString()
            ?.toRequestBody(JSON_MEDIA_TYPE)

        when (method) {
            "POST" -> builder.post(
                requestBody ?: "{}".toRequestBody(JSON_MEDIA_TYPE)
            )
            "GET" -> builder.get()
            else -> builder.method(method, requestBody)
        }

        client.newCall(builder.build()).enqueue(object : Callback {

            override fun onFailure(call: Call, e: IOException) {
                deliver(
                    callback,
                    ApiResult(
                        success = false,
                        statusCode = 0,
                        data = null,
                        message = "Tidak dapat terhubung ke server. Periksa koneksi internet."
                    )
                )
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    val responseText = it.body?.string().orEmpty()

                    val json = try {
                        JSONObject(responseText)
                    } catch (_: Exception) {
                        JSONObject()
                    }

                    val message = extractMessage(json)
                    val result = ApiResult(
                        success = it.isSuccessful,
                        statusCode = it.code,
                        data = json,
                        message = message
                    )

                    deliver(callback, result)
                }
            }
        })
    }

    private fun deliver(
        callback: ApiCallback,
        result: ApiResult
    ) {
        mainHandler.post {
            callback.onResult(result)
        }
    }

    private fun extractMessage(json: JSONObject): String {
        json.optString("message")
            .takeIf { it.isNotBlank() }
            ?.let { return it }

        val errors = json.optJSONObject("errors")
        if (errors != null) {
            val keys = errors.keys()
            if (keys.hasNext()) {
                val first = errors.optJSONArray(keys.next())
                if (first != null && first.length() > 0) {
                    return first.optString(0)
                }
            }
        }

        return "Terjadi kesalahan. Silakan coba lagi."
    }

    fun login(
        email: String,
        password: String,
        callback: ApiCallback
    ) {
        val body = JSONObject().apply {
            put("email", email.trim())
            put("password", password)
            put("device_name", "DuniaIkan Android")
        }

        request(
            endpoint = "auth/login",
            method = "POST",
            body = body,
            token = null,
            callback = callback
        )
    }

    fun register(
        name: String,
        email: String,
        password: String,
        callback: ApiCallback
    ) {
        val body = JSONObject().apply {
            put("name", name.trim())
            put("email", email.trim())
            put("password", password)
            put("password_confirmation", password)
            put("device_name", "DuniaIkan Android")
        }

        request(
            endpoint = "auth/register",
            method = "POST",
            body = body,
            token = null,
            callback = callback
        )
    }

    fun getMe(
        token: String,
        callback: ApiCallback
    ) {
        request(
            endpoint = "auth/me",
            method = "GET",
            body = null,
            token = token,
            callback = callback
        )
    }

    fun logout(
        token: String,
        callback: ApiCallback
    ) {
        request(
            endpoint = "auth/logout",
            method = "POST",
            body = JSONObject(),
            token = token,
            callback = callback
        )
    }
}
