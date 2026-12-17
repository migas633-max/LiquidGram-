package app.liquidgram

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.BufferedReader
import java.io.InputStreamReader

@Composable
fun ThemeSettingsScreen(
    english: Boolean,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("liquidgram_local", android.content.Context.MODE_PRIVATE) }
    var selectedId by remember { mutableStateOf(prefs.getString("theme_id", "ios-light") ?: "ios-light") }
    val importedTheme = remember(selectedId) {
        runCatching {
            val importedId = prefs.getString("imported_theme_id", null)
            require(!importedId.isNullOrBlank()) { "No imported theme" }
            val values = (prefs.getString("imported_theme", "") ?: "").split(",").map { it.trim().toLong() }
            require(values.size == 7) { "Invalid imported theme palette" }
            LiquidTheme(
                importedId,
                prefs.getString("imported_theme_name", "Imported theme") ?: "Imported theme",
                values[0], values[1], values[2], values[3], values[4], values[5], values[6],
                LiquidTheme.IOS_LIGHT.profileBackgroundStart, LiquidTheme.IOS_LIGHT.profileBackgroundEnd
            )
        }.getOrNull()
    }
    var preview by remember { mutableStateOf<LiquidTheme?>(null) }
    var message by remember { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            val parsed = runCatching {
                val text = context.contentResolver.openInputStream(uri)?.use { input ->
                    BufferedReader(InputStreamReader(input)).readText()
                } ?: error("Unable to read file")
                val name = uri.lastPathSegment?.substringAfterLast('/')?.substringBeforeLast('.') ?: "Imported theme"
                AtthemeImporter.parse(text, name)
            }.getOrElse {
                message = if (english) "Could not read this theme file." else "Не удалось прочитать файл темы."
                null
            }
            if (parsed != null) {
                preview = parsed.theme
                message = if (english) {
                    "Preview: ${parsed.recognizedKeys} supported colors, ${parsed.ignoredKeys} ignored entries."
                } else {
                    "Предпросмотр: цветов распознано — ${parsed.recognizedKeys}, пропущено параметров — ${parsed.ignoredKeys}."
                }
            }
        }
    }

    Column(Modifier.fillMaxSize().background(Color(importedTheme?.background ?: LiquidTheme.IOS_LIGHT.background)).padding(18.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(if (english) "‹ Back" else "‹ Назад", color = Color(0xFF1689F8), modifier = Modifier.clickable { onBack() })
            Text(if (english) "Themes" else "Темы", fontSize = 21.sp, color = Color(0xFF17191D))
            Spacer(Modifier.width(42.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text(if (english) "Choose appearance" else "Выбери оформление", color = Color(0xFF777980), fontSize = 13.sp)
        Spacer(Modifier.height(10.dp))
        val themes = LiquidTheme.ALL + listOfNotNull(importedTheme)
        LazyColumn(Modifier.weight(1f)) {
            items(themes.size) { index ->
                val theme = themes[index]
                ThemeRow(theme, selectedId == theme.id) {
                    selectedId = theme.id
                    preview = null
                    prefs.edit().putString("theme_id", theme.id).apply()
                    message = if (english) "${theme.name} applied." else "Тема «${theme.name}» применена."
                }
            }
        }
        Button(onClick = { picker.launch(arrayOf("*/*")) }, modifier = Modifier.fillMaxWidth()) {
            Text(if (english) "Import .attheme file" else "Импортировать файл .attheme")
        }
        preview?.let { theme ->
            Spacer(Modifier.height(12.dp))
            Text(if (english) "Theme preview" else "Предпросмотр темы", color = Color(0xFF17191D))
            ThemePreview(theme)
            Button(onClick = {
                selectedId = theme.id
                prefs.edit().putString("theme_id", theme.id).putString("imported_theme_id", theme.id)
                    .putString("imported_theme", listOf(
                        theme.background, theme.surface, theme.primaryText, theme.secondaryText,
                        theme.accent, theme.incomingBubble, theme.outgoingBubble
                    ).joinToString(","))
                    .putString("imported_theme_name", theme.name).apply()
                preview = null
                message = if (english) "Imported theme applied." else "Импортированная тема применена."
            }, modifier = Modifier.fillMaxWidth()) {
                Text(if (english) "Apply theme" else "Применить тему")
            }
        }
        if (message.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(message, color = Color(0xFF62656D), fontSize = 12.sp)
        }
        Text(
            if (english) "Only supported Android .attheme colors are imported. iOS .tgios-theme files are not yet converted." else "Импортируются только поддерживаемые цвета Android .attheme. Преобразование iOS .tgios-theme пока не реализовано.",
            color = Color(0xFF888A90), fontSize = 11.sp
        )
    }
}

@Composable
private fun ThemeRow(theme: LiquidTheme, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 5.dp).background(Color.White, RoundedCornerShape(16.dp))
            .clickable { onClick() }.padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(theme.name, color = Color(0xFF17191D), fontSize = 15.sp)
            Text(if (selected) "✓ Selected" else "Tap to apply", color = Color(0xFF888A90), fontSize = 11.sp)
        }
        Row {
            listOf(theme.background, theme.surface, theme.accent, theme.outgoingBubble).forEach { value ->
                Box(Modifier.padding(start = 4.dp).size(25.dp).background(Color(value), RoundedCornerShape(8.dp)))
            }
        }
    }
}

@Composable
private fun ThemePreview(theme: LiquidTheme) {
    Column(Modifier.fillMaxWidth().background(Color(theme.background), RoundedCornerShape(16.dp)).padding(12.dp)) {
        Text(theme.name, color = Color(theme.primaryText))
        Spacer(Modifier.height(8.dp))
        Text("Telegram-style message preview", color = Color(theme.secondaryText), fontSize = 12.sp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Text("Hello!", Modifier.background(Color(theme.outgoingBubble), RoundedCornerShape(14.dp)).padding(10.dp), color = Color(theme.primaryText))
        }
        Text("Accent preview", color = Color(theme.accent), fontSize = 12.sp)
    }
}
