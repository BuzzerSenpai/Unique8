package com.buzzin.client;

import com.buzzin.entity.ModEntities;
import com.buzzin.item.ModItems;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;

public class Unique8Client implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(
                ModEntities.GENESIS_WATER_BOTTLE,
                ThrownItemRenderer::new
        );

        EntityRendererRegistry.register(
                ModEntities.GENTLEMANS_GUST_PROJECTILE,
                ThrownItemRenderer::new
        );

        EntityRendererRegistry.register(
                ModEntities.HADES_ARMAGEDDON_FIREBALL,
                context -> new ThrownItemRenderer<>(
                        context,
                        1.5F,
                        true
                )
        );

        EntityRendererRegistry.register(
                ModEntities.ZEUS_JUICES_SNOWBALL,
                ThrownItemRenderer::new
        );

        ColorProviderRegistry.ITEM.register(
                (stack, tintIndex) -> tintIndex == 0 ? 0x3F76E4 : 0xFFFFFF,
                ModItems.GENESIS_WATER
        );

    }
}