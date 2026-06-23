package com.buzzin.config;

import com.buzzin.TheAxeOfCreation;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

import java.util.ArrayList;
import java.util.List;

public class Unique8Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("unique8.json");

    private static Unique8Config INSTANCE = new Unique8Config();

    public AxeOfCreationConfig axeOfCreation = new AxeOfCreationConfig();
    public AtlasStepConfig atlasStep = new AtlasStepConfig();
    public GenesisWaterConfig genesisWater = new GenesisWaterConfig();
    public GentlemansGustConfig gentlemansGust = new GentlemansGustConfig();
    public MirrorOfRuinConfig mirrorOfRuin = new MirrorOfRuinConfig();
    public HadesArmageddonConfig hadesArmageddon = new HadesArmageddonConfig();
    public ZeusJuicesConfig zeusJuices = new ZeusJuicesConfig();
    public AdminProtectionConfig adminProtection = new AdminProtectionConfig();

    public static class AxeOfCreationConfig {
        public int defaultDiameter = 5;
        public int minDiameter = 3;
        public int maxDiameter = 31;
        public int diameterStep = 2;

        public int levelsPerDiameter = 1;
        public int durabilityDamagePerUse = 1;

        public double blockReachMultiplier = 3.0D;
        public double maxBlockReach = 128.0D;
        public boolean createSphereInAirWhenNoBlockInRange = true;

        public boolean placeSphereBlocksWithoutPhysics = true;
        public boolean notifyClientsAfterPhysicslessPlacement = true;

        public boolean playSphereSpawnSound = true;
        public float sphereSpawnSoundVolume = 1.0F;
        public float sphereSpawnSoundPitch = 1.0F;

        public boolean onlyReplaceAirOrReplaceable = true;
        public boolean centerSphereOutsideClickedFace = true;

        public boolean creativePlayersBypassXpCost = true;
        public boolean teleportAboveSphereIfTrapped = true;

        public boolean banBlockEntities = true;
        public List<String> blacklistedBlocks = new ArrayList<>(List.of(
                "#minecraft:doors",
                "#minecraft:trapdoors",
                "#minecraft:buttons",
                "#minecraft:beds",

                "minecraft:lever",
                "minecraft:crafting_table",
                "minecraft:cartography_table",
                "minecraft:fletching_table",
                "minecraft:smithing_table",
                "minecraft:grindstone",
                "minecraft:stonecutter",
                "minecraft:loom",
                "minecraft:bell",
                "minecraft:note_block",
                "minecraft:jukebox",
                "minecraft:enchanting_table",
                "minecraft:anvil",
                "minecraft:chipped_anvil",
                "minecraft:damaged_anvil",
                "minecraft:respawn_anchor",
                "minecraft:composter",
                "minecraft:cauldron",
                "minecraft:water_cauldron",
                "minecraft:lava_cauldron",
                "minecraft:powder_snow_cauldron",
                "minecraft:cake"
        ));
    }

    public static class AtlasStepConfig {
        public boolean allowCrossDimensionTeleport = true;
        public boolean resetFallDistanceAfterTeleport = true;

        public int teleportWarmupTicks = 40;
        public boolean playTeleportTune = true;
        public float teleportTuneVolume = 1.0F;

        public List<Float> teleportTunePitches = new ArrayList<>(List.of(
                0.707F,
                0.840F,
                1.000F,
                1.189F,
                1.414F
        ));

        public boolean teleportNearbyPlayers = true;
        public double teleportRadius = 10.0D;

        public boolean makeTeleportingPlayersGlow = true;
        public int teleportGlowDurationTicks = 12;

        public boolean showTeleportRadiusParticles = true;
        public int teleportParticleIntervalTicks = 5;
        public int teleportParticleCount = 48;

        public boolean teleportNearbyMobs = true;
        public boolean teleportMobsAcrossDimensions = true;
        public boolean makeTeleportingMobsGlow = true;
    }

    public static class GenesisWaterConfig {
        public int uses = 4;

        public int waterSphereRadius = 16;
        public int maxFlightTicks = 120;

        public int effectRadius = 16;
        public int effectDurationTicks = 3;
        public int effectAmplifier = 0;

        public boolean waterlogBlocks = true;
        public boolean onlyPlaceInAir = true;

        public boolean removeGenesisEffectsImmediatelyOnExit = true;
        public boolean markExistingWaterInSphere = true;
    }

    public static class GentlemansGustConfig {
        public double meleeKnockbackStrength = 20.0D;
        public double meleeUpwardStrength = 0.6D;

        public float projectileSpeed = 1.8F;
        public float projectileDivergence = 0.4F;
        public int projectileCooldownTicks = 10;

        public double projectileBurstRadius = 4.0D;
        public double projectileKnockbackStrength = 3.0D;
        public double projectileUpwardStrength = 0.7D;
        public int projectileMaxLifeTicks = 80;

        public boolean projectileAffectsOwner = true;
    }

    public static class MirrorOfRuinConfig {
        public boolean enabled = true;

        public double radius = 36.0D;

        /*
         * 20 ticks = one second.
         */
        public int drainIntervalTicks = 20;

        public int levelsPerDrain = 1;

        /*
         * Health points, not hearts.
         * 2.0 means one heart.
         */
        public double maxHealthPenaltyPerDrain = 2.0D;

        public boolean creativePlayersBypassDrain = true;
    }

    public static class HadesArmageddonConfig {
        public double spawnDistance = 3.0D;
        public double projectileSpeed = 0.75D;
        public boolean createsFire = true;

        public HadesTierConfig tier1 = new HadesTierConfig(2, 6);
        public HadesTierConfig tier2 = new HadesTierConfig(4, 18);
        public HadesTierConfig tier3 = new HadesTierConfig(6, 36);

        public HadesTierConfig getTier(int tierIndex) {
            return switch (tierIndex) {
                case 1 -> tier2;
                case 2 -> tier3;
                default -> tier1;
            };
        }

        public int getTierCount() {
            return 3;
        }
    }

    public static class HadesTierConfig {
        public int explosionPower;
        public int levelCost;

        public HadesTierConfig() {
        }

        public HadesTierConfig(int explosionPower, int levelCost) {
            this.explosionPower = explosionPower;
            this.levelCost = levelCost;
        }
    }

    public static class ZeusJuicesConfig {
        public int levelCost = 1;

        /*
         * Vanilla snowballs use about 1.5F.
         */
        public float throwSpeed = 1.7F;
        public float throwDivergence = 1.0F;

        /*
         * One means lightning every game tick.
         */
        public int lightningIntervalTicks = 1;

        /*
         * Radius around each lightning strike that affects other players.
         */
        public double lightningEffectRadius = 2.5D;

        /*
         * Seven seconds = 140 ticks.
         */
        public int effectDurationTicks = 140;
        public int slownessAmplifier = 1;
        public int nauseaAmplifier = 0;

        public boolean creativePlayersBypassXpCost = true;
        public boolean holderImmuneToAllLightning = true;
    }

    public static class AdminProtectionConfig {

        /*
         * When true, protected admins ignore Unique 8 hostile effects.
         */
        public boolean enabled = true;

        /*
         * Vanilla permission level:
         * 0 = normal player
         * 2 = typical operator/admin
         * 4 = highest level
         */
        public int minimumPermissionLevel = 2;
    }

    public static Unique8Config get() {
        return INSTANCE;
    }

    public static void load() {
        try {
            if (!Files.exists(CONFIG_PATH)) {
                INSTANCE = new Unique8Config();
                save();
                TheAxeOfCreation.LOGGER.info("Created default Unique 8 config at {}", CONFIG_PATH);
                return;
            }

            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                Unique8Config loadedConfig = GSON.fromJson(reader, Unique8Config.class);

                if (loadedConfig == null) {
                    TheAxeOfCreation.LOGGER.warn("Unique 8 config was empty. Using defaults.");
                    INSTANCE = new Unique8Config();
                } else {
                    INSTANCE = loadedConfig;
                    INSTANCE.sanitize();
                }
            }

            save();
            TheAxeOfCreation.LOGGER.info("Loaded Unique 8 config from {}", CONFIG_PATH);
        } catch (Exception exception) {
            TheAxeOfCreation.LOGGER.error("Failed to load Unique 8 config. Using defaults.", exception);
            INSTANCE = new Unique8Config();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());

            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(INSTANCE, writer);
            }
        } catch (IOException exception) {
            TheAxeOfCreation.LOGGER.error("Failed to save Unique 8 config.", exception);
        }
    }

    private void sanitize() {
        if (axeOfCreation == null) {
            axeOfCreation = new AxeOfCreationConfig();
        }

        if (axeOfCreation.minDiameter < 1) {
            axeOfCreation.minDiameter = 1;
        }

        if (axeOfCreation.maxDiameter < axeOfCreation.minDiameter) {
            axeOfCreation.maxDiameter = axeOfCreation.minDiameter;
        }

        if (axeOfCreation.defaultDiameter < axeOfCreation.minDiameter) {
            axeOfCreation.defaultDiameter = axeOfCreation.minDiameter;
        }

        if (axeOfCreation.defaultDiameter > axeOfCreation.maxDiameter) {
            axeOfCreation.defaultDiameter = axeOfCreation.maxDiameter;
        }

        if (axeOfCreation.diameterStep < 1) {
            axeOfCreation.diameterStep = 1;
        }

        if (axeOfCreation.levelsPerDiameter < 0) {
            axeOfCreation.levelsPerDiameter = 0;
        }

        if (axeOfCreation.durabilityDamagePerUse < 0) {
            axeOfCreation.durabilityDamagePerUse = 0;
        }

        axeOfCreation.minDiameter = forceOdd(axeOfCreation.minDiameter);
        axeOfCreation.maxDiameter = forceOdd(axeOfCreation.maxDiameter);
        axeOfCreation.defaultDiameter = forceOdd(axeOfCreation.defaultDiameter);
        axeOfCreation.diameterStep = forceOddStep(axeOfCreation.diameterStep);

        if (axeOfCreation.blacklistedBlocks == null) {
            axeOfCreation.blacklistedBlocks = new ArrayList<>();
        }

        if (axeOfCreation.blockReachMultiplier < 0.0D) {
            axeOfCreation.blockReachMultiplier = 0.0D;
        }

        if (axeOfCreation.maxBlockReach < 1.0D) {
            axeOfCreation.maxBlockReach = 1.0D;
        }

        if (axeOfCreation.sphereSpawnSoundVolume < 0.0F) {
            axeOfCreation.sphereSpawnSoundVolume = 0.0F;
        }

        if (axeOfCreation.sphereSpawnSoundPitch < 0.1F) {
            axeOfCreation.sphereSpawnSoundPitch = 0.1F;
        }

        if (atlasStep == null) {
            atlasStep = new AtlasStepConfig();
        }

        if (atlasStep.teleportTunePitches == null || atlasStep.teleportTunePitches.isEmpty()) {
            atlasStep.teleportTunePitches = new ArrayList<>(List.of(
                    0.707F,
                    0.840F,
                    1.000F,
                    1.189F,
                    1.414F
            ));
        }

        if (atlasStep.teleportWarmupTicks < 0) {
            atlasStep.teleportWarmupTicks = 0;
        }

        if (atlasStep.teleportTuneVolume < 0.0F) {
            atlasStep.teleportTuneVolume = 0.0F;
        }

        if (atlasStep.teleportRadius < 0.0D) {
            atlasStep.teleportRadius = 0.0D;
        }

        if (atlasStep.teleportGlowDurationTicks < 1) {
            atlasStep.teleportGlowDurationTicks = 1;
        }

        if (atlasStep.teleportParticleIntervalTicks < 1) {
            atlasStep.teleportParticleIntervalTicks = 1;
        }

        if (atlasStep.teleportParticleCount < 0) {
            atlasStep.teleportParticleCount = 0;
        }

        if (genesisWater == null) {
            genesisWater = new GenesisWaterConfig();
        }

        if (genesisWater.uses < 1) {
            genesisWater.uses = 1;
        }

        if (genesisWater.waterSphereRadius < 1) {
            genesisWater.waterSphereRadius = 1;
        }

        if (genesisWater.maxFlightTicks < 1) {
            genesisWater.maxFlightTicks = 1;
        }

        if (genesisWater.effectRadius < 1) {
            genesisWater.effectRadius = 1;
        }

        if (genesisWater.effectDurationTicks < 1) {
            genesisWater.effectDurationTicks = 1;
        }

        if (genesisWater.effectAmplifier < 0) {
            genesisWater.effectAmplifier = 0;
        }

        if (gentlemansGust == null) {
            gentlemansGust = new GentlemansGustConfig();
        }

        if (gentlemansGust.meleeKnockbackStrength < 0.0D) {
            gentlemansGust.meleeKnockbackStrength = 0.0D;
        }

        if (gentlemansGust.meleeUpwardStrength < 0.0D) {
            gentlemansGust.meleeUpwardStrength = 0.0D;
        }

        if (gentlemansGust.projectileSpeed < 0.1F) {
            gentlemansGust.projectileSpeed = 0.1F;
        }

        if (gentlemansGust.projectileDivergence < 0.0F) {
            gentlemansGust.projectileDivergence = 0.0F;
        }

        if (gentlemansGust.projectileCooldownTicks < 0) {
            gentlemansGust.projectileCooldownTicks = 0;
        }

        if (gentlemansGust.projectileBurstRadius < 0.1D) {
            gentlemansGust.projectileBurstRadius = 0.1D;
        }

        if (gentlemansGust.projectileKnockbackStrength < 0.0D) {
            gentlemansGust.projectileKnockbackStrength = 0.0D;
        }

        if (gentlemansGust.projectileUpwardStrength < 0.0D) {
            gentlemansGust.projectileUpwardStrength = 0.0D;
        }

        if (gentlemansGust.projectileMaxLifeTicks < 1) {
            gentlemansGust.projectileMaxLifeTicks = 1;
        }

        if (mirrorOfRuin == null) {
            mirrorOfRuin = new MirrorOfRuinConfig();
        }

        mirrorOfRuin.radius = Math.max(0.0D, Math.min(mirrorOfRuin.radius, 128.0D));
        mirrorOfRuin.drainIntervalTicks = Math.max(1, mirrorOfRuin.drainIntervalTicks);
        mirrorOfRuin.levelsPerDrain = Math.max(0, mirrorOfRuin.levelsPerDrain);

        mirrorOfRuin.maxHealthPenaltyPerDrain = Math.max(
                0.0D,
                Math.min(mirrorOfRuin.maxHealthPenaltyPerDrain, 20.0D)
        );

        if (hadesArmageddon == null) {
            hadesArmageddon = new HadesArmageddonConfig();
        }

        if (hadesArmageddon.tier1 == null) {
            hadesArmageddon.tier1 = new HadesTierConfig(2, 6);
        }

        if (hadesArmageddon.tier2 == null) {
            hadesArmageddon.tier2 = new HadesTierConfig(4, 18);
        }

        if (hadesArmageddon.tier3 == null) {
            hadesArmageddon.tier3 = new HadesTierConfig(6, 36);
        }

        hadesArmageddon.spawnDistance = Math.max(
                0.5D,
                Math.min(hadesArmageddon.spawnDistance, 16.0D)
        );

        hadesArmageddon.projectileSpeed = Math.max(
                0.05D,
                Math.min(hadesArmageddon.projectileSpeed, 5.0D)
        );

        sanitizeHadesTier(hadesArmageddon.tier1);
        sanitizeHadesTier(hadesArmageddon.tier2);
        sanitizeHadesTier(hadesArmageddon.tier3);

        if (zeusJuices == null) {
            zeusJuices = new ZeusJuicesConfig();
        }

        zeusJuices.levelCost = Math.max(0, zeusJuices.levelCost);

        zeusJuices.throwSpeed = Math.max(
                0.1F,
                Math.min(zeusJuices.throwSpeed, 3.0F)
        );

        zeusJuices.throwDivergence = Math.max(
                0.0F,
                Math.min(zeusJuices.throwDivergence, 10.0F)
        );

        zeusJuices.lightningIntervalTicks = Math.max(
                1,
                zeusJuices.lightningIntervalTicks
        );

        zeusJuices.lightningEffectRadius = Math.max(
                0.5D,
                Math.min(zeusJuices.lightningEffectRadius, 8.0D)
        );

        zeusJuices.effectDurationTicks = Math.max(
                1,
                zeusJuices.effectDurationTicks
        );

        zeusJuices.slownessAmplifier = Math.max(
                0,
                Math.min(zeusJuices.slownessAmplifier, 4)
        );

        zeusJuices.nauseaAmplifier = Math.max(
                0,
                Math.min(zeusJuices.nauseaAmplifier, 4)
        );

        if (adminProtection == null) {
            adminProtection = new AdminProtectionConfig();
        }

        adminProtection.minimumPermissionLevel = Math.max(
                0,
                Math.min(adminProtection.minimumPermissionLevel, 4)
        );
    }

    private static void sanitizeHadesTier(HadesTierConfig tier) {
        tier.explosionPower = Math.max(0, Math.min(tier.explosionPower, 32));
        tier.levelCost = Math.max(0, tier.levelCost);
    }

    private static int forceOdd(int value) {
        if (value % 2 == 0) {
            return value + 1;
        }

        return value;
    }

    private static int forceOddStep(int value) {
        return value;
    }
}