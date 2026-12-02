package com.github.talrey.createdeco.blocks.encased;

import com.github.talrey.createdeco.BlockRegistry;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.decoration.encasing.EncasedBlock;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlock;
import com.simibubi.create.content.fluids.pipes.GlassFluidPipeBlock;
import com.simibubi.create.content.fluids.pipes.StraightPipeBlockEntity;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public class CatwalkEncasedGlassPipeBlock extends GlassFluidPipeBlock
  implements EncasedBlock {
  private final String metal;

  public CatwalkEncasedGlassPipeBlock (Properties props, String metal) {
    super(props);
    this.metal = metal;
  }

  @Override
  public BlockState toRegularPipe (LevelAccessor level, BlockPos pos, BlockState state) {
    CatwalkEncasedPipeBlock catpipe = BlockRegistry.CATWALK_PIPE_ENCASING.get(metal).get();
    BlockState next = catpipe.defaultBlockState();
    for (Direction dir : Iterate.horizontalDirections) {
      next.setValue(FluidPipeBlock.PROPERTY_BY_DIRECTION.get(dir), state.getValue(AXIS) == dir.getAxis());
    }
    return catpipe.updateBlockState(next, level, pos);
  }

  @Override
  public InteractionResult onSneakWrenched (BlockState state, UseOnContext context) {
    if (context.getLevel().isClientSide)
      return InteractionResult.SUCCESS;

    Player player = context.getPlayer();
    if (player != null && !player.isCreative()) {
      player.getInventory().placeItemBackInInventory(BlockRegistry.CATWALKS.get(metal).asStack(1));
    }
    Level level = context.getLevel();
    BlockPos pos = context.getClickedPos();
    FluidTransportBehaviour.cacheFlows(level, pos);
    level.setBlockAndUpdate(pos, AllBlocks.GLASS_FLUID_PIPE.getDefaultState()
      .setValue(AXIS, state.getValue(AXIS))
    );
    FluidTransportBehaviour.loadFlows(level, pos);
    IWrenchable.playRemoveSound(level, pos);
    return InteractionResult.SUCCESS;
  }

  @Override
  public Block getCasing() {
    return BlockRegistry.CATWALKS.get(metal).get();
  }

  @Override
  public ItemRequirement getRequiredItems (BlockState state, @Nullable BlockEntity blockEntity) {
    return ItemRequirement.of(BlockRegistry.CATWALKS.get(metal).getDefaultState(), blockEntity)
      .union(ItemRequirement.of(AllBlocks.FLUID_PIPE.getDefaultState(), blockEntity));
  }

  @Override
  public BlockEntityType<? extends StraightPipeBlockEntity> getBlockEntityType () {
    return BlockRegistry.DECO_STRAIGHT_PIPE_BE.get();
  }
}
