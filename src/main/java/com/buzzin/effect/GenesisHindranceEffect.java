package com.buzzin.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class GenesisHindranceEffect extends MobEffect {
    public GenesisHindranceEffect() {
        super(MobEffectCategory.HARMFUL, 0x39AFC9);

        /*
         * Slowness-like behavior.
         * -0.15 means roughly 15% slower at amplifier 0.
         * Higher amplifiers stack stronger.
         */
        this.addAttributeModifier(
                Attributes.MOVEMENT_SPEED,
                "5d8fbd8e-72c4-4de3-9c36-8a9e48dff301",
                -0.15D,
                AttributeModifier.Operation.MULTIPLY_TOTAL
        );
    }
}