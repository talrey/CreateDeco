package com.github.talrey.createdeco.connected;

import com.github.talrey.createdeco.blocks.CatwalkBlock;
import com.github.talrey.createdeco.blocks.encased.CatwalkEncasedShaftBlock;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour;
import com.simibubi.create.foundation.block.connected.SimpleCTBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

public class CatwalkCTBehaviour  extends SimpleCTBehaviour {
  public CatwalkCTBehaviour (CTSpriteShiftEntry layerShift) { super (layerShift); }

  @Override
  public boolean connectsTo(BlockState state, BlockState other, BlockAndTintGetter reader, BlockPos pos, BlockPos otherPos, Direction face) {
    return (face.getAxis().isVertical()
      && compareMaterials(state, other)
    );
  }

  public boolean compareMaterials (BlockState one, BlockState two) {
    String mate;
    switch (one.getBlock()) {
      case CatwalkBlock cw1:
        mate = cw1.metal;
        break;
      case CatwalkEncasedShaftBlock ecw1:
        mate = ecw1.metal;
        break;
      default:
        return false;
    }
    switch (two.getBlock()) {
      case CatwalkBlock cw2:
        return mate.equals(cw2.metal);
      case CatwalkEncasedShaftBlock ecw2:
        return mate.equals(ecw2.metal);
      default:
        return false;
    }
  }

  public Supplier<ConnectedTextureBehaviour> getSupplier () {
    return () -> this;
  }
}
