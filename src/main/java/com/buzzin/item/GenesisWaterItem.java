package com.buzzin.item;

import com.buzzin.entity.GenesisWaterBottleEntity;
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
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class GenesisWaterItem extends Item {
    public GenesisWaterItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (MirrorOfRuinManager.isSuppressed(player)) {
            if (!level.isClientSide) {
                player.displayClientMessage(
                        Component.literal("The Mirror of Ruin nullifies Genesis Water.")
                                .withStyle(ChatFormatting.DARK_RED),
                        true
                );
            }

            return InteractionResultHolder.fail(stack);
        }

        level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.SPLASH_POTION_THROW,
                SoundSource.PLAYERS,
                0.5F,
                0.8F
        );

        if (!level.isClientSide) {
            GenesisWaterBottleEntity projectile = new GenesisWaterBottleEntity(level, player);
            projectile.setItem(stack.copy());
            projectile.shootFromRotation(
                    player,
                    player.getXRot(),
                    player.getYRot(),
                    0.0F,
                    0.75F,
                    1.0F
            );

            level.addFreshEntity(projectile);
        }

        if (!player.getAbilities().instabuild) {
            stack.hurtAndBreak(1, player, brokenPlayer -> {
                brokenPlayer.broadcastBreakEvent(hand);
            });
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(this.getDescriptionId(stack))
                .withStyle(ChatFormatting.AQUA);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F - (float) stack.getDamageValue() * 13.0F / (float) stack.getMaxDamage());
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x3F76E4;
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        tooltip.add(Component.literal("Splash bottle with four uses.")
                .withStyle(ChatFormatting.GRAY));

        tooltip.add(Component.literal("Creates a sphere of Genesis Water.")
                .withStyle(ChatFormatting.AQUA));

        tooltip.add(Component.literal("Entities inside are slowed and weakened by fatigue.")
                .withStyle(ChatFormatting.DARK_AQUA));
    }
}