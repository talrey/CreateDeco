package com.github.talrey.createdeco.blocks.encased;

import com.github.talrey.createdeco.BlockRegistry;
import com.github.talrey.createdeco.api.fluids.AxisPipeBlockEntity;
import com.github.talrey.createdeco.blocks.SupportBlock;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.schematic.requirement.SpecialBlockItemRequirement;
import com.simibubi.create.content.decoration.encasing.EncasedBlock;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.fluids.FluidPropagator;
import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlock;
import com.simibubi.create.content.fluids.pipes.GlassFluidPipeBlock;
import com.simibubi.create.content.fluids.pipes.IAxisPipe;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.block.ProperWaterloggedBlock;
import net.createmod.catnip.placement.IPlacementHelper;
import net.createmod.catnip.placement.PlacementHelpers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class SupportEncasedPipeBlock extends SupportBlock
  implements IBE<AxisPipeBlockEntity>, IAxisPipe,
  IWrenchable, ProperWaterloggedBlock, EncasedBlock, SpecialBlockItemRequirement {

  public static final BooleanProperty WINDOW = BooleanProperty.create("window");

  public SupportEncasedPipeBlock (Properties properties, String metal) {
    super(properties, metal);
    registerDefaultState(this.defaultBlockState().setValue(WINDOW, false));
  }

  @Override
  protected void createBlockStateDefinition (StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(WINDOW);
    super.createBlockStateDefinition(builder);
  }

  @Override
  public BlockState getStateForPlacement (BlockPlaceContext ctx) {
    BlockPos loc = ctx.getClickedPos();
    BlockState clicked = ctx.getLevel().getBlockState(loc);
    FluidState fluid = ctx.getLevel().getFluidState(loc);
    return fixPipes(clicked)
      .setValue(WATERLOGGED, fluid.is(Fluids.WATER));
  }

  @Override
  public InteractionResult onWrenched (BlockState state, UseOnContext context) {
    Level level = context.getLevel();
    BlockPos pos = context.getClickedPos();
    level.setBlockAndUpdate(pos, state.setValue(WINDOW, !state.getValue(WINDOW)));
    return InteractionResult.SUCCESS;
  }

  @Override
  public InteractionResult onSneakWrenched (BlockState state, UseOnContext context) {
    Level level = context.getLevel();
    BlockPos pos = context.getClickedPos();
    Player player = context.getPlayer();
    if (!(level instanceof ServerLevel)) return InteractionResult.SUCCESS;

    if (player != null && !player.isCreative()) {
      player.getInventory().placeItemBackInInventory(BlockRegistry.SUPPORTS.get(metal).asStack(1));
    }
    FluidTransportBehaviour.cacheFlows(level, pos);
    BlockState pipe;
    if (state.getValue(WINDOW)) {
      pipe = AllBlocks.GLASS_FLUID_PIPE.getDefaultState()
        .setValue(GlassFluidPipeBlock.AXIS, state.getValue(FACING).getAxis());
    } else {
      pipe = AllBlocks.FLUID_PIPE.getDefaultState()
        .setValue(FluidPipeBlock.UP, state.getValue(FACING).getAxis() == Direction.Axis.Y)
        .setValue(FluidPipeBlock.DOWN, state.getValue(FACING).getAxis() == Direction.Axis.Y)
        .setValue(FluidPipeBlock.NORTH, state.getValue(FACING).getAxis() == Direction.Axis.Z)
        .setValue(FluidPipeBlock.SOUTH, state.getValue(FACING).getAxis() == Direction.Axis.Z)
        .setValue(FluidPipeBlock.EAST, state.getValue(FACING).getAxis() == Direction.Axis.X)
        .setValue(FluidPipeBlock.WEST, state.getValue(FACING).getAxis() == Direction.Axis.X);
    }
    level.setBlockAndUpdate(pos, pipe);
    FluidTransportBehaviour.loadFlows(level, pos);
    IWrenchable.playRemoveSound(level, pos);
    return InteractionResult.SUCCESS;
  }

  @Override
  public Direction.Axis getAxis (BlockState state) {
    return state.getValue(FACING).getAxis();
  }

  @Override
  public Class<AxisPipeBlockEntity> getBlockEntityClass() {
    return AxisPipeBlockEntity.class;
  }

  @Override
  public BlockEntityType<? extends AxisPipeBlockEntity> getBlockEntityType() {
    return BlockRegistry.ENCASED_DECO_AXIS_PIPE_BE.get();
  }

  @Override
  public Block getCasing() {
    return BlockRegistry.SUPPORTS.get(metal).get();
  }

  @Override
  protected ItemInteractionResult useItemOn (
    ItemStack stack, BlockState state, Level level, BlockPos pos,
    Player player, InteractionHand hand, BlockHitResult ray
  ) {
    ItemStack heldItem = player.getItemInHand(hand);
    IPlacementHelper placementHelper = PlacementHelpers.get(SupportBlock.placementHelperId);
    if (!placementHelper.matchesItem(heldItem))
      return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

    return placementHelper.getOffset(player, level, state, pos, ray)
      .placeInWorld(level, ((BlockItem) heldItem.getItem()), player, hand, ray);
  }

  @Override
  public void handleEncasing (
    BlockState state, Level level, BlockPos pos, ItemStack heldItem,
    Player player, InteractionHand hand, BlockHitResult ray
  ) {
    FluidTransportBehaviour.cacheFlows(level, pos);
    level.setBlockAndUpdate(pos, fixPipes(state));
    level.playSound(null, pos, SoundEvents.NETHERITE_BLOCK_HIT, SoundSource.BLOCKS, 0.5f, 1.25f);
    if (!level.isClientSide && !player.isCreative()) {
      ItemStack stack = player.getItemInHand(hand);
      stack.shrink(1);
      if (stack.isEmpty()) player.setItemInHand(hand, ItemStack.EMPTY);
    }
    FluidTransportBehaviour.loadFlows(level, pos);
  }

  private BlockState fixPipes (BlockState state) {
    BlockState result = defaultBlockState();
    if (state.hasProperty(WATERLOGGED)) result = result.setValue(WATERLOGGED, state.getValue(WATERLOGGED));
    if (state.hasProperty(FACING)) {
      result = result.setValue(FACING, state.getValue(FACING));
    } else if (state.getBlock() instanceof FluidPipeBlock || state.getBlock() instanceof GlassFluidPipeBlock) {
      Direction.Axis mainAxis = FluidPropagator.getStraightPipeAxis(state);
      if (mainAxis == null) mainAxis = Direction.Axis.Y;
      result = result.setValue(FACING, Direction.get(Direction.AxisDirection.POSITIVE, mainAxis));
      result = result.setValue(WINDOW, AllBlocks.GLASS_FLUID_PIPE.is(state));
    }
    return result;
  }

  @Override
  public ItemRequirement getRequiredItems (BlockState state, @Nullable BlockEntity blockEntity) {
    return ItemRequirement.of(BlockRegistry.SUPPORTS.get(metal).getDefaultState(), blockEntity)
      .union(ItemRequirement.of(AllBlocks.FLUID_PIPE.getDefaultState(), blockEntity));
  }

  @Override
  public VoxelShape getShape (BlockState state, BlockGetter reader, BlockPos pos, CollisionContext ctx) {
    return Shapes.block();
  }
}
