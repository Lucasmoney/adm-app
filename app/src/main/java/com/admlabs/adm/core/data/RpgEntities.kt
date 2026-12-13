package com.admlabs.adm.core.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "character_appearance")
data class CharacterAppearanceEntity(
    @PrimaryKey val playerId: Int = 1,
    val skinToneHex: Long = 0xFFF1C29BL,
    val hairStyleIndex: Int = 0,
    val hairColorHex: Long = 0xFF6B3E26L,
    val eyeColorHex: Long = 0xFF1A122EL,
    val expressionIndex: Int = 0,
    val updatedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "character_equipment")
data class CharacterEquipmentEntity(
    @PrimaryKey val slot: String, // EquipmentSlot.name
    val itemId: String,
    val equippedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "owned_rpg_items")
data class OwnedRpgItemEntity(
    @PrimaryKey val itemId: String,
    val quantity: Int = 1,
    val acquiredAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "owned_pets")
data class OwnedPetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val speciesId: String,
    val nickname: String,
    val xp: Int = 1,
    val stage: String = "FILHOTE", // FILHOTE, DESENVOLVIDO, FORMA_ESPECIAL
    val isActive: Boolean = false,
    val hatchedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "owned_mounts")
data class OwnedMountEntity(
    @PrimaryKey val mountId: String,
    val isActive: Boolean = false,
    val acquiredAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "character_builds")
data class CharacterBuildEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val appearanceCsv: String, // skin|hairStyle|hairColor|eyeColor|expr
    val equipmentCsv: String,  // SLOT=itemId;SLOT2=itemId2
    val activePetSpeciesId: String = "",
    val activeMountId: String = "",
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "coin_transactions")
data class CoinTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val txType: String, // SHOP_BUY, EGG_BUY, MOUNT_BUY, CHEST_OPEN, QUEST_REWARD
    val amount: Int,
    val balanceBefore: Int,
    val balanceAfter: Int,
    val refId: String,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "discovered_species")
data class DiscoveredSpeciesEntity(
    @PrimaryKey val speciesId: String,
    val firstDiscoveredAtMs: Long = System.currentTimeMillis(),
    val hatchCount: Int = 1
)
