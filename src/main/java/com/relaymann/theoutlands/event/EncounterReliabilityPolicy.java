package com.relaymann.theoutlands.event;

public final class EncounterReliabilityPolicy {
    private EncounterReliabilityPolicy() {}

    public static double minimumProgressDistance(boolean nightmare, double configuredFirstDistance) {
        double configured = Double.isFinite(configuredFirstDistance)
                ? Math.max(0.0D, configuredFirstDistance) : 1_000.0D;
        return nightmare ? Math.max(500.0D, configured) : configured;
    }

    public static double creatureMinimumDistance(String creatureId, boolean nightmare) {
        double minimum = switch (creatureId) {
            case "stalker", "lurker", "dredge" -> 250.0D;
            case "stillborn_statue", "agitated_one", "ceiling_dweller" -> 650.0D;
            case "colossus" -> 2_000.0D;
            case "null", "null_apostle" -> 1_500.0D;
            case "nightmare_hound" -> 350.0D;
            case "nightmare_false_survivor", "cave_jar" -> 500.0D;
            case "nightmare_watcher", "nightmare_unbound", "nightmare_wardened" -> switch (creatureId) {
                case "nightmare_watcher" -> 650.0D;
                case "nightmare_unbound" -> 1_000.0D;
                default -> 1_750.0D;
            };
            case "hunter", "mimic", "observer", "burrower" -> 350.0D;
            case "howler", "pilgrim" -> 400.0D;
            default -> 1_000.0D;
        };
        return nightmare
                ? com.relaymann.theoutlands.NightmareBalancePolicy.nightmareMinimumSpawnDistance(minimum)
                : minimum;
    }

    public static boolean canSpawnCreatureAtDistance(String creatureId, boolean nightmare, double distance) {
        return Double.isFinite(distance)
                && distance >= creatureMinimumDistance(creatureId, nightmare);
    }

    public static boolean surfaceSpawnHeightAllowed(double surfaceY, double playerY) {
        return Double.isFinite(surfaceY) && Double.isFinite(playerY)
                && Math.abs(surfaceY - playerY) <= 24.0D;
    }

    public static int initialDelayTicks(boolean nightmare) {
        return nightmare ? 100 : 300;
    }

    public static int retryDelayTicks() {
        return 100;
    }

    public static int cooldownTicks(boolean nightmare, long randomBits) {
        int base = nightmare ? 600 : 1_800;
        int spread = nightmare ? 600 : 1_800;
        return base + (int) Long.remainderUnsigned(randomBits, spread);
    }

    public static int nearbyThreatLimit(boolean nightmare) {
        return nightmare ? 10 : 6;
    }

    public static boolean shouldAttempt(boolean alive, boolean eligibleMode, boolean inOverworld,
                                        boolean sleeping, boolean passenger, boolean inFluid,
                                        double distanceFromSpawn, double minimumDistance) {
        return alive && eligibleMode && inOverworld && !sleeping && !passenger && !inFluid
                && Double.isFinite(distanceFromSpawn) && distanceFromSpawn >= minimumDistance;
    }
}