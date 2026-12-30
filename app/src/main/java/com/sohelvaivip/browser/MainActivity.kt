package com.sohelvaivip.browser

import android.animation.ValueAnimator
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Outline
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.ViewOutlineProvider
import android.view.animation.Animation
import android.view.animation.LinearInterpolator
import android.view.animation.RotateAnimation
import android.view.inputmethod.EditorInfo
import android.webkit.*
import android.widget.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class MainActivity : Activity() {
    private data class BrowserTab(
        var title: String = "New tab",
        var url: String = "",
        val isIncognito: Boolean = false
    )

    private lateinit var web: WebView
    private lateinit var address: EditText
    private lateinit var progress: ProgressBar
    private lateinit var home: ScrollView
    private lateinit var tabsBtn: TextView
    private lateinit var themeBtn: TextView
    private lateinit var langBtn: TextView

    private val tabs = mutableListOf(BrowserTab(title = "Home", url = ""))
    private var activeTabIndex = 0

    private val historyList = mutableListOf<String>()
    private val bookmarksList = mutableListOf(
        "HGZY" to "https://hgzy36.com",
        "DKWIN" to "https://dkwin9.com",
        "BDWIN24" to "https://bdwin24.one"
    )

    // True = Light/White mode (🌞 On), False = Dark/Black mode (Off)
    private var isLightThemeEnabled = false

    // "bn" = 🇧🇩 বাংলা, "en" = 🇺🇸 English
    private var currentLang = "bn"

    private val assetHomeUrl = "file:///android_asset/browser_home.html"

    private val panelLogoUrl = "https://i.ibb.co.com/ksMF6DH3/IMG-20261226-130832-047.jpg"
    private val hgzyLogoUrl = "https://i.ibb.co.com/4R8BW9DZ/861d5edd-acc2-47a3-a680-9f1cf33e2365.png"
    private val dkwinLogoUrl = "https://i.ibb.co.com/8gwRwSVq/fd74a2cf-b8d9-4311-b8d0-54fa15f01f7a.png"
    private val bdwinLogoUrl = "https://i.ibb.co.com/212RV0W4/df581621-6b76-4580-b532-ccaf8c53d59b.png"

    private val panelBootstrapUrl = "https://sohel-vai-unified-api.mk5188308.workers.dev/v1/panel/bootstrap"

    private val supportedHosts = setOf(
        "hgzy36.com", "www.hgzy36.com",
        "dkwin0.com", "www.dkwin0.com",
        "dkwin9.com", "www.dkwin9.com",
        "17bdwin24.com", "www.17bdwin24.com",
        "18bdwin24.com", "www.18bdwin24.com",
        "bdwin24.one", "www.bdwin24.one"
    )

    private val activeAnimators = mutableListOf<ValueAnimator>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        address = findViewById(R.id.addressBar)
        progress = findViewById(R.id.progress)
        web = findViewById(R.id.webView)
        home = findViewById(R.id.homeView)
        tabsBtn = findViewById(R.id.tabsButton)
        themeBtn = findViewById(R.id.themeButton)
        langBtn = findViewById(R.id.langButton)

        web.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            allowFileAccess = true
            allowContentAccess = true
            cacheMode = WebSettings.LOAD_DEFAULT
            useWideViewPort = true
            loadWithOverviewMode = true
        }

        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val urlStr = request.url.toString()
                val scheme = request.url.scheme?.lowercase()
                if (scheme == "tg" || (scheme == "https" && urlStr.startsWith("https://t.me/"))) {
                    return try {
                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(urlStr)))
                        true
                    } catch (_: Exception) {
                        false
                    }
                }
                if (scheme == "file" && urlStr.startsWith("file:///android_asset/")) {
                    return false
                }
                return scheme != "http" && scheme != "https"
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                progress.visibility = View.VISIBLE
                if (url != null) {
                    address.setText(url)
                    tabs[activeTabIndex].url = url
                }
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                progress.visibility = View.GONE
                if (url != null) {
                    address.setText(url)
                    val tab = tabs[activeTabIndex]
                    tab.url = url
                    tab.title = view?.title?.takeIf { it.isNotBlank() } ?: url
                    if (!tab.isIncognito && url != assetHomeUrl && !historyList.contains(url)) {
                        historyList.add(0, url)
                    }
                    applyWebThemeFilter()
                    val uri = Uri.parse(url)
                    val host = uri.host?.lowercase()
                    if (uri.scheme != "file" && host != null && host in supportedHosts) {
                        attachSpaRouteWatcherAndBootstrap(url, host)
                    }
                }
            }

            override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
                if (request?.isForMainFrame == true) {
                    progress.visibility = View.GONE
                    Toast.makeText(
                        this@MainActivity,
                        if (currentLang == "bn") "পেজ লোড করা যায়নি। সংযোগ পরীক্ষা করুন।" else "Page could not be loaded. Check connection.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        web.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, value: Int) {
                progress.progress = value
                progress.visibility = if (value in 1..99) View.VISIBLE else View.GONE
            }

            override fun onCreateWindow(view: WebView?, isDialog: Boolean, isUserGesture: Boolean, resultMsg: android.os.Message?): Boolean = false
        }

        findViewById<TextView>(R.id.goButton).setOnClickListener { navigate() }
        address.setOnEditorActionListener { _, action, event ->
            if (action == EditorInfo.IME_ACTION_GO || (event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)) {
                navigate()
                true
            } else {
                false
            }
        }

        findViewById<TextView>(R.id.backButton).setOnClickListener { if (web.canGoBack()) web.goBack() }
        findViewById<TextView>(R.id.forwardButton).setOnClickListener { if (web.canGoForward()) web.goForward() }
        findViewById<TextView>(R.id.reloadButton).setOnClickListener { web.reload() }
        findViewById<TextView>(R.id.homeButton).setOnClickListener { showHome() }
        tabsBtn.setOnClickListener { openTabSwitcherDialog() }

        // ১. 🌞 থিম বাটন (On = সাদা, Off = কালো)
        themeBtn.setOnClickListener { showThemeDialog() }

        // ২. 🌐 ভাষা বাটন (🇧🇩 বাংলা / 🇺🇸 English)
        langBtn.setOnClickListener { toggleLanguage() }

        // ৩. ৩-ডট মেনু (+ New Tab ও New Incognito tab সবার আগে)
        findViewById<TextView>(R.id.menuButton).setOnClickListener { showChromeMenu() }

        // ব্যাক-কম্প্যাটিবল রেফারেন্স (XML-এ gone রাখা হলেও ID অক্ষত)
        findViewById<Button?>(R.id.newTabButton)?.setOnClickListener { createNewTab(false) }
        findViewById<Button?>(R.id.incognitoButton)?.setOnClickListener { createNewTab(true) }

        // শর্টকাট বাটনগুলো
        findViewById<Button>(R.id.scHgzy).setOnClickListener { openUrlInCurrentTab("https://hgzy36.com") }
        findViewById<Button>(R.id.scDkwin).setOnClickListener { openUrlInCurrentTab("https://dkwin9.com") }
        findViewById<Button>(R.id.scBdwin).setOnClickListener { openUrlInCurrentTab("https://bdwin24.one") }
        findViewById<Button>(R.id.scTg).setOnClickListener { openUrlInCurrentTab("https://t.me/HGZY_DK_BD24_Game_Prediction") }

        loadRemoteLogo(panelLogoUrl)
        setupBrandAnimationsAndLogos()
        applyLanguageUi()
        applyThemeUi(isLightThemeEnabled)
        updateTabsBadge()
        showHome()
    }

    private fun openAssetBrowserHome() {
        tabs[activeTabIndex].url = assetHomeUrl
        address.setText(assetHomeUrl)
        updateTabsBadge()
        home.visibility = View.GONE
        web.visibility = View.VISIBLE
        web.loadUrl(assetHomeUrl)
    }

    private fun showThemeDialog() {
        val options = if (currentLang == "bn") {
            arrayOf("On (সাদা / Light)", "Off (কালো / Dark)")
        } else {
            arrayOf("On (Light / White)", "Off (Dark / Black)")
        }
        val checkedIdx = if (isLightThemeEnabled) 0 else 1

        AlertDialog.Builder(this)
            .setTitle(if (currentLang == "bn") "🌞 ব্রাউজার থিম" else "🌞 Browser Theme")
            .setSingleChoiceItems(options, checkedIdx) { dialog, which ->
                isLightThemeEnabled = (which == 0)
                applyThemeUi(isLightThemeEnabled)
                applyWebThemeFilter()
                dialog.dismiss()
            }
            .setNegativeButton(if (currentLang == "bn") "বাতিল" else "Cancel", null)
            .show()
    }

    private fun applyThemeUi(light: Boolean) {
        val root = findViewById<View?>(R.id.rootContainer)
        val topBar = findViewById<View?>(R.id.topBar)
        val bottomBar = findViewById<View?>(R.id.bottomBar)
        val cardIds = listOf("cardHgzy", "cardDkwin", "cardBdwin")

        if (light) {
            root?.setBackgroundColor(Color.parseColor("#FFFFFF"))
            home.setBackgroundColor(Color.parseColor("#FFFFFF"))
            topBar?.setBackgroundColor(Color.parseColor("#F3F4F6"))
            bottomBar?.setBackgroundColor(Color.parseColor("#FFFFFF"))
            address.setBackgroundColor(Color.parseColor("#FFFFFF"))
            address.setTextColor(Color.parseColor("#111827"))
            address.setHintTextColor(Color.parseColor("#6B7280"))
            langBtn.setBackgroundColor(Color.parseColor("#E5E7EB"))
            langBtn.setTextColor(Color.parseColor("#111827"))
            findViewById<TextView?>(R.id.menuButton)?.setTextColor(Color.parseColor("#111827"))
            findViewById<TextView?>(R.id.welcomeBn)?.setTextColor(Color.parseColor("#111827"))
            findViewById<TextView?>(R.id.descBn)?.setTextColor(Color.parseColor("#1F2937"))
            cardIds.forEach { idName ->
                val id = resources.getIdentifier(idName, "id", packageName)
                if (id != 0) findViewById<View?>(id)?.setBackgroundColor(Color.parseColor("#F9FAFB"))
            }
            themeBtn.text = "☀️"
        } else {
            root?.setBackgroundColor(Color.parseColor("#0D0B1E"))
            home.setBackgroundColor(Color.parseColor("#0D0B1E"))
            topBar?.setBackgroundColor(Color.parseColor("#07111F"))
            bottomBar?.setBackgroundColor(Color.parseColor("#FFFFFF"))
            address.setBackgroundColor(Color.parseColor("#172337"))
            address.setTextColor(Color.WHITE)
            address.setHintTextColor(Color.parseColor("#AAB5C5"))
            langBtn.setBackgroundColor(Color.parseColor("#172337"))
            langBtn.setTextColor(Color.WHITE)
            findViewById<TextView?>(R.id.menuButton)?.setTextColor(Color.WHITE)
            findViewById<TextView?>(R.id.welcomeBn)?.setTextColor(Color.WHITE)
            findViewById<TextView?>(R.id.descBn)?.setTextColor(Color.WHITE)
            cardIds.forEach { idName ->
                val id = resources.getIdentifier(idName, "id", packageName)
                if (id != 0) findViewById<View?>(id)?.setBackgroundColor(Color.parseColor("#1A1026"))
            }
            themeBtn.text = "🌞"
        }
    }

    private fun applyWebThemeFilter() {
        if (!::web.isInitialized || web.visibility != View.VISIBLE) return
        val js = if (isLightThemeEnabled) {
            """
            (function(){
              var id = '__sohel_theme_style__';
              var el = document.getElementById(id);
              if (!el) { el = document.createElement('style'); el.id = id; document.documentElement.appendChild(el); }
              el.textContent = 'html, body { background:#ffffff !important; color:#111827 !important; filter:none !important; }';
            })();
            """.trimIndent()
        } else {
            """
            (function(){
              var el = document.getElementById('__sohel_theme_style__');
              if (el) el.remove();
            })();
            """.trimIndent()
        }
        web.evaluateJavascript(js, null)
    }

    private fun toggleLanguage() {
        currentLang = if (currentLang == "bn") "en" else "bn"
        applyLanguageUi()
        Toast.makeText(
            this,
            if (currentLang == "bn") "🇧🇩 বাংলা ভাষা চালু হয়েছে" else "🇺🇸 English language enabled",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun applyLanguageUi() {
        if (currentLang == "bn") {
            langBtn.text = "🌐🇧🇩"
            address.hint = "সার্চ করুন বা ওয়েবসাইট লিখুন"
            findViewById<TextView?>(R.id.welcomeBn)?.text = "স্বাগতম "
            findViewById<TextView?>(R.id.descBn)?.text = "আমাদের কমিউনিটিতে যুক্ত হয়ে VIP আপডেট, গাইড ও টুলস দেখুন।"
        } else {
            langBtn.text = "🌐🇺🇸"
            address.hint = "Search or enter website"
            findViewById<TextView?>(R.id.welcomeBn)?.text = "Welcome "
            findViewById<TextView?>(R.id.descBn)?.text = "Join our community for VIP updates, guides, and tools."
        }
        updateTabsBadge()
    }

    private fun loadRemoteLogo(logoUrl: String) {
        val topId = resources.getIdentifier("topLogo", "id", packageName)
        val homeId = resources.getIdentifier("homeLogo", "id", packageName)
        val topLogo = if (topId != 0) findViewById<ImageView?>(topId) else null
        val homeLogo = if (homeId != 0) findViewById<ImageView?>(homeId) else null
        if (topLogo == null && homeLogo == null) return

        topLogo?.let { makeCircularView(it) }
        homeLogo?.let { makeCircularView(it) }

        Thread {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(logoUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000
                    readTimeout = 8000
                    doInput = true
                }
                conn.connect()
                if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                    val bmp = conn.inputStream.use { stream -> BitmapFactory.decodeStream(stream) }
                    if (bmp != null) {
                        runOnUiThread {
                            topLogo?.setImageBitmap(bmp)
                            homeLogo?.setImageBitmap(bmp)
                        }
                    }
                }
            } catch (_: Exception) {
            } finally {
                conn?.disconnect()
            }
        }.start()
    }

    private fun makeCircularView(view: View) {
        view.clipToOutline = true
        view.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(v: View, outline: Outline) {
                outline.setOval(0, 0, v.width, v.height)
            }
        }
    }

    private fun createRingDrawable(colorHex: String, dashed: Boolean = false): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.parseColor("#080D24"))
            if (dashed) {
                setStroke(4, Color.parseColor(colorHex), 10f, 8f)
            } else {
                setStroke(6, Color.parseColor(colorHex))
            }
        }
    }

    private fun startRingSpin(ringView: View?, colorHex: String, durationMs: Long = 3400L, reverse: Boolean = false) {
        ringView ?: return
        ringView.post {
            makeCircularView(ringView)
            ringView.background = createRingDrawable(colorHex, dashed = reverse)
            val anim = RotateAnimation(
                if (reverse) 360f else 0f,
                if (reverse) 0f else 360f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f
            ).apply {
                duration = durationMs
                repeatCount = Animation.INFINITE
                interpolator = LinearInterpolator()
            }
            ringView.startAnimation(anim)
        }
    }

    private fun startEnglishColorSpin(textView: TextView?) {
        textView ?: return
        val colors = intArrayOf(
            Color.parseColor("#00E5FF"),
            Color.parseColor("#FF2A85"),
            Color.parseColor("#FFD400"),
            Color.parseColor("#00E676"),
            Color.parseColor("#7C4DFF")
        )
        val animator = ValueAnimator.ofArgb(*colors).apply {
            duration = 2600L
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.RESTART
            addUpdateListener { anim ->
                textView.setTextColor(anim.animatedValue as Int)
            }
        }
        activeAnimators.add(animator)
        animator.start()
    }

    private fun loadImageToView(urlStr: String, target: ImageView?) {
        target ?: return
        makeCircularView(target)
        Thread {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10000
                    readTimeout = 10000
                    setRequestProperty("User-Agent", "Mozilla/5.0 (Android)")
                    doInput = true
                }
                conn.connect()
                if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                    val bmp = conn.inputStream.use { stream -> BitmapFactory.decodeStream(stream) }
                    if (bmp != null) {
                        runOnUiThread { target.setImageBitmap(bmp) }
                    }
                }
            } catch (_: Exception) {
            } finally {
                conn?.disconnect()
            }
        }.start()
    }

    private fun findViewByName(name: String): View? {
        val id = resources.getIdentifier(name, "id", packageName)
        return if (id != 0) findViewById(id) else null
    }

    private fun setupBrandAnimationsAndLogos() {
        val topLogo = findViewByName("topLogo") as? ImageView
        val homeLogo = findViewByName("homeLogo") as? ImageView
        val logoHgzy = findViewByName("logoHgzy") as? ImageView
        val logoDkwin = findViewByName("logoDkwin") as? ImageView
        val logoBdwin = findViewByName("logoBdwin") as? ImageView

        listOfNotNull(topLogo, homeLogo, logoHgzy, logoDkwin, logoBdwin).forEach { img ->
            img.post { makeCircularView(img) }
            img.clearAnimation()
        }

        loadImageToView(hgzyLogoUrl, logoHgzy)
        loadImageToView(dkwinLogoUrl, logoDkwin)
        loadImageToView(bdwinLogoUrl, logoBdwin)

        startRingSpin(findViewByName("topLogoRing"), "#00E5FF", 3800L, false)
        startRingSpin(findViewByName("homeLogoRing"), "#FF35DF", 3200L, false)
        startRingSpin(findViewByName("ringHgzy"), "#FF2A4B", 3000L, false)
        startRingSpin(findViewByName("ringDkwin"), "#FFD400", 3200L, false)
        startRingSpin(findViewByName("ringBdwin"), "#2979FF", 3400L, false)

        startEnglishColorSpin(findViewByName("communityEn") as? TextView)
        startEnglishColorSpin(findViewByName("subTitleEn") as? TextView)

        listOf("cardHgzy" to "https://hgzy36.com", "titleHgzy" to "https://hgzy36.com").forEach { (idName, url) ->
            findViewByName(idName)?.setOnClickListener { openPlatformSite(url) }
        }
        listOf("cardDkwin" to "https://dkwin0.com", "titleDkwin" to "https://dkwin0.com").forEach { (idName, url) ->
            findViewByName(idName)?.setOnClickListener { openPlatformSite(url) }
        }
        listOf("cardBdwin" to "https://bdwin24.one", "titleBdwin" to "https://bdwin24.one").forEach { (idName, url) ->
            findViewByName(idName)?.setOnClickListener { openPlatformSite(url) }
        }
    }

    private fun updateTabsBadge() {
        val cur = tabs[activeTabIndex]
        val prefix = if (cur.isIncognito) "🕵 " else "▢ "
        tabsBtn.text = "$prefix${tabs.size}"
    }

    private fun openPlatformSite(url: String) {
        tabs[activeTabIndex].url = url
        address.setText(url)
        updateTabsBadge()
        home.visibility = View.GONE
        web.visibility = View.VISIBLE
        web.loadUrl(url)
    }

    private fun createNewTab(incognito: Boolean) {
        tabs.add(BrowserTab(title = if (incognito) "Incognito tab" else "New tab", url = "", isIncognito = incognito))
        activeTabIndex = tabs.lastIndex
        updateTabsBadge()
        showHome()
        Toast.makeText(
            this,
            if (incognito) {
                if (currentLang == "bn") "নতুন Incognito ট্যাব খোলা হয়েছে" else "New Incognito tab opened"
            } else {
                if (currentLang == "bn") "নতুন ট্যাব খোলা হয়েছে" else "New tab opened"
            },
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun openTabSwitcherDialog() {
        val labels = tabs.mapIndexed { idx, tab ->
            val mark = if (idx == activeTabIndex) "● " else ""
            val mode = if (tab.isIncognito) "[Incognito] " else ""
            val subtitle = when {
                tab.url.isBlank() -> "Home"
                tab.url == assetHomeUrl -> "Browser Home (Assets)"
                else -> tab.url
            }
            "$mark$mode${tab.title} — $subtitle"
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Tabs (${tabs.size})")
            .setItems(labels) { _, which ->
                activeTabIndex = which
                val target = tabs[activeTabIndex]
                updateTabsBadge()
                if (target.url.isBlank()) {
                    showHome()
                } else {
                    home.visibility = View.GONE
                    web.visibility = View.VISIBLE
                    address.setText(target.url)
                    web.loadUrl(target.url)
                }
            }
            .setPositiveButton("+ New Tab") { _, _ -> createNewTab(false) }
            .setNeutralButton("Incognito") { _, _ -> createNewTab(true) }
            .setNegativeButton(if (currentLang == "bn") "বন্ধ" else "Close", null)
            .show()
    }

    private fun showChromeMenu() {
        val items = if (currentLang == "bn") {
            arrayOf(
                "+ নতুন ট্যাব (New tab)",
                "🕵 Incognito ট্যাব",
                "Community Home (browser_home.html)",
                "বুকমার্ক করুন",
                "বুকমার্কসমূহ",
                "হিস্ট্রি",
                "ব্রাউজিং ডেটা মুছুন",
                "রিলোড"
            )
        } else {
            arrayOf(
                "+ New tab",
                "🕵 New Incognito tab",
                "Community Home (browser_home.html)",
                "Bookmark current page",
                "Bookmarks",
                "History",
                "Delete browsing data",
                "Reload"
            )
        }
        AlertDialog.Builder(this)
            .setItems(items) { _, which ->
                when (which) {
                    0 -> createNewTab(false)
                    1 -> createNewTab(true)
                    2 -> openAssetBrowserHome()
                    3 -> bookmarkCurrentPage()
                    4 -> openBookmarksDialog()
                    5 -> openHistoryDialog()
                    6 -> clearBrowserData()
                    7 -> web.reload()
                }
            }
            .show()
    }

    private fun bookmarkCurrentPage() {
        val curUrl = web.url?.takeIf { it.isNotBlank() } ?: tabs[activeTabIndex].url
        if (curUrl.isBlank()) {
            Toast.makeText(this, if (currentLang == "bn") "বুকমার্ক করার মতো পেজ নেই" else "No page to bookmark", Toast.LENGTH_SHORT).show()
            return
        }
        val title = web.title?.takeIf { it.isNotBlank() } ?: curUrl
        bookmarksList.add(0, title to curUrl)
        Toast.makeText(this, if (currentLang == "bn") "বুকমার্ক হয়েছে" else "Bookmarked", Toast.LENGTH_SHORT).show()
    }

    private fun openBookmarksDialog() {
        val titles = bookmarksList.map { "${it.first}\n${it.second}" }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle(if (currentLang == "bn") "বুকমার্কসমূহ" else "Bookmarks")
            .setItems(titles) { _, which -> openUrlInCurrentTab(bookmarksList[which].second) }
            .setNegativeButton(if (currentLang == "bn") "বন্ধ" else "Close", null)
            .show()
    }

    private fun openHistoryDialog() {
        if (historyList.isEmpty()) {
            Toast.makeText(this, if (currentLang == "bn") "হিস্ট্রি খালি" else "History is empty", Toast.LENGTH_SHORT).show()
            return
        }
        val items = historyList.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle(if (currentLang == "bn") "হিস্ট্রি" else "History")
            .setItems(items) { _, which -> openUrlInCurrentTab(items[which]) }
            .setNegativeButton(if (currentLang == "bn") "বন্ধ" else "Close", null)
            .show()
    }

    private fun clearBrowserData() {
        web.clearHistory()
        web.clearCache(true)
        historyList.clear()
        CookieManager.getInstance().removeAllCookies(null)
        CookieManager.getInstance().flush()
        Toast.makeText(this, if (currentLang == "bn") "ব্রাউজার ডেটা মুছে ফেলা হয়েছে" else "Browser data cleared", Toast.LENGTH_SHORT).show()
    }

    private fun openUrlInCurrentTab(url: String) {
        address.setText(url)
        navigate()
    }

    private fun navigate() {
        val raw = address.text.toString().trim()
        if (raw.isEmpty()) return
        if (raw.equals(assetHomeUrl, ignoreCase = true) || raw.equals("browser_home.html", ignoreCase = true)) {
            openAssetBrowserHome()
            return
        }
        val url = when {
            raw.startsWith("https://", true) || raw.startsWith("http://", true) -> raw
            raw.contains(".") && !raw.contains(" ") -> "https://$raw"
            else -> "https://www.google.com/search?q=" + URLEncoder.encode(raw, "UTF-8")
        }
        val uri = Uri.parse(url)
        if (uri.scheme != "https" && uri.scheme != "http") {
            Toast.makeText(this, "Only HTTP/HTTPS addresses are supported.", Toast.LENGTH_SHORT).show()
            return
        }
        tabs[activeTabIndex].url = url
        updateTabsBadge()
        home.visibility = View.GONE
        web.visibility = View.VISIBLE
        web.loadUrl(url)
    }

    private fun showHome() {
        web.stopLoading()
        web.visibility = View.GONE
        home.visibility = View.VISIBLE
        address.setText("")
        progress.visibility = View.GONE
    }

    private fun attachSpaRouteWatcherAndBootstrap(pageUrl: String, host: String) {
        val endpoint = JSONObject.quote(panelBootstrapUrl)
        val hostJson = JSONObject.quote(host)
        val initialUrlJson = JSONObject.quote(pageUrl)

        val js = """
          (function(){
            if (window.__SOHELVIP_SPA_HOOKED__) {
              window.dispatchEvent(new Event('sohelvip:route-check'));
              return;
            }
            window.__SOHELVIP_SPA_HOOKED__ = true;
            window.__SOHELVIP_LAST_BOOT_KEY__ = '';

            function triggerBootstrap() {
              const curUrl = location.href || $initialUrlJson;
              const curHost = (location.hostname || $hostJson).toLowerCase();
              const key = curHost + '|' + curUrl.split('#')[0];
              if (window.__SOHELVIP_BOOTSTRAP_INFLIGHT__) return;
              if (window.__SOHELVIP_LAST_BOOT_KEY__ === key && window.__SOHELVIP_VIP_PANEL_MOUNTED__) return;

              window.__SOHELVIP_BOOTSTRAP_INFLIGHT__ = true;
              fetch($endpoint, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                credentials: 'omit',
                body: JSON.stringify({ host: curHost, pageUrl: curUrl })
              })
              .then(r => {
                if (!r.ok) throw new Error('Panel service unavailable');
                return r.json();
              })
              .then(d => {
                if (d && d.allowed === true && typeof d.bootstrapJs === 'string' && d.bootstrapJs.trim()) {
                  window.__SOHELVIP_LAST_BOOT_KEY__ = key;
                  (0, eval)(d.bootstrapJs);
                }
              })
              .catch(e => {
                console.warn('VIP panel bootstrap:', e);
              })
              .finally(() => {
                window.__SOHELVIP_BOOTSTRAP_INFLIGHT__ = false;
              });
            }

            const origPush = history.pushState;
            const origReplace = history.replaceState;
            history.pushState = function() {
              const ret = origPush.apply(this, arguments);
              setTimeout(triggerBootstrap, 120);
              return ret;
            };
            history.replaceState = function() {
              const ret = origReplace.apply(this, arguments);
              setTimeout(triggerBootstrap, 120);
              return ret;
            };
            window.addEventListener('hashchange', () => setTimeout(triggerBootstrap, 120));
            window.addEventListener('popstate', () => setTimeout(triggerBootstrap, 120));
            window.addEventListener('sohelvip:route-check', () => setTimeout(triggerBootstrap, 120));

            triggerBootstrap();
          })();
        """.trimIndent()

        web.evaluateJavascript(js, null)
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (::web.isInitialized && web.visibility == View.VISIBLE && web.canGoBack()) {
            web.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        activeAnimators.forEach { it.cancel() }
        activeAnimators.clear()
        if (::web.isInitialized) {
            web.stopLoading()
            web.loadUrl("about:blank")
            web.destroy()
        }
        super.onDestroy()
    }
}
