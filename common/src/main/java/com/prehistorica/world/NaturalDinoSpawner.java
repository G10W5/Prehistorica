package com.prehistorica.world;

import com.prehistorica.entity.DinoEntity;
import com.prehistorica.registry.ModEntities;
import com.prehistorica.registry.ModGameRules;
import com.prehistorica.species.GrowthStage;
import com.prehistorica.species.Locomotion;
import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.List;
import java.util.function.Supplier;

/**
 * Optional biome-aware natural Overworld spawner for Prehistorica creatures.
 * Active only when {@code /gamerule prehistorica:natural_dino_spawning true} is enabled.
 */
public final class NaturalDinoSpawner {
    private static final int TICK_INTERVAL = 200; // Every 10 seconds
    private static final int MAX_LOCAL_DINOS = 7;
    private static final double LOCAL_CAP_RADIUS = 72.0;

    private static final String[] JUNGLE_POOL = {
            "spinosaurus", "dilophosaurus", "velociraptor", "compsognathus",
            "therizinosaurus", "dimetrodon", "dodo", "parasaurolophus", "brachiosaurus",
            "iguanodon", "oviraptor", "tapejara"
    };
    private static final String[] ARID_POOL = {
            "tyrannosaurus", "allosaurus", "carnotaurus", "gallimimus",
            "triceratops", "ankylosaurus", "pachycephalosaurus", "dimetrodon",
            "pteranodon", "quetzalcoatlus", "giganotosaurus", "styracosaurus", "kentrosaurus", "oviraptor"
    };
    private static final String[] COAST_POOL = {
            "dodo", "spinosaurus", "pteranodon", "gallimimus",
            "dimetrodon", "compsognathus", "quetzalcoatlus", "sarcosuchus", "tapejara"
    };
    private static final String[] SWAMP_POOL = {
            "spinosaurus", "dimetrodon", "dilophosaurus", "sarcosuchus", "compsognathus", "dodo"
    };
    private static final String[] COLD_POOL = {
            "utahraptor", "woolly_mammoth", "smilodon", "triceratops", "ankylosaurus", "pachycephalosaurus"
    };
    private static final String[] TEMPERATE_POOL = {
            "triceratops", "stegosaurus", "parasaurolophus", "dryosaurus",
            "ankylosaurus", "brachiosaurus", "pachycephalosaurus", "therizinosaurus",
            "allosaurus", "tyrannosaurus", "velociraptor", "gallimimus",
            "pteranodon", "quetzalcoatlus", "compsognathus", "dodo",
            "iguanodon", "kentrosaurus", "styracosaurus", "utahraptor", "giganotosaurus", "smilodon"
    };
    private static final String[] DEEP_WATER_POOL = {
            "coelacanth", "trilobite", "dunkleosteus", "plesiosaurus", "mosasaurus",
            "megalodon", "ichthyosaurus", "ammonite"
    };
    private static final String[] SHALLOW_WATER_POOL = {
            "coelacanth", "trilobite", "coelacanth", "dunkleosteus", "plesiosaurus",
            "ichthyosaurus", "ammonite"
    };

    private NaturalDinoSpawner() {
    }

    public static void tick(ServerLevel level) {
        if (level.dimension() != Level.OVERWORLD) {
            return;
        }
        if ((level.getGameTime() % TICK_INTERVAL) != 0L) {
            return;
        }
        if (!ModGameRules.isNaturalSpawningEnabled(level)) {
            return;
        }
        if (!Boolean.TRUE.equals(level.getGameRules().get(GameRules.SPAWN_MOBS))) {
            return;
        }

        List<ServerPlayer> players = level.players();
        if (players.isEmpty()) {
            return;
        }

        RandomSource rand = level.getRandom();
        int checks = Math.min(players.size(), 4);
        for (int i = 0; i < checks; i++) {
            ServerPlayer player = players.get(rand.nextInt(players.size()));
            if (player.isSpectator()) {
                continue;
            }
            trySpawnNearPlayer(level, player, rand);
        }
    }

    private static void trySpawnNearPlayer(ServerLevel level, ServerPlayer player, RandomSource rand) {
        List<DinoEntity> nearby = level.getEntitiesOfClass(
                DinoEntity.class,
                player.getBoundingBox().inflate(LOCAL_CAP_RADIUS)
        );
        if (nearby.size() >= MAX_LOCAL_DINOS) {
            return;
        }

        double angle = rand.nextDouble() * Math.PI * 2.0;
        double dist = 28.0 + rand.nextDouble() * 28.0;
        int tx = Mth.floor(player.getX() + Math.cos(angle) * dist);
        int tz = Mth.floor(player.getZ() + Math.sin(angle) * dist);
        BlockPos probe = new BlockPos(tx, Mth.floor(player.getY()), tz);
        if (!level.isLoaded(probe)) {
            return;
        }

        int surfaceY = level.getHeight(Heightmap.Types.WORLD_SURFACE, tx, tz);
        BlockPos surfacePos = new BlockPos(tx, surfaceY - 1, tz);
        Holder<Biome> biome = level.getBiome(surfacePos);

        // Aquatic spawn if the column's surface is water
        if (level.getFluidState(surfacePos).is(FluidTags.WATER)) {
            trySpawnAquatic(level, tx, surfaceY - 1, tz, biome, rand);
            return;
        }

        // Land / aerial spawn on solid natural ground
        int solidY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, tx, tz);
        BlockPos groundPos = new BlockPos(tx, solidY - 1, tz);
        BlockPos spawnPos = new BlockPos(tx, solidY, tz);
        if (!isNaturalGround(level.getBlockState(groundPos))) {
            return;
        }
        if (!level.isEmptyBlock(spawnPos) || !level.isEmptyBlock(spawnPos.above())) {
            return;
        }
        if (!level.getFluidState(spawnPos).isEmpty()) {
            return;
        }

