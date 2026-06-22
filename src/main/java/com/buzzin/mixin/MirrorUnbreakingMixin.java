package com.buzzin.mixin;

import com.buzzin.mirror.MirrorOfRuinManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ItemStack.class)
public abstract class MirrorUnbreakingMixin {

    /*
     * Vanilla checks the Unbreaking level inside ItemStack.hurt().
     *
     * While the owning player is inside a Mirror field, return zero.
     * Vanilla then applies normal durability loss as though the item
     * had no Unbreaking enchantment.
     */
    @Redirect(
            method = "hurt(ILnet/minecraft/util/RandomSource;Lnet/minecraft/server/level/ServerPlayer;)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getItemEnchantmentLevel(Lnet/minecraft/world/item/enchantment/Enchantment;Lnet/minecraft/world/item/ItemStack;)I"
            )
    )
    private int buzzin$disableUnbreakingInMirror(
            Enchantment enchantment,
            ItemStack stack,
            int durabilityAmount,
            RandomSource random,
            ServerPlayer player
    ) {
        if (enchantment == Enchantments.UNBREAKING
                && player != null
                && MirrorOfRuinManager.isSuppressed(player)) {
            return 0;
        }

        return EnchantmentHelper.getItemEnchantmentLevel(enchantment, stack);
    }
}