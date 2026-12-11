package com.apexone.launcher
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlinx.coroutines.*
import org.json.JSONObject
import java.net.URL
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
private fun json(url:String):JSONObject {val c=URL(url).openConnection();c.connectTimeout=10000;c.readTimeout=10000;return JSONObject(c.getInputStream().bufferedReader().use{it.readText()})}
@Composable fun WeatherPanel(place:String,time:ZonedDateTime){
 var weather by remember(place){mutableStateOf<JSONObject?>(null)}
 var error by remember(place){mutableStateOf(false)}
 LaunchedEffect(place){while(true){weather=withContext(Dispatchers.IO){runCatching{val g=json("https://geocoding-api.open-meteo.com/v1/search?name="+java.net.URLEncoder.encode(place,"UTF-8")+"&count=1").getJSONArray("results").getJSONObject(0);json("https://api.open-meteo.com/v1/forecast?latitude="+g.getDouble("latitude")+"&longitude="+g.getDouble("longitude")+"&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m&hourly=temperature_2m,precipitation_probability&daily=sunrise,sunset,temperature_2m_max,temperature_2m_min&timezone=auto&wind_speed_unit=mph")}.getOrNull()};error=weather==null;delay(1800000)}}
 Panel("Weather · "+place){val c=weather?.optJSONObject("current");val d=weather?.optJSONObject("daily");val h=weather?.optJSONObject("hourly")
 if(c==null){Text(if(error)"Forecast unavailable" else "Updating forecast…")}else{
 Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(c.optString("temperature_2m")+"°",fontSize=48.sp,fontWeight=FontWeight.Light);Text(when(c.optInt("weather_code")){0->"Clear";1,2,3->"Cloudy";45,48->"Fog";in 71..77->"Snow";in 95..99->"Thunderstorm";else->"Rain / showers"},color=MaterialTheme.colorScheme.primary)};Text("Feels "+c.optString("apparent_temperature")+"°\nH "+d?.optJSONArray("temperature_2m_max")?.optString(0)+"°  L "+d?.optJSONArray("temperature_2m_min")?.optString(0)+"°")}
 Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){Stat("Wind",c.optString("wind_speed_10m")+" mph",Modifier.weight(1f));Stat("Humidity",c.optString("relative_humidity_2m")+"%",Modifier.weight(1f))}
 Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){Stat("Sunrise",d?.optJSONArray("sunrise")?.optString(0)?.takeLast(5)?:"—",Modifier.weight(1f));Stat("Sunset",d?.optJSONArray("sunset")?.optString(0)?.takeLast(5)?:"—",Modifier.weight(1f))}
 Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(7.dp)){val times=h?.optJSONArray("time");val current=time.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH"));val start=(0 until (times?.length()?:0)).firstOrNull{times?.optString(it)?.startsWith(current)==true}?:0;for(i in start until start+6){Stat(times?.optString(i)?.takeLast(5)?:"—",h?.optJSONArray("temperature_2m")?.optString(i)+"°",Modifier.width(65.dp))}}
 }}}
