package com.marthinek.shieldlauncher

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.graphics.LinearGradient
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.SystemClock
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

private class LauncherBackground : Drawable() {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun draw(canvas: Canvas) {
        val b = bounds
        val w = b.width().toFloat()
        val h = b.height().toFloat()
        if (w <= 0f || h <= 0f) return

        paint.shader = LinearGradient(
            0f, 0f, w, h,
            intArrayOf(Color.rgb(5, 13, 29), Color.rgb(10, 27, 49), Color.rgb(5, 15, 32)),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(b, paint)
        paint.shader = null

        drawWave(canvas, w, h, Color.argb(42, 0, 130, 255), h * 0.18f, h * 0.12f)
        drawWave(canvas, w, h, Color.argb(30, 115, 65, 255), h * 0.82f, h * 0.10f)
        drawWave(canvas, w, h, Color.argb(22, 0, 210, 220), h * 0.92f, h * 0.055f)
    }

    private fun drawWave(canvas: Canvas, width: Float, height: Float, color: Int, baseY: Float, amplitude: Float) {
        val path = Path().apply {
            moveTo(0f, baseY)
            cubicTo(width * 0.22f, baseY - amplitude, width * 0.36f, baseY + amplitude, width * 0.58f, baseY - amplitude * 0.18f)
            cubicTo(width * 0.76f, baseY - amplitude * 0.62f, width * 0.86f, baseY + amplitude * 0.78f, width, baseY - amplitude * 0.28f)
        }
        paint.color = color
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = height * 0.0025f
        paint.strokeCap = Paint.Cap.ROUND
        canvas.drawPath(path, paint)
        paint.style = Paint.Style.FILL
    }

    override fun setAlpha(alpha: Int) { paint.alpha = alpha }
    override fun setColorFilter(colorFilter: android.graphics.ColorFilter?) { paint.colorFilter = colorFilter }
    @Deprecated("Deprecated in Android")
    override fun getOpacity(): Int = android.graphics.PixelFormat.OPAQUE
}

class MainActivity : Activity() {
    private var backPresses = 0
    private var lastBackPressAt = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(9, 15, 25)
        window.navigationBarColor = Color.rgb(9, 15, 25)
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        setContentView(createHomeScreen())
    }

