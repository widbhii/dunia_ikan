package com.widya.duniaikan

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.View
import android.webkit.ConsoleMessage
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ProgressBar
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback

abstract class AuthWebViewActivity : ComponentActivity() {

    protected abstract val startPath: String

    private lateinit var webView: WebView
    private lateinit var progressBar: ProgressBar

    private val websiteUrl =
        "https://dunia-ikan-one.vercel.app"

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_auth)

        webView = findViewById(R.id.authWebView)
        progressBar = findViewById(R.id.authProgress)

        CookieManager.getInstance().apply {
            setAcceptCookie(true)
            setAcceptThirdPartyCookies(webView, true)
        }

        webView.setLayerType(View.LAYER_TYPE_HARDWARE, null)

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            loadsImagesAutomatically = true

            // Izinkan autoplay video.
            mediaPlaybackRequiresUserGesture = false

            allowFileAccess = true
            useWideViewPort = true
            loadWithOverviewMode = true

            builtInZoomControls = false
            displayZoomControls = false

            javaScriptCanOpenWindowsAutomatically = true

            mixedContentMode =
                WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        }

        webView.webViewClient = object : WebViewClient() {

            override fun onPageStarted(
                view: WebView?,
                url: String?,
                favicon: android.graphics.Bitmap?
            ) {
                Log.d(VIDEO_TAG, "Mulai membuka: $url")
            }

            override fun onPageFinished(
                view: WebView?,
                url: String?
            ) {
                CookieManager.getInstance().flush()

                Log.d(
                    VIDEO_TAG,
                    "Auth WebView selesai membuka: $url"
                )

                // Coba putar video setelah halaman selesai.
                webView.postDelayed({
                    forceVideoPlayback()
                }, 700L)

                webView.postDelayed({
                    forceVideoPlayback()
                }, 2000L)
            }

            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {

                val uri = request?.url ?: return false

                if (
                    uri.scheme == "http" ||
                    uri.scheme == "https"
                ) {
                    if (
                        uri.host == "dunia-ikan-one.vercel.app"
                    ) {
                        return false
                    }

                    startActivity(
                        android.content.Intent(
                            android.content.Intent.ACTION_VIEW,
                            uri
                        )
                    )

                    return true
                }

                return true
            }
        }

        webView.webChromeClient = object : WebChromeClient() {

            override fun onProgressChanged(
                view: WebView?,
                newProgress: Int
            ) {
                progressBar.progress = newProgress

                progressBar.visibility =
                    if (newProgress < 100) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
            }

            override fun onConsoleMessage(
                consoleMessage: ConsoleMessage?
            ): Boolean {

                consoleMessage?.let {
                    Log.d(
                        VIDEO_TAG,
                        "JS: ${it.message()} " +
                                "(${it.sourceId()}:${it.lineNumber()})"
                    )
                }

                return true
            }
        }

        if (savedInstanceState == null) {
            webView.loadUrl(websiteUrl + startPath)
        } else {
            webView.restoreState(savedInstanceState)
        }

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {

                override fun handleOnBackPressed() {
                    if (webView.canGoBack()) {
                        webView.goBack()
                    } else {
                        finish()
                    }
                }
            }
        )
    }

    private fun forceVideoPlayback() {

        val script = """
            (function() {
                const videos = document.querySelectorAll('video');
                const results = [];

                videos.forEach(function(video, index) {

                    video.muted = true;
                    video.defaultMuted = true;
                    video.autoplay = true;
                    video.playsInline = true;

                    video.setAttribute('muted', '');
                    video.setAttribute('autoplay', '');
                    video.setAttribute('playsinline', '');

                    results.push({
                        index: index,
                        src: video.currentSrc || video.src,
                        readyState: video.readyState,
                        networkState: video.networkState,
                        paused: video.paused,
                        width: video.videoWidth,
                        height: video.videoHeight,
                        error: video.error ? video.error.code : null
                    });

                    video.play().catch(function(error) {
                        console.warn(
                            'DUNIA_IKAN_VIDEO_PLAY_FAILED:',
                            error.name,
                            error.message
                        );
                    });
                });

                return JSON.stringify({
                    videoCount: videos.length,
                    videos: results
                });
            })();
        """.trimIndent()

        webView.evaluateJavascript(script) { result ->

            Log.d(
                VIDEO_TAG,
                "HASIL DIAGNOSTIK VIDEO AUTH: $result"
            )
        }
    }

    override fun onPause() {
        webView.onPause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        webView.onResume()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        webView.stopLoading()
        webView.destroy()
        super.onDestroy()
    }

    companion object {
        private const val VIDEO_TAG = "DuniaIkanVideo"
    }
}
