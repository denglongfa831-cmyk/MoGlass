@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.moqiu.moglass.demo

import androidx.compose.animation.core.*
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.pager.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.activity.compose.BackHandler

val groups=linkedMapOf(
    "基础组件" to listOf("玻璃按钮","图标按钮","胶囊按钮","浮动按钮","玻璃卡片","分组列表","徽标"),
    "交互控件" to listOf("液态开关","连续滑杆","音量滑杆","亮度滑杆","分段选择器","步进器","进度条","加载动画"),
    "导航组件" to listOf("底部导航栏","浮动工具栏","顶部导航栏","滑动标签栏","页面指示器","滚动标题","悬浮搜索栏"),
    "弹窗组件" to listOf("玻璃菜单","长按上下文菜单","多级菜单","对话框","底部抽屉","操作面板","Popover","Toast 提示"),
    "输入组件" to listOf("搜索框","文本输入框","文本选择放大镜","滚轮选择器","日期选择器","时间选择器","颜色选择器"),
    "手势与列表" to listOf("下拉刷新","弹性过度滚动","左滑操作","长按拖动排序","滚动玻璃","消息气泡")
)
val all=groups.values.flatten()

@Composable
fun Catalog(open:(String)->Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    val list=rememberLazyListState()
    CompositionLocalProvider(LocalFastScroll provides list.isScrollInProgress) {
        LazyColumn(state=list,contentPadding=PaddingValues(top=16.dp,bottom=118.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
            item { Title("组件   ${all.size}") }
            item { GlassField(query,"搜索组件") {query=it} }
            groups.forEach { (group,items) ->
                val filtered=items.filter { it.contains(query,true) }
                if(filtered.isNotEmpty()) item {
                    Text(group,Modifier.padding(bottom=8.dp),fontWeight=FontWeight.Bold)
                    GlassGroup(filtered) { open(filtered[it]) }
                }
            }
            if(all.none {it.contains(query,true)}) item { Text("没有匹配的组件") }
        }
    }
}

@Composable
fun Header(name:String,back:()->Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical=12.dp),verticalAlignment=Alignment.CenterVertically) {
        GlassButton("‹ 返回",onClick=back)
        Spacer(Modifier.width(16.dp))
        Text(name,fontWeight=FontWeight.Bold,fontSize=22.sp)
    }
}
@Composable fun Credits(back:()->Unit) {
    val links=mapOf("Glasmio 0.1.8  ·  NEORUAA" to "NEORUAA/Glasmio/tree/v0.1.8",
        "AndroidLiquidGlass 2.0.2  ·  Kyant" to "Kyant0/AndroidLiquidGlass",
        "Cloudy 1.0.0  ·  skydoves" to "skydoves/Cloudy",
        "许可证与修改说明" to "denglongfa831-cmyk/MoGlass/blob/main/NOTICE")
    val handler=LocalUriHandler.current
    Feed {
        Header("开源致谢",back)
        Text("MoGlass 0.1.0  /  MoQiu\nApache License 2.0")
        GlassGroup(links.keys.toList()) { handler.openUri("https://github.com/"+links.values.elementAt(it)) }
        Text("复用 Glasmio 的滑杆算法及原版对比组件。采样和模糊参考 Kyant 与 Cloudy。")
    }
}

