package com.buzzin.world;

import com.buzzin.config.Unique8Config;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;

import com.buzzin.effect.ModEffects;

import java.util.*;

public class GenesisWaterManager {
    private static final Map<ResourceKey<Level>, List<GenesisWaterZone>> ACTIVE_ZONES = new HashMap<>();
    private static final Map<ResourceKey<Level>, Map<UUID, LivingEntity>> LAST_AFFECTED = new HashMap<>();

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(GenesisWaterManager::tick);
    }

    public static void spawnGenesisWaterSphere(Level level, BlockPos center, int radius) {
        if (level.isClientSide) {
            return;
        }

        Set<BlockPos> genesisWaterPositions = new HashSet<>();

        int radiusSquared = radius * radius;

        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    int distanceSquared = x * x + y * y + z * z;

                    if (distanceSquared > radiusSquared) {
                        continue;
                    }

                    BlockPos pos = center.offset(x, y, z);

                    if (pos.getY() < level.getMinBuildHeight() || pos.getY() >= level.getMaxBuildHeight()) {
                        continue;
                    }

                    if (placeOrMarkGenesisWater(level, pos)) {
                        genesisWaterPositions.add(pos.immutable());
                    }
                }
            }
        }

        if (!genesisWaterPositions.isEmpty()) {
            addGenesisWaterZone(level, center, radius, genesisWaterPositions);
        }

        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.SPLASH,
                    center.getX() + 0.5D,
                    center.getY() + 0.5D,
                    center.getZ() + 0.5D,
                    32,
                    1.5D,
                    1.5D,
                    1.5D,
                    0.15D
            );
        }
    }

    private static boolean placeOrMarkGenesisWater(Level level, BlockPos pos) {
        Unique8Config.GenesisWaterConfig config = Unique8Config.get().genesisWater;

        BlockState existingState = level.getBlockState(pos);

        if (existingState.isAir()) {
            level.setBlock(pos, Blocks.WATER.defaultBlockState(), 3);
            return true;
        }

        if (config.waterlogBlocks
                && existingState.hasProperty(BlockStateProperties.WATERLOGGED)
                && !existingState.getValue(BlockStateProperties.WATERLOGGED)) {
            level.setBlock(
                    pos,
                    existingState.setValue(BlockStateProperties.WATERLOGGED, true),
                    3
            );

            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
            return true;
        }

        /*
         * Optional:
         * If the sphere overlaps existing water, treat that water as Genesis Water too.
         * This does not change the block. It only adds this position to the Genesis zone.
         */
        if (config.markExistingWaterInSphere && existingState.getFluidState().is(FluidTags.WATER)) {
            return true;
        }

        return false;
    }

    private static void addGenesisWaterZone(Level level, BlockPos center, int radius, Set<BlockPos> waterPositions) {
        ACTIVE_ZONES
                .computeIfAbsent(level.dimension(), key -> new ArrayList<>())
                .add(new GenesisWaterZone(center.immutable(), radius, waterPositions));
    }

    private static void tick(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            tickLevel(level);
        }
    }

    private static void tickLevel(ServerLevel level) {
        ResourceKey<Level> dimension = level.dimension();

        List<GenesisWaterZone> zones = ACTIVE_ZONES.get(dimension);

        if (zones == null || zones.isEmpty()) {
            clearLastAffectedForDimension(dimension);
            return;
        }

        /*
         * Remove tracked positions where the water is gone.
         * This is what makes bucketed Genesis Water become normal / lose its effect.
         */
        zones.removeIf(zone -> {
            zone.waterPositions.removeIf(pos -> !level.getFluidState(pos).is(FluidTags.WATER));
            return zone.waterPositions.isEmpty();
        });

        if (zones.isEmpty()) {
            ACTIVE_ZONES.remove(dimension);
            clearLastAffectedForDimension(dimension);
            return;
        }

        Map<UUID, LivingEntity> currentlyAffected = new HashMap<>();

        for (GenesisWaterZone zone : zones) {
            AABB searchBox = new AABB(zone.center).inflate(zone.radius);

            List<LivingEntity> entities = level.getEntitiesOfClass(
                    LivingEntity.class,
                    searchBox,
                    LivingEntity::isAlive
            );

            for (LivingEntity entity : entities) {
                if (!isEntityInsideGenesisWater(entity, zone)) {
                    continue;
                }

                applyGenesisEffects(entity);
                currentlyAffected.put(entity.getUUID(), entity);
            }
        }

        handleExitedEntities(dimension, currentlyAffected);

        LAST_AFFECTED.put(dimension, currentlyAffected);
    }

    private static boolean isEntityInsideGenesisWater(LivingEntity entity, GenesisWaterZone zone) {
        AABB box = entity.getBoundingBox();

        int minX = (int) Math.floor(box.minX);
        int maxX = (int) Math.floor(box.maxX);
        int minY = (int) Math.floor(box.minY);
        int maxY = (int) Math.floor(box.maxY);
        int minZ = (int) Math.floor(box.minZ);
        int maxZ = (int) Math.floor(box.maxZ);

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    BlockPos pos = new BlockPos(x, y, z);

                    if (zone.waterPositions.contains(pos)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private static void applyGenesisEffects(LivingEntity entity) {
        Unique8Config.GenesisWaterConfig config = Unique8Config.get().genesisWater;

        entity.addEffect(new MobEffectInstance(
                ModEffects.GENESIS_HINDRANCE,
                config.effectDurationTicks,
                config.effectAmplifier,
                false,
                false,
                true
        ));
    }

    private static void handleExitedEntities(ResourceKey<Level> dimension, Map<UUID, LivingEntity> currentlyAffected) {
        Unique8Config.GenesisWaterConfig config = Unique8Config.get().genesisWater;

        if (!config.removeGenesisEffectsImmediatelyOnExit) {
            return;
        }

        Map<UUID, LivingEntity> previous = LAST_AFFECTED.get(dimension);

        if (previous == null || previous.isEmpty()) {
            return;
        }

        for (Map.Entry<UUID, LivingEntity> entry : previous.entrySet()) {
            if (currentlyAffected.containsKey(entry.getKey())) {
                continue;
            }

            LivingEntity entity = entry.getValue();

            if (entity == null || !entity.isAlive()) {
                continue;
            }

            removeGenesisEffectIfLikelyOurs(entity);
            removeGenesisEffectIfLikelyOurs(entity);
        }
    }

    private static void removeGenesisEffectIfLikelyOurs(LivingEntity entity) {
        Unique8Config.GenesisWaterConfig config = Unique8Config.get().genesisWater;

        MobEffectInstance currentEffect = entity.getEffect(ModEffects.GENESIS_HINDRANCE);

        if (currentEffect == null) {
            return;
        }

        /*
         * Avoid removing a stronger/longer Genesis Hindrance effect from another source later.
         * We only remove the short Genesis Water version.
         */
        if (currentEffect.getAmplifier() == config.effectAmplifier
                && currentEffect.getDuration() <= config.effectDurationTicks + 2) {
            entity.removeEffect(ModEffects.GENESIS_HINDRANCE);
        }
    }

    private static void clearLastAffectedForDimension(ResourceKey<Level> dimension) {
        Map<UUID, LivingEntity> previous = LAST_AFFECTED.remove(dimension);

        if (previous == null) {
            return;
        }

        if (!Unique8Config.get().genesisWater.removeGenesisEffectsImmediatelyOnExit) {
            return;
        }

        for (LivingEntity entity : previous.values()) {
            if (entity == null || !entity.isAlive()) {
                continue;
            }

            removeGenesisEffectIfLikelyOurs(entity);
            removeGenesisEffectIfLikelyOurs(entity);
        }
    }

    private static class GenesisWaterZone {
        private final BlockPos center;
        private final int radius;
        private final Set<BlockPos> waterPositions;

        private GenesisWaterZone(BlockPos center, int radius, Set<BlockPos> waterPositions) {
            this.center = center;
            this.radius = radius;
            this.waterPositions = waterPositions;
        }
    }
}