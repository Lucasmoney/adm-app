package com.admlabs.adm.core.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RpgDao {
    // Atomic coin debit preventing negative balance or double-tap exploit
    @Query("UPDATE player_profile SET coins = coins - :cost WHERE id = 1 AND coins >= :cost")
    suspend fun deductCoinsIfEnough(cost: Int): Int

    @Query("UPDATE player_profile SET coins = coins + :delta WHERE id = 1")
    suspend fun addCoins(delta: Int)

    // Appearance
    @Query("SELECT * FROM character_appearance WHERE playerId = 1")
    fun observeAppearance(): Flow<CharacterAppearanceEntity?>

    @Query("SELECT * FROM character_appearance WHERE playerId = 1")
    suspend fun getAppearance(): CharacterAppearanceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppearance(appearance: CharacterAppearanceEntity)

    // Equipment
    @Query("SELECT * FROM character_equipment")
    fun observeEquipment(): Flow<List<CharacterEquipmentEntity>>

    @Query("SELECT * FROM character_equipment")
    suspend fun getEquipmentList(): List<CharacterEquipmentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun equipSlot(entry: CharacterEquipmentEntity)

    @Query("DELETE FROM character_equipment WHERE slot = :slot")
    suspend fun unequipSlot(slot: String)

    @Query("DELETE FROM character_equipment")
    suspend fun clearAllEquipment()

    // Owned RPG Items (equipment, foods, potions, eggs, chests)
    @Query("SELECT * FROM owned_rpg_items ORDER BY acquiredAtMs DESC")
    fun observeOwnedItems(): Flow<List<OwnedRpgItemEntity>>

    @Query("SELECT * FROM owned_rpg_items WHERE itemId = :itemId")
    suspend fun getOwnedItem(itemId: String): OwnedRpgItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOwnedItem(item: OwnedRpgItemEntity)

    @Query("DELETE FROM owned_rpg_items WHERE itemId = :itemId")
    suspend fun deleteOwnedItem(itemId: String)

    // Pets
    @Query("SELECT * FROM owned_pets ORDER BY isActive DESC, xp DESC, id DESC")
    fun observePets(): Flow<List<OwnedPetEntity>>

    @Query("SELECT * FROM owned_pets")
    suspend fun getAllPets(): List<OwnedPetEntity>

    @Query("SELECT * FROM owned_pets WHERE id = :id")
    suspend fun getPetById(id: Long): OwnedPetEntity?

    @Query("SELECT * FROM owned_pets WHERE isActive = 1 LIMIT 1")
    suspend fun getActivePet(): OwnedPetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPet(pet: OwnedPetEntity): Long

    @Update
    suspend fun updatePet(pet: OwnedPetEntity)

    @Query("UPDATE owned_pets SET isActive = 0")
    suspend fun deactivateAllPets()

    @Query("UPDATE owned_pets SET isActive = 1 WHERE id = :id")
    suspend fun activatePet(id: Long)

    // Mounts
    @Query("SELECT * FROM owned_mounts ORDER BY isActive DESC, acquiredAtMs DESC")
    fun observeMounts(): Flow<List<OwnedMountEntity>>

    @Query("SELECT * FROM owned_mounts WHERE mountId = :mountId")
    suspend fun getMount(mountId: String): OwnedMountEntity?

    @Query("SELECT * FROM owned_mounts WHERE isActive = 1 LIMIT 1")
    suspend fun getActiveMount(): OwnedMountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMount(mount: OwnedMountEntity)

    @Query("UPDATE owned_mounts SET isActive = 0")
    suspend fun deactivateAllMounts()

    @Query("UPDATE owned_mounts SET isActive = 1 WHERE mountId = :mountId")
    suspend fun activateMount(mountId: String)

    // Builds
    @Query("SELECT * FROM character_builds ORDER BY id ASC")
    fun observeBuilds(): Flow<List<CharacterBuildEntity>>

    @Query("SELECT * FROM character_builds")
    suspend fun getAllBuilds(): List<CharacterBuildEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBuild(build: CharacterBuildEntity): Long

    @Update
    suspend fun updateBuild(build: CharacterBuildEntity)

    @Delete
    suspend fun deleteBuild(build: CharacterBuildEntity)

    // Coin Audit Log
    @Insert
    suspend fun insertTransaction(tx: CoinTransactionEntity)

    @Query("SELECT * FROM coin_transactions ORDER BY id DESC LIMIT 40")
    fun observeTransactions(): Flow<List<CoinTransactionEntity>>

    // Bestiary Discovery
    @Query("SELECT * FROM discovered_species ORDER BY firstDiscoveredAtMs DESC")
    fun observeDiscoveredSpecies(): Flow<List<DiscoveredSpeciesEntity>>

    @Query("SELECT * FROM discovered_species WHERE speciesId = :speciesId")
    suspend fun getDiscoveredSpecies(speciesId: String): DiscoveredSpeciesEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDiscoveredSpecies(entry: DiscoveredSpeciesEntity)
}
