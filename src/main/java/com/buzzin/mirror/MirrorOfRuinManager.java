package com.buzzin.mirror;

import com.buzzin.config.Unique8Config;
import com.buzzin.item.ModItems;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class MirrorOfRuinManager {

    /*
     * One fixed ID lets us remove only the Mirror's health penalty later.
     * Do not change this UUID after releasing the mod.
     */
    private static final UUID MIRROR_HEALTH_DRAIN_ID =
            UUID.fromString("2ba23de2-9454-4b6e-9f1c-f9523a7f8d81");

    /*
     * Counts active ticks for each holder.
     */
    private static final Map<UUID, Integer> ACTIVE_TICKS = new HashMap<>();

    /*
     * Stores the total max-health penalty accumulated during this activation.
     * This is in health points, not hearts.
     */
    private static final Map<UUID, Double> HEALTH_PENALTY_TAKEN = new HashMap<>();

    private MirrorOfRuinManager() {
    }

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(
                MirrorOfRuinManager::onServerTick
        );
    }

    /*
     * True only when the config enables the Mirror and the exact item is
     * in the player's offhand.
     */
    public static boolean isActive(Player player) {
        return config().enabled
                && player.isAlive()
                && player.getOffhandItem().is(ModItems.MIRROR_OF_RUIN);
    }

    /*
     * Works for players, mobs, arrows, fireballs, and future projectiles.
     */
    public static boolean isSuppressed(Entity target) {
        return isSuppressedAt(target.level(), target.position());
    }

    public static boolean isSuppressedAt(Level level, Vec3 position) {
        if (!config().enabled) {
            return false;
        }

        double radiusSquared = getRadiusSquared();

        for (Player possibleHolder : level.players()) {
            if (!isActive(possibleHolder)) {
                continue;
            }

            if (possibleHolder.position().distanceToSqr(position)
                    <= radiusSquared) {
                return true;
            }
        }

        return false;
    }

    private static void onServerTick(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {

            /*
             * Mirror removed, player died, or config disabled.
             */
            if (!isActive(player)) {
                deactivate(player);
                continue;
            }

            removePotionEffectsInField(player);

            /*
             * Creative users can operate the field without upkeep.
             */
            if (player.getAbilities().instabuild
                    && config().creativePlayersBypassDrain) {
                continue;
            }

            tickCost(player);
        }
    }

    /*
     * Removes potion effects from every living entity in the true sphere.
     * The AABB is only used as a fast first search area.
     */
    private static void removePotionEffectsInField(ServerPlayer holder) {
        double radius = getRadius();
        double radiusSquared = radius * radius;

        AABB searchBox = holder.getBoundingBox().inflate(radius);

        List<LivingEntity> nearbyEntities = holder.level().getEntitiesOfClass(
                LivingEntity.class,
                searchBox,
                entity -> holder.position().distanceToSqr(entity.position())
                        <= radiusSquared
        );

        for (LivingEntity entity : nearbyEntities) {
            entity.removeAllEffects();
        }
    }

    private static void tickCost(ServerPlayer player) {
        int drainInterval = getDrainIntervalTicks();

        UUID playerId = player.getUUID();
        int ticks = ACTIVE_TICKS.getOrDefault(playerId, 0) + 1;

        if (ticks < drainInterval) {
            ACTIVE_TICKS.put(playerId, ticks);
            return;
        }

        ACTIVE_TICKS.put(playerId, 0);

        int levelsPerDrain = getLevelsPerDrain();

        /*
         * Zero means the Mirror has no upkeep cost.
         */
        if (levelsPerDrain <= 0) {
            return;
        }

        /*
         * Drain whatever levels remain first.
         * Health drain begins on a later interval once the player reaches zero.
         */
        if (player.experienceLevel > 0) {
            int levelsToRemove = Math.min(
                    player.experienceLevel,
                    levelsPerDrain
            );

            player.giveExperienceLevels(-levelsToRemove);
            return;
        }

        drainMaxHealth(player);
    }

    private static void drainMaxHealth(ServerPlayer player) {
        double penaltyPerDrain = getMaxHealthPenaltyPerDrain();

        /*
         * A configured value of zero disables health drain after XP runs out.
         */
        if (penaltyPerDrain <= 0.0D) {
            return;
        }

        UUID playerId = player.getUUID();

        double totalPenalty = HEALTH_PENALTY_TAKEN.getOrDefault(
                playerId,
                0.0D
        ) + penaltyPerDrain;

        AttributeInstance maxHealth =
                player.getAttribute(Attributes.MAX_HEALTH);

        if (maxHealth == null) {
            return;
        }

        /*
         * Remove the old Mirror modifier first, so this reads the player's
         * normal max health including any legitimate mod/equipment bonuses.
         */
        maxHealth.removeModifier(MIRROR_HEALTH_DRAIN_ID);

        double normalMaxHealth = maxHealth.getValue();
        double remainingMaxHealth = normalMaxHealth - totalPenalty;

        /*
         * Avoid creating a zero or negative max-health value.
         */
        if (remainingMaxHealth <= 0.0D) {
            HEALTH_PENALTY_TAKEN.remove(playerId);
            player.kill();
            return;
        }

        HEALTH_PENALTY_TAKEN.put(playerId, totalPenalty);

        AttributeModifier modifier = new AttributeModifier(
                MIRROR_HEALTH_DRAIN_ID,
                "Mirror of Ruin health drain",
                -totalPenalty,
                AttributeModifier.Operation.ADDITION
        );

        maxHealth.addTransientModifier(modifier);

        /*
         * Clamp current health down to the new maximum.
         */
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    /*
     * Called as soon as the Mirror leaves offhand, the holder dies,
     * or the config disables the Mirror.
     */
    private static void deactivate(ServerPlayer player) {
        UUID playerId = player.getUUID();

        ACTIVE_TICKS.remove(playerId);
        HEALTH_PENALTY_TAKEN.remove(playerId);

        AttributeInstance maxHealth =
                player.getAttribute(Attributes.MAX_HEALTH);

        if (maxHealth != null) {
            maxHealth.removeModifier(MIRROR_HEALTH_DRAIN_ID);
        }
    }

    private static Unique8Config.MirrorOfRuinConfig config() {
        return Unique8Config.get().mirrorOfRuin;
    }

    private static double getRadius() {
        return Math.max(
                0.0D,
                Math.min(config().radius, 128.0D)
        );
    }

    private static double getRadiusSquared() {
        double radius = getRadius();
        return radius * radius;
    }

    private static int getDrainIntervalTicks() {
        return Math.max(1, config().drainIntervalTicks);
    }

    private static int getLevelsPerDrain() {
        return Math.max(0, config().levelsPerDrain);
    }

    private static double getMaxHealthPenaltyPerDrain() {
        return Math.max(
                0.0D,
                Math.min(config().maxHealthPenaltyPerDrain, 20.0D)
        );
    }
}