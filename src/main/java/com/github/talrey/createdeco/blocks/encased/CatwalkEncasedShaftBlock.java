package com.github.talrey.createdeco.blocks.encased;

import com.github.talrey.createdeco.BlockRegistry;
import com.github.talrey.createdeco.blocks.CatwalkBlock;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllShapes;
import com.simibubi.create.api.schematic.requirement.SpecialBlockItemRequirement;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.kinetics.base.HorizontalAxisKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.block.ProperWaterloggedBlock;
import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class CatwalkEncasedShaftBlock extends HorizontalAxisKineticBlock
  implements IBE<KineticBlockEntity>, ProperWaterloggedBlock, IWrenchable, SpecialBlockItemRequirement {

  public final String metal;
  private static VoxelShaper shape = new AllShapes.Builder(CatwalkBlock.VOXEL_TOP)
    .add(AllShapes.SIX_VOXEL_POLE.get(Direction.Axis.Z)).forHorizontalAxis();

  public static final BooleanProperty BOTTOM = CatwalkBlock.BOTTOM;

  public CatwalkEncasedShaftBlock(Properties properties, String metal) {
    super(properties);
    this.metal = metal;
    this.registerDefaultState(this.defaultBlockState()
      .setValue(BOTTOM, false)
      .setValue(WATERLOGGED, false)
    );
  }

  @Override
  protected void createBlockStateDefinition (StateDefinition.Builder<Block, BlockState> builder) {
    super.createBlockStateDefinition(builder.add(BOTTOM, WATERLOGGED));
  }

  @Override
  public BlockState getStateForPlacement (BlockPlaceContext context) {
    Level level = context.getLevel();
    BlockPos pos = context.getClickedPos();
    FluidState ifluidState = level.getFluidState(pos);
    BlockState state = super.getStateForPlacement(context);
    return state.setValue(WATERLOGGED, Boolean.valueOf(ifluidState.getType() == Fluids.WATER));
  }

  @Override
  protected VoxelShape getShape (BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
    return shape.get(state.getValue(HORIZONTAL_AXIS));
  }

  @Override
  protected VoxelShape getBlockSupportShape (BlockState state, BlockGetter level, BlockPos pos) {
    return Shapes.or(super.getBlockSupportShape(state, level, pos), CatwalkBlock.VOXEL_TOP);
  }

  @Override
  protected BlockState updateShape (BlockState state, Direction direction,
                                    BlockState neighborState, LevelAccessor level,
                                    BlockPos pos, BlockPos neighborPos
  ) {
    if (state.getValue(WATERLOGGED)) level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
    return state;
  }

  public static BlockState getAppliedState (BlockState original, Direction.Axis shaftAxis) {
    if (!(original.getBlock() instanceof CatwalkBlock)) return original;
    if (shaftAxis == Direction.Axis.Y) shaftAxis = Direction.Axis.Z;
    return BlockRegistry.CATWALK_SHAFT_ENCASING.get( ((CatwalkBlock)original.getBlock()).metal )
      .getDefaultState()
      .setValue(WATERLOGGED, original.getValue(WATERLOGGED))
      .setValue(BOTTOM, original.getValue(BOTTOM))
      .setValue(HORIZONTAL_AXIS, shaftAxis);
  }

  @Override
  public BlockState getRotatedBlockState (BlockState originalState, Direction targetedFace) {
    return this.defaultBlockState()
      .setValue(WATERLOGGED, originalState.getValue(WATERLOGGED))
      .setValue(BOTTOM, originalState.getValue(BOTTOM))
      .setValue(HORIZONTAL_AXIS, originalState.getValue(HORIZONTAL_AXIS)
        == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X
      );
  }

  @Override
  public InteractionResult onWrenched (BlockState state, UseOnContext context) {
    InteractionResult onWrenched = super.onWrenched(state, context);
    Player player = context.getPlayer();
    if (onWrenched == InteractionResult.SUCCESS && player != null && !player.isCreative())
      player.getInventory().placeItemBackInInventory(BlockRegistry.CATWALKS.get(metal).asStack());
    return onWrenched;
  }

  @Override
  public ItemRequirement getRequiredItems (BlockState state, @Nullable BlockEntity blockEntity) {
    return ItemRequirement.of(BlockRegistry.CATWALKS.get(metal).getDefaultState(), blockEntity)
      .union(ItemRequirement.of(AllBlocks.SHAFT.getDefaultState(), blockEntity));
  }

  @Override
  public Class<KineticBlockEntity> getBlockEntityClass () {
    return KineticBlockEntity.class;
  }

  @Override
  public BlockEntityType<? extends KineticBlockEntity> getBlockEntityType () {
    return BlockRegistry.ENCASED_DECO_SHAFT_BE.get();
  }

  @Override
  protected FluidState getFluidState (BlockState state) {
    return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : Fluids.EMPTY.defaultFluidState();
  }
}
