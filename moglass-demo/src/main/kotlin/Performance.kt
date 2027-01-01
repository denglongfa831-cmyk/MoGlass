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
import android.view.FrameMetrics
import android.view.Window
import android.os.HandlerThread
import android.os.Handler
import android.os.Debug
import android.os.SystemClock

internal data class Stats(val fps:Float,val mean:Double,val p95:Double,val p99:Double,val jank:Int,val lost:Int)
internal class Frames(start:Long) {
    private var last=start
    private val times=ArrayList<Long>(240)
    private var missed=0
    private var lost=0
    @Synchronized fun add(duration:Long,deadline:Long,drop:Int) {
        if(duration<=0) return
        times.add(duration)
        if(deadline>0 && duration>deadline) missed++
        lost+=drop
    }
    @Synchronized fun sample(now:Long):Stats {
        times.sort()
        fun quantile(p:Double)=if(times.isEmpty()) 0.0 else times[ceil(times.size*p).toInt()-1]/1e6
        val result=Stats(times.size*1000f/max(1L,now-last),if(times.isEmpty()) 0.0 else times.average()/1e6,
            quantile(.95),quantile(.99),missed,lost)
        times.clear()
        last=now
        missed=0
        lost=0
        return result
    }
}

@Composable
fun Performance(scene:Int) {
    var test by rememberSaveable { mutableIntStateOf(0) }
    var original by rememberSaveable { mutableStateOf(false) }
    var auto by rememberSaveable { mutableStateOf(false) }
    val activity=requireNotNull(androidx.activity.compose.LocalActivity.current)
    val meter=LocalGlassMeter.current
    var readout by remember { mutableStateOf("正在采集窗口帧…") }
    val frames=remember(test,original,auto) { Frames(SystemClock.elapsedRealtime()) }
    DisposableEffect(frames) {
        val thread=HandlerThread("MoGlass frames").apply { start() }
        val listener=Window.OnFrameMetricsAvailableListener { _,m,dropped ->
            frames.add(m.getMetric(FrameMetrics.TOTAL_DURATION),m.getMetric(FrameMetrics.DEADLINE),dropped)
        }
        activity.window.addOnFrameMetricsAvailableListener(listener,Handler(thread.looper))
        onDispose {
            activity.window.removeOnFrameMetricsAvailableListener(listener)
            thread.quitSafely()
        }
    }
    LaunchedEffect(frames) {
        readout="正在采集窗口帧…"
        while(isActive) {
            delay(1500)
            val s=frames.sample(SystemClock.elapsedRealtime())
            val mem=withContext(Dispatchers.Default) { Debug.getPss()/1024 }
            readout=String.format(java.util.Locale.CHINA,"窗口 %.1f FPS     屏幕 %.1f Hz\n平均 %.2f ms     P95 %.2f     P99 %.2f\n超时 %d 帧     缺样 %d     PSS %d MB",s.fps,activity.display?.refreshRate?:0f,s.mean,s.p95,s.p99,s.jank,s.lost,mem)
        }
    }
    Feed {
        Row(verticalAlignment=Alignment.CenterVertically) {
            Title("性能")
            Spacer(Modifier.weight(1f))
            GlassButton(if(auto) "停止回放" else "自动回放") { auto=!auto }
        }
        Segment(listOf("MoGlass","Glasmio 0.1.8"),if(original) 1 else 0) { original=it==1 }
        LazyRow(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            itemsIndexed(listOf("1 个","5 个","10 个","20 个","快速滚动","多层","持续拖动")) { i,label ->
                FilterChip(test==i,{test=i},{Text(label)})
            }
        }
        val count=listOf(1,5,10,20,1,3,1)[test]
        Stage(scene,GlassStyle.Liquid,when(test){4->7;5->5;6->2;else->0},Modifier.fillMaxWidth().height(275.dp),original,if(test==5) 1 else count,auto)
        Text(if(original) "Glasmio 0.1.8" else "AGSL  /  RenderEffect",fontWeight=FontWeight.Bold)
        Text("场景 $count   ·   页面 ${meter.count}   ·   每 1.5 秒采样")
        Text(readout,lineHeight=27.sp,fontSize=15.sp)
    }
}
