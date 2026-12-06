
package com.nova.executor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val NovaBackground = Color(0xFF090B12)
private val NovaPanel = Color(0xFF151925)
private val NovaPurple = Color(0xFF875BFF)
private val NovaText = Color(0xFFF2F2F7)
private val NovaMuted = Color(0xFF9298AA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            NovaApp()
        }
    }
}

@Composable
fun NovaApp() {
    var selectedTab by remember { mutableStateOf("Editor") }
    var script by remember {
        mutableStateOf("-- NOVA Executor\nprint(\"Hello NOVA!\")")
    }
    var logs by remember {
        mutableStateOf(listOf("NOVA đã khởi động.", "Chưa kết nối Roblox."))
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = NovaPurple,
            background = NovaBackground,
            surface = NovaPanel,
            onPrimary = Color.White,
            onBackground = NovaText,
            onSurface = NovaText
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = NovaBackground
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                NovaHeader()

                Spacer(modifier = Modifier.height(20.dp))

                NovaNavigation(
                    selectedTab = selectedTab,
                    onSelect = { selectedTab = it }
                )

                Spacer(modifier = Modifier.height(18.dp))

                when (selectedTab) {
                    "Editor" -> EditorScreen(
                        script = script,
                        onScriptChange = { script = it },
                        onRun = {
                            logs = logs + "Đã nhận yêu cầu chạy script."
                            logs = logs + "Chế độ hiện tại: trình soạn thảo, chưa có Roblox runtime."
                            selectedTab = "Console"
                        },
                        onClear = {
                            script = ""
                        }
                    )

                    "Hub" -> HubScreen(
                        onLoadScript = {
                            script = it
                            selectedTab = "Editor"
                        }
                    )

                    "Console" -> ConsoleScreen(
                        logs = logs,
                        onClear = { logs = emptyList() }
                    )
                }
            }
        }
    }
}

@Composable
fun NovaHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "NOVA",
                color = NovaText,
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                text = "EXECUTOR",
                color = NovaPurple,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp
            )
        }

        Surface(
            color = Color(0xFF211A38),
            shape = RoundedCornerShape(20.dp)
        ) {
            Text(
                text = "NO KEY",
                color = NovaPurple,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(
                    horizontal = 14.dp,
                    vertical = 8.dp
                )
            )
        }
    }
}

@Composable
fun NovaNavigation(
    selectedTab: String,
    onSelect: (String) -> Unit
) {
    val tabs = listOf("Editor", "Hub", "Console")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                NovaPanel,
                RoundedCornerShape(14.dp)
            )
            .padding(5.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        tabs.forEach { tab ->
            val selected = selectedTab == tab

            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(
                        if (selected) NovaPurple else Color.Transparent,
                        RoundedCornerShape(10.dp)
                    )
                    .clickable { onSelect(tab) }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = tab,
                    color = if (selected) Color.White else NovaMuted,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun EditorScreen(
    script: String,
    onScriptChange: (String) -> Unit,
    onRun: () -> Unit,
    onClear: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Script Editor",
                color = NovaText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "LUA",
                color = NovaPurple,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = script,
            onValueChange = onScriptChange,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            placeholder = {
                Text(
                    "Write your Lua script here...",
                    color = NovaMuted
                )
            },
            textStyle = LocalTextStyle.current.copy(
                color = Color(0xFFB8C7FF),
                fontSize = 14.sp
            ),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NovaPurple,
                unfocusedBorderColor = Color(0xFF303648),
                cursorColor = NovaPurple,
                focusedContainerColor = NovaPanel,
                unfocusedContainerColor = NovaPanel
            )
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onClear,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Clear")
            }

            Button(
                onClick = onRun,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NovaPurple
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    "Run",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "NOVA hiện là giao diện soạn thảo. Nút Run chưa thực thi script trong Roblox.",
            color = NovaMuted,
            fontSize = 11.sp
        )
    }
}

@Composable
fun HubScreen(
    onLoadScript: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Script Hub",
            color = NovaText,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(14.dp))

        HubItem(
            title = "Hello World",
            description = "Lua example script",
            onClick = {
                onLoadScript(
                    "print(\"Hello World!\")"
                )
            }
        )

        HubItem(
            title = "Basic Variables",
            description = "Lua variables example",
            onClick = {
                onLoadScript(
                    "local name = \"NOVA\"\nlocal version = 1\nprint(name, version)"
                )
            }
        )

        HubItem(
            title = "Simple Function",
            description = "Lua function example",
            onClick = {
                onLoadScript(
                    "local function greet(name)\n    print(\"Hello \" .. name)\nend\n\ngreet(\"NOVA\")"
                )
            }
        )
    }
}

@Composable
fun HubItem(
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = NovaPanel
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    color = NovaText,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = description,
                    color = NovaMuted,
                    fontSize = 12.sp
                )
            }

            Text(
                text = "LOAD",
                color = NovaPurple,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun ConsoleScreen(
    logs: List<String>,
    onClear: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Console",
                color = NovaText,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "CLEAR",
                color = NovaPurple,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onClear() }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Color(0xFF05070C),
                    RoundedCornerShape(14.dp)
                )
                .padding(14.dp)
                .verticalScroll(rememberScrollState())
        ) {
            if (logs.isEmpty()) {
                Text(
                    text = "Console is empty.",
                    color = NovaMuted,
                    fontSize = 13.sp
                )
            }

            logs.forEach { message ->
                Text(
                    text = "> $message",
                    color = Color(0xFFB8C7FF),
                    fontSize = 12.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        }
    }
}
