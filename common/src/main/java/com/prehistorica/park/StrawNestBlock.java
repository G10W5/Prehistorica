package com.prehistorica.park;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 3D woven prehistoric dinosaur straw nest.
 * Placing an Incubated Dinosaur Egg into this nest centers it neatly in the bowl
 * and doubles its hatching speed (5 seconds instead of 10)!
 */
public class StrawNestBlock extends Block {
    public static final MapCodec<StrawNestBlock> CODEC = simpleCodec(StrawNestBlock::new);
    private static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 6.0, 15.0);
    private static final VoxelShape COLLISION = Block.box(2.0, 0.0, 2.0, 14.0, 2.5, 14.0);

    public StrawNestBlock(Properties properties) {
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

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return COLLISION;
    }
}
