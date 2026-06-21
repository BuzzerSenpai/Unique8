package com.buzzin.event;

import com.buzzin.item.ModItems;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.ChatFormatting;
import net.minecraft.world.entity.LivingEntity;

import com.buzzin.config.Unique8Config;

public class Unique8Events {
    public static void register() {
        AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
            ItemStack stack = player.getItemInHand(hand);

            if (stack.is(ModItems.AXE_OF_CREATION)) {
                if (!level.isClientSide) {
                    player.displayClientMessage(
                            Component.literal("The Axe of Creation cannot break blocks."),
                            true
                    );
                }

                return InteractionResult.FAIL;
            }

            return InteractionResult.PASS;
        });

        AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            ItemStack stack = player.getItemInHand(hand);

            if (stack.is(ModItems.AXE_OF_CREATION)) {
                if (!level.isClientSide) {
                    player.displayClientMessage(
                            Component.literal("The Axe of Creation cannot be used as a weapon."),
                            true
                    );
                }

                return InteractionResult.FAIL;
            }

            if (stack.is(ModItems.GENTLEMANS_GUST)) {
                if (!level.isClientSide && entity instanceof LivingEntity livingEntity) {
                    Unique8Config.GentlemansGustConfig config = Unique8Config.get().gentlemansGust;

                    double strength = config.meleeKnockbackStrength;
                    double upwardStrength = config.meleeUpwardStrength;

                    double dx = livingEntity.getX() - player.getX();
                    double dz = livingEntity.getZ() - player.getZ();

                    double length = Math.sqrt(dx * dx + dz * dz);

                    if (length < 0.001D) {
                        dx = -Math.sin(Math.toRadians(player.getYRot()));
                        dz = Math.cos(Math.toRadians(player.getYRot()));
                        length = 1.0D;
                    }

                    dx /= length;
                    dz /= length;

                    livingEntity.push(dx * strength, upwardStrength, dz * strength);
                    livingEntity.hurtMarked = true;

                    player.displayClientMessage(
                            Component.literal("A gentlemanly gust sends them flying.")
                                    .withStyle(ChatFormatting.GOLD),
                            true
                    );
                }

                return InteractionResult.SUCCESS;
            }

            return InteractionResult.PASS;
        });
    }
}