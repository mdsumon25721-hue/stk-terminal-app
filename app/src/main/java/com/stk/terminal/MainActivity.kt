package com.stk.terminal

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout

/**
 * STK Terminal — একটা হালকা, স্বতন্ত্র Android অ্যাপ।
 *
 * এটা কোনো নতুন টার্মিনাল তৈরি করে না — এটা শুধু আপনার আসল Netlify সাইটের
 * terminal.js-কে সরাসরি লোড করে, একদম সেইম পাসওয়ার্ড/লগইন/কমান্ড সিস্টেম সমেত।
 * ওয়েব অ্যাপের একটা লাইনও এখানে বদলানো হয়নি।
 */
class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var swipe: SwipeRefreshLayout
    private lateinit var urlBar: LinearLayout
    private lateinit var urlInput: EditText

    private val prefs by lazy { getSharedPreferences("stk_terminal", Context.MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webview)
        swipe = findViewById(R.id.swipe)
        urlBar = findViewById(R.id.urlBar)
        urlInput = findViewById(R.id.urlInput)

        setupWebView()
        setupUrlBar()

        swipe.setOnRefreshListener {
            webView.reload()
        }

        // স্ক্রিনে কিছুক্ষণ চেপে ধরলে ঠিকানা বদলানোর বার দেখা যাবে।
        webView.setOnLongClickListener {
            urlBar.visibility = if (urlBar.visibility == View.VISIBLE) View.GONE else View.VISIBLE
            true
        }

        loadSite(currentUrl())
    }

    private fun currentUrl(): String =
        prefs.getString("site_url", null) ?: getString(R.string.default_site_url)

    private fun setupUrlBar() {
        urlInput.setText(currentUrl())
        findViewById<Button>(R.id.urlGo).setOnClickListener {
            var u = urlInput.text.toString().trim()
            if (u.isEmpty()) return@setOnClickListener
            if (!u.startsWith("http://") && !u.startsWith("https://")) u = "https://$u"
            if (!u.endsWith("/")) u += "/"
            prefs.edit().putString("site_url", u).apply()
            urlBar.visibility = View.GONE
            loadSite(u)
        }
    }

    private fun loadSite(url: String) {
        webView.loadUrl(url)
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        val s = webView.settings
        s.javaScriptEnabled = true
        s.domStorageEnabled = true          // terminal.js localStorage ব্যবহার করে
        s.databaseEnabled = true
        s.cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
        s.mediaPlaybackRequiresUserGesture = false
        s.useWideViewPort = true
        s.loadWithOverviewMode = true

        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest
            ): Boolean {
                // একই সাইটের মধ্যে থাকা লিংক এই WebView-তেই খুলবে
                return false
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                swipe.isRefreshing = false
            }
        }
    }

    override fun onBackPressed() {
        if (urlBar.visibility == View.VISIBLE) {
            urlBar.visibility = View.GONE
            return
        }
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }
}
