package com.moqiu.moglass.motion

import androidx.compose.animation.core.*
import androidx.compose.foundation.gestures.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.*
import com.moqiu.moglass.core.GlassStyle
import kotlin.math.abs

@Stable
class Touch {
    var point by mutableStateOf(Offset.Zero)
    var down by mutableStateOf(false)
    var bias by mutableFloatStateOf(0f)
}
@Composable
fun Modifier.elastic(touch: Touch, style: GlassStyle, deform: Boolean = true): Modifier {
    val spec = spring<Float>(style.damping,style.stiffness)
    val lift by animateFloatAsState(if(touch.down) 1f else 0f,spec,label="press")
    val axis by animateFloatAsState(touch.bias,spec,label="stretch")
    return pointerInput(touch) {
        awaitEachGesture {
            val start = awaitFirstDown(false, PointerEventPass.Initial)
            touch.point = start.position
            touch.down = true
            try {
                do {
                    val change = awaitPointerEvent(PointerEventPass.Initial).changes.first { it.id == start.id }
                    val v = change.position - change.previousPosition
                    touch.point = change.position
                    touch.bias = ((abs(v.x)-abs(v.y))*12f/(change.uptimeMillis-change.previousUptimeMillis).coerceAtLeast(1)/density/20f).coerceIn(-1f,1f)
                } while(change.pressed)
            } finally {
                touch.down = false
                touch.bias = 0f
            }
        }
    }.graphicsLayer {
        if(deform) {
            scaleX = 1f-.048f*lift+axis*style.stretch
            scaleY = 1f-.048f*lift-axis*style.stretch
        }
    }
}
