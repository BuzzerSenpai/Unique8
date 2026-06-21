package com.buzzin.mirror;

import com.buzzin.item.ModItems;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class MirrorOfRuinManager {

    // The field reaches 36 blocks in every direction.
    public static final int FIELD_RADIUS = 36;
    private static final double FIELD_RADIUS_SQUARED = FIELD_RADIUS * FIELD_RADIUS;

    // One fixed ID lets us remove only the Mirror's health penalty later.
    private static final UUID MIRROR_HEALTH_DRAIN_ID =
            UUID.fromString("2ba23de2-9454-4b6e-9f1c-f9523a7f8d81");

    // Counts game ticks for each active holder.
    private static final Map<UUID, Integer> ACTIVE_TICKS = new HashMap<>();

    // Counts how many full hearts the Mirror has consumed after XP reaches zero.
    private static final Map<UUID, Integer> HEARTS_TAKEN = new HashMap<>();

    private MirrorOfRuinManager() {
    }

    /*
     * Call this once from your main mod initializer.
     *
     * Minecraft runs 20 server ticks per second. We use this to make
     * the Mirror remove one XP level every second.
     */
    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(MirrorOfRuinManager::onServerTick);
    }

    /*
     * True only when the exact Mirror item is in the player's offhand.
     */
    public static boolean isActive(Player player) {
        return player.getOffhandItem().is(ModItems.MIRROR_OF_RUIN);
    }

    /*
     * The central check used by every other Unique 8 item.
     *
     * The Mirror holder is also considered suppressed. That is intentional:
     * holding the Mirror prevents the user from using their other artifacts.
     */
    public static boolean isSuppressed(LivingEntity target) {
        for (Player possibleHolder : target.level().players()) {
            if (!possibleHolder.isAlive()) {
                continue;
            }

            if (!isActive(possibleHolder)) {
                continue;
            }

            if (possibleHolder.distanceToSqr(target) <= FIELD_RADIUS_SQUARED) {
                return true;
            }
        }

        return false;
    }

    private static void onServerTick(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {

            // Mirror removed, player died, or player no longer has it equipped.
            if (!player.isAlive() || !isActive(player)) {
                deactivate(player);
                continue;
            }

            removePotionEffectsInField(player);
            tickCost(player);
        }
    }

    /*
     * Removes all potion effects from every living entity inside the sphere.
     *
     * The AABB is only a fast first search area.
     * distanceToSqr gives the true circular/spherical 36-block range.
     */
    private static void removePotionEffectsInField(ServerPlayer holder) {
        AABB searchBox = holder.getBoundingBox().inflate(FIELD_RADIUS);

        List<LivingEntity> nearbyEntities = holder.level().getEntitiesOfClass(
                LivingEntity.class,
                searchBox,
                entity -> holder.distanceToSqr(entity) <= FIELD_RADIUS_SQUARED
        );

        for (LivingEntity entity : nearbyEntities) {
            entity.removeAllEffects();
        }
    }

    private static void tickCost(ServerPlayer player) {
        UUID playerId = player.getUUID();

        int ticks = ACTIVE_TICKS.getOrDefault(playerId, 0) + 1;

        if (ticks < 20) {
            ACTIVE_TICKS.put(playerId, ticks);
            return;
        }

        // One second has passed.
        ACTIVE_TICKS.put(playerId, 0);

        if (player.experienceLevel > 0) {
            player.giveExperienceLevels(-1);
            return;
        }

        drainOneMaxHeart(player);
    }

    /*
     * Removes one permanent-for-the-current-activation max heart per second.
     *
     * 20 max health -> 18 -> 16 -> 14 ... -> 2 -> death
     *
     * Removing the Mirror restores the max-health modifier.
     * It does not restore current health.
     */
    private static void drainOneMaxHeart(ServerPlayer player) {
        UUID playerId = player.getUUID();

        int heartsTaken = HEARTS_TAKEN.getOrDefault(playerId, 0) + 1;
        HEARTS_TAKEN.put(playerId, heartsTaken);

        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);

        if (maxHealth == null) {
            return;
        }

        /*
         * Remove the prior penalty first. This reveals the player's normal
         * max health, including legitimate equipment or modded health bonuses.
         */
        maxHealth.removeModifier(MIRROR_HEALTH_DRAIN_ID);

        double normalMaxHealth = maxHealth.getValue();
        double remainingMaxHealth = normalMaxHealth - (heartsTaken * 2.0D);

        // The tenth heart drain from a normal 20-health player kills them.
        if (remainingMaxHealth <= 0.0D) {
            player.kill();
            return;
        }

        AttributeModifier modifier = new AttributeModifier(
                MIRROR_HEALTH_DRAIN_ID,
                "Mirror of Ruin health drain",
                -(heartsTaken * 2.0D),
                AttributeModifier.Operation.ADDITION
        );

        maxHealth.addTransientModifier(modifier);

        // Clamp current health down if it is now above the new maximum.
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    /*
     * Called as soon as the Mirror leaves offhand or the player dies.
     */
    private static void deactivate(ServerPlayer player) {
        UUID playerId = player.getUUID();

        ACTIVE_TICKS.remove(playerId);
        HEARTS_TAKEN.remove(playerId);

        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);

        if (maxHealth != null) {
            maxHealth.removeModifier(MIRROR_HEALTH_DRAIN_ID);
        }
    }
}