package com.gromow.vpn

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.security.crypto.MasterKey

private data class GTheme(val title: String, val bg: Color, val panel: Color, val accent: Color, val fg: Color)
private val themes = listOf(
    GTheme("Tokyo Ghoul", Color(0xFF09090C), Color(0xFF19191F), Color(0xFFE32636), Color(0xFFF4F0F0)),
    GTheme("Cyberpunk", Color(0xFF090817), Color(0xFF1A1730), Color(0xFFB45CFF), Color(0xFFF4F0FF)),
    GTheme("Minimal", Color(0xFF101114), Color(0xFF202226), Color(0xFFB7B7C2), Color(0xFFF5F5F5)),
    GTheme("White Ghoul", Color(0xFFF0F0F2), Color(0xFFFFFFFF), Color(0xFFB51E32), Color(0xFF17171B))
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = ProfileStore(this)
        setContent { GromowApp(store) }
    }
}

@Composable
private fun GromowApp(store: ProfileStore) {
    var profiles by remember { mutableStateOf(store.load()) }
    var selected by remember { mutableStateOf(profiles.firstOrNull()?.id) }
    var themeName by remember { mutableStateOf(store.getString("theme", "Tokyo Ghoul")) }
    var backgroundUri by remember { mutableStateOf(store.getString("background", "")) }
    var showImport by remember { mutableStateOf(false) }
    var showThemes by remember { mutableStateOf(false) }
    var link by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf("Движок не подключён") }
    val context = LocalContext.current
    val theme = themes.firstOrNull { it.title == themeName } ?: themes[0]
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            backgroundUri = uri.toString()
            store.putString("background", backgroundUri)
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = theme.bg, surface = theme.panel, primary = theme.accent,
        onBackground = theme.fg, onSurface = theme.fg, onPrimary = Color.White
    )) {
        Surface(Modifier.fillMaxSize(), color = theme.bg) {
            Column(Modifier.fillMaxSize().padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("GROMOW", fontSize = 29.sp, fontWeight = FontWeight.Black, color = theme.fg, letterSpacing = 3.sp)
                        Text("V P N  /  ANDROID CLIENT", fontSize = 10.sp, color = theme.accent, letterSpacing = 2.sp)
                    }
                    IconButton(onClick = { showThemes = true }) { Icon(Icons.Default.Palette, "Темы", tint = theme.accent) }
                    IconButton(onClick = { imagePicker.launch(arrayOf("image/*")) }) { Icon(Icons.Default.Settings, "Фон", tint = theme.fg) }
                }
                Spacer(Modifier.height(28.dp))
                Card(colors = CardDefaults.cardColors(containerColor = theme.panel), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("ТЕКУЩЕЕ ПОДКЛЮЧЕНИЕ", color = theme.accent, fontSize = 11.sp, letterSpacing = 1.5.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(profiles.firstOrNull { it.id == selected }?.name ?: "Сервер не выбран",
                            color = theme.fg, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(18.dp))
                        Button(onClick = { status = "Подключение станет доступно после интеграции libbox" },
                            enabled = false,
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = theme.accent)) {
                            Text("ПОДКЛЮЧИТЬСЯ", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(status, color = theme.accent, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(24.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("МОИ СЕРВЕРЫ", modifier = Modifier.weight(1f), color = theme.fg, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    FilledTonalButton(onClick = { showImport = true }) {
                        Icon(Icons.Default.Add, null); Spacer(Modifier.width(5.dp)); Text("Добавить")
                    }
                }
                Spacer(Modifier.height(10.dp))
                if (profiles.isEmpty()) {
                    Text("Добавь VLESS / VMess / Trojan или другую поддерживаемую ссылку.", color = theme.fg.copy(alpha = .65f), fontSize = 13.sp)
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(profiles, key = { it.id }) { profile ->
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { selected = profile.id },
                                colors = CardDefaults.cardColors(containerColor = if (selected == profile.id) theme.accent.copy(alpha = .18f) else theme.panel)
                            ) {
                                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(profile.name, color = theme.fg, fontWeight = FontWeight.SemiBold)
                                        Text(profile.protocol, color = theme.accent, fontSize = 11.sp)
                                    }
                                    RadioButton(selected == profile.id, onClick = { selected = profile.id })
                                    IconButton(onClick = {
                                        profiles = profiles.filterNot { it.id == profile.id }
                                        if (selected == profile.id) selected = profiles.firstOrNull()?.id
                                        store.save(profiles)
                                    }) { Icon(Icons.Default.Delete, null, tint = theme.fg.copy(alpha = .7f)) }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                Text("GROMOW VPN • BUILD 0.1.0", modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = theme.fg.copy(alpha = .4f), fontSize = 10.sp, letterSpacing = 1.sp)
            }
        }
    }

    if (showImport) {
        AlertDialog(
            onDismissRequest = { showImport = false; error = null },
            title = { Text("Добавить конфигурацию") },
            text = {
                Column {
                    OutlinedTextField(value = link, onValueChange = { link = it; error = null },
                        label = { Text("VPN-ссылка или URI") }, minLines = 3)
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
                    Text("Вставь ссылку, которую выдал VPN-провайдер. Не отправляй её посторонним.",
                        fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .6f))
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val result = ProfileParser.parse(link)
                    result.onSuccess { profile ->
                        profiles = profiles + profile
                        store.save(profiles)
                        selected = profile.id
                        link = ""; error = null; showImport = false
                    }.onFailure { error = it.message ?: "Не удалось распознать ссылку" }
                }) { Text("Сохранить") }
            },
            dismissButton = { TextButton(onClick = { showImport = false; error = null }) { Text("Отмена") }
            }
        )
    }
    if (showThemes) {
        AlertDialog(
            onDismissRequest = { showThemes = false },
            title = { Text("Выбрать тему") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    themes.forEach { item ->
                        Row(Modifier.fillMaxWidth().clickable {
                            themeName = item.title; store.putString("theme", themeName); showThemes = false
                        }.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(22.dp).background(item.accent, RoundedCornerShape(6.dp)))
                            Spacer(Modifier.width(12.dp))
                            Text(item.title, modifier = Modifier.weight(1f))
                            if (themeName == item.title) Text("✓", color = item.accent)
                        }
                    }
                    TextButton(onClick = { imagePicker.launch(arrayOf("image/*")); showThemes = false }) {
                        Text("Загрузить свой фон")
                    }
                    if (backgroundUri.isNotBlank()) Text("Собственный фон выбран", fontSize = 11.sp)
                }
            },
            confirmButton = { TextButton(onClick = { showThemes = false }) { Text("Готово") } }
        )
    }
}
