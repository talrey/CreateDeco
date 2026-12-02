package com.github.talrey.createdeco.mixin;

import com.github.talrey.createdeco.api.fluids.IDirectionDependentPipeConnector;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FluidPipeBlock.class)
public abstract class FluidPipeBlockMixin {
  @Inject(
    method = "canConnectTo(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z",
    at = @At(value = "INVOKE",
      target = "Lcom/simibubi/create/content/fluids/pipes/FluidPipeBlock;isPipe(Lnet/minecraft/world/level/block/state/BlockState;)Z"
  ), cancellable = true)
  private static void checkDirectionDependency (
    BlockAndTintGetter world, BlockPos neighbourPos, BlockState neighbour, Direction direction,
    CallbackInfoReturnable<Boolean> cir
  ) {
    if (neighbour.getBlock() instanceof IDirectionDependentPipeConnector pipe) {
      cir.setReturnValue(pipe.canConnectOnSide(neighbour, direction.getOpposite()));
    }
  }
}
