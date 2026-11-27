package com.widya.duniaikan

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.CookieManager
import java.net.CookiePolicy
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.net.URLDecoder
import java.util.UUID
import java.util.concurrent.Executors

class KikoActivity : ComponentActivity() {

    companion object {
        private const val BASE_URL =
            "https://dunia-ikan-production.up.railway.app"

        private const val PREFS = "dunia_ikan_kiko"
        private const val KEY_TOKEN = "session_token"
        private const val KEY_COOKIES = "cookies"

        private const val REQ_PICK_IMAGE = 701
        private const val REQ_CAMERA = 702

        private val executor = Executors.newSingleThreadExecutor()

        private val cookieManager =
            CookieManager(null, CookiePolicy.ACCEPT_ALL).also {
                java.net.CookieHandler.setDefault(it)
            }
    }

    private lateinit var etMessage: EditText
    private lateinit var messagesBox: LinearLayout
    private lateinit var messagesScroll: ScrollView
    private lateinit var welcome: View
    private lateinit var attachmentLabel: TextView

    private var selectedImage: Uri? = null
    private var sessionToken: String? = null
    private var sending = false
    private var lightTheme = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kiko)

        window.setSoftInputMode(
            android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        )

        lightTheme = GlobalNavbar.isLightTheme(this)
        GlobalNavbar.setup(this, "kiko")
        window.decorView.systemUiVisibility = 0

        etMessage = findViewById(R.id.etKikoMessage)
        messagesBox = findViewById(R.id.kikoMessages)
        messagesScroll = findViewById(R.id.kikoMessagesScroll)
        welcome = findViewById(R.id.kikoWelcome)
        attachmentLabel = findViewById(R.id.tvKikoAttachment)

        applyKikoTheme()

        findViewById<ImageButton>(R.id.btnKikoTheme).setOnClickListener {
            GlobalNavbar.toggleTheme(this)
        }

        restoreCookies()

        sessionToken = getSharedPreferences(PREFS, MODE_PRIVATE)
            .getString(KEY_TOKEN, null)

        findViewById<ImageButton>(R.id.btnKikoClose).setOnClickListener {
            finish()
        }

        findViewById<ImageButton>(R.id.btnKikoSend).setOnClickListener {
            sendMessage()
        }

        findViewById<ImageButton>(R.id.btnKikoAttach).setOnClickListener {
            chooseImage()
        }

        findViewById<ImageButton>(R.id.btnKikoCamera).setOnClickListener {
            openCamera()
        }

        findViewById<TextView>(R.id.btnKikoPakan).setOnClickListener {
            sendPrompt(
                "Rekomendasi pakan ikan hias terbaik yang tersedia di katalog Dunia Ikan."
            )
        }

        findViewById<TextView>(R.id.btnKikoJenis).setOnClickListener {
            sendPrompt(
                "Rekomendasi jenis ikan hias air tawar yang populer dan mudah dipelihara."
            )
        }

        findViewById<TextView>(R.id.btnKikoSehat).setOnClickListener {
            sendPrompt(
                "Bagaimana mengenali gejala penyakit ikan seperti bintik putih atau busuk sirip dan cara merawatnya?"
            )
        }

        etMessage.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage()
                true
            } else {
                false
            }
        }

        loadHistory()
    }

    override fun onResume() {
        super.onResume()

        lightTheme = GlobalNavbar.isLightTheme(this)

        if (findViewById<View>(R.id.kikoRoot) != null) {
            GlobalNavbar.setup(this, "kiko")
            applyKikoTheme()
        }
    }

    private fun loadHistory() {
        executor.execute {
            try {
                val response = request("GET", "/chatbot/history", null)
                val token = response.optString("session_token", "")

                if (token.isNotBlank()) {
                    saveToken(token)
                }

                val items = response.optJSONArray("messages") ?: JSONArray()

                runOnUiThread {
                    messagesBox.removeAllViews()

                    for (i in 0 until items.length()) {
                        val item = items.optJSONObject(i) ?: continue

                        addMessage(
                            item.optString("sender"),
                            item.optString("message")
                        )
                    }

                    updateConversationVisibility()
                }
            } catch (_: Exception) {
                runOnUiThread {
                    Toast.makeText(
                        this,
                        "Kiko belum bisa memuat riwayat. Kamu tetap bisa mulai bertanya.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun startNewSession() {
        executor.execute {
            try {
                val response = request("POST", "/chatbot/new", ByteArray(0))
                val token = response.optString("session_token", "")

                if (token.isNotBlank()) {
                    saveToken(token)
                }

                runOnUiThread {
                    messagesBox.removeAllViews()
                    updateConversationVisibility()
                }
            } catch (_: Exception) {
                runOnUiThread {
                    Toast.makeText(
                        this,
                        "Tidak dapat memulai percakapan baru.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun sendPrompt(prompt: String) {
        etMessage.setText(prompt)
        sendMessage()
    }

    private fun sendMessage() {
        if (sending) return

        var message = etMessage.text.toString().trim()
        val imageUri = selectedImage

        if (imageUri != null) {
            val imageSize = try {
                if (imageUri.scheme == "file") {
                    File(imageUri.path ?: "").length()
                } else {
                    contentResolver.openAssetFileDescriptor(imageUri, "r")
                        ?.use { it.length } ?: 0L
                }
            } catch (_: Exception) {
                0L
            }

            if (imageSize > 3L * 1024L * 1024L) {
                Toast.makeText(
                    this,
                    "Ukuran gambar maksimal 3 MB.",
                    Toast.LENGTH_LONG
                ).show()
                return
            }
        }

        if (message.isBlank() && imageUri == null) {
            etMessage.error = "Tulis pertanyaan untuk Kiko"
            return
        }

        if (message.isBlank() && imageUri != null) {
            message = "Tolong analisis kondisi ikan pada foto ini."
        }

        sending = true

        etMessage.setText("")
        selectedImage = null
        attachmentLabel.visibility = View.GONE

        addMessage("user", message)
        addMessage("assistant", "Kiko sedang menyiapkan jawaban...")

        hideKeyboard()

        executor.execute {
            try {
                val response = multipartMessage(message, imageUri)
                val assistant = response.optJSONObject("assistant_message")

                val reply = assistant
                    ?.optString("message", "")
                    ?.takeIf { it.isNotBlank() }
                    ?: "Maaf, Kiko belum mendapatkan jawaban. Coba tanyakan kembali."

                val token = response.optString("session_token", "")

                if (token.isNotBlank()) {
                    saveToken(token)
                }

                runOnUiThread {
                    if (messagesBox.childCount > 0) {
                        messagesBox.removeViewAt(messagesBox.childCount - 1)
                    }

                    addMessage("assistant", reply)
                    sending = false
                }
            } catch (_: Exception) {
                runOnUiThread {
                    if (messagesBox.childCount > 0) {
                        messagesBox.removeViewAt(messagesBox.childCount - 1)
                    }

                    addMessage(
                        "assistant",
                        "Maaf, layanan Kiko sedang tidak dapat dihubungi. Periksa koneksi internet lalu coba lagi."
                    )

                    sending = false
                }
            }
        }
    }

    private fun multipartMessage(
        message: String,
        imageUri: Uri?
    ): JSONObject {
        val boundary = "----DuniaIkan${UUID.randomUUID()}"

        val connection = URL("$BASE_URL/chatbot/message")
            .openConnection() as HttpURLConnection

        connection.requestMethod = "POST"
        connection.connectTimeout = 20000
        connection.readTimeout = 90000
        connection.doOutput = true

        connection.setRequestProperty("Accept", "application/json")
        connection.setRequestProperty(
            "Content-Type",
            "multipart/form-data; boundary=$boundary"
        )

        csrfToken()?.let {
            connection.setRequestProperty("X-XSRF-TOKEN", it)
        }

        connection.setRequestProperty(
            "X-Requested-With",
            "XMLHttpRequest"
        )

        connection.outputStream.use { out ->

            fun field(name: String, value: String) {
                out.write("--$boundary\r\n".toByteArray())

                out.write(
                    "Content-Disposition: form-data; name=\"$name\"\r\n\r\n"
                        .toByteArray()
                )

                out.write(value.toByteArray(Charsets.UTF_8))
                out.write("\r\n".toByteArray())
            }

            field("message", message)

            sessionToken?.let {
                field("session_token", it)
            }

            if (imageUri != null) {
                val mime = contentResolver.getType(imageUri) ?: "image/jpeg"

                val fileName =
                    "kiko_upload.${if (mime.contains("png")) "png" else "jpg"}"

                out.write("--$boundary\r\n".toByteArray())

                out.write(
                    "Content-Disposition: form-data; name=\"image\"; filename=\"$fileName\"\r\n"
                        .toByteArray()
                )

                out.write("Content-Type: $mime\r\n\r\n".toByteArray())

                contentResolver.openInputStream(imageUri)?.use { input ->
                    input.copyTo(out)
                }

                out.write("\r\n".toByteArray())
            }

            out.write("--$boundary--\r\n".toByteArray())
        }

        val code = connection.responseCode
        saveCookies()

        val stream = if (code in 200..299) {
            connection.inputStream
        } else {
            connection.errorStream
        }

        val body = stream
            ?.bufferedReader()
            ?.use { it.readText() }
            .orEmpty()

        connection.disconnect()

        if (code !in 200..299) {
            throw IllegalStateException("HTTP $code: $body")
        }

        return JSONObject(body)
    }

    private fun request(
        method: String,
        path: String,
        body: ByteArray?
    ): JSONObject {
        val connection = URL(BASE_URL + path)
            .openConnection() as HttpURLConnection

        connection.requestMethod = method
        connection.connectTimeout = 15000
        connection.readTimeout = 30000

        connection.setRequestProperty("Accept", "application/json")
        connection.setRequestProperty(
            "X-Requested-With",
            "XMLHttpRequest"
        )

        csrfToken()?.let {
            connection.setRequestProperty("X-XSRF-TOKEN", it)
        }

        if (body != null) {
            connection.doOutput = true

            connection.setRequestProperty(
                "Content-Type",
                "application/x-www-form-urlencoded"
            )

            connection.outputStream.use {
                it.write(body)
            }
        }

        val code = connection.responseCode
        saveCookies()

        val stream = if (code in 200..299) {
            connection.inputStream
        } else {
            connection.errorStream
        }

        val result = stream
            ?.bufferedReader()
            ?.use { it.readText() }
            .orEmpty()

        connection.disconnect()

        if (code !in 200..299) {
            throw IllegalStateException("HTTP $code: $result")
        }

        return JSONObject(result)
    }

    private fun csrfToken(): String? {
        val cookie = cookieManager.cookieStore.cookies
            .firstOrNull { it.name == "XSRF-TOKEN" }
            ?: return null

        return try {
            URLDecoder.decode(cookie.value, "UTF-8")
        } catch (_: Exception) {
            cookie.value
        }
    }

    private fun saveCookies() {
        val serialized = cookieManager.cookieStore.cookies
            .map { "${it.name}=${it.value}" }
            .toSet()
            .joinToString(";")

        getSharedPreferences(PREFS, MODE_PRIVATE)
            .edit()
            .putString(KEY_COOKIES, serialized)
            .apply()
    }

    private fun restoreCookies() {
        val raw = getSharedPreferences(PREFS, MODE_PRIVATE)
            .getString(KEY_COOKIES, "") ?: ""

        if (raw.isBlank()) return

        raw.split(";").forEach { pair ->
            val index = pair.indexOf('=')

            if (index > 0) {
                val cookie = java.net.HttpCookie(
                    pair.substring(0, index),
                    pair.substring(index + 1)
                )

                cookie.domain = "dunia-ikan-production.up.railway.app"
                cookie.path = "/"

                cookieManager.cookieStore.add(
                    URI(BASE_URL),
                    cookie
                )
            }
        }
    }

    private fun saveToken(token: String) {
        sessionToken = token

        getSharedPreferences(PREFS, MODE_PRIVATE)
            .edit()
            .putString(KEY_TOKEN, token)
            .apply()
    }

    private fun addMessage(sender: String, message: String) {
        val isUser = sender == "user"

        val bubble = TextView(this).apply {
            text = message
            textSize = 14f

            setTextColor(
                if (isUser || !lightTheme) {
                    Color.WHITE
                } else {
                    Color.rgb(25, 48, 76)
                }
            )

            setPadding(
                dp(15),
                dp(12),
                dp(15),
                dp(12)
            )

            background = roundedKiko(
                if (isUser) {
                    if (lightTheme) {
                        Color.rgb(0, 105, 180)
                    } else {
                        Color.rgb(24, 105, 163)
                    }
                } else {
                    if (lightTheme) {
                        Color.WHITE
                    } else {
                        Color.rgb(22, 32, 51)
                    }
                },
                18,
                if (lightTheme) {
                    Color.rgb(218, 232, 245)
                } else {
                    Color.rgb(49, 66, 91)
                }
            )

            setLineSpacing(dp(2).toFloat(), 1f)
        }

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL

            gravity = if (isUser) {
                Gravity.END
            } else {
                Gravity.START
            }

            setPadding(0, dp(5), 0, dp(5))

            addView(
                bubble,
                LinearLayout.LayoutParams(
                    (resources.displayMetrics.widthPixels * 0.78f).toInt(),
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )
        }

        messagesBox.addView(row)

        updateConversationVisibility()

        messagesScroll.post {
            messagesScroll.fullScroll(View.FOCUS_DOWN)
        }
    }

    private fun updateConversationVisibility() {
        val hasMessages = messagesBox.childCount > 0

        welcome.visibility = if (hasMessages) {
            View.GONE
        } else {
            View.VISIBLE
        }

        messagesScroll.visibility = if (hasMessages) {
            View.VISIBLE
        } else {
            View.GONE
        }
    }

    private fun applyKikoTheme() {
        val root = findViewById<View>(R.id.kikoRoot)
        val header = findViewById<View>(R.id.kikoHeader)
        val composer = findViewById<View>(R.id.kikoComposer)

        val close = findViewById<ImageButton>(R.id.btnKikoClose)
        val themeButton = findViewById<ImageButton>(R.id.btnKikoTheme)

        val messageInput = findViewById<EditText>(R.id.etKikoMessage)
        val messagesArea = findViewById<ScrollView>(R.id.kikoMessagesScroll)

        val bg = if (lightTheme) {
            Color.rgb(239, 247, 253)
        } else {
            Color.rgb(7, 11, 20)
        }

        val panel = if (lightTheme) {
            Color.argb(226, 255, 255, 255)
        } else {
            Color.argb(190, 15, 27, 45)
        }

        val border = if (lightTheme) {
            Color.rgb(206, 225, 241)
        } else {
            Color.rgb(48, 71, 98)
        }

        root.setBackgroundColor(bg)

        header.background = roundedKiko(panel, 24, border)
        composer.background = roundedKiko(panel, 24, border)
        messagesArea.setBackgroundColor(bg)

        findViewById<TextView>(R.id.tvKikoWelcomeTitle)
            .setTextColor(
                if (lightTheme) {
                    Color.rgb(22, 52, 82)
                } else {
                    Color.rgb(247, 250, 255)
                }
            )

        findViewById<TextView>(R.id.tvKikoWelcomeDesc)
            .setTextColor(
                if (lightTheme) {
                    Color.rgb(76, 101, 128)
                } else {
                    Color.rgb(192, 201, 216)
                }
            )

        messageInput.setTextColor(
            if (lightTheme) {
                Color.rgb(24, 48, 76)
            } else {
                Color.WHITE
            }
        )

        messageInput.setHintTextColor(
            if (lightTheme) {
                Color.rgb(111, 132, 153)
            } else {
                Color.rgb(154, 168, 189)
            }
        )

        val iconTint = if (lightTheme) {
            Color.rgb(49, 76, 105)
        } else {
            Color.rgb(231, 237, 247)
        }

        close.setColorFilter(iconTint)
        themeButton.setColorFilter(iconTint)

        themeButton.setImageResource(
            if (lightTheme) {
                android.R.drawable.ic_menu_day
            } else {
                android.R.drawable.ic_menu_month
            }
        )

        val chipBackground = if (lightTheme) {
            Color.rgb(224, 239, 250)
        } else {
            Color.rgb(24, 42, 66)
        }

        val chipText = if (lightTheme) {
            Color.rgb(24, 65, 101)
        } else {
            Color.rgb(245, 248, 255)
        }

        listOf(
            R.id.btnKikoPakan,
            R.id.btnKikoJenis,
            R.id.btnKikoSehat
        ).forEach { id ->
            findViewById<TextView>(id).apply {
                setTextColor(chipText)

                background = roundedKiko(
                    chipBackground,
                    24,
                    border
                )

                compoundDrawablesRelative.forEach { drawable ->
                    drawable?.mutate()?.setTint(
                        if (lightTheme) {
                            Color.rgb(16, 119, 174)
                        } else {
                            Color.rgb(105, 211, 235)
                        }
                    )
                }
            }
        }

        val actionTint = if (lightTheme) {
            Color.rgb(38, 119, 165)
        } else {
            Color.rgb(105, 211, 235)
        }

        val actionBg = if (lightTheme) {
            Color.rgb(225, 241, 251)
        } else {
            Color.rgb(25, 45, 68)
        }

        listOf(
            R.id.btnKikoAttach,
            R.id.btnKikoCamera
        ).forEach { id ->
            findViewById<ImageButton>(id).apply {
                setColorFilter(actionTint)
                background = roundedKiko(actionBg, 15, border)
            }
        }

        findViewById<ImageButton>(R.id.btnKikoSend).apply {
            setColorFilter(
                if (lightTheme) {
                    Color.WHITE
                } else {
                    Color.rgb(8, 31, 49)
                }
            )

            background = roundedKiko(
                if (lightTheme) {
                    Color.rgb(0, 125, 190)
                } else {
                    Color.rgb(44, 190, 220)
                },
                16,
                if (lightTheme) {
                    Color.rgb(0, 125, 190)
                } else {
                    Color.rgb(44, 190, 220)
                }
            )
        }

        window.statusBarColor = bg
        window.navigationBarColor = bg

        window.decorView.systemUiVisibility = if (lightTheme) {
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
                    View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        } else {
            0
        }
    }

    private fun roundedKiko(
        color: Int,
        radius: Int,
        stroke: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            setStroke(dp(1), stroke)
        }
    }

    private fun chooseImage() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "image/*"
        }

        startActivityForResult(
            Intent.createChooser(intent, "Pilih foto ikan"),
            REQ_PICK_IMAGE
        )
    }

    private fun openCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)

        if (intent.resolveActivity(packageManager) != null) {
            startActivityForResult(intent, REQ_CAMERA)
        } else {
            Toast.makeText(
                this,
                "Kamera tidak tersedia.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    @Deprecated("Deprecated by Android, retained for broad project compatibility")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode != Activity.RESULT_OK) return

        when (requestCode) {
            REQ_PICK_IMAGE -> {
                selectedImage = data?.data
                showAttachment("Foto terpilih")
            }

            REQ_CAMERA -> {
                val bitmap = data?.extras?.get("data") as? Bitmap ?: return

                val file = File(
                    cacheDir,
                    "kiko_camera_${System.currentTimeMillis()}.jpg"
                )

                FileOutputStream(file).use {
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it)
                }

                selectedImage = Uri.fromFile(file)
                showAttachment("Foto dari kamera")
            }
        }
    }

    private fun showAttachment(label: String) {
        attachmentLabel.text = "📎 $label  •  Maks. 3 MB"
        attachmentLabel.visibility = View.VISIBLE
    }

    private fun hideKeyboard() {
        (
                getSystemService(Context.INPUT_METHOD_SERVICE)
                        as InputMethodManager
                ).hideSoftInputFromWindow(etMessage.windowToken, 0)

        etMessage.clearFocus()
    }

    private fun dp(value: Int): Int {
        return (
                value * resources.displayMetrics.density
                ).toInt()
    }
}