@Composable
fun Example(name:String,back:()->Unit) {
    var value by rememberSaveable { mutableFloatStateOf(.53f) }
    var index by rememberSaveable { mutableIntStateOf(0) }
    var text by rememberSaveable { mutableStateOf(if(name=="文本选择放大镜") "长按文字并拖动选区，观察放大效果。" else "") }
    var checked by rememberSaveable { mutableStateOf(false) }
    val scope=rememberCoroutineScope()
    val items=listOf("山海","织光","夜幕","字格")
    val id=all.indexOf(name)
    Column(Modifier.fillMaxSize()) {
        Header(name,back)
        if(id in 37..41 || id==19) { Gestures(name);return@Column }
        if(id in 22..29 || id==42) { PopupExample(name);return@Column }
        if(id in 15..16 || id in 18..20) { NavigationExample(name);return@Column }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical=20.dp),
            horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(20.dp)) {
            when(name) {
                "玻璃按钮" -> Glass(Modifier.size(184.dp,64.dp),onClick={index++}) { Text("轻触   $index") }
                "图标按钮","浮动按钮" -> {
                    Box(Modifier.fillMaxWidth().height(300.dp)) {
                        Art(index%4,Modifier.fillMaxSize().clip(RoundedCornerShape(30.dp)))
                        Glass(Modifier.align(if(id==3) Alignment.BottomEnd else Alignment.Center).padding(16.dp).size(64.dp),
                            GlassStyle.Liquid,onClick={index++}) { Glyph(index%4) }
                    }
                }
                "胶囊按钮" -> GlassButton(if(checked) "已关注" else "关注 MoQiu") {checked=!checked}
                "玻璃卡片" -> Glass(Modifier.fillMaxWidth().animateContentSize().height(if(checked) 280.dp else 128.dp),onClick={checked=!checked}) {
                    Column { Title("山海");if(checked) Art(0,Modifier.size(232.dp,160.dp).clip(RoundedCornerShape(18.dp))) }
                }
                "分组列表" -> GlassGroup(items,index) {index=it}
                "徽标" -> {
                    BadgedBox(badge={ Badge { Text("$index") } }) { GlassButton("新消息") {index++} }
                    TextButton({index=0}) {Text("全部已读")}
                }
                "液态开关" -> GlassSwitch(checked) {checked=it}
                "连续滑杆","音量滑杆","亮度滑杆","进度条" -> {
                    if(id==10) Art(0,Modifier.fillMaxWidth().height(160.dp).alpha(.1f+.9f*value))
                    if(id==9) Row(horizontalArrangement=Arrangement.spacedBy(3.dp)) {
                        repeat(24) { Box(Modifier.width(6.dp).height((16+it*2).dp).background(if(it<24*value) MaterialTheme.colorScheme.primary else Color.Gray.copy(.25f))) }
                    }
                    if(id==13) LinearProgressIndicator(progress={value},modifier=Modifier.fillMaxWidth())
                    Title("${(value*100).roundToInt()}%")
                    GlassSlider(value) {value=it}
                    if(id==13) GlassButton(if(checked) "暂停" else "播放") {checked=!checked}
                    LaunchedEffect(checked) { while(checked) { delay(50);value=(value+.01f)%1f } }
                }
                "分段选择器" -> { Segment(items,index) {index=it};Art(index,Modifier.size(248.dp).clip(RoundedCornerShape(36.dp))) }
                "步进器" -> GlassStepper(index) {index=it}
                "加载动画" -> Glass(Modifier.size(140.dp),onClick={checked=!checked}) { if(checked) Text("继续") else CircularProgressIndicator() }
                "顶部导航栏" -> { GlassBar(listOf("上一张",items[index],"下一张"),1) {index=(index+it+3)%4};Art(index,Modifier.size(240.dp)) }
                "搜索框","悬浮搜索栏" -> {
                    GlassField(text,"查找组件") {text=it}
                    val results=all.filter {it.contains(text,true)}.take(8)
                    if(results.isEmpty()) Text("无结果") else GlassGroup(results) {text=results[it]}
                }
                "文本输入框","文本选择放大镜" -> { GlassField(text,"输入文字") {text=it};Text("${text.length} 字符") }
                "滚轮选择器" -> { GlassWheel((1..60).map { "$it 分钟" },Modifier.fillMaxWidth()) {index=it};Title("${index+1} 分钟") }
                "日期选择器" -> {
                    val state=rememberDatePickerState()
                    Glass { DatePicker(state,colors=DatePickerDefaults.colors(containerColor=Color.Transparent)) }
                }
                "时间选择器" -> {
                    val state=rememberTimePickerState(is24Hour=true)
                    TimePicker(state)
                    Title("%02d:%02d".format(state.hour,state.minute))
                }
                "颜色选择器" -> {
                    var sat by rememberSaveable {mutableFloatStateOf(.8f)}
                    var light by rememberSaveable {mutableFloatStateOf(.85f)}
                    val color=Color.hsv(360*value,sat,light)
                    Box(Modifier.size(145.dp).background(color,RoundedCornerShape(44.dp)))
                    Title("#%06X".format(color.toArgb() and 0xffffff))
                    GlassSlider(value) {value=it}
                    GlassSlider(sat) {sat=it}
                    GlassSlider(light) {light=it}
                }
            }
        }
    }
}

