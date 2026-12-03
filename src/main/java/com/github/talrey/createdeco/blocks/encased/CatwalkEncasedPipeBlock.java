package com.github.talrey.createdeco.blocks.encased;

import com.github.talrey.createdeco.BlockRegistry;
import com.github.talrey.createdeco.api.fluids.IDirectionDependentPipeConnector;
import com.github.talrey.createdeco.api.fluids.PartiallyEncasedPipeBlockEntity;
import com.github.talrey.createdeco.blocks.CatwalkBlock;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.schematic.requirement.SpecialBlockItemRequirement;
import com.simibubi.create.content.decoration.encasing.EncasedBlock;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.fluids.FluidPropagator;
import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import com.simibubi.create.content.fluids.pipes.EncasedPipeBlock;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlock;
import com.simibubi.create.content.fluids.pipes.GlassFluidPipeBlock;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class CatwalkEncasedPipeBlock extends FluidPipeBlock
  implements EncasedBlock, SpecialBlockItemRequirement,
  IDirectionDependentPipeConnector {

  public final String metal;

  public CatwalkEncasedPipeBlock (Properties properties, String metal) {
    super(properties);
    this.metal = metal;
  }

  @Override
  public boolean canConnectOnSide (BlockState state, Direction from) {
    return from != Direction.UP;
  }

  @Override
  protected ItemInteractionResult useItemOn (
    ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
    InteractionHand hand, BlockHitResult hitResult
  ) {
    return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
  }

  @Override
  public InteractionResult onWrenched (BlockState state, UseOnContext context) {
    Level world = context.getLevel();
    BlockPos pos = context.getClickedPos();
    Direction clickedFace = context.getClickedFace();

    Direction.Axis axis = FluidPropagator.getStraightPipeAxis(state);
    if (axis == null || axis.isVertical()) { // it should never be vertical, but sanity check that
      Vec3 clickLocation = context.getClickLocation()
        .subtract(pos.getX(), pos.getY(), pos.getZ());
      double closest = Float.MAX_VALUE;
      Direction argClosest = Direction.NORTH;
      for (Direction direction : Iterate.horizontalDirections) {
        if (clickedFace.getAxis() == direction.getAxis())
          continue;
        Vec3 centerOf = Vec3.atCenterOf(direction.getNormal());
        double distance = centerOf.distanceToSqr(clickLocation);
        if (distance < closest) {
          closest = distance;
          argClosest = direction;
        }
      }
      axis = argClosest.getAxis();
    }

    if (clickedFace.getAxis() == axis)
      return InteractionResult.PASS;
    if (!world.isClientSide) {
      withBlockEntityDo(world, pos, fpte -> fpte.getBehaviour(FluidTransportBehaviour.TYPE).interfaces.values()
        .stream()
        .filter(pc -> pc != null && pc.hasFlow())
        .findAny()
        .ifPresent($ -> AllAdvancements.GLASS_PIPE.awardTo(context.getPlayer())));

      FluidTransportBehaviour.cacheFlows(world, pos);
      world.setBlockAndUpdate(pos, BlockRegistry.CATWALK_GLASS_PIPE_ENCASING.get(metal).getDefaultState()
        .setValue(GlassFluidPipeBlock.AXIS, axis)
        .setValue(BlockStateProperties.WATERLOGGED, state.getValue(BlockStateProperties.WATERLOGGED)));
      FluidTransportBehaviour.loadFlows(world, pos);
    }
    return InteractionResult.SUCCESS;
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
    level.setBlockAndUpdate(pos,
      super.updateAfterWrenched(AllBlocks.FLUID_PIPE.getDefaultState(), context)
    );
    FluidTransportBehaviour.loadFlows(level, pos);
    IWrenchable.playRemoveSound(level, pos);
    return InteractionResult.SUCCESS;
  }

  @Override
  public Block getCasing() {
    return BlockRegistry.CATWALKS.get(metal).get();
  }

  // overridden because FluidPipeBlocks are [Encaseable] and this block is not
  @Override
  public ItemInteractionResult tryEncase (
    BlockState state, Level level, BlockPos pos, ItemStack heldItem,
    Player player, InteractionHand hand, BlockHitResult ray
  ) {
    return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
  }

  @Override
  public void handleEncasing (
    BlockState state, Level level, BlockPos pos, ItemStack heldItem,
    Player player, InteractionHand hand, BlockHitResult ray
  ) {
    FluidTransportBehaviour.cacheFlows(level, pos);
    level.setBlockAndUpdate(pos, updateBlockState(state, level, pos));
    level.playSound(null, pos, SoundEvents.NETHERITE_BLOCK_HIT, SoundSource.BLOCKS, 0.5f, 1.25f);
    if (!level.isClientSide && !player.isCreative()) {
      ItemStack stack = player.getItemInHand(hand);
      stack.shrink(1);
      if (stack.isEmpty()) player.setItemInHand(hand, ItemStack.EMPTY);
    }
    FluidTransportBehaviour.loadFlows(level, pos);
  }

  @Override
  public BlockState updateShape (
    BlockState state, Direction direction, BlockState neighborState, LevelAccessor level,
    BlockPos pos, BlockPos neighborPos
  ) {
    state = super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    return updateBlockState(state, level, pos);
  }

  public BlockState updateBlockState (
    BlockState oldState, BlockAndTintGetter level, BlockPos pos
  ) {
    BlockState newState;
    if (FluidPipeBlock.isPipe(oldState)) {
      newState = EncasedPipeBlock.transferSixWayProperties(
        AllBlocks.FLUID_PIPE.get().updateBlockState(
          oldState.setValue(UP, false), Direction.NORTH, Direction.UP, level, pos
        ), defaultBlockState()
      );
    } else newState = super.updateBlockState(
      defaultBlockState().setValue(UP, false), Direction.NORTH, Direction.UP, level, pos
    );
    // Safety Checks
    newState = newState.setValue(UP, false);
    int sides = 0;
    Direction found = null;
    for (Direction d : Iterate.directions) {
      if (isOpenAt(newState, d)) {
        sides++;
        found = d;
      }
    }
    if (sides == 0) newState = newState.setValue(NORTH, true).setValue(SOUTH, true);
    if (sides == 1) {
      if (found == Direction.DOWN) {
        newState = newState.setValue(NORTH, true);
      } else newState = newState.setValue(PROPERTY_BY_DIRECTION.get(found.getOpposite()), true);
    }
    return newState;
  }

  @Override
  public ItemRequirement getRequiredItems (BlockState state, @Nullable BlockEntity blockEntity) {
    return ItemRequirement.of(BlockRegistry.CATWALKS.get(metal).getDefaultState(), blockEntity)
      .union(ItemRequirement.of(AllBlocks.FLUID_PIPE.getDefaultState(), blockEntity));
  }

  @Override
  public BlockEntityType<? extends PartiallyEncasedPipeBlockEntity> getBlockEntityType () {
    return BlockRegistry.DECO_PIPE_BE.get();
  }

  @Override
  protected VoxelShape getShape (
    BlockState state, BlockGetter level, BlockPos pos, CollisionContext context
  ) {
    return Shapes.or(super.getShape(state, level, pos, context), CatwalkBlock.VOXEL_TOP);
  }
}
