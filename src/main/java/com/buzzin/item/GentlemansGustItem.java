package com.buzzin.item;

import com.buzzin.entity.GentlemansGustProjectileEntity;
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

import com.buzzin.config.Unique8Config;

public class GentlemansGustItem extends Item {
    public GentlemansGustItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (MirrorOfRuinManager.isSuppressed(player)) {
            if (!level.isClientSide) {
                player.displayClientMessage(
                        Component.literal("The Mirror of Ruin nullifies Gentleman's Gust.")
                                .withStyle(ChatFormatting.DARK_RED),
                        true
                );
            }

            return InteractionResultHolder.fail(stack);
        }

        Unique8Config.GentlemansGustConfig config = Unique8Config.get().gentlemansGust;

        level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.TRIDENT_THROW,
                SoundSource.PLAYERS,
                0.6F,
                1.8F
        );

        if (!level.isClientSide) {
            GentlemansGustProjectileEntity projectile = new GentlemansGustProjectileEntity(level, player);

            projectile.shootFromRotation(
                    player,
                    player.getXRot(),
                    player.getYRot(),
                    0.0F,
                    config.projectileSpeed,
                    config.projectileDivergence
            );

            level.addFreshEntity(projectile);
        }

        player.getCooldowns().addCooldown(this, config.projectileCooldownTicks);

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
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
        tooltip.add(Component.literal("A refined stick with terribly improper knockback.")
                .withStyle(ChatFormatting.GRAY));

        tooltip.add(Component.literal("Right-click to release a gust of wind.")
                .withStyle(ChatFormatting.AQUA));
    }
}