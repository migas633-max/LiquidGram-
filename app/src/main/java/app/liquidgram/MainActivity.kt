package app.liquidgram

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF080A10)
private val Panel = Color(0xFF151923)
private val Muted = Color(0xFF8F9AAA)
private val Accent = Color(0xFF8DBBFF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LiquidGramApp() }
    }
}

@Composable
private fun LiquidGramApp() {
    val selected = remember { mutableIntStateOf(0) }
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = Night) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF151B2A), Night, Color(0xFF090B11))
                        )
                    )
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(Modifier.height(24.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("LIQUIDGRAM", color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        Text(
                            when (selected.intValue) {
                                1 -> "Профиль"
                                2 -> "Настройки"
                                else -> "Сообщения"
                            },
                            color = Color.White,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    GlassPill("DEMO")
                }
                Spacer(Modifier.height(22.dp))
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (selected.intValue) {
                        1 -> ProfileScreen()
                        2 -> SettingsScreen()
                        else -> ChatsScreen()
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 22.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color(0xCC1B2230))
                        .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(28.dp))
                        .padding(vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(Icons.Rounded.ChatBubble, Icons.Rounded.Person, Icons.Rounded.Settings).forEachIndexed { index, icon ->
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { selected.intValue = index }
                                .background(if (selected.intValue == index) Color(0x338DBBFF) else Color.Transparent)
                                .padding(horizontal = 18.dp, vertical = 8.dp)
                                .then(Modifier),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, contentDescription = null, tint = if (selected.intValue == index) Accent else Muted, modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassPill(text: String) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(Color(0x332D91FF))
            .border(1.dp, Color(0x558DBBFF), CircleShape)
            .padding(horizontal = 13.dp, vertical = 7.dp)
    ) {
        Text(text, color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
    }
}

@Composable
private fun ChatsScreen() {
    val chats = listOf(
        "Telegram News" to "Добро пожаловать в LiquidGram",
        "Избранное" to "Заметки и сохранённые сообщения",
        "LiquidGram Team" to "Здесь появятся обновления проекта"
    )
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { GlassPill("ЛОКАЛЬНЫЙ МАКЕТ • НЕ ПОДКЛЮЧЁН К TELEGRAM") }
        items(chats) { (name, preview) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Panel.copy(alpha = 0.88f))
                    .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(22.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Color(0xFF6D9FEA), Color(0xFF514D83)))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(name.take(1), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
                Column(Modifier.padding(start = 13.dp).weight(1f)) {
                    Text(name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(preview, color = Muted, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun ProfileScreen() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Panel)
            .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(28.dp))
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(86.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(Color(0xFF8DBBFF), Color(0xFF695EAA)))),
            contentAlignment = Alignment.Center
        ) { Text("L", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.height(14.dp))
        Text("LiquidGram User", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("Демонстрационный профиль", color = Muted, fontSize = 13.sp)
    }
}

@Composable
private fun SettingsScreen() {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf("Оформление", "Язык / Language", "Видео и медиа", "О приложении").forEach { label ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Panel)
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(label, color = Color.White, fontSize = 15.sp)
            }
        }
        Text("Пока это только интерфейсная основа. Вход и сообщения Telegram ещё не реализованы.", color = Muted, fontSize = 12.sp)
    }
}