@Composable fun NavigationExample(name:String) {
    val state=rememberPagerState { 4 }
    val scope=rememberCoroutineScope()
    GlassScene(Modifier.fillMaxSize().padding(bottom=12.dp).clip(RoundedCornerShape(30.dp)),background={
        HorizontalPager(state,Modifier.fillMaxSize()) { Art(it,Modifier.fillMaxSize()) }
    }) {
        val bar=Modifier.align(if(name=="滑动标签栏") Alignment.TopCenter else Alignment.BottomCenter).padding(14.dp)
        if(name=="页面指示器") Glass(bar) {
            Row(Modifier.padding(12.dp)) {
                repeat(4) { i ->
                    Box(Modifier.padding(6.dp).size(if(i==state.currentPage) 14.dp else 9.dp)
                        .background(LocalContentColor.current,RoundedCornerShape(50)).clickable {scope.launch {state.animateScrollToPage(i)}})
                }
            }
        } else GlassBar(if(name=="浮动工具栏") listOf("首张","上一张","下一张","末张") else scenes,state.currentPage,bar,
            { if(name=="底部导航栏") Glyph(it) }) {
            val next=if(name=="浮动工具栏") listOf(0,(state.currentPage+3)%4,(state.currentPage+1)%4,3)[it] else it
            scope.launch {state.animateScrollToPage(next)}
        }
    }
}

