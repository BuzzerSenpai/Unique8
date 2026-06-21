package com.buzzin.mixin;

import com.buzzin.effect.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class PlayerMiningSpeedMixin {
    @Inject(method = "getDestroySpeed", at = @At("RETURN"), cancellable = true)
    private void unique8$applyGenesisHindranceMiningSpeed(
            BlockState state,
            CallbackInfoReturnable<Float> cir
    ) {
        Player player = (Player) (Object) this;
        MobEffectInstance effect = player.getEffect(ModEffects.GENESIS_HINDRANCE);

        if (effect == null) {
            return;
        }

        float multiplier = getGenesisMiningMultiplier(effect.getAmplifier());

        cir.setReturnValue(cir.getReturnValue() * multiplier);
    }

    private static float getGenesisMiningMultiplier(int amplifier) {
        if (amplifier <= 0) {
            return 0.3F;
        }

        if (amplifier == 1) {
            return 0.09F;
        }

        if (amplifier == 2) {
            return 0.0027F;
        }

        return 0.00081F;
    }
}