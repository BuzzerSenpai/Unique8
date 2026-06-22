package com.buzzin.mixin;

import com.buzzin.mirror.MirrorOfRuinManager;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ExperienceOrb.class)
public abstract class MirrorExperienceOrbMixin {

    @Inject(
            method = "repairPlayerItems",
            at = @At("HEAD"),
            cancellable = true
    )
    private void buzzin$disableMendingInMirror(
            Player player,
            int experienceAmount,
            CallbackInfoReturnable<Integer> cir
    ) {
        if (MirrorOfRuinManager.isSuppressed(player)) {
            cir.setReturnValue(experienceAmount);
        }
    }
}