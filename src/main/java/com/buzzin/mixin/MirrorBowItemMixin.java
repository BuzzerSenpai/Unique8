package com.buzzin.mixin;

import com.buzzin.mirror.MirrorOfRuinManager;
import com.buzzin.arrow.MirrorArrowData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BowItem.class)
public abstract class MirrorBowItemMixin {

    private static final ResourceLocation POWER_ID =
            new ResourceLocation("minecraft", "power");

    private static final ResourceLocation PUNCH_ID =
            new ResourceLocation("minecraft", "punch");

    private static final ResourceLocation FLAME_ID =
            new ResourceLocation("minecraft", "flame");

    private static final ResourceLocation INFINITY_ID =
            new ResourceLocation("minecraft", "infinity");

    /*
     * BowItem.releaseUsing() checks enchantment levels as the arrow is fired.
     *
     * This redirects only those lookups. The original bow stack remains in
     * use, so durability and all ordinary bow behavior remain normal.
     */
    @Redirect(
            method = "releaseUsing",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getItemEnchantmentLevel(Lnet/minecraft/world/item/enchantment/Enchantment;Lnet/minecraft/world/item/ItemStack;)I"
            )
    )
    private int buzzin$disableBowEnchantments(
            Enchantment enchantment,
            ItemStack enchantedStack,
            ItemStack bowStack,
            Level level,
            LivingEntity user,
            int remainingUseTicks
    ) {
        if (MirrorOfRuinManager.isSuppressed(user)
                && isBowCombatEnchantment(enchantment)) {
            return 0;
        }

        return EnchantmentHelper.getItemEnchantmentLevel(
                enchantment,
                enchantedStack
        );
    }

    private static boolean isBowCombatEnchantment(Enchantment enchantment) {
        ResourceLocation id = EnchantmentHelper.getEnchantmentId(enchantment);

        return POWER_ID.equals(id)
                || PUNCH_ID.equals(id)
                || FLAME_ID.equals(id)
                || INFINITY_ID.equals(id);
    }
    @Redirect(
            method = "releaseUsing",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/projectile/AbstractArrow;setBaseDamage(D)V"
            )
    )
    private void buzzin$rememberPowerDamageOnArrow(
            AbstractArrow arrow,
            double enchantedBaseDamage,
            ItemStack bowStack,
            Level level,
            LivingEntity shooter,
            int remainingUseTicks
    ) {
        double normalBaseDamage = arrow.getBaseDamage();

        arrow.setBaseDamage(enchantedBaseDamage);

        /*
         * In BowItem.releaseUsing, this call occurs when vanilla applies Power.
         * Store only the added amount, rather than assuming a fixed formula.
         */
        if (enchantedBaseDamage > normalBaseDamage
                && arrow instanceof MirrorArrowData mirrorArrowData) {

            mirrorArrowData.buzzin$setPowerBonus(
                    enchantedBaseDamage - normalBaseDamage
            );
        }
    }
}