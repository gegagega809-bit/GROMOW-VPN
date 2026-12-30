
package com.gromow.vpn

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class GTheme(
    val name: String,
    val bg: Color,
    val panel: Color,
    val accent: Color,
    val text: Color
)

private val gThemes = listOf(
    GTheme("Tokyo Ghoul", Color(0xFF080809), Color(0xFF171719), Color(0xFFE50925), Color.White),
    GTheme("Blood Moon", Color(0xFF160707), Color(0xFF281010), Color(0xFFFF3030), Color.White),
    GTheme("Cyberpunk", Color(0xFF090817), Color(0xFF19152B), Color(0xFFB45CFF), Color.White),
    GTheme("Minimal", Color(0xFF101114), Color(0xFF202226), Color(0xFFB7B7C2), Color.White),
    GTheme("White Ghoul", Color(0xFFF0F0F2), Color.White, Color(0xFFB51E32), Color(0xFF17171B))
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = ProfileStore(this)
        setContent {
            GromowApp(store)
        }
    }
}

@Composable
private fun GromowApp(store: ProfileStore) {
    var profiles by remember { mutableStateOf(store.load()) }
    var selected by remember { mutableStateOf(profiles.firstOrNull()?.id) }
    var themeName by remember {
        mutableStateOf(store.getString("theme", "Tokyo Ghoul"))
    }
    var link by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var showImport by remember { mutableStateOf(false) }
    var showThemes by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val theme = gThemes.firstOrNull { it.name == themeName } ?: gThemes[0]

    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            store.putString("background", uri.toString())
        }
    }

    MaterialTheme(
        colorScheme = if (theme.name == "White Ghoul") lightColorScheme(
            primary = theme.accent,
            background = theme.bg,
            surface = theme.panel
        ) else darkColorScheme(
            primary = theme.accent,
            background = theme.bg,
            surface = theme.panel
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(theme.bg)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "GROMOW",
                            fontSize = 31.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 4.sp,
                            color = theme.text
                        )
                        Text(
                            "暗黒  /  VPN SYSTEM",
                            fontSize = 10.sp,
                            letterSpacing = 3.sp,
                            color = theme.accent
                        )
                    }

                    IconButton(onClick = { showThemes = true }) {
                        Icon(Icons.Default.Palette, "Темы", tint = theme.accent)
                    }

                    IconButton(onClick = { showSettings = true }) {
                        Icon(Icons.Default.Settings, "Настройки", tint = theme.text)
                    }
                }

                Spacer(Modifier.height(25.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(theme.panel)
                        .border(1.dp, theme.accent.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
                        .padding(22.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "PRIVATE CONNECTION",
                            color = theme.accent,
                            fontSize = 11.sp,
                            letterSpacing = 3.sp
                        )

                        Spacer(Modifier.height(18.dp))

                        Box(
                            modifier = Modifier
                                .size(116.dp)
                                .border(2.dp, theme.accent, CircleShape)
                                .padding(9.dp)
                                .border(1.dp, theme.accent.copy(alpha = 0.35f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "G",
                                color = theme.accent,
                                fontSize = 65.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        Spacer(Modifier.height(18.dp))

                        Text(
                            "DISCONNECTED",
                            color = theme.accent,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            "VPN ENGINE NOT CONNECTED",
                            color = theme.text.copy(alpha = 0.5f),
                            fontSize = 10.sp,
                            letterSpacing = 1.sp
                        )

                        Spacer(Modifier.height(18.dp))

                        Button(
                            onClick = {},
                            enabled = false,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                disabledContainerColor = theme.accent.copy(alpha = 0.35f)
                            )
                        ) {
                            Text(
                                "CONNECT",
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 3.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(25.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "MY SERVERS",
                            color = theme.text,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        Text(
                            "${profiles.size} SAVED PROFILES",
                            color = theme.text.copy(alpha = 0.45f),
                            fontSize = 10.sp
                        )
                    }

                    FilledTonalButton(
                        onClick = { showImport = true },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = theme.accent,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Add, null)
                        Spacer(Modifier.width(5.dp))
                        Text("ADD")
                    }
                }

                Spacer(Modifier.height(13.dp))

                if (profiles.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(theme.panel)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("◈", fontSize = 35.sp, color = theme.accent)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "NO SERVERS FOUND",
                                color = theme.text,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Добавь свою VPN-конфигурацию",
                                color = theme.text.copy(alpha = 0.5f),
                                fontSize = 12.sp
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(profiles, key = { it.id }) { profile ->
                            val isSelected = selected == profile.id

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(15.dp))
                                    .background(
                                        if (isSelected) theme.accent.copy(alpha = 0.16f)
                                        else theme.panel
                                    )
                                    .border(
                                        1.dp,
                                        if (isSelected) theme.accent
                                        else theme.text.copy(alpha = 0.08f),
                                        RoundedCornerShape(15.dp)
                                    )
                                    .clickable { selected = profile.id }
                                    .padding(15.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(theme.accent.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("◈", color = theme.accent, fontSize = 22.sp)
                                }

                                Spacer(Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        profile.name,
                                        color = theme.text,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        profile.protocol,
                                        color = theme.accent,
                                        fontSize = 11.sp
                                    )
                                    if (isSelected) {
                                        Text(
                                            "SELECTED SERVER",
                                            color = theme.accent,
                                            fontSize = 9.sp
                                        )
                                    }
                                }

                                IconButton(onClick = {
                                    profiles = profiles.filterNot { it.id == profile.id }
                                    if (selected == profile.id) {
                                        selected = profiles.firstOrNull()?.id
                                    }
                                    store.save(profiles)
                                }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        "Удалить",
                                        tint = theme.text.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(15.dp))

                Text(
                    "GROMOW VPN  •  VERSION 1.0",
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = theme.text.copy(alpha = 0.35f),
                    fontSize = 10.sp,
                    letterSpacing = 2.sp
                )
            }
        }
    }

    if (showImport) {
        AlertDialog(
            onDismissRequest = {
                showImport = false
                error = null
            },
            title = { Text("Добавить сервер") },
            text = {
                Column {
                    OutlinedTextField(
                        value = link,
                        onValueChange = {
                            link = it
                            error = null
                        },
                        label = { Text("VPN-ссылка") },
                        placeholder = { Text("vless://...") },
                        minLines = 3
                    )
                    error?.let {
                        Text(
                            it,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Ссылка обрабатывается локально. Не отправляй её посторонним.",
                        fontSize = 11.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val result = ProfileParser.parse(link.trim())
                    result.onSuccess { profile ->
                        profiles = profiles + profile
                        store.save(profiles)
                        selected = profile.id
                        link = ""
                        error = null
                        showImport = false
                    }.onFailure {
                        error = it.message ?: "Не удалось распознать ссылку"
                    }
                }) {
                    Text("СОХРАНИТЬ")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showImport = false
                    error = null
                }) {
                    Text("ОТМЕНА")
                }
            }
        )
    }

    if (showThemes) {
        AlertDialog(
            onDismissRequest = { showThemes = false },
            title = { Text("ВЫБЕРИ СВОЙ СТИЛЬ") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    gThemes.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    themeName = item.name
                                    store.putString("theme", themeName)
                                    showThemes = false
                                }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier
                                    .size(25.dp)
                                    .clip(CircleShape)
                                    .background(item.accent)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(item.name, modifier = Modifier.weight(1f))
                            if (themeName == item.name) {
                                Text("✓", color = item.accent)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemes = false }) {
                    Text("ГОТОВО")
                }
            }
        )
    }

    if (showSettings) {
        AlertDialog(
            onDismissRequest = { showSettings = false },
            title = { Text("НАСТРОЙКИ") },
            text = {
                Column {
                    Text("GROMOW VPN")
                    Spacer(Modifier.height(8.dp))
                    Text("Версия интерфейса: 1.0")
                    Spacer(Modifier.height(8.dp))
                    Text("VPN-движок пока не подключён.")
                    Spacer(Modifier.height(12.dp))
                    TextButton(onClick = {
                        imagePicker.launch(arrayOf("image/*"))
                        showSettings = false
                    }) {
                        Text("ВЫБРАТЬ ИЗОБРАЖЕНИЕ")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSettings = false }) {
                    Text("ЗАКРЫТЬ")
                }
            }
        )
    }
}
