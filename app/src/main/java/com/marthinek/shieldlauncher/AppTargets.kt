package com.marthinek.shieldlauncher

/**
 * Package IDs verified on the NVIDIA SHIELD TV.
 */
object AppTargets {
    data class Target(val title: String, val packageName: String)

    val shortcuts = listOf(
        Target("Vodafone TV", "com.vodafone.vtv.atv.cz"),
        Target("Oneplay", "net.cme.voyo.cz.tvapp"),
        Target("YouTube", "com.google.android.youtube.tv")
    )
}
