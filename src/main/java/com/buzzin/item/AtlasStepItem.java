package com.buzzin.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import com.buzzin.config.Unique8Config;
import com.buzzin.mirror.MirrorOfRuinManager;

public class AtlasStepItem extends Item {
    private static final String BOUND_KEY = "AtlasStepBound";
    private static final String DIMENSION_KEY = "AtlasStepDimension";
    private static final String X_KEY = "AtlasStepX";
    private static final String Y_KEY = "AtlasStepY";
    private static final String Z_KEY = "AtlasStepZ";
    private static final String YAW_KEY = "AtlasStepYaw";
    private static final String PITCH_KEY = "AtlasStepPitch";

    private static final byte MAP_SCALE = 2;

    public AtlasStepItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (MirrorOfRuinManager.isSuppressed(player)) {
            if (!level.isClientSide) {
                player.displayClientMessage(
                        Component.literal("The Mirror of Ruin nullifies Atlas Step.")
                                .withStyle(ChatFormatting.DARK_RED),
                        true
                );
            }

            return InteractionResultHolder.fail(stack);
        }

        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }

        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.fail(stack);
        }

        ItemStack boundMap = createBoundFilledMap(serverPlayer);

        serverPlayer.setItemInHand(hand, boundMap);

        player.displayClientMessage(
                Component.literal("You marked your location onto the Atlas Step...")
                        .withStyle(ChatFormatting.AQUA),
                true
        );

        return InteractionResultHolder.success(boundMap);
    }

    public static boolean isBoundAtlasStepMap(ItemStack stack) {
        if (!stack.is(Items.FILLED_MAP)) {
            return false;
        }

        CompoundTag tag = stack.getTag();

        return tag != null && tag.getBoolean(BOUND_KEY);
    }

    private static ItemStack createBoundFilledMap(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos pos = player.blockPosition();

        ItemStack filledMap = MapItem.create(
                level,
                pos.getX(),
                pos.getZ(),
                MAP_SCALE,
                true,
                true
        );

        /*
         * Optional but useful:
         * This pre-fills the map with biome-style preview data.
         * The map will still behave like a real vanilla filled map.
         */
        MapItem.renderBiomePreviewMap(level, filledMap);

        /*
         * Adds a visible marker at the location where Atlas Step was filled.
         * This uses a vanilla map decoration type.
         */
        MapItemSavedData.addTargetDecoration(
                filledMap,
                pos,
                "atlas_step_marker",
                MapDecoration.Type.BANNER_LIME
        );

        CompoundTag tag = filledMap.getOrCreateTag();

        tag.putBoolean(BOUND_KEY, true);
        tag.putString(DIMENSION_KEY, level.dimension().location().toString());

        tag.putDouble(X_KEY, player.getX());
        tag.putDouble(Y_KEY, player.getY());
        tag.putDouble(Z_KEY, player.getZ());

        tag.putFloat(YAW_KEY, player.getYRot());
        tag.putFloat(PITCH_KEY, player.getXRot());

        filledMap.setHoverName(
                Component.translatable("item.unique8.atlas_step")
                        .withStyle(style -> style
                                .withColor(ChatFormatting.AQUA)
                                .withItalic(false))
        );

        CompoundTag displayTag = filledMap.getOrCreateTagElement("display");

        net.minecraft.nbt.ListTag lore = new net.minecraft.nbt.ListTag();

        lore.add(net.minecraft.nbt.StringTag.valueOf(
                Component.Serializer.toJson(
                        Component.literal("Bound Dimension: " + level.dimension().location())
                                .withStyle(ChatFormatting.GRAY)
                )
        ));

        lore.add(net.minecraft.nbt.StringTag.valueOf(
                Component.Serializer.toJson(
                        Component.literal("XYZ: " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ())
                                .withStyle(ChatFormatting.GRAY)
                )
        ));

        lore.add(net.minecraft.nbt.StringTag.valueOf(
                Component.Serializer.toJson(
                        Component.literal("Right-click to return.")
                                .withStyle(ChatFormatting.GREEN)
                )
        ));

        displayTag.put("Lore", lore);

        /*
         * Vanilla filled maps are not our custom Item class anymore,
         * so our isFoil() override will not apply.
         *
         * This hidden enchantment gives the filled map a glint.
         */
        filledMap.enchant(Enchantments.UNBREAKING, 1);

        // Hide enchantment tooltip line while keeping the glint.
        tag.putInt("HideFlags", tag.getInt("HideFlags") | 1);

        return filledMap;
    }

    public static boolean teleportEntityToBoundLocation(ItemStack stack, Entity entity) {
        CompoundTag tag = stack.getTag();

        if (entity instanceof LivingEntity livingEntity
                && MirrorOfRuinManager.isSuppressed(livingEntity)) {
            return false;
        }

        if (tag == null || !tag.getBoolean(BOUND_KEY)) {
            return false;
        }

        ResourceLocation dimensionId = ResourceLocation.tryParse(tag.getString(DIMENSION_KEY));

        if (dimensionId == null) {
            return false;
        }

        if (!(entity.level() instanceof ServerLevel currentLevel)) {
            return false;
        }

        ResourceKey<Level> targetDimensionKey = ResourceKey.create(Registries.DIMENSION, dimensionId);
        ServerLevel targetLevel = currentLevel.getServer().getLevel(targetDimensionKey);

        if (targetLevel == null) {
            return false;
        }

        boolean sameDimension = currentLevel.dimension().equals(targetDimensionKey);

        if (!sameDimension && !Unique8Config.get().atlasStep.teleportMobsAcrossDimensions) {
            return false;
        }

        double x = tag.getDouble(X_KEY);
        double y = tag.getDouble(Y_KEY);
        double z = tag.getDouble(Z_KEY);
        float yaw = tag.getFloat(YAW_KEY);
        float pitch = tag.getFloat(PITCH_KEY);

        if (sameDimension) {
            entity.teleportTo(x, y, z);
            entity.setYRot(yaw);
            entity.setXRot(pitch);
            entity.fallDistance = 0.0F;
            return true;
        }

        Entity changedEntity = entity.changeDimension(targetLevel);

        if (changedEntity == null) {
            return false;
        }

        changedEntity.teleportTo(x, y, z);
        changedEntity.setYRot(yaw);
        changedEntity.setXRot(pitch);
        changedEntity.fallDistance = 0.0F;

        return true;
    }

    public static void teleportToBoundLocation(ItemStack stack, ServerPlayer player) {
        CompoundTag tag = stack.getTag();

        if (MirrorOfRuinManager.isSuppressed(player)) {
            player.displayClientMessage(
                    Component.literal("The Mirror of Ruin prevents Atlas Step from activating.")
                            .withStyle(ChatFormatting.DARK_RED),
                    true
            );
            return;
        }

        if (tag == null || !tag.getBoolean(BOUND_KEY)) {
            player.displayClientMessage(
                    Component.literal("Atlas Step is not bound.")
                            .withStyle(ChatFormatting.RED),
                    true
            );
            return;
        }

        ResourceLocation dimensionId = ResourceLocation.tryParse(tag.getString(DIMENSION_KEY));

        if (dimensionId == null) {
            player.displayClientMessage(
                    Component.literal("Atlas Step has invalid dimension data.")
                            .withStyle(ChatFormatting.RED),
                    true
            );
            return;
        }

        ResourceKey<Level> targetDimensionKey = ResourceKey.create(Registries.DIMENSION, dimensionId);
        ServerLevel targetLevel = player.server.getLevel(targetDimensionKey);

        if (targetLevel == null) {
            player.displayClientMessage(
                    Component.literal("Atlas Step cannot find that dimension.")
                            .withStyle(ChatFormatting.RED),
                    true
            );
            return;
        }

        boolean sameDimension = player.serverLevel().dimension().equals(targetDimensionKey);

        if (!sameDimension && !Unique8Config.get().atlasStep.allowCrossDimensionTeleport) {
            player.displayClientMessage(
                    Component.literal("Atlas Step cannot cross dimensions.")
                            .withStyle(ChatFormatting.RED),
                    true
            );
            return;
        }

        double x = tag.getDouble(X_KEY);
        double y = tag.getDouble(Y_KEY);
        double z = tag.getDouble(Z_KEY);
        float yaw = tag.getFloat(YAW_KEY);
        float pitch = tag.getFloat(PITCH_KEY);

        player.teleportTo(targetLevel, x, y, z, yaw, pitch);

        if (Unique8Config.get().atlasStep.resetFallDistanceAfterTeleport) {
            player.fallDistance = 0.0F;
        }

        player.displayClientMessage(
                Component.literal("Atlas Step returned you to its marked location.")
                        .withStyle(ChatFormatting.GREEN),
                true
        );
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(this.getDescriptionId(stack))
                .withStyle(ChatFormatting.AQUA);
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        tooltip.add(Component.literal("Unfilled")
                .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));

        tooltip.add(Component.literal("Right-click to fill and mark your current location.")
                .withStyle(ChatFormatting.GRAY));
    }
}