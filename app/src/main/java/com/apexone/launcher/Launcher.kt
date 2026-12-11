package com.apexone.launcher
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.pager.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlinx.coroutines.*
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
@Composable fun Launcher(a:MainActivity){
 val p=a.prefs
 var screen by remember{mutableStateOf("home")}
 var query by remember{mutableStateOf("")}
 var name by remember{mutableStateOf(p.getString("name","")?:"")}
 var place by remember{mutableStateOf(p.getString("place","Hebburn")?:"Hebburn")}
 var cols by remember{mutableIntStateOf(p.getInt("cols",4))}
 var size by remember{mutableIntStateOf(p.getInt("size",49))}
 var dark by remember{mutableStateOf(p.getBoolean("dark",false))}
 var fav by remember{mutableStateOf(p.getStringSet("fav",emptySet())!!.toSet())}
 var hidden by remember{mutableStateOf(p.getStringSet("hidden",emptySet())!!.toSet())}
 var selected by remember{mutableStateOf<Entry?>(null)}
 var time by remember{mutableStateOf(ZonedDateTime.now())}
 val pager=rememberPagerState{4};val scope=rememberCoroutineScope()
 LaunchedEffect(Unit){while(true){time=ZonedDateTime.now();delay(1000)}}
 BackHandler(screen!="home"||pager.currentPage!=0){if(screen!="home")screen="home" else scope.launch{pager.animateScrollToPage(0)}}
 val visible=a.apps.filter{it.pkg !in hidden}
 val ranked=visible.sortedByDescending{p.getInt("use:"+it.pkg,0)+(if(it.pkg in fav)100000 else 0)}
 val dock=(listOf("phone","messages","chrome","camera","whatsapp").mapNotNull{k->visible.firstOrNull{it.label.lowercase()==k||it.pkg.endsWith("."+k)}}+ranked).distinctBy{it.pkg}.take(5)
 val bg=if(dark)Color(0xff172334).copy(alpha=.72f) else Color(0xffdce5eb).copy(alpha=.42f)
 Column(Modifier.fillMaxSize().background(bg).safeDrawingPadding().padding(horizontal=14.dp)){
 if(screen=="home"){
 Row(Modifier.fillMaxWidth().padding(vertical=10.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(if(pager.currentPage==0)(if(time.hour<12)"Good morning" else if(time.hour<18)"Good afternoon" else "Good evening")+(if(name.isBlank())"" else ", "+name) else listOf("Today","Workshop","Home loadout","Status")[pager.currentPage],fontSize=25.sp,fontWeight=FontWeight.Bold,color=if(dark)Color.White else Color(0xff17202b));Text(time.format(DateTimeFormatter.ofPattern("EEEE d MMMM")),color=if(dark)Color.White else Color.DarkGray)};TextButton(onClick={screen="settings"}){Text("Settings")}}
 HorizontalPager(pager,Modifier.weight(1f)){page->Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom=8.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){when(page){
 0->{ClockPanel(a,time);WeatherPanel(place,time);Panel("Frequently used"){AppRows(a,ranked.take(8),cols,size){selected=it}}}
 1->Workshop(a,time.toInstant().toEpochMilli())
 2->{Panel("Home loadout"){AppRows(a,ranked.take(16),cols,size){selected=it}};Panel("Pinned favourites"){AppRows(a,visible.filter{it.pkg in fav},cols,size){selected=it};Text("Hold an app to pin or hide it.")}}
 3->StatusPanel(a)
 }}}
 Row(Modifier.fillMaxWidth().padding(vertical=5.dp),horizontalArrangement=Arrangement.Center,verticalAlignment=Alignment.CenterVertically){repeat(4){i->Box(Modifier.padding(4.dp).size(if(pager.currentPage==i)9.dp else 6.dp).clip(RoundedCornerShape(50)).background(if(pager.currentPage==i)Color(0xff3459bd) else Color.Gray).clickable{scope.launch{pager.animateScrollToPage(i)}})};Spacer(Modifier.width(12.dp));FilledTonalButton(onClick={screen="drawer";query=""}){Text("Search apps")}}
 Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Color.White.copy(alpha=.74f)).padding(8.dp),horizontalArrangement=Arrangement.SpaceEvenly){dock.forEach{e->Box(Modifier.weight(1f)){Tile(e,size.coerceAtMost(52),{a.launch(e)},{selected=e})}}}
 }else if(screen=="drawer"){
 Row(verticalAlignment=Alignment.CenterVertically){TextButton(onClick={screen="home"}){Text("Home")};Text("All apps · "+visible.size,fontWeight=FontWeight.Bold,fontSize=20.sp)}
 OutlinedTextField(query,{query=it},Modifier.fillMaxWidth().padding(bottom=8.dp),singleLine=true,placeholder={Text("Search installed apps")})
 LazyVerticalGrid(GridCells.Fixed(cols),Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(12.dp)){items(visible.filter{it.label.contains(query,true)||it.pkg.contains(query,true)},key={it.pkg+it.cls}){e->Tile(e,size,{a.launch(e)},{selected=e})}}
 }else{
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){
 TextButton(onClick={screen="home"}){Text("Done")};Text("Settings",fontSize=30.sp,fontWeight=FontWeight.Bold)
 Panel("Personalisation"){OutlinedTextField(name,{name=it;p.edit().putString("name",it).apply()},label={Text("Your name")});OutlinedTextField(place,{place=it;p.edit().putString("place",it).apply()},label={Text("Weather city")});Row(verticalAlignment=Alignment.CenterVertically){Text("Dark backdrop",Modifier.weight(1f));Switch(dark,{dark=it;p.edit().putBoolean("dark",it).apply()})};Text("Grid columns: $cols");Slider(cols.toFloat(),{cols=it.toInt();p.edit().putInt("cols",cols).apply()},valueRange=3f..6f,steps=2);Text("Icon size: $size");Slider(size.toFloat(),{size=it.toInt();p.edit().putInt("size",size).apply()},valueRange=36f..64f);Button(onClick={a.safe(Intent(Intent.ACTION_SET_WALLPAPER))}){Text("Change wallpaper")}}
 Panel("Hidden apps"){a.apps.filter{it.pkg in hidden}.forEach{e->TextButton(onClick={hidden=hidden-e.pkg;p.edit().putStringSet("hidden",hidden).apply()}){Text("Show "+e.label)}}}
 Panel("System"){Button(onClick={a.safe(Intent(Settings.ACTION_HOME_SETTINGS))}){Text("Set default launcher")};TextButton(onClick={a.reload()}){Text("Refresh apps")};Text("APEX ONE · Native Kotlin / Compose")}
 }}
 }
 selected?.let{e->AlertDialog(onDismissRequest={selected=null},title={Text(e.label)},text={Column{TextButton(onClick={fav=if(e.pkg in fav)fav-e.pkg else fav+e.pkg;p.edit().putStringSet("fav",fav).apply();selected=null}){Text(if(e.pkg in fav)"Unpin favourite" else "Pin favourite")};TextButton(onClick={hidden=hidden+e.pkg;p.edit().putStringSet("hidden",hidden).apply();selected=null}){Text("Hide app")};TextButton(onClick={a.safe(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,android.net.Uri.parse("package:"+e.pkg)));selected=null}){Text("App info")}}},confirmButton={TextButton(onClick={selected=null}){Text("Close")}})}
}
