package com.animeos.tv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL
import java.net.URLEncoder
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (
            android.view.View.SYSTEM_UI_FLAG_FULLSCREEN or
            android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        )
        setContent { AnimeOSApp() }
    }
}

data class AnimeWallpaper(
    val title: String,
    val series: String,
    val mood: String,
    val colors: List<Color>,
    val imageUrl: String = ""
)

private val wallpapers = listOf(
    AnimeWallpaper("Shadow Monarch", "Solo Leveling", "Night", listOf(Color(0xFF090D25), Color(0xFF263A78), Color(0xFF6B4BA1))),
    AnimeWallpaper("Water Breathing", "Demon Slayer", "Evening", listOf(Color(0xFF102C49), Color(0xFF267C9B), Color(0xFFB86F78))),
    AnimeWallpaper("The Great Sage", "That Time I Got Reincarnated as a Slime", "Morning", listOf(Color(0xFF164B56), Color(0xFF58A78C), Color(0xFFD7D7A0))),
    AnimeWallpaper("Cursed Horizon", "Jujutsu Kaisen", "Night", listOf(Color(0xFF160F2D), Color(0xFF593B75), Color(0xFFB25B78))),
    AnimeWallpaper("Beyond the Walls", "Attack on Titan", "Evening", listOf(Color(0xFF283B35), Color(0xFF9B7952), Color(0xFFD7A36B))),
    AnimeWallpaper("Hidden Leaf", "Naruto", "Morning", listOf(Color(0xFF1A493F), Color(0xFF4C9B69), Color(0xFFE0B66A))),
    AnimeWallpaper("Grand Line", "One Piece", "Afternoon", listOf(Color(0xFF14516D), Color(0xFF3E9CB1), Color(0xFFE6B86D))),
    AnimeWallpaper("Quiet Journey", "Frieren", "Morning", listOf(Color(0xFF455F77), Color(0xFF9CB6C1), Color(0xFFE5D8B8))),
    AnimeWallpaper("Crimson City", "Chainsaw Man", "Night", listOf(Color(0xFF32131D), Color(0xFF8B2938), Color(0xFFE18B62))),
    AnimeWallpaper("Starry Promise", "Your Name", "Evening", listOf(Color(0xFF273C77), Color(0xFF8B6BA8), Color(0xFFE6A1A0))),
    AnimeWallpaper("Spirit Garden", "Spirited Away", "Morning", listOf(Color(0xFF28584B), Color(0xFF7CA987), Color(0xFFE6D2A0))),
    AnimeWallpaper("Neon Reverie", "Cyberpunk: Edgerunners", "Night", listOf(Color(0xFF171B46), Color(0xFF8C3E89), Color(0xFFE66D8B))),
    AnimeWallpaper("First Light", "My Hero Academia", "Morning", listOf(Color(0xFF28516A), Color(0xFF65A6A0), Color(0xFFE8C47A))),
    AnimeWallpaper("Moonlit Blade", "Bleach", "Night", listOf(Color(0xFF101B32), Color(0xFF435B83), Color(0xFFB2C1D5))),
    AnimeWallpaper("Winter Bloom", "Violet Evergarden", "Morning", listOf(Color(0xFF5A718C), Color(0xFFB7C6D0), Color(0xFFE9D4B9))),
    AnimeWallpaper("Phantom Troupe", "Hunter x Hunter", "Night", listOf(Color(0xFF1B1834), Color(0xFF594F83), Color(0xFFB18C9D))),
    AnimeWallpaper("Distant Kingdom", "The Apothecary Diaries", "Afternoon", listOf(Color(0xFF4C393D), Color(0xFFB47763), Color(0xFFE5C49A))),
    AnimeWallpaper("Skybound", "Weathering With You", "Evening", listOf(Color(0xFF4B638E), Color(0xFF9BAFD0), Color(0xFFF0C18D))),
    AnimeWallpaper("Dawn of Heroes", "Dragon Ball", "Afternoon", listOf(Color(0xFF315C87), Color(0xFFDB8A47), Color(0xFFE8C86E))),
    AnimeWallpaper("Moonlit Academy", "Spy x Family", "Night", listOf(Color(0xFF202B45), Color(0xFF647C9C), Color(0xFFD4A6A0)))
)

private fun period(hour: Int) = when (hour) {
    in 5..10 -> "Morning"
    in 11..15 -> "Afternoon"
    in 16..18 -> "Evening"
    else -> "Night"
}

