package com.buzzin.entity;

import com.buzzin.config.Unique8Config;
import com.buzzin.item.ModItems;
import com.buzzin.world.GenesisWaterManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

public class GenesisWaterBottleEntity extends ThrowableItemProjectile {
    public GenesisWaterBottleEntity(EntityType<? extends GenesisWaterBottleEntity> entityType, Level level) {
        super(entityType, level);
    }

    public GenesisWaterBottleEntity(Level level, LivingEntity owner) {
        super(ModEntities.GENESIS_WATER_BOTTLE, owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.GENESIS_WATER;
    }

    @Override
    public void tick() {
        super.tick();

        if (!level().isClientSide && this.tickCount >= Unique8Config.get().genesisWater.maxFlightTicks) {
            spawnGenesisWater();
            discard();
        }

        if (level().isClientSide) {
            level().addParticle(
                    ParticleTypes.SPLASH,
                    getX(),
                    getY(),
                    getZ(),
                    0.0D,
                    0.0D,
                    0.0D
            );
        }
    }

    @Override
    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);

        if (!level().isClientSide) {
            spawnGenesisWater();
            discard();
        }
    }

    private void spawnGenesisWater() {
        BlockPos center = blockPosition();

        GenesisWaterManager.spawnGenesisWaterSphere(
                level(),
                center,
                Unique8Config.get().genesisWater.waterSphereRadius
        );

        level().playSound(
                null,
                center,
                SoundEvents.GENERIC_SPLASH,
                SoundSource.BLOCKS,
                1.5F,
                0.8F
        );
    }
}