package com.prehistorica.park;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Shared BlockEntity base for all Prehistorica high-voltage park network nodes:
 * Electric Fence Poles, Gate Fillers, Power Relay Poles, Solar/Coal Generators, and Power Breaker Boxes.
 * Maintains bidirectional wire connections, client sync packets, and clean removal cleanup.
 */
public abstract class AbstractPowerNodeBlockEntity extends BlockEntity {
    public static final double MAX_WIRE_RANGE = 14.0;
    public static final double MAX_RELAY_RANGE = 24.0;

    public enum NodeKind {
        POLE, BREAKER, SOLAR_GEN, COAL_GEN, RELAY_POLE
    }

    public enum GridSource implements StringRepresentable {
        OFF(0, "off"),
        SOLAR(1, "solar"),
        COAL(2, "coal"),
        REDSTONE(3, "redstone");

        private final int id;
        private final String serialized;

        GridSource(int id, String serialized) {
            this.id = id;
            this.serialized = serialized;
        }

        public int id() {
            return id;
        }

        @Override
        public String getSerializedName() {
            return serialized;
        }

        public static GridSource byId(int id) {
            for (GridSource s : values()) {
                if (s.id == id) {
                    return s;
                }
            }
            return OFF;
        }
    }

    protected final Set<BlockPos> connections = new LinkedHashSet<>();
    protected boolean gridPowered = false;
    protected GridSource gridSource = GridSource.OFF;

    protected AbstractPowerNodeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public abstract NodeKind nodeKind();

    /** Local offset inside the block [0..1] where single feeder cables attach. */
    public Vec3 getTerminalOffset() {
        return new Vec3(0.5, 0.85, 0.5);
    }

    /** Height in blocks for poles (default 1 for generators/breakers). */
    public int getPoleHeight() {
        return 1;
    }

    public static double maxRangeBetween(AbstractPowerNodeBlockEntity a, AbstractPowerNodeBlockEntity b) {
        if ((a != null && a.nodeKind() == NodeKind.RELAY_POLE) || (b != null && b.nodeKind() == NodeKind.RELAY_POLE)) {
            return MAX_RELAY_RANGE;
        }
        return MAX_WIRE_RANGE;
    }

    public static BlockPos resolveNodePos(Level level, BlockPos raw) {
        if (level == null || raw == null) {
            return raw;
        }
        Block block = level.getBlockState(raw).getBlock();
        if (block instanceof ElectricFencePoleBlock) {
            return ElectricFencePoleBlock.findBasePos(level, raw);
        }
        if (block instanceof PowerRelayPoleBlock) {
            return PowerRelayPoleBlock.findBasePos(level, raw);
        }
        return raw;
    }

    public Set<BlockPos> getConnections() {
        return Collections.unmodifiableSet(connections);
    }

    public boolean isGridPowered() {
        return gridPowered;
    }

    public GridSource getGridSource() {
        return gridSource;
    }

    public void setGridState(boolean powered, GridSource source) {
        boolean changed = (this.gridPowered != powered) || (this.gridSource != source);
        this.gridPowered = powered;
        this.gridSource = powered ? source : GridSource.OFF;
        if (changed) {
            syncToClients();
        }
    }

    public boolean isConnectedTo(BlockPos other) {
        return connections.contains(other);
    }

    public boolean connectTo(BlockPos otherPos) {
        if (level == null || otherPos.equals(this.worldPosition)) {
            return false;
        }
        if (!(level.getBlockEntity(otherPos) instanceof AbstractPowerNodeBlockEntity other)) {
            return false;
        }
        double maxRange = maxRangeBetween(this, other);
        if (this.worldPosition.distSqr(otherPos) > maxRange * maxRange) {
            return false;
        }
        if (FenceWireRegistry.findObstructingBlock(level, this, other) != null) {
            return false;
        }
        boolean addedA = this.connections.add(otherPos.immutable());
        boolean addedB = other.connections.add(this.worldPosition.immutable());
        if (addedA || addedB) {
            this.syncToClients();
            other.syncToClients();
            if (level instanceof ServerLevel serverLevel) {
                ParkPowerGrid.recompute(serverLevel, this.worldPosition);
            }
            return true;
        }
        return false;
    }

    public int disconnectAll() {
        if (connections.isEmpty()) {
            return 0;
        }
        List<BlockPos> neighbors = new ArrayList<>(connections);
        int count = neighbors.size();
        connections.clear();
        if (level != null) {
            FenceWireRegistry.removeNode(level, this.worldPosition);
            for (BlockPos nPos : neighbors) {
                if (level.getBlockEntity(nPos) instanceof AbstractPowerNodeBlockEntity other) {
                    other.connections.remove(this.worldPosition);
                    other.syncToClients();
                }
            }
            this.syncToClients();
            if (level instanceof ServerLevel serverLevel) {
                for (BlockPos nPos : neighbors) {
                    ParkPowerGrid.recompute(serverLevel, nPos);
                }
                ParkPowerGrid.recompute(serverLevel, this.worldPosition);
            }
        }
        return count;
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level instanceof ServerLevel) {
            disconnectAll();
        }
        super.preRemoveSideEffects(pos, state);
    }

    @Override
    public void setRemoved() {
        if (this.level != null && this.level.isClientSide()) {
            FenceWireRegistry.removeNode(this.level, this.worldPosition);
        }
        super.setRemoved();
    }

    public void syncToClients() {
        setChanged();
        if (level != null && !level.isClientSide()) {
            BlockState st = getBlockState();
            level.sendBlockUpdated(worldPosition, st, st, Block.UPDATE_ALL);
        }
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        int[] packed = new int[connections.size() * 3];
        int i = 0;
        for (BlockPos p : connections) {
            packed[i++] = p.getX();
            packed[i++] = p.getY();
            packed[i++] = p.getZ();
        }
        output.putIntArray("WireConns", packed);
        output.putBoolean("GridPowered", gridPowered);
        output.putInt("GridSource", gridSource.id());
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        connections.clear();
        input.getIntArray("WireConns").ifPresent(arr -> {
            for (int i = 0; i + 2 < arr.length; i += 3) {
                BlockPos target = new BlockPos(arr[i], arr[i + 1], arr[i + 2]);
                if (!target.equals(this.worldPosition)) {
                    connections.add(target);
                }
            }
        });
        gridPowered = input.getBooleanOr("GridPowered", false);
        gridSource = GridSource.byId(input.getIntOr("GridSource", 0));
    }
}
