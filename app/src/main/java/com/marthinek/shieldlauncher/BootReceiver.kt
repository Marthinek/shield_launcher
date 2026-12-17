package com.marthinek.shieldlauncher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log

/**
 * Xiaomi Mi Box 4 on Android 9 does not reliably let the user select a
 * third-party HOME activity. Start the launcher after a normal boot as a
 * compatibility fallback. On Android 10+ background activity launches are
 * restricted, so those devices should use the normal HOME-role mechanism.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        // Android 9 (API 28) is the oldest known target where this fallback is needed.
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.P) return

        try {
            val launchIntent = Intent(context, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            context.startActivity(launchIntent)
            Log.i(TAG, "Started Shield Launcher after boot")
        } catch (error: Exception) {
            Log.e(TAG, "Could not start Shield Launcher after boot", error)
        }
    }

    private companion object {
        const val TAG = "ShieldLauncherBoot"
    }
}