    private fun createHomeScreen(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(112), dp(48), dp(112), dp(48))
            clipChildren = false
            clipToPadding = false
            background = LauncherBackground()
        }

        val title = TextView(this).apply {
            text = "Co si chcete pustit?"
            setTextColor(Color.WHITE)
            textSize = 38f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            gravity = Gravity.CENTER
        }
        root.addView(title, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(54) })

        val cards = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            clipChildren = false
            clipToPadding = false
        }
        root.addView(cards, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(290)
        ))

        val designs = listOf(
            CardDesign(Color.rgb(229, 91, 48)),
            CardDesign(Color.rgb(72, 132, 224)),
            CardDesign(Color.rgb(239, 55, 66))
        )

        AppTargets.shortcuts.forEachIndexed { index, target ->
            val design = designs[index]
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                isFocusable = true
                isFocusableInTouchMode = true
                setPadding(dp(18), dp(22), dp(18), dp(20))
                background = cardBackground(Color.rgb(27, 43, 59), design.accent, false)
                contentDescription = "Spustit ${target.title}"
                elevation = dp(2).toFloat()
                setOnClickListener { launchTarget(target) }
            }

            val appIcon = ImageView(this).apply {
                val icon = packageManager.getApplicationIcon(target.packageName)
                setImageDrawable(icon)
                scaleType = ImageView.ScaleType.FIT_CENTER
                contentDescription = target.title
            }
            card.addView(appIcon, LinearLayout.LayoutParams(dp(112), dp(112)).apply {
                bottomMargin = dp(28)
            })

            val name = TextView(this).apply {
                text = target.title
                setTextColor(Color.WHITE)
                textSize = 25f
                typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                gravity = Gravity.CENTER
                maxLines = 1
            }
            card.addView(name, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(10) })

            cards.addView(card, LinearLayout.LayoutParams(0, dp(280), 1f).apply {
                if (index > 0) marginStart = dp(28)
            })

            card.setOnFocusChangeListener { view, hasFocus ->
                view.background = cardBackground(
                    if (hasFocus) Color.rgb(43, 66, 85) else Color.rgb(27, 43, 59),
                    design.accent,
                    hasFocus
                )
                view.scaleX = if (hasFocus) 1.025f else 1f
                view.scaleY = if (hasFocus) 1.025f else 1f
                view.elevation = dp(if (hasFocus) 14 else 2).toFloat()
            }
            if (index == 0) card.requestFocus()
        }

        return root
    }

    private data class CardDesign(val accent: Int)

    private fun cardBackground(color: Int, accent: Int, focused: Boolean) =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(22).toFloat()
            setStroke(dp(if (focused) 4 else 2), if (focused) Color.WHITE else accent)
        }

    private fun launchTarget(target: AppTargets.Target) {
        val launchIntent = packageManager.getLaunchIntentForPackage(target.packageName)
        if (launchIntent == null) {
            Toast.makeText(
                this,
                "Nepodařilo se najít spouštěcí obrazovku aplikace ${target.title}.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        try {
            startActivity(launchIntent)
        } catch (error: Exception) {
            Toast.makeText(
                this,
                "Aplikaci ${target.title} se nepodařilo spustit: ${error.localizedMessage ?: "neznámá chyba"}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            val now = SystemClock.elapsedRealtime()
            backPresses = if (now - lastBackPressAt > 1800L) 1 else backPresses + 1
            lastBackPressAt = now
            if (backPresses >= 4) {
                backPresses = 0
                showServiceMenu()
            }
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    private val stockLauncherPackage = "com.google.android.tvlauncher"

    private fun showServiceMenu() {
        val stockDisabled = isStockLauncherDisabled()
        val items = mutableListOf(
            "Nastavení Androidu",
            if (stockDisabled) "Zapnout původní Google TV launcher" else "Vypnout původní Google TV launcher"
        )
        if (!stockDisabled) items.add("Spustit původní Google TV launcher")
        items.add("Výběr výchozí obrazovky")
        items.add("Zavřít")

        AlertDialog.Builder(this)
            .setTitle("Servisní nabídka")
            .setItems(items.toTypedArray()) { _, which ->
                when (items[which]) {
                    "Nastavení Androidu" -> runCatching {
                        startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))
                    }
                    "Zapnout původní Google TV launcher",
                    "Vypnout původní Google TV launcher" -> openStockLauncherSettings()
                    "Spustit původní Google TV launcher" -> launchStockLauncher()
                    "Výběr výchozí obrazovky" -> openHomeSettings()
                }
            }
            .show()
    }

    private fun isStockLauncherDisabled(): Boolean {
        return try {
            val state = packageManager.getApplicationEnabledSetting(stockLauncherPackage)
            state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED ||
                state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER ||
                state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_UNTIL_USED
        } catch (_: Exception) {
            false
        }
    }

    private fun openStockLauncherSettings() {
        val message = if (isStockLauncherDisabled()) {
            "Na další obrazovce stiskněte Povolit, aby se původní Google TV launcher znovu zpřístupnil."
        } else {
            "Na další obrazovce stiskněte Zakázat, pokud chcete používat pouze Shield Launcher."
        }

        AlertDialog.Builder(this)
            .setTitle("Původní Google TV launcher")
            .setMessage(message)
            .setPositiveButton("Otevřít nastavení") { _, _ ->
                val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.parse("package:$stockLauncherPackage")
                }
                try {
                    startActivity(intent)
                } catch (_: Exception) {
                    Toast.makeText(
                        this,
                        "Nepodařilo se otevřít nastavení původního launcheru.",
                        Toast.LENGTH_LONG
                    ).show()
                    runCatching {
                        startActivity(Intent(android.provider.Settings.ACTION_APPLICATION_SETTINGS))
                    }
                }
            }
            .setNegativeButton("Zrušit", null)
            .show()
    }

    private fun launchStockLauncher() {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            setPackage(stockLauncherPackage)
        }
        try {
            startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(
                this,
                "Původní launcher není dostupný. Zkontrolujte, zda je povolený.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun openHomeSettings() {
        val intent = Intent("android.settings.HOME_SETTINGS")
        if (intent.resolveActivity(packageManager) != null) {
            startActivity(intent)
        } else {
            Toast.makeText(this, "Nastavení výchozí obrazovky není dostupné.", Toast.LENGTH_LONG).show()
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
