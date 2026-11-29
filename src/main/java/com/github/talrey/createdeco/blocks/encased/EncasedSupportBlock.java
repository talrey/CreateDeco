package com.github.talrey.createdeco.blocks.encased;

import com.github.talrey.createdeco.BlockRegistry;
import com.github.talrey.createdeco.blocks.SupportBlock;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.schematic.requirement.SpecialBlockItemRequirement;
import com.simibubi.create.content.decoration.encasing.EncasedBlock;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.kinetics.base.DirectionalAxisKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.ShaftBlock;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.block.ProperWaterloggedBlock;
import net.createmod.catnip.placement.IPlacementHelper;
import net.createmod.catnip.placement.PlacementHelpers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class EncasedSupportBlock extends DirectionalAxisKineticBlock
  implements IBE<KineticBlockEntity>, ProperWaterloggedBlock,
  IWrenchable, SpecialBlockItemRequirement, EncasedBlock {

  private final String metal;

  public EncasedSupportBlock(Properties properties, String metal) {
    super(properties);
    this.metal = metal;
    this.registerDefaultState(this.defaultBlockState()
      .setValue(WATERLOGGED, false));
  }

  @Override
  protected void createBlockStateDefinition (StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(WATERLOGGED);
    super.createBlockStateDefinition(builder);
  }

  @Override
  public BlockState getStateForPlacement (BlockPlaceContext ctx) {
    FluidState fluid = ctx.getLevel().getFluidState(ctx.getClickedPos());
    return super.getStateForPlacement(ctx)
      .setValue(WATERLOGGED, fluid.is(Fluids.WATER));
  }

  @Override
  public boolean canPlaceLiquid (
    @Nullable Player playerEntity, BlockGetter world, BlockPos pos, BlockState state, Fluid fluid
  ) {
    return !state.getValue(WATERLOGGED) && fluid == Fluids.WATER;
  }

  @Override
  public FluidState getFluidState (BlockState state) {
    return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : Fluids.EMPTY.defaultFluidState();
  }

  @Override
  protected VoxelShape getShape (
    BlockState state, BlockGetter level, BlockPos pos, CollisionContext context
  ) {
    return Shapes.block();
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
  public ItemRequirement getRequiredItems (BlockState state, @Nullable BlockEntity blockEntity) {
    return ItemRequirement.of(BlockRegistry.SUPPORTS.get(metal).getDefaultState(), blockEntity)
      .union(ItemRequirement.of(AllBlocks.SHAFT.getDefaultState(), blockEntity));
  }

  @Override
  public Class<KineticBlockEntity> getBlockEntityClass () {
    return KineticBlockEntity.class;
  }

  @Override
  public BlockEntityType<? extends KineticBlockEntity> getBlockEntityType () {
    return BlockRegistry.ENCASED_DECO_BE.get();
  }

  @Override
  public Direction.Axis getRotationAxis (BlockState state) {
    return state.getValue(FACING).getAxis();
  }

  @Override
  public Block getCasing () {
    return BlockRegistry.SUPPORTS.get(metal).get();
  }

  @Override
  public void handleEncasing (
    BlockState state, Level level, BlockPos pos, ItemStack heldItem,
    Player player, InteractionHand hand, BlockHitResult ray
  ) {
    Direction face;
    if (state.hasProperty(FACING)) {
      face = state.getValue(FACING);
    }
    else if (state.hasProperty(BlockStateProperties.AXIS)) {
      face = Direction.fromAxisAndDirection(state.getValue(BlockStateProperties.AXIS), Direction.AxisDirection.POSITIVE);
    }
    else face = ray.getDirection();
    KineticBlockEntity.switchToBlockState(level, pos,
      BlockRegistry.SUPPORT_ENCASING.get(metal).getDefaultState()
        .setValue(WATERLOGGED, state.getValue(WATERLOGGED))
        .setValue(FACING, face)
    );
    level.playSound(null, pos, SoundEvents.NETHERITE_BLOCK_HIT, SoundSource.BLOCKS, 0.5f, 1.25f);
    if (!level.isClientSide && !player.isCreative()) {
      ItemStack stack = player.getItemInHand(hand);
      stack.shrink(1);
      if (stack.isEmpty()) player.setItemInHand(hand, ItemStack.EMPTY);
    }
  }
}
