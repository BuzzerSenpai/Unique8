package com.buzzin.mixin;

import com.buzzin.mirror.MirrorOfRuinManager;
import com.buzzin.arrow.MirrorArrowData;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.EntityHitResult;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractArrow.class)
public abstract class MirrorAbstractArrowMixin implements MirrorArrowData {

    @Unique
    private double buzzin$powerBonus = 0.0D;

    @Unique
    private boolean buzzin$restoreAfterHit = false;

    @Unique
    private double buzzin$savedBaseDamage;

    @Unique
    private int buzzin$savedKnockback;

    @Unique
    private int buzzin$savedFireTicks;

    @Override
    public void buzzin$setPowerBonus(double powerBonus) {
        this.buzzin$powerBonus = powerBonus;
    }

    /*
     * Runs before vanilla applies arrow damage, fire, and knockback.
     *
     * The arrow may have been fired outside the field. What matters here
     * is whether the entity it hits is currently suppressed.
     */
    @Inject(
            method = "onHitEntity",
            at = @At("HEAD")
    )
    private void buzzin$nullifyArrowEffectsInsideMirror(
            EntityHitResult hitResult,
            CallbackInfo ci
    ) {
        Entity hitEntity = hitResult.getEntity();

        if (!(hitEntity instanceof LivingEntity target)) {
            return;
        }

        if (!MirrorOfRuinManager.isSuppressed(target)) {
            return;
        }

        AbstractArrow arrow = (AbstractArrow) (Object) this;

        this.buzzin$restoreAfterHit = true;
        this.buzzin$savedBaseDamage = arrow.getBaseDamage();
        this.buzzin$savedKnockback = arrow.getKnockback();
        this.buzzin$savedFireTicks = arrow.getRemainingFireTicks();

        /*
         * Remove only the Power bonus that was stored when the bow fired.
         * Critical-arrow damage still works because it is not an enchantment.
         */
        if (this.buzzin$powerBonus > 0.0D) {
            double normalDamage = Math.max(
                    0.0D,
                    this.buzzin$savedBaseDamage - this.buzzin$powerBonus
            );

            arrow.setBaseDamage(normalDamage);
        }

        // Nullifies Punch.
        arrow.setKnockback(0);

        // Nullifies Flame for this hit.
        arrow.clearFire();
    }

    /*
     * Restores the projectile after vanilla has processed the collision.
     *
     * This matters mainly for unusual arrows that can continue existing
     * after a collision. A normal bow arrow usually disappears or embeds
     * immediately after hitting an entity.
     */
    @Inject(
            method = "onHitEntity",
            at = @At("RETURN")
    )
    private void buzzin$restoreArrowEffectsAfterMirrorHit(
            EntityHitResult hitResult,
            CallbackInfo ci
    ) {
        if (!this.buzzin$restoreAfterHit) {
            return;
        }

        AbstractArrow arrow = (AbstractArrow) (Object) this;

        arrow.setBaseDamage(this.buzzin$savedBaseDamage);
        arrow.setKnockback(this.buzzin$savedKnockback);
        arrow.setRemainingFireTicks(this.buzzin$savedFireTicks);

        this.buzzin$restoreAfterHit = false;
    }
}