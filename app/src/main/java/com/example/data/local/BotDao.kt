package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BotDao {
    @Query("SELECT * FROM bots ORDER BY createdAt DESC")
    fun getAllBots(): Flow<List<BotEntity>>

    @Query("SELECT * FROM bots WHERE id = :id")
    suspend fun getBotById(id: Long): BotEntity?

    @Query("SELECT COUNT(*) FROM bots")
    fun getBotCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM bots WHERE status = 'RUNNING'")
    fun getActiveBotCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBot(bot: BotEntity): Long

    @Update
    suspend fun updateBot(bot: BotEntity)

    @Query("UPDATE bots SET status = :status WHERE id = :id")
    suspend fun updateBotStatus(id: Long, status: String)

    @Query("UPDATE bots SET cpuUsage = :cpu, ramUsage = :ram, uptimeSeconds = :uptime WHERE id = :id")
    suspend fun updateBotMetrics(id: Long, cpu: Int, ram: Int, uptime: Long)

    @Query("DELETE FROM bots WHERE id = :id")
    suspend fun deleteBotById(id: Long)
}
