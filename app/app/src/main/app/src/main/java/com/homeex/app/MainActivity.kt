package com.homeex.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class ApplianceItem(
    val id: String,
    val name: String,
    val room: String,
    val icon: ImageVector,
    val isOn: Boolean
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF0F766E),
                    onPrimary = Color.White,
                    primaryContainer = Color(0xFFCCFBF1),
                    onPrimaryContainer = Color(0xFF042F2E),
                    secondary = Color(0xFF1E293B),
                    background = Color(0xFFF8FAFC),
                    surface = Color.White,
                    onSurface = Color(0xFF0F172A)
                )
            ) {
                HomeexDashboardScreen()
            }
        }
    }
}

@Composable
fun HomeexDashboardScreen() {
    var espIpAddress by remember { mutableStateOf("192.168.1.100") }
    var isConnected by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf("Demo Mode • ESP32 Not Connected") }

    var appliances by remember {
        mutableStateOf(
            listOf(
                ApplianceItem(
                    id = "living_light",
                    name = "Living Room Light",
                    room = "Relay 1 • Living Area",
                    icon = Icons.Outlined.Lightbulb,
                    isOn = false
                ),
                ApplianceItem(
                    id = "fan",
                    name = "Fan",
                    room = "Relay 2 • Speed Control",
                    icon = Icons.Outlined.Air,
                    isOn = false
                ),
                ApplianceItem(
                    id = "bedroom_light",
                    name = "Bedroom Light",
                    room = "Relay 3 • Master Room",
                    icon = Icons.Outlined.Bedtime,
                    isOn = false
                ),
                ApplianceItem(
                    id = "other_appliance",
                    name = "Other Appliance",
                    room = "Relay 4 • Auxiliary Socket",
                    icon = Icons.Outlined.Power,
                    isOn = false
                )
            )
        )
    }

    val activeCount = appliances.count { it.isOn }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "HOMEEX",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Smart Home & VC-02 Voice Control Hub",
                        fontSize = 14.sp,
                        color = Color(0xFF475569)
                    )
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ESP32 Connection",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isConnected) Color(0xFFDCFCE7) else Color(0xFFFEF3C7)
                            ) {
                                Text(
                                    text = if (isConnected) "Connected" else "Demo / Offline",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isConnected) Color(0xFF166534) else Color(0xFF92400E),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        OutlinedTextField(
                            value = espIpAddress,
                            onValueChange = { espIpAddress = it },
                            label = { Text("ESP32 IP Address") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    val cleanIp = espIpAddress.trim()
                                    if (cleanIp.isNotEmpty()) {
                                        isConnected = true
                                        statusMessage = "Demo ready for IP $cleanIp (Hardware link pending)"
                                    } else {
                                        isConnected = false
                                        statusMessage = "Please enter a valid ESP32 IP address"
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(if (isConnected) "Update IP" else "Connect")
                            }

                            if (isConnected) {
                                OutlinedButton(
                                    onClick = {
                                        isConnected = false
                                        statusMessage = "Demo Mode • ESP32 Not Connected"
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Disconnect")
                                }
                            }
                        }

                        Text(
                            text = statusMessage,
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryTile(
                        title = "Active Devices",
                        value = "$activeCount / ${appliances.size}",
                        modifier = Modifier.weight(1f)
                    )
                    SummaryTile(
                        title = "VC-02 Voice",
                        value = "Standby",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Text(
                    text = "Appliance Controls",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(appliances, key = { it.id }) { item ->
                ApplianceSwitchCard(
                    item = item,
                    onToggle = { checked ->
                        appliances = appliances.map {
                            if (it.id == item.id) it.copy(isOn = checked) else it
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun SummaryTile(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                fontSize = 12.sp,
                color = Color(0xFF64748B)
            )
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ApplianceSwitchCard(
    item: ApplianceItem,
    onToggle: (Boolean) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (item.isOn) Color(0xFFF0FDFA) else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            color = if (item.isOn) MaterialTheme.colorScheme.primaryContainer else Color(0xFFF1F5F9),
                            shape = RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.name,
                        tint = if (item.isOn) MaterialTheme.colorScheme.primary else Color(0xFF475569)
                    )
                }
                Column {
                    Text(
                        text = item.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${item.room} • ${if (item.isOn) "ON" else "OFF"}",
                        fontSize = 12.sp,
                        color = if (item.isOn) MaterialTheme.colorScheme.primary else Color(0xFF64748B)
                    )
                }
            }

            Switch(
                checked = item.isOn,
                onCheckedChange = onToggle
            )
        }
    }
}
