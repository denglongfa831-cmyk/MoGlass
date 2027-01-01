package com.moqiu.moglass.core

import androidx.compose.runtime.*

@Immutable
data class GlassStyle(
    val blur: Float = 2f, val tint: Float = .11f, val bend: Float = 7f,
    val dispersion: Float = .8f, val zoom: Float = 1.08f, val shine: Float = .68f,
    val thickness: Float = 11f, val shadow: Float = .28f, val corner: Float = 26f,
    val stiffness: Float = 430f, val damping: Float = .64f,
    val stretch: Float = .16f, val join: Float = 36f, val progressive: Boolean = false
) {
    companion object {
        val Clear = GlassStyle()
        val Frosted = GlassStyle(15f, .44f, 3f, .25f, 1.02f, .46f)
        val Liquid = GlassStyle(1f, .08f, 14f, 1.45f, 1.32f, .88f, 19f, .36f, 90f)
    }
}
val LocalGlassStyle = compositionLocalOf { GlassStyle.Clear }
val LocalFastScroll = compositionLocalOf { false }
class GlassMeter {
    var count by mutableIntStateOf(0)
        private set
    fun attach() { count++ }
    fun detach() { count-- }
}
val LocalGlassMeter = staticCompositionLocalOf { GlassMeter() }
