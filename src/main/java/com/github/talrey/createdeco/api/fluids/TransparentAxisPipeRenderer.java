package com.github.talrey.createdeco.api.fluids;

import com.github.talrey.createdeco.blocks.encased.SupportEncasedPipeBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import com.simibubi.create.content.fluids.PipeConnection;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.simibubi.create.foundation.fluid.FluidRenderer;
import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.data.Iterate;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;

public class TransparentAxisPipeRenderer extends SafeBlockEntityRenderer<AxisPipeBlockEntity> {
  public TransparentAxisPipeRenderer (BlockEntityRendererProvider.Context ctx) {
  }

  @Override
  public boolean shouldRender (AxisPipeBlockEntity blockEntity, Vec3 cameraPos) {
    BlockState state = blockEntity.getBlockState();
    if (state.hasProperty(SupportEncasedPipeBlock.WINDOW)
      && !state.getValue(SupportEncasedPipeBlock.WINDOW)
    ) return false; // don't render if there's no window
    return super.shouldRender(blockEntity, cameraPos);
  }

  @Override
  protected void renderSafe (
    AxisPipeBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
    int light, int overlay
  ) {
    FluidTransportBehaviour pipe = be.getBehaviour(FluidTransportBehaviour.TYPE);
    if (pipe == null) return;

    for (Direction side : Iterate.directions) {
      PipeConnection.Flow flow = pipe.getFlow(side);
      if (flow == null)
        continue;
      FluidStack fluidStack = flow.fluid;
      if (fluidStack.isEmpty())
        continue;
      LerpedFloat progress = flow.progress;
      if (progress == null)
        continue;

      float value = progress.getValue(partialTicks);
      boolean inbound = flow.inbound;
      if (value == 1) {
        if (inbound) {
          PipeConnection.Flow opposite = pipe.getFlow(side.getOpposite());
          if (opposite == null)
            value -= 1e-6f;
        } else {
          FluidTransportBehaviour adjacent = BlockEntityBehaviour.get(be.getLevel(), be.getBlockPos()
            .relative(side), FluidTransportBehaviour.TYPE);
          if (adjacent == null)
            value -= 1e-6f;
          else {
            PipeConnection.Flow other = adjacent.getFlow(side.getOpposite());
            if (other == null || !other.inbound && !other.complete)
              value -= 1e-6f;
          }
        }
      }

      FluidRenderer.renderFluidStream(fluidStack, side, 3 / 16f, value, inbound, buffer, ms, light);
    }
  }
}
