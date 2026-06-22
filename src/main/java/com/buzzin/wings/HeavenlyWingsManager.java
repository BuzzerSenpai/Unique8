package com.buzzin.wings;

import com.buzzin.TheAxeOfCreation;
import com.buzzin.item.ModItems;
import com.buzzin.mirror.MirrorOfRuinManager;

import net.fabricmc.fabric.api.entity.event.v1.EntityElytraEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class HeavenlyWingsManager {

    public static final ResourceLocation BOOST_PACKET_ID =
            new ResourceLocation(
                    TheAxeOfCreation.MOD_ID,
                    "heavenly_wings_boost"
            );

    private static final int BOOST_COOLDOWN_TICKS = 20;

    private HeavenlyWingsManager() {
    }

    public static void initialize() {

        /*
         * Blocks beginning or continuing Elytra flight inside the Mirror field.
         */
        EntityElytraEvents.ALLOW.register(entity ->
                !MirrorOfRuinManager.isSuppressed(entity)
        );

        /*
         * Stops players who were already gliding when they enter the field.
         */
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (player.isFallFlying()
                        && MirrorOfRuinManager.isSuppressed(player)) {

                    player.stopFallFlying();
                }
            }
        });

        /*
         * Receives the right-click request sent by the client.
         *
         * Never trust the client blindly: tryBoost checks every condition
         * again before spawning a rocket.
         */
        ServerPlayNetworking.registerGlobalReceiver(
                BOOST_PACKET_ID,
                (server, player, handler, buffer, responseSender) ->
                        server.execute(() -> tryBoost(player))
        );
    }

    public static boolean tryBoost(ServerPlayer player) {
        if (!player.isFallFlying()) {
            return false;
        }

        if (!isWearingHeavenlyWings(player)) {
            return false;
        }

        if (MirrorOfRuinManager.isSuppressed(player)) {
            return false;
        }

        if (player.getCooldowns().isOnCooldown(ModItems.HEAVENLY_WINGS)) {
            return false;
        }

        boostPlayer(player);
        return true;
    }

    private static boolean isWearingHeavenlyWings(LivingEntity entity) {
        return entity.getItemBySlot(EquipmentSlot.CHEST)
                .is(ModItems.HEAVENLY_WINGS);
    }

    private static void boostPlayer(ServerPlayer player) {
        ItemStack rocketStack = new ItemStack(Items.FIREWORK_ROCKET);

        CompoundTag fireworksTag =
                rocketStack.getOrCreateTagElement("Fireworks");

        fireworksTag.putByte("Flight", (byte) 1);

        FireworkRocketEntity rocket = new FireworkRocketEntity(
                player.level(),
                rocketStack,
                player
        );

        player.level().addFreshEntity(rocket);

        player.getCooldowns().addCooldown(
                ModItems.HEAVENLY_WINGS,
                BOOST_COOLDOWN_TICKS
        );
    }
}