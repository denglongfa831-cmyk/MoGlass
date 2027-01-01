package com.moqiu.moglass.demo

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.layout.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.moqiu.moglass.components.*
import com.moqiu.moglass.core.*
import com.moqiu.moglass.blur.*
import kotlinx.coroutines.*
import kotlin.math.*
import io.github.neoruaa.glasmio.glass.GlassSurface
import io.github.neoruaa.glasmio.glass.render.backdrops.*

@Composable
fun Art(scene: Int, modifier: Modifier, phase: Float=0f) {
    Canvas(modifier) {
        val w=size.width
        val h=size.height
        if(scene==0) {
            drawRect(Brush.verticalGradient(listOf(Color(0xff498AA1),Color(0xffFFDEB4),Color(0xff68BEBD))))
            drawCircle(Color(0xfffff8e4),w*.10f,Offset(w*.68f,h*.31f))
            repeat(6) { k ->
                val path=Path()
                path.moveTo(0f,h)
                repeat(241) { i ->
                    val x=i/240f
                    val y=.37f+k*.091f+.082f*sin(6*x+k*2.4f+phase)+.037f*cos(x*14+k)+.013f*sin(x*42+k)+.004f*cos(x*193)
                    path.lineTo(w*x,h*y)
                }
                path.lineTo(w,h)
                path.close()
                drawPath(path,listOf(0xffC4BCAF,0xff8BAAA7,0xff559290,0xff296B76,0xff1C4F63,0xff113242)[k].let { Color(it) })
            }
            repeat(9) { i ->
                val x=(.11f+i*.044f)*w
                val y=(.28f+.055f*sin(i*1.2f))*h
                drawPath(Path().apply { moveTo(x,y);quadraticTo(x+5,y,x+10,y+6);quadraticTo(x+15,y,x+21,y) },Color(0xaa183749),style=Stroke(1.dp.toPx()))
            }
        } else if(scene==3) {
            drawRect(Color(0xffE7EFEB))
            val step=28.dp.toPx()
            for(i in 0..(w/step).toInt()) drawLine(Color(0x55216675),Offset(i*step,0f),Offset(i*step,h))
            for(i in 0..(h/step).toInt()) drawLine(Color(0x55216675),Offset(0f,i*step),Offset(w,i*step))
            val paint=android.graphics.Paint(1).apply { textSize=22.sp.toPx();color=0xff184951.toInt();isFakeBoldText=true }
            repeat((h/step).toInt()+2) { drawContext.canvas.nativeCanvas.drawText("MoGlass   0123    光学实验   4567    MoQiu",8f,it*step,paint) }
        } else {
            drawRect(if(scene==1) Color(0xff473060) else Color(0xff071526))
            repeat(124) { i ->
                val t=i/124f
                val y=h*(.02f+t)
                val path=Path().apply {
                    moveTo(-10f,y)
                    cubicTo(w*.32f,h*(1.4f-t+sin(phase)*.3f),w*.74f,h*(t*1.6f-.4f),w+10,h*(.3f+.5f*cos(phase+t*5)))
                }
                drawPath(path,Color.hsv((if(scene==1) 333f-172*t else 213f-48*t),.56f,.57f+.42f*sin(t*PI.toFloat())),style=Stroke(if(scene==1) h/90 else 1.6f))
            }
        }
    }
}

@Composable
fun Original(modifier: Modifier, backdrop: LayerBackdrop, corner: Float) {
    CountSurface()
    GlassSurface(modifier=modifier,backdrop=backdrop,shape=RoundedCornerShape(corner.dp),onClick={}) {}
}

