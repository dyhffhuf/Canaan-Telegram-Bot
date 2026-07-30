package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BotEntity
import com.example.ui.theme.*

@Composable
fun BotItemCard(
    bot: BotEntity,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onRestart: () -> Unit,
    onViewLogs: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusColor = when (bot.status) {
        "RUNNING" -> StatusRunning
        "STOPPED" -> StatusStopped
        "BUILDING" -> StatusBuilding
        else -> StatusError
    }

    val statusText = when (bot.status) {
        "RUNNING" -> "🟢 يعمل الآن"
        "STOPPED" -> "🔴 متوقف"
        "BUILDING" -> "🟠 جارٍ التحليل والتثبيت..."
        else -> "⚠️ خطأ في التشغيل"
    }

    val langEmoji = when (bot.language) {
        "Python" -> "🐍 Python"
        "Node.js" -> "🟩 Node.js"
        "PHP" -> "🐘 PHP"
        "Go" -> "💙 Go"
        "Java" -> "☕ Java"
        "Rust" -> "🦀 Rust"
        "C#" -> "🟣 C#"
        "Ruby" -> "💎 Ruby"
        else -> "⚡ ${bot.language}"
    }

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 14.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header: Bot name & Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(statusColor, CircleShape)
                    )
                    Text(
                        text = bot.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    color = Color(0x22161C2E),
                    shape = RoundedCornerShape(8.dp),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                            listOf(statusColor.copy(alpha = 0.6f), statusColor)
                        )
                    )
                ) {
                    Text(
                        text = statusText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = statusColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    )
                }
            }

            // Info tags row: Language & File Name
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color(0x3300E5FF),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = langEmoji,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = NeonCyan,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }

                Surface(
                    color = Color(0x22FFFFFF),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "📄 ${bot.fileName}",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSecondary
                        )
                    )
                }

                if (bot.detectedDependencies.isNotBlank()) {
                    Text(
                        text = "• ${bot.detectedDependencies}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextMuted
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Metrics bar (RAM & CPU & Uptime)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0x330B0E17), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        text = "RAM: ${bot.ramUsage} MB",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (bot.ramUsage > 0) NeonCyan else TextMuted,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Text(
                        text = "CPU: ${bot.cpuUsage}%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (bot.cpuUsage > 0) NeonPurple else TextMuted,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }

                val hours = bot.uptimeSeconds / 3600
                val mins = (bot.uptimeSeconds % 3600) / 60
                val secs = bot.uptimeSeconds % 60
                val uptimeStr = String.format("%02d:%02d:%02d", hours, mins, secs)

                Text(
                    text = "وقت التشغيل: $uptimeStr",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextSecondary
                    )
                )
            }

            HorizontalDivider(color = Color(0x1AFFFFFF), thickness = 1.dp)

            // Control Buttons Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (bot.status != "RUNNING") {
                        IconButton(
                            onClick = onStart,
                            modifier = Modifier
                                .size(34.dp)
                                .background(StatusRunning.copy(alpha = 0.2f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "تشغيل",
                                tint = StatusRunning,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    } else {
                        IconButton(
                            onClick = onStop,
                            modifier = Modifier
                                .size(34.dp)
                                .background(StatusStopped.copy(alpha = 0.2f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Stop,
                                contentDescription = "إيقاف",
                                tint = StatusStopped,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = onRestart,
                        modifier = Modifier
                            .size(34.dp)
                            .background(NeonCyan.copy(alpha = 0.15f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "إعادة تشغيل",
                            tint = NeonCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = onViewLogs,
                        modifier = Modifier
                            .size(34.dp)
                            .background(NeonPurple.copy(alpha = 0.15f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ListAlt,
                            contentDescription = "السجلات",
                            tint = NeonPurple,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .size(34.dp)
                            .background(Color(0x22FFFFFF), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "تعديل",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(34.dp)
                            .background(StatusError.copy(alpha = 0.15f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "حذف",
                            tint = StatusError,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
