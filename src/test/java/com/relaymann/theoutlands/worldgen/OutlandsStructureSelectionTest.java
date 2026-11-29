package com.relaymann.theoutlands.worldgen;

import org.junit.jupiter.api.Test;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class OutlandsStructureSelectionTest {
    private static final Set<String> IDS = Set.of(
            "cabin", "tower", "bunker", "shrine", "observatory", "archive",
            "research_facility", "apostle_cathedral", "forsaken_settlement",
            "last_outpost", "forgotten_station", "null_chamber", "hollow_crypt",
            "boundary_monument", "ranger_station", "mining_operation", "ruined_settlement",
            "observation_tower", "subterranean_complex", "nightmare_signal_hollow",
            "first_expedition_station", "pre_village_ruin", "impossible_cartography_site", "strata_archive",
            "orb_field_office", "orb_signal_station", "first_station", "sunken_archive", "hollow_cathedral", "observation_complex", "origin_chamber");

    @Test
    void minimumDistanceAndDisabledFrequencyRejectSites() {
        assertNull(StructureLayoutPolicy.chooseLayout(7L, 999.0D, true, 1_000.0D, 1.0D));
        assertNull(StructureLayoutPolicy.chooseLayout(7L, 10_000.0D, true, 1_000.0D, 0.0D));
        assertNull(StructureLayoutPolicy.chooseLayout(7L, 1_000.0D, false, 1_001.0D, 1.0D));
    }

    @Test
    void forestOnlyCabinRequiresForest() {
        boolean foundCabin = false;
        for (long seed = 0; seed < 10_000 && !foundCabin; seed++) {
            assertNull(StructureLayoutPolicy.chooseLayout(seed, 1_000.0D, false, 1_000.0D, 1.0D));
            String selected = StructureLayoutPolicy.chooseLayout(seed, 1_000.0D, true, 1_000.0D, 1.0D);
            if (selected != null) {
                assertEquals("cabin", selected);
                foundCabin = true;
            }
        }
        assertTrue(foundCabin, "The forest cabin should be reachable at its minimum distance");
    }


    @Test
    void nightmareStructureAnchorsKeepFootprintsFromOverlapping() {
        for (long seed = 0; seed < 5; seed++) {
            java.util.List<int[]> anchors = new java.util.ArrayList<>();
            for (int cellX = -8; cellX <= 8; cellX++) {
                for (int cellZ = -8; cellZ <= 8; cellZ++) {
                    int[] point = StructurePlacementPolicy.anchorForCell(seed, cellX, cellZ, 4);
                    if (StructurePlacementPolicy.isSpacedAnchor(seed, point[0], point[1], 3, 4)) {
                        anchors.add(point);
                    }
                }
            }
            for (int i = 0; i < anchors.size(); i++) {
                for (int j = i + 1; j < anchors.size(); j++) {
                    int[] a = anchors.get(i), b = anchors.get(j);
                    assertTrue(Math.max(Math.abs(a[0] - b[0]), Math.abs(a[1] - b[1])) >= 3,
                            "NIGHTMARE structure anchors must leave at least 48 blocks between footprints");
                }
            }
        }
    }

    @Test
    void nightmareLayoutsAreExclusiveAndSelectable() {
        Set<String> nightmareOnly = Set.of(
                "nightmare_containment", "blood_moon_shrine", "nightmare_outpost", "black_site");
        boolean foundNightmare = false;
        for (long seed = 0; seed < 20_000 && !foundNightmare; seed++) {
            String survival = StructureLayoutPolicy.chooseLayout(seed, 60_000.0D, true, 250.0D, 2.5D);
            assertTrue(survival == null || !nightmareOnly.contains(survival),
                    "Nightmare-only site leaked into Survival");
            String nightmare = StructureLayoutPolicy.chooseLayout(
                    seed, 60_000.0D, true, 250.0D, 2.5D, true);
            foundNightmare = nightmare != null && nightmareOnly.contains(nightmare);
        }
        assertTrue(foundNightmare, "NIGHTMARE should be able to select an exclusive structure");
    }

    @Test
    void seededLayoutSelectionIsRepeatable() {
        boolean found = false;
        for (long seed = 0; seed < 10_000 && !found; seed++) {
            String first = StructureLayoutPolicy.chooseLayout(seed, 60_000.0D, true, 1_000.0D, 1.0D);
            String second = StructureLayoutPolicy.chooseLayout(seed, 60_000.0D, true, 1_000.0D, 1.0D);
            assertEquals(first, second);
            if (first != null) {
                assertTrue(IDS.contains(first), "Unknown structure identity selected: " + first);
                found = true;
            }
        }
        assertTrue(found, "A seeded structure layout should be selectable in the deep Outlands");
    }

    @Test
    void nightmareSignalHollowIsExclusiveToNightmareWorlds() {
        boolean foundNightmareSite = false;
        for (long seed = 0; seed < 30_000 && !foundNightmareSite; seed++) {
            assertNotEquals("nightmare_signal_hollow",
                    StructureLayoutPolicy.chooseLayout(seed, 60_000.0D, true, 1_000.0D, 1.0D, false));
            foundNightmareSite = "nightmare_signal_hollow".equals(
                    StructureLayoutPolicy.chooseLayout(seed, 60_000.0D, true, 1_000.0D, 1.0D, true));
        }
        assertTrue(foundNightmareSite, "Expected the NIGHTMARE-only hollow to be selectable");
    }

    @Test
    void archaeologicalSitesAreSelectableOnlyAfterTheirDiscoveryDistances() {
        Set<String> archaeological = Set.of("first_expedition_station", "pre_village_ruin",
                "impossible_cartography_site", "strata_archive");
        boolean[] found = new boolean[4];
        for (long seed = 0; seed < 200_000; seed++) {
            String selected = StructureLayoutPolicy.chooseLayout(seed, 60_000.0D, true, 1_000.0D, 1.0D);
            if (selected != null && archaeological.contains(selected)) {
                int index = switch (selected) {
                    case "first_expedition_station" -> 0;
                    case "pre_village_ruin" -> 1;
                    case "impossible_cartography_site" -> 2;
                    default -> 3;
                };
                found[index] = true;
            }
            String ordinary = StructureLayoutPolicy.chooseLayout(seed, 60_000.0D, true, 1_000.0D, 1.0D, false);
            assertTrue(ordinary == null || !ordinary.startsWith("nightmare_"));
            if (found[0] && found[1] && found[2] && found[3]) break;
        }
        assertTrue(found[0] && found[1] && found[2] && found[3]);
        for (long seed = 0; seed < 10_000; seed++) {
            String early = StructureLayoutPolicy.chooseLayout(seed, 3_000.0D, false, 1_000.0D, 1.0D);
            assertTrue(early == null || !archaeological.contains(early));
        }
    }

    @Test
    void orbFacilitiesAreDiscoverableAtTheirIntendedProgressionDistances() {
        boolean fieldOffice = false;
        boolean signalStation = false;
        for (long seed = 0; seed < 250_000; seed++) {
            String field = StructureLayoutPolicy.chooseLayout(seed, 20_000.0D, false, 1_000.0D, 1.0D);
            String deep = StructureLayoutPolicy.chooseLayout(seed, 60_000.0D, false, 1_000.0D, 1.0D);
            fieldOffice |= "orb_field_office".equals(field) || "orb_field_office".equals(deep);
            signalStation |= "orb_signal_station".equals(deep);
            String early = StructureLayoutPolicy.chooseLayout(seed, 8_999.0D, false, 1_000.0D, 1.0D);
            assertNotEquals("orb_field_office", early);
            assertNotEquals("orb_signal_station", early);
            if (fieldOffice && signalStation) break;
        }
        assertTrue(fieldOffice, "The O.R.B. field office should be selectable");
        assertTrue(signalStation, "The deep O.R.B. signal station should be selectable");
    }


    @Test
    void majorLoreSitesRespectBiomeAndProgressionGates() {
        String[] ids = {"first_station", "sunken_archive", "hollow_cathedral", "observation_complex", "origin_chamber"};
        String[] biomes = {"forest", "snowy_plains", "dark_forest", "taiga", "badlands"};
        double[] minimums = {18_000.0D, 28_000.0D, 38_000.0D, 48_000.0D, 70_000.0D};
        double[] discoveryDistances = {60_000.0D, 80_000.0D, 100_000.0D, 120_000.0D, 160_000.0D};
        boolean[] forestFlags = {true, false, false, true, false};
        boolean[] found = new boolean[ids.length];

        for (long seed = 0; seed < 20_000; seed++) {
            for (int i = 0; i < ids.length; i++) {
                assertNotEquals(ids[i], StructureLayoutPolicy.chooseLayout(seed,
                        minimums[i] - 1.0D, forestFlags[i], 1_000.0D, 1.0D, false, biomes[i]));
            }
            assertNotEquals("first_station", StructureLayoutPolicy.chooseLayout(seed, 60_000.0D, false, 1_000.0D, 1.0D, false, "plains"));
            assertNotEquals("sunken_archive", StructureLayoutPolicy.chooseLayout(seed, 80_000.0D, false, 1_000.0D, 1.0D, false, "plains"));
            assertNotEquals("hollow_cathedral", StructureLayoutPolicy.chooseLayout(seed, 100_000.0D, false, 1_000.0D, 1.0D, false, "snowy_plains"));
            assertNotEquals("observation_complex", StructureLayoutPolicy.chooseLayout(seed, 120_000.0D, false, 1_000.0D, 1.0D, false, "plains"));
            assertNotEquals("origin_chamber", StructureLayoutPolicy.chooseLayout(seed, 160_000.0D, false, 1_000.0D, 1.0D, false, "forest"));
            for (int i = 0; i < ids.length; i++) {
                String selected = StructureLayoutPolicy.chooseLayout(seed, discoveryDistances[i],
                        forestFlags[i], 1_000.0D, 1.0D, false, biomes[i]);
                found[i] |= ids[i].equals(selected);
            }
            if (found[0] && found[1] && found[2] && found[3] && found[4]) break;
        }
        for (boolean value : found) assertTrue(value);
        assertNull(StructureLayoutPolicy.chooseLayout(1L, 160_000.0D, false, 1_000.0D, 1.0D, false, null));
    }

    @Test
    void layoutSelectionRejectsInvalidNumericInputs() {
        assertNull(StructureLayoutPolicy.chooseLayout(1L, Double.NaN, true, 1_000.0D, 1.0D));
        assertNull(StructureLayoutPolicy.chooseLayout(1L, Double.POSITIVE_INFINITY, true, 1_000.0D, 1.0D));
        assertNull(StructureLayoutPolicy.chooseLayout(1L, -1.0D, true, 1_000.0D, 1.0D));
        assertNull(StructureLayoutPolicy.chooseLayout(1L, 5_000.0D, true, Double.NaN, 1.0D));
        assertNull(StructureLayoutPolicy.chooseLayout(1L, 5_000.0D, true, 1_000.0D, Double.NaN));
        assertNull(StructureLayoutPolicy.chooseLayout(1L, 5_000.0D, true, 1_000.0D, Double.POSITIVE_INFINITY));
    }
    @Test
    void structureFrequencyIsNoticeableWithoutFillingEveryCandidateSite() {
        int earlyForest = 0;
        int establishedOutlands = 0;
        for (long seed = 0; seed < 20_000; seed++) {
            if (StructureLayoutPolicy.chooseLayout(seed, 1_000.0D, true, 1_000.0D, 1.0D) != null) earlyForest++;
            if (StructureLayoutPolicy.chooseLayout(seed, 3_000.0D, false, 1_000.0D, 1.0D) != null) establishedOutlands++;
        }
        assertTrue(earlyForest > 700 && earlyForest < 1_200,
                "Early forest structures should remain uncommon but discoverable");
        assertTrue(establishedOutlands > 2_200 && establishedOutlands < 2_900,
                "Established Outlands structures should be more frequent without saturating candidate sites");
    }

}
