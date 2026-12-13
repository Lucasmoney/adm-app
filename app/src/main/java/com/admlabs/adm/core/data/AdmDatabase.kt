package com.admlabs.adm.core.data

import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
        IntegrationEntity::class,
        CharacterAppearanceEntity::class,
        CharacterEquipmentEntity::class,
        OwnedRpgItemEntity::class,
        OwnedPetEntity::class,
        OwnedMountEntity::class,
        CharacterBuildEntity::class,
        CoinTransactionEntity::class,
        DiscoveredSpeciesEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AdmDatabase : RoomDatabase() {
    abstract fun admDao(): AdmDao
    abstract fun rpgDao(): RpgDao

    companion object {
        /** Non-destructive v1 -> v2 migration preserving 100% of existing user quests, XP and Coins on OTA update. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `character_appearance` (
                        `playerId` INTEGER NOT NULL,
                        `skinToneHex` INTEGER NOT NULL,
                        `hairStyleIndex` INTEGER NOT NULL,
                        `hairColorHex` INTEGER NOT NULL,
                        `eyeColorHex` INTEGER NOT NULL,
                        `expressionIndex` INTEGER NOT NULL,
                        `updatedAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`playerId`)
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `character_equipment` (
                        `slot` TEXT NOT NULL,
                        `itemId` TEXT NOT NULL,
                        `equippedAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`slot`)
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `owned_rpg_items` (
                        `itemId` TEXT NOT NULL,
                        `quantity` INTEGER NOT NULL,
                        `acquiredAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`itemId`)
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `owned_pets` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `speciesId` TEXT NOT NULL,
                        `nickname` TEXT NOT NULL,
                        `xp` INTEGER NOT NULL,
                        `stage` TEXT NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        `hatchedAtMs` INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `owned_mounts` (
                        `mountId` TEXT NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        `acquiredAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`mountId`)
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `character_builds` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `appearanceCsv` TEXT NOT NULL,
                        `equipmentCsv` TEXT NOT NULL,
                        `activePetSpeciesId` TEXT NOT NULL,
                        `activeMountId` TEXT NOT NULL,
                        `createdAtMs` INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `coin_transactions` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `txType` TEXT NOT NULL,
                        `amount` INTEGER NOT NULL,
                        `balanceBefore` INTEGER NOT NULL,
                        `balanceAfter` INTEGER NOT NULL,
                        `refId` TEXT NOT NULL,
                        `createdAtMs` INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `discovered_species` (
                        `speciesId` TEXT NOT NULL,
                        `firstDiscoveredAtMs` INTEGER NOT NULL,
                        `hatchCount` INTEGER NOT NULL,
                        PRIMARY KEY(`speciesId`)
                    )
                """.trimIndent())
            }
        }
    }
}
