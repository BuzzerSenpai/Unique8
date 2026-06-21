package com.buzzin.mixin;

import com.buzzin.mirror.MirrorOfRuinManager;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LivingEntity.class)
public abstract class MirrorLivingEntityMixin {

    /*
     * Protection, Fire Protection, Blast Protection, Projectile Protection,
     * and Feather Falling all feed into vanilla's damage-protection calculation.
     *
     * We redirect only that one calculation. Armor itself continues working;
     * only enchantment-based protection becomes zero.
     */
    @Redirect(
            method = "getDamageAfterMagicAbsorb",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getDamageProtection(Ljava/lang/Iterable;Lnet/minecraft/world/damagesource/DamageSource;)I"
            )
    )
    private int buzzin$disableProtectionEnchantments(
            Iterable<ItemStack> equipment,
            DamageSource source
    ) {
        LivingEntity self = (LivingEntity) (Object) this;

        if (MirrorOfRuinManager.isSuppressed(self)) {
            return 0;
        }

        return EnchantmentHelper.getDamageProtection(equipment, source);
    }
}