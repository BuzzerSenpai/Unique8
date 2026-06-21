package com.buzzin.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.util.ArrayList;
import java.util.List;

import com.buzzin.config.Unique8Config;
import com.buzzin.util.AxePlacementContext;
import com.buzzin.mirror.MirrorOfRuinManager;

public class AxeOfCreationItem extends AxeItem {
    private static final String DIAMETER_KEY = "SphereDiameter";

    public AxeOfCreationItem(Tier tier, float attackDamageModifier, float attackSpeedModifier, Properties properties) {
        super(tier, attackDamageModifier, attackSpeedModifier, properties);
    }

    /**
     * Called when right-clicking air.
     * Sneak-right-click cycles the sphere diameter.
     */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack axeStack = player.getItemInHand(hand);

        if (MirrorOfRuinManager.isSuppressed(player)) {
            if (!level.isClientSide) {
                player.displayClientMessage(
                        Component.literal("The Mirror of Ruin nullifies the Axe of Creation.")
                                .withStyle(ChatFormatting.DARK_RED),
                        true
                );
            }

            return InteractionResultHolder.fail(axeStack);
        }

        if (player.isShiftKeyDown()) {
            cycleDiameter(level, player, axeStack);
            return InteractionResultHolder.sidedSuccess(axeStack, level.isClientSide);
        }

        // Client side: say the item was used so the hand animation feels responsive.
        // Server side does the actual raycast and sphere creation.
        if (level.isClientSide) {
            return InteractionResultHolder.success(axeStack);
        }

        double reachDistance = getBlockReachDistance(axeStack);
        HitResult hitResult = player.pick(reachDistance, 0.0F, false);

        if (hitResult.getType() != HitResult.Type.BLOCK) {
            if (!Unique8Config.get().axeOfCreation.createSphereInAirWhenNoBlockInRange) {
                player.displayClientMessage(
                        Component.literal("No block in range.")
                                .withStyle(ChatFormatting.RED),
                        true
                );
                return InteractionResultHolder.fail(axeStack);
            }

            BlockPos airCenter = getAirSphereCenter(player, reachDistance);

            /*
             * Our tryCreateSphere method expects a clicked block position and face.
             * If centerSphereOutsideClickedFace is true, it calculates:
             *
             * center = clickedPos.relative(clickedFace)
             *
             * So we fake a clicked block directly below the air center and use UP.
             * airCenter.below().relative(UP) = airCenter
             */
            BlockPos fakeClickedPos = Unique8Config.get().axeOfCreation.centerSphereOutsideClickedFace
                    ? airCenter.below()
                    : airCenter;

            InteractionResult result = tryCreateSphere(
                    level,
                    player,
                    hand,
                    axeStack,
                    player.getOffhandItem(),
                    fakeClickedPos,
                    Direction.UP
            );

            if (result.consumesAction()) {
                return InteractionResultHolder.success(axeStack);
            }

            return InteractionResultHolder.fail(axeStack);
        }

        BlockHitResult blockHitResult = (BlockHitResult) hitResult;

        InteractionResult result = tryCreateSphere(
                level,
                player,
                hand,
                axeStack,
                player.getOffhandItem(),
                blockHitResult.getBlockPos(),
                blockHitResult.getDirection()
        );

        if (result.consumesAction()) {
            return InteractionResultHolder.success(axeStack);
        }

        return InteractionResultHolder.fail(axeStack);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        if (slot == EquipmentSlot.MAINHAND) {
            return ImmutableMultimap.of();
        }

