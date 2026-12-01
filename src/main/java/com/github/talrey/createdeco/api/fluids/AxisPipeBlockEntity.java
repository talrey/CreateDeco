package com.github.talrey.createdeco.api.fluids;

import com.github.talrey.createdeco.blocks.encased.SupportEncasedPipeBlock;
import com.simibubi.create.content.fluids.FluidPropagator;
import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlock;
import com.simibubi.create.content.fluids.pipes.GlassFluidPipeBlock;
import com.simibubi.create.content.fluids.pipes.IAxisPipe;
import com.simibubi.create.content.fluids.pipes.valve.FluidValveBlock;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class AxisPipeBlockEntity extends SmartBlockEntity {

  public AxisPipeBlockEntity (BlockEntityType<?> type, BlockPos pos, BlockState state) {
    super(type, pos, state);
  }

  @Override
  public void addBehaviours (List<BlockEntityBehaviour> behaviours) {
    behaviours.add(new AxisFluidTransportBehavior(this));
      registerAwardables(behaviours, FluidPropagator.getSharedTriggers());
  }

  public static class AxisFluidTransportBehavior extends FluidTransportBehaviour {
    public AxisFluidTransportBehavior (SmartBlockEntity be) {
      super(be);
    }

    @Override
    public boolean canHaveFlowToward (BlockState state, Direction direction) {
      return state.getBlock() instanceof IAxisPipe axisPipe
        && axisPipe.getAxis(state) == direction.getAxis();
    }

    @Override
    public AttachmentTypes getRenderedRimAttachment (
      BlockAndTintGetter world, BlockPos pos, BlockState state, Direction direction
    ) {
      AttachmentTypes attachment = super.getRenderedRimAttachment(world, pos, state, direction);
      BlockState otherState = world.getBlockState(pos.relative(direction));

      Direction.Axis axis = IAxisPipe.getAxisOf(state);
      Direction.Axis otherAxis = IAxisPipe.getAxisOf(otherState);
      boolean isWindow = state.hasProperty(SupportEncasedPipeBlock.WINDOW) && state.getValue(SupportEncasedPipeBlock.WINDOW);

      if (attachment == AttachmentTypes.RIM && !isWindow) {
        if (otherState.getBlock() instanceof GlassFluidPipeBlock) {
          return AttachmentTypes.PARTIAL_RIM;
        }
        else if (FluidPipeBlock.isPipe(otherState)) {
          return AttachmentTypes.NONE;
        }
      }

      if (attachment == AttachmentTypes.RIM && isWindow
        && FluidPipeBlock.isPipe(otherState)
      )
        return AttachmentTypes.PARTIAL_RIM;

      if (axis == otherAxis && axis != null)
        return AttachmentTypes.NONE;

      if (otherState.getBlock() instanceof FluidValveBlock
        && FluidValveBlock.getPipeAxis(otherState) == direction.getAxis())
        return AttachmentTypes.NONE;

      return attachment.withoutConnector();
    }
  }
}
