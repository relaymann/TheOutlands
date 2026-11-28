package com.relaymann.theoutlands.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.storage.loot.LootTable;

/** Deterministic, chunk-clipped layout builders used by the native structure piece. */
public final class OutlandsStructureFeature {
    private OutlandsStructureFeature() {}

    public static String chooseLayout(long seed, double distance, boolean forest,
                                      double configuredMinimum, double multiplier) {
        return chooseLayout(seed, distance, forest, configuredMinimum, multiplier, false);
    }

    public static String chooseLayout(long seed, double distance, boolean forest,
                                      double configuredMinimum, double multiplier, boolean nightmare) {
        return StructureLayoutPolicy.chooseLayout(seed, distance, forest, configuredMinimum, multiplier, nightmare);
    }

    public static void generateLayout(String id, WorldGenLevel level, int x, int surfaceY, int z,
                                      RandomSource random, BoundingBox clip) {
        ACTIVE_CLIP.set(clip);
        try {
            int coreX=x+19, coreZ=z+19;
            boolean majorLoreSite = isMajorLoreSite(id);
            if (majorLoreSite) expand(id,level,x,surfaceY,z);
            switch(id) {
                case "cabin" -> cabin(level,coreX,surfaceY,coreZ,random);
                case "tower" -> tower(level,coreX,surfaceY,coreZ,random);
                case "bunker" -> bunker(level,coreX,surfaceY,coreZ,random);
                case "shrine" -> shrine(level,coreX,surfaceY,coreZ,random);
                case "observatory" -> observatory(level,coreX,surfaceY,coreZ,random);
                case "archive" -> archive(level,coreX,surfaceY,coreZ,random);
                case "research_facility" -> researchFacility(level,coreX,surfaceY,coreZ,random);
                case "apostle_cathedral" -> apostleCathedral(level,coreX,surfaceY,coreZ,random);
                case "forsaken_settlement" -> forsakenSettlement(level,coreX,surfaceY,coreZ,random);
                case "last_outpost" -> lastOutpost(level,coreX,surfaceY,coreZ,random);
                case "forgotten_station" -> forgottenStation(level,coreX,surfaceY,coreZ,random);
                case "null_chamber" -> nullChamber(level,coreX,surfaceY,coreZ,random);
                case "hollow_crypt" -> hollowCrypt(level,coreX,surfaceY,coreZ,random);
                case "boundary_monument" -> boundaryMonument(level,coreX,surfaceY,coreZ,random);
                case "nightmare_containment" -> nightmareContainment(level,coreX,surfaceY,coreZ,random);
                case "blood_moon_shrine" -> bloodMoonShrine(level,coreX,surfaceY,coreZ,random);
                case "nightmare_outpost" -> nightmareOutpost(level,coreX,surfaceY,coreZ,random);
                case "black_site" -> blackSite(level,coreX,surfaceY,coreZ,random);
                case "ranger_station" -> rangerStation(level,coreX,surfaceY,coreZ,random);
                case "mining_operation" -> miningOperation(level,coreX,surfaceY,coreZ,random);
                case "ruined_settlement" -> ruinedSettlement(level,coreX,surfaceY,coreZ,random);
                case "observation_tower" -> observationTower(level,coreX,surfaceY,coreZ,random);
                case "subterranean_complex" -> subterraneanComplex(level,coreX,surfaceY,coreZ,random);
                case "nightmare_signal_hollow" -> nightmareSignalHollow(level,coreX,surfaceY,coreZ,random);
                case "first_expedition_station" -> firstExpeditionStation(level,coreX,surfaceY,coreZ,random);
                case "pre_village_ruin" -> preVillageRuin(level,coreX,surfaceY,coreZ,random);
                case "impossible_cartography_site" -> impossibleCartographySite(level,coreX,surfaceY,coreZ,random);
                case "strata_archive" -> strataArchive(level,coreX,surfaceY,coreZ,random);
                case "orb_field_office" -> orbFieldOffice(level,coreX,surfaceY,coreZ,random);
                case "orb_signal_station" -> orbSignalStation(level,coreX,surfaceY,coreZ,random);
                case "first_station" -> firstStation(level,coreX,surfaceY,coreZ,random);
                case "sunken_archive" -> sunkenArchive(level,coreX,surfaceY,coreZ,random);
                case "hollow_cathedral" -> hollowCathedral(level,coreX,surfaceY,coreZ,random);
                case "observation_complex" -> observationComplex(level,coreX,surfaceY,coreZ,random);
                case "origin_chamber" -> originChamber(level,coreX,surfaceY,coreZ,random);
                default -> { return; }
            }
            if (!majorLoreSite) expand(id,level,x,surfaceY,z);
            if (!isNewExplorationSite(id)) hiddenCache(id,level,x,surfaceY,z,random);
            applyVariations(id,level,x,surfaceY,z,random);
            StructureInteriorDressing.apply(id,level,x,surfaceY,z,random,clip);
        } finally {
            ACTIVE_CLIP.remove();
        }
    }

