package com.prehistorica.flora;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Floating Cretaceous flowering aquatic plant (Archaefructus) for enclosure ponds & rivers.
 * Place directly onto water surfaces via PlaceOnWaterBlockItem; supports walking & bonemeal spreading.
 */
public class PrehistoricWaterPlantBlock extends VegetationBlock implements BonemealableBlock {
    public static final MapCodec<PrehistoricWaterPlantBlock> CODEC = simpleCodec(PrehistoricWaterPlantBlock::new);
    private static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 2.5, 15.0);

    public PrehistoricWaterPlantBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends VegetationBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        FluidState fluidBelow = level.getFluidState(pos);
        FluidState fluidAt = level.getFluidState(pos.above());
        return (fluidBelow.getType() == Fluids.WATER || state.getBlock() instanceof IceBlock)
                && fluidAt.getType() == Fluids.EMPTY;
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        int placed = 0;
        for (int tries = 0; tries < 12 && placed < 3; tries++) {
            BlockPos target = pos.offset(random.nextInt(5) - 2, 0, random.nextInt(5) - 2);
            if (level.isEmptyBlock(target) && mayPlaceOn(level.getBlockState(target.below()), level, target.below())) {
                level.setBlock(target, this.defaultBlockState(), Block.UPDATE_ALL);
                placed++;
            }
        }
    }
}
