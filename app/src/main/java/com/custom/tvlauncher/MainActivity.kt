package com.custom.tvlauncher

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextClock
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var root: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Deep teal-slate ambient gradient background (matches mockup, zero GPU lag)
        val bgBase = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(
                Color.parseColor("#0B161B"),
                Color.parseColor("#13262E"),
                Color.parseColor("#0B1014")
            )
        )
        val bgGlow = GradientDrawable().apply {
            gradientType = GradientDrawable.RADIAL_GRADIENT
            gradientRadius = 900f
            setGradientCenter(0.75f, 0.25f)
            colors = intArrayOf(Color.parseColor("#442B4F5E"), Color.TRANSPARENT)
        }

        val scroll = ScrollView(this).apply {
            background = LayerDrawable(arrayOf(bgBase, bgGlow))
            isVerticalScrollBarEnabled = false
        }

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(56, 36, 56, 36)
        }
        scroll.addView(root)

        buildTopBar()
        buildContinueWatchingSection()
        buildYourAppsDock()
        buildInputsAndSystemRow()

        setContentView(scroll)
    }

    private fun buildTopBar() {
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 32 }
        }

        // Frosted pill navigation bar
        val navPill = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(12, 8, 12, 8)
            background = glassDrawable(Color.parseColor("#24FFFFFF"), 40f, Color.parseColor("#33FFFFFF"), 1)
        }

        val tabs = listOf("🔍", "Home", "Apps", "Inputs", "Settings")
        tabs.forEachIndexed { index, label ->
            val tab = TextView(this).apply {
                text = label
                textSize = 14f
                setTextColor(if (index == 1) Color.WHITE else Color.parseColor("#C9D1D9"))
                typeface = if (index == 1) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                setPadding(24, 10, 24, 10)
                isFocusable = true
                isFocusableInTouchMode = true
                background = if (index == 1) {
                    glassDrawable(Color.parseColor("#38FFFFFF"), 28f, Color.parseColor("#44FFFFFF"), 1)
                } else {
                    null
                }
                setOnFocusChangeListener { v, hasFocus ->
                    v.animate().scaleX(if (hasFocus) 1.06f else 1f).scaleY(if (hasFocus) 1.06f else 1f).setDuration(110).start()
                    v.background = if (hasFocus) {
                        glassDrawable(Color.parseColor("#55FFFFFF"), 28f, Color.WHITE, 2)
                    } else if (index == 1) {
                        glassDrawable(Color.parseColor("#38FFFFFF"), 28f, Color.parseColor("#44FFFFFF"), 1)
                    } else null
                }
                setOnClickListener {
                    when (label) {
                        "Settings" -> safeStart(Intent(Settings.ACTION_SETTINGS))
                        "Inputs" -> safeStart(Intent(Settings.ACTION_DISPLAY_SETTINGS))
                        "🔍" -> safeStart(Intent(Intent.ACTION_SEARCH))
                    }
                }
            }
            navPill.addView(tab)
        }

        val spacer = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, 1, 1f)
        }

        val clock = TextClock(this).apply {
            format12Hour = "h:mm a"
            textSize = 17f
            setTextColor(Color.parseColor("#E6EDF3"))
            setPadding(0, 0, 24, 0)
        }

        val wifiBadge = TextView(this).apply {
            text = "Wi-Fi"
            textSize = 13f
            setTextColor(Color.parseColor("#C9D1D9"))
            setPadding(18, 8, 18, 8)
            isFocusable = true
            isFocusableInTouchMode = true
            background = glassDrawable(Color.parseColor("#24FFFFFF"), 24f, Color.parseColor("#33FFFFFF"), 1)
            setOnClickListener { safeStart(Intent(Settings.ACTION_WIFI_SETTINGS)) }
            setOnFocusChangeListener { v, hasFocus ->
                v.background = glassDrawable(
                    if (hasFocus) Color.parseColor("#44FFFFFF") else Color.parseColor("#24FFFFFF"),
                    24f,
                    if (hasFocus) Color.WHITE else Color.parseColor("#33FFFFFF"),
                    if (hasFocus) 2 else 1
                )
            }
        }

        bar.addView(navPill)
        bar.addView(spacer)
        bar.addView(clock)
        bar.addView(wifiBadge)
        root.addView(bar)
    }

    private fun buildContinueWatchingSection() {
        root.addView(sectionTitle("CONTINUE WATCHING"))

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 32 }
        }

        val cards = listOf(
            Triple("Open YouTube", "Resume your videos", "com.google.android.youtube.tv"),
            Triple("CloudStream", "Continue streaming", "com.lagradost.cloudstream3"),
            Triple("Prime Video", "Watchlist & picks", "com.amazon.amazonvideo.livingroom")
        )

        cards.forEach { (title, subtitle, pkg) ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.BOTTOM
                setPadding(24, 24, 24, 24)
                isFocusable = true
                isFocusableInTouchMode = true
                background = glassDrawable(Color.parseColor("#2AFFFFFF"), 28f, Color.parseColor("#33FFFFFF"), 1)
                layoutParams = LinearLayout.LayoutParams(0, 175, 1f).apply {
                    rightMargin = 20
                }
                setOnFocusChangeListener { v, hasFocus ->
                    v.animate().scaleX(if (hasFocus) 1.04f else 1f).scaleY(if (hasFocus) 1.04f else 1f).setDuration(120).start()
                    v.background = glassDrawable(
                        if (hasFocus) Color.parseColor("#44FFFFFF") else Color.parseColor("#2AFFFFFF"),
                        28f,
                        if (hasFocus) Color.WHITE else Color.parseColor("#33FFFFFF"),
                        if (hasFocus) 3 else 1
                    )
                }
                setOnClickListener { launchPackage(pkg) }
            }

            val badge = TextView(this).apply {
                text = "RESUME"
                textSize = 10f
                setTextColor(Color.BLACK)
                typeface = Typeface.DEFAULT_BOLD
                setPadding(12, 4, 12, 4)
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#E6FFFFFF"))
                    cornerRadius = 10f
                }
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = 10 }
            }

            val t = TextView(this).apply {
                text = title
                textSize = 16f
                setTextColor(Color.WHITE)
                typeface = Typeface.DEFAULT_BOLD
            }
            val s = TextView(this).apply {
                text = subtitle
                textSize = 12f
                setTextColor(Color.parseColor("#C9D1D9"))
            }

            card.addView(badge)
            card.addView(t)
            card.addView(s)
            row.addView(card)
        }

        root.addView(row)
    }

    private fun buildYourAppsDock() {
        root.addView(sectionTitle("YOUR APPS"))

        val pm = packageManager
        val tvIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        val rawApps = pm.queryIntentActivities(tvIntent, 0)
            .filter { it.activityInfo.packageName != packageName }

        // Put favorites first in the dock
        val priority = listOf("youtube", "cloudstream", "prime", "mx", "netflix", "hotstar", "play store")
        val apps = rawApps.sortedWith(compareBy({ info ->
            val name = info.loadLabel(pm).toString().lowercase()
            val idx = priority.indexOfFirst { name.contains(it) }
            if (idx == -1) 999 else idx
        }, { it.loadLabel(pm).toString().lowercase() }))

        val dock = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
            background = glassDrawable(Color.parseColor("#24FFFFFF"), 38f, Color.parseColor("#33FFFFFF"), 1)
            setPadding(24, 24, 24, 24)
            adapter = AppAdapter(apps)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 32 }
        }
        root.addView(dock)
    }

    private fun buildInputsAndSystemRow() {
        root.addView(sectionTitle("INPUTS & SYSTEM"))

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val items = listOf(
            "HDMI / Inputs" to { safeStart(Intent(Settings.ACTION_DISPLAY_SETTINGS)) },
            "File Manager" to { launchFirstMatching(listOf("file", "explorer")) },
            "Settings" to { safeStart(Intent(Settings.ACTION_SETTINGS)) },
            "Clear RAM" to { showRamStatus() },
            "Dev Tools" to { safeStart(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)) }
        )

        items.forEach { (label, action) ->
            val tile = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                isFocusable = true
                isFocusableInTouchMode = true
                setPadding(20, 22, 20, 22)
                background = glassDrawable(Color.parseColor("#22FFFFFF"), 28f, Color.parseColor("#33FFFFFF"), 1)
                layoutParams = LinearLayout.LayoutParams(0, 120, 1f).apply { rightMargin = 18 }
                setOnFocusChangeListener { v, hasFocus ->
                    v.animate().scaleX(if (hasFocus) 1.07f else 1f).scaleY(if (hasFocus) 1.07f else 1f).setDuration(110).start()
                    v.background = glassDrawable(
                        if (hasFocus) Color.parseColor("#44FFFFFF") else Color.parseColor("#22FFFFFF"),
                        28f,
                        if (hasFocus) Color.WHITE else Color.parseColor("#33FFFFFF"),
                        if (hasFocus) 3 else 1
                    )
                }
                setOnClickListener { action() }
            }

            val text = TextView(this).apply {
                text = label
                textSize = 13f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
            }
            tile.addView(text)
            row.addView(tile)
        }

        root.addView(row)
    }

    private fun sectionTitle(text: String) = TextView(this).apply {
        this.text = text
        textSize = 12f
        setTextColor(Color.parseColor("#A5B4BF"))
        letterSpacing = 0.08f
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = 12 }
    }

    private fun glassDrawable(fill: Int, radius: Float, strokeColor: Int, strokeWidth: Int) =
        GradientDrawable().apply {
            setColor(fill)
            cornerRadius = radius
            setStroke(strokeWidth, strokeColor)
        }

    private fun safeStart(intent: Intent) {
        try {
            startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(this, "Not available on this TV", Toast.LENGTH_SHORT).show()
        }
    }

    private fun launchPackage(pkg: String) {
        val launch = packageManager.getLeanbackLaunchIntentForPackage(pkg)
            ?: packageManager.getLaunchIntentForPackage(pkg)
        if (launch != null) safeStart(launch)
        else Toast.makeText(this, "App not installed", Toast.LENGTH_SHORT).show()
    }

    private fun launchFirstMatching(keywords: List<String>) {
        val pm = packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        val match = pm.queryIntentActivities(intent, 0).firstOrNull { info ->
            val label = info.loadLabel(pm).toString().lowercase()
            keywords.any { label.contains(it) }
        }
        if (match != null) launchPackage(match.activityInfo.packageName)
        else Toast.makeText(this, "File Manager not found", Toast.LENGTH_SHORT).show()
    }

    private fun showRamStatus() {
        val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        val freeMb = info.availMem / (1024 * 1024)
        val totalMb = info.totalMem / (1024 * 1024)
        Toast.makeText(this, "Free RAM: $freeMb MB / $totalMb MB", Toast.LENGTH_LONG).show()
    }

    inner class AppAdapter(private val items: List<ResolveInfo>) :
        RecyclerView.Adapter<AppAdapter.VH>() {

        inner class VH(val container: LinearLayout, val icon: ImageView, val name: TextView) :
            RecyclerView.ViewHolder(container)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val container = LinearLayout(parent.context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                isFocusable = true
                isFocusableInTouchMode = true
                setPadding(16, 14, 16, 14)
                layoutParams = ViewGroup.LayoutParams(190, ViewGroup.LayoutParams.WRAP_CONTENT)
            }

            val icon = ImageView(parent.context).apply {
                layoutParams = LinearLayout.LayoutParams(142, 142).apply { bottomMargin = 12 }
                scaleType = ImageView.ScaleType.FIT_CENTER
                background = glassDrawable(Color.parseColor("#1D2B33"), 34f, Color.parseColor("#33FFFFFF"), 1)
                setPadding(14, 14, 14, 14)
            }

            val name = TextView(parent.context).apply {
                textSize = 12f
                setTextColor(Color.parseColor("#E6EDF3"))
                gravity = Gravity.CENTER
                maxLines = 1
            }

            container.addView(icon)
            container.addView(name)

            container.setOnFocusChangeListener { v, hasFocus ->
                v.animate().scaleX(if (hasFocus) 1.12f else 1f).scaleY(if (hasFocus) 1.12f else 1f).setDuration(120).start()
                icon.background = glassDrawable(
                    if (hasFocus) Color.parseColor("#2E4450") else Color.parseColor("#1D2B33"),
                    34f,
                    if (hasFocus) Color.WHITE else Color.parseColor("#33FFFFFF"),
                    if (hasFocus) 4 else 1
                )
            }

            return VH(container, icon, name)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val info = items[position]
            val pm = packageManager
            holder.name.text = info.loadLabel(pm)
            holder.icon.setImageDrawable(info.loadIcon(pm))
            holder.container.setOnClickListener { launchPackage(info.activityInfo.packageName) }
        }

        override fun getItemCount(): Int = items.size
    }
}
