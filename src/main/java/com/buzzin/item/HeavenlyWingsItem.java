package com.buzzin.item;

import com.buzzin.mirror.MirrorOfRuinManager;

import net.fabricmc.fabric.api.entity.event.v1.FabricElytraItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

import java.util.List;

public class HeavenlyWingsItem extends Item implements FabricElytraItem {

    public HeavenlyWingsItem(Properties properties) {
        super(properties);
    }

    /*
     * Fabric calls this when the player tries to begin elytra flight
     * and every tick while they are gliding.
     *
     * We intentionally do NOT call doVanillaElytraTick().
     * That is what prevents durability loss.
     */
    @Override
    public boolean useCustomElytra(
            LivingEntity entity,
            ItemStack chestStack,
            boolean tickElytra
    ) {
        return !MirrorOfRuinManager.isSuppressed(entity);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(this.getDescriptionId(stack))
                .withStyle(ChatFormatting.GOLD);
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        tooltip.add(
                Component.literal("Eternal wings that never decay.")
                        .withStyle(ChatFormatting.GRAY)
        );

        tooltip.add(
                Component.literal("While gliding, right-click for a boost.")
                        .withStyle(ChatFormatting.AQUA)
        );
    }
}