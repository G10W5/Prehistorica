package com.prehistorica.park;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.TransparentBlock;

/**
 * Blast-proof steel-framed Jurassic observation glass for dinosaur viewing galleries.
 */
public class ReinforcedGlassBlock extends TransparentBlock {
    public static final MapCodec<ReinforcedGlassBlock> CODEC = simpleCodec(ReinforcedGlassBlock::new);

    public ReinforcedGlassBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends TransparentBlock> codec() {
        return CODEC;
    }
}
