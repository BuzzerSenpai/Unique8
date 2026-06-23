package com.buzzin.entity;

import com.buzzin.TheAxeOfCreation;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class ModEntities {
    public static final EntityType<GenesisWaterBottleEntity> GENESIS_WATER_BOTTLE =
            Registry.register(
                    BuiltInRegistries.ENTITY_TYPE,
                    new ResourceLocation(TheAxeOfCreation.MOD_ID, "genesis_water_bottle"),
                    FabricEntityTypeBuilder.<GenesisWaterBottleEntity>create(
                                    MobCategory.MISC,
                                    GenesisWaterBottleEntity::new
                            )
                            .dimensions(EntityDimensions.fixed(0.25F, 0.25F))
                            .trackRangeBlocks(4)
                            .trackedUpdateRate(10)
                            .build()
            );

    public static final EntityType<GentlemansGustProjectileEntity> GENTLEMANS_GUST_PROJECTILE =
            Registry.register(
                    BuiltInRegistries.ENTITY_TYPE,
                    new ResourceLocation(TheAxeOfCreation.MOD_ID, "gentlemans_gust_projectile"),
                    FabricEntityTypeBuilder.<GentlemansGustProjectileEntity>create(
                                    MobCategory.MISC,
                                    GentlemansGustProjectileEntity::new
                            )
                            .dimensions(EntityDimensions.fixed(0.35F, 0.35F))
                            .trackRangeBlocks(64)
                            .trackedUpdateRate(10)
                            .build()
            );

    public static final EntityType<HadesArmageddonFireballEntity> HADES_ARMAGEDDON_FIREBALL =
            Registry.register(
                    BuiltInRegistries.ENTITY_TYPE,
                    new ResourceLocation(
                            TheAxeOfCreation.MOD_ID,
                            "hades_armageddon_fireball"
                    ),
                    FabricEntityTypeBuilder.<HadesArmageddonFireballEntity>create(
                                    MobCategory.MISC,
                                    HadesArmageddonFireballEntity::new
                            )
                            .dimensions(EntityDimensions.fixed(1.0F, 1.0F))
                            .trackRangeBlocks(96)
                            .trackedUpdateRate(1)
                            .forceTrackedVelocityUpdates(true)
                            .build()
            );

    public static final EntityType<ZeusJuicesSnowballEntity> ZEUS_JUICES_SNOWBALL =
            Registry.register(
                    BuiltInRegistries.ENTITY_TYPE,
                    new ResourceLocation(
                            TheAxeOfCreation.MOD_ID,
                            "zeus_juices_snowball"
                    ),
                    FabricEntityTypeBuilder.<ZeusJuicesSnowballEntity>create(
                                    MobCategory.MISC,
                                    ZeusJuicesSnowballEntity::new
                            )
                            .dimensions(EntityDimensions.fixed(0.25F, 0.25F))
                            .trackRangeBlocks(64)
                            .trackedUpdateRate(10)
                            .forceTrackedVelocityUpdates(true)
                            .build()
            );

    public static void registerModEntities() {
        TheAxeOfCreation.LOGGER.info("Registering Unique 8 entities");
    }
}