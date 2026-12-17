package app.liquidgram

import android.os.Bundle
import org.json.JSONArray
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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
    val context = LocalContext.current
    val preferences = remember { context.getSharedPreferences("liquidgram_local", android.content.Context.MODE_PRIVATE) }
    val selected = remember { mutableIntStateOf(0) }
    val english = remember { mutableStateOf(preferences.getBoolean("english", false)) }
    val activeChat = remember { mutableStateOf<String?>(null) }
    val draft = remember { mutableStateOf("") }
    val conversations = remember {
        mutableStateMapOf<String, SnapshotStateList<String>>().apply {
            preferences.all.filterKeys { it.startsWith("chat:") }.forEach { (key, value) ->
                val chatName = key.removePrefix("chat:")
                val saved = runCatching {
                    val json = JSONArray(value as? String ?: "[]")
                    MutableList(json.length()) { index -> json.optString(index) }
                }.getOrDefault(emptyList())
                put(chatName, mutableStateListOf<String>().apply { addAll(saved) })
            }
        }
    }
    val title = when {
        activeChat.value != null -> activeChat.value!!
        selected.intValue == 1 -> if (english.value) "Profile" else "Профиль"
        selected.intValue == 2 -> if (english.value) "Settings" else "Настройки"
        else -> if (english.value) "Messages" else "Сообщения"
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = Night) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFF151B2A), Night, Color(0xFF090B11))))
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(Modifier.height(24.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (activeChat.value != null) {
                        Icon(
                            Icons.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Accent,
                            modifier = Modifier.padding(end = 14.dp).clickable { activeChat.value = null }
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("LIQUIDGRAM", color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        Text(title, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    }
                    GlassPill("DEMO")
                }
                Spacer(Modifier.height(18.dp))
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when {
                        activeChat.value != null -> ChatDetail(
                            chatName = activeChat.value!!,
                            messages = conversations[activeChat.value] ?: emptyList(),
                            draft = draft.value,
                            onDraftChange = { draft.value = it },
                            onSend = {
                                val chat = activeChat.value
                                if (chat != null && draft.value.isNotBlank()) {
                                    val updated = conversations[chat] ?: mutableStateListOf<String>().also { conversations[chat] = it }
                                    updated.add(draft.value.trim())
                                    val json = JSONArray()
                                    updated.forEach { json.put(it) }
                                    preferences.edit().putString("chat:$chat", json.toString()).apply()
                                    draft.value = ""
                                }
                            },
                            english = english.value
                        )
                        selected.intValue == 1 -> ProfileScreen(english.value)
                        selected.intValue == 2 -> SettingsScreen(
                            english = english.value,
                            onLanguageToggle = {
                                english.value = !english.value
                                preferences.edit().putBoolean("english", english.value).apply()
                            }
                        )
                        else -> ChatsScreen(english.value) { name ->
                            conversations.getOrPut(name) {
                                mutableStateListOf(if (english.value) "Welcome to this demo chat." else "Привет! Это тестовый диалог LiquidGram.").also { messages ->
                                    val json = JSONArray()
                                    messages.forEach { json.put(it) }
                                    preferences.edit().putString("chat:$name", json.toString()).apply()
                                }
                            }
                            activeChat.value = name
                        }
                    }
                }
                if (activeChat.value == null) {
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
                                    .padding(horizontal = 18.dp, vertical = 8.dp),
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
}

@Composable
private fun GlassPill(text: String) {
    Box(
        modifier = Modifier.clip(CircleShape)
            .background(Color(0x332D91FF))
            .border(1.dp, Color(0x558DBBFF), CircleShape)
            .padding(horizontal = 13.dp, vertical = 7.dp)
    ) {
        Text(text, color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
    }
}

@Composable
private fun ChatsScreen(english: Boolean, onOpenChat: (String) -> Unit) {
    val chats = if (english) listOf(
        "Telegram News" to "Welcome to LiquidGram",
        "Saved Messages" to "Notes and saved messages",
        "LiquidGram Team" to "Project updates will appear here"
    ) else listOf(
        "Telegram News" to "Добро пожаловать в LiquidGram",
        "Избранное" to "Заметки и сохранённые сообщения",
        "LiquidGram Team" to "Здесь появятся обновления проекта"
    )
    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { GlassPill(if (english) "LOCAL DEMO • NOT CONNECTED TO TELEGRAM" else "ЛОКАЛЬНЫЙ МАКЕТ • НЕ ПОДКЛЮЧЁН К TELEGRAM") }
        items(chats) { (name, preview) ->
            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
                    .background(Panel.copy(alpha = 0.88f))
                    .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(22.dp))
                    .clickable { onOpenChat(name) }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(48.dp).clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Color(0xFF6D9FEA), Color(0xFF514D83)))),
                    contentAlignment = Alignment.Center
                ) { Text(name.take(1), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp) }
                Column(Modifier.padding(start = 13.dp).weight(1f)) {
                    Text(name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(preview, color = Muted, fontSize = 12.sp)
                }
                Text("›", color = Muted, fontSize = 24.sp)
            }
        }
    }
}

