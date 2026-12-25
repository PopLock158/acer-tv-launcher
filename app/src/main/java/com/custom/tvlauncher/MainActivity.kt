package com.custom.tvlauncher

import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextClock
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0D1117"))
            setPadding(64, 40, 64, 40)
        }

        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 48 }
        }

        val title = TextView(this).apply {
            text = "Home"
            textSize = 24f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        val clock = TextClock(this).apply {
            format12Hour = "h:mm a"
            textSize = 20f
            setTextColor(Color.parseColor("#E6EDF3"))
        }

        topBar.addView(title)
        topBar.addView(clock)
        root.addView(topBar)

        val label = TextView(this).apply {
            text = "YOUR APPS"
            textSize = 13f
            setTextColor(Color.parseColor("#8B949E"))
            letterSpacing = 0.1f
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 20 }
        }
        root.addView(label)

        val pm = packageManager
        val tvIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        val apps = pm.queryIntentActivities(tvIntent, 0)
            .filter { it.activityInfo.packageName != packageName }
            .sortedBy { it.loadLabel(pm).toString().lowercase() }

        val dockBg = GradientDrawable().apply {
            setColor(Color.parseColor("#26FFFFFF"))
            cornerRadius = 36f
            setStroke(2, Color.parseColor("#33FFFFFF"))
        }

        val recyclerView = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
            background = dockBg
            setPadding(24, 24, 24, 24)
            adapter = AppAdapter(apps)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 40 }
        }
        root.addView(recyclerView)

        val settingsBtn = TextView(this).apply {
            text = "⚙  Settings"
            textSize = 16f
            setTextColor(Color.WHITE)
            setPadding(36, 18, 36, 18)
            isFocusable = true
            isFocusableInTouchMode = true
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#26FFFFFF"))
                cornerRadius = 28f
                setStroke(2, Color.parseColor("#33FFFFFF"))
            }
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setOnFocusChangeListener { v, hasFocus ->
                v.animate().scaleX(if (hasFocus) 1.08f else 1f).scaleY(if (hasFocus) 1.08f else 1f).setDuration(120).start()
                (v.background as GradientDrawable).setStroke(
                    if (hasFocus) 4 else 2,
                    if (hasFocus) Color.WHITE else Color.parseColor("#33FFFFFF")
                )
            }
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_SETTINGS))
            }
        }
        root.addView(settingsBtn)

        setContentView(root)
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
                setPadding(18, 18, 18, 18)
                layoutParams = ViewGroup.LayoutParams(210, ViewGroup.LayoutParams.WRAP_CONTENT)
            }

            val icon = ImageView(parent.context).apply {
                layoutParams = LinearLayout.LayoutParams(150, 150).apply { bottomMargin = 14 }
                scaleType = ImageView.ScaleType.FIT_CENTER
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#1C2128"))
                    cornerRadius = 32f
                    setStroke(2, Color.parseColor("#33FFFFFF"))
                }
                setPadding(16, 16, 16, 16)
            }

            val name = TextView(parent.context).apply {
                textSize = 13f
                setTextColor(Color.parseColor("#E6EDF3"))
                gravity = Gravity.CENTER
                maxLines = 1
            }

            container.addView(icon)
            container.addView(name)

            container.setOnFocusChangeListener { v, hasFocus ->
                v.animate().scaleX(if (hasFocus) 1.12f else 1f).scaleY(if (hasFocus) 1.12f else 1f).setDuration(120).start()
                (icon.background as GradientDrawable).setStroke(
                    if (hasFocus) 5 else 2,
                    if (hasFocus) Color.WHITE else Color.parseColor("#33FFFFFF")
                )
            }

            return VH(container, icon, name)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val info = items[position]
            val pm = packageManager
            holder.name.text = info.loadLabel(pm)
            holder.icon.setImageDrawable(info.loadIcon(pm))
            holder.container.setOnClickListener {
                val launch = pm.getLeanbackLaunchIntentForPackage(info.activityInfo.packageName)
                    ?: pm.getLaunchIntentForPackage(info.activityInfo.packageName)
                if (launch != null) startActivity(launch)
            }
        }

        override fun getItemCount(): Int = items.size
    }
}
