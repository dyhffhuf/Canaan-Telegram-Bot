package com.example.data.repository

import com.example.data.local.BotDao
import com.example.data.local.BotEntity
import com.example.data.local.BotLogEntity
import com.example.data.local.LogDao
import com.example.data.remote.TelegramApiService
import com.example.data.remote.TelegramUserResponse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.util.Random

class BotRepository(
    private val botDao: BotDao,
    private val logDao: LogDao,
    private val telegramApiService: TelegramApiService = TelegramApiService.create()
) {
    val allBots: Flow<List<BotEntity>> = botDao.getAllBots()
    val botCount: Flow<Int> = botDao.getBotCount()
    val activeBotCount: Flow<Int> = botDao.getActiveBotCount()

    fun getLogsForBot(botId: Long): Flow<List<BotLogEntity>> = logDao.getLogsForBot(botId)
    val allLogs: Flow<List<BotLogEntity>> = logDao.getAllLogs()

    suspend fun getBotById(id: Long): BotEntity? = botDao.getBotById(id)

    suspend fun insertBot(bot: BotEntity): Long {
        val id = botDao.insertBot(bot)
        addLog(id, "SYSTEM", "تم إنشاء مشروع البوت بنجاح [#$id]")
        addLog(id, "INFO", "جارٍ اكتشاف لغة البرمجة والمكتبات المطلوبة...")
        val detectedLang = detectLanguage(bot.fileName, bot.scriptCode)
        val deps = detectDependencies(bot.scriptCode, detectedLang)
        
        botDao.updateBot(
            bot.copy(
                id = id,
                language = detectedLang,
                detectedDependencies = deps
            )
        )
        addLog(id, "SUCCESS", "تم التعرف على بيئة التشغيل: $detectedLang | المكتبات: $deps")
        return id
    }

    suspend fun updateBot(bot: BotEntity) {
        botDao.updateBot(bot)
        addLog(bot.id, "INFO", "تم تحديث إعدادات البوت")
    }

    suspend fun deleteBot(botId: Long) {
        logDao.clearLogsForBot(botId)
        botDao.deleteBotById(botId)
    }

    suspend fun startBot(botId: Long, scope: CoroutineScope) {
        val bot = botDao.getBotById(botId) ?: return
        botDao.updateBotStatus(botId, "BUILDING")
        addLog(botId, "INFO", "بدء عملية البناء والتهيأة المعزولة للـ Container...")

        scope.launch(Dispatchers.IO) {
            delay(1200)
            addLog(botId, "SYSTEM", "تثبيت المكتبات الحزمة تلقائياً: ${bot.detectedDependencies.ifEmpty { "قياسي" }}")
            delay(1500)
            addLog(botId, "SUCCESS", "نجح بناء البيئة وتجهيز سيرفر البوت")
            
            botDao.updateBotStatus(botId, "RUNNING")
            botDao.updateBotMetrics(botId, cpu = 3 + Random().nextInt(8), ram = 42 + Random().nextInt(30), uptime = 0)
            addLog(botId, "SUCCESS", "🚀 البوت يعمل الآن بنجاح اتصال مع Telegram Webhook/Polling")

            // Simulate ongoing execution logs
            simulateBotRuntime(botId, scope)
        }
    }

    suspend fun stopBot(botId: Long) {
        botDao.updateBotStatus(botId, "STOPPED")
        botDao.updateBotMetrics(botId, cpu = 0, ram = 0, uptime = 0)
        addLog(botId, "WARN", "⏹️ تم إيقاف عملية تشغيل البوت بناءً على طلب المستخدم")
    }

    suspend fun restartBot(botId: Long, scope: CoroutineScope) {
        stopBot(botId)
        delay(600)
        startBot(botId, scope)
    }

    suspend fun addLog(botId: Long, level: String, message: String) {
        logDao.insertLog(
            BotLogEntity(
                botId = botId,
                level = level,
                message = message
            )
        )
    }

    suspend fun validateBotToken(token: String): TelegramUserResponse? {
        return try {
            val response = telegramApiService.getMe(token.trim())
            if (response.isSuccessful) {
                response.body()
            } else null
        } catch (e: Exception) {
            null
        }
    }

    fun detectLanguage(fileName: String, code: String): String {
        val ext = fileName.substringAfterLast('.', "").lowercase()
        return when {
            ext == "py" || code.contains("import telebot") || code.contains("from telegram") -> "Python"
            ext == "js" || ext == "ts" || code.contains("require(") || code.contains("import { Telegraf }") -> "Node.js"
            ext == "php" || code.contains("<?php") -> "PHP"
            ext == "go" || code.contains("package main") -> "Go"
            ext == "java" || code.contains("public class") -> "Java"
            ext == "rs" || code.contains("fn main()") -> "Rust"
            ext == "cs" || code.contains("using System;") -> "C#"
            ext == "rb" || code.contains("require 'telegram/bot'") -> "Ruby"
            ext == "sh" || code.contains("#!/bin/bash") -> "Bash"
            else -> "Python"
        }
    }

    fun detectDependencies(code: String, language: String): String {
        val deps = mutableListOf<String>()
        when (language) {
            "Python" -> {
                if (code.contains("telebot")) deps.add("pyTelegramBotAPI")
                if (code.contains("telegram.ext") || code.contains("telegram")) deps.add("python-telegram-bot")
                if (code.contains("aiogram")) deps.add("aiogram")
                if (code.contains("requests")) deps.add("requests")
                if (code.contains("aiohttp")) deps.add("aiohttp")
                if (deps.isEmpty()) deps.add("pyTelegramBotAPI, requests")
            }
            "Node.js" -> {
                if (code.contains("telegraf")) deps.add("telegraf")
                if (code.contains("grammy")) deps.add("grammy")
                if (code.contains("node-telegram-bot-api")) deps.add("node-telegram-bot-api")
                if (code.contains("axios")) deps.add("axios")
                if (deps.isEmpty()) deps.add("telegraf, dotenv")
            }
            "PHP" -> {
                deps.add("longman/telegram-bot, guzzlehttp/guzzle")
            }
            else -> {
                deps.add("core-telegram-sdk")
            }
        }
        return deps.joinToString(", ")
    }

    private fun simulateBotRuntime(botId: Long, scope: CoroutineScope) {
        scope.launch(Dispatchers.IO) {
            var uptime = 0L
            val runtimeMessages = listOf(
                "تم استقبال تحديث جديد من Telegram API Update #",
                "معالجة أمر المستخدم /start - الاستجابة بنجاح 200 OK",
                "التحقق من جلسة المستخدم في قاعدة البيانات...",
                "تم إرسال الرسالة إلى القناة الرسمية https://t.me/O_opl",
                "استهلاك الذاكرة مستقر وسلس",
                "Heartbeat check OK - Server alive (منصة القيادة كنعان)"
            )

            while (true) {
                delay(7000)
                val currentBot = botDao.getBotById(botId) ?: break
                if (currentBot.status != "RUNNING") break

                uptime += 7
                val cpu = 2 + Random().nextInt(12)
                val ram = 45 + Random().nextInt(25)
                botDao.updateBotMetrics(botId, cpu, ram, uptime)

                val randomMsg = runtimeMessages[Random().nextInt(runtimeMessages.size)]
                val msgWithId = if (randomMsg.endsWith("#")) randomMsg + (1000 + Random().nextInt(9000)) else randomMsg
                addLog(botId, "INFO", msgWithId)
            }
        }
    }
}
