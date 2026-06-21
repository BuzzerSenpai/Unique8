package com.buzzin.mixin;

import com.buzzin.mirror.MirrorOfRuinManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentHelper.class)
public abstract class MirrorEnchantmentHelperMixin {

    /*
     * Disables enchantments that vanilla checks through an equipped entity.
     *
     * This catches equipment-based checks such as Feather Falling and some
     * other armor-enchantment lookups.
     */
    @Inject(
            method = "getEnchantmentLevel(Lnet/minecraft/world/item/enchantment/Enchantment;Lnet/minecraft/world/entity/LivingEntity;)I",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void buzzin$disableEquipmentEnchantments(
            Enchantment enchantment,
            LivingEntity entity,
            CallbackInfoReturnable<Integer> cir
    ) {
        if (MirrorOfRuinManager.isSuppressed(entity)) {
            cir.setReturnValue(0);
        }
    }

    /*
     * All of these have the same signature:
     * (LivingEntity) -> int
     */
    @Inject(
            method = {
                    "getKnockbackBonus",
                    "getFireAspect",
                    "getRespiration",
                    "getDepthStrider",
                    "getBlockEfficiency",
                    "getMobLooting"
            },
            at = @At("HEAD"),
            cancellable = true
    )
    private static void buzzin$disableIntegerEnchantments(
            LivingEntity entity,
            CallbackInfoReturnable<Integer> cir
    ) {
        if (MirrorOfRuinManager.isSuppressed(entity)) {
            cir.setReturnValue(0);
        }
    }

    /*
     * Sweeping Edge and Swift Sneak.
     * Both return a float and receive the entity using the enchantment.
     */
    @Inject(
            method = {
                    "getSweepingDamageRatio",
                    "getSneakingSpeedBonus"
            },
            at = @At("HEAD"),
            cancellable = true
    )
    private static void buzzin$disableFloatEnchantments(
            LivingEntity entity,
            CallbackInfoReturnable<Float> cir
    ) {
        if (MirrorOfRuinManager.isSuppressed(entity)) {
            cir.setReturnValue(0.0F);
        }
    }

    /*
     * Aqua Affinity, Frost Walker, and Soul Speed.
     */
    @Inject(
            method = {
                    "hasAquaAffinity",
                    "hasFrostWalker",
                    "hasSoulSpeed"
            },
            at = @At("HEAD"),
            cancellable = true
    )
    private static void buzzin$disableBooleanEnchantments(
            LivingEntity entity,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (MirrorOfRuinManager.isSuppressed(entity)) {
            cir.setReturnValue(false);
        }
    }

    /*
     * Thorns: wearer reacts after taking damage.
     */
    @Inject(
            method = "doPostHurtEffects",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void buzzin$disableThorns(
            LivingEntity user,
            Entity attacker,
            CallbackInfo ci
    ) {
        if (MirrorOfRuinManager.isSuppressed(user)
                || attacker instanceof LivingEntity livingAttacker
                && MirrorOfRuinManager.isSuppressed(livingAttacker)) {
            ci.cancel();
        }
    }

    /*
     * Fire Aspect and other attack-triggered enchantment effects.
     */
    @Inject(
            method = "doPostDamageEffects",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void buzzin$disableAttackTriggeredEnchantments(
            LivingEntity user,
            Entity target,
            CallbackInfo ci
    ) {
        if (MirrorOfRuinManager.isSuppressed(user)
                || target instanceof LivingEntity livingTarget
                && MirrorOfRuinManager.isSuppressed(livingTarget)) {
            ci.cancel();
        }
    }
}