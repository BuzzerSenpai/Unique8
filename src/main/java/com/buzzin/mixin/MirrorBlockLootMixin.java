package com.buzzin.mixin;

import com.buzzin.mirror.MirrorOfRuinManager;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(Block.class)
public abstract class MirrorBlockLootMixin {

    /*
     * This is the vanilla Block.getDrops overload that receives:
     *
     * block state
     * server level
     * block position
     * block entity
     * breaking entity
     * tool
     *
     * We only replace its result when the breaking player is suppressed.
     */
    @Inject(
            method = "getDrops(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)Ljava/util/List;",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void buzzin$removeFortuneAndSilkTouchFromLootTool(
            BlockState state,
            ServerLevel level,
            BlockPos pos,
            BlockEntity blockEntity,
            Entity entity,
            ItemStack realTool,
            CallbackInfoReturnable<List<ItemStack>> cir
    ) {
        if (!(entity instanceof Player player)) {
            return;
        }

        if (!MirrorOfRuinManager.isSuppressed(player)) {
            return;
        }

        /*
         * This is a copy.
         *
         * The actual tool in the player's inventory is never edited.
         */
        ItemStack temporaryLootTool =
                createToolWithoutFortuneAndSilkTouch(realTool);

        /*
         * Re-create the normal vanilla loot context, but substitute our
         * temporary tool only for this drop calculation.
         */
        LootParams.Builder lootBuilder = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.TOOL, temporaryLootTool)
                .withOptionalParameter(LootContextParams.BLOCK_ENTITY, blockEntity)
                .withOptionalParameter(LootContextParams.THIS_ENTITY, entity);

        cir.setReturnValue(state.getDrops(lootBuilder));
    }

    /*
     * Copies the tool and removes only Fortune and Silk Touch from its
     * temporary Enchantments NBT list.
     *
     * Other enchantments remain present on the copy.
     */
    private static ItemStack createToolWithoutFortuneAndSilkTouch(ItemStack realTool) {
        ItemStack temporaryTool = realTool.copy();

        CompoundTag itemTag = temporaryTool.getTag();

        if (itemTag == null || !itemTag.contains("Enchantments", Tag.TAG_LIST)) {
            return temporaryTool;
        }

        ListTag originalEnchantments =
                itemTag.getList("Enchantments", Tag.TAG_COMPOUND);

        ListTag filteredEnchantments = new ListTag();

        for (int i = 0; i < originalEnchantments.size(); i++) {
            CompoundTag enchantmentTag = originalEnchantments.getCompound(i);

            String enchantmentId = enchantmentTag.getString("id");

            if (enchantmentId.equals("minecraft:fortune")
                    || enchantmentId.equals("minecraft:silk_touch")) {
                continue;
            }

            filteredEnchantments.add(enchantmentTag.copy());
        }

        if (filteredEnchantments.isEmpty()) {
            itemTag.remove("Enchantments");
        } else {
            itemTag.put("Enchantments", filteredEnchantments);
        }

        return temporaryTool;
    }
}