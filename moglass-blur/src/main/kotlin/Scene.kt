package com.moqiu.moglass.blur

import android.graphics.RenderEffect
import android.graphics.Shader
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.layer.*
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.*

class Sample internal constructor(val layer: GraphicsLayer) {
    var origin by mutableStateOf(Offset.Zero)
}
val LocalSample = staticCompositionLocalOf<Sample> { error("GlassScene required") }

@Composable
fun GlassScene(modifier: Modifier = Modifier, background: @Composable BoxScope.() -> Unit,
               content: @Composable BoxScope.() -> Unit) {
    val layer = rememberGraphicsLayer()
    val sample = remember(layer) { Sample(layer) }
    Box(modifier) {
        Box(Modifier.matchParentSize().onGloballyPositioned { sample.origin = it.positionInRoot() }
            .drawWithContent {
                layer.record { this@drawWithContent.drawContent() }
                drawLayer(layer)
            }, content = background)
        CompositionLocalProvider(LocalSample provides sample) { content() }
    }
}
fun Modifier.replay(sample: Sample, position: () -> Offset) = drawWithContent {
    val delta = sample.origin - position()
    drawContext.canvas.save()
    drawContext.canvas.translate(delta.x, delta.y)
    drawLayer(sample.layer)
    drawContext.canvas.restore()
}
// Only immutable effects are shared. The input shader is private to each consumer.
private val radii = object : android.util.LruCache<Float, RenderEffect>(24) {
    override fun create(key: Float): RenderEffect =
        RenderEffect.createBlurEffect(key, key, Shader.TileMode.CLAMP)
}
fun gaussian(px: Float, effect: RenderEffect): RenderEffect {
    if (px < .6f) return effect
    val radius = kotlin.math.round(px * 2f) / 2f
    return RenderEffect.createChainEffect(effect, requireNotNull(radii.get(radius)))
}
