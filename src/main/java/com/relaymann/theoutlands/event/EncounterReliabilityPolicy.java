package com.relaymann.theoutlands.event;

public final class EncounterReliabilityPolicy {
    private EncounterReliabilityPolicy() {}

    public static double minimumProgressDistance(boolean nightmare, double configuredFirstDistance) {
        double configured = Double.isFinite(configuredFirstDistance)
                ? Math.max(0.0D, configuredFirstDistance) : 1_000.0D;
        return nightmare ? Math.max(900.0D, configured) : configured;
    }

    public static int initialDelayTicks(boolean nightmare) {
        return nightmare ? 300 : 600;
    }

    public static int retryDelayTicks() {
        return 200;
    }

    public static int cooldownTicks(boolean nightmare, long randomBits) {
        int base = nightmare ? 2_400 : 4_800;
        int spread = nightmare ? 1_200 : 2_400;
        return base + (int) Long.remainderUnsigned(randomBits, spread);
    }

    public static int nearbyThreatLimit(boolean nightmare) {
        return nightmare ? 3 : 2;
    }

    public static boolean shouldAttempt(boolean alive, boolean eligibleMode, boolean inOverworld,
                                        boolean ecosystemEnabled, boolean sleeping, boolean passenger,
                                        boolean inFluid, double distanceFromSpawn, double minimumDistance) {
        return alive && eligibleMode && inOverworld && ecosystemEnabled && !sleeping
                && !passenger && !inFluid && Double.isFinite(distanceFromSpawn)
                && distanceFromSpawn >= minimumDistance;
    }
}
