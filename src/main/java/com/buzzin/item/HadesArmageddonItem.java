package com.buzzin.item;

import com.buzzin.config.Unique8Config;
import com.buzzin.entity.HadesArmageddonFireballEntity;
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
import net.minecraft.world.phys.Vec3;

public class HadesArmageddonItem extends Item {

    private static final String TIER_KEY = "HadesExplosionTier";

    public HadesArmageddonItem(Properties properties) {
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
         * The holder is also suppressed by their own Mirror field.
         */
        if (MirrorOfRuinManager.isSuppressed(player)) {
            if (!level.isClientSide) {
                player.displayClientMessage(
                        Component.literal(
                                "The Mirror of Ruin nullifies Hades Armageddon."
                        ).withStyle(ChatFormatting.DARK_RED),
                        true
                );
            }

            return InteractionResultHolder.fail(stack);
        }

        /*
         * Sneak-right-click cycles the chosen explosion tier.
         */
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                cycleTier(player, stack);
            }

            return InteractionResultHolder.sidedSuccess(
                    stack,
                    level.isClientSide
            );
        }

        /*
         * The server is the only side that charges XP and creates the entity.
         */
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }

        Unique8Config.HadesArmageddonConfig config =
                Unique8Config.get().hadesArmageddon;

        int tier = getTier(stack);

        Unique8Config.HadesTierConfig tierConfig =
                config.getTier(tier);

        int levelCost = Math.max(0, tierConfig.levelCost);

        if (!player.getAbilities().instabuild
                && player.experienceLevel < levelCost) {

            player.displayClientMessage(
                    Component.literal(
                            "Hades Armageddon requires "
                                    + levelCost
                                    + " levels."
                    ).withStyle(ChatFormatting.RED),
                    true
            );

            return InteractionResultHolder.fail(stack);
        }

        if (!player.getAbilities().instabuild) {
            player.giveExperienceLevels(-levelCost);
        }

        double spawnDistance = Math.max(
                0.5D,
                Math.min(config.spawnDistance, 16.0D)
        );

        double projectileSpeed = Math.max(
                0.05D,
                Math.min(config.projectileSpeed, 5.0D)
        );

        int explosionPower = Math.max(
                0,
                Math.min(tierConfig.explosionPower, 32)
        );

        Vec3 direction = player.getLookAngle().normalize();

        Vec3 spawnPosition = player.getEyePosition()
                .add(direction.scale(spawnDistance));

        HadesArmageddonFireballEntity fireball =
                new HadesArmageddonFireballEntity(
                        level,
                        player,
                        explosionPower,
                        projectileSpeed,
                        config.createsFire
                );

        fireball.moveTo(
                spawnPosition.x,
                spawnPosition.y,
                spawnPosition.z,
                player.getYRot(),
                player.getXRot()
        );

        level.addFreshEntity(fireball);

        level.playSound(
                null,
                player.blockPosition(),
                SoundEvents.GHAST_AMBIENT,
                SoundSource.PLAYERS,
                1.0F,
                0.8F
        );

        player.displayClientMessage(
                Component.literal("Hades Armageddon awaits a strike.")
                        .withStyle(ChatFormatting.GOLD),
                true
        );

        return InteractionResultHolder.success(stack);
    }

    private static int getTier(ItemStack stack) {
        int tier = stack.getOrCreateTag().getInt(TIER_KEY);

        int tierCount = Unique8Config.get()
                .hadesArmageddon
                .getTierCount();

        if (tier < 0 || tier >= tierCount) {
            return 0;
        }

        return tier;
    }

    private static void cycleTier(Player player, ItemStack stack) {
        Unique8Config.HadesArmageddonConfig config =
                Unique8Config.get().hadesArmageddon;

        int nextTier = (getTier(stack) + 1) % config.getTierCount();

        stack.getOrCreateTag().putInt(TIER_KEY, nextTier);

        Unique8Config.HadesTierConfig tierConfig =
                config.getTier(nextTier);

        player.displayClientMessage(
                Component.literal(
                        "Hades Armageddon: Tier "
                                + (nextTier + 1)
                                + " — Power "
                                + tierConfig.explosionPower
                                + " — Cost "
                                + tierConfig.levelCost
                                + " levels"
                ).withStyle(ChatFormatting.GOLD),
                true
        );
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}