package com.buzzin.item;

import com.buzzin.config.Unique8Config;
import com.buzzin.entity.ZeusJuicesSnowballEntity;
import com.buzzin.mirror.MirrorOfRuinManager;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.minecraft.world.level.Level;

public class ZeusJuicesItem extends Item {

    public ZeusJuicesItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            InteractionHand hand
    ) {
        ItemStack stack = player.getItemInHand(hand);

        /*
         * The Mirror suppresses Zeus's Juices before it can be thrown.
         */
        if (MirrorOfRuinManager.isSuppressed(player)) {
            if (!level.isClientSide) {
                player.displayClientMessage(
                        Component.literal(
                                "The Mirror of Ruin nullifies Zeus's Juices."
                        ).withStyle(ChatFormatting.DARK_RED),
                        true
                );
            }

            return InteractionResultHolder.fail(stack);
        }

        /*
         * The server handles XP removal and entity creation.
         */
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }

        Unique8Config.ZeusJuicesConfig config =
                Unique8Config.get().zeusJuices;

        int levelCost = Math.max(0, config.levelCost);

        boolean bypassCost = player.getAbilities().instabuild
                && config.creativePlayersBypassXpCost;

        if (!bypassCost && player.experienceLevel < levelCost) {
            player.displayClientMessage(
                    Component.literal(
                            "Zeus's Juices requires "
                                    + levelCost
                                    + " level"
                                    + (levelCost == 1 ? "." : "s.")
                    ).withStyle(ChatFormatting.RED),
                    true
            );

            return InteractionResultHolder.fail(stack);
        }

        if (!bypassCost) {
            player.giveExperienceLevels(-levelCost);
        }

        ZeusJuicesSnowballEntity snowball =
                new ZeusJuicesSnowballEntity(level, player);

        snowball.shootFromRotation(
                player,
                player.getXRot(),
                player.getYRot(),
                0.0F,
                config.throwSpeed,
                config.throwDivergence
        );

        level.addFreshEntity(snowball);

        level.playSound(
                null,
                player.blockPosition(),
                SoundEvents.SNOWBALL_THROW,
                SoundSource.PLAYERS,
                0.5F,
                0.9F
        );

        return InteractionResultHolder.success(stack);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}