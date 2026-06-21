package com.buzzin.mixin;

import com.buzzin.util.AxePlacementContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FallingBlock.class)
public class FallingBlockMixin {
    @Inject(method = "onPlace", at = @At("HEAD"), cancellable = true)
    private void unique8$cancelInitialFallingTick(
            BlockState state,
            Level level,
            BlockPos pos,
            BlockState oldState,
            boolean movedByPiston,
            CallbackInfo ci
    ) {
        if (AxePlacementContext.shouldSuppressFallingOnPlace()) {
            ci.cancel();
        }
    }

    @Inject(method = "updateShape", at = @At("HEAD"), cancellable = true)
    private void unique8$cancelFallingShapeUpdate(
            BlockState state,
            Direction direction,
            BlockState neighborState,
            LevelAccessor level,
            BlockPos pos,
            BlockPos neighborPos,
            CallbackInfoReturnable<BlockState> cir
    ) {
        if (AxePlacementContext.shouldSuppressFallingOnPlace()) {
            cir.setReturnValue(state);
        }
    }
}