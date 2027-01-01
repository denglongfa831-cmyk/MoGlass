package com.moqiu.moglass.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.*
import com.moqiu.moglass.blur.*
import com.moqiu.moglass.core.*
import com.moqiu.moglass.motion.*
import com.moqiu.moglass.optics.*

@Composable
fun CountSurface() {
    val meter = LocalGlassMeter.current
    DisposableEffect(meter) {
        meter.attach()
        onDispose { meter.detach() }
    }
}

@Composable
fun Glass(modifier: Modifier = Modifier, style: GlassStyle = LocalGlassStyle.current,
          onClick: (() -> Unit)? = null, first: Offset = Offset.Zero, second: Offset = Offset.Zero,
          radius: Float = 0f, content: @Composable BoxScope.() -> Unit = {}) {
    CountSurface()
    val fast = LocalFastScroll.current
    val sample = LocalSample.current
    val shader = remember { Optics() }
    val touch = remember { Touch() }
    val density = LocalDensity.current.density
    val dark = MaterialTheme.colorScheme.background.luminance() < .45f
    val shape = RoundedCornerShape(style.corner.dp)
    var origin by remember { mutableStateOf(Offset.Zero) }
    val combined = radius > 0f
    val hit = if(onClick != null) Modifier.clip(shape).clickable(onClick = onClick) else Modifier
    Box(modifier.elastic(touch,style,!combined).then(hit),contentAlignment = Alignment.Center) {
        val shadow = if(combined) Modifier else Modifier.shadow((style.shadow*22).dp,shape,false)
        Box(Modifier.matchParentSize().then(shadow)
            .onGloballyPositioned { origin = it.positionInRoot() }
            .graphicsLayer {
                if(size.width>0 && size.height>0) {
                    val fx = shader.apply(style,density,size.width,size.height,dark,
                        if(touch.down) touch.point else Offset.Zero,if(touch.down) 1f else 0f,first,second,radius)
                    renderEffect = gaussian(style.blur*density*when {
                        fast -> .18f
                        style.progressive -> .25f
                        else -> 1f
                    },fx).asComposeRenderEffect()
                    clip = true
                }
            }.replay(sample) { origin })
        content()
    }
}

@Composable
fun GlassButton(title: String, modifier: Modifier = Modifier, onClick: () -> Unit) =
    Glass(modifier.defaultMinSize(minHeight=48.dp),LocalGlassStyle.current.copy(corner=42f),onClick) {
        Text(title,Modifier.padding(horizontal=16.dp, vertical=10.dp),maxLines=1)
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlassSlider(value: Float, modifier: Modifier = Modifier, ticks: Int = 0, change: (Float) -> Unit) {
    val scale = remember(ticks) { SliderScale(0f..1f, if(ticks>1) GlasmioSliderTrackConfiguration(ticks) else null) }
    Glass(modifier.height(48.dp),GlassStyle.Clear.copy(zoom=1f,corner=24f)) {
        Slider(value.coerceIn(0f,1f),{ change(scale.select(it)) },Modifier.padding(horizontal=12.dp),steps=(ticks-2).coerceAtLeast(0),
            thumb = {
                Glass(Modifier.size(40.dp,32.dp).border(1.dp,MaterialTheme.colorScheme.primary.copy(.65f),RoundedCornerShape(20.dp)),
                    GlassStyle.Liquid.copy(tint=.65f,bend=4f,thickness=6f))
            })
    }
}

@Composable
fun Segment(labels: List<String>, index: Int, modifier: Modifier = Modifier, select: (Int) -> Unit) {
    Glass(modifier.fillMaxWidth(),GlassStyle.Frosted.copy(corner=30f)) {
        Row(Modifier.padding(4.dp)) {
            labels.forEachIndexed { i, label ->
                Box(Modifier.weight(1f).height(42.dp).clip(RoundedCornerShape(26.dp))
                    .background(if(index==i) MaterialTheme.colorScheme.primary else Color.Transparent)
                    .clickable { select(i) },contentAlignment=Alignment.Center) {
                    Text(label,color=if(index==i) MaterialTheme.colorScheme.onPrimary else LocalContentColor.current,fontSize=13.sp)
                }
            }
        }
    }
}
