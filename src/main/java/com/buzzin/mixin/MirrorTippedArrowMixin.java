package com.buzzin.mixin;

import com.buzzin.mirror.MirrorOfRuinManager;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Arrow;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Arrow.class)
public abstract class MirrorTippedArrowMixin {

    /*
     * Arrow.doPostHurtEffects is where tipped arrows apply their
     * potion effects after hitting a living target.
     */
    @Inject(
            method = "doPostHurtEffects",
            at = @At("HEAD"),
            cancellable = true
    )
    private void buzzin$blockTippedArrowEffectsInMirror(
            LivingEntity target,
            CallbackInfo ci
    ) {
        if (MirrorOfRuinManager.isSuppressed(target)) {
            ci.cancel();
        }
    }
}