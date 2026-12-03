package com.github.talrey.createdeco.connected;

import com.github.talrey.createdeco.blocks.CatwalkBlock;
import com.github.talrey.createdeco.blocks.encased.CatwalkEncasedGlassPipeBlock;
import com.github.talrey.createdeco.blocks.encased.CatwalkEncasedPipeBlock;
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

  private String getMetal (BlockState state) {
    String mate;
    switch (state.getBlock()) {
      case CatwalkBlock cw1:
        mate = cw1.metal;
        break;
      case CatwalkEncasedShaftBlock ecw1:
        mate = ecw1.metal;
        break;
      case CatwalkEncasedPipeBlock ecw1:
        mate = ecw1.metal;
        break;
      case CatwalkEncasedGlassPipeBlock ecw1:
        mate = ecw1.metal;
        break;
      default:
        return null;
    }
    return mate;
  }

  public boolean compareMaterials (BlockState one, BlockState two) {
    String mate = getMetal(one);
    return mate != null && mate.equals(getMetal(two));
  }

  public Supplier<ConnectedTextureBehaviour> getSupplier () {
    return () -> this;
  }
}
