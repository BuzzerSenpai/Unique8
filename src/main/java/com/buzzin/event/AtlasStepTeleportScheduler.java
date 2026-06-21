package com.buzzin.event;

import com.buzzin.config.Unique8Config;
import com.buzzin.item.AtlasStepItem;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Collections;

public class AtlasStepTeleportScheduler {
    private static final Map<UUID, PendingAtlasStepTeleport> PENDING_TELEPORTS = new HashMap<>();

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(AtlasStepTeleportScheduler::tick);
    }

    public static void start(ServerPlayer player, ItemStack atlasStepMap) {
        Unique8Config.AtlasStepConfig config = Unique8Config.get().atlasStep;

        if (config.teleportWarmupTicks <= 0) {
            teleportGroupOrSingle(player.server, player, atlasStepMap);
            return;
        }

        UUID playerId = player.getUUID();

        if (PENDING_TELEPORTS.containsKey(playerId)) {
            player.displayClientMessage(
                    Component.literal("Atlas Step is already activating.")
                            .withStyle(ChatFormatting.YELLOW),
                    true
            );
            return;
        }

        PENDING_TELEPORTS.put(
                playerId,
                new PendingAtlasStepTeleport(
                        playerId,
                        atlasStepMap.copy(),
                        config.teleportWarmupTicks
                )
        );

        player.displayClientMessage(
                Component.literal("Atlas Step begins to sing...")
                        .withStyle(ChatFormatting.AQUA),
                true
        );
    }

    private static void tick(MinecraftServer server) {
        Iterator<Map.Entry<UUID, PendingAtlasStepTeleport>> iterator =
                PENDING_TELEPORTS.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<UUID, PendingAtlasStepTeleport> entry = iterator.next();
            PendingAtlasStepTeleport pending = entry.getValue();

            ServerPlayer caster = server.getPlayerList().getPlayer(pending.playerId);

            if (caster == null) {
                iterator.remove();
                continue;
            }

            pending.ticksRemaining--;

            int elapsed = pending.totalTicks - pending.ticksRemaining;

            handleGlowAndParticles(server, caster, elapsed);
            handleTune(caster, pending, elapsed);

            if (pending.ticksRemaining <= 0) {
                teleportGroupOrSingle(server, caster, pending.atlasStepMapSnapshot);
                iterator.remove();
            }
        }
    }

    private static void handleGlowAndParticles(MinecraftServer server, ServerPlayer caster, int elapsed) {
        Unique8Config.AtlasStepConfig config = Unique8Config.get().atlasStep;

        if (config.makeTeleportingPlayersGlow) {
            List<ServerPlayer> nearbyPlayers = getNearbyPlayers(server, caster);

            for (ServerPlayer nearbyPlayer : nearbyPlayers) {
                nearbyPlayer.addEffect(
                        new MobEffectInstance(
                                MobEffects.GLOWING,
                                config.teleportGlowDurationTicks,
                                0,
                                false,
                                false,
                                false
                        )
                );
            }

            if (config.makeTeleportingMobsGlow && config.teleportNearbyMobs) {
                List<LivingEntity> nearbyMobs = getNearbyMobs(caster);

                for (LivingEntity nearbyMob : nearbyMobs) {
                    nearbyMob.addEffect(
                            new MobEffectInstance(
                                    MobEffects.GLOWING,
                                    config.teleportGlowDurationTicks,
                                    0,
                                    false,
                                    false,
                                    false
                            )
                    );
                }
            }
        }

        if (config.showTeleportRadiusParticles
                && config.teleportParticleCount > 0
                && elapsed % config.teleportParticleIntervalTicks == 0) {
            spawnTeleportRadiusParticles(caster);
        }
    }

    private static void handleTune(ServerPlayer caster, PendingAtlasStepTeleport pending, int elapsed) {
        Unique8Config.AtlasStepConfig config = Unique8Config.get().atlasStep;

        if (!config.playTeleportTune) {
            return;
        }

        List<Float> tunePitches = config.teleportTunePitches;

        if (tunePitches == null || tunePitches.isEmpty()) {
            return;
        }

        int noteCount = tunePitches.size();
        int noteInterval = Math.max(1, pending.totalTicks / noteCount);

        if (pending.ticksRemaining > 0 && elapsed % noteInterval == 0) {
            int noteIndex = Math.min(elapsed / noteInterval, noteCount - 1);
            playTuneNote(caster, noteIndex);
        }
    }

    private static void teleportGroupOrSingle(MinecraftServer server, ServerPlayer caster, ItemStack atlasStepMap) {
        Unique8Config.AtlasStepConfig config = Unique8Config.get().atlasStep;

        List<ServerPlayer> playersToTeleport;

        if (config.teleportNearbyPlayers) {
            playersToTeleport = getNearbyPlayers(server, caster);
        } else {
            playersToTeleport = Collections.singletonList(caster);
        }

        List<LivingEntity> mobsToTeleport = config.teleportNearbyMobs
                ? getNearbyMobs(caster)
                : Collections.emptyList();

        for (ServerPlayer playerToTeleport : playersToTeleport) {
            AtlasStepItem.teleportToBoundLocation(atlasStepMap, playerToTeleport);
        }

        for (LivingEntity mobToTeleport : mobsToTeleport) {
            AtlasStepItem.teleportEntityToBoundLocation(atlasStepMap, mobToTeleport);
        }
    }

    private static List<ServerPlayer> getNearbyPlayers(MinecraftServer server, ServerPlayer caster) {
        Unique8Config.AtlasStepConfig config = Unique8Config.get().atlasStep;

        List<ServerPlayer> nearbyPlayers = new ArrayList<>();

        double radius = config.teleportRadius;
        double radiusSquared = radius * radius;

        for (ServerPlayer otherPlayer : server.getPlayerList().getPlayers()) {
            if (!otherPlayer.serverLevel().dimension().equals(caster.serverLevel().dimension())) {
                continue;
            }

            double distanceSquared = otherPlayer.distanceToSqr(
                    caster.getX(),
                    caster.getY(),
                    caster.getZ()
            );

            if (distanceSquared <= radiusSquared) {
                nearbyPlayers.add(otherPlayer);
            }
        }

        return nearbyPlayers;
    }

    private static void spawnTeleportRadiusParticles(ServerPlayer caster) {
        Unique8Config.AtlasStepConfig config = Unique8Config.get().atlasStep;

        double radius = config.teleportRadius;
        int particleCount = config.teleportParticleCount;

        if (radius <= 0.0D || particleCount <= 0) {
            return;
        }

        double centerX = caster.getX();
        double centerY = caster.getY() + 0.1D;
        double centerZ = caster.getZ();

        for (int i = 0; i < particleCount; i++) {
            double angle = (Math.PI * 2.0D) * i / particleCount;

            double x = centerX + Math.cos(angle) * radius;
            double z = centerZ + Math.sin(angle) * radius;

            caster.serverLevel().sendParticles(
                    ParticleTypes.END_ROD,
                    x,
                    centerY,
                    z,
                    1,
                    0.0D,
                    0.08D,
                    0.0D,
                    0.01D
            );
        }

        // A few particles around the caster so the center is obvious.
        caster.serverLevel().sendParticles(
                ParticleTypes.END_ROD,
                caster.getX(),
                caster.getY() + 1.0D,
                caster.getZ(),
                8,
                0.4D,
                0.6D,
                0.4D,
                0.02D
        );
    }

    private static void playTuneNote(ServerPlayer player, int noteIndex) {
        Unique8Config.AtlasStepConfig config = Unique8Config.get().atlasStep;

        if (!config.playTeleportTune) {
            return;
        }

        List<Float> tunePitches = config.teleportTunePitches;

        if (tunePitches == null || tunePitches.isEmpty()) {
            return;
        }

        int clampedIndex = Math.max(0, Math.min(noteIndex, tunePitches.size() - 1));
        float pitch = tunePitches.get(clampedIndex);

        player.serverLevel().playSound(
                null,
                player.blockPosition(),
                SoundEvents.NOTE_BLOCK_BELL.value(),
                SoundSource.PLAYERS,
                config.teleportTuneVolume,
                pitch
        );
    }

    private static List<LivingEntity> getNearbyMobs(ServerPlayer caster) {
        Unique8Config.AtlasStepConfig config = Unique8Config.get().atlasStep;

        double radius = config.teleportRadius;

        if (radius <= 0.0D) {
            return Collections.emptyList();
        }

        return caster.serverLevel().getEntitiesOfClass(
                LivingEntity.class,
                caster.getBoundingBox().inflate(radius),
                entity -> entity.isAlive() && !(entity instanceof Player)
        );
    }

    private static class PendingAtlasStepTeleport {
        private final UUID playerId;
        private final ItemStack atlasStepMapSnapshot;
        private final int totalTicks;
        private int ticksRemaining;

        private PendingAtlasStepTeleport(UUID playerId, ItemStack atlasStepMapSnapshot, int totalTicks) {
            this.playerId = playerId;
            this.atlasStepMapSnapshot = atlasStepMapSnapshot;
            this.totalTicks = totalTicks;
            this.ticksRemaining = totalTicks;
        }
    }
}