package com.example.liquidglass

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private val ink = Color.rgb(35, 38, 43)
    private val muted = Color.rgb(105, 110, 118)
    private var quality = "MEDIUM"
    private var animationSeconds = 0.8f
    private lateinit var root: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(224, 228, 233)
        window.navigationBarColor = Color.rgb(224, 228, 233)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        showHome()
    }

    private fun bg(color: Int, radius: Float, stroke: Int = Color.TRANSPARENT): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius
            if (stroke != Color.TRANSPARENT) setStroke(dp(1), stroke)
        }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun text(value: String, size: Float, color: Int = ink, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.CENTER
            includeFontPadding = false
        }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(18), dp(16), dp(18), dp(16))
        background = bg(Color.argb(190, 255, 255, 255), dp(25).toFloat(), Color.argb(150,255,255,255))
        elevation = dp(3).toFloat()
    }

    private fun addGap(parent: LinearLayout, height: Int) {
        parent.addView(View(this), LinearLayout.LayoutParams(1, dp(height)))
    }

    private fun showHome() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(14))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(226,230,235), Color.rgb(197,204,213), Color.rgb(235,237,240))
            )
        }
        val scroll = ScrollView(this).apply { isFillViewport = true; addView(root) }
        setContentView(scroll)

        val top = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        top.addView(text("COMET", 12f, muted, true), LinearLayout.LayoutParams(0, dp(28), 1f))
        top.addView(text("6.7  ·  •••", 12f, muted, true))
        root.addView(top)
        addGap(root, 34)

        val date = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date())
        root.addView(text(date.uppercase(Locale.getDefault()), 11f, muted, true))
        addGap(root, 8)
        root.addView(text(SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()), 58f, ink, false).apply {
            gravity = Gravity.CENTER_VERTICAL
        })
        addGap(root, 18)

        val island = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(11), dp(18), dp(11))
            background = bg(Color.rgb(34,36,40), dp(30).toFloat())
        }
        island.addView(text("●     COMETOS", 11f, Color.WHITE, true))
        root.addView(island, LinearLayout.LayoutParams(-1, dp(42)))
        addGap(root, 22)

        val widget = card()
        widget.addView(text("Good to see you", 20f, ink, true))
        addGap(widget, 5)
        widget.addView(text("A calm space. Everything in its place.", 13f, muted))
        root.addView(widget, LinearLayout.LayoutParams(-1, -2))
        addGap(root, 18)

        root.addView(text("YOUR APPS", 11f, muted, true).apply { gravity = Gravity.START })
        addGap(root, 10)
        val appsCard = card()
        val apps = installedApps().take(12)
        if (apps.isEmpty()) {
            appsCard.addView(text("No apps found", 14f, muted))
        } else {
            for (chunk in apps.chunked(4)) {
                val row = LinearLayout(this).apply { gravity = Gravity.CENTER }
                chunk.forEach { resolve ->
                    val item = LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        gravity = Gravity.CENTER
                        setPadding(dp(5), dp(10), dp(5), dp(10))
                        val icon = text(resolve.loadLabel(packageManager).toString().take(1).uppercase(), 21f, ink, true)
                        icon.background = bg(Color.argb(220,245,246,248), dp(17).toFloat())
                        addView(icon, LinearLayout.LayoutParams(dp(48), dp(48)))
                        val label = text(resolve.loadLabel(packageManager).toString(), 10f, ink)
                        label.maxLines = 1
                        addView(label, LinearLayout.LayoutParams(-1, dp(24)))
                        setOnClickListener {
                            val launch = packageManager.getLaunchIntentForPackage(resolve.activityInfo.packageName)
                            if (launch != null) startActivity(launch)
                        }
                    }
                    row.addView(item, LinearLayout.LayoutParams(0, -2, 1f))
                }
                appsCard.addView(row)
            }
        }
        root.addView(appsCard, LinearLayout.LayoutParams(-1, -2))
        addGap(root, 18)

        val dock = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = bg(Color.argb(205,255,255,255), dp(28).toFloat(), Color.argb(170,255,255,255))
        }
        listOf("Phone", "Messages", "Camera", "Settings").forEach { label ->
            val t = text(label.take(1), 18f, ink, true)
            t.background = bg(Color.argb(220,238,240,243), dp(18).toFloat())
            val lp = LinearLayout.LayoutParams(0, dp(48), 1f)
            lp.setMargins(dp(4), 0, dp(4), 0)
            dock.addView(t, lp)
            t.setOnClickListener {
                val intent = when(label) {
                    "Phone" -> Intent(Intent.ACTION_DIAL)
                    "Messages" -> Intent(Intent.ACTION_MAIN).addCategory("android.intent.category.APP_MESSAGING")
                    "Camera" -> Intent("android.media.action.IMAGE_CAPTURE")
                    else -> Intent(android.provider.Settings.ACTION_SETTINGS)
                }
                try { startActivity(intent) } catch (_: Exception) { openSettings() }
            }
        }
        root.addView(dock, LinearLayout.LayoutParams(-1, dp(68)))
        root.setOnLongClickListener { openSettings(); true }
        scroll.setOnLongClickListener { openSettings(); true }
        root.setOnClickListener { }
        root.contentDescription = "Long press empty space to open CometOS settings"
        addGap(root, 8)
        root.addView(text("HOLD EMPTY SPACE  ·  SETTINGS", 9f, muted, true))
    }

    private fun installedApps() = packageManager.queryIntentActivities(
        Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0
    ).filter { it.activityInfo.packageName != packageName }
        .sortedBy { it.loadLabel(packageManager).toString().lowercase(Locale.getDefault()) }

    private fun openSettings() {
        val options = arrayOf("ULTRA", "HIGH", "MEDIUM", "LOW")
        AlertDialog.Builder(this)
            .setTitle("CometOS 6.7  ·  Settings")
            .setItems(arrayOf(
                "Graphics: $quality",
                "Performance mode",
                "Animation: ${"%.2f".format(Locale.US, animationSeconds)} sec",
                "Wallpaper & appearance",
                "About CometOS"
            )) { _, which ->
                when (which) {
                    0 -> AlertDialog.Builder(this).setTitle("Graphics quality").setSingleChoiceItems(options, options.indexOf(quality)) { d, i ->
                        quality = options[i]; d.dismiss(); openSettings()
                    }.setNegativeButton("Close", null).show()
                    1 -> AlertDialog.Builder(this).setMessage("Performance mode keeps effects lightweight for devices with 2 GB RAM.").setPositiveButton("Enable", null).show()
                    2 -> AlertDialog.Builder(this).setTitle("Animation duration").setSingleChoiceItems(arrayOf("0.36 sec", "0.60 sec", "0.80 sec", "1.20 sec", "2.00 sec"), -1) { d, i ->
                        animationSeconds = floatArrayOf(.36f,.60f,.80f,1.2f,2f)[i]; d.dismiss(); openSettings()
                    }.setNegativeButton("Close", null).show()
                    3 -> AlertDialog.Builder(this).setMessage("Wallpaper customization will be added in a later build.").setPositiveButton("OK", null).show()
                    4 -> AlertDialog.Builder(this).setMessage("CometOS 6.7\\nA lightweight glass-style Android home screen.").setPositiveButton("OK", null).show()
                }
            }.setNegativeButton("Close", null).show()
    }
}
