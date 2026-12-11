package com.apexone.launcher
import android.app.AlarmManager
import android.content.Intent
import android.provider.AlarmClock
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import java.time.*
import java.time.format.DateTimeFormatter
@Composable fun ClockPanel(a:MainActivity,time:ZonedDateTime){Panel("Clock"){Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(14.dp)){Text(time.format(DateTimeFormatter.ofPattern("HH:mm")),fontSize=52.sp,fontWeight=FontWeight.Light);Column{Text(time.format(DateTimeFormatter.ofPattern("EEEE")),color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold);Text(time.format(DateTimeFormatter.ofPattern("d MMMM yyyy")),fontSize=12.sp)}};Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){Stat("Next alarm",a.getSystemService(AlarmManager::class.java).nextAlarmClock?.triggerTime?.let{Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("EEE HH:mm"))}?:"None",Modifier.weight(1f));Stat("Lagos",time.withZoneSameInstant(ZoneId.of("Africa/Lagos")).format(DateTimeFormatter.ofPattern("HH:mm")),Modifier.weight(1f))};Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(5.dp)){OutlinedButton(onClick={a.safe(Intent(AlarmClock.ACTION_SHOW_ALARMS))}){Text("Alarms")};listOf(5 to 30,6 to 0,6 to 30,7 to 0).forEach{(h,m)->OutlinedButton(onClick={a.safe(Intent(AlarmClock.ACTION_SET_ALARM).putExtra(AlarmClock.EXTRA_HOUR,h).putExtra(AlarmClock.EXTRA_MINUTES,m))},contentPadding=PaddingValues(horizontal=10.dp)){Text("%02d:%02d".format(h,m))}}}}}