@Composable
fun PopupExample(name:String) {
    var visible by rememberSaveable { mutableStateOf(false) }
    var more by rememberSaveable { mutableStateOf(false) }
    var status by rememberSaveable { mutableStateOf("山海") }
    val bubble=name=="消息气泡"
    val long=bubble || name=="长按上下文菜单"
    val bottom=name=="底部抽屉" || name=="操作面板"
    var offset by remember { mutableFloatStateOf(0f) }
    var serial by remember { mutableIntStateOf(0) }
    fun close() {visible=false;more=false;offset=0f}
    BackHandler(visible) { if(more) more=false else close() }
    LaunchedEffect(serial) { if(name=="Toast 提示" && visible) {delay(1700);close()} }
    GlassScene(Modifier.fillMaxSize().padding(bottom=14.dp).clip(RoundedCornerShape(28.dp)),background={
        Art(if(status in scenes) scenes.indexOf(status) else 0,Modifier.fillMaxSize())
    }) {
        if(bubble) Glass(Modifier.align(Alignment.TopStart).padding(14.dp)) {Text("今天去哪里？",Modifier.padding(18.dp))}
        val hit=Modifier.align(if(bubble) Alignment.CenterEnd else Alignment.Center).padding(16.dp)
            .combinedClickable(onLongClick={visible=true},onClick={if(!long) {visible=true;serial++}})
        Glass(hit) {Text(if(long) "长按我  ·  $status" else "打开  ·  $status",Modifier.padding(22.dp))}
        if(visible) {
            if(name=="Toast 提示") Glass(Modifier.align(Alignment.BottomCenter).padding(24.dp)) {Text("已收藏   ·   $serial",Modifier.padding(18.dp))}
            else {
                Box(Modifier.fillMaxSize().clickable {close()})
                val anchor=when {
                    bottom -> Alignment.BottomCenter
                    name=="Popover" -> Alignment.TopEnd
                    name=="对话框" -> Alignment.Center
                    else -> Alignment.TopCenter
                }
                val actions=when {
                    more -> scenes
                    name=="多级菜单" -> listOf("切换背景   ›","收藏","取消")
                    name=="对话框" -> listOf("确认收藏","取消")
                    bubble -> listOf("回复","喜欢","撤回","取消")
                    name=="操作面板" -> listOf("收藏","置顶","移除","取消")
                    else -> scenes
                }
                val panel=Modifier.align(anchor).padding(if(bottom) 10.dp else 24.dp)
                    .fillMaxWidth(if(bottom) 1f else .8f).offset {IntOffset(0,offset.roundToInt())}
                    .pointerInput(bottom) {
                        if(bottom) detectVerticalDragGestures(onDragEnd={if(offset>64.dp.toPx()) close() else offset=0f},
                            onDragCancel={offset=0f}) { c,y -> c.consume();offset=max(0f,offset+y) }
                    }
                Glass(panel,GlassStyle.Frosted.copy(tint=.85f)) {
                    Column(Modifier.padding(12.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                        if(bottom) Box(Modifier.size(42.dp,4.dp).background(Color.Gray,RoundedCornerShape(2.dp)))
                        if(name=="对话框") Text("收藏这张风景？",Modifier.padding(14.dp),fontWeight=FontWeight.Bold)
                        actions.forEach { action ->
                            Box(Modifier.fillMaxWidth().clickable {
                                if(action.endsWith("›")) more=true else {
                                    if(action!="取消") status=action
                                    close()
                                }
                            }.padding(14.dp),contentAlignment=Alignment.Center) {Text(action)}
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Gestures(name:String) {
    val list=rememberLazyListState()
    val data=remember { (1..40).toMutableStateListCompat() }
    var refreshing by remember { mutableStateOf(false) }
    val scope=rememberCoroutineScope()
    val order=name=="长按拖动排序"
    val swipe=name=="左滑操作"
    val header=name=="滚动标题" || name=="滚动玻璃"
    var moving by remember { mutableIntStateOf(-1) }
    var shift by remember { mutableFloatStateOf(0f) }
    val firstNumber by remember { derivedStateOf { list.firstVisibleItemIndex+1 } }
    val small by remember { derivedStateOf { list.firstVisibleItemIndex>0 || list.firstVisibleItemScrollOffset>80 } }
    val density=LocalDensity.current
    val step=with(density) { 82.dp.toPx() }
    val drag=Modifier.pointerInput(order) {
        if(order) detectDragGesturesAfterLongPress(
            onDragStart={ p ->
                moving=list.layoutInfo.visibleItemsInfo.firstOrNull { p.y>=it.offset && p.y<it.offset+it.size }?.key as? Int ?: -1
            },onDragEnd={moving=-1;shift=0f},onDragCancel={moving=-1;shift=0f}) { c,d ->
            c.consume()
            val from=data.indexOf(moving)
            if(from>=0) {
                shift+=d.y
                val to=from+shift.sign.toInt()
                if(abs(shift)>step*.5f && to in data.indices) {
                    data.add(to,data.removeAt(from))
                    shift-=shift.sign*step
                }
            }
        }
    }
    CompositionLocalProvider(LocalFastScroll provides list.isScrollInProgress) {
        GlassScene(Modifier.fillMaxSize(),background={
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                Art(1,Modifier.fillMaxSize().alpha(.2f))
                RefreshContainer(name=="下拉刷新",refreshing,{
                    refreshing=true
                    scope.launch {delay(620);data.add(0,(data.maxOrNull()?:0)+1);refreshing=false}
                }) {
                    LazyColumn(Modifier.fillMaxSize().then(drag),state=list,verticalArrangement=Arrangement.spacedBy(10.dp),
                        contentPadding=PaddingValues(top=if(header) 100.dp else 0.dp,bottom=80.dp)) {
                        items(data,key={it}) { n ->
                            var slide by remember { mutableFloatStateOf(0f) }
                            val x by animateFloatAsState(slide,spring(.8f,800f),label="swipe")
                            Box(Modifier.fillMaxWidth().height(72.dp).zIndex(if(moving==n) 1f else 0f)
                                .offset { IntOffset(0,if(moving==n) shift.roundToInt() else 0) }) {
                                if(swipe && x<0f) TextButton({data.remove(n)},Modifier.align(Alignment.CenterEnd)) {Text("删除",color=Color.Red)}
                                Glass(Modifier.fillMaxSize().offset {IntOffset(x.roundToInt(),0)}
                                    .pointerInput(n) {
                                        if(swipe) {
                                            val end= -84.dp.toPx()
                                            detectHorizontalDragGestures(onDragEnd={slide=if(slide<end/2) end else 0f},
                                                onDragCancel={slide=0f}) { c,d -> c.consume();slide=(slide+d).coerceIn(end,0f) }
                                        }
                                    },GlassStyle.Frosted.copy(tint=.77f)) {
                                    Row(Modifier.fillMaxWidth().padding(horizontal=16.dp),verticalAlignment=Alignment.CenterVertically) {
                                        Art(n%4,Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)))
                                        Text("    ${scenes[n%4]}     /     $n",Modifier.weight(1f))
                                        if(order) Text("≡")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }) {
            if(header) Glass(Modifier.fillMaxWidth().padding(6.dp).animateContentSize().height(if(small) 52.dp else 86.dp)) {
                Text("风景收藏    $firstNumber",fontSize=if(small) 17.sp else 26.sp)
            }
        }
    }
}
private fun IntRange.toMutableStateListCompat()=toList().toMutableStateList()

@Composable
private fun RefreshContainer(enabled:Boolean,refreshing:Boolean,refresh:()->Unit,content:@Composable BoxScope.()->Unit) {
    if(enabled) PullToRefreshBox(refreshing,refresh,Modifier.fillMaxSize(),content=content)
    else Box(Modifier.fillMaxSize(),content=content)
}
