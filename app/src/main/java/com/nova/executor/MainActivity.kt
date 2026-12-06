
package com.nova.executor

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var status by remember {
                mutableStateOf("Ready")
            }

            val purple = Color(0xFF875BFF)

            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = purple,
                    background = Color(0xFF090B12),
                    surface = Color(0xFF151925)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF090B12))
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(Modifier.height(35.dp))

                    Text(
                        "NOVA",
                        color = Color.White,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Text(
                        "EXECUTOR",
                        color = purple,
                        fontSize = 12.sp,
                        letterSpacing = 4.sp
                    )

                    Spacer(Modifier.height(45.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF151925)
                        ),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Text(
                                "Connection",
                                color = Color.White,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(Modifier.height(12.dp))

                            Text(
                                status,
                                color = Color(0xFFB6A4FF),
                                fontSize = 14.sp
                            )

                            Spacer(Modifier.height(20.dp))

                            Button(
                                onClick = {
                                    if (!Settings.canDrawOverlays(this@MainActivity)) {
                                        status = "Please allow NOVA to display over other apps."

                                        val intent = Intent(
                                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                            Uri.parse("package:$packageName")
                                        )
                                        startActivity(intent)
                                    } else {
                                        val robloxIntent =
                                            packageManager.getLaunchIntentForPackage(
                                                "com.roblox.client"
                                            )

                                        if (robloxIntent == null) {
                                            status = "Roblox is not installed."
                                        } else {
                                            try {
                                                startService(
                                                    Intent(
                                                        this@MainActivity,
                                                        FloatingCodeService::class.java
                                                    )
                                                )

                                                status = "Overlay opened. Roblox is launching."

                                                startActivity(robloxIntent)
                                            } catch (e: Exception) {
                                                status = "Could not open overlay: ${e.message}"
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = purple
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    "ATTACH",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }

                            Spacer(Modifier.height(12.dp))

                            Text(
                                "First use: allow Display over other apps in Android settings, then tap ATTACH again.",
                                color = Color.Gray,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(22.dp))

                    Text(
                        "NOVA CODE EDITOR",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        "The floating editor lets you type and copy Lua code. It does not inject or execute code inside Roblox.",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