        return super.getDefaultAttributeModifiers(slot);
    }

    /**
     * Called when right-clicking a block.
     */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();

        if (player == null) {
            return InteractionResult.PASS;
        }

        ItemStack axeStack = context.getItemInHand();

        if (MirrorOfRuinManager.isSuppressed(player)) {
            if (!level.isClientSide) {
                player.displayClientMessage(
                        Component.literal("The Mirror of Ruin nullifies the Axe of Creation.")
                                .withStyle(ChatFormatting.DARK_RED),
                        true
                );
            }

            return InteractionResult.FAIL;
        }

        if (player.isShiftKeyDown()) {
            cycleDiameter(level, player, axeStack);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        return tryCreateSphere(
                level,
                player,
                context.getHand(),
                axeStack,
                player.getOffhandItem(),
                context.getClickedPos(),
                context.getClickedFace()
        );
    }

    private static BlockPos getAirSphereCenter(Player player, double reachDistance) {
        Vec3 eyePosition = player.getEyePosition();
        Vec3 lookDirection = player.getViewVector(0.0F);

        Vec3 targetPosition = eyePosition.add(lookDirection.scale(reachDistance));

        return BlockPos.containing(targetPosition);
    }

    private static boolean isBannedSphereBlock(BlockState blockState) {
        Unique8Config.AxeOfCreationConfig config = Unique8Config.get().axeOfCreation;

        Block block = blockState.getBlock();

        // Automatically ban blocks with extra data/inventories:
        // chests, furnaces, barrels, shulker boxes, signs, beds, etc.
        if (config.banBlockEntities && block instanceof EntityBlock) {
            return true;
        }

        ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(block);

        for (String entry : config.blacklistedBlocks) {
            if (entry == null || entry.isBlank()) {
                continue;
            }

            entry = entry.trim();

            // Tag entry example: "#minecraft:doors"
            if (entry.startsWith("#")) {
                ResourceLocation tagId = ResourceLocation.tryParse(entry.substring(1));

                if (tagId == null) {
                    continue;
                }

                TagKey<Block> tagKey = TagKey.create(Registries.BLOCK, tagId);

                if (blockState.is(tagKey)) {
                    return true;
                }

                continue;
            }

            // Direct block entry example: "minecraft:crafting_table"
            ResourceLocation configuredBlockId = ResourceLocation.tryParse(entry);

            if (configuredBlockId != null && configuredBlockId.equals(blockId)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return false;
    }

    private static void cycleDiameter(Level level, Player player, ItemStack stack) {
        if (level.isClientSide) {
            return;
        }

        Unique8Config.AxeOfCreationConfig config = Unique8Config.get().axeOfCreation;

        int current = getDiameter(stack);
        int next = current + config.diameterStep;

        if (next > config.maxDiameter) {
            next = config.minDiameter;
        }

        stack.getOrCreateTag().putInt(DIAMETER_KEY, next);

        player.displayClientMessage(
                Component.literal("Axe of Creation diameter set to " + next)
                        .withStyle(ChatFormatting.AQUA),
                true
        );
    }

    private static int getDiameter(ItemStack stack) {
        Unique8Config.AxeOfCreationConfig config = Unique8Config.get().axeOfCreation;

        CompoundTag tag = stack.getTag();

        int diameter;

        if (tag == null || !tag.contains(DIAMETER_KEY)) {
            diameter = config.defaultDiameter;
        } else {
            diameter = tag.getInt(DIAMETER_KEY);
        }

        if (diameter < config.minDiameter) {
            diameter = config.minDiameter;
        }

        if (diameter > config.maxDiameter) {
            diameter = config.maxDiameter;
        }

        if (diameter % 2 == 0) {
            diameter += 1;
        }

        return diameter;
    }

    private static List<BlockPos> collectSpherePositions(BlockPos center, int diameter) {
        List<BlockPos> positions = new ArrayList<>();

        int blockRadius = diameter / 2;
        double radius = diameter / 2.0;
        double radiusSquared = radius * radius;

        for (int x = -blockRadius; x <= blockRadius; x++) {
            for (int y = -blockRadius; y <= blockRadius; y++) {
                for (int z = -blockRadius; z <= blockRadius; z++) {
                    double distanceSquared = x * x + y * y + z * z;

                    if (distanceSquared <= radiusSquared) {
                        positions.add(center.offset(x, y, z));
                    }
                }
            }
        }

        return positions;
    }

    private static boolean trySpendExperienceLevels(Player player, int amount) {
        if (amount <= 0) {
            return true;
        }

        if (player.experienceLevel < amount) {
            return false;
        }

        player.giveExperienceLevels(-amount);
        return true;
    }

    private static void teleportAboveSphereIfTrapped(Level level, Player player, List<BlockPos> placedPositions) {
        if (level.isClientSide) {
            return;
        }

        if (!Unique8Config.get().axeOfCreation.teleportAboveSphereIfTrapped) {
            return;
        }

        if (placedPositions.isEmpty()) {
            return;
        }

        // Only save the player if their hitbox intersects blocks from THIS sphere.
        // This prevents the axe from rescuing players from unrelated blocks.
        if (!isPlayerInsidePlacedSphere(player, placedPositions)) {
            return;
        }

        int topY = placedPositions.stream()
                .mapToInt(BlockPos::getY)
                .max()
                .orElse(player.blockPosition().getY());

        double targetX = player.getX();
        double targetY = topY + 1.0D;
        double targetZ = player.getZ();

        // If the destination is above build height, do nothing.
        if (targetY >= level.getMaxBuildHeight()) {
            return;
        }

        AABB targetBox = player.getBoundingBox().move(
                targetX - player.getX(),
                targetY - player.getY(),
                targetZ - player.getZ()
        );

        /*
         * This is the important part:
         * If there are other blocks above the sphere, this returns false.
         * So the player does NOT get teleported through a ceiling.
         */
        if (!level.noCollision(player, targetBox)) {
            return;
        }

        player.teleportTo(targetX, targetY, targetZ);
        player.fallDistance = 0.0F;

        player.displayClientMessage(
                Component.literal("The Axe of Creation moved you above your sphere.")
                        .withStyle(ChatFormatting.AQUA),
                true
        );
    }

    private static boolean isPlayerInsidePlacedSphere(Player player, List<BlockPos> placedPositions) {
        AABB playerBox = player.getBoundingBox();

        for (BlockPos pos : placedPositions) {
            AABB blockBox = new AABB(
                    pos.getX(),
                    pos.getY(),
                    pos.getZ(),
                    pos.getX() + 1.0D,
                    pos.getY() + 1.0D,
                    pos.getZ() + 1.0D
            );

            if (playerBox.intersects(blockBox)) {
                return true;
            }
        }

        return false;
    }

    private static InteractionResult tryCreateSphere(
            Level level,
            Player player,
            InteractionHand hand,
            ItemStack axeStack,
            ItemStack offhandStack,
            BlockPos clickedPos,
            Direction clickedFace
    ) {
        if (!(offhandStack.getItem() instanceof BlockItem blockItem)) {
            return InteractionResult.FAIL;
        }

        BlockState sphereBlockState = blockItem.getBlock().defaultBlockState();

        if (sphereBlockState.isAir()) {
            return InteractionResult.FAIL;
        }

        if (isBannedSphereBlock(sphereBlockState)) {
            player.displayClientMessage(
                    Component.literal("That block cannot be used with the Axe of Creation.")
                            .withStyle(ChatFormatting.RED),
                    true
            );
            return InteractionResult.FAIL;
        }

        int diameter = getDiameter(axeStack);

        BlockPos center = Unique8Config.get().axeOfCreation.centerSphereOutsideClickedFace
                ? clickedPos.relative(clickedFace)
                : clickedPos;

        List<BlockPos> spherePositions = collectSpherePositions(center, diameter);
        List<BlockPos> finalPositions = new ArrayList<>();

        for (BlockPos pos : spherePositions) {
            if (pos.getY() < level.getMinBuildHeight() || pos.getY() >= level.getMaxBuildHeight()) {
                continue;
            }

            if (!level.mayInteract(player, pos)) {
                continue;
            }

            BlockState existingState = level.getBlockState(pos);

            if (Unique8Config.get().axeOfCreation.onlyReplaceAirOrReplaceable) {
                if (existingState.isAir() || existingState.canBeReplaced()) {
                    finalPositions.add(pos);
                }
            } else {
                finalPositions.add(pos);
            }
        }

        if (finalPositions.isEmpty()) {
            player.displayClientMessage(
                    Component.literal("No valid blocks to place.")
                            .withStyle(ChatFormatting.RED),
                    true
            );
            return InteractionResult.FAIL;
        }

        int levelCost = diameter * Unique8Config.get().axeOfCreation.levelsPerDiameter;

        boolean shouldBypassXp = player.isCreative()
                && Unique8Config.get().axeOfCreation.creativePlayersBypassXpCost;

        if (!shouldBypassXp && !trySpendExperienceLevels(player, levelCost)) {
            player.displayClientMessage(
                    Component.literal("Not enough experience levels. Need " + levelCost + " levels.")
                            .withStyle(ChatFormatting.RED),
                    true
            );
            return InteractionResult.FAIL;
        }

        if (Unique8Config.get().axeOfCreation.placeSphereBlocksWithoutPhysics) {
            AxePlacementContext.runSuppressingFallingOnPlace(() -> {
                for (BlockPos pos : finalPositions) {
                    placeSphereBlock(level, pos, sphereBlockState);
                }
            });
        } else {
            for (BlockPos pos : finalPositions) {
                level.setBlock(pos, sphereBlockState, 3);
            }
        }

        playSphereSpawnSound(level, center);

        teleportAboveSphereIfTrapped(level, player, finalPositions);

        int durabilityDamage = Unique8Config.get().axeOfCreation.durabilityDamagePerUse;

        if (durabilityDamage > 0) {
            axeStack.hurtAndBreak(durabilityDamage, player, brokenPlayer -> {
                brokenPlayer.broadcastBreakEvent(hand);
            });
        }

        player.displayClientMessage(
                Component.literal("Created " + diameter + " diameter sphere for " + levelCost + " levels.")
                        .withStyle(ChatFormatting.GREEN),
                true
        );

        return InteractionResult.SUCCESS;
    }

    private static void placeSphereBlock(Level level, BlockPos pos, BlockState newState) {
        Unique8Config.AxeOfCreationConfig config = Unique8Config.get().axeOfCreation;

        if (config.placeSphereBlocksWithoutPhysics) {
            level.setBlock(pos, newState, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            return;
        }

        level.setBlock(pos, newState, 3);
    }

    private static double getBlockReachDistance(ItemStack stack) {
        Unique8Config.AxeOfCreationConfig config = Unique8Config.get().axeOfCreation;

        double reach = getDiameter(stack) * config.blockReachMultiplier;

        if (reach > config.maxBlockReach) {
            reach = config.maxBlockReach;
        }

        return reach;
    }

    private static void playSphereSpawnSound(Level level, BlockPos center) {
        if (level.isClientSide) {
            return;
        }

        Unique8Config.AxeOfCreationConfig config = Unique8Config.get().axeOfCreation;

        if (!config.playSphereSpawnSound) {
            return;
        }

        level.playSound(
                null,
                center,
                SoundEvents.GHAST_SHOOT,
                SoundSource.BLOCKS,
                config.sphereSpawnSoundVolume,
                config.sphereSpawnSoundPitch
        );
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(this.getDescriptionId(stack))
                .withStyle(ChatFormatting.GREEN);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        tooltip.add(Component.literal("Diameter: " + getDiameter(stack)).withStyle(ChatFormatting.YELLOW,ChatFormatting.ITALIC, ChatFormatting.BOLD));
        tooltip.add(
                Component.empty()
                        .append(Component.literal("Offhand block")
                                .withStyle(ChatFormatting.YELLOW, ChatFormatting.ITALIC, ChatFormatting.UNDERLINE))
                        .append(Component.literal(" becomes ")
                                .withStyle(style -> style
                                        .withColor(ChatFormatting.YELLOW)
                                        .withItalic(true)
                                        .withUnderlined(false)))
                        .append(Component.literal("sphere")
                                .withStyle(ChatFormatting.YELLOW, ChatFormatting.ITALIC, ChatFormatting.UNDERLINE))
                        .append(Component.literal(" material.")
                                .withStyle(style -> style
                                        .withColor(ChatFormatting.YELLOW)
                                        .withItalic(true)
                                        .withUnderlined(false)))
        );
        tooltip.add(
                Component.literal("Block reach: " + String.format("%.1f", getBlockReachDistance(stack)) + " blocks")
                        .withStyle(ChatFormatting.YELLOW, ChatFormatting.ITALIC)
        );
        tooltip.add(Component.literal("Sneak-right-click to change diameter").withStyle(ChatFormatting.DARK_GRAY));


    }
}