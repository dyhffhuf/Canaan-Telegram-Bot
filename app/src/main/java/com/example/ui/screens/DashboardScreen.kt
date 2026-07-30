package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.BotItemCard
import com.example.ui.components.DeveloperHeaderCard
import com.example.ui.components.StatMetricCard
import com.example.ui.theme.*
import com.example.ui.viewmodel.BotViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    botViewModel: BotViewModel,
    onNavigateToAddBot: () -> Unit,
    onNavigateToLogs: (Long) -> Unit,
    onNavigateToTokenInspector: () -> Unit,
    onNavigateToDeveloperInfo: () -> Unit
) {
    val bots by botViewModel.allBots.collectAsState()
    val totalCount by botViewModel.totalBotCount.collectAsState()
    val activeCount by botViewModel.activeBotCount.collectAsState()
    val notificationMsg by botViewModel.notificationMessage.collectAsState()

    var searchQuery by remember { mutableStateOf("") }

    val totalRam = remember(bots) {
        bots.filter { it.status == "RUNNING" }.sumOf { it.ramUsage }
    }
    val avgCpu = remember(bots) {
        val running = bots.filter { it.status == "RUNNING" }
        if (running.isNotEmpty()) running.map { it.cpuUsage }.average().toInt() else 0
    }

    val filteredBots = remember(bots, searchQuery) {
        if (searchQuery.isBlank()) bots
        else bots.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
            it.language.contains(searchQuery, ignoreCase = true)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "👑 لوحة التحكم - القيادة كنعان",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToTokenInspector) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "فاحص التوكن",
                            tint = NeonCyan
                        )
                    }
                    IconButton(onClick = onNavigateToDeveloperInfo) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "المطور والمعلومات",
                            tint = NeonPurple
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkBackground
                )
            )
        },
        containerColor = DarkBackground,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToAddBot,
                icon = { Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black) },
                text = {
                    Text(
                        text = "رفع بوت جديد 🚀",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    )
                },
                containerColor = NeonCyan,
                contentColor = Color.Black,
                shape = RoundedCornerShape(16.dp)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Notification Snackbar Banner if message present
            notificationMsg?.let { msg ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xDD00E5FF)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = msg,
                            color = Color.Black,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        IconButton(
                            onClick = { botViewModel.clearNotification() },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = Color.Black)
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                // Top Developer Banner Card
                item {
                    DeveloperHeaderCard()
                }

                // Stats Cards Grid
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatMetricCard(
                                title = "إجمالي البوتات",
                                value = "$totalCount",
                                icon = Icons.Default.SmartToy,
                                accentColor = NeonCyan,
                                modifier = Modifier.weight(1f)
                            )
                            StatMetricCard(
                                title = "البوتات النشطة",
                                value = "$activeCount",
                                icon = Icons.Default.PlayCircle,
                                accentColor = StatusRunning,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatMetricCard(
                                title = "استهلاك RAM",
                                value = "$totalRam MB",
                                icon = Icons.Default.Memory,
                                accentColor = NeonPurple,
                                modifier = Modifier.weight(1f)
                            )
                            StatMetricCard(
                                title = "استهلاك CPU",
                                value = "$avgCpu %",
                                icon = Icons.Default.Speed,
                                accentColor = GoldAccent,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Quick Navigation Hub Row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onNavigateToAddBot,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E2638)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.FileUpload, contentDescription = null, tint = NeonCyan)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("رفع ملف بوت", color = Color.White, fontSize = 12.sp)
                        }

                        Button(
                            onClick = onNavigateToTokenInspector,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E2638)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.VpnKey, contentDescription = null, tint = NeonPurple)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("فحص التوكن", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }

                // Search Bar & Bots Title
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "قائمة البوتات المستضافة (${filteredBots.size})",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("بحث اسم البوت، اللغة، أو التوكن...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = GlassCardBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                // Bots List items
                if (filteredBots.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0x11FFFFFF)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SmartToy,
                                    contentDescription = null,
                                    tint = TextMuted,
                                    modifier = Modifier.size(48.dp)
                                )
                                Text(
                                    text = "لا توجد بوتات مضافة حالياً",
                                    style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                                )
                                Text(
                                    text = "قم برفع ملف البوت الخاص بك (Python, Node.js, PHP...) لتشغيله مع منصة القيادة كنعان",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                                Button(
                                    onClick = onNavigateToAddBot,
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                                ) {
                                    Text("إضافة أول بوت الآن ⚡", color = Color.Black, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    items(filteredBots, key = { it.id }) { bot ->
                        BotItemCard(
                            bot = bot,
                            onStart = { botViewModel.startBot(bot.id) },
                            onStop = { botViewModel.stopBot(bot.id) },
                            onRestart = { botViewModel.restartBot(bot.id) },
                            onViewLogs = {
                                botViewModel.selectBotForLogs(bot.id)
                                onNavigateToLogs(bot.id)
                            },
                            onEdit = {
                                botViewModel.selectBotForLogs(bot.id)
                                onNavigateToAddBot()
                            },
                            onDelete = { botViewModel.deleteBot(bot.id) }
                        )
                    }
                }
            }
        }
    }
}
