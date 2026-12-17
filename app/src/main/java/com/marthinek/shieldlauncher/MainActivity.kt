package com.marthinek.shieldlauncher

import android.app.Activity
import android.app.AlertDialog
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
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
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.ListView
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

            // A service may not be installed on every Android TV device.
            // Never let a missing shortcut icon crash the entire launcher.
            val appIcon: View = try {
                ImageView(this).apply {
                    setImageDrawable(packageManager.getApplicationIcon(target.packageName))
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    contentDescription = target.title
                }
            } catch (_: Exception) {
                TextView(this).apply {
                    text = when (target.packageName) {
                        "com.vodafone.vtv.atv.cz" -> "V"
                        "net.cme.voyo.cz.tvapp" -> "1"
                        "com.google.android.youtube.tv" -> "▶"
                        else -> target.title.take(1)
                    }
                    setTextColor(Color.WHITE)
                    textSize = 48f
                    typeface = Typeface.create("sans-serif-black", Typeface.NORMAL)
                    gravity = Gravity.CENTER
                    background = GradientDrawable().apply {
                        shape = GradientDrawable.OVAL
                        setColor(design.accent)
                    }
                    contentDescription = target.title
                }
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
        val items = arrayOf(
            "Nastavení Androidu",
            "Další aplikace",
            "Zpět na původní Xiaomi obrazovku",
            "Informace o Shield Launcheru",
            "Výběr výchozí obrazovky",
            "Zavřít"
        )

        AlertDialog.Builder(this)
            .setTitle("Servisní nabídka")
            .setItems(items) { _, which ->
                when (which) {
                    0 -> runCatching {
                        startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))
                    }
                    1 -> showInstalledApps()
                    2 -> returnToOriginalHome()
                    3 -> showAppInfoHelp()
                    4 -> openHomeSettings()
                }
            }
            .show()
    }

    /**
     * Opens the device's existing Home activity without force-stopping this app.
     * This keeps BOOT_COMPLETED delivery enabled for the next power-on.
     */
    @Suppress("DEPRECATION")
    private fun returnToOriginalHome() {
        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val homeActivities = packageManager.queryIntentActivities(
            homeIntent,
            PackageManager.MATCH_DEFAULT_ONLY
        )

        val target = homeActivities
            .filter { it.activityInfo?.packageName != packageName }
            .maxWithOrNull(
                compareBy<ResolveInfo> { it.priority }
                    .thenBy { it.preferredOrder }
                    .thenBy { it.isDefault }
            )
            ?.activityInfo
            ?.let { ComponentName(it.packageName, it.name) }

        if (target == null) {
            Toast.makeText(
                this,
                "Nepodařilo se najít původní domovskou obrazovku.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                component = target
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        } catch (error: Exception) {
            Toast.makeText(
                this,
                "Původní obrazovku se nepodařilo otevřít: ${error.localizedMessage ?: "neznámá chyba"}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun showAppInfoHelp() {
        AlertDialog.Builder(this)
            .setTitle("Informace o Shield Launcheru")
            .setMessage(
                "Zde můžeš otevřít systémové informace o aplikaci. " +
                    "Pozor: volba Vynutit zastavení aplikaci označí jako zastavenou a " +
                    "automatické spuštění po restartu nemusí fungovat, dokud ji znovu ručně nespustíš. " +
                    "Pro běžný návrat do Xiaomi použij předchozí položku."
            )
            .setPositiveButton("Otevřít informace") { _, _ ->
                try {
                    val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.parse("package:$packageName")
                    }
                    startActivity(intent)
                } catch (_: Exception) {
                    Toast.makeText(
                        this,
                        "Informace o aplikaci nejsou dostupné.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            .setNegativeButton("Zpět", null)
            .show()
    }

    private data class InstalledApp(
        val label: String,
        val packageName: String,
        val activityName: String,
        val icon: Drawable
    )

    @Suppress("DEPRECATION")
    private fun findInstalledApps(): List<InstalledApp> {
        val appsByPackage = linkedMapOf<String, InstalledApp>()

        fun addActivities(intent: Intent) {
            packageManager.queryIntentActivities(intent, 0).forEach { resolveInfo ->
                val activityInfo = resolveInfo.activityInfo ?: return@forEach
                val appPackage = activityInfo.packageName
                if (appPackage == packageName || appPackage == "com.google.android.tvlauncher") {
                    return@forEach
                }

                if (!appsByPackage.containsKey(appPackage)) {
                    runCatching {
                        val appInfo = packageManager.getApplicationInfo(appPackage, 0)
                        appsByPackage[appPackage] = InstalledApp(
                            label = packageManager.getApplicationLabel(appInfo).toString(),
                            packageName = appPackage,
                            activityName = activityInfo.name,
                            icon = packageManager.getApplicationIcon(appInfo)
                        )
                    }
                }
            }
        }

        addActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER))
        addActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER))

        // Google Play Store is important on SHIELD; include it even if its TV activity
        // does not advertise the standard Leanback launcher category.
        runCatching {
            val playIntent = packageManager.getLaunchIntentForPackage("com.android.vending")
            val resolved = playIntent?.let { packageManager.resolveActivity(it, 0) }
            val activityInfo = resolved?.activityInfo
            if (activityInfo != null && !appsByPackage.containsKey(activityInfo.packageName)) {
                val appInfo = packageManager.getApplicationInfo(activityInfo.packageName, 0)
                appsByPackage[activityInfo.packageName] = InstalledApp(
                    label = "Google Play",
                    packageName = activityInfo.packageName,
                    activityName = activityInfo.name,
                    icon = packageManager.getApplicationIcon(appInfo)
                )
            }
        }

        return appsByPackage.values.sortedBy { it.label.lowercase() }
    }

    private fun showInstalledApps() {
        val apps = findInstalledApps()
        if (apps.isEmpty()) {
            AlertDialog.Builder(this)
                .setTitle("Další aplikace")
                .setMessage("Nebyly nalezeny žádné další spustitelné aplikace.")
                .setPositiveButton("Zavřít", null)
                .show()
            return
        }

        val list = ListView(this).apply {
            isFocusable = true
            isFocusableInTouchMode = true
            itemsCanFocus = false
            isVerticalScrollBarEnabled = true
            divider = android.graphics.drawable.ColorDrawable(Color.argb(35, 255, 255, 255))
            dividerHeight = dp(1)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(500)
            )
            adapter = InstalledAppAdapter(apps)
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle("Další aplikace")
            .setView(list)
            .setNegativeButton("Zavřít", null)
            .create()

        list.setOnItemClickListener { _, _, position, _ ->
            dialog.dismiss()
            launchInstalledApp(apps[position])
        }
        dialog.setOnShowListener {
            list.requestFocus()
            list.setSelection(0)
        }
        dialog.show()
    }

    private inner class InstalledAppAdapter(
        private val apps: List<InstalledApp>
    ) : BaseAdapter() {
        override fun getCount(): Int = apps.size
        override fun getItem(position: Int): InstalledApp = apps[position]
        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val app = getItem(position)
            val row = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(20), dp(12), dp(20), dp(12))
                background = android.graphics.drawable.StateListDrawable().apply {
                    addState(
                        intArrayOf(android.R.attr.state_selected),
                        GradientDrawable().apply {
                            setColor(Color.rgb(47, 83, 112))
                            cornerRadius = dp(10).toFloat()
                            setStroke(dp(2), Color.WHITE)
                        }
                    )
                    addState(
                        intArrayOf(android.R.attr.state_activated),
                        GradientDrawable().apply {
                            setColor(Color.rgb(47, 83, 112))
                            cornerRadius = dp(10).toFloat()
                        }
                    )
                    addState(
                        intArrayOf(),
                        GradientDrawable().apply {
                            setColor(Color.rgb(25, 43, 62))
                            cornerRadius = dp(10).toFloat()
                        }
                    )
                }
            }

            val icon = ImageView(this@MainActivity).apply {
                setImageDrawable(app.icon)
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
            row.addView(icon, LinearLayout.LayoutParams(dp(48), dp(48)))

            val label = TextView(this@MainActivity).apply {
                text = app.label
                setTextColor(Color.WHITE)
                textSize = 20f
                typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(22), 0, 0, 0)
                maxLines = 1
            }
            row.addView(label, LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            ))
            return row
        }
    }

    private fun launchInstalledApp(app: InstalledApp) {
        try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                component = ComponentName(app.packageName, app.activityName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        } catch (error: Exception) {
            Toast.makeText(
                this,
                "Aplikaci ${app.label} se nepodařilo spustit: ${error.localizedMessage ?: "neznámá chyba"}",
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
