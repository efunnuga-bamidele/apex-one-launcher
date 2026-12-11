package com.apexone.launcher
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
@Composable fun StatusPanel(a:MainActivity){val p=a.prefs;var goal by remember{mutableStateOf(p.getString("goal","")?:"")};var checked by remember{mutableStateOf(p.getBoolean("checked",false))}
 Panel("Daily goal"){OutlinedTextField(goal,{goal=it;p.edit().putString("goal",it).apply()},Modifier.fillMaxWidth(),placeholder={Text("Today's goal")});Row(verticalAlignment=Alignment.CenterVertically){Checkbox(checked,{checked=it;p.edit().putBoolean("checked",it).apply()});Text(if(checked)"Completed" else "In progress")};LinearProgressIndicator(progress={if(checked)1f else 0f},modifier=Modifier.fillMaxWidth())}
 Panel("Quick access"){listOf("Wi-Fi" to Settings.ACTION_WIFI_SETTINGS,"Bluetooth" to Settings.ACTION_BLUETOOTH_SETTINGS,"Display" to Settings.ACTION_DISPLAY_SETTINGS,"Default launcher" to Settings.ACTION_HOME_SETTINGS).forEach{(label,action)->TextButton(onClick={a.safe(Intent(action))}){Text(label)}}}
}
