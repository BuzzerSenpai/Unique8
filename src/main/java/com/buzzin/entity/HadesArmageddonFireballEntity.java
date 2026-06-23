package com.buzzin.entity;

import com.buzzin.mirror.MirrorOfRuinManager;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import net.minecraft.world.entity.projectile.LargeFireball;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class HadesArmageddonFireballEntity extends LargeFireball {

    private int customExplosionPower = 2;
    private double projectileSpeed = 0.75D;
    private boolean createsFire = true;

    /*
     * False = the fireball is waiting in the air to be struck.
     * True = it has a direction and is meant to travel.
     */
    private boolean launched = false;

    /*
     * Used only while inside the Mirror field.
     * The last strike inside the field becomes the direction used when
     * the field disappears.
     */
    private boolean mirrorSuspended = false;
    private Vec3 pendingDirection = Vec3.ZERO;

    /*
     * Required by FabricEntityTypeBuilder and ModEntities:
     *
     * HadesArmageddonFireballEntity::new
     */
    public HadesArmageddonFireballEntity(
            EntityType<? extends HadesArmageddonFireballEntity> entityType,
            Level level
    ) {
        super(entityType, level);

        this.setItem(new ItemStack(Items.FIRE_CHARGE));

        /*
         * Hades controls its own movement with setDeltaMovement().
         * It does not use vanilla fireball acceleration.
         */
        this.xPower = 0.0D;
        this.yPower = 0.0D;
        this.zPower = 0.0D;
    }

    /*
     * This constructor will be used later by HadesArmageddonItem.
     *
     * It stores the stats at summon time, so an already-spawned fireball
     * keeps its own power and speed even after a future config hotfix.
     */
    public HadesArmageddonFireballEntity(
            Level level,
            LivingEntity owner,
            int explosionPower,
            double projectileSpeed,
            boolean createsFire
    ) {
        this(ModEntities.HADES_ARMAGEDDON_FIREBALL, level);

        this.setOwner(owner);
        this.customExplosionPower = explosionPower;
        this.projectileSpeed = projectileSpeed;
        this.createsFire = createsFire;
    }

    @Override
    public void tick() {
        /*
         * The server controls all custom Hades behavior.
         * The client still runs vanilla ticking for normal visual updates.
         */
        if (level().isClientSide) {
            super.tick();
            return;
        }

        /*
         * A Mirror freezes the projectile based on the fireball's location,
         * not the location of the player who originally summoned it.
         */
        if (MirrorOfRuinManager.isSuppressed(this)) {
            mirrorSuspended = true;
            setDeltaMovement(Vec3.ZERO);
            return;
        }

        /*
         * The Mirror stopped affecting this projectile.
         * Resume using the final direction recorded while suspended.
         */
        if (mirrorSuspended) {
            mirrorSuspended = false;

            if (launched && pendingDirection.lengthSqr() > 0.0001D) {
                launchInDirection(pendingDirection);
            }
        }

        /*
         * A newly summoned fireball remains still until it is hit.
         */
        if (!launched) {
            setDeltaMovement(Vec3.ZERO);
            return;
        }

        super.tick();
    }

    /*
     * Prevent vanilla drag from slowing the fireball after launch.
     */
    @Override
    protected float getInertia() {
        return 1.0F;
    }

    /*
     * Punching or shooting the fireball changes its intended direction.
     *
     * While in a Mirror field, this does not move it immediately.
     * It only updates pendingDirection.
     */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide) {
            return true;
        }

        Vec3 direction = getRedirectDirection(source);

        if (direction.lengthSqr() <= 0.0001D) {
            return false;
        }

        Entity attacker = source.getEntity();

        if (attacker != null) {
            setOwner(attacker);
        }

        pendingDirection = direction.normalize();
        launched = true;

        if (MirrorOfRuinManager.isSuppressed(this)) {
            mirrorSuspended = true;
            setDeltaMovement(Vec3.ZERO);
        } else {
            mirrorSuspended = false;
            launchInDirection(pendingDirection);
        }

        level().playSound(
                null,
                blockPosition(),
                SoundEvents.GHAST_SHOOT,
                SoundSource.HOSTILE,
                1.0F,
                1.0F
        );

        return true;
    }

    private Vec3 getRedirectDirection(DamageSource source) {
        Entity directEntity = source.getDirectEntity();
        Entity attacker = source.getEntity();

        /*
         * Arrows and other projectiles use their existing travel direction.
         */
        if (directEntity != null && directEntity != attacker) {
            Vec3 projectileVelocity = directEntity.getDeltaMovement();

            if (projectileVelocity.lengthSqr() > 0.0001D) {
                return projectileVelocity.normalize();
            }
        }

        /*
         * Punches use the hitter's current look direction.
         */
        if (attacker != null) {
            Vec3 lookDirection = attacker.getLookAngle();

            if (lookDirection.lengthSqr() > 0.0001D) {
                return lookDirection.normalize();
            }
        }

        return Vec3.ZERO;
    }

    private void launchInDirection(Vec3 direction) {
        Vec3 normalizedDirection = direction.normalize();

        pendingDirection = normalizedDirection;

        xPower = 0.0D;
        yPower = 0.0D;
        zPower = 0.0D;

        setDeltaMovement(normalizedDirection.scale(projectileSpeed));
    }

    /*
     * Explosion damage handles entities. This avoids a separate direct-hit
     * damage event from LargeFireball before the explosion occurs.
     */
    @Override
    protected void onHitEntity(EntityHitResult hitResult) {
    }

    @Override
    protected void onHit(HitResult hitResult) {
        if (level().isClientSide || mirrorSuspended || !launched) {
            return;
        }

        level().explode(
                this,
                getX(),
                getY(),
                getZ(),
                customExplosionPower,
                createsFire,
                Level.ExplosionInteraction.MOB
        );

        discard();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);

        tag.putInt("HadesExplosionPower", customExplosionPower);
        tag.putDouble("HadesProjectileSpeed", projectileSpeed);
        tag.putBoolean("HadesCreatesFire", createsFire);

        tag.putBoolean("HadesLaunched", launched);
        tag.putBoolean("HadesMirrorSuspended", mirrorSuspended);

        tag.putDouble("HadesDirectionX", pendingDirection.x);
        tag.putDouble("HadesDirectionY", pendingDirection.y);
        tag.putDouble("HadesDirectionZ", pendingDirection.z);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        if (tag.contains("HadesExplosionPower")) {
            customExplosionPower = tag.getInt("HadesExplosionPower");
        }

        if (tag.contains("HadesProjectileSpeed")) {
            projectileSpeed = tag.getDouble("HadesProjectileSpeed");
        }

        if (tag.contains("HadesCreatesFire")) {
            createsFire = tag.getBoolean("HadesCreatesFire");
        }

        launched = tag.getBoolean("HadesLaunched");
        mirrorSuspended = tag.getBoolean("HadesMirrorSuspended");

        pendingDirection = new Vec3(
                tag.getDouble("HadesDirectionX"),
                tag.getDouble("HadesDirectionY"),
                tag.getDouble("HadesDirectionZ")
        );
    }
}