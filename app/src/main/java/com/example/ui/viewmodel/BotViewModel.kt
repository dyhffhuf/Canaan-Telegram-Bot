package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.BotEntity
import com.example.data.local.BotLogEntity
import com.example.data.remote.TelegramUserResult
import com.example.data.repository.BotRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BotViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val repository = BotRepository(db.botDao(), db.logDao())

    val allBots: StateFlow<List<BotEntity>> = repository.allBots
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalBotCount: StateFlow<Int> = repository.botCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val activeBotCount: StateFlow<Int> = repository.activeBotCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val notificationMessage = MutableStateFlow<String?>(null)
    val tokenValidationResult = MutableStateFlow<TelegramUserResult?>(null)
    val isValidatingToken = MutableStateFlow(false)

    val selectedBotLogs = MutableStateFlow<List<BotLogEntity>>(emptyList())
    val selectedBotId = MutableStateFlow<Long?>(null)

    init {
        // Seed a sample bot if list is empty for initial user delight
        viewModelScope.launch {
            repository.allBots.collect { list ->
                if (list.isEmpty()) {
                    seedDefaultBots()
                }
            }
        }
    }

    private suspend fun seedDefaultBots() {
        val sampleBot1 = BotEntity(
            name = "بوت القيادة الخدمي الشامل",
            botToken = "7189391023:AAHk9x1K8Nq-m092xK8Lk3j91_k8q1",
            language = "Python",
            status = "RUNNING",
            cpuUsage = 4,
            ramUsage = 64,
            uptimeSeconds = 3450,
            fileName = "main.py",
            scriptCode = """
import telebot

bot = telebot.TeleBot("YOUR_BOT_TOKEN")

@bot.message_handler(commands=['start', 'help'])
def send_welcome(message):
    bot.reply_to(message, "مرحباً بك في بوت القيادة كنعان الرسمية!")

bot.infinity_polling()
            """.trimIndent(),
            detectedDependencies = "pyTelegramBotAPI, requests",
            envVars = "{\"PORT\": \"8080\", \"MODE\": \"PROD\"}"
        )

        val sampleBot2 = BotEntity(
            name = "بوت صانع البوتات الذكي (Node.js)",
            botToken = "6548910293:AAGk9z0P1Nm-v762mL9Qk1j82_p1q2",
            language = "Node.js",
            status = "STOPPED",
            cpuUsage = 0,
            ramUsage = 0,
            uptimeSeconds = 0,
            fileName = "index.js",
            scriptCode = """
const { Telegraf } = require('telegraf');
const bot = new Telegraf(process.env.BOT_TOKEN);

bot.start((ctx) => ctx.reply('👑 مرحباً بك في منصب الاستضافة القيادة كنعان'));
bot.help((ctx) => ctx.reply('قناة التيلجرام: https://t.me/O_opl'));
bot.launch();
            """.trimIndent(),
            detectedDependencies = "telegraf, dotenv",
            envVars = "{\"NODE_ENV\": \"production\"}"
        )

        val id1 = repository.insertBot(sampleBot1)
        repository.insertBot(sampleBot2)
        repository.addLog(id1, "SUCCESS", "تم بدء الخدمة الافتراضية بنجاح على منصة القيادة كنعان")
    }

    fun selectBotForLogs(botId: Long) {
        selectedBotId.value = botId
        viewModelScope.launch {
            repository.getLogsForBot(botId).collect { logs ->
                selectedBotLogs.value = logs
            }
        }
    }

    fun addBot(
        name: String,
        token: String,
        scriptCode: String,
        fileName: String,
        repoUrl: String,
        autoRestart: Boolean,
        envVars: String
    ) {
        viewModelScope.launch {
            val detectedLang = repository.detectLanguage(fileName, scriptCode)
            val detectedDeps = repository.detectDependencies(scriptCode, detectedLang)

            val newBot = BotEntity(
                name = name.ifBlank { "بوت كنعان #${System.currentTimeMillis() % 1000}" },
                botToken = token,
                language = detectedLang,
                status = "STOPPED",
                scriptCode = scriptCode,
                fileName = fileName.ifBlank { "main.py" },
                repoUrl = repoUrl,
                autoRestart = autoRestart,
                detectedDependencies = detectedDeps,
                envVars = envVars.ifBlank { "{}" }
            )

            val id = repository.insertBot(newBot)
            notificationMessage.value = "تم إضافة البوت وتجهيز الحزم تلقائياً ($detectedLang) 🎉"

            // Auto start if token is present
            if (token.isNotBlank()) {
                repository.startBot(id, viewModelScope)
            }
        }
    }

    fun updateBotConfig(bot: BotEntity) {
        viewModelScope.launch {
            repository.updateBot(bot)
            notificationMessage.value = "تم حفظ تعديلات البوت بنجاح"
        }
    }

    fun startBot(botId: Long) {
        viewModelScope.launch {
            repository.startBot(botId, viewModelScope)
            notificationMessage.value = "جاري تشغيل البوت وإعداد البيئة المعزولة..."
        }
    }

    fun stopBot(botId: Long) {
        viewModelScope.launch {
            repository.stopBot(botId)
            notificationMessage.value = "تم إيقاف تشغيل البوت"
        }
    }

    fun restartBot(botId: Long) {
        viewModelScope.launch {
            repository.restartBot(botId, viewModelScope)
            notificationMessage.value = "جاري إعادة تشغيل البوت وتحديث الاتصال..."
        }
    }

    fun deleteBot(botId: Long) {
        viewModelScope.launch {
            repository.deleteBot(botId)
            notificationMessage.value = "تم حذف البوت والسجلات التابعة له"
        }
    }

    fun validateToken(token: String) {
        if (token.isBlank()) return
        isValidatingToken.value = true
        tokenValidationResult.value = null
        viewModelScope.launch {
            val result = repository.validateBotToken(token)
            isValidatingToken.value = false
            if (result != null && result.ok && result.result != null) {
                tokenValidationResult.value = result.result
                notificationMessage.value = "✅ التوكن صالح - البوت: @${result.result.username ?: result.result.firstName}"
            } else {
                notificationMessage.value = "❌ التوكن غير صحيح أو لا يمكن الاتصال بـ Telegram API"
            }
        }
    }

    fun clearNotification() {
        notificationMessage.value = null
    }
}
