package com.prehistorica.park;

import com.prehistorica.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * BlockEntity owned by the BASE block of Wooden and Metal Utility Power Relay Poles.
 * Bridges power between Generators, Breakers, and distant Fence Poles up to 24 blocks per span.
 */
public class PowerRelayPoleBlockEntity extends AbstractPowerNodeBlockEntity {
    private int poleHeight = PowerRelayPoleBlock.DEFAULT_HEIGHT;

    public PowerRelayPoleBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.POWER_RELAY_POLE.get(), pos, state);
    }

    @Override
    public NodeKind nodeKind() {
        return NodeKind.RELAY_POLE;
    }

    @Override
    public Vec3 getTerminalOffset() {
        return new Vec3(0.5, poleHeight - 0.12, 0.5);
    }

    @Override
    public int getPoleHeight() {
        return poleHeight;
    }

    public void setPoleHeight(int height) {
        int clamped = Math.clamp(height, 1, PowerRelayPoleBlock.ABS_MAX_HEIGHT);
        if (this.poleHeight != clamped) {
            this.poleHeight = clamped;
            syncToClients();
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("PoleHeight", poleHeight);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        poleHeight = Math.clamp(input.getIntOr("PoleHeight", PowerRelayPoleBlock.DEFAULT_HEIGHT), 1, PowerRelayPoleBlock.ABS_MAX_HEIGHT);
    }
}
