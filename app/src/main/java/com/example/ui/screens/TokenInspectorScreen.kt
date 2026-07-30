package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.theme.*
import com.example.ui.viewmodel.BotViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TokenInspectorScreen(
    botViewModel: BotViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    var tokenInput by remember { mutableStateOf("") }
    val isValidating by botViewModel.isValidatingToken.collectAsState()
    val tokenUserResult by botViewModel.tokenValidationResult.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "🔍 فاحص توكنات البوتات المباشر",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        },
        containerColor = DarkBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "التحقق من صحة التوكن وجلب معلومات البوت من سيرفرات Telegram مباشرة",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                    )

                    OutlinedTextField(
                        value = tokenInput,
                        onValueChange = { tokenInput = it },
                        label = { Text("أدخل توكن البوت كامل") },
                        placeholder = { Text("123456789:ABCdefGHIjklm...") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = GlassCardBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true
                    )

                    Button(
                        onClick = { botViewModel.validateToken(tokenInput) },
                        enabled = tokenInput.isNotBlank() && !isValidating,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        if (isValidating) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.Black)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("جاري فحص الاتصال بـ Telegram API...", color = Color.Black, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.VpnKey, contentDescription = null, tint = Color.Black)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("فحص التوكن الآن ⚡", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            tokenUserResult?.let { botUser ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    glowGradient = true
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "✅ التوكن صحيح وشغال!",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = StatusRunning,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Surface(
                                color = Color(0x3300E676),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "Bot verified",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(color = StatusRunning)
                                )
                            }
                        }

                        HorizontalDivider(color = Color(0x22FFFFFF))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("اسم البوت:", style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
                            Text(botUser.firstName, style = MaterialTheme.typography.bodyMedium.copy(color = Color.White, fontWeight = FontWeight.Bold))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("يوزر البوت:", style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
                            Text("@${botUser.username ?: "لا يوجد"}", style = MaterialTheme.typography.bodyMedium.copy(color = NeonCyan, fontWeight = FontWeight.Bold))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("معرف البوت ID:", style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
                            Text("${botUser.id}", style = MaterialTheme.typography.bodyMedium.copy(color = Color.White))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("الانضمام للمجموعات:", style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
                            Text(if (botUser.canJoinGroups == true) "مسموح ✅" else "معطل ❌", style = MaterialTheme.typography.bodyMedium.copy(color = Color.White))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("قراءة جميع الرسائل:", style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
                            Text(if (botUser.canReadAllGroupMessages == true) "مسموح ✅" else "المسؤولون فقط ⚠️", style = MaterialTheme.typography.bodyMedium.copy(color = Color.White))
                        }

                        botUser.username?.let { username ->
                            Button(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/$username"))
                                    context.startActivity(intent)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0088CC)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Send, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("فتح البوت في تطبيق Telegram", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
