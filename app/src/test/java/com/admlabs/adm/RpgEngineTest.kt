package com.admlabs.adm

import com.admlabs.adm.core.domain.AdmDialogContext
import com.admlabs.adm.core.domain.AdmPersonality
import com.admlabs.adm.core.domain.RpgEngine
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
    fun personalityEngineAvoidsImmediateRepetition() {
        val first = AdmPersonality.nextLine(AdmDialogContext.QUEST_DONE)
        val second = AdmPersonality.nextLine(AdmDialogContext.QUEST_DONE)
        assertNotEquals(first, second)
    }

    @Test
    fun updaterDetectsNewerSemanticVersions() {
        assertTrue(GitHubAppUpdater.isNewerVersion("v1.0.3", "1.0.2"))
        assertTrue(GitHubAppUpdater.isNewerVersion("1.1.0", "1.0.9"))
        assertFalse(GitHubAppUpdater.isNewerVersion("v1.0.2", "1.0.2"))
        assertFalse(GitHubAppUpdater.isNewerVersion("v1.0.1", "1.0.2"))
    }
}
