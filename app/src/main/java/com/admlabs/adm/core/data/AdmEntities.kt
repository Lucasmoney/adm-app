package com.admlabs.adm.core.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Aventureiro ADM",
    val email: String = "aventureiro@admlabs.app",
    val totalXp: Int = 12680,
    val coins: Int = 2450,
    val crystals: Int = 18,
    val streakDays: Int = 7,
    val attrFocus: Int = 18,
    val attrDiscipline: Int = 22,
    val attrEnergy: Int = 15,
    val attrWisdom: Int = 19,
    val attrAura: Int = 24,
    val equippedArmor: String = "Capa Vermelha Clássica",
    val equippedWeapon: String = "Espada de Foco",
    val equippedAccessory: String = "Coroa de Aura",
    val xpBoostUntilMs: Long = 0L,
    val goldBoostUntilMs: Long = 0L,
    val admIntensity: Int = 3, // 1..5
    val soundEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val isLoggedIn: Boolean = false,
    val syncStatus: String = "LOCAL_ONLY"
)

@Entity(tableName = "quests")
data class QuestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val category: String = "DIARIA", // DIARIA, SEMANAL, PRINCIPAL, EPICA
    val priority: String = "ALTA", // BAIXA, MEDIA, ALTA
    val difficulty: String = "MÉDIA", // FÁCIL, MÉDIA, DIFÍCIL, ÉPICA, BOSS
    val xpReward: Int = 100,
    val coinReward: Int = 50,
    val iconKey: String = "POTION_XP",
    val dueDateIso: String = "2026-12-13", // YYYY-MM-DD
    val dueTime: String = "09:00",
    val durationMinutes: Int = 30,
    val recurrence: String = "Diária",
    val subtasksCsv: String = "",
    val campaignId: Long? = null,
    val isCompleted: Boolean = false,
    val nudgeAttempts: Int = 0,
    val completedAtMs: Long? = null,
    val syncStatus: String = "LOCAL_ONLY"
)

@Entity(tableName = "inventory_items")
data class InventoryItemEntity(
    @PrimaryKey val itemKey: String,
    val name: String,
    val category: String, // ITENS, EQUIPAMENTOS, CONQUISTAS
    val rarity: String, // COMUM, RARO, EPICO, LENDARIO
    val description: String,
    val effectLabel: String,
    val iconKey: String,
    val quantity: Int = 1,
    val isEquipped: Boolean = false
)

@Entity(tableName = "shop_items")
data class ShopItemEntity(
    @PrimaryKey val itemKey: String,
    val name: String,
    val tab: String, // ITENS, VISUAL, BOOSTS
    val subtitle: String,
    val priceCoins: Int,
    val iconKey: String,
    val rarity: String = "RARO"
)

@Entity(tableName = "campaigns")
data class CampaignEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val bossName: String,
    val completedQuests: Int,
    val totalQuests: Int,
    val rewardXp: Int,
    val rewardCoins: Int
)

@Entity(tableName = "real_rewards")
data class RealRewardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val costCoins: Int,
    val iconKey: String,
    val redeemedCount: Int = 0
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val isFromUser: Boolean,
    val text: String,
    val aiMode: String = "LOCAL",
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "adm_notifications")
data class AdmNotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subtitle: String,
    val timeAgo: String,
    val iconKey: String,
    val isRead: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val questTitle: String,
    val durationMinutes: Int,
    val isBossFight: Boolean = false,
    val xpEarned: Int = 0,
    val completedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "integrations")
data class IntegrationEntity(
    @PrimaryKey val key: String,
    val title: String,
    val subtitle: String,
    val status: String, // ATIVO, CONFIGURAR, FUTURO
    val enabled: Boolean = false
)
