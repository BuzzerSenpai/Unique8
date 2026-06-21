package com.buzzin.effect;

import com.buzzin.TheAxeOfCreation;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;

public class ModEffects {
    public static final MobEffect GENESIS_HINDRANCE = Registry.register(
            BuiltInRegistries.MOB_EFFECT,
            new ResourceLocation(TheAxeOfCreation.MOD_ID, "genesis_hindrance"),
            new GenesisHindranceEffect()
    );

    public static void registerModEffects() {
        TheAxeOfCreation.LOGGER.info("Registering Unique 8 effects");
    }
}