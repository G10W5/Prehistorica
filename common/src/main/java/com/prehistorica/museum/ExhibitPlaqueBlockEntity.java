package com.prehistorica.museum;

import com.prehistorica.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class ExhibitPlaqueBlockEntity extends AbstractExhibitBlockEntity {
    public ExhibitPlaqueBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.EXHIBIT_PLAQUE.get(), pos, state);
    }
}
