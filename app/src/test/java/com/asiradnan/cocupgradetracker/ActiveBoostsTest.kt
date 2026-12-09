package com.asiradnan.cocupgradetracker

import com.asiradnan.cocupgradetracker.data.ActiveBoosts
import com.asiradnan.cocupgradetracker.data.UpgradeCategory
import org.junit.Assert.assertEquals
import org.junit.Test

class ActiveBoostsTest {

    @Test
    fun builderPotion10x_compressesShortUpgradeByFactorOf10() {
        val boosts = ActiveBoosts(builderPotionSeconds = 3600L)
        val real = boosts.computeRealDurationSeconds(18_000L, UpgradeCategory.BUILDING)
        assertEquals(1800L, real)
    }

    @Test
    fun builderPotionAndBuilderBite_stackAdditivelyTo11xDuringOverlap() {
        // 1000s at 11x = 11,000s work, then 1000s at 2x = 2,000s work, remaining 5,000s at 1x = 5,000s
        // Total real time = 1000 + 1000 + 5000 = 7000s
        val boosts = ActiveBoosts(
            builderPotionSeconds = 1000L,
            builderSnackSeconds = 2000L
        )
        val real = boosts.computeRealDurationSeconds(18_000L, UpgradeCategory.HERO)
        assertEquals(7000L, real)
    }

    @Test
    fun researchPotionAndStudySoup_stackAdditivelyTo27xDuringOverlap() {
        // 100s at 27x = 2,700s work; 200s at 24x = 4,800s work; total 7,500s work in 300s real time
        val boosts = ActiveBoosts(
            labPotionSeconds = 300L,
            labSnackSeconds = 100L
        )
        val real = boosts.computeRealDurationSeconds(7_500L, UpgradeCategory.TROOP)
        assertEquals(300L, real)
    }

    @Test
    fun clockTowerBoost_onlyAffectsBuilderBaseAndNotHomeVillageOrPets() {
        val boosts = ActiveBoosts(clockTowerBoostSeconds = 600L)
        // Builder Base gets 10x for 600s -> 6000s work done in 600s
        assertEquals(600L, boosts.computeRealDurationSeconds(6000L, UpgradeCategory.BUILDER_BASE_BUILDING))
        assertEquals(600L, boosts.computeRealDurationSeconds(6000L, UpgradeCategory.BUILDER_BASE_RESEARCH))
        // Home building & Pets are unaffected
        assertEquals(6000L, boosts.computeRealDurationSeconds(6000L, UpgradeCategory.BUILDING))
        assertEquals(6000L, boosts.computeRealDurationSeconds(6000L, UpgradeCategory.PET))
    }
}
