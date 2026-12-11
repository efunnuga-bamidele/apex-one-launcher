package com.apexone.launcher
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.*
fun duration(ms:Long):String{val s=ms.coerceAtLeast(0)/1000;return "%02d:%02d:%02d".format(s/3600,s/60%60,s%60)}
@Composable fun Workshop(a:MainActivity,now:Long){val p=a.prefs;var shift by remember{mutableLongStateOf(p.getLong("shift",0))};var focus by remember{mutableLongStateOf(p.getLong("focus",0))};var notes by remember{mutableStateOf(p.getString("notes","")?:"")};var tasks by remember{mutableStateOf(p.getString("tasks","")?:"")}
 Panel("Work shift"){Text(if(shift==0L)"Ready to start" else duration(now-shift),fontSize=28.sp);Button(onClick={shift=if(shift==0L)now else 0;p.edit().putLong("shift",shift).apply()}){Text(if(shift==0L)"Start shift" else "End shift")}}
 Panel("Today's tasks"){OutlinedTextField(tasks,{tasks=it;p.edit().putString("tasks",it).apply()},Modifier.fillMaxWidth(),placeholder={Text("Plan your priorities")})}
 Panel("Focus timer"){Text(if(focus>now)duration(focus-now) else "Ready to focus",fontSize=24.sp);Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf(15,25,50).forEach{m->OutlinedButton(onClick={focus=now+m*60000L;p.edit().putLong("focus",focus).apply()}){Text("$m min")}}}}
 Panel("Workshop notes"){OutlinedTextField(notes,{notes=it;p.edit().putString("notes",it).apply()},Modifier.fillMaxWidth())}
}
