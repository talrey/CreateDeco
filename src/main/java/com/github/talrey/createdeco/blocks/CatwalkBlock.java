package com.github.talrey.createdeco.blocks;

import com.github.talrey.createdeco.BlockRegistry;
import com.github.talrey.createdeco.blocks.encased.CatwalkEncasedGlassPipeBlock;
import com.github.talrey.createdeco.blocks.encased.CatwalkEncasedPipeBlock;
import com.github.talrey.createdeco.blocks.encased.CatwalkEncasedShaftBlock;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.block.ProperWaterloggedBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class CatwalkBlock extends Block implements IWrenchable, ProperWaterloggedBlock {
  public static final VoxelShape VOXEL_TOP = Block.box(
    0d, 14d, 0d,
    16d, 16d, 16d
  );
  private static final VoxelShape SUPPORTED = Shapes.block();
  public static final BooleanProperty BOTTOM = BlockStateProperties.BOTTOM;

  public final String metal;

  public CatwalkBlock (Properties props, String metal) {
    super(props);
    this.metal = metal;
    this.registerDefaultState(this.defaultBlockState()
        .setValue(BOTTOM, false)
        .setValue(WATERLOGGED, false));
  }

  @Override
  protected ItemInteractionResult useItemOn (ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
    if (player == null) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    if (AllBlocks.SHAFT.isIn(stack)) {
      KineticBlockEntity.switchToBlockState(level, pos,
        BlockRegistry.CATWALK_SHAFT_ENCASING.get(metal).getDefaultState()
          .setValue(WATERLOGGED, state.getValue(WATERLOGGED))
          .setValue(BOTTOM, state.getValue(BOTTOM))
          .setValue(CatwalkEncasedShaftBlock.HORIZONTAL_AXIS,
            hitResult.getDirection().getAxis() == Direction.Axis.Z ? Direction.Axis.Z : Direction.Axis.X
          )
      );
      level.playSound(null, pos, SoundEvents.NETHERITE_BLOCK_HIT, SoundSource.BLOCKS, 0.5f, 1.25f);
      if (!level.isClientSide && !player.isCreative()) {
        stack.shrink(1);
        if (stack.isEmpty()) player.setItemInHand(hand, ItemStack.EMPTY);
      }
      return ItemInteractionResult.SUCCESS;
    }
    if (!player.isShiftKeyDown() && AllBlocks.FLUID_PIPE.isIn(stack)) {
      BlockRegistry.CATWALK_PIPE_ENCASING.get(metal).get().handleEncasing(
        state, level, pos, stack, player, hand, hitResult
      );
      return ItemInteractionResult.SUCCESS;
    }
    return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
  }

  @Override
  public VoxelShape getShape(BlockState state, BlockGetter reader, BlockPos pos, CollisionContext ctx) {
    return getInteractionShape(state, reader, pos);
  }

  @Override
  public VoxelShape getInteractionShape (BlockState state, BlockGetter world, BlockPos pos) {
    return state.getValue(BOTTOM) ? SUPPORTED : VOXEL_TOP;
  }


  private boolean isBottom(BlockGetter level, BlockPos pos) {
    return level.getBlockState(pos.below()).getBlock() instanceof SupportBlock;
  }

  public static boolean isCatwalk (ItemStack test) {
    return (test.getItem() instanceof BlockItem be)
      && (be.getBlock() instanceof CatwalkBlock
      || be.getBlock() instanceof CatwalkEncasedShaftBlock
      || be.getBlock() instanceof CatwalkEncasedPipeBlock
      || be.getBlock() instanceof CatwalkEncasedGlassPipeBlock
    );
  }

  public static boolean isCatwalk (Block test) {
    return test instanceof CatwalkBlock
      || test instanceof CatwalkStairBlock
      || test instanceof CatwalkEncasedShaftBlock
      || test instanceof CatwalkEncasedPipeBlock
      || test instanceof CatwalkEncasedGlassPipeBlock;
  }

  @Override
  public BlockState getStateForPlacement (BlockPlaceContext ctx) {
    FluidState fluid = ctx.getLevel().getFluidState(ctx.getClickedPos());
    BlockPos blockPos = ctx.getClickedPos();
    Level level = ctx.getLevel();

    return defaultBlockState()
        .setValue(BlockStateProperties.WATERLOGGED, fluid.getType() == Fluids.WATER)
        .setValue(BOTTOM, this.isBottom(level, blockPos));
  }

  public static boolean canPlaceCatwalk (Level world, BlockPos pos) {
    return world.getBlockState(pos).canBeReplaced();
  }

  @Override
  protected void createBlockStateDefinition (StateDefinition.Builder<Block, BlockState> builder) {
    super.createBlockStateDefinition(builder);
    builder.add(BlockStateProperties.WATERLOGGED, BOTTOM);
  }

  @Override
  public boolean canPlaceLiquid(@Nullable Player playerEntity, BlockGetter world, BlockPos pos, BlockState state, Fluid fluid) {
    return !state.getValue(BlockStateProperties.WATERLOGGED) && fluid == Fluids.WATER;
  }

  @Override
  public FluidState getFluidState(BlockState state) {
    return state.getValue(BlockStateProperties.WATERLOGGED) ? Fluids.WATER.getSource(false) : Fluids.EMPTY.defaultFluidState();
  }

  @Override
  protected boolean isPathfindable(BlockState blockState, PathComputationType pathComputationType) {
    return false;
  }

  public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
    BlockState blockState = state.setValue(BOTTOM, this.isBottom(level, pos));
    if (state != blockState) {
      level.setBlock(pos, blockState, 3);
    }
  }

  public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
    if (!level.isClientSide) {
      level.scheduleTick(pos, this, 1);
    }

  }

  public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
    if (state.getValue(WATERLOGGED)) {
      level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
    }

    if (!level.isClientSide()) {
      level.scheduleTick(pos, this, 1);
    }

    return state;
  }
}