    private static void expand(String id,WorldGenLevel l,int x,int y,int z) {
        switch(id) {
            case "cabin" -> {
                yard(l,x,y,z,Blocks.OAK_FENCE.defaultBlockState());
                shed(l,x+3,y,z+3,Blocks.SPRUCE_PLANKS.defaultBlockState());
                pathX(l,x+10,y,z+23,18,Blocks.GRAVEL.defaultBlockState());
            }
            case "tower" -> {
                yard(l,x,y,z,Blocks.SPRUCE_FENCE.defaultBlockState());
                room(l,x+3,y,z+3,11,9,3,Blocks.COBBLESTONE.defaultBlockState(),Blocks.OAK_PLANKS.defaultBlockState(),Blocks.SPRUCE_PLANKS.defaultBlockState());
                pathX(l,x+14,y,z+23,16,Blocks.COARSE_DIRT.defaultBlockState());
            }
            case "bunker" -> {
                int d=y-14;
                room(l,x+2,d,z+18,12,10,4,Blocks.POLISHED_DEEPSLATE.defaultBlockState(),Blocks.CRACKED_STONE_BRICKS.defaultBlockState(),Blocks.STONE_BRICKS.defaultBlockState());
                room(l,x+34,d,z+18,12,10,4,Blocks.POLISHED_DEEPSLATE.defaultBlockState(),Blocks.CRACKED_STONE_BRICKS.defaultBlockState(),Blocks.STONE_BRICKS.defaultBlockState());
                hallX(l,x+14,d,z+22,20,Blocks.DEEPSLATE_BRICKS.defaultBlockState());
            }
            case "shrine" -> {
                courtyard(l,x,y,z,Blocks.CRACKED_STONE_BRICKS.defaultBlockState());
                for(int[] q:new int[][]{{4,4},{40,4},{4,40},{40,40}})obelisk(l,x+q[0],y,z+q[1],5,Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
            }
            case "observatory" -> {
                ring(l,x,y,z,24,Blocks.DEEPSLATE_BRICKS.defaultBlockState());
                for(int[] q:new int[][]{{5,5},{40,5},{5,40},{40,40}})obelisk(l,x+q[0],y,z+q[1],7,Blocks.BLACKSTONE.defaultBlockState());
            }
            case "archive" -> {
                int d=y-27;
                room(l,x+2,d,z+18,12,10,5,Blocks.DEEPSLATE_BRICKS.defaultBlockState(),Blocks.BOOKSHELF.defaultBlockState(),Blocks.POLISHED_DEEPSLATE.defaultBlockState());
                room(l,x+34,d,z+18,12,10,5,Blocks.DEEPSLATE_BRICKS.defaultBlockState(),Blocks.BOOKSHELF.defaultBlockState(),Blocks.POLISHED_DEEPSLATE.defaultBlockState());
                hallX(l,x+14,d,z+22,20,Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState());
            }
            case "orb_field_office" -> {
                int d=y-16;
                room(l,x+3,d,z+3,42,42,6,Blocks.POLISHED_ANDESITE.defaultBlockState(),Blocks.GRAY_CONCRETE.defaultBlockState(),Blocks.IRON_BLOCK.defaultBlockState());
                room(l,x+7,d+1,z+7,12,12,4,Blocks.IRON_BLOCK.defaultBlockState(),Blocks.POLISHED_ANDESITE.defaultBlockState(),Blocks.IRON_BLOCK.defaultBlockState());
                room(l,x+27,d+1,z+7,12,12,4,Blocks.IRON_BLOCK.defaultBlockState(),Blocks.POLISHED_ANDESITE.defaultBlockState(),Blocks.IRON_BLOCK.defaultBlockState());
                room(l,x+7,d+1,z+27,12,12,4,Blocks.IRON_BLOCK.defaultBlockState(),Blocks.POLISHED_ANDESITE.defaultBlockState(),Blocks.IRON_BLOCK.defaultBlockState());
                room(l,x+27,d+1,z+27,12,12,4,Blocks.IRON_BLOCK.defaultBlockState(),Blocks.POLISHED_ANDESITE.defaultBlockState(),Blocks.IRON_BLOCK.defaultBlockState());
                hallX(l,x+19,d+1,z+22,8,Blocks.IRON_BARS.defaultBlockState());
                p(l,x+23,d+2,z+23,Blocks.REDSTONE_LAMP.defaultBlockState());
                p(l,x+23,d+3,z+23,Blocks.LIGHTNING_ROD.defaultBlockState());
            }
            case "first_station" -> {
                room(l,x+5,y-5,z+7,38,34,6,Blocks.COBBLESTONE.defaultBlockState(),Blocks.SPRUCE_PLANKS.defaultBlockState(),Blocks.SPRUCE_PLANKS.defaultBlockState());
                p(l,x+23,y-4,z+23,Blocks.CAMPFIRE.defaultBlockState());
            }
            case "sunken_archive" -> {
                room(l,x+3,y-36,z+3,42,42,8,Blocks.PRISMARINE_BRICKS.defaultBlockState(),Blocks.DEEPSLATE_TILES.defaultBlockState(),Blocks.DARK_PRISMARINE.defaultBlockState());
                room(l,x+11,y-35,z+11,26,26,6,Blocks.CUT_COPPER.defaultBlockState(),Blocks.DEEPSLATE_BRICKS.defaultBlockState(),Blocks.DARK_PRISMARINE.defaultBlockState());
                for(int[] q:new int[][]{{8,8},{39,8},{8,39},{39,39}}) obelisk(l,x+q[0],y-35,z+q[1],7,Blocks.PRISMARINE.defaultBlockState());
            }
            case "hollow_cathedral" -> {
                room(l,x+4,y-8,z+4,40,40,15,Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(),Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState(),Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
                for(int[] q:new int[][]{{8,8},{39,8},{8,39},{39,39}}) obelisk(l,x+q[0],y-7,z+q[1],13,Blocks.BLACKSTONE.defaultBlockState());
                p(l,x+23,y-6,z+23,Blocks.SCULK_CATALYST.defaultBlockState());
            }
            case "observation_complex" -> {
                room(l,x+2,y-22,z+2,44,44,7,Blocks.DEEPSLATE_BRICKS.defaultBlockState(),Blocks.POLISHED_ANDESITE.defaultBlockState(),Blocks.DEEPSLATE_TILES.defaultBlockState());
                room(l,x+14,y-21,z+14,20,20,6,Blocks.IRON_BLOCK.defaultBlockState(),Blocks.TINTED_GLASS.defaultBlockState(),Blocks.IRON_BLOCK.defaultBlockState());
                p(l,x+23,y-20,z+23,Blocks.REDSTONE_LAMP.defaultBlockState());
            }
            case "origin_chamber" -> {
                room(l,x+2,y-38,z+2,44,44,10,Blocks.ANCIENT_DEBRIS.defaultBlockState(),Blocks.CRYING_OBSIDIAN.defaultBlockState(),Blocks.POLISHED_DEEPSLATE.defaultBlockState());
                room(l,x+10,y-37,z+10,28,28,8,Blocks.CRYING_OBSIDIAN.defaultBlockState(),Blocks.BLACKSTONE.defaultBlockState(),Blocks.DEEPSLATE_TILES.defaultBlockState());
                for(int[] q:new int[][]{{8,8},{39,8},{8,39},{39,39}}) obelisk(l,x+q[0],y-37,z+q[1],9,Blocks.REINFORCED_DEEPSLATE.defaultBlockState());
                p(l,x+23,y-36,z+23,Blocks.RESPAWN_ANCHOR.defaultBlockState());
            }
            case "orb_signal_station" -> {
                int d=y-32;
                room(l,x+2,d,z+2,44,44,8,Blocks.DEEPSLATE_BRICKS.defaultBlockState(),Blocks.POLISHED_DEEPSLATE.defaultBlockState(),Blocks.DEEPSLATE_TILES.defaultBlockState());
                room(l,x+12,d+1,z+12,22,22,7,Blocks.CRYING_OBSIDIAN.defaultBlockState(),Blocks.BLACKSTONE.defaultBlockState(),Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
                for(int[] q:new int[][]{{8,8},{37,8},{8,37},{37,37}}) {
                    obelisk(l,x+q[0],d+1,z+q[1],7,Blocks.COPPER_BLOCK.defaultBlockState());
                    p(l,x+q[0],d+8,z+q[1],Blocks.LIGHTNING_ROD.defaultBlockState());
                }
                for(int a=14;a<=32;a+=6) {
                    p(l,x+a,d+2,z+23,Blocks.AMETHYST_BLOCK.defaultBlockState());
                    p(l,x+23,d+2,z+a,Blocks.AMETHYST_BLOCK.defaultBlockState());
                }
                p(l,x+23,d+2,z+23,Blocks.SCULK_CATALYST.defaultBlockState());
                p(l,x+23,d+3,z+23,Blocks.RESPAWN_ANCHOR.defaultBlockState());
            }
            case "research_facility" -> {
                int d=y-12;
                room(l,x+2,d,z+18,12,12,4,Blocks.IRON_BLOCK.defaultBlockState(),Blocks.POLISHED_ANDESITE.defaultBlockState(),Blocks.IRON_BLOCK.defaultBlockState());
                room(l,x+34,d,z+18,12,12,4,Blocks.IRON_BLOCK.defaultBlockState(),Blocks.POLISHED_ANDESITE.defaultBlockState(),Blocks.IRON_BLOCK.defaultBlockState());
                room(l,x+18,d,z+2,12,12,4,Blocks.IRON_BLOCK.defaultBlockState(),Blocks.POLISHED_ANDESITE.defaultBlockState(),Blocks.IRON_BLOCK.defaultBlockState());
                room(l,x+18,d,z+34,12,12,4,Blocks.IRON_BLOCK.defaultBlockState(),Blocks.POLISHED_ANDESITE.defaultBlockState(),Blocks.IRON_BLOCK.defaultBlockState());
                hallX(l,x+14,d,z+23,20,Blocks.IRON_BLOCK.defaultBlockState());
                hallZ(l,x+23,d,z+14,20,Blocks.IRON_BLOCK.defaultBlockState());
            }
            case "apostle_cathedral" -> {
                room(l,x+3,y,z+3,13,38,8,Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(),Blocks.CRACKED_STONE_BRICKS.defaultBlockState(),Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
                room(l,x+32,y,z+3,13,38,8,Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(),Blocks.CRACKED_STONE_BRICKS.defaultBlockState(),Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
                hallZ(l,x+23,y,z+2,44,Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
                for(int a=8;a<40;a+=8)obelisk(l,x+22,y,z+a,7,Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState());
            }
            case "forsaken_settlement" -> {
                house(l,x+2,y,z+2); house(l,x+35,y,z+2); house(l,x+2,y,z+35); house(l,x+35,y,z+35);
                pathX(l,x+8,y,z+23,32,Blocks.DIRT_PATH.defaultBlockState());
                pathZ(l,x+23,y,z+8,32,Blocks.DIRT_PATH.defaultBlockState());
                well(l,x+20,y,z+20);
            }
            case "last_outpost" -> {
                yard(l,x,y,z,Blocks.COBBLESTONE_WALL.defaultBlockState());
                for(int[] q:new int[][]{{3,3},{40,3},{3,40},{40,40}})watchPost(l,x+q[0],y,z+q[1]);
                room(l,x+18,y,z+18,12,12,4,Blocks.COBBLESTONE.defaultBlockState(),Blocks.SPRUCE_PLANKS.defaultBlockState(),Blocks.SPRUCE_PLANKS.defaultBlockState());
                pathX(l,x+12,y,z+23,6,Blocks.COARSE_DIRT.defaultBlockState());
            }
            case "forgotten_station" -> {
                int d=y-10;
                hallX(l,x+1,d,z+22,46,Blocks.POLISHED_ANDESITE.defaultBlockState());
                for(int a=1;a<47;a++){p(l,x+a,d+1,z+20,Blocks.RAIL.defaultBlockState());p(l,x+a,d+1,z+26,Blocks.RAIL.defaultBlockState());}
                room(l,x+2,d,z+3,12,12,4,Blocks.DEEPSLATE_BRICKS.defaultBlockState(),Blocks.STONE_BRICKS.defaultBlockState(),Blocks.POLISHED_ANDESITE.defaultBlockState());
                room(l,x+34,d,z+33,12,12,4,Blocks.DEEPSLATE_BRICKS.defaultBlockState(),Blocks.STONE_BRICKS.defaultBlockState(),Blocks.POLISHED_ANDESITE.defaultBlockState());
            }
            case "null_chamber" -> {
                int d=y-20;
                room(l,x+10,d,z+10,28,28,6,Blocks.BLACKSTONE.defaultBlockState(),Blocks.POLISHED_DEEPSLATE.defaultBlockState(),Blocks.BLACKSTONE.defaultBlockState());
                for(int[] q:new int[][]{{13,13},{34,13},{13,34},{34,34}})obelisk(l,x+q[0],d,z+q[1],5,Blocks.BLACKSTONE.defaultBlockState());
                p(l,x+23,d+1,z+23,Blocks.CRYING_OBSIDIAN.defaultBlockState());
            }
            case "hollow_crypt" -> {
                int d=y-24;
                for(int ix=0;ix<3;ix++)for(int iz=0;iz<3;iz++){
                    int rx=x+2+ix*15, rz=z+2+iz*15;
                    room(l,rx,d,rz,11,11,4,Blocks.DEEPSLATE_BRICKS.defaultBlockState(),Blocks.POLISHED_DEEPSLATE.defaultBlockState(),Blocks.DEEPSLATE_BRICKS.defaultBlockState());
                    p(l,rx+5,d+1,rz+5,Blocks.CRYING_OBSIDIAN.defaultBlockState());
                }
                hallX(l,x+2,d,z+23,44,Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState());
                hallZ(l,x+23,d,z+2,44,Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState());
            }
            case "boundary_monument" -> {
                ring(l,x,y,z,23,Blocks.CRACKED_STONE_BRICKS.defaultBlockState());
                for(int[] q:new int[][]{{4,4},{40,4},{4,40},{40,40},{22,3},{22,42},{3,22},{42,22}})
                    obelisk(l,x+q[0],y,z+q[1],8,Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
            }
            case "nightmare_containment" -> {
                int d=y-18;
                room(l,x+2,d,z+2,13,13,5,Blocks.IRON_BLOCK.defaultBlockState(),Blocks.POLISHED_DEEPSLATE.defaultBlockState(),Blocks.IRON_BLOCK.defaultBlockState());
                room(l,x+33,d,z+2,13,13,5,Blocks.IRON_BLOCK.defaultBlockState(),Blocks.POLISHED_DEEPSLATE.defaultBlockState(),Blocks.IRON_BLOCK.defaultBlockState());
                room(l,x+2,d,z+33,13,13,5,Blocks.IRON_BLOCK.defaultBlockState(),Blocks.POLISHED_DEEPSLATE.defaultBlockState(),Blocks.IRON_BLOCK.defaultBlockState());
                room(l,x+33,d,z+33,13,13,5,Blocks.IRON_BLOCK.defaultBlockState(),Blocks.POLISHED_DEEPSLATE.defaultBlockState(),Blocks.IRON_BLOCK.defaultBlockState());
                hallX(l,x+15,d,z+23,18,Blocks.IRON_BARS.defaultBlockState());
                hallZ(l,x+23,d,z+15,18,Blocks.IRON_BARS.defaultBlockState());
                p(l,x+23,d+1,z+23,Blocks.CRYING_OBSIDIAN.defaultBlockState());
                p(l,x+23,d+2,z+23,Blocks.REDSTONE_LAMP.defaultBlockState());
            }
            case "blood_moon_shrine" -> {
                courtyard(l,x,y,z,Blocks.RED_NETHER_BRICKS.defaultBlockState());
                ring(l,x,y,z,19,Blocks.BLACKSTONE.defaultBlockState());
                for(int[] q:new int[][]{{5,5},{39,5},{5,39},{39,39}})
                    obelisk(l,x+q[0],y,z+q[1],8,Blocks.CRYING_OBSIDIAN.defaultBlockState());
                p(l,x+23,y+1,z+23,Blocks.REDSTONE_LAMP.defaultBlockState());
                p(l,x+23,y+2,z+23,Blocks.CHAIN.defaultBlockState());
            }
            case "nightmare_outpost" -> {
                yard(l,x,y,z,Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState());
                for(int[] q:new int[][]{{3,3},{40,3},{3,40},{40,40}}) watchPost(l,x+q[0],y,z+q[1]);
                room(l,x+16,y,z+16,16,16,5,Blocks.DEEPSLATE_BRICKS.defaultBlockState(),
                        Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState(),Blocks.DEEPSLATE_BRICKS.defaultBlockState());
                room(l,x+3,y,z+18,10,8,4,Blocks.COBBLED_DEEPSLATE.defaultBlockState(),
                        Blocks.POLISHED_DEEPSLATE.defaultBlockState(),Blocks.COBBLED_DEEPSLATE.defaultBlockState());
                pathX(l,x+12,y,z+24,20,Blocks.COARSE_DIRT.defaultBlockState());
            }
            case "black_site" -> {
                int d=y-30;
                room(l,x+4,d,z+4,40,40,7,Blocks.POLISHED_DEEPSLATE.defaultBlockState(),
                        Blocks.DEEPSLATE_TILES.defaultBlockState(),Blocks.POLISHED_DEEPSLATE.defaultBlockState());
                room(l,x+8,d+1,z+8,10,10,4,Blocks.IRON_BLOCK.defaultBlockState(),
                        Blocks.POLISHED_ANDESITE.defaultBlockState(),Blocks.IRON_BLOCK.defaultBlockState());
                room(l,x+30,d+1,z+8,10,10,4,Blocks.IRON_BLOCK.defaultBlockState(),
                        Blocks.POLISHED_ANDESITE.defaultBlockState(),Blocks.IRON_BLOCK.defaultBlockState());
                room(l,x+8,d+1,z+30,10,10,4,Blocks.IRON_BLOCK.defaultBlockState(),
                        Blocks.POLISHED_ANDESITE.defaultBlockState(),Blocks.IRON_BLOCK.defaultBlockState());
                hallX(l,x+18,d+1,z+23,12,Blocks.IRON_BARS.defaultBlockState());
                p(l,x+23,d+2,z+23,Blocks.CRYING_OBSIDIAN.defaultBlockState());
                for(int[] q:new int[][]{{7,7},{40,7},{7,40},{40,40}})
                    p(l,x+q[0],d+1,z+q[1],Blocks.REDSTONE_LAMP.defaultBlockState());
            }
        }
    }

    private static void orbFieldOffice(WorldGenLevel l,int x,int surface,int z,RandomSource r) {
        int ox=x-19, oz=z-19, floor=surface-4;
        room(l,ox+5,floor,oz+5,38,38,6,Blocks.IRON_BLOCK.defaultBlockState(),Blocks.GRAY_CONCRETE.defaultBlockState(),Blocks.IRON_BLOCK.defaultBlockState());
        for(int[] q:new int[][]{{9,9},{34,9},{9,34},{34,34}}) {
            p(l,ox+q[0],floor+1,oz+q[1],Blocks.IRON_BARS.defaultBlockState());
            p(l,ox+q[0],floor+2,oz+q[1],Blocks.REDSTONE_LAMP.defaultBlockState());
        }
        p(l,ox+23,floor+1,oz+23,Blocks.LECTERN.defaultBlockState());
        p(l,ox+16,floor+1,oz+23,Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        p(l,ox+30,floor+1,oz+23,Blocks.BARREL.defaultBlockState());
        p(l,ox+23,floor+1,oz+15,Blocks.CAULDRON.defaultBlockState());
        for(int yy=floor-1;yy>=surface-13;yy--) {
            for(int dx=-1;dx<=1;dx++) for(int dz=-1;dz<=1;dz++) air(l,ox+23+dx,yy,oz+23+dz);
            p(l,ox+23,yy,oz+23,Blocks.CHAIN.defaultBlockState());
        }
        chest(l,ox+23,floor+1,oz+31,"theoutlands:structures/orb_field_office",r);
    }

    private static void orbSignalStation(WorldGenLevel l,int x,int surface,int z,RandomSource r) {
        int ox=x-19, oz=z-19, floor=surface-32;
        room(l,ox+3,floor,oz+3,42,42,8,Blocks.DEEPSLATE_BRICKS.defaultBlockState(),Blocks.POLISHED_DEEPSLATE.defaultBlockState(),Blocks.DEEPSLATE_TILES.defaultBlockState());
        room(l,ox+12,floor+1,oz+12,24,24,8,Blocks.CRYING_OBSIDIAN.defaultBlockState(),Blocks.BLACKSTONE.defaultBlockState(),Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
        for(int[] q:new int[][]{{8,8},{37,8},{8,37},{37,37}}) obelisk(l,ox+q[0],floor+1,oz+q[1],7,Blocks.COPPER_BLOCK.defaultBlockState());
        for(int a=15;a<=33;a+=6) {
            p(l,ox+a,floor+2,oz+23,Blocks.AMETHYST_BLOCK.defaultBlockState());
            p(l,ox+23,floor+2,oz+a,Blocks.AMETHYST_BLOCK.defaultBlockState());
        }
        p(l,ox+23,floor+2,oz+23,Blocks.SCULK_CATALYST.defaultBlockState());
        chest(l,ox+23,floor+1,oz+34,"theoutlands:structures/orb_signal_station",r);
    }

    private static boolean isMajorLoreSite(String id) {
        return id.equals("first_station") || id.equals("sunken_archive")
                || id.equals("hollow_cathedral") || id.equals("observation_complex")
                || id.equals("origin_chamber");
    }

    private static boolean isNewExplorationSite(String id) {
        return id.equals("ranger_station") || id.equals("mining_operation")
                || id.equals("ruined_settlement") || id.equals("observation_tower")
                || id.equals("subterranean_complex") || id.equals("nightmare_signal_hollow")
                || id.equals("orb_field_office") || id.equals("orb_signal_station") || id.equals("first_station") || id.equals("sunken_archive") || id.equals("hollow_cathedral") || id.equals("observation_complex") || id.equals("origin_chamber");
    }

    private static void rangerStation(WorldGenLevel l,int x,int y,int z,RandomSource r) {
        room(l,(x-19)+5,y,(z-19)+7,18,14,5,Blocks.SPRUCE_LOG.defaultBlockState(),Blocks.SPRUCE_PLANKS.defaultBlockState(),Blocks.SPRUCE_PLANKS.defaultBlockState());
        room(l,(x-19)+27,y,(z-19)+8,12,10,4,Blocks.COBBLESTONE.defaultBlockState(),Blocks.COARSE_DIRT.defaultBlockState(),Blocks.SPRUCE_PLANKS.defaultBlockState());
        p(l,(x-19)+13,y+1,(z-19)+7,Blocks.SPRUCE_DOOR.defaultBlockState());
        p(l,(x-19)+9,y+1,(z-19)+10,Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        p(l,(x-19)+18,y+1,(z-19)+16,Blocks.CAMPFIRE.defaultBlockState());
        p(l,(x-19)+32,y+1,(z-19)+12,Blocks.BARREL.defaultBlockState());
        watchPost(l,(x-19)+23,y,(z-19)+23);
        pathX(l,(x-19)+19,y,(z-19)+23,15,Blocks.DIRT_PATH.defaultBlockState());
    }

    private static void miningOperation(WorldGenLevel l,int x,int y,int z,RandomSource r) {
        int d=y-18;
        room(l,(x-19)+3,d,(z-19)+4,18,15,5,Blocks.COBBLED_DEEPSLATE.defaultBlockState(),Blocks.POLISHED_DEEPSLATE.defaultBlockState(),Blocks.DEEPSLATE_BRICKS.defaultBlockState());
        room(l,(x-19)+27,d,(z-19)+29,17,14,5,Blocks.DEEPSLATE_BRICKS.defaultBlockState(),Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState(),Blocks.DEEPSLATE_BRICKS.defaultBlockState());
        hallX(l,(x-19)+18,d,(z-19)+22,12,Blocks.POLISHED_DEEPSLATE.defaultBlockState());
        for(int i=0;i<28;i++) { p(l,(x-19)+10+i,d+1,(z-19)+22,Blocks.RAIL.defaultBlockState()); if(i%7==0) p(l,(x-19)+10+i,d+2,(z-19)+21,Blocks.CHAIN.defaultBlockState()); }
        for(int h=1;h<18;h++) { air(l,(x-19)+23,y-h,(z-19)+23); if(h%2==0) p(l,(x-19)+22,y-h,(z-19)+23,Blocks.LADDER.defaultBlockState()); }
        p(l,(x-19)+23,y-18,(z-19)+23,Blocks.RAIL.defaultBlockState());
        p(l,(x-19)+8,d+1,(z-19)+8,Blocks.FURNACE.defaultBlockState());
        p(l,(x-19)+11,d+1,(z-19)+8,Blocks.BARREL.defaultBlockState());
        p(l,(x-19)+32,d+1,(z-19)+34,Blocks.COBWEB.defaultBlockState());
        if(r.nextBoolean()) p(l,(x-19)+35,d+1,(z-19)+36,Blocks.TNT.defaultBlockState());
    }

    private static void ruinedSettlement(WorldGenLevel l,int x,int y,int z,RandomSource r) {
        house(l,(x-19)+2,y,(z-19)+2); house(l,(x-19)+34,y,(z-19)+3); house(l,(x-19)+3,y,(z-19)+34);
        room(l,(x-19)+34,y,(z-19)+34,10,8,3,Blocks.MOSSY_COBBLESTONE.defaultBlockState(),Blocks.COARSE_DIRT.defaultBlockState(),Blocks.AIR.defaultBlockState());
        for(int i=0;i<26;i++) {
            int px=(x-19)+4+r.nextInt(40), pz=(z-19)+4+r.nextInt(40);
            if(r.nextBoolean()) p(l,px,y+1,pz,Blocks.COBWEB.defaultBlockState());
            else p(l,px,y+1,pz,Blocks.MOSSY_COBBLESTONE.defaultBlockState());
        }
        well(l,(x-19)+21,y,(z-19)+21);
        pathX(l,(x-19)+9,y,(z-19)+24,30,Blocks.COARSE_DIRT.defaultBlockState());
        pathZ(l,(x-19)+24,y,(z-19)+9,30,Blocks.COARSE_DIRT.defaultBlockState());
    }

    private static void observationTower(WorldGenLevel l,int x,int y,int z,RandomSource r) {
        for(int h=1;h<=12;h++) p(l,(x-19)+23,y+h,(z-19)+23,Blocks.SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS,Direction.Axis.Y));
        for(int a=-5;a<=5;a++) for(int b=-5;b<=5;b++) if(a*a+b*b<=25) {
            p(l,(x-19)+23+a,y+8,(z-19)+23+b,Blocks.SPRUCE_PLANKS.defaultBlockState());
            p(l,(x-19)+23+a,y+12,(z-19)+23+b,Blocks.SPRUCE_PLANKS.defaultBlockState());
        }
        for(int h=1;h<=12;h++) p(l,(x-19)+24,y+h,(z-19)+23,Blocks.LADDER.defaultBlockState());
        p(l,(x-19)+23,y+9,(z-19)+23,Blocks.BARREL.defaultBlockState());
        for(int[] q:new int[][]{{-5,-5},{5,-5},{-5,5},{5,5}})
            for(int h=1;h<=10;h++) p(l,(x-19)+23+q[0],y+h,(z-19)+23+q[1],Blocks.SPRUCE_LOG.defaultBlockState());
    }

    private static void subterraneanComplex(WorldGenLevel l,int x,int y,int z,RandomSource r) {
        int d=y-26;
        room(l,(x-19)+14,d,(z-19)+14,20,20,7,Blocks.POLISHED_DEEPSLATE.defaultBlockState(),Blocks.DEEPSLATE_TILES.defaultBlockState(),Blocks.DEEPSLATE_BRICKS.defaultBlockState());
        room(l,(x-19)+2,d,(z-19)+17,10,12,5,Blocks.DEEPSLATE_BRICKS.defaultBlockState(),Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState(),Blocks.DEEPSLATE_BRICKS.defaultBlockState());
        room(l,(x-19)+36,d,(z-19)+17,10,12,5,Blocks.DEEPSLATE_BRICKS.defaultBlockState(),Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState(),Blocks.DEEPSLATE_BRICKS.defaultBlockState());
        hallX(l,(x-19)+12,d,(z-19)+23,24,Blocks.POLISHED_DEEPSLATE.defaultBlockState());
        hallZ(l,(x-19)+23,d,(z-19)+12,24,Blocks.POLISHED_DEEPSLATE.defaultBlockState());
        for(int i=0;i<8;i++) {
            int px=(x-19)+18+r.nextInt(12), pz=(z-19)+18+r.nextInt(12);
            p(l,px,d+1,pz,r.nextBoolean()?Blocks.IRON_BARS.defaultBlockState():Blocks.CHAIN.defaultBlockState());
        }
        for(int h=1;h<26;h++) { air(l,(x-19)+23,y-h,(z-19)+23); if(h%2==0) p(l,(x-19)+22,y-h,(z-19)+23,Blocks.LADDER.defaultBlockState()); }
        p(l,(x-19)+23,d+1,(z-19)+23,Blocks.CRYING_OBSIDIAN.defaultBlockState());
    }

    private static void courtyard(WorldGenLevel l,int x,int y,int z,BlockState block) {
        for(int a=3;a<45;a++)for(int b=3;b<45;b++) {
            if(a==3||a==44||b==3||b==44||(a%8==0&&b%8==0)) p(l,x+a,y,z+b,block);
        }
    }
    private static void ring(WorldGenLevel l,int x,int y,int z,int radius,BlockState block) {
        int cx=x+24,cz=z+24;
        int outer=radius*radius,inner=Math.max(0,radius-2)*Math.max(0,radius-2);
        for(int dx=-radius;dx<=radius;dx++)for(int dz=-radius;dz<=radius;dz++) {
            int distance=dx*dx+dz*dz;
            if(distance<=outer&&distance>=inner) p(l,cx+dx,y,cz+dz,block);
        }
    }
    private static void yard(WorldGenLevel l,int x,int y,int z,BlockState fence) {
        for(int a=2;a<46;a++){p(l,x+a,y+1,z+2,fence);p(l,x+a,y+1,z+45,fence);p(l,x+2,y+1,z+a,fence);p(l,x+45,y+1,z+a,fence);}
        for(int a=22;a<=25;a++)air(l,x+a,y+1,z+2);
    }
    private static void room(WorldGenLevel l,int x,int y,int z,int w,int d,int h,BlockState wall,BlockState floor,BlockState roof) {
        for(int a=0;a<w;a++)for(int b=0;b<d;b++){
            p(l,x+a,y,z+b,floor);
            p(l,x+a,y+h,z+b,roof);
            for(int v=1;v<h;v++){
                boolean edge=a==0||a==w-1||b==0||b==d-1;
                if(edge)p(l,x+a,y+v,z+b,wall);else air(l,x+a,y+v,z+b);
            }
        }
        // Doorways are left open by the room caller where required.
    }
    private static void hallX(WorldGenLevel l,int x,int y,int z,int length,BlockState block) {
        for(int a=0;a<length;a++)for(int b=-2;b<=2;b++){
            p(l,x+a,y,z+b,block);
            if(Math.abs(b)==2)for(int h=1;h<=3;h++)p(l,x+a,y+h,z+b,block);
        }
    }
    private static void hallZ(WorldGenLevel l,int x,int y,int z,int length,BlockState block) {
        for(int b=0;b<length;b++)for(int a=-2;a<=2;a++){
            p(l,x+a,y,z+b,block);
            if(Math.abs(a)==2)for(int h=1;h<=3;h++)p(l,x+a,y+h,z+b,block);
        }
    }
    private static void pathX(WorldGenLevel l,int x,int y,int z,int length,BlockState block){for(int a=0;a<length;a++)for(int b=-1;b<=1;b++)p(l,x+a,y,z+b,block);}
    private static void pathZ(WorldGenLevel l,int x,int y,int z,int length,BlockState block){for(int b=0;b<length;b++)for(int a=-1;a<=1;a++)p(l,x+a,y,z+b,block);}
    private static void obelisk(WorldGenLevel l,int x,int y,int z,int h,BlockState block){for(int v=0;v<=h;v++)p(l,x,y+v,z,block);}
    private static void shed(WorldGenLevel l,int x,int y,int z,BlockState wall){room(l,x,y,z,10,8,3,wall,Blocks.COBBLESTONE.defaultBlockState(),Blocks.SPRUCE_SLAB.defaultBlockState());}
    private static void house(WorldGenLevel l,int x,int y,int z){
        room(l,x,y,z,9,9,4,Blocks.OAK_LOG.defaultBlockState(),Blocks.OAK_PLANKS.defaultBlockState(),Blocks.SPRUCE_PLANKS.defaultBlockState());
        p(l,x+4,y+1,z,Blocks.OAK_DOOR.defaultBlockState());
        p(l,x+2,y+2,z+2,Blocks.GLASS_PANE.defaultBlockState());
        p(l,x+6,y+2,z+6,Blocks.BARREL.defaultBlockState());
    }
    private static void well(WorldGenLevel l,int x,int y,int z){
        for(int a=0;a<5;a++)for(int b=0;b<5;b++)if(a==0||a==4||b==0||b==4)p(l,x+a,y+1,z+b,Blocks.MOSSY_COBBLESTONE.defaultBlockState());
        air(l,x+2,y+1,z+2);p(l,x+2,y+2,z+2,Blocks.WATER.defaultBlockState());
    }
    private static void watchPost(WorldGenLevel l,int x,int y,int z){
        for(int h=1;h<=6;h++)p(l,x,y+h,z,Blocks.SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS,Direction.Axis.Y));
        for(int a=-2;a<=2;a++)for(int b=-2;b<=2;b++)if(Math.abs(a)==2||Math.abs(b)==2)p(l,x+a,y+5,z+b,Blocks.SPRUCE_PLANKS.defaultBlockState());
    }

    private static final ThreadLocal<BoundingBox> ACTIVE_CLIP = new ThreadLocal<>();
    private static void p(WorldGenLevel l,int x,int y,int z,BlockState s){
        BoundingBox clip=ACTIVE_CLIP.get();
        if(clip!=null&&!StructurePlacementPolicy.containsBlock(clip.minX(),clip.minY(),clip.minZ(),
                clip.maxX(),clip.maxY(),clip.maxZ(),x,y,z))return;
        l.setBlock(new BlockPos(x,y,z),s,2);
    }
    private static void air(WorldGenLevel l,int x,int y,int z){p(l,x,y,z,Blocks.AIR.defaultBlockState());}
    private static void chest(WorldGenLevel l,int x,int y,int z,String loot,RandomSource r){
        BoundingBox clip=ACTIVE_CLIP.get();
        if(clip!=null&&!StructurePlacementPolicy.containsBlock(clip.minX(),clip.minY(),clip.minZ(),
                clip.maxX(),clip.maxY(),clip.maxZ(),x,y,z))return;
        BlockPos pos=new BlockPos(x,y,z);l.setBlock(pos,Blocks.CHEST.defaultBlockState(),2);
        if(l.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity c)
            c.setLootTable(ResourceKey.create(Registries.LOOT_TABLE,ResourceLocation.parse(loot)),r.nextLong());
    }
    /** Concealed lower service chamber shared by every structure identity. */
    private static void hiddenCache(String id,WorldGenLevel l,int x,int surface,int z,RandomSource r) {
        int y=surface-38, rx=x+33, rz=z+2;
        room(l,rx,y,rz,9,7,4,Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState(),Blocks.POLISHED_DEEPSLATE.defaultBlockState(),Blocks.DEEPSLATE_BRICKS.defaultBlockState());
        for(int h=y+1;h<surface-1;h++){air(l,x+38,h,z+5);p(l,x+37,h,z+5,Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,Direction.EAST));}
        p(l,x+38,surface-1,z+5,Blocks.IRON_TRAPDOOR.defaultBlockState());
        p(l,x+38,surface,z+5,Blocks.MOSS_CARPET.defaultBlockState());
        p(l,rx+2,y+1,rz+2,Blocks.COBWEB.defaultBlockState());p(l,rx+6,y+1,rz+2,Blocks.LECTERN.defaultBlockState());
        p(l,rx+6,y+1,rz+5,Blocks.SOUL_LANTERN.defaultBlockState());
        // The same three-stroke mark is hidden in every site's lower chamber.
        p(l,rx+4,y+2,rz+1,Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
        p(l,rx+3,y+2,rz+2,Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
        p(l,rx+5,y+2,rz+2,Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
        switch(id) {
            case "cabin" -> { p(l,rx+2,y+1,rz+4,Blocks.BARREL.defaultBlockState()); p(l,rx+3,y+1,rz+4,Blocks.CAMPFIRE.defaultBlockState()); }
            case "tower" -> { p(l,rx+2,y+1,rz+4,Blocks.TARGET.defaultBlockState()); p(l,rx+3,y+1,rz+4,Blocks.HAY_BLOCK.defaultBlockState()); }
            case "bunker" -> { p(l,rx+2,y+1,rz+4,Blocks.IRON_BARS.defaultBlockState()); p(l,rx+3,y+1,rz+4,Blocks.REDSTONE_LAMP.defaultBlockState()); }
            case "shrine" -> { p(l,rx+2,y+1,rz+4,Blocks.CRYING_OBSIDIAN.defaultBlockState()); p(l,rx+3,y+1,rz+4,Blocks.BLACKSTONE.defaultBlockState()); }
            case "observatory" -> { p(l,rx+2,y+1,rz+4,Blocks.END_ROD.defaultBlockState()); p(l,rx+3,y+1,rz+4,Blocks.AMETHYST_BLOCK.defaultBlockState()); }
            case "archive" -> { p(l,rx+2,y+1,rz+4,Blocks.BOOKSHELF.defaultBlockState()); p(l,rx+3,y+1,rz+4,Blocks.LECTERN.defaultBlockState()); }
            case "research_facility" -> { p(l,rx+2,y+1,rz+4,Blocks.GLASS.defaultBlockState()); p(l,rx+3,y+1,rz+4,Blocks.IRON_BARS.defaultBlockState()); }
            case "apostle_cathedral" -> { p(l,rx+2,y+1,rz+4,Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState()); p(l,rx+3,y+1,rz+4,Blocks.CRYING_OBSIDIAN.defaultBlockState()); }
            case "forsaken_settlement" -> { p(l,rx+2,y+1,rz+4,Blocks.BARREL.defaultBlockState()); p(l,rx+3,y+1,rz+4,Blocks.WHITE_BED.defaultBlockState()); }
            case "last_outpost" -> { p(l,rx+2,y+1,rz+4,Blocks.COBBLESTONE_WALL.defaultBlockState()); p(l,rx+3,y+1,rz+4,Blocks.TARGET.defaultBlockState()); }
            case "forgotten_station" -> { p(l,rx+2,y+1,rz+4,Blocks.RAIL.defaultBlockState()); p(l,rx+3,y+1,rz+4,Blocks.POWERED_RAIL.defaultBlockState()); }
            case "null_chamber" -> { p(l,rx+2,y+1,rz+4,Blocks.BLACK_CONCRETE.defaultBlockState()); p(l,rx+3,y+1,rz+4,Blocks.CRYING_OBSIDIAN.defaultBlockState()); }
            case "hollow_crypt" -> { p(l,rx+2,y+1,rz+4,Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState()); p(l,rx+3,y+1,rz+4,Blocks.BONE_BLOCK.defaultBlockState()); }
            case "boundary_monument" -> { p(l,rx+2,y+1,rz+4,Blocks.CHISELED_STONE_BRICKS.defaultBlockState()); p(l,rx+3,y+1,rz+4,Blocks.CRYING_OBSIDIAN.defaultBlockState()); }
        }
        String loot = id.equals("nightmare_containment") || id.equals("blood_moon_shrine")
                || id.equals("nightmare_outpost") || id.equals("black_site")
                ? "theoutlands:structures/nightmare_records" : "theoutlands:structures/hidden_cache";
        chest(l,rx+6,y+1,rz+4,loot,r);
    }


    /** Seeded layout variants: optional wings, collapsed sections, debris, and furnishings. */
    private static void applyVariations(String id,WorldGenLevel l,int x,int y,int z,RandomSource r) {
        int variant=r.nextInt(4);
        switch(id) {
            case "research_facility" -> {
                if(variant!=0) room(l,x+2,y-12,z+34,9,8,4,Blocks.IRON_BLOCK.defaultBlockState(),
                        Blocks.POLISHED_ANDESITE.defaultBlockState(),Blocks.IRON_BLOCK.defaultBlockState());
                if(variant==2) { air(l,x+19,y-10,z+2); p(l,x+19,y-12,z+2,Blocks.IRON_BARS.defaultBlockState()); }
            }
            case "apostle_cathedral" -> {
                if(variant==1||variant==3) room(l,x+34,y,z+18,10,12,5,
                        Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(),Blocks.CRACKED_STONE_BRICKS.defaultBlockState(),
                        Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
                if(variant==3) p(l,x+23,y+7,z+23,Blocks.CHAIN.defaultBlockState());
            }
            case "forsaken_settlement" -> {
                if(variant==1||variant==2) shed(l,x+33,y,z+19,Blocks.SPRUCE_PLANKS.defaultBlockState());
                if(variant==3) { p(l,x+22,y+1,z+22,Blocks.COBWEB.defaultBlockState()); p(l,x+23,y+1,z+22,Blocks.BARREL.defaultBlockState()); }
            }
            case "last_outpost" -> {
                if(variant!=0) watchPost(l,x+(variant==1?8:38),y,z+(variant==2?8:38));
                if(variant==3) room(l,x+2,y,z+18,10,9,4,Blocks.COBBLESTONE.defaultBlockState(),
                        Blocks.SPRUCE_PLANKS.defaultBlockState(),Blocks.SPRUCE_PLANKS.defaultBlockState());
            }
            case "forgotten_station" -> {
                if(variant!=0) room(l,x+33,y-10,z+2,11,10,4,Blocks.DEEPSLATE_BRICKS.defaultBlockState(),
                        Blocks.STONE_BRICKS.defaultBlockState(),Blocks.POLISHED_ANDESITE.defaultBlockState());
                if(variant==2) for(int a=0;a<6;a++) p(l,x+35+a,y-9,z+22,Blocks.RAIL.defaultBlockState());
            }
            case "null_chamber" -> {
                if(variant==3) room(l,x+2,y-20,z+18,9,9,4,Blocks.BLACKSTONE.defaultBlockState(),
                        Blocks.POLISHED_DEEPSLATE.defaultBlockState(),Blocks.BLACKSTONE.defaultBlockState());
                if(variant==1) p(l,x+24,y-19,z+24,Blocks.CRYING_OBSIDIAN.defaultBlockState());
            }
            case "hollow_crypt" -> {
                if(variant!=0) room(l,x+34,y-24,z+33,10,10,4,Blocks.DEEPSLATE_BRICKS.defaultBlockState(),
                        Blocks.POLISHED_DEEPSLATE.defaultBlockState(),Blocks.DEEPSLATE_BRICKS.defaultBlockState());
                if(variant==2) p(l,x+39,y-23,z+38,Blocks.COBWEB.defaultBlockState());
            }
            case "boundary_monument" -> {
                if(variant==1||variant==3) obelisk(l,x+24,y,z+5,11,Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
                if(variant==2) { air(l,x+4,y+2,z+4); p(l,x+4,y+1,z+4,Blocks.MOSSY_STONE_BRICKS.defaultBlockState()); }
            }
            case "cabin" -> {
                if(variant==2) shed(l,x+33,y,z+33,Blocks.SPRUCE_PLANKS.defaultBlockState());
                if(variant==3) p(l,x+23,y+1,z+23,Blocks.COBWEB.defaultBlockState());
            }
            case "tower" -> {
                if(variant==1||variant==3) watchPost(l,x+38,y,z+38);
                if(variant==2) p(l,x+23,y+1,z+23,Blocks.BARREL.defaultBlockState());
            }
            case "bunker" -> {
                if(variant!=0) room(l,x+34,y-14,z+3,10,9,4,Blocks.POLISHED_DEEPSLATE.defaultBlockState(),
                        Blocks.CRACKED_STONE_BRICKS.defaultBlockState(),Blocks.STONE_BRICKS.defaultBlockState());
                if(variant==2) p(l,x+38,y-13,z+7,Blocks.IRON_BARS.defaultBlockState());
            }
            case "shrine" -> {
                if(variant==3) obelisk(l,x+24,y,z+5,8,Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
                if(variant==1) p(l,x+23,y+1,z+23,Blocks.CRYING_OBSIDIAN.defaultBlockState());
            }
            case "observatory" -> {
                if(variant!=0) obelisk(l,x+24,y,z+5,10,Blocks.BLACKSTONE.defaultBlockState());
                if(variant==2) p(l,x+23,y+1,z+23,Blocks.AMETHYST_BLOCK.defaultBlockState());
            }
            case "archive" -> {
                if(variant!=0) room(l,x+34,y-27,z+3,10,9,5,Blocks.DEEPSLATE_BRICKS.defaultBlockState(),
                        Blocks.BOOKSHELF.defaultBlockState(),Blocks.POLISHED_DEEPSLATE.defaultBlockState());
                if(variant==2) p(l,x+39,y-26,z+7,Blocks.COBWEB.defaultBlockState());
            }
        }
        // A handful of deterministic signs of age; all writes remain inside the structure clip.
        int floorY=switch(id) {
            case "bunker" -> y-14; case "archive" -> y-27; case "research_facility" -> y-12;
            case "forgotten_station" -> y-10; case "null_chamber" -> y-20; case "hollow_crypt" -> y-24; case "mining_operation" -> y-18; case "subterranean_complex" -> y-26;
            default -> y;
        };
        for(int i=0;i<5;i++) {
            int px=x+5+r.nextInt(38), pz=z+5+r.nextInt(38);
            if(r.nextBoolean()) p(l,px,floorY+1,pz,Blocks.COBWEB.defaultBlockState());
            else if(r.nextBoolean()) p(l,px,floorY,pz,Blocks.MOSSY_COBBLESTONE.defaultBlockState());
        }
        if(variant==3) {
            int dx=x+8+r.nextInt(32), dz=z+8+r.nextInt(32);
            p(l,dx,floorY,dz,Blocks.GRAVEL.defaultBlockState());
            p(l,dx+1,floorY,dz,Blocks.COBBLESTONE.defaultBlockState());
        }
    }

    private static BlockState log(){return Blocks.SPRUCE_LOG.defaultBlockState()
            .setValue(RotatedPillarBlock.AXIS,Direction.Axis.Y);}

    // A forest cabin with a broken-looking roof, cold hearth and abandoned supplies.
    private static void cabin(WorldGenLevel l,int x,int y,int z,RandomSource r){
        for(int a=0;a<7;a++)for(int b=0;b<7;b++){
            p(l,x+a,y,z+b,Blocks.COBBLESTONE.defaultBlockState());
            for(int h=1;h<=3;h++){
                boolean edge=a==0||a==6||b==0||b==6;
                if(!edge)air(l,x+a,y+h,z+b);
                else if(h==2&&(a==1||a==5)&&(b==0||b==6))
                    p(l,x+a,y+h,z+b,Blocks.GLASS_PANE.defaultBlockState());
                else if(!(b==0&&a==3&&h<=2))
                    p(l,x+a,y+h,z+b,(a==0||a==6)&&(b==0||b==6)?log():Blocks.DARK_OAK_PLANKS.defaultBlockState());
                else air(l,x+a,y+h,z+b);
            }
            p(l,x+a,y+4,z+b,Blocks.SPRUCE_SLAB.defaultBlockState());
        }
        for(int a=1;a<6;a++){
            p(l,x+a,y+5,z,Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.NORTH));
            p(l,x+a,y+5,z+6,Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.SOUTH));
        }
        p(l,x+2,y+1,z+2,Blocks.LANTERN.defaultBlockState());
        p(l,x+5,y+1,z+4,Blocks.BARREL.defaultBlockState());
        for(int h=1;h<=3;h++)p(l,x+5,y+h,z+5,Blocks.COBBLESTONE.defaultBlockState());
        chest(l,x+4,y+1,z+4,"theoutlands:structures/cabin",r);
    }

    // A narrow timber tower with an observation deck and stored arrows.
    private static void tower(WorldGenLevel l,int x,int y,int z,RandomSource r){
        for(int a=0;a<5;a++)for(int b=0;b<5;b++){
            p(l,x+a,y,z+b,Blocks.STONE_BRICKS.defaultBlockState());
            if(a==0||a==4||b==0||b==4)for(int h=1;h<=10;h++)
                p(l,x+a,y+h,z+b,Blocks.OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS,Direction.Axis.Y));
        }
        for(int a=0;a<5;a++)for(int b=0;b<5;b++){
            p(l,x+a,y+7,z+b,Blocks.OAK_PLANKS.defaultBlockState());
            if(a==0||a==4||b==0||b==4)p(l,x+a,y+8,z+b,Blocks.OAK_FENCE.defaultBlockState());
        }
        for(int h=1;h<=6;h++)p(l,x+2,y+h,z+1,
                Blocks.OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.EAST));
        p(l,x+2,y+8,z+2,Blocks.LANTERN.defaultBlockState());
        chest(l,x+3,y+8,z+3,"theoutlands:structures/tower",r);
    }

    // A buried bunker with a narrow surface shaft; no blocks outside its footprint are changed.
    private static void bunker(WorldGenLevel l,int x,int surface,int z,RandomSource r){
        int y=surface-14;
        for(int a=0;a<9;a++)for(int b=0;b<7;b++){
            p(l,x+a,y,z+b,Blocks.POLISHED_DEEPSLATE.defaultBlockState());
            p(l,x+a,y+4,z+b,Blocks.STONE_BRICKS.defaultBlockState());
            for(int h=1;h<4;h++){
                boolean edge=a==0||a==8||b==0||b==6;
                if(!edge)air(l,x+a,y+h,z+b);
                else p(l,x+a,y+h,z+b,Blocks.CRACKED_STONE_BRICKS.defaultBlockState());
            }
        }
        p(l,x+2,y+2,z,Blocks.IRON_BARS.defaultBlockState());
        p(l,x+6,y+2,z,Blocks.IRON_BARS.defaultBlockState());
        p(l,x+2,y+1,z+2,Blocks.LANTERN.defaultBlockState());
        p(l,x+6,y+1,z+2,Blocks.LANTERN.defaultBlockState());
        for(int h=y+4;h<surface;h++){
            air(l,x+4,h,z+1);
            p(l,x+3,h,z+1,Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,Direction.EAST));
        }
        air(l,x+4,surface,z+1);
        p(l,x+3,surface,z+1,Blocks.STONE_BRICKS.defaultBlockState());
        p(l,x+5,surface,z+1,Blocks.STONE_BRICKS.defaultBlockState());
        p(l,x+4,surface,z+2,Blocks.IRON_TRAPDOOR.defaultBlockState());
        chest(l,x+6,y+1,z+4,"theoutlands:structures/bunker",r);
    }

    // A Fear-associated shrine marked by crying obsidian and silent blackstone pillars.
    private static void shrine(WorldGenLevel l,int x,int y,int z,RandomSource r){
        for(int a=0;a<7;a++)for(int b=0;b<7;b++)
            p(l,x+a,y,z+b,(a+b)%3==0?Blocks.CRACKED_STONE_BRICKS.defaultBlockState():Blocks.STONE_BRICKS.defaultBlockState());
        int[][] c={{1,1},{5,1},{1,5},{5,5}};
        for(int[] q:c)for(int h=1;h<=3;h++)p(l,x+q[0],y+h,z+q[1],Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
        p(l,x+3,y+1,z+3,Blocks.CRYING_OBSIDIAN.defaultBlockState());
        p(l,x+3,y+2,z+3,Blocks.SOUL_LANTERN.defaultBlockState());
        chest(l,x+5,y+1,z+3,"theoutlands:structures/shrine",r);
    }

    // A remote Null observatory: a ring, four featureless pillars and no obvious entrance.
    private static void observatory(WorldGenLevel l,int x,int y,int z,RandomSource r){
        for(int a=0;a<9;a++)for(int b=0;b<9;b++){
            int ax=a-4,az=b-4;
            if(ax*ax+az*az<=16)p(l,x+a,y,z+b,Blocks.DEEPSLATE_BRICKS.defaultBlockState());
        }
        int[][] c={{1,1},{7,1},{1,7},{7,7}};
        for(int[] q:c){
            for(int h=1;h<=4;h++)p(l,x+q[0],y+h,z+q[1],Blocks.POLISHED_BLACKSTONE.defaultBlockState());
            p(l,x+q[0],y+5,z+q[1],Blocks.CHAIN.defaultBlockState());
        }
        p(l,x+4,y+1,z+4,Blocks.CRYING_OBSIDIAN.defaultBlockState());
        p(l,x+4,y+2,z+4,Blocks.SOUL_LANTERN.defaultBlockState());
        chest(l,x+4,y+1,z+6,"theoutlands:structures/observatory",r);
    }

    // A deep Death archive with bookshelves, iron bars and a single cache.
    private static void archive(WorldGenLevel l,int x,int surface,int z,RandomSource r){
        int y=surface-27;
        for(int a=0;a<9;a++)for(int b=0;b<7;b++){
            p(l,x+a,y,z+b,Blocks.POLISHED_DEEPSLATE.defaultBlockState());
            p(l,x+a,y+4,z+b,Blocks.DEEPSLATE_BRICKS.defaultBlockState());
            for(int h=1;h<4;h++){
                boolean edge=a==0||a==8||b==0||b==6;
                if(!edge)air(l,x+a,y+h,z+b);
                else p(l,x+a,y+h,z+b,Blocks.DEEPSLATE_BRICKS.defaultBlockState());
            }
        }
        p(l,x+2,y+1,z+2,Blocks.BOOKSHELF.defaultBlockState());
        p(l,x+6,y+1,z+2,Blocks.BOOKSHELF.defaultBlockState());
        p(l,x+2,y+1,z+4,Blocks.SOUL_LANTERN.defaultBlockState());
        p(l,x+6,y+1,z+4,Blocks.SOUL_LANTERN.defaultBlockState());
        p(l,x+4,y+2,z+3,Blocks.IRON_BARS.defaultBlockState());
        for(int h=y+4;h<surface;h++){
            air(l,x+4,h,z+1);
            p(l,x+3,h,z+1,Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,Direction.EAST));
        }
        air(l,x+4,surface,z+1);
        p(l,x+3,surface,z+1,Blocks.DEEPSLATE_BRICKS.defaultBlockState());
        p(l,x+5,surface,z+1,Blocks.DEEPSLATE_BRICKS.defaultBlockState());
        p(l,x+4,surface,z+2,Blocks.IRON_TRAPDOOR.defaultBlockState());
        chest(l,x+4,y+1,z+3,"theoutlands:structures/archive",r);
    }
    // Research Facility: buried test rooms, glass observation bays and containment cells.
    private static void researchFacility(WorldGenLevel l,int x,int surface,int z,RandomSource r){
        int y=surface-12;
        for(int a=0;a<9;a++)for(int b=0;b<7;b++){
            p(l,x+a,y,z+b,Blocks.POLISHED_ANDESITE.defaultBlockState());
            p(l,x+a,y+4,z+b,Blocks.IRON_BLOCK.defaultBlockState());
            for(int h=1;h<4;h++){
                boolean edge=a==0||a==8||b==0||b==6;
                if(!edge)air(l,x+a,y+h,z+b);
                else p(l,x+a,y+h,z+b,(h==2&&(a==0||a==8))?Blocks.GLASS.defaultBlockState():Blocks.IRON_BLOCK.defaultBlockState());
            }
        }
        // Two containment bays divided by a reinforced central corridor.
        for(int h=1;h<=3;h++){p(l,x+4,y+h,z+1,Blocks.IRON_BARS.defaultBlockState());p(l,x+4,y+h,z+5,Blocks.IRON_BARS.defaultBlockState());}
        p(l,x+2,y+1,z+2,Blocks.REDSTONE_LAMP.defaultBlockState());
        p(l,x+6,y+1,z+2,Blocks.REDSTONE_LAMP.defaultBlockState());
        p(l,x+2,y+1,z+4,Blocks.LECTERN.defaultBlockState());
        p(l,x+6,y+1,z+4,Blocks.CRYING_OBSIDIAN.defaultBlockState());
        for(int h=y+4;h<surface;h++){air(l,x+4,h,z+1);p(l,x+3,h,z+1,Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,Direction.EAST));}
        air(l,x+4,surface,z+1);p(l,x+3,surface,z+1,Blocks.IRON_TRAPDOOR.defaultBlockState());
        chest(l,x+7,y+1,z+3,"theoutlands:structures/research_facility",r);
    }

    // Apostle Cathedral: a compact ruined sanctuary with seven sealed niches around an altar.
    private static void apostleCathedral(WorldGenLevel l,int x,int y,int z,RandomSource r){
        for(int a=0;a<9;a++)for(int b=0;b<9;b++){
            boolean edge=a==0||a==8||b==0||b==8;
            p(l,x+a,y,z+b,Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
            if(edge)for(int h=1;h<=5;h++)p(l,x+a,y+h,z+b,Blocks.CRACKED_STONE_BRICKS.defaultBlockState());
        }
        for(int a=2;a<=6;a+=2)for(int h=1;h<=4;h++){
            p(l,x+a,y+h,z+1,Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
            p(l,x+a,y+h,z+7,Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
        }
        for(int h=1;h<=3;h++){p(l,x+1,y+h,z+1,Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());p(l,x+7,y+h,z+1,Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());}
        p(l,x+4,y+1,z+4,Blocks.CRYING_OBSIDIAN.defaultBlockState());
        p(l,x+4,y+2,z+4,Blocks.SOUL_LANTERN.defaultBlockState());
        for(int a=1;a<=7;a++)if(a!=4)p(l,x+a,y+1,z+7,Blocks.IRON_BARS.defaultBlockState());
        chest(l,x+4,y+1,z+2,"theoutlands:structures/apostle_cathedral",r);
    }

    // Forsaken Settlement: a tightly clustered pair of ruined homes around an empty well.
    private static void forsakenSettlement(WorldGenLevel l,int x,int y,int z,RandomSource r){
        // Shared square of broken road and the dry well at its center.
        for(int a=0;a<9;a++)for(int b=0;b<9;b++)if(a==4||b==4)p(l,x+a,y,z+b,Blocks.COBBLESTONE.defaultBlockState());
        for(int a=2;a<=6;a++)for(int b=2;b<=6;b++)if(a==2||a==6||b==2||b==6)
            p(l,x+a,y+1,z+b,Blocks.MOSSY_COBBLESTONE.defaultBlockState());
        for(int h=1;h<=3;h++)p(l,x+4,y+h,z+4,Blocks.COBBLESTONE.defaultBlockState());
        air(l,x+4,y+3,z+4);
        // Two roofless, partially collapsed houses at opposite corners.
        for(int[] o:new int[][]{{0,0},{6,6}}){
            for(int a=0;a<3;a++)for(int b=0;b<3;b++){
                p(l,x+o[0]+a,y,z+o[1]+b,Blocks.OAK_PLANKS.defaultBlockState());
                if(a==0||a==2||b==0||b==2){
                    for(int h=1;h<=2;h++)if(!(a==1&&b==0))p(l,x+o[0]+a,y+h,z+o[1]+b,Blocks.OAK_LOG.defaultBlockState());
                }
            }
            p(l,x+o[0]+1,y+3,z+o[1]+1,Blocks.SPRUCE_PLANKS.defaultBlockState());
        }
        p(l,x+1,y+1,z+1,Blocks.BARREL.defaultBlockState());
        p(l,x+7,y+1,z+7,Blocks.COBWEB.defaultBlockState());
        chest(l,x+2,y+1,z+1,"theoutlands:structures/forsaken_settlement",r);
    }

    // Last Outpost: a barricaded perimeter, lookout corners and an abandoned command post.
    private static void lastOutpost(WorldGenLevel l,int x,int y,int z,RandomSource r){
        for(int a=0;a<9;a++)for(int b=0;b<9;b++){
            if(a==0||a==8||b==0||b==8){
                p(l,x+a,y,z+b,Blocks.COBBLESTONE_WALL.defaultBlockState());
                if((a+b)%3==0)p(l,x+a,y+1,z+b,Blocks.OAK_FENCE.defaultBlockState());
            }else p(l,x+a,y,z+b,Blocks.COARSE_DIRT.defaultBlockState());
        }
        int[][] posts={{1,1},{7,1},{1,7},{7,7}};
        for(int[] q:posts)for(int h=1;h<=4;h++)p(l,x+q[0],y+h,z+q[1],Blocks.SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS,Direction.Axis.Y));
        for(int a=3;a<=5;a++)for(int b=3;b<=5;b++)if(a==3||a==5||b==3||b==5)
            p(l,x+a,y+1,z+b,Blocks.SPRUCE_PLANKS.defaultBlockState());
        p(l,x+4,y+1,z+4,Blocks.CRAFTING_TABLE.defaultBlockState());
        p(l,x+4,y+2,z+4,Blocks.LANTERN.defaultBlockState());
        for(int a=2;a<=6;a++)p(l,x+a,y+1,z+2,Blocks.SPRUCE_FENCE.defaultBlockState());
        chest(l,x+6,y+1,z+6,"theoutlands:structures/last_outpost",r);
    }

    // Forgotten Station: a buried platform with a short track section that ends at a sealed wall.
    // Forgotten Station: underground railway stop, waiting room and sealed forbidden tunnel.
    private static void forgottenStation(WorldGenLevel l,int x,int surface,int z,RandomSource r){
        int y=surface-10;
        for(int a=0;a<9;a++)for(int b=0;b<9;b++){
            p(l,x+a,y,z+b,Blocks.POLISHED_ANDESITE.defaultBlockState());
            p(l,x+a,y+4,z+b,Blocks.STONE_BRICKS.defaultBlockState());
            for(int h=1;h<4;h++){boolean edge=a==0||a==8||b==0||b==8;
                if(!edge)air(l,x+a,y+h,z+b);else p(l,x+a,y+h,z+b,Blocks.CRACKED_STONE_BRICKS.defaultBlockState());}
        }
        for(int a=0;a<9;a++){p(l,x+a,y+1,z+3,Blocks.RAIL.defaultBlockState());p(l,x+a,y+1,z+5,Blocks.RAIL.defaultBlockState());}
        for(int h=1;h<=3;h++)for(int b=2;b<=6;b++)p(l,x+8,y+h,z+b,Blocks.DEEPSLATE_BRICKS.defaultBlockState());
        for(int a=1;a<=3;a++){p(l,x+a,y+1,z+1,Blocks.SPRUCE_SLAB.defaultBlockState());p(l,x+a,y+1,z+7,Blocks.SPRUCE_SLAB.defaultBlockState());}
        for(int a=1;a<=3;a++)p(l,x+a,y+1,z+2,Blocks.OAK_PLANKS.defaultBlockState());
        p(l,x+2,y+2,z+2,Blocks.LANTERN.defaultBlockState());p(l,x+2,y+1,z+6,Blocks.BARREL.defaultBlockState());
        p(l,x+4,y+1,z+1,Blocks.COBWEB.defaultBlockState());
        for(int h=y+4;h<surface;h++){air(l,x+4,h,z+1);p(l,x+3,h,z+1,Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,Direction.EAST));}
        air(l,x+4,surface,z+1);p(l,x+3,surface,z+1,Blocks.IRON_TRAPDOOR.defaultBlockState());
        chest(l,x+2,y+1,z+7,"theoutlands:structures/forgotten_station",r);
    }

    // Null Chamber: exceptionally rare, almost empty, with four silent pillars and one marker.
    private static void nullChamber(WorldGenLevel l,int x,int surface,int z,RandomSource r){
        int y=surface-20;
        for(int a=0;a<7;a++)for(int b=0;b<7;b++){
            p(l,x+a,y,z+b,Blocks.POLISHED_DEEPSLATE.defaultBlockState());p(l,x+a,y+4,z+b,Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
            for(int h=1;h<4;h++){boolean edge=a==0||a==6||b==0||b==6;
                if(!edge)air(l,x+a,y+h,z+b);else p(l,x+a,y+h,z+b,Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());}
        }
        int[][] pillars={{1,1},{5,1},{1,5},{5,5}};
        for(int[] q:pillars)for(int h=1;h<=3;h++)p(l,x+q[0],y+h,z+q[1],Blocks.BLACKSTONE.defaultBlockState());
        p(l,x+3,y+1,z+3,Blocks.CRYING_OBSIDIAN.defaultBlockState());
        p(l,x+3,y+2,z+3,Blocks.BLACK_CONCRETE.defaultBlockState());p(l,x+3,y+3,z+3,Blocks.BLACK_CONCRETE.defaultBlockState());
        for(int h=y+4;h<surface;h++){air(l,x+3,h,z+1);p(l,x+2,h,z+1,Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,Direction.EAST));}
        air(l,x+3,surface,z+1);p(l,x+2,surface,z+1,Blocks.IRON_TRAPDOOR.defaultBlockState());
        chest(l,x+5,y+1,z+3,"theoutlands:structures/null_chamber",r);
    }

    // Hollow Crypt: connected burial halls, side corridors, empty alcoves and a sealed central tomb.
    private static void hollowCrypt(WorldGenLevel l,int x,int surface,int z,RandomSource r){
        int y=surface-24;
        for(int a=0;a<9;a++)for(int b=0;b<9;b++){
            p(l,x+a,y,z+b,Blocks.DEEPSLATE_BRICKS.defaultBlockState());p(l,x+a,y+4,z+b,Blocks.POLISHED_DEEPSLATE.defaultBlockState());
            for(int h=1;h<4;h++){boolean edge=a==0||a==8||b==0||b==8;
                if(!edge)air(l,x+a,y+h,z+b);else p(l,x+a,y+h,z+b,Blocks.DEEPSLATE_BRICKS.defaultBlockState());}
        }
        for(int a:new int[]{1,7})for(int b:new int[]{1,7}){
            p(l,x+a,y+1,z+b,Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
            p(l,x+a,y+2,z+b,Blocks.SOUL_LANTERN.defaultBlockState());
            p(l,x+a,y+1,z+(b==1?b+1:b-1),Blocks.IRON_BARS.defaultBlockState());
        }
        for(int b=2;b<=6;b++)p(l,x+4,y+1,z+b,Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState());
        for(int a=3;a<=5;a++)for(int b=3;b<=5;b++)p(l,x+a,y+1,z+b,Blocks.CRYING_OBSIDIAN.defaultBlockState());
        p(l,x+4,y+2,z+4,Blocks.IRON_BARS.defaultBlockState());
        for(int h=y+4;h<surface;h++){air(l,x+4,h,z+1);p(l,x+3,h,z+1,Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,Direction.EAST));}
        air(l,x+4,surface,z+1);p(l,x+3,surface,z+1,Blocks.DEEPSLATE_BRICKS.defaultBlockState());
        p(l,x+5,surface,z+1,Blocks.DEEPSLATE_BRICKS.defaultBlockState());p(l,x+4,surface,z+2,Blocks.IRON_TRAPDOOR.defaultBlockState());
        chest(l,x+7,y+1,z+4,"theoutlands:structures/hollow_crypt",r);
    }

 
    // NIGHTMARE-only identities are distinct sites, not recolors of the ordinary structures.
    private static void nightmareContainment(WorldGenLevel l,int x,int y,int z,RandomSource r) {
        int ox=x-19, oz=z-19;
        for(int[] q:new int[][]{{2,2},{33,2},{2,33},{33,33}})
            obelisk(l,ox+q[0],y-18,oz+q[1],6,Blocks.IRON_BLOCK.defaultBlockState());
        for(int a=0;a<4;a++) p(l,ox+21+a,y-17,oz+23,Blocks.IRON_BARS.defaultBlockState());
        p(l,ox+23,y-16,oz+23,Blocks.CRYING_OBSIDIAN.defaultBlockState());
        p(l,ox+23,y-15,oz+23,Blocks.REDSTONE_LAMP.defaultBlockState());
    }

    private static void bloodMoonShrine(WorldGenLevel l,int x,int y,int z,RandomSource r) {
        int ox=x-19, oz=z-19;
        courtyard(l,ox,y,oz,Blocks.RED_NETHER_BRICKS.defaultBlockState());
        ring(l,ox,y,oz,19,Blocks.BLACKSTONE.defaultBlockState());
        for(int[] q:new int[][]{{7,7},{41,7},{7,41},{41,41}})
            obelisk(l,ox+q[0],y,oz+q[1],8,Blocks.CRYING_OBSIDIAN.defaultBlockState());
        p(l,ox+23,y+1,oz+23,Blocks.REDSTONE_LAMP.defaultBlockState());
        p(l,ox+23,y+2,oz+23,Blocks.CHAIN.defaultBlockState());
    }

    private static void nightmareOutpost(WorldGenLevel l,int x,int y,int z,RandomSource r) {
        int ox=x-19, oz=z-19;
        for(int[] q:new int[][]{{4,4},{40,4},{4,40},{40,40}}) {
            watchPost(l,ox+q[0],y,oz+q[1]);
            p(l,ox+q[0],y+1,oz+q[1],Blocks.REDSTONE_LAMP.defaultBlockState());
        }
        room(l,ox+16,y,oz+16,16,14,5,Blocks.COBBLED_DEEPSLATE.defaultBlockState(),
                Blocks.DEEPSLATE_BRICKS.defaultBlockState(),Blocks.COBBLED_DEEPSLATE.defaultBlockState());
        room(l,ox+3,y,oz+18,10,8,4,Blocks.COBBLED_DEEPSLATE.defaultBlockState(),
                Blocks.POLISHED_DEEPSLATE.defaultBlockState(),Blocks.COBBLED_DEEPSLATE.defaultBlockState());
    }

    private static void blackSite(WorldGenLevel l,int x,int y,int z,RandomSource r) {
        int ox=x-19, oz=z-19, d=y-30;
        room(l,ox+4,d,oz+4,40,40,7,Blocks.POLISHED_DEEPSLATE.defaultBlockState(),
                Blocks.DEEPSLATE_TILES.defaultBlockState(),Blocks.POLISHED_DEEPSLATE.defaultBlockState());
        room(l,ox+8,d+1,oz+8,10,10,4,Blocks.IRON_BLOCK.defaultBlockState(),
                Blocks.POLISHED_ANDESITE.defaultBlockState(),Blocks.IRON_BLOCK.defaultBlockState());
        room(l,ox+30,d+1,oz+8,10,10,4,Blocks.IRON_BLOCK.defaultBlockState(),
                Blocks.POLISHED_ANDESITE.defaultBlockState(),Blocks.IRON_BLOCK.defaultBlockState());
        room(l,ox+8,d+1,oz+30,10,10,4,Blocks.IRON_BLOCK.defaultBlockState(),
                Blocks.POLISHED_ANDESITE.defaultBlockState(),Blocks.IRON_BLOCK.defaultBlockState());
        hallX(l,ox+18,d+1,oz+23,12,Blocks.IRON_BARS.defaultBlockState());
        p(l,ox+23,d+2,oz+23,Blocks.CRYING_OBSIDIAN.defaultBlockState());
        for(int[] q:new int[][]{{7,7},{40,7},{7,40},{40,40}})
            p(l,ox+q[0],d+1,oz+q[1],Blocks.REDSTONE_LAMP.defaultBlockState());
    }

    // Boundary Monument: towering broken concentric rings and an empty freestanding frame.
    private static void boundaryMonument(WorldGenLevel l,int x,int y,int z,RandomSource r){
        for(int a=0;a<9;a++)for(int b=0;b<9;b++){
            int dx=a-4,dz=b-4,d2=dx*dx+dz*dz;
            if((d2>=9&&d2<=20)||(d2>=2&&d2<=4))
                if(!((a==0&&b==4)||(a==8&&b==4)||(a==4&&b==0)))
                    p(l,x+a,y,z+b,Blocks.CRACKED_STONE_BRICKS.defaultBlockState());
        }
        int[][] posts={{1,1},{7,1},{1,7},{7,7}};
        for(int i=0;i<posts.length;i++){int[] q=posts[i];int top=i==2?8:6;
            for(int h=1;h<=top;h++)if(!(i==1&&h==3)&&!(i==3&&h==4))
                p(l,x+q[0],y+h,z+q[1],Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());}
        for(int h=1;h<=5;h++){p(l,x+3,y+h,z+4,Blocks.CHISELED_STONE_BRICKS.defaultBlockState());p(l,x+5,y+h,z+4,Blocks.CHISELED_STONE_BRICKS.defaultBlockState());}
        for(int a=3;a<=5;a++)if(a!=4)p(l,x+a,y+5,z+4,Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
        p(l,x+4,y+1,z+4,Blocks.CRYING_OBSIDIAN.defaultBlockState());air(l,x+4,y+2,z+4);
        chest(l,x+2,y+1,z+4,"theoutlands:structures/boundary_monument",r);
    }



    /** A rare NIGHTMARE-only hollow with a sealed central chamber and no explanatory loot. */
    private static void firstExpeditionStation(WorldGenLevel l,int x,int surface,int z,RandomSource r) {
        int ox=x-19, oz=z-19, floor=surface-4;
        room(l,ox+6,floor,oz+8,18,14,5,Blocks.COBBLESTONE.defaultBlockState(),Blocks.COARSE_DIRT.defaultBlockState(),Blocks.SPRUCE_PLANKS.defaultBlockState());
        room(l,ox+29,floor,oz+11,10,10,4,Blocks.CRACKED_STONE_BRICKS.defaultBlockState(),Blocks.POLISHED_ANDESITE.defaultBlockState(),Blocks.STONE_BRICKS.defaultBlockState());
        for(int[] q:new int[][]{{9,11},{20,11},{9,19},{20,19}}) {
            p(l,ox+q[0],floor+1,oz+q[1],Blocks.COPPER_BLOCK.defaultBlockState());
            p(l,ox+q[0],floor+2,oz+q[1],Blocks.REDSTONE_LAMP.defaultBlockState());
        }
        for(int h=1;h<=9;h++) p(l,ox+24,floor+h,oz+23,Blocks.IRON_BARS.defaultBlockState());
        p(l,ox+24,floor+10,oz+23,Blocks.LIGHTNING_ROD.defaultBlockState());
        p(l,ox+13,floor+1,oz+14,Blocks.LECTERN.defaultBlockState());
        p(l,ox+17,floor+1,oz+17,Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        p(l,ox+31,floor+1,oz+14,Blocks.CAULDRON.defaultBlockState());
        p(l,ox+34,floor+1,oz+17,Blocks.COBWEB.defaultBlockState());
        chest(l,ox+21,floor+1,oz+19,"theoutlands:structures/first_expedition_station",r);
    }

    private static void preVillageRuin(WorldGenLevel l,int x,int surface,int z,RandomSource r) {
        int ox=x-19, oz=z-19, floor=surface-34;
        room(l,ox+7,floor,oz+7,34,34,7,Blocks.TUFF_BRICKS.defaultBlockState(),Blocks.POLISHED_TUFF.defaultBlockState(),Blocks.CRACKED_STONE_BRICKS.defaultBlockState());
        room(l,ox+16,floor,oz+16,16,16,9,Blocks.CHISELED_STONE_BRICKS.defaultBlockState(),Blocks.CALCITE.defaultBlockState(),Blocks.TUFF_BRICKS.defaultBlockState());
        for(int[] q:new int[][]{{11,11},{36,11},{11,36},{36,36},{23,8},{23,39},{8,23},{39,23}})
            obelisk(l,ox+q[0],floor+1,oz+q[1],6,Blocks.CHISELED_TUFF_BRICKS.defaultBlockState());
        for(int a=17;a<=29;a++) {
            p(l,ox+a,floor+1,oz+23,Blocks.POLISHED_TUFF.defaultBlockState());
            if(a%3==0) p(l,ox+a,floor+2,oz+23,Blocks.CHAIN.defaultBlockState());
        }
        p(l,ox+23,floor+1,oz+23,Blocks.CRYING_OBSIDIAN.defaultBlockState());
        chest(l,ox+12,floor+1,oz+29,"theoutlands:structures/pre_village_ruin",r);
    }

    private static void impossibleCartographySite(WorldGenLevel l,int x,int surface,int z,RandomSource r) {
        int ox=x-19, oz=z-19, floor=surface-18;
        room(l,ox+9,floor,oz+9,30,30,6,Blocks.DEEPSLATE_BRICKS.defaultBlockState(),Blocks.POLISHED_DEEPSLATE.defaultBlockState(),Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState());
        room(l,ox+17,floor+1,oz+17,14,14,4,Blocks.CUT_COPPER.defaultBlockState(),Blocks.CALCITE.defaultBlockState(),Blocks.CUT_COPPER.defaultBlockState());
        for(int[] q:new int[][]{{13,13},{34,13},{13,34},{34,34}}) {
            p(l,ox+q[0],floor+1,oz+q[1],Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
            p(l,ox+q[0],floor+2,oz+q[1],Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        }
        for(int a=14;a<=34;a+=4) {
            p(l,ox+a,floor+1,oz+23,Blocks.COPPER_BLOCK.defaultBlockState());
            p(l,ox+23,floor+1,oz+a,Blocks.COPPER_BLOCK.defaultBlockState());
        }
        p(l,ox+23,floor+1,oz+23,Blocks.LODESTONE.defaultBlockState());
        p(l,ox+23,floor+2,oz+23,Blocks.AMETHYST_BLOCK.defaultBlockState());
        chest(l,ox+31,floor+1,oz+23,"theoutlands:structures/impossible_cartography_site",r);
    }

    private static void strataArchive(WorldGenLevel l,int x,int surface,int z,RandomSource r) {
        int ox=x-19, oz=z-19, floor=surface-38;
        room(l,ox+4,floor,oz+9,40,30,8,Blocks.DEEPSLATE_TILES.defaultBlockState(),Blocks.POLISHED_DEEPSLATE.defaultBlockState(),Blocks.DEEPSLATE_BRICKS.defaultBlockState());
        room(l,ox+15,floor+1,oz+15,18,18,6,Blocks.TUFF_BRICKS.defaultBlockState(),Blocks.CHISELED_TUFF_BRICKS.defaultBlockState(),Blocks.POLISHED_TUFF.defaultBlockState());
        for(int a=7;a<=40;a+=5) {
            p(l,ox+a,floor+1,oz+11,Blocks.BOOKSHELF.defaultBlockState());
            p(l,ox+a,floor+1,oz+36,Blocks.BOOKSHELF.defaultBlockState());
        }
        for(int[] q:new int[][]{{9,14},{38,14},{9,34},{38,34}})
            obelisk(l,ox+q[0],floor+1,oz+q[1],5,Blocks.POLISHED_TUFF.defaultBlockState());
        for(int a=18;a<=28;a++) p(l,ox+a,floor+1,oz+24,Blocks.CRYING_OBSIDIAN.defaultBlockState());
        p(l,ox+23,floor+2,oz+24,Blocks.LECTERN.defaultBlockState());
        chest(l,ox+7,floor+1,oz+30,"theoutlands:structures/strata_archive",r);
    }

    private static void nightmareSignalHollow(WorldGenLevel l,int x,int y,int z,RandomSource r) {
        int ox=x-19, oz=z-19, floor=y-8;
        room(l,ox+7,floor,oz+7,34,34,6,Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(),
                Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState(),Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
        ring(l,ox+10,floor+1,oz+10,13,Blocks.BLACKSTONE.defaultBlockState());
        for(int[] q:new int[][]{{11,11},{35,11},{11,35},{35,35}})
            obelisk(l,ox+q[0],floor+1,oz+q[1],8,Blocks.CRYING_OBSIDIAN.defaultBlockState());
        for(int h=1;h<=4;h++) {
            p(l,ox+22,floor+h,oz+22,Blocks.IRON_BARS.defaultBlockState());
            p(l,ox+24,floor+h,oz+22,Blocks.IRON_BARS.defaultBlockState());
        }
        p(l,ox+23,floor+1,oz+23,Blocks.CRYING_OBSIDIAN.defaultBlockState());
        p(l,ox+23,floor+2,oz+23,Blocks.SCULK.defaultBlockState());
        for(int a=17;a<=29;a++) if(a!=23) p(l,ox+a,floor+1,oz+16,Blocks.BLACKSTONE.defaultBlockState());
    }

    private static void firstStation(WorldGenLevel l,int x,int y,int z,RandomSource r) {
        int d=y-5;
        for(int a=0;a<9;a++) for(int b=0;b<9;b++) {
            p(l,x+a,d,z+b,Blocks.COARSE_DIRT.defaultBlockState());
            if(a==0||a==8||b==0||b==8) p(l,x+a,d+1,z+b,Blocks.OAK_LOG.defaultBlockState());
        }
        p(l,x+2,d+1,z+2,Blocks.CRAFTING_TABLE.defaultBlockState());
        p(l,x+6,d+1,z+2,Blocks.BARREL.defaultBlockState());
        p(l,x+4,d+1,z+6,Blocks.CAMPFIRE.defaultBlockState());
        chest(l,x+6,d+1,z+6,"theoutlands:structures/first_station",r);
    }

    private static void sunkenArchive(WorldGenLevel l,int x,int y,int z,RandomSource r) {
        int d=y-36;
        for(int a=0;a<9;a++) for(int b=0;b<9;b++) {
            p(l,x+a,d,z+b,Blocks.DARK_PRISMARINE.defaultBlockState());
            p(l,x+a,d+5,z+b,Blocks.PRISMARINE_BRICKS.defaultBlockState());
            for(int h=1;h<5;h++) {
                if(a==0||a==8||b==0||b==8) p(l,x+a,d+h,z+b,Blocks.PRISMARINE_BRICKS.defaultBlockState());
                else air(l,x+a,d+h,z+b);
            }
        }
        for(int a=1;a<=7;a+=2) p(l,x+a,d+1,z+1,Blocks.BOOKSHELF.defaultBlockState());
        for(int a=1;a<=7;a+=2) p(l,x+a,d+1,z+7,Blocks.BOOKSHELF.defaultBlockState());
        p(l,x+4,d+1,z+4,Blocks.CRYING_OBSIDIAN.defaultBlockState());
        chest(l,x+2,d+1,z+4,"theoutlands:structures/sunken_archive",r);
    }

    private static void hollowCathedral(WorldGenLevel l,int x,int y,int z,RandomSource r) {
        int d=y-8;
        for(int a=0;a<9;a++) for(int b=0;b<9;b++) {
            p(l,x+a,d,z+b,Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
            p(l,x+a,d+10,z+b,Blocks.BLACKSTONE.defaultBlockState());
            for(int h=1;h<10;h++) {
                if(a==0||a==8||b==0||b==8) p(l,x+a,d+h,z+b,Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
                else air(l,x+a,d+h,z+b);
            }
        }
        for(int a:new int[]{1,7}) for(int b:new int[]{1,7}) for(int h=1;h<=8;h++)
            p(l,x+a,d+h,z+b,Blocks.BLACKSTONE.defaultBlockState());
        p(l,x+4,d+1,z+4,Blocks.CRYING_OBSIDIAN.defaultBlockState());
        p(l,x+4,d+2,z+4,Blocks.SCULK_CATALYST.defaultBlockState());
        chest(l,x+2,d+1,z+6,"theoutlands:structures/hollow_cathedral",r);
    }

    private static void observationComplex(WorldGenLevel l,int x,int y,int z,RandomSource r) {
        int d=y-22;
        for(int a=0;a<9;a++) for(int b=0;b<9;b++) {
            p(l,x+a,d,z+b,Blocks.POLISHED_DEEPSLATE.defaultBlockState());
            p(l,x+a,d+6,z+b,Blocks.DEEPSLATE_TILES.defaultBlockState());
            for(int h=1;h<6;h++) {
                if(a==0||a==8||b==0||b==8) p(l,x+a,d+h,z+b,Blocks.IRON_BLOCK.defaultBlockState());
                else air(l,x+a,d+h,z+b);
            }
        }
        for(int a=1;a<8;a++) {
            p(l,x+a,d+2,z+1,Blocks.GLASS.defaultBlockState());
            p(l,x+a,d+2,z+7,Blocks.GLASS.defaultBlockState());
        }
        p(l,x+4,d+1,z+4,Blocks.REDSTONE_LAMP.defaultBlockState());
        p(l,x+4,d+2,z+4,Blocks.TINTED_GLASS.defaultBlockState());
        chest(l,x+6,d+1,z+6,"theoutlands:structures/observation_complex",r);
    }

    private static void originChamber(WorldGenLevel l,int x,int y,int z,RandomSource r) {
        int d=y-38;
        for(int a=0;a<9;a++) for(int b=0;b<9;b++) {
            p(l,x+a,d,z+b,Blocks.REINFORCED_DEEPSLATE.defaultBlockState());
            p(l,x+a,d+8,z+b,Blocks.CRYING_OBSIDIAN.defaultBlockState());
            for(int h=1;h<8;h++) {
                if(a==0||a==8||b==0||b==8) p(l,x+a,d+h,z+b,Blocks.ANCIENT_DEBRIS.defaultBlockState());
                else air(l,x+a,d+h,z+b);
            }
        }
        for(int a=2;a<=6;a+=2) for(int h=1;h<=6;h++)
            p(l,x+a,d+h,z+4,Blocks.CRYING_OBSIDIAN.defaultBlockState());
        p(l,x+4,d+1,z+4,Blocks.RESPAWN_ANCHOR.defaultBlockState());
        p(l,x+4,d+2,z+4,Blocks.AMETHYST_BLOCK.defaultBlockState());
        chest(l,x+6,d+1,z+2,"theoutlands:structures/origin_chamber",r);
    }

}
