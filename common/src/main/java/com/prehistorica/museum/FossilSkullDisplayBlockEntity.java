package com.prehistorica.museum;

import com.prehistorica.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class FossilSkullDisplayBlockEntity extends AbstractExhibitBlockEntity {
    public FossilSkullDisplayBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FOSSIL_SKULL_DISPLAY.get(), pos, state);
    }
}
