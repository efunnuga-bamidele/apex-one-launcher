package com.apexone.launcher
import android.content.*
import android.os.Bundle
import android.graphics.Bitmap
import android.graphics.Canvas
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.ui.graphics.*
data class Entry(val label:String,val pkg:String,val cls:String,val icon:ImageBitmap)
class MainActivity:ComponentActivity(){
 val prefs by lazy{getSharedPreferences("apex",0)}
 var apps by mutableStateOf<List<Entry>>(emptyList())
 private var loaded=false
 override fun onCreate(b:Bundle?){super.onCreate(b);enableEdgeToEdge();setContent{MaterialTheme(colorScheme=lightColorScheme(primary=Color(0xff3459bd))){Launcher(this)}}}
 override fun onResume(){super.onResume();if(!loaded){loaded=true;reload()}}
 fun reload(){Thread{val result=packageManager.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0).filter{it.activityInfo.packageName!=packageName}.mapNotNull{r->runCatching{val d=r.loadIcon(packageManager);val b=Bitmap.createBitmap(96,96,Bitmap.Config.ARGB_8888);d.setBounds(0,0,96,96);d.draw(Canvas(b));Entry(r.loadLabel(packageManager).toString(),r.activityInfo.packageName,r.activityInfo.name,b.asImageBitmap())}.getOrNull()}.sortedBy{it.label.lowercase()};runOnUiThread{apps=result}}.start()}
 fun safe(i:Intent){runCatching{startActivity(i)}.onFailure{Toast.makeText(this,"No compatible app",0).show()}}
 fun launch(e:Entry){prefs.edit().putInt("use:"+e.pkg,prefs.getInt("use:"+e.pkg,0)+1).apply();safe(Intent(Intent.ACTION_MAIN).setComponent(ComponentName(e.pkg,e.cls)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))}
}
