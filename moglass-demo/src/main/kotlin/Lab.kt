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
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.*
import org.json.JSONArray

private val labels=listOf("模糊半径","着色透明度","折射强度","色散强度","透镜倍率","高光强度","玻璃厚度","阴影强度","圆角","弹簧刚度","动画阻尼","形变幅度","融合距离")
private val lows=listOf(0f,0f,0f,0f,1f,0f,1f,0f,0f,50f,.2f,0f,0f)
private val highs=listOf(32f,1f,26f,5f,2f,1.4f,40f,1f,100f,1200f,1.4f,.35f,110f)
private fun GlassStyle.values() = listOf(blur,tint,bend,dispersion,zoom,shine,thickness,shadow,corner,stiffness,damping,stretch,join)
private fun List<Float>.style(progressive:Boolean) = GlassStyle(get(0),get(1),get(2),get(3),get(4),get(5),get(6),get(7),get(8),get(9),get(10),get(11),get(12),progressive)
private fun GlassStyle.json()=JSONArray(values()).put(progressive).toString()
private fun decode(raw:String):GlassStyle {
    val a=JSONArray(raw)
    require(a.length()==14)
    return labels.indices.map { a.getDouble(it).toFloat().also { v->require(v in lows[it]..highs[it]) } }.style(a.getBoolean(13))
}

@Composable
fun Lab(scene:Int, setScene:(Int)->Unit) {
    var mode by rememberSaveable { mutableIntStateOf(0) }
    var expanded by rememberSaveable { mutableStateOf(false) }
    var original by rememberSaveable { mutableStateOf(false) }
    val context=LocalContext.current
    val prefs=remember { context.getSharedPreferences("optics",0) }
    var raw by rememberSaveable { mutableStateOf(prefs.getString("last",null) ?: GlassStyle.Liquid.json()) }
    val style=remember(raw) { decode(raw) }
    fun change(s:GlassStyle) { raw=s.json() }
    fun message(s:String)=android.widget.Toast.makeText(context,s,android.widget.Toast.LENGTH_SHORT).show()
    val scope=rememberCoroutineScope()
    val writer=rememberLauncherForActivityResult(CreateDocument("application/json")) { uri ->
        if(uri!=null) scope.launch {
            val data=raw
            val ok=withContext(Dispatchers.IO) { runCatching { requireNotNull(context.contentResolver.openOutputStream(uri)).use { it.write(data.toByteArray()) } }.isSuccess }
            message(if(ok) "已导出" else "写入失败")
        }
    }
    val reader=rememberLauncherForActivityResult(OpenDocument()) { uri ->
        if(uri!=null) scope.launch {
            val imported=withContext(Dispatchers.IO) { runCatching {
                requireNotNull(context.contentResolver.openInputStream(uri)).bufferedReader().use {
                    val buf=CharArray(4097)
                    var used=0
                    while(used<buf.size) {
                        val n=it.read(buf,used,buf.size-used)
                        if(n<0) break
                        used+=n
                    }
                    require(used<buf.size)
                    decode(String(buf,0,used))
                }
            }.getOrNull() }
            if(imported!=null) change(imported) else message("预设无效")
        }
    }
    Column(Modifier.fillMaxSize().padding(top=12.dp,bottom=94.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically) {
            Title("实验室")
            Spacer(Modifier.weight(1f))
            GlassButton(if(expanded) "收起参数" else "调节参数") { expanded=!expanded }
        }
        LazyRow(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
            itemsIndexed(listOf("折射","融合","弹性","模糊","动态","多层","原版对比")) { i,s ->
                FilterChip(i==mode,{ mode=i;original=false
                    if(i==3) change(GlassStyle.Frosted.copy(progressive=true))
                    if(i==1) change(GlassStyle.Liquid)
                }, { Text(s) })
            }
        }
        Stage(scene,style,mode,Modifier.fillMaxWidth().weight(if(expanded) .85f else 2f),original)
        LazyColumn(Modifier.weight(if(expanded) 1.15f else 1f),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            item { Segment(scenes,scene) { setScene(it) } }
            if(mode==6) item { Segment(listOf("MoGlass","Glasmio 0.1.8"),if(original) 1 else 0) { original=it==1 } }
            if(!original) {
                item {
                    Segment(names,materials.indexOf(style)) { change(materials[it]) }
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Text("渐进模糊",Modifier.weight(1f))
                        Switch(style.progressive,{ change(style.copy(progressive=it)) })
                    }
                }
                if(expanded || mode==3) items(if(expanded) 13 else 1) { i ->
                    val values=style.values()
                    Text(labels[i]+"    "+String.format(java.util.Locale.CHINA,"%.2f",values[i]),fontSize=14.sp)
                    GlassSlider((values[i]-lows[i])/(highs[i]-lows[i])) { v ->
                        change(values.toMutableList().apply { set(i,lows[i]+v*(highs[i]-lows[i])) }.style(style.progressive))
                    }
                }
                item {
                    Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                        GlassButton("恢复默认") { change(GlassStyle.Liquid) }
                        GlassButton("保存") { prefs.edit().putString("last",raw).apply();message("预设已保存") }
                        GlassButton("载入") { change(decode(prefs.getString("last",null) ?: GlassStyle.Liquid.json())) }
                        GlassButton("导入") { reader.launch(arrayOf("application/json","text/plain")) }
                        GlassButton("导出") { writer.launch("MoGlass.json") }
                    }
                }
            }
        }
    }
}
