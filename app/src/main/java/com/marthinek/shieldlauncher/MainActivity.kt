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
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private var backPresses = 0
    private var lastBackPressAt = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(16, 24, 32)
        window.navigationBarColor = Color.rgb(16, 24, 32)
        setContentView(createHomeScreen())
    }

    private fun createHomeScreen(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(56), dp(28), dp(56), dp(28))
            setBackgroundColor(Color.rgb(16, 24, 32))
        }

        val title = TextView(this).apply {
            text = "Co si chcete pustit?"
            setTextColor(Color.WHITE)
            textSize =  thirtyTwo
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            gravity = Gravity.CENTER
        }
        root.addView(title, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(34) })

        AppTargets.shortcuts.forEachIndexed { index, target ->
            val button = Button(this).apply {
                text = target.title
                isAllCaps = false
                textSize = 22f
                typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                background = roundedBackground(Color.rgb(35, 57, 69), Color.rgb(75, 132, 139))
                isFocusable = true
                isFocusableInTouchMode = true
                contentDescription = "Spustit ${target.title}"
                setOnClickListener { launchTarget(target) }
            }
            root.addView(button, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(76)
            ).apply {
                bottomMargin = if (index == AppTargets.shortcuts.lastIndex) 0 else dp(16)
            })
            button.setOnFocusChangeListener { view, hasFocus ->
                view.background = roundedBackground(
                    if (hasFocus) Color.rgb(55, 105, 113) else Color.rgb(35, 57, 69),
                    if (hasFocus) Color.WHITE else Color.rgb(75, 132, 139),
                    if (hasFocus) 3 else 1
                )
                view.scaleX = if (hasFocus) 1.025f else 1f
                view.scaleY = if (hasFocus) 1.025f else 1f
            }
            if (index == 0) button.requestFocus()
        }

        val hint = TextView(this).apply {
            text = "Pro servisní nabídku stiskněte 4× tlačítko Zpět"
            setTextColor(Color.LTGRAY)
            textSize = 13f
            gravity = Gravity.CENTER
        }
        root.addView(hint, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(28) })

        return root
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

    private fun roundedBackground(color: Int, stroke: Int, strokeWidth: Int = 1) =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(12).toFloat()
            setStroke(dp(strokeWidth), stroke)
        }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private companion object {
        const val thirtyTwo = 32f
    }
}
