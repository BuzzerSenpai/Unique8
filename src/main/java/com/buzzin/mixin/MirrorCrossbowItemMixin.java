package com.buzzin.mixin;

import com.buzzin.mirror.MirrorOfRuinManager;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CrossbowItem.class)
public abstract class MirrorCrossbowItemMixin {

    /*
     * Multishot is normally decided while loading the crossbow.
     *
     * This runs immediately before firing instead, so a crossbow loaded
     * outside the Mirror field still loses its extra stored projectiles
     * if it is fired inside the field.
     */
    @Inject(
            method = "performShooting",
            at = @At("HEAD")
    )
    private static void buzzin$disablePreloadedMultishot(
            Level level,
            LivingEntity shooter,
            InteractionHand hand,
            ItemStack crossbowStack,
            float speed,
            float divergence,
            CallbackInfo ci
    ) {
        if (!MirrorOfRuinManager.isSuppressed(shooter)) {
            return;
        }

        if (EnchantmentHelper.getItemEnchantmentLevel(
                Enchantments.MULTISHOT,
                crossbowStack
        ) <= 0) {
            return;
        }

        CompoundTag crossbowTag = crossbowStack.getTag();

        if (crossbowTag == null
                || !crossbowTag.contains("ChargedProjectiles", Tag.TAG_LIST)) {
            return;
        }

        ListTag chargedProjectiles = crossbowTag.getList(
                "ChargedProjectiles",
                Tag.TAG_COMPOUND
        );

        if (chargedProjectiles.size() <= 1) {
            return;
        }

        /*
         * Keep only the central stored projectile.
         * Vanilla fires it, then clears ChargedProjectiles normally.
         */
        ListTag singleProjectile = new ListTag();
        singleProjectile.add(chargedProjectiles.getCompound(0).copy());

        crossbowTag.put("ChargedProjectiles", singleProjectile);
    }

    /*
     * Piercing is applied while vanilla creates the arrow.
     *
     * When the shooter is in the Mirror field, the Piercing lookup returns
     * zero, so the arrow cannot pass through entities.
     */
    @Redirect(
            method = "getArrow",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getItemEnchantmentLevel(Lnet/minecraft/world/item/enchantment/Enchantment;Lnet/minecraft/world/item/ItemStack;)I"
            )
    )
    private static int buzzin$disablePiercingOnCreatedArrow(
            Enchantment enchantment,
            ItemStack stackBeingChecked,
            Level level,
            LivingEntity shooter,
            ItemStack crossbowStack,
            ItemStack arrowStack
    ) {
        if (enchantment == Enchantments.PIERCING
                && MirrorOfRuinManager.isSuppressed(shooter)) {
            return 0;
        }

        return EnchantmentHelper.getItemEnchantmentLevel(
                enchantment,
                stackBeingChecked
        );
    }
}