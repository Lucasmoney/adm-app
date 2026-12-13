package com.admlabs.adm.core.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AdmDao {
    // Player
    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun observePlayer(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = 1")
    suspend fun getPlayer(): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlayer(profile: PlayerProfileEntity)

    // Quests
    @Query("SELECT * FROM quests ORDER BY isCompleted ASC, id DESC")
    fun observeQuests(): Flow<List<QuestEntity>>

    @Query("SELECT * FROM quests")
    suspend fun getAllQuests(): List<QuestEntity>

    @Query("SELECT * FROM quests WHERE id = :id")
    suspend fun getQuestById(id: Long): QuestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuest(quest: QuestEntity): Long

    @Update
    suspend fun updateQuest(quest: QuestEntity)

    @Delete
    suspend fun deleteQuest(quest: QuestEntity)

    // Inventory
    @Query("SELECT * FROM inventory_items ORDER BY quantity DESC, name ASC")
    fun observeInventory(): Flow<List<InventoryItemEntity>>

    @Query("SELECT * FROM inventory_items WHERE itemKey = :key")
    suspend fun getInventoryItem(key: String): InventoryItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInventoryItem(item: InventoryItemEntity)

    // Shop
    @Query("SELECT * FROM shop_items ORDER BY priceCoins ASC")
    fun observeShop(): Flow<List<ShopItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShopItems(items: List<ShopItemEntity>)

    // Campaigns
    @Query("SELECT * FROM campaigns ORDER BY id ASC")
    fun observeCampaigns(): Flow<List<CampaignEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampaigns(items: List<CampaignEntity>)

    // Real Rewards
    @Query("SELECT * FROM real_rewards ORDER BY costCoins ASC")
    fun observeRealRewards(): Flow<List<RealRewardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRealReward(reward: RealRewardEntity)

    // Chat
    @Query("SELECT * FROM chat_messages ORDER BY id ASC")
    fun observeChat(): Flow<List<ChatMessageEntity>>

    @Insert
    suspend fun insertChatMessage(msg: ChatMessageEntity)

    @Query("DELETE FROM chat_messages")
    suspend fun clearChat()

    // Notifications
    @Query("SELECT * FROM adm_notifications ORDER BY id DESC")
    fun observeNotifications(): Flow<List<AdmNotificationEntity>>

    @Insert
    suspend fun insertNotification(n: AdmNotificationEntity)

    @Query("UPDATE adm_notifications SET isRead = 1")
    suspend fun markAllNotificationsRead()

    @Query("DELETE FROM adm_notifications")
    suspend fun clearNotifications()

    // Focus sessions
    @Query("SELECT * FROM focus_sessions ORDER BY id DESC")
    fun observeFocusSessions(): Flow<List<FocusSessionEntity>>

    @Insert
    suspend fun insertFocusSession(session: FocusSessionEntity)

    // Integrations
    @Query("SELECT * FROM integrations ORDER BY key ASC")
    fun observeIntegrations(): Flow<List<IntegrationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertIntegration(integration: IntegrationEntity)
}

@Database(
    entities = [
        PlayerProfileEntity::class,
        QuestEntity::class,
        InventoryItemEntity::class,
        ShopItemEntity::class,
        CampaignEntity::class,
        RealRewardEntity::class,
        ChatMessageEntity::class,
        AdmNotificationEntity::class,
        FocusSessionEntity::class,
        IntegrationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AdmDatabase : RoomDatabase() {
    abstract fun admDao(): AdmDao
}
