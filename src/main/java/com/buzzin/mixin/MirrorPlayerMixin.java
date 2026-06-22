package com.buzzin.mixin;

import com.buzzin.mirror.MirrorOfRuinManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Player.class)
public abstract class MirrorPlayerMixin {

    /*
     * Sharpness, Smite, and Bane of Arthropods contribute through
     * EnchantmentHelper.getDamageBonus during Player.attack().
     *
     * The bonus is removed if either:
     * - the attacker is inside a Mirror field, or
     * - the target is inside a Mirror field.
     *
     * This makes the Mirror act as a real anti-magic zone rather than only
     * disabling enchantments for the person holding the weapon.
     */
    @Redirect(
            method = "attack",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getDamageBonus(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/MobType;)F"
            )
    )
    private float buzzin$disableWeaponDamageEnchantments(
            ItemStack stack,
            MobType mobType,
            Entity target
    ) {
        Player self = (Player) (Object) this;

        if (MirrorOfRuinManager.isSuppressed(self)) {
            return 0.0F;
        }

        if (target instanceof LivingEntity livingTarget
                && MirrorOfRuinManager.isSuppressed(livingTarget)) {
            return 0.0F;
        }

        return EnchantmentHelper.getDamageBonus(stack, mobType);
    }
}