        String speciesId = pickLandSpecies(biome, rand);
        SpeciesDefinition def = SpeciesRegistry.byId(speciesId);
        if (def == null) {
            return;
        }

        double sy = solidY + 0.05;
        if (def.locomotion() == Locomotion.FLYING) {
            int airY = solidY + 6 + rand.nextInt(7);
            BlockPos airPos = new BlockPos(tx, airY, tz);
            if (!level.isEmptyBlock(airPos)) {
                return;
            }
            sy = airY + 0.5;
        }

        spawnWildDino(level, speciesId, tx + 0.5, sy, tz + 0.5, rand);
    }

    private static void trySpawnAquatic(ServerLevel level, int x, int topWaterY, int z, Holder<Biome> biome, RandomSource rand) {
        int depth = 0;
        while (depth < 14 && level.getFluidState(new BlockPos(x, topWaterY - depth, z)).is(FluidTags.WATER)) {
            depth++;
        }
        if (depth < 3) {
            return;
        }

        boolean deep = depth >= 7 || biome.is(BiomeTags.IS_DEEP_OCEAN) || biome.is(BiomeTags.IS_OCEAN);
        String[] pool = deep ? DEEP_WATER_POOL : SHALLOW_WATER_POOL;
        String speciesId = pickFromRegistered(pool, rand);

        int spawnDepth = "trilobite".equals(speciesId)
                ? Math.max(1, depth - 1)
                : 1 + rand.nextInt(Math.max(1, Math.min(depth - 1, 6)));
        int sy = topWaterY - spawnDepth;
        BlockPos pos = new BlockPos(x, sy, z);
        if (!level.getFluidState(pos).is(FluidTags.WATER)
                || !level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) {
            return;
        }

        spawnWildDino(level, speciesId, x + 0.5, sy + 0.25, z + 0.5, rand);
    }

    private static void spawnWildDino(ServerLevel level, String speciesId, double x, double y, double z, RandomSource rand) {
        Supplier<EntityType<DinoEntity>> typeSupplier = ModEntities.bySpecies(speciesId);
        if (typeSupplier == null) {
            return;
        }
        DinoEntity dino = typeSupplier.get().create(level, EntitySpawnReason.NATURAL);
        if (dino == null) {
            return;
        }
        dino.setPos(x, y, z);
        dino.setYRot(rand.nextFloat() * 360.0f);
        GrowthStage stage = rand.nextInt(5) == 0 ? GrowthStage.JUVENILE : GrowthStage.ADULT;
        int quality = 65 + rand.nextInt(31);
        dino.initializeSpawnedDino(stage, quality);
        dino.markWildSpawned();
        if (!level.noCollision(dino)) {
            return;
        }
        level.addFreshEntity(dino);
    }

    private static String pickFromRegistered(String[] pool, RandomSource rand) {
        int count = 0;
        for (String id : pool) {
            if (SpeciesRegistry.byId(id) != null) {
                count++;
            }
        }
        if (count == 0) {
            return "gallimimus";
        }
        int pick = rand.nextInt(count);
        for (String id : pool) {
            if (SpeciesRegistry.byId(id) != null && pick-- == 0) {
                return id;
            }
        }
        return "gallimimus";
    }

    private static String pickLandSpecies(Holder<Biome> biome, RandomSource rand) {
        String[] pool;
        if (biome.is(BiomeTags.IS_JUNGLE)) {
            pool = JUNGLE_POOL;
        } else if (biome.is(BiomeTags.IS_SAVANNA) || biome.is(BiomeTags.IS_BADLANDS)) {
            pool = ARID_POOL;
        } else if (biome.is(BiomeTags.IS_TAIGA) || biome.is(BiomeTags.SPAWNS_COLD_VARIANT_FROGS)) {
            pool = COLD_POOL;
        } else if (biome.is(BiomeTags.SPAWNS_WHITE_RABBITS)) {
            pool = COLD_POOL;
        } else if (biome.is(BiomeTags.IS_BEACH) || biome.is(BiomeTags.IS_RIVER)) {
            pool = COAST_POOL;
        } else {
            pool = TEMPERATE_POOL;
        }
        return pickFromRegistered(pool, rand);
    }

    private static boolean isNaturalGround(BlockState state) {
        Block block = state.getBlock();
        return block == Blocks.GRASS_BLOCK
                || block == Blocks.DIRT
                || block == Blocks.COARSE_DIRT
                || block == Blocks.PODZOL
                || block == Blocks.SNOW_BLOCK
                || block == Blocks.SAND
                || block == Blocks.RED_SAND
                || block == Blocks.GRAVEL
                || block == Blocks.MOSS_BLOCK
                || block == Blocks.MUD
                || block == Blocks.TERRACOTTA
                || block == Blocks.STONE;
    }
}