@Composable
fun AnimeOSApp() {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    var selected by remember { mutableIntStateOf(0) }
    var auto by remember { mutableStateOf(true) }
    var city by remember { mutableStateOf("Bengaluru") }
    var weather by remember { mutableStateOf("Checking weather…") }
    var showSettings by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            if (auto) {
                val wanted = period(now.hour)
                val candidate = wallpapers.indexOfFirst { it.mood == wanted }
                if (candidate >= 0) selected = candidate
            }
            delay(30_000)
        }
    }
    LaunchedEffect(city) {
        while (true) {
            weather = fetchWeather(city)
            delay(30 * 60 * 1000)
        }
    }

    val current = wallpapers[selected]
    val time = now.format(DateTimeFormatter.ofPattern("h:mm", Locale.getDefault()))
    val ampm = now.format(DateTimeFormatter.ofPattern("a", Locale.getDefault()))
    val date = now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()))

    Box(Modifier.fillMaxSize().background(Color(0xFF080B14))) {
        AnimatedContent(
    targetState = current,
    transitionSpec = {
        fadeIn(animationSpec = tween(900)) togetherWith
            fadeOut(animationSpec = tween(900))
    },
    label = "wallpaper"
) { item ->
            Box(Modifier.fillMaxSize().background(Brush.linearGradient(item.colors + listOf(Color(0xFF080B14))))) {
                // A soft cinematic glow and lower vignette keep text legible on TV.
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(
                    0f to Color.Transparent, 0.48f to Color(0x22080B14), 1f to Color(0xF2080B14)
                )))
                Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(
                    0f to Color(0x99080B14), 0.52f to Color.Transparent, 1f to Color(0x55080B14)
                )))
            }
        }

        Column(Modifier.fillMaxSize().padding(horizontal = 64.dp, vertical = 38.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(34.dp).clip(RoundedCornerShape(11.dp)).background(Brush.linearGradient(listOf(Color(0xFF9B8CFF), Color(0xFF46C7D5)))), contentAlignment = Alignment.Center) {
                        Text("A", color = Color.White, fontWeight = FontWeight.Black, fontSize = 21.sp)
                    }
                    Text("ANIMEOS", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                    Text("AMBIENT", color = Color(0xFFB8C0D8), fontSize = 11.sp, letterSpacing = 2.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    Text(weather, color = Color.White.copy(alpha = .9f), fontSize = 14.sp)
                    Text(date, color = Color.White.copy(alpha = .7f), fontSize = 13.sp)
                }
            }

            Spacer(Modifier.weight(1f))
            Text(current.series.uppercase(), color = Color(0xFFD5D7F4), fontSize = 13.sp, letterSpacing = 3.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            Text(current.title, color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Light, letterSpacing = (-1).sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("$time $ampm", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Medium)
                Text("  •  ${current.mood} atmosphere", color = Color.White.copy(alpha = .72f), fontSize = 14.sp)
            }
            Spacer(Modifier.height(26.dp))

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TvAction("Browse anime", true) { showSettings = false }
                TvAction(if (auto) "Auto: on" else "Auto: off") { auto = !auto }
                TvAction("Settings") { showSettings = true }
                TvAction("Next wallpaper") { selected = (selected + 1) % wallpapers.size; auto = false }
            }
            Spacer(Modifier.height(26.dp))
            Text("YOUR COLLECTION  ·  ${wallpapers.size} WORLDS", color = Color.White.copy(alpha = .65f), fontSize = 11.sp, letterSpacing = 2.sp)
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(end = 10.dp)) {
                itemsIndexed(wallpapers) { index, item ->
                    val active = selected == index
                    Column(
                        Modifier.width(154.dp).clip(RoundedCornerShape(14.dp))
                            .background(if (active) Color(0xCCFFFFFF) else Color(0x44202A42))
                            .border(if (active) 2.dp else 1.dp, if (active) Color.White else Color(0x55FFFFFF), RoundedCornerShape(14.dp))
                            .onFocusChanged { }
                            .focusable()
                            .padding(10.dp)
                    ) {
                        Box(Modifier.fillMaxWidth().height(65.dp).clip(RoundedCornerShape(9.dp)).background(Brush.linearGradient(item.colors)))
                        Spacer(Modifier.height(7.dp))
                        Text(item.series, color = if (active) Color(0xFF101522) else Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(item.mood, color = if (active) Color(0xFF495064) else Color.White.copy(alpha = .65f), fontSize = 10.sp)
                    }
                }
            }
        }

        if (showSettings) {
            Box(Modifier.fillMaxSize().background(Color(0xCC050813)), contentAlignment = Alignment.Center) {
                Column(Modifier.width(520.dp).clip(RoundedCornerShape(24.dp)).background(Color(0xFF171D2D)).padding(28.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("AnimeOS settings", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
                    Text("Weather city", color = Color(0xFFBFC8DC), fontSize = 13.sp)
                    BasicTextField(
                        value = city, onValueChange = { city = it },
                        modifier = Modifier.fillMaxWidth().background(Color(0xFF252E43), RoundedCornerShape(10.dp)).padding(14.dp),
                        textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 16.sp),
                        singleLine = true
                    )
                    Text("Automatic mode chooses a matching atmosphere at morning, afternoon, evening and night. Turn it off to keep your selected wallpaper.", color = Color(0xFFBFC8DC), fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TvAction("Save & close", true) { showSettings = false }
                        TvAction("Close") { showSettings = false }
                    }
                }
            }
        }
    }
}

@Composable
fun TvAction(label: String, primary: Boolean = false, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = when { focused -> Color.White; primary -> Color(0xFFB6A8FF); else -> Color(0x55252D42) },
        contentColor = if (focused || primary) Color(0xFF101522) else Color.White,
        modifier = Modifier.onFocusChanged { focused = it.isFocused }.focusable()
    ) {
        Text(label, modifier = Modifier.padding(horizontal = 19.dp, vertical = 11.dp), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

private suspend fun fetchWeather(city: String): String = withContext(Dispatchers.IO) {
    try {
        val encoded = URLEncoder.encode(city, "UTF-8")
        val geo = JSONObject(URL("https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=1&language=en&format=json").readText())
        val result = geo.optJSONArray("results")?.optJSONObject(0) ?: return@withContext "Weather unavailable"
        val lat = result.getDouble("latitude")
        val lon = result.getDouble("longitude")
        val data = JSONObject(URL("https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,weather_code&temperature_unit=celsius").readText())
        val current = data.getJSONObject("current")
        "${current.getDouble("temperature_2m").toInt()}°  ·  ${weatherLabel(current.getInt("weather_code"))}"
    } catch (_: Exception) {
        "Weather unavailable"
    }
}

private fun weatherLabel(code: Int) = when (code) {
    0 -> "Clear"
    1, 2 -> "Partly cloudy"
    3 -> "Cloudy"
    45, 48 -> "Fog"
    in 51..67 -> "Drizzle / rain"
    in 71..77 -> "Snow"
    in 80..82 -> "Showers"
    in 95..99 -> "Thunderstorm"
    else -> "Weather"
}