@Composable
fun Stage(scene: Int, style: GlassStyle, mode: Int, modifier: Modifier, original: Boolean=false, count: Int=1, auto:Boolean=false) {
    val ref=rememberLayerBackdrop()
    var pos by rememberSaveable { mutableFloatStateOf(.46f) }
    var vert by rememberSaveable { mutableFloatStateOf(.48f) }
    val phase = if(mode==4) {
        val anim = rememberInfiniteTransition(label="art")
        anim.animateFloat(0f,2f*PI.toFloat(),infiniteRepeatable(tween(9000,easing=LinearEasing)),label="wave").value
    } else 0f
    val scroll=rememberLazyListState()
    // Frame-time based trajectory shared by both renderers, independent of screen Hz.
    val clock=remember { mutableFloatStateOf(0f) }
    val speed=LocalDensity.current.density*1250f
    LaunchedEffect(auto,mode,count,original) {
        clock.floatValue=0f
        if(auto) {
            if(mode==7) scroll.scrollToItem(0)
            val start=withFrameNanos { it }
            var last=start
            while(isActive) {
                val now=withFrameNanos { it }
                if(mode==7) {
                    if(!scroll.canScrollForward) scroll.scrollToItem(0)
                    scroll.scrollBy(speed*(now-last)/1e9f)
                } else clock.floatValue=(now-start)/1e9f
                last=now
            }
        }
    }
    CompositionLocalProvider(LocalFastScroll provides scroll.isScrollInProgress) {
        SampleStage(original,ref,modifier.clip(RoundedCornerShape(32.dp)),background={
            Box(Modifier.fillMaxSize()) {
                if(mode==4 || mode==7) LazyColumn(Modifier.fillMaxSize(),state=scroll) {
                    items(120) { i ->
                        Box(Modifier.fillMaxWidth().height(150.dp)) {
                            Art((i+scene+1)%4,Modifier.fillMaxSize(),phase)
                            Text("MoGlass    /    ${i+1}",Modifier.padding(18.dp),color=Color.White,fontSize=25.sp)
                        }
                    }
                } else {
                    ArtWithLabel(scene)
                }
            }
        }) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val w=constraints.maxWidth.toFloat()
                val h=constraints.maxHeight.toFloat()
                val side=minOf(maxWidth*.42f,maxHeight*.52f,156.dp)
                val half=with(LocalDensity.current) { side.toPx()/2 }
                val center=Offset(half+pos*(w-2*half),half+vert*(h-2*half))
                val springX=remember(mode) { Animatable(0f) }
                val springY=remember(mode) { Animatable(0f) }
                val scope=rememberCoroutineScope()
                val latest by rememberUpdatedState(style)
                val drag=Modifier.pointerInput(w,h,mode) {
                    detectDragGestures(onDragEnd={
                        if(mode==2) {
                            val spec=spring<Float>(latest.damping,latest.stiffness)
                            scope.launch { springX.snapTo(pos-.5f);pos=.5f;springX.animateTo(0f,spec) }
                            scope.launch { springY.snapTo(vert-.5f);vert=.5f;springY.animateTo(0f,spec) }
                        }
                    },onDragStart={
                        if(mode==2) {
                            pos+=springX.value;vert+=springY.value
                            scope.launch { springX.snapTo(0f);springY.snapTo(0f) }
                        }
                    }) { change,delta ->
                        change.consume()
                        pos=(pos+delta.x/max(1f,w-2*half)).coerceIn(0f,1f)
                        vert=(vert+delta.y/max(1f,h-2*half)).coerceIn(0f,1f)
                    }
                }
                when {
                    mode==1 -> Glass(Modifier.fillMaxSize().then(drag),style,first=center,
                        second=Offset(w*.72f,h*.52f),radius=half*.76f)
                    count>1 -> {
                        val cols=if(count==5) 3 else 5
                        val rows=(count+cols-1)/cols
                        repeat(count) { i ->
                            val tile=Modifier.offset(maxWidth*(i%cols)/cols,maxHeight*(i/cols)/rows)
                                .size(maxWidth/cols,maxHeight/rows).padding(4.dp)
                                .offset { IntOffset(0,(if(auto) 3.dp.toPx()*sin(clock.floatValue*4+i) else 0f).roundToInt()) }
                            if(original) Original(tile,ref,style.corner) else Glass(tile,style)
                        }
                    }
                    else -> {
                        val lens=Modifier.offset { IntOffset(
                            ((if(auto) .5f+.46f*sin(clock.floatValue*2) else pos+springX.value)*(w-2*half)).roundToInt(),
                            ((if(auto) .5f+.44f*sin(clock.floatValue*4) else vert+springY.value)*(h-2*half)).roundToInt()) }.size(side).then(if(auto) Modifier.graphicsLayer {
                            if(mode==2) {
                                val stretch=style.stretch*cos(clock.floatValue*4)
                                scaleX=1f+stretch
                                scaleY=1f-stretch
                            }
                        } else drag)
                        if(mode==5) {
                            val base=Modifier.align(Alignment.Center).fillMaxWidth(.85f).height(108.dp)
                            val top=Modifier.align(Alignment.BottomCenter).padding(18.dp).fillMaxWidth().height(64.dp)
                            val next=rememberLayerBackdrop()
                            val rootOrigin=remember { mutableStateOf(Offset.Zero) }
                            SampleStage(original,next,Modifier.fillMaxSize(),background={
                                if(original) ArtWithLabel(scene)
                                else Box(Modifier.fillMaxSize().onGloballyPositioned { rootOrigin.value=it.positionInRoot() }
                                    .replay(LocalSample.current) { rootOrigin.value })
                                if(original) { Original(base,ref,32f); Original(top,ref,32f) }
                                else { Glass(base,style.copy(corner=32f));Glass(top,style.copy(corner=32f)) }
                            }) {
                                if(original) Original(lens,next,style.corner) else Glass(lens,style)
                            }
                        } else if(original) Original(lens,ref,style.corner) else Glass(lens,style)
                    }
                }
            }
        }
    }
}


@Composable
private fun BoxScope.ArtWithLabel(scene:Int) {
    Art(scene,Modifier.fillMaxSize())
                    if(scene!=3) {
                        Text(listOf("山 海","织 光","夜 幕")[scene],Modifier.align(Alignment.Center),
                            color=Color.White.copy(.88f),fontSize=42.sp,letterSpacing=6.sp,fontWeight=FontWeight.Light)
                        Text("MOGLASS     /     0${scene+1}",Modifier.align(Alignment.BottomStart).padding(20.dp),
                            color=Color.White,fontSize=11.sp,letterSpacing=2.sp)
                    }
}

@Composable
private fun SampleStage(original:Boolean,ref:LayerBackdrop,modifier:Modifier,
                        background:@Composable BoxScope.()->Unit,content:@Composable BoxScope.()->Unit) {
    if(original) Box(modifier) {
        Box(Modifier.matchParentSize().layerBackdrop(ref),content=background)
        content()
    } else GlassScene(modifier,background,content)
}
