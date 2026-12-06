package com.nova.executor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF090B10)
private val Panel = Color(0xFF121722)
private val Accent = Color(0xFF8B5CF6)
private val Muted = Color(0xFF8992A5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NovaApp() }
    }
}

@Composable
fun NovaApp() {
    var selected by remember { mutableStateOf("Editor") }
    var code by remember {
        mutableStateOf("-- Welcome to NOVA\n-- Write and organize your Lua snippets here.\n\nprint(\"Hello, NOVA!\")")
    }
    var console by remember { mutableStateOf("NOVA is ready. This editor does not inject into or execute code inside Roblox.") }
    var scripts by remember { mutableStateOf(listOf("Welcome.lua", "Example.lua")) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Bg,
            surface = Panel,
            primary = Accent,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        Column(
            Modifier.fillMaxSize().background(Bg).padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("NOVA", color = Color.White, fontSize = 25.sp)
                    Text("SCRIPT WORKSPACE", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                }
                Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Muted)
            }
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Editor", "Scripts").forEach { tab ->
                    FilterChip(
                        selected = selected == tab,
                        onClick = { selected = tab },
                        label = { Text(tab) }
                    )
                }
            }
            Spacer(Modifier.height(14.dp))

            if (selected == "Editor") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("EDITOR", color = Muted, fontSize = 11.sp, letterSpacing = 1.5.sp,
                        modifier = Modifier.weight(1f))
                    IconButton(onClick = {
                        console = "Editor cleared."
                        code = ""
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = "Clear", tint = Muted)
                    }
                    IconButton(onClick = {
                        console = "Copy is available from the editor's text-selection menu."
                    }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = Muted)
                    }
                }
                Box(
                    Modifier.weight(1f).fillMaxWidth()
                        .background(Panel, RoundedCornerShape(14.dp)).padding(14.dp)
                ) {
                    BasicTextField(
                        value = code,
                        onValueChange = { code = it },
                        modifier = Modifier.fillMaxSize(),
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = Color(0xFFE4E7F0),
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 20.sp
                        ),
                        decorationBox = { inner ->
                            if (code.isEmpty()) Text("Write Lua snippets…", color = Muted)
                            inner()
                        }
                    )
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        console = "Preview only: ${code.lineSequence().count()} lines in editor. No Roblox injection or game execution is performed."
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("RUN PREVIEW")
                }
                Spacer(Modifier.height(12.dp))
                Text("CONSOLE", color = Muted, fontSize = 11.sp, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(6.dp))
                Text(
                    console,
                    color = Color(0xFFB8C0D4),
                    fontSize = 12.sp,
                    modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(10.dp)).padding(12.dp)
                )
            } else {
                Text("SCRIPT HUB", color = Muted, fontSize = 11.sp, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(10.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(scripts) { item ->
                        Row(
                            Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(12.dp))
                                .clickable {
                                    code = "-- $item\nprint(\"Loaded into editor\")"
                                    selected = "Editor"
                                    console = "$item opened in editor."
                                }.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Description, contentDescription = null, tint = Accent)
                            Spacer(Modifier.width(12.dp))
                            Text(item, color = Color.White)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = {
                        val name = "Snippet-${scripts.size + 1}.lua"
                        scripts = scripts + name
                        console = "$name added to the local demo list."
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("ADD DEMO SCRIPT") }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "NOVA Executor • UI prototype",
                color = Color(0xFF626B7D),
                fontSize = 10.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}
