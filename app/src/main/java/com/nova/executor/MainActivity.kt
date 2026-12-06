
package com.nova.executor

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import org.luaj.vm2.Globals
import org.luaj.vm2.LuaValue
import org.luaj.vm2.Varargs
import org.luaj.vm2.lib.VarArgFunction
import org.luaj.vm2.lib.jse.JsePlatform

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            NovaApp(
                onAttach = { attachRoblox() }
            )
        }
    }

    private fun attachRoblox() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
            return
        }

        try {
            startService(
                Intent(this, FloatingCodeService::class.java)
            )

            val robloxIntent =
                packageManager.getLaunchIntentForPackage("com.roblox.client")

            if (robloxIntent != null) {
                startActivity(robloxIntent)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

private val purple = Color(0xFF875BFF)
private val panel = Color(0xFF151925)
private val background = Color(0xFF090B12)

@Composable
fun NovaApp(onAttach: () -> Unit) {
    var script by remember {
        mutableStateOf(
            """
            print("Hello NOVA!")
            local a = 10
            local b = 20
            print("Result:", a + b)
            """.trimIndent()
        )
    }

    var console by remember {
        mutableStateOf("NOVA Lua Runtime ready.")
    }

    var running by remember {
        mutableStateOf(false)
    }

    val mainHandler = remember {
        Handler(Looper.getMainLooper())
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = purple,
            background = background,
            surface = panel
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(background)
                .padding(16.dp)
        ) {
            Text(
                "NOVA",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                "LUA RUNTIME",
                color = purple,
                fontSize = 11.sp
            )

            Spacer(Modifier.height(14.dp))

            Button(
                onClick = onAttach,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = purple
                )
            ) {
                Text("ATTACH TO ROBLOX")
            }

            Spacer(Modifier.height(16.dp))

            Text(
                "SCRIPT EDITOR",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = script,
                onValueChange = { script = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                textStyle = LocalTextStyle.current.copy(
                    color = Color(0xFFB8C7FF),
                    fontSize = 13.sp
                ),
                placeholder = {
                    Text("Enter Lua code...")
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = purple,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedContainerColor = panel,
                    unfocusedContainerColor = panel,
                    cursorColor = purple
                )
            )

            Spacer(Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        if (!running) {
                            running = true
                            console = "Running Lua script..."

                            val scriptToRun = script

                            Thread {
                                val output = mutableListOf<String>()

                                try {
                                    val globals: Globals =
                                        JsePlatform.standardGlobals()

                                    globals.set(
                                        "print",
                                        object : VarArgFunction() {
                                            override fun invoke(
                                                args: Varargs
                                            ): Varargs {
                                                val line = (1..args.narg())
                                                    .joinToString("\t") {
                                                        args.arg(it).tojstring()
                                                    }

                                                synchronized(output) {
                                                    output.add(line)
                                                }

                                                return LuaValue.NONE
                                            }
                                        }
                                    )

                                    globals.load(
                                        scriptToRun,
                                        "NOVA Script"
                                    ).call()

                                    synchronized(output) {
                                        output.add("Execution completed.")
                                    }
                                } catch (e: Exception) {
                                    synchronized(output) {
                                        output.add(
                                            "ERROR: ${e.message ?: e.javaClass.simpleName}"
                                        )
                                    }
                                } finally {
                                    val result = synchronized(output) {
                                        output.joinToString("\n")
                                    }

                                    mainHandler.post {
                                        console = result.ifBlank {
                                            "Execution completed. No output."
                                        }
                                        running = false
                                    }
                                }
                            }.start()
                        }
                    },
                    modifier = Modifier.weight(1f),
                    enabled = !running,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = purple
                    )
                ) {
                    Text(if (running) "RUNNING..." else "RUN")
                }

                OutlinedButton(
                    onClick = { script = "" },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("CLEAR")
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                "CONSOLE",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .background(
                        Color(0xFF05070C),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(12.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    console,
                    color = Color(0xFFB8C7FF),
                    fontSize = 12.sp
                )
            }
        }
    }
}
