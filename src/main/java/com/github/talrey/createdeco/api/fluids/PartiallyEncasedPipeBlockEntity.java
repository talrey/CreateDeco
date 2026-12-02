package com.github.talrey.createdeco.api.fluids;

import com.simibubi.create.content.decoration.bracket.BracketedBlockEntityBehaviour;
import com.simibubi.create.content.fluids.FluidPropagator;
import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import com.simibubi.create.content.fluids.pipes.EncasedPipeBlock;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlock;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class PartiallyEncasedPipeBlockEntity extends FluidPipeBlockEntity {

  public PartiallyEncasedPipeBlockEntity (BlockEntityType<?> type, BlockPos pos, BlockState state) {
    super(type, pos, state);
  }

  @Override
  public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    behaviours.add(new BracketedBlockEntityBehaviour(this, be-> false)); // prevent brackets
    behaviours.add(new PartiallyEncasedPipeFluidTransportBehaviour(this));
    registerAwardables(behaviours, FluidPropagator.getSharedTriggers());
  }

  class PartiallyEncasedPipeFluidTransportBehaviour extends FluidTransportBehaviour {

    public PartiallyEncasedPipeFluidTransportBehaviour (SmartBlockEntity be) {
      super(be);
    }

    @Override
    public boolean canHaveFlowToward (BlockState state, Direction direction) {
      if (blockEntity instanceof IDirectionDependentPipeConnector pipe) {
        return pipe.canConnectOnSide(state, direction);
      }
      // fall back on standard fluid pipe behavior
      return (FluidPipeBlock.isPipe(state) || state.getBlock() instanceof EncasedPipeBlock)
        && state.getValue(FluidPipeBlock.PROPERTY_BY_DIRECTION.get(direction));
    }

    @Override
    public AttachmentTypes getRenderedRimAttachment(
      BlockAndTintGetter level, BlockPos pos, BlockState state, Direction direction
    ) {
      AttachmentTypes attachment = super.getRenderedRimAttachment(level, pos, state, direction);
      BlockPos offsetPos = pos.relative(direction);
      BlockState otherState = level.getBlockState(offsetPos);

      if ((attachment == AttachmentTypes.RIM) && FluidPipeBlock.isPipe(otherState))
        return AttachmentTypes.CONNECTION;

      return attachment;
    }
  }
}
