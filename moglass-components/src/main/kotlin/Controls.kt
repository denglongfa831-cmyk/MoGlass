package com.moqiu.moglass.components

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

@Composable
fun GlassSwitch(checked:Boolean, change:(Boolean)->Unit) {
    val fraction by animateFloatAsState(if(checked) 1f else 0f,spring(.62f,460f),label="switch")
    val current by rememberUpdatedState(change)
    Box(Modifier.size(86.dp,50.dp).clip(RoundedCornerShape(25.dp))
        .background(if(checked) MaterialTheme.colorScheme.primary else Color.Gray.copy(.4f))
        .pointerInput(Unit) {
            detectHorizontalDragGestures { c,_ -> c.consume(); current(c.position.x>size.width/2) }
        }.clickable(role=androidx.compose.ui.semantics.Role.Switch) { change(!checked) }.padding(4.dp)) {
        Glass(Modifier.offset { IntOffset((36.dp.toPx()*fraction).roundToInt(),0) }.size(42.dp),GlassStyle.Liquid.copy(tint=.65f))
    }
}

@Composable
fun GlassStepper(value:Int, change:(Int)->Unit) {
    Glass {
        Row(verticalAlignment=Alignment.CenterVertically) {
            TextButton({change(value-1)}) { Text("−",fontSize=24.sp) }
            Text("$value",fontSize=20.sp)
            TextButton({change(value+1)}) { Text("+",fontSize=24.sp) }
        }
    }
}

@Composable
fun GlassField(value:String, hint:String, modifier:Modifier=Modifier, change:(String)->Unit) {
    Glass(modifier.fillMaxWidth(),GlassStyle.Frosted.copy(tint=.78f)) {
        TextField(value,change,Modifier.fillMaxWidth().padding(horizontal=8.dp),singleLine=true,
            placeholder={Text(hint)},colors=TextFieldDefaults.colors(
                focusedContainerColor=Color.Transparent,unfocusedContainerColor=Color.Transparent,
                focusedIndicatorColor=Color.Transparent,unfocusedIndicatorColor=Color.Transparent))
    }
}

@Composable
fun GlassGroup(labels:List<String>, selected:Int=-1, action:(Int)->Unit) {
    Glass(Modifier.fillMaxWidth()) {
        Column {
            labels.forEachIndexed { i,s ->
                if(i>0) HorizontalDivider(Modifier.padding(horizontal=18.dp),color=LocalContentColor.current.copy(.13f))
                Row(Modifier.fillMaxWidth().clickable { action(i) }.padding(18.dp)) {
                    Text(s,Modifier.weight(1f))
                    Text(if(selected==i) "已选" else "›",fontWeight=FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun GlassWheel(options:List<String>, modifier:Modifier=Modifier, select:(Int)->Unit) {
    val state=rememberLazyListState()
    val callback by rememberUpdatedState(select)
    LaunchedEffect(state) {
        snapshotFlow { state.firstVisibleItemIndex }.collect { callback(it) }
    }
    Glass(modifier.height(168.dp)) {
        LazyColumn(Modifier.fillMaxSize(),state=state,contentPadding=PaddingValues(vertical=56.dp),
            flingBehavior=androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior(state)) {
            items(options) { option ->
                Box(Modifier.fillMaxWidth().height(56.dp),contentAlignment=Alignment.Center) {
                    Text(option,fontSize=20.sp)
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(56.dp).background(MaterialTheme.colorScheme.primary.copy(.12f),RoundedCornerShape(20.dp)))
    }
}

@Composable
fun GlassBar(labels:List<String>, current:Int, modifier:Modifier=Modifier,
             icon:@Composable (Int)->Unit = {}, select:(Int)->Unit) {
    Glass(modifier.fillMaxWidth(),GlassStyle.Frosted.copy(corner=42f,tint=.79f)) {
        Row(Modifier.padding(6.dp)) {
            labels.forEachIndexed { i,title ->
                Column(Modifier.weight(1f).clip(RoundedCornerShape(32.dp))
                    .background(if(current==i) MaterialTheme.colorScheme.primary.copy(alpha=.16f) else Color.Transparent)
                    .clickable { select(i) }.padding(vertical=7.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                    icon(i)
                    Text(title,fontSize=12.sp,lineHeight=17.sp)
                }
            }
        }
    }
}
