package com.prehistorica.park;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 3D industrial steel & glowing prehistoric amber enclosure lamp (light level 15).
 */
public class AmberLanternBlock extends Block {
    public static final MapCodec<AmberLanternBlock> CODEC = simpleCodec(AmberLanternBlock::new);
    private static final VoxelShape SHAPE = Block.box(3.5, 0.0, 3.5, 12.5, 16.0, 12.5);

    public AmberLanternBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
