package com.prehistorica.park;

import com.prehistorica.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Daylight Photovoltaic Solar Generator BlockEntity.
 */
public class SolarGeneratorBlockEntity extends AbstractPowerNodeBlockEntity {
    private int checkCounter = 0;

    public SolarGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SOLAR_GENERATOR.get(), pos, state);
        this.checkCounter = Math.abs(pos.hashCode()) % 10;
    }

    @Override
    public NodeKind nodeKind() {
        return NodeKind.SOLAR_GEN;
    }

    @Override
    public Vec3 getTerminalOffset() {
        return new Vec3(0.5, 0.55, 0.5);
    }

    public boolean canGenerate() {
        if (level == null) {
            return false;
        }
        return level.canSeeSky(worldPosition.above()) && level.isBrightOutside() && !level.isThundering();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SolarGeneratorBlockEntity solar) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        solar.checkCounter++;
        if (solar.checkCounter >= 10) {
            solar.checkCounter = 0;
            boolean active = solar.canGenerate();
            if (state.getBlock() instanceof SolarGeneratorBlock && state.getValue(SolarGeneratorBlock.ACTIVE) != active) {
                serverLevel.setBlock(pos, state.setValue(SolarGeneratorBlock.ACTIVE, active), Block.UPDATE_ALL);
                ParkPowerGrid.recompute(serverLevel, pos);
            } else {
                ParkPowerGrid.recompute(serverLevel, pos);
            }
        }
    }
}
