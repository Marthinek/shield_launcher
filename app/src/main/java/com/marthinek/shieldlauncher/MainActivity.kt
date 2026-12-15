package com.marthinek.shieldlauncher

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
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
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(10, 18, 31), Color.rgb(17, 34, 48), Color.rgb(10, 22, 34))
            )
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
            CardDesign("V", "TELEVIZE", "Sledujte své\\noblíbené pořady", Color.rgb(229, 91, 48)),
            CardDesign("1", "FILMY A SERIÁLY", "Filmy, seriály\\na premiéry", Color.rgb(72, 132, 224)),
            CardDesign("▶", "VIDEA", "Videa a zábava\\npro každého", Color.rgb(239, 55, 66))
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

    private fun showServiceMenu() {
        AlertDialog.Builder(this)
            .setTitle("Servisní nabídka")
            .setItems(arrayOf("Nastavení Androidu", "Výběr výchozí obrazovky", "Zavřít")) { _, which ->
                when (which) {
                    0 -> runCatching { startActivity(Intent(android.provider.Settings.ACTION_SETTINGS)) }
                    1 -> openHomeSettings()
                }
            }
            .show()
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
