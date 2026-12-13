package com.admlabs.adm.core.data

import androidx.room.withTransaction
import com.admlabs.adm.core.domain.*
import kotlinx.coroutines.flow.Flow
import java.security.SecureRandom

data class HatchResult(
    val success: Boolean,
    val species: PetSpeciesDef? = null,
    val isNewSpecies: Boolean = false,
    val admMessage: String
)

/**
 * Transactional RPG Economy, Equipment, Pets, Egg Hatching, Foods, Potions, Mounts & Saved Builds repository.
 * Enforces non-negative balance via SQLite atomic debit + audit log + zero destructive loss on OTA upgrades.
 */
class RpgModuleRepository(
    private val db: AdmDatabase,
    private val admDao: AdmDao,
    private val rpgDao: RpgDao
) {
    private val rng = SecureRandom()

    val appearanceFlow: Flow<CharacterAppearanceEntity?> = rpgDao.observeAppearance()
    val equipmentFlow: Flow<List<CharacterEquipmentEntity>> = rpgDao.observeEquipment()
    val ownedItemsFlow: Flow<List<OwnedRpgItemEntity>> = rpgDao.observeOwnedItems()
    val petsFlow: Flow<List<OwnedPetEntity>> = rpgDao.observePets()
    val mountsFlow: Flow<List<OwnedMountEntity>> = rpgDao.observeMounts()
    val buildsFlow: Flow<List<CharacterBuildEntity>> = rpgDao.observeBuilds()
    val discoveredSpeciesFlow: Flow<List<DiscoveredSpeciesEntity>> = rpgDao.observeDiscoveredSpecies()
    val transactionsFlow: Flow<List<CoinTransactionEntity>> = rpgDao.observeTransactions()

    /** Idempotent seed safe for BOTH fresh installs AND v1->v2 OTA upgrades (never touches player coins/quests). */
    suspend fun ensureRpgSeeded() {
        if (rpgDao.getAppearance() == null) {
            rpgDao.upsertAppearance(CharacterAppearanceEntity())
        }
        val existingEquip = rpgDao.getEquipmentList()
        if (existingEquip.isEmpty()) {
            // Starter Adventurer Kit matching REFERENCE_OFFICIAL.jpg (Red Cape, Blue Tunic, Basic Sword)
            val starters = listOf(
                "body_adventurer", "legs_traveler", "back_red_cape", "wpn_sword_basic",
                "off_shield_iron", "head_explorer", "wpn_staff_magic", "body_mage", "head_mage_hat",
                "wpn_dagger_shadow", "body_shadow", "head_shadow_mask", "back_shadow_cloak"
            )
            starters.forEach { id ->
                if (rpgDao.getOwnedItem(id) == null) rpgDao.upsertOwnedItem(OwnedRpgItemEntity(id, 1))
            }
            rpgDao.equipSlot(CharacterEquipmentEntity(EquipmentSlot.BODY.name, "body_adventurer"))
            rpgDao.equipSlot(CharacterEquipmentEntity(EquipmentSlot.LEGS.name, "legs_traveler"))
            rpgDao.equipSlot(CharacterEquipmentEntity(EquipmentSlot.BACK.name, "back_red_cape"))
            rpgDao.equipSlot(CharacterEquipmentEntity(EquipmentSlot.MAIN_WEAPON.name, "wpn_sword_basic"))

            // Starter Foods, Potions & 1 Mystery Egg ready to hatch!
            mapOf(
                "food_meat" to 3,
                "food_apple" to 3,
                "food_fish" to 2,
                "food_magic_fruit" to 2,
                "pot_xp" to 2,
                "pot_pet_xp" to 1,
                "egg_mystery" to 1,
                "egg_common" to 1
            ).forEach { (id, qty) ->
                if (rpgDao.getOwnedItem(id) == null) rpgDao.upsertOwnedItem(OwnedRpgItemEntity(id, qty))
            }
        }
        if (rpgDao.getAllPets().isEmpty()) {
            rpgDao.insertPet(
                OwnedPetEntity(
                    speciesId = "pet_fox",
                    nickname = "Kitsune",
                    xp = 45,
                    stage = PetStage.FILHOTE.name,
                    isActive = true
                )
            )
            rpgDao.upsertDiscoveredSpecies(DiscoveredSpeciesEntity("pet_fox", hatchCount = 1))
        }
        if (rpgDao.getAllBuilds().isEmpty()) {
            rpgDao.insertBuild(
                CharacterBuildEntity(
                    name = "Build 01 — Cavaleiro",
                    appearanceCsv = "${0xFFF1C29BL}|0|${0xFF6B3E26L}|${0xFF1A122EL}|0",
                    equipmentCsv = "BODY=body_adventurer;LEGS=legs_traveler;BACK=back_red_cape;MAIN_WEAPON=wpn_sword_basic;OFF_HAND=off_shield_iron",
                    activePetSpeciesId = "pet_fox"
                )
            )
            rpgDao.insertBuild(
                CharacterBuildEntity(
                    name = "Build 02 — Mago Arcano",
                    appearanceCsv = "${0xFFD7C8F5L}|2|${0xFFD0D9EDL}|${0xFF35C7F5L}|4",
                    equipmentCsv = "HEAD=head_mage_hat;BODY=body_mage;MAIN_WEAPON=wpn_staff_magic",
                    activePetSpeciesId = "pet_fox"
                )
            )
            rpgDao.insertBuild(
                CharacterBuildEntity(
                    name = "Build 03 — Assassino",
                    appearanceCsv = "${0xFFD99E6CL}|4|${0xFF1C1829L}|${0xFFA84AFFL}|3",
                    equipmentCsv = "HEAD=head_shadow_mask;BODY=body_shadow;BACK=back_shadow_cloak;MAIN_WEAPON=wpn_dagger_shadow",
                    activePetSpeciesId = "pet_fox"
                )
            )
        }
    }

    suspend fun saveAppearance(appearance: CharacterAppearanceEntity) {
        rpgDao.upsertAppearance(appearance.copy(updatedAtMs = System.currentTimeMillis()))
    }

    suspend fun equipItem(item: RpgCatalogItem): String {
        val slot = item.slot ?: return "Este item não é equipável."
        val owned = rpgDao.getOwnedItem(item.id)
        if (owned == null || owned.quantity <= 0) return "Você ainda não possui ${item.name}. Compre na Loja!"
        val currentInSlot = rpgDao.getEquipmentList().firstOrNull { it.slot == slot.name }
        if (currentInSlot?.itemId == item.id) {
            rpgDao.unequipSlot(slot.name)
            return "${item.name} removido do slot ${slot.label}."
        }
        rpgDao.equipSlot(CharacterEquipmentEntity(slot.name, item.id))
        return if (item.rarity.ordinal >= ItemRarity.RARO.ordinal) {
            "${item.name} equipado! ${AdmPersonality.nextLine(AdmDialogContext.EQUIP_RARE)}"
        } else {
            "${item.name} equipado em ${slot.label}!"
        }
    }

    suspend fun unequipSlot(slot: EquipmentSlot): String {
        rpgDao.unequipSlot(slot.name)
        return "Slot ${slot.label} esvaziado."
    }

    suspend fun buyCatalogItem(item: RpgCatalogItem, overridePrice: Int? = null): String = db.withTransaction {
        val price = (overridePrice ?: item.priceGold).coerceAtLeast(1)
        val player = admDao.getPlayer() ?: return@withTransaction "Perfil não carregado."
        val existing = rpgDao.getOwnedItem(item.id)
        if (!item.stackable && existing != null && existing.quantity > 0) {
            return@withTransaction "Você já possui ${item.name} no inventário!"
        }
        val rows = rpgDao.deductCoinsIfEnough(price)
        if (rows != 1) {
            return@withTransaction "Gold insuficiente! Faltam ${price - player.coins} Coins. Bora fechar umas quests!"
        }
        rpgDao.insertTransaction(
            CoinTransactionEntity(
                txType = "SHOP_BUY",
                amount = -price,
                balanceBefore = player.coins,
                balanceAfter = player.coins - price,
                refId = item.id
            )
        )
        val nextQty = if (item.stackable) (existing?.quantity ?: 0) + 1 else 1
        rpgDao.upsertOwnedItem(OwnedRpgItemEntity(item.id, nextQty))
        "Comprado: ${item.name}! ${AdmPersonality.nextLine(AdmDialogContext.SHOP_BUY)}"
    }

    suspend fun buyEgg(egg: EggDef): String = db.withTransaction {
        val player = admDao.getPlayer() ?: return@withTransaction "Perfil não carregado."
        val rows = rpgDao.deductCoinsIfEnough(egg.priceGold)
        if (rows != 1) return@withTransaction "Faltam ${egg.priceGold - player.coins} Coins para o ${egg.name}."
        rpgDao.insertTransaction(
            CoinTransactionEntity(
                txType = "EGG_BUY",
                amount = -egg.priceGold,
                balanceBefore = player.coins,
                balanceAfter = player.coins - egg.priceGold,
                refId = egg.id
            )
        )
        val existing = rpgDao.getOwnedItem(egg.id)
        rpgDao.upsertOwnedItem(OwnedRpgItemEntity(egg.id, (existing?.quantity ?: 0) + 1))
        "Olha quem conseguiu um ${egg.name}! Vai lá na Incubadora chocar!"
    }

    suspend fun buyDirectPet(species: PetSpeciesDef): String = db.withTransaction {
        val price = species.buyPriceGold ?: return@withTransaction "${species.name} só pode ser chocado em Ovos!"
        val player = admDao.getPlayer() ?: return@withTransaction "Perfil não carregado."
        val rows = rpgDao.deductCoinsIfEnough(price)
        if (rows != 1) return@withTransaction "Faltam ${price - player.coins} Coins para adotar ${species.name}."
        rpgDao.insertTransaction(
            CoinTransactionEntity(
                txType = "PET_BUY",
                amount = -price,
                balanceBefore = player.coins,
                balanceAfter = player.coins - price,
                refId = species.id
            )
        )
        rpgDao.insertPet(OwnedPetEntity(speciesId = species.id, nickname = species.name, xp = 1, stage = PetStage.FILHOTE.name))
        val disc = rpgDao.getDiscoveredSpecies(species.id)
        rpgDao.upsertDiscoveredSpecies(DiscoveredSpeciesEntity(species.id, hatchCount = (disc?.hatchCount ?: 0) + 1))
        "${species.name} adotado! ${AdmPersonality.nextLine(AdmDialogContext.EGG_HATCH)}"
    }

    suspend fun buyMount(mount: MountDef): String = db.withTransaction {
        if (rpgDao.getMount(mount.id) != null) return@withTransaction "Você já possui ${mount.name} no Estábulo!"
        val player = admDao.getPlayer() ?: return@withTransaction "Perfil não carregado."
        val rows = rpgDao.deductCoinsIfEnough(mount.priceGold)
        if (rows != 1) return@withTransaction "Faltam ${mount.priceGold - player.coins} Coins para ${mount.name}."
        rpgDao.insertTransaction(
            CoinTransactionEntity(
                txType = "MOUNT_BUY",
                amount = -mount.priceGold,
                balanceBefore = player.coins,
                balanceAfter = player.coins - mount.priceGold,
                refId = mount.id
            )
        )
        rpgDao.upsertMount(OwnedMountEntity(mount.id, isActive = false))
        "Montaria ${mount.name} desbloqueada no Estábulo!"
    }

    suspend fun setActiveMount(mountId: String): String = db.withTransaction {
        val m = rpgDao.getMount(mountId) ?: return@withTransaction "Montaria não encontrada."
        val wasActive = m.isActive
        rpgDao.deactivateAllMounts()
        if (!wasActive) {
            rpgDao.activateMount(mountId)
            "Montaria ${RpgCatalog.findMount(mountId)?.name ?: mountId} equipada!"
        } else {
            "Montaria guardada no Estábulo."
        }
    }

    /** Transparent weighted drop roll using SecureRandom. */
    suspend fun hatchEgg(egg: EggDef): HatchResult = db.withTransaction {
        val owned = rpgDao.getOwnedItem(egg.id)
        if (owned == null || owned.quantity <= 0) {
            return@withTransaction HatchResult(false, admMessage = "Você não possui ${egg.name}. Compre na Loja!")
        }
        if (owned.quantity <= 1) rpgDao.deleteOwnedItem(egg.id)
        else rpgDao.upsertOwnedItem(owned.copy(quantity = owned.quantity - 1))

        val totalWeight = egg.dropTable.sumOf { it.second }.coerceAtLeast(1)
        var roll = rng.nextInt(totalWeight)
        var chosenSpeciesId = egg.dropTable.first().first
        for ((spId, weight) in egg.dropTable) {
            roll -= weight
            if (roll < 0) {
                chosenSpeciesId = spId
                break
            }
        }
        val species = RpgCatalog.findSpecies(chosenSpeciesId) ?: RpgCatalog.petSpecies.first()
        val prevDisc = rpgDao.getDiscoveredSpecies(species.id)
        val isNew = prevDisc == null
        rpgDao.upsertDiscoveredSpecies(DiscoveredSpeciesEntity(species.id, hatchCount = (prevDisc?.hatchCount ?: 0) + 1))

        val existingPet = rpgDao.getAllPets().firstOrNull { it.speciesId == species.id }
        val msg = if (existingPet != null) {
            val newXp = existingPet.xp + 30
            val newStage = PetStage.forXp(newXp)
            rpgDao.updatePet(existingPet.copy(xp = newXp, stage = newStage.name))
            "Nasceu outro ${species.name}! +30 XP de sinergia para o seu ${existingPet.nickname}!"
        } else {
            rpgDao.insertPet(
                OwnedPetEntity(
                    speciesId = species.id,
                    nickname = species.name,
                    xp = 1,
                    stage = PetStage.FILHOTE.name,
                    isActive = rpgDao.getActivePet() == null
                )
            )
            "Nasceu: ${species.name} (${species.rarity.label})! ${AdmPersonality.nextLine(AdmDialogContext.EGG_HATCH)}"
        }
        admDao.insertNotification(
            AdmNotificationEntity(
                title = "Ovo Chocado: ${species.name}!",
                subtitle = msg,
                timeAgo = "agora",
                iconKey = "STAR"
            )
        )
        HatchResult(true, species, isNew, msg)
    }

    suspend fun setActivePet(petId: Long): String = db.withTransaction {
        val pet = rpgDao.getPetById(petId) ?: return@withTransaction "Mascote não encontrado."
        rpgDao.deactivateAllPets()
        rpgDao.activatePet(petId)
        "${pet.nickname} agora acompanha você no Lobby e nas Quests!"
    }

    suspend fun feedPet(petId: Long, foodItem: RpgCatalogItem): String = db.withTransaction {
        val owned = rpgDao.getOwnedItem(foodItem.id)
        if (owned == null || owned.quantity <= 0) return@withTransaction "Sem ${foodItem.name} no inventário!"
        val pet = rpgDao.getPetById(petId) ?: return@withTransaction "Selecione um mascote primeiro."
        val species = RpgCatalog.findSpecies(pet.speciesId)

        if (owned.quantity <= 1) rpgDao.deleteOwnedItem(foodItem.id)
        else rpgDao.upsertOwnedItem(owned.copy(quantity = owned.quantity - 1))

        val isFav = species?.favoriteFoodId == foodItem.id
        val baseXp = foodItem.effectValue.coerceAtLeast(15)
        val xpGain = if (isFav) baseXp * 2 else baseXp
        val oldStage = PetStage.forXp(pet.xp)
        val newXp = pet.xp + xpGain
        val newStage = PetStage.forXp(newXp)
        rpgDao.updatePet(pet.copy(xp = newXp, stage = newStage.name))

        return@withTransaction if (newStage != oldStage) {
            admDao.insertNotification(
                AdmNotificationEntity(
                    title = "Evolução de Mascote!",
                    subtitle = "${pet.nickname} evoluiu para ${newStage.label}!",
                    timeAgo = "agora",
                    iconKey = "CROWN"
                )
            )
            "${pet.nickname} evoluiu para ${newStage.label}! ${AdmPersonality.nextLine(AdmDialogContext.PET_EVOLVE)}"
        } else {
            val favTag = if (isFav) " (COMIDA FAVORITA 2x XP!)" else ""
            "+$xpGain XP em ${pet.nickname}$favTag — ${AdmPersonality.nextLine(AdmDialogContext.PET_FEED)}"
        }
    }

    suspend fun usePotionOrChest(item: RpgCatalogItem): String = db.withTransaction {
        val owned = rpgDao.getOwnedItem(item.id)
        if (owned == null || owned.quantity <= 0) return@withTransaction "Você não tem ${item.name}."
        if (owned.quantity <= 1) rpgDao.deleteOwnedItem(item.id)
        else rpgDao.upsertOwnedItem(owned.copy(quantity = owned.quantity - 1))

        val player = admDao.getPlayer() ?: PlayerProfileEntity()
        val now = System.currentTimeMillis()

        when (item.id) {
            "pot_xp" -> {
                admDao.upsertPlayer(player.copy(xpBoostUntilMs = now + 3_600_000L))
                "Poção de XP ativada! +50% XP por 1 hora."
            }
            "pot_energy" -> {
                admDao.upsertPlayer(player.copy(attrEnergy = player.attrEnergy + 2, attrFocus = player.attrFocus + 2))
                "Poção de Energia consumida! +2 Energia e +2 Foco."
            }
            "pot_luck" -> {
                admDao.upsertPlayer(player.copy(goldBoostUntilMs = now + 3_600_000L))
                "Poção de Sorte ativada! +20% Gold por 1 hora."
            }
            "pot_pet_xp" -> {
                val activePet = rpgDao.getActivePet() ?: return@withTransaction "Nenhum mascote ativo para receber XP."
                val newXp = activePet.xp + 100
                val newStage = PetStage.forXp(newXp)
                rpgDao.updatePet(activePet.copy(xp = newXp, stage = newStage.name))
                "+100 XP para ${activePet.nickname} (${newStage.label})!"
            }
            "pot_evolution" -> {
                val activePet = rpgDao.getActivePet() ?: return@withTransaction "Nenhum mascote ativo para evoluir."
                val targetXp = when (PetStage.forXp(activePet.xp)) {
                    PetStage.OVO, PetStage.FILHOTE -> PetStage.DESENVOLVIDO.requiredXp
                    else -> PetStage.FORMA_ESPECIAL.requiredXp
                }
                val nextStage = PetStage.forXp(targetXp)
                rpgDao.updatePet(activePet.copy(xp = maxOf(activePet.xp, targetXp), stage = nextStage.name))
                "${activePet.nickname} evoluiu para ${nextStage.label}! ${AdmPersonality.nextLine(AdmDialogContext.PET_EVOLVE)}"
            }
            "pot_transform" -> {
                admDao.upsertPlayer(player.copy(attrAura = player.attrAura + 5))
                "Poção de Aura Estelar ativada! +5 Carisma/Aura."
            }
            "pot_protect" -> {
                admDao.upsertPlayer(player.copy(streakDays = player.streakDays + 1))
                "Poção de Proteção ativa! Streak blindado (+1 dia)."
            }
            "pot_reward" -> {
                admDao.upsertPlayer(player.copy(totalXp = player.totalXp + 150))
                "Poção de Recompensa usada! +150 XP imediato."
            }
            "chest_mystery" -> {
                // Transparent 55% Rare / 30% Epic / 15% Legendary roll
                val roll = rng.nextInt(100)
                val targetRarity = when {
                    roll < 55 -> ItemRarity.RARO
                    roll < 85 -> ItemRarity.EPICO
                    else -> ItemRarity.LENDARIO
                }
                val pool = RpgCatalog.items.filter { it.rarity == targetRarity && it.slot != null }
                val dropped = pool.randomOrNull()
                if (dropped != null && rpgDao.getOwnedItem(dropped.id) == null) {
                    rpgDao.upsertOwnedItem(OwnedRpgItemEntity(dropped.id, 1))
                    "BAÚ ABERTO! Você ganhou ${dropped.name} (${dropped.rarity.label})!"
                } else {
                    val goldDrop = when (targetRarity) {
                        ItemRarity.LENDARIO -> 480
                        ItemRarity.EPICO -> 360
                        else -> 260
                    }
                    rpgDao.addCoins(goldDrop)
                    rpgDao.insertTransaction(
                        CoinTransactionEntity(
                            txType = "CHEST_OPEN",
                            amount = goldDrop,
                            balanceBefore = player.coins,
                            balanceAfter = player.coins + goldDrop,
                            refId = "chest_mystery"
                        )
                    )
                    "BAÚ ABERTO! Drop de +$goldDrop Gold direto na carteira!"
                }
            }
            else -> "${item.name} utilizado!"
        }
    }

    suspend fun saveCurrentAsBuild(name: String): String = db.withTransaction {
        val clean = name.trim().ifBlank { "Build Personalizada" }
        val app = rpgDao.getAppearance() ?: CharacterAppearanceEntity()
        val appCsv = "${app.skinToneHex}|${app.hairStyleIndex}|${app.hairColorHex}|${app.eyeColorHex}|${app.expressionIndex}"
        val equipCsv = rpgDao.getEquipmentList().joinToString(";") { "${it.slot}=${it.itemId}" }
        val petSp = rpgDao.getActivePet()?.speciesId ?: ""
        val mountId = rpgDao.getActiveMount()?.mountId ?: ""
        rpgDao.insertBuild(
            CharacterBuildEntity(
                name = clean,
                appearanceCsv = appCsv,
                equipmentCsv = equipCsv,
                activePetSpeciesId = petSp,
                activeMountId = mountId
            )
        )
        "Build '$clean' salva com sucesso!"
    }

    suspend fun loadBuild(build: CharacterBuildEntity): String = db.withTransaction {
        val parts = build.appearanceCsv.split("|")
        if (parts.size == 5) {
            rpgDao.upsertAppearance(
                CharacterAppearanceEntity(
                    skinToneHex = parts[0].toLongOrNull() ?: 0xFFF1C29BL,
                    hairStyleIndex = parts[1].toIntOrNull() ?: 0,
                    hairColorHex = parts[2].toLongOrNull() ?: 0xFF6B3E26L,
                    eyeColorHex = parts[3].toLongOrNull() ?: 0xFF1A122EL,
                    expressionIndex = parts[4].toIntOrNull() ?: 0
                )
            )
        }
        rpgDao.clearAllEquipment()
        var equippedCount = 0
        build.equipmentCsv.split(";").filter { it.contains("=") }.forEach { pair ->
            val (slot, itemId) = pair.split("=", limit = 2)
            if (rpgDao.getOwnedItem(itemId) != null) {
                rpgDao.equipSlot(CharacterEquipmentEntity(slot, itemId))
                equippedCount++
            }
        }
        if (build.activePetSpeciesId.isNotBlank()) {
            val matchPet = rpgDao.getAllPets().firstOrNull { it.speciesId == build.activePetSpeciesId }
            if (matchPet != null) {
                rpgDao.deactivateAllPets()
                rpgDao.activatePet(matchPet.id)
            }
        }
        if (build.activeMountId.isNotBlank() && rpgDao.getMount(build.activeMountId) != null) {
            rpgDao.deactivateAllMounts()
            rpgDao.activateMount(build.activeMountId)
        }
        "Build '${build.name}' carregada ($equippedCount peças equipadas)!"
    }

    suspend fun renameBuild(build: CharacterBuildEntity, newName: String) {
        if (newName.isNotBlank()) rpgDao.updateBuild(build.copy(name = newName.trim()))
    }

    suspend fun deleteBuild(build: CharacterBuildEntity) = rpgDao.deleteBuild(build)
}
