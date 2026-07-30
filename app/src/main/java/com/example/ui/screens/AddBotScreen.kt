package com.example.ui.screens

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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.theme.*
import com.example.ui.viewmodel.BotViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBotScreen(
    botViewModel: BotViewModel,
    onNavigateBack: () -> Unit
) {
    var botName by remember { mutableStateOf("") }
    var botToken by remember { mutableStateOf("") }
    var uploadTypeIndex by remember { mutableStateOf(0) } // 0: Direct File, 1: ZIP Archive, 2: GitHub, 3: Direct Code
    var fileName by remember { mutableStateOf("main.py") }
    var repoUrl by remember { mutableStateOf("") }
    var envVars by remember { mutableStateOf("{\n  \"MODE\": \"production\"\n}") }
    var autoRestart by remember { mutableStateOf(true) }

    var scriptCode by remember {
        mutableStateOf(
            """
import telebot

# تم إعداد البوت عبر منصة القيادة كنعان
bot = telebot.TeleBot("YOUR_BOT_TOKEN")

@bot.message_handler(commands=['start'])
def send_welcome(message):
    bot.reply_to(message, "👑 مرحباً بك! البوت يعمل بنجاح على سيرفرات القيادة كنعان!\nقناة التيليجرام: https://t.me/O_opl")

bot.infinity_polling()
            """.trimIndent()
        )
    }

    val isValidating by botViewModel.isValidatingToken.collectAsState()
    val tokenUserResult by botViewModel.tokenValidationResult.collectAsState()

    val detectedLang = remember(fileName, scriptCode) {
        val ext = fileName.substringAfterLast('.', "").lowercase()
        when {
            ext == "py" || scriptCode.contains("import telebot") || scriptCode.contains("telegram") -> "Python"
            ext == "js" || ext == "ts" || scriptCode.contains("require(") -> "Node.js"
            ext == "php" || scriptCode.contains("<?php") -> "PHP"
            ext == "go" || scriptCode.contains("package main") -> "Go"
            ext == "java" || scriptCode.contains("public class") -> "Java"
            ext == "rs" || scriptCode.contains("fn main()") -> "Rust"
            ext == "cs" -> "C#"
            ext == "rb" -> "Ruby"
            else -> "Python"
        }
    }

    val uploadModes = listOf("📄 ملف مباشر", "📦 أرشيف ZIP/RAR", "🔗 GitHub Repo", "✏️ كود مباشر")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "رفع وتشغيل بوت جديد",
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
            // Upload Method Selector
            ScrollableTabRow(
                selectedTabIndex = uploadTypeIndex,
                containerColor = DarkSurface,
                contentColor = NeonCyan,
                edgePadding = 0.dp
            ) {
                uploadModes.forEachIndexed { index, title ->
                    Tab(
                        selected = uploadTypeIndex == index,
                        onClick = {
                            uploadTypeIndex = index
                            if (index == 0) fileName = "main.py"
                            if (index == 1) fileName = "bot_archive.zip"
                        },
                        text = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (uploadTypeIndex == index) FontWeight.Bold else FontWeight.Normal
                                )
                            )
                        }
                    )
                }
            }

            // Telegram Token Card with Live API Validation
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "🔑 توكن البوت (Telegram Bot Token)",
                        style = MaterialTheme.typography.titleSmall.copy(color = Color.White, fontWeight = FontWeight.Bold)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = botToken,
                            onValueChange = { botToken = it },
                            placeholder = { Text("مثال: 123456789:ABCdefGHI...") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = GlassCardBorder,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            singleLine = true
                        )

                        Button(
                            onClick = { botViewModel.validateToken(botToken) },
                            enabled = botToken.isNotBlank() && !isValidating,
                            colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            if (isValidating) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White)
                            } else {
                                Text("فحص live", color = Color.White, fontSize = 12.sp)
                            }
                        }
                    }

                    tokenUserResult?.let { botUser ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0x3300E676)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = StatusRunning)
                                Column {
                                    Text(
                                        text = "البوت: ${botUser.firstName} (@${botUser.username ?: "بدون يوزر"})",
                                        style = MaterialTheme.typography.labelMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "معرف البوت ID: ${botUser.id}",
                                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bot Details Form Card
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "📝 تفاصيل البوت وملف التشغيل",
                        style = MaterialTheme.typography.titleSmall.copy(color = Color.White, fontWeight = FontWeight.Bold)
                    )

                    OutlinedTextField(
                        value = botName,
                        onValueChange = { botName = it },
                        label = { Text("اسم البوت") },
                        placeholder = { Text("مثال: بوت حماية المجموعات") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = GlassCardBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = fileName,
                        onValueChange = { fileName = it },
                        label = { Text("اسم ملف التشغيل الرئيسي (Entry File)") },
                        placeholder = { Text("main.py أو index.js أو bot.php أو main.go") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = GlassCardBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true
                    )

                    if (uploadTypeIndex == 2) {
                        OutlinedTextField(
                            value = repoUrl,
                            onValueChange = { repoUrl = it },
                            label = { Text("رابط مستودع GitHub") },
                            placeholder = { Text("https://github.com/username/telegram-bot") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = GlassCardBorder,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            singleLine = true
                        )
                    }

                    // Smart Language Auto-Detect Badge
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0x33161C2E)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "🧠 الذكاء التلقائي (Auto-Detect)",
                                    style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary)
                                )
                                Text(
                                    text = "اللغة المكتشفة: $detectedLang",
                                    style = MaterialTheme.typography.titleSmall.copy(color = NeonCyan, fontWeight = FontWeight.Bold)
                                )
                            }

                            Surface(
                                color = Color(0x3300E5FF),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Text(
                                    text = "تثبيت المكتبات تلقائياً ✅",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(color = NeonCyan)
                                )
                            }
                        }
                    }

                    // Code Editor / Script Viewer
                    Text(
                        text = "💻 محرر كود البوت والـ Script",
                        style = MaterialTheme.typography.labelLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)
                    )

                    // Quick Template snippets buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AssistChip(
                            onClick = {
                                fileName = "main.py"
                                scriptCode = "import telebot\nbot = telebot.TeleBot(\"$botToken\")\n\n@bot.message_handler(commands=['start'])\ndef start(m):\n    bot.reply_to(m, 'مرحباً بك من القيادة كنعان!')\n\nbot.infinity_polling()"
                            },
                            label = { Text("قالب Python 🐍", fontSize = 11.sp) }
                        )
                        AssistChip(
                            onClick = {
                                fileName = "index.js"
                                scriptCode = "const { Telegraf } = require('telegraf');\nconst bot = new Telegraf(process.env.BOT_TOKEN || '$botToken');\nbot.start((ctx) => ctx.reply('مرحباً بك من القيادة كنعان!'));\nbot.launch();"
                            },
                            label = { Text("قالب Node.js 🟩", fontSize = 11.sp) }
                        )
                        AssistChip(
                            onClick = {
                                fileName = "bot.php"
                                scriptCode = "<?php\n// القيادة كنعان PHP Telegram Bot\n\$token = \"$botToken\";\n\$api = \"https://api.telegram.org/bot\" . \$token;\necho \"Bot Server Ready\";"
                            },
                            label = { Text("قالب PHP 🐘", fontSize = 11.sp) }
                        )
                    }

                    OutlinedTextField(
                        value = scriptCode,
                        onValueChange = { scriptCode = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        textStyle = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFF80D8FF)
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = GlassCardBorder,
                            focusedContainerColor = Color(0xFF070A10),
                            unfocusedContainerColor = Color(0xFF070A10)
                        )
                    )

                    // Environment variables
                    OutlinedTextField(
                        value = envVars,
                        onValueChange = { envVars = it },
                        label = { Text("متغيرات البيئة Environment Variables (JSON)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(90.dp),
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = GlassCardBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    // Auto restart toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "إعادة التشغيل التلقائي عند التوقف (Auto-Restart)",
                                style = MaterialTheme.typography.bodyMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "يقوم النظام بمراقبة البوت وإعادة تشغيله في حال حدوث خطأ",
                                style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                            )
                        }
                        Switch(
                            checked = autoRestart,
                            onCheckedChange = { autoRestart = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.Black,
                                checkedTrackColor = NeonCyan
                            )
                        )
                    }
                }
            }

            // Submit Button
            Button(
                onClick = {
                    botViewModel.addBot(
                        name = botName,
                        token = botToken,
                        scriptCode = scriptCode,
                        fileName = fileName,
                        repoUrl = repoUrl,
                        autoRestart = autoRestart,
                        envVars = envVars
                    )
                    onNavigateBack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.RocketLaunch, contentDescription = null, tint = Color.Black)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "رفع وتشغيل البوت فوراً 🚀",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
