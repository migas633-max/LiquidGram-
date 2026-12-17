package app.liquidgram

import android.os.Bundle
import org.json.JSONArray
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF17191D)
private val Secondary = Color(0xFF8A8D94)
private val IosBlue = Color(0xFF1689F8)
private val Purple = Color(0xFF8D42D5)
private val LocalLiquidTheme = staticCompositionLocalOf { LiquidTheme.IOS_LIGHT }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LiquidGramApp() }
    }
}

@Composable
private fun LiquidGramApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("liquidgram_local", android.content.Context.MODE_PRIVATE) }
    var tab by remember { mutableIntStateOf(0) }
    var english by remember { mutableStateOf(prefs.getBoolean("english", false)) }
    var activeChat by remember { mutableStateOf<String?>(null) }
    var showThemeSettings by remember { mutableStateOf(false) }
    var themeRefresh by remember { mutableIntStateOf(0) }
    val activeTheme = remember(themeRefresh) {
        val id = prefs.getString("theme_id", "ios-light") ?: "ios-light"
        LiquidTheme.ALL.firstOrNull { it.id == id } ?: runCatching {
            val importedId = prefs.getString("imported_theme_id", null)
            require(!importedId.isNullOrBlank() && importedId == id) { "No matching imported theme" }
            val values = (prefs.getString("imported_theme", "") ?: "").split(",").map { it.trim().toLong() }
            require(values.size == 7) { "Invalid imported theme palette" }
            LiquidTheme(
                importedId,
                prefs.getString("imported_theme_name", "Imported theme") ?: "Imported theme",
                values[0], values[1], values[2], values[3], values[4], values[5], values[6],
                LiquidTheme.IOS_LIGHT.profileBackgroundStart, LiquidTheme.IOS_LIGHT.profileBackgroundEnd
            )
        }.getOrDefault(LiquidTheme.IOS_LIGHT)
    }
    var draft by remember { mutableStateOf("") }
    val conversations = remember {
        mutableStateMapOf<String, SnapshotStateList<String>>().apply {
            prefs.all.filterKeys { it.startsWith("chat:") }.forEach { (key, value) ->
                val json = runCatching { JSONArray(value as? String ?: "[]") }.getOrNull()
                put(key.removePrefix("chat:"), mutableStateListOf<String>().apply {
                    if (json != null) for (i in 0 until json.length()) add(json.optString(i))
                })
            }
        }
    }
    val saveChat: (String) -> Unit = { name ->
        val json = JSONArray()
        conversations[name]?.forEach { json.put(it) }
        prefs.edit().putString("chat:$name", json.toString()).apply()
    }

    MaterialTheme {
      CompositionLocalProvider(LocalLiquidTheme provides activeTheme) {
        Surface(Modifier.fillMaxSize(), color = Color(activeTheme.background)) {
            Column(Modifier.fillMaxSize()) {
                when {
                    showThemeSettings -> ThemeSettingsScreen(english) { showThemeSettings = false; themeRefresh++ }
                    activeChat != null -> ChatScreen(
                        name = activeChat!!,
                        messages = conversations[activeChat!!] ?: emptyList(),
                        draft = draft,
                        onDraft = { draft = it },
                        onBack = { activeChat = null },
                        onSend = {
                            val name = activeChat
                            if (name != null && draft.isNotBlank()) {
                                conversations.getOrPut(name) { mutableStateListOf() }.add(draft.trim())
                                saveChat(name)
                                draft = ""
                            }
                        },
                        english = english
                    )
                    tab == 1 -> ProfileScreen(english)
                    tab == 2 -> SettingsScreen(english, onAppearance = { showThemeSettings = true }) {
                        english = !english
                        prefs.edit().putBoolean("english", english).apply()
                    }
                    else -> ChatsScreen(english) { name ->
                        if (!conversations.containsKey(name)) {
                            conversations[name] = mutableStateListOf(if (english) "Welcome to the conversation." else "Добро пожаловать в диалог.")
                            saveChat(name)
                        }
                        activeChat = name
                    }
                }
                if (activeChat == null) BottomBar(tab, english) { tab = it }
            }
        }
      }
    }
}

