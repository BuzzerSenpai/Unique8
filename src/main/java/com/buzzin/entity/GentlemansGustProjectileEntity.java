package com.buzzin.entity;

import com.buzzin.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import com.buzzin.config.Unique8Config;
import com.buzzin.mirror.MirrorOfRuinManager;

import java.util.List;

public class GentlemansGustProjectileEntity extends ThrowableItemProjectile {

    public GentlemansGustProjectileEntity(EntityType<? extends GentlemansGustProjectileEntity> entityType, Level level) {
        super(entityType, level);
    }

    public GentlemansGustProjectileEntity(Level level, LivingEntity owner) {
        super(ModEntities.GENTLEMANS_GUST_PROJECTILE, owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.GENTLEMANS_GUST;
    }

    @Override
    public void tick() {
        super.tick();

        if (level().isClientSide) {
            level().addParticle(
                    ParticleTypes.CLOUD,
                    getX(),
                    getY(),
                    getZ(),
                    0.0D,
                    0.0D,
                    0.0D
            );
        }

        if (!level().isClientSide && tickCount >= Unique8Config.get().gentlemansGust.projectileMaxLifeTicks) {
            burst();
            discard();
        }
    }

    @Override
    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);

        if (!level().isClientSide) {
            burst();
            discard();
        }
    }

    private void burst() {
        Unique8Config.GentlemansGustConfig config = Unique8Config.get().gentlemansGust;

        Entity owner = getOwner();

        if (owner instanceof LivingEntity livingOwner
                && MirrorOfRuinManager.isSuppressed(livingOwner)) {
            return;
        }

        Vec3 center = position();

        double burstRadius = config.projectileBurstRadius;
        double knockbackStrength = config.projectileKnockbackStrength;
        double upwardStrengthBase = config.projectileUpwardStrength;

        List<LivingEntity> entities = level().getEntitiesOfClass(
                LivingEntity.class,
                new AABB(
                        center.x - burstRadius,
                        center.y - burstRadius,
                        center.z - burstRadius,
                        center.x + burstRadius,
                        center.y + burstRadius,
                        center.z + burstRadius
                ),
                entity -> entity.isAlive()
                        && (config.projectileAffectsOwner || entity != getOwner())
        );

        for (LivingEntity entity : entities) {

            if (MirrorOfRuinManager.isSuppressed(entity)) {
                continue;
            }

            Vec3 entityCenter = entity.getBoundingBox().getCenter();
            Vec3 direction = entityCenter.subtract(center);

            if (direction.lengthSqr() < 0.001D) {
                direction = new Vec3(0.0D, 1.0D, 0.0D);
            } else {
                direction = direction.normalize();
            }

            double distance = entityCenter.distanceTo(center);
            double falloff = 1.0D - Math.min(distance / burstRadius, 1.0D);

            double strength = knockbackStrength * Math.max(0.25D, falloff);
            double upwardStrength = upwardStrengthBase * Math.max(0.45D, falloff);

            entity.push(
                    direction.x * strength,
                    upwardStrength,
                    direction.z * strength
            );

            entity.hurtMarked = true;
        }

        if (level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.CLOUD,
                    center.x,
                    center.y,
                    center.z,
                    36,
                    1.0D,
                    1.0D,
                    1.0D,
                    0.12D
            );
        }

        level().playSound(
                null,
                BlockPos.containing(center),
                SoundEvents.GENERIC_EXPLODE,
                SoundSource.PLAYERS,
                0.6F,
                1.8F
        );
    }
}