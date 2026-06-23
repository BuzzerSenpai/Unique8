package com.buzzin.entity;

import com.buzzin.config.Unique8Config;

import net.minecraft.server.level.ServerPlayer;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;

import net.minecraft.world.entity.projectile.Snowball;

import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;

public class ZeusJuicesSnowballEntity extends Snowball {

    private int lightningTickCounter = 0;

    public ZeusJuicesSnowballEntity(
            EntityType<? extends ZeusJuicesSnowballEntity> entityType,
            Level level
    ) {
        super(entityType, level);
    }

    public ZeusJuicesSnowballEntity(
            Level level,
            LivingEntity owner
    ) {
        this(ModEntities.ZEUS_JUICES_SNOWBALL, level);

        this.setOwner(owner);

        /*
         * Our custom entity type bypasses vanilla Snowball's normal
         * owner constructor, so we must place it at the thrower's eye level.
         */
        this.setPos(
                owner.getX(),
                owner.getEyeY() - 0.1D,
                owner.getZ()
        );
    }

    @Override
    public void tick() {
        super.tick();

        if (level().isClientSide || isRemoved()) {
            return;
        }

        Unique8Config.ZeusJuicesConfig config =
                Unique8Config.get().zeusJuices;

        lightningTickCounter++;

        if (lightningTickCounter % config.lightningIntervalTicks != 0) {
            return;
        }

        summonLightningAndApplyEffects();
    }

    private void summonLightningAndApplyEffects() {
        Unique8Config.ZeusJuicesConfig config =
                Unique8Config.get().zeusJuices;

        LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(level());

        if (lightning != null) {
            lightning.moveTo(getX(), getY(), getZ());
            lightning.setVisualOnly(true);

            level().addFreshEntity(lightning);
        }

        Entity owner = getOwner();

        double radius = config.lightningEffectRadius;

        /*
         * Lightning is treated as a vertical strike column:
         * radius blocks sideways, 2 blocks below, 4 blocks above.
         *
         * This is more reliable than comparing only a player's feet to the
         * snowball's exact midair point.
         */
        AABB strikeBox = new AABB(
                getX() - radius,
                getY() - 2.0D,
                getZ() - radius,
                getX() + radius,
                getY() + 4.0D,
                getZ() + radius
        );

        for (ServerPlayer target : level().getEntitiesOfClass(
                ServerPlayer.class,
                strikeBox
        )) {
            if (!target.isAlive() || target == owner) {
                continue;
            }

            double horizontalX = target.getX() - getX();
            double horizontalZ = target.getZ() - getZ();

            if (horizontalX * horizontalX + horizontalZ * horizontalZ
                    > radius * radius) {
                continue;
            }

            target.addEffect(
                    new MobEffectInstance(
                            MobEffects.CONFUSION,
                            config.effectDurationTicks,
                            config.nauseaAmplifier
                    )
            );

            target.addEffect(
                    new MobEffectInstance(
                            MobEffects.MOVEMENT_SLOWDOWN,
                            config.effectDurationTicks,
                            config.slownessAmplifier
                    )
            );
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult hitResult) {
        if (!level().isClientSide) {
            Entity target = hitResult.getEntity();

            if (target instanceof LivingEntity livingTarget) {
                /*
                 * Direct snowball hit = immediate kill.
                 *
                 * This is intentionally separate from lightning damage,
                 * so Zeus lightning immunity will not protect someone
                 * from being struck by the snowball itself.
                 */
                livingTarget.kill();
            }
        }

        super.onHitEntity(hitResult);
    }
}