@Composable
private fun ChatsScreen(english: Boolean, onOpen: (String) -> Unit) {
    val chats = if (english) listOf(
        ChatItem("Saved Messages", "Photo", "15:42", "S", Color(0xFF36A9E8), true),
        ChatItem("Emma Torreaux", "Bob says hi.", "15:39", "E", Color(0xFF55BDA4), false, "✓✓"),
        ChatItem("Formula Paddock", "This prediction market drives me crazy…", "14:58", "F", Color(0xFFB36B45), false),
        ChatItem("Roberto", "Say hello to Emma.", "13:21", "R", Color(0xFF8A75C7), false, "1"),
        ChatItem("Penelope", "Sticker", "12:09", "P", Color(0xFFD58C9F), false)
    ) else listOf(
        ChatItem("Избранное", "Фото", "15:42", "★", Color(0xFF36A9E8), true),
        ChatItem("Emma Torreaux", "Боб передаёт привет.", "15:39", "E", Color(0xFF55BDA4), false, "✓✓"),
        ChatItem("Formula Paddock", "Это предсказание сводит меня с ума…", "14:58", "F", Color(0xFFB36B45), false),
        ChatItem("Roberto", "Передавай привет Эмме.", "13:21", "R", Color(0xFF8A75C7), false, "1"),
        ChatItem("Penelope", "Стикер", "12:09", "P", Color(0xFFD58C9F), false)
    )
    var selectedFilter by remember { mutableIntStateOf(0) }
    val filters = listOf(if (english) "All" else "Все", if (english) "Groups" else "Группы", "WORK ❷", "Bots")
    val visibleChats = when (selectedFilter) {
        1 -> chats.filter { it.name == "Formula Paddock" }
        2 -> chats.filter { it.name == "Emma Torreaux" || it.name == "Roberto" }
        3 -> chats.filter { it.name == "Penelope" }
        else -> chats
    }
    Column(Modifier.fillMaxSize().background(Color(LocalLiquidTheme.current.background))) {
        Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(if (english) "Edit" else "Изм.", color = Color(LocalLiquidTheme.current.accent), fontSize = 16.sp, modifier = Modifier.clickable { })
            Spacer(Modifier.weight(1f))
            Text(if (english) "Chats" else "Чаты", color = Color(LocalLiquidTheme.current.primaryText), fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Text(" ★", color = Color(LocalLiquidTheme.current.accent), fontSize = 17.sp)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Rounded.AddCircleOutline, null, tint = Color(LocalLiquidTheme.current.accent), modifier = Modifier.size(24.dp).clickable { })
            Spacer(Modifier.width(17.dp))
            Icon(Icons.Rounded.Edit, null, tint = Color(LocalLiquidTheme.current.accent), modifier = Modifier.size(23.dp).clickable { })
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(start = 14.dp, end = 14.dp, bottom = 13.dp), horizontalArrangement = Arrangement.spacedBy(17.dp)) {
            listOf("My Story", "8Bit Times", "Penelope", "Roberto", "Emma", "Friends").forEachIndexed { index, name ->
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(62.dp)) {
                    Box(Modifier.size(58.dp).border(2.dp, listOf(Color(0xFF32C5A0), Color(0xFFDA5A9B), Color(0xFFE7A34B))[index % 3], CircleShape).padding(3.dp).clip(CircleShape).background(listOf(Color(0xFF75B8D9), Color(0xFFB86A9C), Color(0xFFB68A61))[index % 3]), contentAlignment = Alignment.Center) {
                        Text(listOf("＋", "8", "P", "R", "E", "F")[index], color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(name, color = Color(LocalLiquidTheme.current.primaryText), fontSize = 10.sp, maxLines = 1)
                }
            }
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 7.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            filters.forEachIndexed { index, label ->
                Box(
                    Modifier.clip(CircleShape)
                        .background(if (selectedFilter == index) Color(LocalLiquidTheme.current.accent).copy(alpha = 0.14f) else Color(LocalLiquidTheme.current.surface))
                        .clickable { selectedFilter = index }
                        .padding(horizontal = 17.dp, vertical = 8.dp)
                ) {
                    Text(
                        label,
                        color = if (selectedFilter == index) Color(LocalLiquidTheme.current.accent) else Color(LocalLiquidTheme.current.primaryText),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        LazyColumn(Modifier.weight(1f)) {
            items(visibleChats) { item ->
                Row(Modifier.fillMaxWidth().clickable { onOpen(item.name) }.padding(horizontal = 15.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(56.dp).clip(CircleShape).background(item.color), contentAlignment = Alignment.Center) {
                        Text(item.initial, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(item.name, color = Color(LocalLiquidTheme.current.primaryText), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Text(item.time, color = Color(LocalLiquidTheme.current.secondaryText), fontSize = 11.sp)
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(item.preview, color = Color(LocalLiquidTheme.current.secondaryText), fontSize = 13.sp, maxLines = 1, modifier = Modifier.weight(1f))
                            if (item.status.isNotEmpty()) Text(item.status, color = Color(LocalLiquidTheme.current.accent), fontSize = 12.sp)
                        }
                    }
                }
                Box(Modifier.fillMaxWidth().padding(start = 83.dp).height(0.6.dp).background(Color(0xFFE5E5E8)))
            }
        }
    }
}

private data class ChatItem(val name: String, val preview: String, val time: String, val initial: String, val color: Color, val saved: Boolean, val status: String = "")

@Composable
private fun ChatScreen(name: String, messages: List<String>, draft: String, onDraft: (String) -> Unit, onBack: () -> Unit, onSend: () -> Unit, english: Boolean) {
    Column(Modifier.fillMaxSize().background(Color(LocalLiquidTheme.current.background))) {
        Row(Modifier.fillMaxWidth().background(Color(LocalLiquidTheme.current.surface)).padding(horizontal = 15.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("‹", color = Color(LocalLiquidTheme.current.accent), fontSize = 34.sp, modifier = Modifier.clickable { onBack() })
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(name, color = Color(LocalLiquidTheme.current.primaryText), fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(if (english) "420 members, 256 online" else "420 участников, 256 в сети", color = Color(LocalLiquidTheme.current.secondaryText), fontSize = 11.sp)
            }
            Text("🍿", fontSize = 22.sp)
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 10.dp).clip(CircleShape).background(Color(LocalLiquidTheme.current.surface)).padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(3.dp).height(30.dp).background(Color(LocalLiquidTheme.current.accent)))
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Text(if (english) "Pinned Message" else "Закреплённое сообщение", color = Color(LocalLiquidTheme.current.primaryText), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Text(if (english) "No spoilers for 48 hours." else "Без спойлеров 48 часов.", color = Color(LocalLiquidTheme.current.secondaryText), fontSize = 12.sp)
            }
            Text("×", color = Color(LocalLiquidTheme.current.secondaryText), fontSize = 21.sp)
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                MessageBubble("Odysseus survived all that just to get a 3.5 on Letterboxd", false, "9:41")
                MessageBubble("that third act was INSANE bro really did that", true, "9:41")
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(Modifier.fillMaxWidth(0.82f).clip(RoundedCornerShape(18.dp)).background(Color(LocalLiquidTheme.current.surface)).padding(10.dp)) {
                        Box(Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(13.dp)).background(Brush.linearGradient(listOf(Color(0xFF24262A), Color(0xFF777777)))), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("▶", color = Color.White, fontSize = 42.sp)
                                Text("ABSOLUTE", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("CINEMA", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Black)
                            }
                        }
                        Text("9:41", color = Color(LocalLiquidTheme.current.secondaryText), fontSize = 10.sp, modifier = Modifier.align(Alignment.End))
                    }
                }
            }
            items(messages) { MessageBubble(it, true, "now") }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            CircleAction("⌁")
            Spacer(Modifier.width(8.dp))
            Row(Modifier.weight(1f).clip(CircleShape).background(Color(LocalLiquidTheme.current.surface)).border(1.dp, Color(LocalLiquidTheme.current.secondaryText).copy(alpha = 0.25f), CircleShape).padding(horizontal = 15.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) {
                    if (draft.isEmpty()) Text(if (english) "Message" else "Сообщение", color = Color(LocalLiquidTheme.current.secondaryText), fontSize = 15.sp)
                    BasicTextField(draft, onDraft, textStyle = androidx.compose.ui.text.TextStyle(color = Color(LocalLiquidTheme.current.primaryText), fontSize = 15.sp))
                }
                Text("◷", color = Color(LocalLiquidTheme.current.secondaryText), fontSize = 18.sp)
            }
            Spacer(Modifier.width(8.dp))
            CircleAction(if (draft.isBlank()) "♩" else "↑", onClick = onSend)
        }
    }
}

@Composable
private fun MessageBubble(text: String, outgoing: Boolean, time: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (outgoing) Arrangement.End else Arrangement.Start) {
        Column(Modifier.widthIn(max = 300.dp).clip(RoundedCornerShape(18.dp)).background(if (outgoing) Color(LocalLiquidTheme.current.outgoingBubble) else Color(LocalLiquidTheme.current.incomingBubble)).padding(horizontal = 13.dp, vertical = 9.dp)) {
            Text(text, color = Color(LocalLiquidTheme.current.primaryText), fontSize = 14.sp)
            Text(time, color = Color(LocalLiquidTheme.current.secondaryText), fontSize = 9.sp, modifier = Modifier.align(Alignment.End))
        }
    }
}

