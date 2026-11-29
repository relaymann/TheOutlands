package com.relaymann.theoutlands.event;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EncounterReliabilityPolicyTest {
    @Test
    void bothModesRespectTheConfiguredProgressionDistance() {
        assertEquals(1_000.0D, EncounterReliabilityPolicy.minimumProgressDistance(false, 1_000.0D));
        assertEquals(2_000.0D, EncounterReliabilityPolicy.minimumProgressDistance(false, 2_000.0D));
        assertEquals(1_000.0D, EncounterReliabilityPolicy.minimumProgressDistance(true, 1_000.0D));
        assertEquals(900.0D, EncounterReliabilityPolicy.minimumProgressDistance(true, 0.0D));
    }

    @Test
    void creatureSpecificProgressionGatesRemainEnforced() {
        assertEquals(250.0D, EncounterReliabilityPolicy.creatureMinimumDistance("stalker", false));
        assertEquals(500.0D, EncounterReliabilityPolicy.creatureMinimumDistance("hunter", false));
        assertEquals(900.0D, EncounterReliabilityPolicy.creatureMinimumDistance("nightmare_hound", true));
        assertEquals(1_275.0D, EncounterReliabilityPolicy.creatureMinimumDistance("nightmare_unbound", true));
        assertEquals(2_125.0D, EncounterReliabilityPolicy.creatureMinimumDistance("nightmare_wardened", true));
        assertEquals(900.0D, EncounterReliabilityPolicy.creatureMinimumDistance("stillborn_statue", true));
        assertEquals(2_550.0D, EncounterReliabilityPolicy.creatureMinimumDistance("colossus", true));
        assertEquals(1_700.0D, EncounterReliabilityPolicy.creatureMinimumDistance("null", true));
    }

    @Test
    void everyCommonCreatureHasAnExplicitProgressionThreshold() {
        assertEquals(2_000.0D, EncounterReliabilityPolicy.creatureMinimumDistance("null", false));
        assertEquals(2_000.0D, EncounterReliabilityPolicy.creatureMinimumDistance("null_apostle", false));
        assertEquals(750.0D, EncounterReliabilityPolicy.creatureMinimumDistance("cave_jar", false));
        assertEquals(250.0D, EncounterReliabilityPolicy.creatureMinimumDistance("stalker", false));
        assertEquals(500.0D, EncounterReliabilityPolicy.creatureMinimumDistance("observer", false));
        assertEquals(500.0D, EncounterReliabilityPolicy.creatureMinimumDistance("hunter", false));
        assertEquals(500.0D, EncounterReliabilityPolicy.creatureMinimumDistance("burrower", false));
        assertEquals(500.0D, EncounterReliabilityPolicy.creatureMinimumDistance("mimic", false));
        assertEquals(900.0D, EncounterReliabilityPolicy.creatureMinimumDistance("stillborn_statue", false));
        assertEquals(900.0D, EncounterReliabilityPolicy.creatureMinimumDistance("agitated_one", false));
        assertEquals(250.0D, EncounterReliabilityPolicy.creatureMinimumDistance("lurker", false));
        assertEquals(600.0D, EncounterReliabilityPolicy.creatureMinimumDistance("howler", false));
        assertEquals(250.0D, EncounterReliabilityPolicy.creatureMinimumDistance("dredge", false));
        assertEquals(600.0D, EncounterReliabilityPolicy.creatureMinimumDistance("pilgrim", false));
        assertEquals(900.0D, EncounterReliabilityPolicy.creatureMinimumDistance("ceiling_dweller", false));
        assertEquals(3_000.0D, EncounterReliabilityPolicy.creatureMinimumDistance("colossus", false));
        assertEquals(500.0D, EncounterReliabilityPolicy.creatureMinimumDistance("nightmare_hound", false));
        assertEquals(750.0D, EncounterReliabilityPolicy.creatureMinimumDistance("nightmare_false_survivor", false));
        assertEquals(1_000.0D, EncounterReliabilityPolicy.creatureMinimumDistance("nightmare_watcher", false));
        assertEquals(1_500.0D, EncounterReliabilityPolicy.creatureMinimumDistance("nightmare_unbound", false));
        assertEquals(2_500.0D, EncounterReliabilityPolicy.creatureMinimumDistance("nightmare_wardened", false));
    }

    @Test
    void everyEncounterSpawnPathEnforcesTheSameCreatureDistanceGate() {
        assertTrue(EncounterReliabilityPolicy.canSpawnCreatureAtDistance("nightmare_hound", true, 900.0D));
        assertFalse(EncounterReliabilityPolicy.canSpawnCreatureAtDistance("nightmare_wardened", true, 2_000.0D));
        assertTrue(EncounterReliabilityPolicy.canSpawnCreatureAtDistance("nightmare_wardened", true, 2_125.0D));
        assertFalse(EncounterReliabilityPolicy.canSpawnCreatureAtDistance("nightmare_unbound", true, 1_274.0D));
        assertFalse(EncounterReliabilityPolicy.canSpawnCreatureAtDistance("hunter", false, Double.NaN));
        assertFalse(EncounterReliabilityPolicy.canSpawnCreatureAtDistance("nightmare_hound", true, Double.POSITIVE_INFINITY));
    }

    @Test
    void surfaceEncounterPlacementToleratesUnevenTerrainWithoutAcceptingRemoteHeights() {
        assertTrue(EncounterReliabilityPolicy.surfaceSpawnHeightAllowed(80.0D, 56.0D));
        assertTrue(EncounterReliabilityPolicy.surfaceSpawnHeightAllowed(56.0D, 80.0D));
        assertFalse(EncounterReliabilityPolicy.surfaceSpawnHeightAllowed(80.01D, 56.0D));
        assertFalse(EncounterReliabilityPolicy.surfaceSpawnHeightAllowed(Double.NaN, 56.0D));
        assertFalse(EncounterReliabilityPolicy.surfaceSpawnHeightAllowed(80.0D, Double.POSITIVE_INFINITY));
    }

    @Test
    void nightmareEncountersBeginAndRepeatMoreFrequently() {
        assertTrue(EncounterReliabilityPolicy.initialDelayTicks(true)
                < EncounterReliabilityPolicy.initialDelayTicks(false));
        assertTrue(EncounterReliabilityPolicy.cooldownTicks(true, 0L)
                < EncounterReliabilityPolicy.cooldownTicks(false, 0L));
        assertEquals(3, EncounterReliabilityPolicy.nearbyThreatLimit(true));
        assertEquals(2, EncounterReliabilityPolicy.nearbyThreatLimit(false));
    }

    @Test
    void failedSpawnAttemptsRetryWithoutWaitingForTheFullEncounterCooldown() {
        assertTrue(EncounterReliabilityPolicy.retryDelayTicks()
                < EncounterReliabilityPolicy.cooldownTicks(false, 0L));
        assertTrue(EncounterReliabilityPolicy.retryDelayTicks()
                < EncounterReliabilityPolicy.cooldownTicks(true, 0L));
    }

    @Test
    void attemptsRequireAValidSurvivalWorldAndProgressionState() {
        assertTrue(EncounterReliabilityPolicy.shouldAttempt(true, true, true,
                false, false, false, 2_000.0D, 1_000.0D));
        assertFalse(EncounterReliabilityPolicy.shouldAttempt(true, true, true,
                false, false, false, 999.0D, 1_000.0D));
        assertFalse(EncounterReliabilityPolicy.shouldAttempt(true, true, true,
                true, false, false, 2_000.0D, 1_000.0D));
        assertFalse(EncounterReliabilityPolicy.shouldAttempt(true, true, true,
                false, false, true, 2_000.0D, 1_000.0D));
        assertFalse(EncounterReliabilityPolicy.shouldAttempt(true, true, true, true,
                false, false, Double.NaN, 1_000.0D));
    }
}
