package com.prehistorica.museum;

import com.prehistorica.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class MuseumPedestalBlockEntity extends AbstractExhibitBlockEntity {
    public MuseumPedestalBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MUSEUM_PEDESTAL.get(), pos, state);
    }
}