@Composable
private fun CircleAction(symbol: String, onClick: () -> Unit = {}) {
    Box(Modifier.size(42.dp).clip(CircleShape).background(Color(LocalLiquidTheme.current.surface)).border(1.dp, Color(0x55FFFFFF), CircleShape).clickable { onClick() }, contentAlignment = Alignment.Center) {
        Text(symbol, color = Color(LocalLiquidTheme.current.accent), fontSize = 21.sp)
    }
}

@Composable
private fun ProfileScreen(english: Boolean) {
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(LocalLiquidTheme.current.profileBackgroundStart), Color(LocalLiquidTheme.current.profileBackgroundEnd)))).padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("‹", color = Color.White, fontSize = 34.sp)
            Spacer(Modifier.weight(1f))
            Text(if (english) "Edit" else "Изменить", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        Column(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(122.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Color(0xFF252331), Color(0xFF75628D)))), contentAlignment = Alignment.Center) {
                Text("L", color = Color.White, fontSize = 54.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
            Text("LiquidGram User", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(if (english) "online" else "в сети", color = Color(0xFFDCC9ED), fontSize = 13.sp)
            Spacer(Modifier.height(16.dp))
            Box(Modifier.clip(CircleShape).background(Color(0x337F35B6)).border(1.dp, Color(0x44FFFFFF), CircleShape).padding(horizontal = 16.dp, vertical = 9.dp)) {
                Text("♫  LiquidGram • Music status", color = Color.White, fontSize = 13.sp)
            }
        }
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(25.dp)).background(Color(LocalLiquidTheme.current.surface).copy(alpha = 0.72f)).border(1.dp, Color(LocalLiquidTheme.current.secondaryText).copy(alpha = 0.25f), RoundedCornerShape(25.dp)).padding(horizontal = 17.dp)) {
            ProfileField(if (english) "mobile" else "мобильный", "+00 000 000 0000")
            ProfileField(if (english) "username" else "имя пользователя", "@liquidgram")
            ProfileField(if (english) "bio" else "о себе", if (english) "Living in the moment" else "Живу моментом")
            ProfileField(if (english) "work hours" else "часы работы", if (english) "Available" else "Открыто")
            ProfileField(if (english) "location" else "адрес", if (english) "Your city" else "Твой город", false)
        }
        Spacer(Modifier.height(18.dp))
        Row(Modifier.fillMaxWidth().clip(CircleShape).background(Color(0x55452A7A)).padding(vertical = 13.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            Text(if (english) "Posts" else "Публикации", color = Color.White, fontWeight = FontWeight.SemiBold)
            Text(if (english) "Gifts" else "Подарки 🎁", color = Color.White, fontWeight = FontWeight.SemiBold)
            Text(if (english) "Archive" else "Архив", color = Color.White, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(16.dp))
        Text(if (english) "All stories       + Add album" else "Все истории       + Добавить альбом", color = Color.White, fontSize = 14.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}

@Composable
private fun ProfileField(label: String, value: String, divider: Boolean = true) {
    Column {
        Column(Modifier.fillMaxWidth().padding(vertical = 13.dp)) {
            Text(label, color = Color(LocalLiquidTheme.current.secondaryText), fontSize = 12.sp)
            Spacer(Modifier.height(4.dp))
            Text(value, color = Color(LocalLiquidTheme.current.primaryText), fontSize = 17.sp)
        }
        if (divider) Box(Modifier.fillMaxWidth().height(0.7.dp).background(Color(0x33FFFFFF)))
    }
}

@Composable
private fun SettingsScreen(english: Boolean, onAppearance: () -> Unit, onLanguage: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Color(LocalLiquidTheme.current.background)).padding(18.dp)) {
        Text(if (english) "Settings" else "Настройки", color = Color(LocalLiquidTheme.current.primaryText), fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(20.dp))
        listOf(if (english) "Appearance" else "Оформление", if (english) "Language: English" else "Язык: Русский", if (english) "Notifications" else "Уведомления", if (english) "Data and storage" else "Данные и память", if (english) "About LiquidGram" else "О LiquidGram").forEachIndexed { index, label ->
            Row(Modifier.fillMaxWidth().padding(vertical = 14.dp).clickable { if (index == 0) onAppearance() else if (index == 1) onLanguage() }, verticalAlignment = Alignment.CenterVertically) {
                Text(label, color = Color(LocalLiquidTheme.current.primaryText), fontSize = 16.sp, modifier = Modifier.weight(1f))
                Text("›", color = Secondary, fontSize = 23.sp)
            }
            Box(Modifier.fillMaxWidth().height(0.7.dp).background(Color(0xFFE3E3E7)))
        }
        Spacer(Modifier.height(14.dp))
        Text(if (english) "This is a visual prototype. Telegram sign-in and cloud messaging are not connected yet." else "Это визуальный прототип. Авторизация Telegram и облачные сообщения пока не подключены.", color = Secondary, fontSize = 12.sp)
    }
}

@Composable
private fun BottomBar(selected: Int, english: Boolean, onSelect: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().background(Color(LocalLiquidTheme.current.surface)).border(0.5.dp, Color(LocalLiquidTheme.current.secondaryText).copy(alpha = 0.25f)).padding(top = 10.dp, bottom = 17.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
        val labels = if (english) listOf("Chats", "Contacts", "Settings") else listOf("Чаты", "Контакты", "Настройки")
        val icons = listOf(Icons.Rounded.ChatBubble, Icons.Rounded.Person, Icons.Rounded.Settings)
        labels.forEachIndexed { index, label ->
            Column(Modifier.clickable { onSelect(index) }.padding(horizontal = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(icons[index], null, tint = if (selected == index) Color(LocalLiquidTheme.current.accent) else Color(LocalLiquidTheme.current.secondaryText), modifier = Modifier.size(22.dp))
                Spacer(Modifier.height(3.dp))
                Text(label, color = if (selected == index) Color(LocalLiquidTheme.current.accent) else Color(LocalLiquidTheme.current.secondaryText), fontSize = 10.sp)
            }
        }
    }
}
