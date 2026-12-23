package com.example.liquidglass

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.content.pm.PackageManager
import android.content.SharedPreferences
import kotlin.math.max

class MainActivity : Activity() {
    private lateinit var prefs: SharedPreferences
    private lateinit var root: LinearLayout
    private var downX = 0f
    private var downY = 0f
    private var longPressTriggered = false
    private val handler = Handler(Looper.getMainLooper())
    private var longPressTask: Runnable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences("liquid_glass", MODE_PRIVATE)
        buildHome()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun glass(color: Int = 0x66FFFFFF): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(25).toFloat()
            setStroke(dp(1), 0x88FFFFFF.toInt())
        }

    private fun text(value: String, size: Float, color: Int = Color.WHITE): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        }

    private fun buildHome() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(18), dp(34), dp(18), dp(18))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(0xFFBFC4CC.toInt(), 0xFFE9E9EC.toInt(), 0xFF858B96.toInt())
            )
        }
        root.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    longPressTriggered = false
                    longPressTask = Runnable {
                        longPressTriggered = true
                        showSettings()
                    }
                    handler.postDelayed(longPressTask!!, 550)
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    longPressTask?.let { handler.removeCallbacks(it) }
                }
            }
            true
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val time = text("9:41", 17f, 0xFF24262A.toInt())
        header.addView(time, LinearLayout.LayoutParams(0, dp(36), 1f))
        header.addView(text("●  4G   ▰", 13f, 0xFF24262A.toInt()))
        root.addView(header, LinearLayout.LayoutParams(-1, dp(40)))

        val island = text("•  Liquid Glass  •", 13f)
        island.background = GradientDrawable().apply {
            setColor(Color.BLACK); cornerRadius = dp(40).toFloat()
        }
        root.addView(island, LinearLayout.LayoutParams(dp(178), dp(42)).apply {
            gravity = Gravity.CENTER; topMargin = dp(8); bottomMargin = dp(24)
        })

        val date = text("TUESDAY, DECEMBER 22", 12f, 0xFF34363A.toInt())
        root.addView(date, LinearLayout.LayoutParams(-1, dp(28)))
        val clock = text("09:41", 54f, 0xFF202226.toInt()).apply {
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
        }
        root.addView(clock, LinearLayout.LayoutParams(-1, dp(82)))

        val grid = GridLayout(this).apply {
            columnCount = 4
            useDefaultMargins = true
        }
        val apps = getLaunchableApps().take(20)
        apps.forEach { app ->
            val tile = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(3), dp(6), dp(3), dp(6))
            }
            val icon = ImageView(this).apply {
                setImageDrawable(app.loadIcon(packageManager))
                scaleType = ImageView.ScaleType.FIT_CENTER
                background = glass(0x99FFFFFF.toInt())
                setPadding(dp(12), dp(12), dp(12), dp(12))
            }
            tile.addView(icon, LinearLayout.LayoutParams(dp(58), dp(58)))
            tile.addView(text(app.loadLabel(packageManager).toString().take(12), 10f, Color.WHITE),
                LinearLayout.LayoutParams(dp(76), dp(25)))
            tile.setOnClickListener {
                val launch = packageManager.getLaunchIntentForPackage(app.activityInfo.packageName)
                if (launch != null) startActivity(launch)
            }
            grid.addView(tile, GridLayout.LayoutParams().apply {
                width = 0; height = dp(96); columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            })
        }
        root.addView(grid, LinearLayout.LayoutParams(-1, 0, 1f))

        val dock = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = glass(0x77FFFFFF)
            setPadding(dp(8), dp(8), dp(8), dp(8))
        }
        apps.take(4).forEach { app ->
            val icon = ImageView(this).apply {
                setImageDrawable(app.loadIcon(packageManager))
                background = glass(0x99FFFFFF.toInt())
                setPadding(dp(10), dp(10), dp(10), dp(10))
                scaleType = ImageView.ScaleType.FIT_CENTER
                setOnClickListener {
                    packageManager.getLaunchIntentForPackage(app.activityInfo.packageName)?.let { startActivity(it) }
                }
            }
            dock.addView(icon, LinearLayout.LayoutParams(0, dp(54), 1f).apply {
                setMargins(dp(5), 0, dp(5), 0)
            })
        }
        root.addView(dock, LinearLayout.LayoutParams(-1, dp(76)).apply { bottomMargin = dp(8) })
        setContentView(root)
        root.alpha = 0f
        root.animate().alpha(1f).setDuration(animationDuration()).setInterpolator(DecelerateInterpolator()).start()
    }

    private fun getLaunchableApps(): List<android.content.pm.ResolveInfo> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            .filter { it.activityInfo.packageName != packageName }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase() }
    }

    private fun animationDuration() = prefs.getInt("duration", 500).toLong()

    private fun showSettings() {
        val options = arrayOf(
            "Графика: ${prefs.getString("quality", "HIGH")}",
            "Длительность анимации: ${prefs.getInt("duration", 500)} мс",
            "Сменить обои",
            "Информация о возможностях"
        )
        AlertDialog.Builder(this)
            .setTitle("Liquid Glass • Настройки")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> chooseQuality()
                    1 -> chooseDuration()
                    2 -> {
                        val pick = Intent(Intent.ACTION_SET_WALLPAPER)
                        startActivity(pick)
                    }
                    3 -> AlertDialog.Builder(this).setTitle("Liquid Glass 0.1")
                        .setMessage("Сейчас доступны главный экран, список приложений, стеклянные плитки, док и базовые настройки. Экран блокировки, системные панели и Dynamic Island требуют отдельных компонентов и разрешений Android.")
                        .setPositiveButton("Понятно", null).show()
                }
            }.setNegativeButton("Закрыть", null).show()
    }

    private fun chooseQuality() {
        val modes = arrayOf("ULTRA", "HIGH", "MEDIUM", "LOW", "Performance Mode")
        AlertDialog.Builder(this).setTitle("Графика")
            .setSingleChoiceItems(modes, modes.indexOf(prefs.getString("quality", "HIGH"))) { dialog, which ->
                prefs.edit().putString("quality", modes[which]).apply()
                dialog.dismiss()
                Toast.makeText(this, "Режим: ${modes[which]}", Toast.LENGTH_SHORT).show()
            }.setNegativeButton("Отмена", null).show()
    }

    private fun chooseDuration() {
        val values = arrayOf("360 мс", "500 мс", "800 мс", "1200 мс", "1600 мс", "2000 мс")
        val millis = intArrayOf(360, 500, 800, 1200, 1600, 2000)
        val current = millis.indices.minByOrNull { kotlin.math.abs(millis[it] - animationDuration()) } ?: 1
        AlertDialog.Builder(this).setTitle("Длительность анимации")
            .setSingleChoiceItems(values, current) { dialog, which ->
                prefs.edit().putInt("duration", millis[which]).apply()
                dialog.dismiss()
                buildHome()
            }.setNegativeButton("Отмена", null).show()
    }

}
