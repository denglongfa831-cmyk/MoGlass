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
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.compose.LifecycleResumeEffect

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var active by remember { mutableStateOf(true) }
            LifecycleResumeEffect(Unit) {
                active = true
                onPauseOrDispose { active = false }
            }
            val holder = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
            if(active) holder.SaveableStateProvider("app") { App() }
        }
    }
}

val materials = listOf(GlassStyle.Clear,GlassStyle.Frosted,GlassStyle.Liquid)
val names = listOf("Clear","Frosted","Liquid")
val pages = listOf("概览","组件","实验室","性能")
val scenes = listOf("山海","织光","夜幕","字格")

@Composable
fun App() {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var detail by rememberSaveable { mutableStateOf("") }
    var theme by rememberSaveable { mutableIntStateOf(0) }
    var scene by rememberSaveable { mutableIntStateOf(0) }
    var material by rememberSaveable { mutableIntStateOf(2) }
    val dark = when(theme) { 0 -> isSystemInDarkTheme(); 1 -> false; else -> true }
    val palette = if(dark) darkColorScheme(primary=Color(0xff80E9D0),background=Color(0xff09191F),onBackground=Color(0xffE8FFFB))
        else lightColorScheme(primary=Color(0xff086C69),background=Color(0xffECF6F4),onBackground=Color(0xff102F39))
    BackHandler(detail.isNotEmpty() || tab!=0) { if(detail.isNotEmpty()) detail="" else tab=0 }
    val meter = remember { GlassMeter() }
    MaterialTheme(colorScheme=palette) {
        CompositionLocalProvider(LocalContentColor provides palette.onBackground, LocalGlassMeter provides meter,
            LocalGlassStyle provides GlassStyle.Frosted.copy(blur=9f,tint=.62f)) {
            GlassScene(Modifier.fillMaxSize().background(palette.background),background={
                Box(Modifier.fillMaxSize().background(palette.background)) { Art(scene,Modifier.fillMaxSize().alpha(if(dark) .24f else .29f)) }
            }) {
                GlassScene(Modifier.fillMaxSize(),background={
                    Box(Modifier.fillMaxSize().replay(LocalSample.current) { Offset.Zero })
                    Box(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding().padding(horizontal=18.dp)) {
                        key(tab,detail) {
                            when {
                                detail=="开源致谢" -> Credits { detail="" }
                                detail.isNotEmpty() -> Example(detail) { detail="" }
                                tab==0 -> Feed {
                                    Row(verticalAlignment=Alignment.CenterVertically) {
                                        Image(androidx.compose.ui.res.painterResource(R.drawable.mark),null,Modifier.size(44.dp).clip(RoundedCornerShape(15.dp)))
                                        Spacer(Modifier.width(12.dp))
                                        Title("MoGlass")
                                        Spacer(Modifier.weight(1f))
                                        Text("0.1.0   /   MoQiu",fontSize=13.sp)
                                    }
                                    Stage(scene,materials[material],0,Modifier.fillMaxWidth().height(316.dp))
                                    Segment(names,material) { material=it }
                                    Segment(scenes,scene) { scene=it }
                                    Row(horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                                        GlassButton("浏览组件",Modifier.weight(1f)) { tab=1 }
                                        GlassButton("进入实验室",Modifier.weight(1f)) { tab=2 }
                                    }
                                    Segment(listOf("跟随系统","浅色","深色"),theme) { theme=it }
                                    GlassButton("开源致谢") { detail="开源致谢" }
                                }
                                tab==1 -> Catalog { detail=it }
                                tab==2 -> Lab(scene) { scene=it }
                                else -> Performance(scene)
                            }
                        }
                    }
                }) {
                    if(detail.isEmpty()) GlassBar(pages,tab,Modifier.align(Alignment.BottomCenter)
                        .navigationBarsPadding().padding(horizontal=22.dp,vertical=12.dp),{ Glyph(it) }) { tab=it }
                }
            }
        }
    }
}

@Composable fun Title(text: String) = Text(text,fontSize=29.sp,fontWeight=FontWeight.Bold,letterSpacing=(-.8).sp)
@Composable fun Feed(content: @Composable ColumnScope.()->Unit) {
    val scroll = rememberScrollState()
    CompositionLocalProvider(LocalFastScroll provides scroll.isScrollInProgress) {
        Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(top=16.dp,bottom=116.dp),
            verticalArrangement=Arrangement.spacedBy(14.dp),content=content)
    }
}
@Composable fun Glyph(which: Int) {
    val ink = LocalContentColor.current
    Canvas(Modifier.size(24.dp)) {
        val s = Stroke(1.7.dp.toPx(),cap=StrokeCap.Round,join=StrokeJoin.Round)
        val u=size.width/24
        when(which) {
            0 -> { drawCircle(ink,9*u,style=s); drawCircle(ink,4*u,Offset(14*u,10*u),style=s) }
            1 -> repeat(4) { drawRoundRect(ink,Offset((3+10*(it%2))*u,(3+10*(it/2))*u),Size(7*u,7*u),CornerRadius(2*u),s) }
            2 -> repeat(2) { val x=(8+8*it)*u; drawLine(ink,Offset(x,3*u),Offset(x,21*u),s.width); drawCircle(ink,3*u,Offset(x,(8+8*it)*u)) }
            else -> drawPath(Path().apply { moveTo(u,13*u);lineTo(6*u,13*u);lineTo(10*u,4*u);lineTo(14*u,20*u);lineTo(18*u,11*u);lineTo(23*u,11*u) },ink,style=s)
        }
    }
}