@Composable
private fun ChatDetail(
    chatName: String,
    messages: List<String>,
    draft: String,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
    english: Boolean
) {
    Column(modifier = Modifier.fillMaxSize()) {
        GlassPill(if (english) "LOCAL TEST CONVERSATION" else "ЛОКАЛЬНЫЙ ТЕСТОВЫЙ ДИАЛОГ")
        Spacer(Modifier.height(14.dp))
        LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(messages) { message ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF29466C))
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) { Text(message, color = Color.White, fontSize = 14.sp) }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp, top = 10.dp)
                .clip(RoundedCornerShape(24.dp)).background(Panel)
                .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(24.dp))
                .padding(horizontal = 15.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = draft,
                onValueChange = onDraftChange,
                modifier = Modifier.weight(1f),
                textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 15.sp),
                decorationBox = { inner ->
                    Box {
                        if (draft.isEmpty()) Text(if (english) "Message..." else "Сообщение...", color = Muted, fontSize = 15.sp)
                        inner()
                    }
                }
            )
            Icon(Icons.Rounded.Send, contentDescription = "Send", tint = Accent, modifier = Modifier.padding(start = 12.dp).clickable { onSend() })
        }
    }
}

@Composable
private fun ProfileScreen(english: Boolean) {
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
            .background(Panel).border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(28.dp)).padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(86.dp).clip(CircleShape)
                .background(Brush.linearGradient(listOf(Color(0xFF8DBBFF), Color(0xFF695EAA)))),
            contentAlignment = Alignment.Center
        ) { Text("L", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.height(14.dp))
        Text("LiquidGram User", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(if (english) "Demo profile" else "Демонстрационный профиль", color = Muted, fontSize = 13.sp)
    }
}

@Composable
private fun SettingsScreen(english: Boolean, onLanguageToggle: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf(
            if (english) "Appearance" else "Оформление",
            if (english) "Language: English" else "Язык: Русский",
            if (english) "Video and media" else "Видео и медиа",
            if (english) "About the app" else "О приложении"
        ).forEachIndexed { index, label ->
            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                    .background(Panel).clickable { if (index == 1) onLanguageToggle() }.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(label, color = Color.White, fontSize = 15.sp)
                Spacer(Modifier.weight(1f))
                if (index == 1) Text("⇄", color = Accent, fontSize = 18.sp)
            }
        }
        Text(
            if (english) "Demo messages and language preference are saved on this device. Telegram login and cloud sync are not implemented yet."
            else "Тестовые сообщения и язык сохраняются на этом устройстве. Вход в Telegram и облачная синхронизация пока не реализованы.",
            color = Muted, fontSize = 12.sp
        )
    }
}
