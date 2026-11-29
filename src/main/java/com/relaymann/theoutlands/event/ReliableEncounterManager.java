package com.relaymann.theoutlands.event;

import com.relaymann.theoutlands.NightmareMode;
import com.relaymann.theoutlands.NightmareBalancePolicy;
import com.relaymann.theoutlands.OutlandsConfig;
import com.relaymann.theoutlands.TheOutlands;
import com.relaymann.theoutlands.entity.OutlandsEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = TheOutlands.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class ReliableEncounterManager {
    private static final Map<UUID, Long> NEXT_ATTEMPT = new ConcurrentHashMap<>();

    private ReliableEncounterManager() {}

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % 20 != 0) return;
        for (ServerLevel level : event.getServer().getAllLevels()) {
            if (!level.dimension().equals(Level.OVERWORLD)) continue;
            NightmareMode.refresh(level);
            boolean nightmare = NightmareMode.isEnabled(level);
            for (ServerPlayer player : level.players()) {
                if (!player.isAlive() || player.isCreative() || player.isSpectator()) {
                    NEXT_ATTEMPT.remove(player.getUUID());
                    continue;
                }
                double distance = Math.hypot(player.getX() - level.getSharedSpawnPos().getX(),
                        player.getZ() - level.getSharedSpawnPos().getZ());
                double minimum = EncounterReliabilityPolicy.minimumProgressDistance(
                        nightmare, OutlandsConfig.FIRST_ANOMALY_DISTANCE.get());
                if (!EncounterReliabilityPolicy.shouldAttempt(player.isAlive(), true, true,
                        OutlandsConfig.ENTITY_ECOSYSTEM_ENABLED.get(), player.isSleeping(),
                        player.isPassenger(), player.isInWaterOrBubble(), distance, minimum)) {
                    NEXT_ATTEMPT.remove(player.getUUID());
                    continue;
                }
                long now = level.getGameTime();
                Long next = NEXT_ATTEMPT.get(player.getUUID());
                if (next == null) {
                    NEXT_ATTEMPT.put(player.getUUID(), now
                            + EncounterReliabilityPolicy.initialDelayTicks(nightmare));
                    continue;
                }
                if (now < next) continue;
                int nearby = nearbyThreatCount(level, player);
                if (nearby >= EncounterReliabilityPolicy.nearbyThreatLimit(nightmare)) {
                    NEXT_ATTEMPT.put(player.getUUID(), now + 400L);
                    continue;
                }
                if (spawnEncounter(level, player, nightmare, distance)) {
                    NEXT_ATTEMPT.put(player.getUUID(), now + EncounterReliabilityPolicy.cooldownTicks(
                            nightmare, player.getRandom().nextLong()));
                } else {
                    NEXT_ATTEMPT.put(player.getUUID(), now
                            + EncounterReliabilityPolicy.retryDelayTicks());
                }
            }
        }
    }

    private static int nearbyThreatCount(ServerLevel level, ServerPlayer player) {
        return level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(80.0D),
                ReliableEncounterManager::isOutlandsCreature).size();
    }

    private static boolean spawnEncounter(ServerLevel level, ServerPlayer player,
                                          boolean nightmare, double distanceFromSpawn) {
        boolean underground = player.getY() < level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                player.blockPosition().getX(), player.blockPosition().getZ()) - 5;
        List<EntityType<? extends Mob>> candidates;
        if (nightmare) {
            candidates = distanceFromSpawn >= 2_500.0D
                    ? List.of(OutlandsEntities.NIGHTMARE_HOUND.get(), OutlandsEntities.NIGHTMARE_WATCHER.get(),
                    OutlandsEntities.NIGHTMARE_FALSE_SURVIVOR.get(), OutlandsEntities.NIGHTMARE_UNBOUND.get(),
                    OutlandsEntities.NIGHTMARE_WARDENED.get())
                    : List.of(OutlandsEntities.NIGHTMARE_HOUND.get(), OutlandsEntities.NIGHTMARE_WATCHER.get(),
                    OutlandsEntities.NIGHTMARE_FALSE_SURVIVOR.get(), OutlandsEntities.NIGHTMARE_UNBOUND.get());
        } else if (underground) {
            candidates = List.of(OutlandsEntities.BURROWER.get(), OutlandsEntities.DREDGE.get(),
                    OutlandsEntities.CAVE_JAR.get(), OutlandsEntities.STALKER.get(),
                    OutlandsEntities.HUNTER.get(), OutlandsEntities.MIMIC.get(),
                    OutlandsEntities.OBSERVER.get(), OutlandsEntities.HOWLER.get());
        } else {
            candidates = List.of(OutlandsEntities.STALKER.get(), OutlandsEntities.HUNTER.get(),
                    OutlandsEntities.MIMIC.get(), OutlandsEntities.OBSERVER.get(),
                    OutlandsEntities.HOWLER.get(), OutlandsEntities.LURKER.get(),
                    OutlandsEntities.PILGRIM.get());
        }
        int offset = player.getRandom().nextInt(candidates.size());
        for (int index = 0; index < candidates.size(); index++) {
            EntityType<? extends Mob> type = candidates.get((index + offset) % candidates.size());
            if (distanceFromSpawn < minimumDistance(type, nightmare)) continue;
            if (spawnAtLoadedPosition(level, player, type, underground)) return true;
        }
        return false;
    }

    private static boolean spawnAtLoadedPosition(ServerLevel level, ServerPlayer player,
                                                 EntityType<? extends Mob> type, boolean underground) {
        for (int attempt = 0; attempt < 32; attempt++) {
            double angle = player.getRandom().nextDouble() * Math.PI * 2.0D;
            double radius = 18.0D + player.getRandom().nextDouble() * 14.0D;
            int x = Mth.floor(player.getX() + Math.cos(angle) * radius);
            int z = Mth.floor(player.getZ() + Math.sin(angle) * radius);
            if (!level.hasChunkAt(new BlockPos(x, Mth.floor(player.getY()), z))) continue;
            int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (!underground) {
                if (Math.abs(surfaceY - player.getY()) > 14.0D) continue;
                if (trySpawn(level, player, type, new BlockPos(x, surfaceY, z))) return true;
                continue;
            }
            int centerY = Mth.floor(player.getY());
            for (int step = 0; step <= 12; step++) {
                int y = centerY + (step == 0 ? 0 : (step % 2 == 0 ? step / 2 : -(step + 1) / 2));
                if (y <= level.getMinBuildHeight() || y >= level.getMaxBuildHeight() - 2) continue;
                if (trySpawn(level, player, type, new BlockPos(x, y, z))) return true;
            }
        }
        return false;
    }

    private static boolean trySpawn(ServerLevel level, ServerPlayer player,
                                    EntityType<? extends Mob> type, BlockPos pos) {
        if (!level.hasChunkAt(pos) || !level.getWorldBorder().isWithinBounds(pos)) return false;
        BlockPos floor = pos.below();
        BlockPos head = pos.above();
        if (!level.getFluidState(pos).isEmpty() || !level.getFluidState(head).isEmpty()
                || !level.getBlockState(floor).isSolidRender(level, floor)
                || !level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()
                || !level.getBlockState(head).getCollisionShape(level, head).isEmpty()) return false;
        if ((type == OutlandsEntities.LURKER.get() || type == OutlandsEntities.PILGRIM.get())
                && !level.getBiome(pos).is(net.minecraft.tags.BiomeTags.IS_FOREST)) return false;
        if (type == OutlandsEntities.CAVE_JAR.get() && pos.getY() > 48) return false;
        if (type == OutlandsEntities.BURROWER.get() && pos.getY() > 48) return false;
        if (type == OutlandsEntities.DREDGE.get() && pos.getY() > 80) return false;
        Mob mob = type.create(level);
        if (mob == null) return false;
        mob.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                player.getRandom().nextFloat() * 360.0F, 0.0F);
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
        if (!level.noCollision(mob, mob.getBoundingBox())) {
            mob.discard();
            return false;
        }
        mob.setTarget(player);
        mob.addTag("theoutlands_reliable_encounter");
        if (NightmareMode.isEnabled(level)) mob.addTag("theoutlands_nightmare_spawn");
        if (!level.addFreshEntity(mob)) {
            mob.discard();
            return false;
        }
        return true;
    }

    private static double minimumDistance(EntityType<?> type, boolean nightmare) {
        double minimum = 1_000.0D;
        if (type == OutlandsEntities.NIGHTMARE_HOUND.get()) minimum = 500.0D;
        else if (type == OutlandsEntities.NIGHTMARE_FALSE_SURVIVOR.get()) minimum = 750.0D;
        else if (type == OutlandsEntities.NIGHTMARE_WATCHER.get()) minimum = 1_000.0D;
        else if (type == OutlandsEntities.NIGHTMARE_UNBOUND.get()) minimum = 1_500.0D;
        else if (type == OutlandsEntities.NIGHTMARE_WARDENED.get()) minimum = 2_500.0D;
        else if (type == OutlandsEntities.HUNTER.get() || type == OutlandsEntities.MIMIC.get()
                || type == OutlandsEntities.OBSERVER.get() || type == OutlandsEntities.BURROWER.get()) minimum = 500.0D;
        else if (type == OutlandsEntities.HOWLER.get() || type == OutlandsEntities.PILGRIM.get()) minimum = 600.0D;
        else if (type == OutlandsEntities.CAVE_JAR.get()) minimum = 750.0D;
        else if (type == OutlandsEntities.DREDGE.get() || type == OutlandsEntities.STALKER.get()
                || type == OutlandsEntities.LURKER.get()) minimum = 250.0D;
        return nightmare ? NightmareBalancePolicy.nightmareMinimumSpawnDistance(minimum) : minimum;
    }

    private static boolean isOutlandsCreature(Mob mob) {
        EntityType<?> type = mob.getType();
        return type == OutlandsEntities.NULL.get() || type == OutlandsEntities.FEAR.get()
                || type == OutlandsEntities.DEATH.get() || type == OutlandsEntities.ALMIGHTY.get()
                || type == OutlandsEntities.NULL_APOSTLE.get() || type == OutlandsEntities.CAVE_JAR.get()
                || type == OutlandsEntities.STALKER.get() || type == OutlandsEntities.OBSERVER.get()
                || type == OutlandsEntities.HUNTER.get() || type == OutlandsEntities.BURROWER.get()
                || type == OutlandsEntities.MIMIC.get() || type == OutlandsEntities.STILLBORN_STATUE.get()
                || type == OutlandsEntities.AGITATED_ONE.get() || type == OutlandsEntities.LURKER.get()
                || type == OutlandsEntities.HOWLER.get() || type == OutlandsEntities.DREDGE.get()
                || type == OutlandsEntities.PILGRIM.get() || type == OutlandsEntities.CEILING_DWELLER.get()
                || type == OutlandsEntities.COLOSSUS.get() || type == OutlandsEntities.NIGHTMARE_WATCHER.get()
                || type == OutlandsEntities.NIGHTMARE_HOUND.get() || type == OutlandsEntities.NIGHTMARE_WARDENED.get()
                || type == OutlandsEntities.NIGHTMARE_FALSE_SURVIVOR.get()
                || type == OutlandsEntities.NIGHTMARE_UNBOUND.get();
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        NEXT_ATTEMPT.clear();
    }
}
