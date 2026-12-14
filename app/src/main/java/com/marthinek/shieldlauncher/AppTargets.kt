package com.marthinek.shieldlauncher

/**
 * Package IDs are intentionally left unconfigured until verified on the target SHIELD.
 * Set a package name after checking the installed app on the device.
 */
object AppTargets {
    data class Target(val title: String, val packageName: String?)

    val shortcuts = listOf(
        Target("Vodafone TV", null),
        Target("Oneplay", null),
        Target("YouTube", null)
    )
}
