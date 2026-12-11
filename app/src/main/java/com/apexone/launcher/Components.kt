package com.apexone.launcher
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
@Composable fun Panel(title:String,content:@Composable ColumnScope.()->Unit){Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(Color.White.copy(alpha=.93f)).padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){Text(title,fontSize=14.sp,fontWeight=FontWeight.SemiBold,color=Color(0xff5b626c));content()}}
@Composable fun Stat(label:String,value:String,modifier:Modifier=Modifier){Column(modifier.clip(RoundedCornerShape(15.dp)).background(Color(0xffe9eaed)).padding(9.dp)){Text(label,fontSize=11.sp,color=Color.DarkGray);Text(value,fontSize=15.sp,fontWeight=FontWeight.SemiBold,maxLines=1)}}
@OptIn(ExperimentalFoundationApi::class)
@Composable fun Tile(e:Entry,size:Int,onClick:()->Unit,onLong:()->Unit){Column(Modifier.fillMaxWidth().combinedClickable(onClick=onClick,onLongClick=onLong).padding(3.dp),horizontalAlignment=Alignment.CenterHorizontally){Image(e.icon,e.label,Modifier.size(size.dp));Text(e.label,fontSize=11.sp,maxLines=1,overflow=TextOverflow.Ellipsis,color=Color(0xff17202b))}}
@Composable fun AppRows(a:MainActivity,entries:List<Entry>,cols:Int,size:Int,long:(Entry)->Unit){entries.chunked(cols).forEach{row->Row(Modifier.fillMaxWidth()){row.forEach{e->Box(Modifier.weight(1f)){Tile(e,size,{a.launch(e)},{long(e)})}};repeat(cols-row.size){Spacer(Modifier.weight(1f))}}}}
