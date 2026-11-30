package com.prehistorica.flora;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;

public class PrehistoricLeavesBlock extends LeavesBlock {
    public static final MapCodec<PrehistoricLeavesBlock> CODEC = simpleCodec(PrehistoricLeavesBlock::new);

    public PrehistoricLeavesBlock(Properties properties) {
        super(0.02f, properties);
    }

    @Override
    public MapCodec<? extends LeavesBlock> codec() {
        return CODEC;
    }

    @Override
    protected void spawnFallingLeavesParticle(Level level, BlockPos pos, RandomSource random) {
        double x = pos.getX() + random.nextDouble();
        double y = pos.getY() - 0.05;
        double z = pos.getZ() + random.nextDouble();
        level.addParticle(new BlockParticleOption(ParticleTypes.FALLING_DUST, this.defaultBlockState()), x, y, z, 0.0, 0.0, 0.0);
    }
}
