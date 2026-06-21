package com.buzzin.event;

import com.buzzin.item.AtlasStepItem;
import com.buzzin.item.ModItems;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.ItemStack;

import com.buzzin.event.AtlasStepTeleportScheduler;

public class AtlasStepEvents {
    public static void register() {
        UseItemCallback.EVENT.register((player, level, hand) -> {
            ItemStack stack = player.getItemInHand(hand);

            if (!AtlasStepItem.isBoundAtlasStepMap(stack)) {
                return InteractionResultHolder.pass(stack);
            }

            if (level.isClientSide) {
                return InteractionResultHolder.success(stack);
            }

            if (!(player instanceof ServerPlayer serverPlayer)) {
                return InteractionResultHolder.fail(stack);
            }

            if (player.isShiftKeyDown()) {
                ItemStack freshAtlasStep = new ItemStack(ModItems.ATLAS_STEP);
                serverPlayer.setItemInHand(hand, freshAtlasStep);

                player.displayClientMessage(
                        Component.literal("Atlas Step has been emptied.")
                                .withStyle(ChatFormatting.YELLOW),
                        true
                );

                return InteractionResultHolder.success(freshAtlasStep);
            }

            AtlasStepTeleportScheduler.start(serverPlayer, stack);

            return InteractionResultHolder.success(stack);
        });
    }
}