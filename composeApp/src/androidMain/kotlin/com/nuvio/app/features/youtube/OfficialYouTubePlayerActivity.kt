package com.nuvio.app.features.youtube

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat

/** Official YouTube IFrame playback; never extracts media URLs for Media3. */
class OfficialYouTubePlayerActivity : AppCompatActivity() {
    private var playerWebView: WebView? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, true)
        val videoId = intent.getStringExtra(EXTRA_VIDEO_ID)
            ?.takeIf { VIDEO_ID_PATTERN.matches(it) }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.BLACK)
        }
        val header = TextView(this).apply {
            text = intent.getStringExtra(EXTRA_TITLE)?.take(120) ?: "Official video"
            setTextColor(android.graphics.Color.WHITE)
            textSize = 16f
            setPadding(20, 16, 20, 16)
            isFocusable = true
            setOnClickListener { finish() }
        }
        root.addView(header, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        if (videoId == null) {
            root.addView(TextView(this).apply {
                text = "Invalid YouTube video ID"
                setTextColor(android.graphics.Color.WHITE)
                setPadding(20, 24, 20, 24)
            })
            setContentView(root)
            return
        }

        val webView = WebView(this).apply {
            setBackgroundColor(android.graphics.Color.BLACK)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = true
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
            settings.safeBrowsingEnabled = true
            setLayerType(android.view.View.LAYER_TYPE_HARDWARE, null)
            webViewClient = WebViewClient()
            webChromeClient = WebChromeClient()
            isFocusable = true
            isFocusableInTouchMode = true
        }
        playerWebView = webView
        root.addView(webView, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)

        val html = """
            <!doctype html>
            <html><head>
              <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1">
              <style>
                html,body,#player { margin:0;padding:0;width:100%;height:100%;
                  background:#000;overflow:hidden; }
              </style>
            </head><body>
              <div id="player"></div>
              <script>
                var tag=document.createElement('script');
                tag.src="https://www.youtube.com/iframe_api";
                document.head.appendChild(tag);
                var player;
                function onYouTubeIframeAPIReady() {
                  player=new YT.Player('player',{
                    width:'100%',height:'100%',videoId:'${videoId}',
                    playerVars:{playsinline:1,controls:1,rel:0,fs:1,enablejsapi:1}
                  });
                }
              </script>
            </body></html>
        """.trimIndent()

        // YouTube requires an identifying Referer in WebView integrations.
        webView.loadDataWithBaseURL(
            "https://com.kosicinemaos.app/", html, "text/html", "UTF-8", null)
    }

    override fun onDestroy() {
        playerWebView?.apply {
            stopLoading()
            loadUrl("about:blank")
            removeAllViews()
            destroy()
        }
        playerWebView = null
        super.onDestroy()
    }

    companion object {
        const val EXTRA_VIDEO_ID = "com.kosicinemaos.app.youtube.VIDEO_ID"
        const val EXTRA_TITLE = "com.kosicinemaos.app.youtube.TITLE"
        private val VIDEO_ID_PATTERN = Regex("^[A-Za-z0-9_-]{11}$")
    }
}
