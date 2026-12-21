package com.you.launcher

import android.app.Activity
import android.app.WallpaperManager
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.EditText
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private val bg = Color.rgb(5, 7, 12)
    private val panel = Color.rgb(19, 22, 31)
    private val muted = Color.rgb(153, 160, 177)
    private lateinit var grid: GridLayout
    private lateinit var search: EditText
    private var apps: List<AppEntry> = emptyList()

    data class AppEntry(val label: String, val packageName: String, val icon: android.graphics.drawable.Drawable)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        buildUi()
        loadApps()
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(22), dp(22), dp(12))
            setBackgroundColor(bg)
        }

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = TextView(this).apply {
            text = "YOU"
            textSize = 15f
            letterSpacing = .24f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
        top.addView(brand, LinearLayout.LayoutParams(0, dp(40), 1f))
        val settings = TextView(this).apply {
            text = "⚙"
            textSize = 23f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = rounded(panel, 18)
            setOnClickListener { openLauncherSettings() }
        }
        top.addView(settings, LinearLayout.LayoutParams(dp(44), dp(44)))
        root.addView(top)

        val clock = TextView(this).apply {
            text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            textSize = 56f
            letterSpacing = -.05f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            gravity = Gravity.CENTER
        }
        val date = TextView(this).apply {
            text = SimpleDateFormat("EEEE, dd MMMM", Locale.getDefault()).format(Date())
            textSize = 13f
            letterSpacing = .08f
            setTextColor(muted)
            gravity = Gravity.CENTER
        }
        val clockBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(0, dp(38), 0, dp(32))
            addView(clock)
            addView(date)
        }
        root.addView(clockBox)

        search = EditText(this).apply {
            hint = "Search apps"
            setHintTextColor(muted)
            setTextColor(Color.WHITE)
            textSize = 14f
            singleLine = true
            setPadding(dp(17), 0, dp(17), 0)
            background = rounded(panel, 18)
            setCompoundDrawablesWithIntrinsicBounds(android.R.drawable.ic_menu_search, 0, 0, 0)
            compoundDrawablePadding = dp(10)
            addTextChangedListener(SimpleWatcher { renderApps(it) })
        }
        root.addView(search, LinearLayout.LayoutParams(-1, dp(52)))

        val heading = TextView(this).apply {
            text = "YOUR APPS"
            textSize = 10f
            letterSpacing = .2f
            setTextColor(muted)
            setPadding(dp(3), dp(24), 0, dp(14))
        }
        root.addView(heading)

        val scroll = ScrollView(this).apply { isFillViewport = true }
        grid = GridLayout(this).apply {
            columnCount = 4
            useDefaultMargins = false
        }
        scroll.addView(grid)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val bottom = TextView(this).apply {
            text = "Swipe up for apps  ·  Personal space"
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(muted)
            setPadding(0, dp(12), 0, dp(8))
        }
        root.addView(bottom)
        setContentView(root)
    }

    private fun loadApps() {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        apps = packageManager.queryIntentActivities(intent, 0)
            .mapNotNull { info ->
                try {
                    AppEntry(info.loadLabel(packageManager).toString(), info.activityInfo.packageName, info.loadIcon(packageManager))
                } catch (_: Exception) { null }
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase(Locale.getDefault()) }
        renderApps("")
    }

    private fun renderApps(query: String) {
        if (!::grid.isInitialized) return
        grid.removeAllViews()
        val filtered = apps.filter { it.label.contains(query.trim(), true) }
        val width = (resources.displayMetrics.widthPixels - dp(44)) / 4
        filtered.forEach { app ->
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(2), dp(8), dp(2), dp(10))
                isClickable = true
                isFocusable = true
                setOnClickListener { launch(app.packageName) }
            }
            val icon = android.widget.ImageView(this).apply {
                setImageDrawable(app.icon)
                scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
                background = rounded(Color.rgb(28, 32, 43), 17)
                setPadding(dp(10), dp(10), dp(10), dp(10))
            }
            item.addView(icon, LinearLayout.LayoutParams(dp(48), dp(48)))
            val label = TextView(this).apply {
                text = app.label
                textSize = 10.5f
                setTextColor(Color.rgb(225, 228, 236))
                gravity = Gravity.CENTER
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                setPadding(0, dp(7), 0, 0)
            }
            item.addView(label, LinearLayout.LayoutParams(-1, -2))
            grid.addView(item, GridLayout.LayoutParams().apply {
                width = width
                height = dp(92)
            })
        }
        if (filtered.isEmpty()) {
            grid.addView(TextView(this).apply {
                text = "No apps found"
                setTextColor(muted)
                textSize = 14f
                setPadding(dp(8), dp(18), 0, 0)
            })
        }
    }

    private fun launch(packageName: String) {
        packageManager.getLaunchIntentForPackage(packageName)?.let { startActivity(it) }
            ?: Toast.makeText(this, "App cannot be opened", Toast.LENGTH_SHORT).show()
    }

    private fun openLauncherSettings() {
        try {
            startActivity(Intent(android.provider.Settings.ACTION_HOME_SETTINGS))
        } catch (_: Exception) {
            startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))
        }
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onResume() {
        super.onResume()
        if (::grid.isInitialized) loadApps()
    }
}

private class SimpleWatcher(val changed: (String) -> Unit) : android.text.TextWatcher {
    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { changed(s?.toString() ?: "") }
    override fun afterTextChanged(s: android.text.Editable?) {}
}
