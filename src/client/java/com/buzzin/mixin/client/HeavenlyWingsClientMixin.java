package com.buzzin.mixin.client;

import com.buzzin.item.ModItems;
import com.buzzin.wings.HeavenlyWingsManager;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class HeavenlyWingsClientMixin {

    @Inject(
            method = "startUseItem",
            at = @At("HEAD"),
            cancellable = true
    )
    private void buzzin$boostWithRightClick(CallbackInfo ci) {
        Minecraft minecraft = (Minecraft) (Object) this;
        LocalPlayer player = minecraft.player;

        if (player == null) {
            return;
        }

        if (!player.isFallFlying()) {
            return;
        }

        if (!player.getItemBySlot(EquipmentSlot.CHEST)
                .is(ModItems.HEAVENLY_WINGS)) {
            return;
        }

        if (!ClientPlayNetworking.canSend(
                HeavenlyWingsManager.BOOST_PACKET_ID
        )) {
            return;
        }

        ClientPlayNetworking.send(
                HeavenlyWingsManager.BOOST_PACKET_ID,
                PacketByteBufs.empty()
        );

        ci.cancel();
    }
}