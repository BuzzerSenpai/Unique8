package com.buzzin.protection;

import com.buzzin.config.Unique8Config;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public final class AdminProtection {

    private AdminProtection() {
    }

    /*
     * Safe to call with any entity: players, mobs, projectiles, etc.
     */
    public static boolean isProtected(Entity entity) {
        if (!(entity instanceof ServerPlayer player)) {
            return false;
        }

        return isProtected(player);
    }

    /*
     * Only server players can have meaningful OP permission levels.
     */
    public static boolean isProtected(ServerPlayer player) {
        Unique8Config.AdminProtectionConfig config =
                Unique8Config.get().adminProtection;

        return config.enabled
                && player.hasPermissions(config.minimumPermissionLevel);
    }
}