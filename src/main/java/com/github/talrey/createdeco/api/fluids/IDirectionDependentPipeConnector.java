package com.github.talrey.createdeco.api.fluids;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public interface IDirectionDependentPipeConnector {
  boolean canConnectOnSide (BlockState state, Direction from);
}
