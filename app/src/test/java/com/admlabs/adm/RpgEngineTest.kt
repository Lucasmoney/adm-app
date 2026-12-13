package com.admlabs.adm

import com.admlabs.adm.core.domain.*
import com.admlabs.adm.core.updater.GitHubAppUpdater
import org.junit.Assert.*
import org.junit.Test

class RpgEngineTest {

    @Test
    fun xpCurveIncreasesMonotonically() {
        val lv1 = RpgEngine.xpForLevel(1)
        val lv10 = RpgEngine.xpForLevel(10)
        val lv50 = RpgEngine.xpForLevel(50)
        assertEquals(100, lv1)
        assertTrue(lv10 > lv1)
        assertTrue(lv50 > lv10)
    }

    @Test
    fun levelProgressMatchesReferenceLevel12() {
        val prog = RpgEngine.computeLevelProgress(12680)
        assertTrue(prog.level >= 10)
        assertTrue(prog.progressFraction in 0f..1f)
        assertEquals("Farmador de Aura", RpgEngine.rankForLevel(12))
    }

    @Test
    fun questRewardAppliesBoostsAndCapsStreak() {
        val (xp, coins) = RpgEngine.calculateQuestReward(
            baseXp = 100,
            baseCoins = 50,
            streakDays = 20, // capped at 1.50x
            xpBoostActive = true, // 1.50x
            goldBoostActive = true // 1.20x
        )
        assertEquals(225, xp)
        assertEquals(60, coins)
    }

    @Test
    fun personalityEngineAvoidsImmediateRepetitionAndCoversRpgContexts() {
        val first = AdmPersonality.nextLine(AdmDialogContext.QUEST_DONE)
        val second = AdmPersonality.nextLine(AdmDialogContext.QUEST_DONE)
        assertNotEquals(first, second)

        listOf(
            AdmDialogContext.EQUIP_RARE,
            AdmDialogContext.SHOP_BUY,
            AdmDialogContext.EGG_HATCH,
            AdmDialogContext.PET_FEED,
            AdmDialogContext.PET_EVOLVE
        ).forEach { ctx ->
            val line = AdmPersonality.nextLine(ctx)
            assertTrue("Expected non-blank ADM line for $ctx", line.isNotBlank())
        }
    }

    @Test
    fun updaterDetectsNewerSemanticVersions() {
        assertTrue(GitHubAppUpdater.isNewerVersion("v1.1.0", "1.0.3"))
        assertTrue(GitHubAppUpdater.isNewerVersion("v1.0.3", "1.0.2"))
        assertTrue(GitHubAppUpdater.isNewerVersion("1.1.0", "1.0.9"))
        assertFalse(GitHubAppUpdater.isNewerVersion("v1.1.0", "1.1.0"))
        assertFalse(GitHubAppUpdater.isNewerVersion("v1.0.3", "1.1.0"))
    }

    @Test
    fun allEggsHaveTransparent100PercentDropTablesWithValidSpecies() {
        assertEquals(7, RpgCatalog.eggs.size)
        val validSpeciesIds = RpgCatalog.petSpecies.map { it.id }.toSet()
        RpgCatalog.eggs.forEach { egg ->
            val sum = egg.dropTable.sumOf { it.second }
            assertEquals("Egg ${egg.id} drop table must sum to 100%", 100, sum)
            egg.dropTable.forEach { (speciesId, pct) ->
                assertTrue("Egg ${egg.id} references unknown species $speciesId", speciesId in validSpeciesIds)
                assertTrue("Drop weight must be positive", pct > 0)
            }
            assertTrue("Egg price must be positive", egg.priceGold > 0)
        }
    }

    @Test
    fun catalogHasRequiredDepthUniqueIdsAndValidSets() {
        assertEquals(15, RpgItemCategory.entries.size)
        assertEquals(10, EquipmentSlot.entries.size)
        assertEquals(16, RpgCatalog.petSpecies.size)
        assertEquals(6, RpgCatalog.mounts.size)
        assertEquals(5, RpgCatalog.sets.size)

        val itemIds = RpgCatalog.items.map { it.id }
        assertEquals("Duplicate catalog item ID detected", itemIds.size, itemIds.toSet().size)
        assertTrue("Catalog should have at least 60 items", RpgCatalog.items.size >= 60)

        RpgCatalog.sets.forEach { set ->
            set.requiredItemIds.forEach { reqId ->
                assertNotNull("Set ${set.id} missing item $reqId", RpgCatalog.findItem(reqId))
            }
            // Partial set must not activate
            val partial = set.requiredItemIds.drop(1).toSet()
            assertNull(RpgCatalog.activeSetBonus(partial))
            // Full set must activate
            assertEquals(set.id, RpgCatalog.activeSetBonus(set.requiredItemIds.toSet())?.id)
        }
    }

    @Test
    fun petEvolutionStagesProgressCorrectly() {
        assertEquals(PetStage.OVO, PetStage.forXp(0))
        assertEquals(PetStage.FILHOTE, PetStage.forXp(1))
        assertEquals(PetStage.FILHOTE, PetStage.forXp(119))
        assertEquals(PetStage.DESENVOLVIDO, PetStage.forXp(120))
        assertEquals(PetStage.DESENVOLVIDO, PetStage.forXp(319))
        assertEquals(PetStage.FORMA_ESPECIAL, PetStage.forXp(320))
        assertEquals(PetStage.FORMA_ESPECIAL, PetStage.forXp(999))
    }

    @Test
    fun lootOfTheDayIsDeterministicAndReturnsThreeRareItems() {
        val dayA = RpgCatalog.lootOfTheDay(20500L)
        val dayASecond = RpgCatalog.lootOfTheDay(20500L)
        val dayB = RpgCatalog.lootOfTheDay(20501L)
        assertEquals(3, dayA.size)
        assertEquals(dayA.map { it.id }, dayASecond.map { it.id })
        assertNotEquals(dayA.map { it.id }, dayB.map { it.id })
        dayA.forEach { item ->
            assertTrue("Loot of the day price must be positive", item.priceGold > 0)
            assertTrue("Loot of the day must be Rare+", item.rarity.ordinal >= ItemRarity.RARO.ordinal)
        }
    }
}
