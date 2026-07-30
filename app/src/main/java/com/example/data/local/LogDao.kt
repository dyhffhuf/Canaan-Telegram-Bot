package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface LogDao {
    @Query("SELECT * FROM bot_logs WHERE botId = :botId ORDER BY timestamp DESC LIMIT 200")
    fun getLogsForBot(botId: Long): Flow<List<BotLogEntity>>

    @Query("SELECT * FROM bot_logs ORDER BY timestamp DESC LIMIT 100")
    fun getAllLogs(): Flow<List<BotLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: BotLogEntity)

    @Query("DELETE FROM bot_logs WHERE botId = :botId")
    suspend fun clearLogsForBot(botId: Long)

    @Query("DELETE FROM bot_logs")
    suspend fun clearAllLogs()
}
