package com.prehistorica.park;

import com.prehistorica.park.AbstractPowerNodeBlockEntity.GridSource;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

/**
 * Connected-component BFS power solver for Prehistorica's hybrid Park Power Grid:
 *   - Supports Solar Generators (daylight), Coal Generators (fuel), and direct Redstone on poles
 *   - Disabled Power Breaker Boxes cleanly isolate downstream fence grids (stopping power & consumption)
 *   - Automatic Day/Night Hybrid Energy Switching:
 *       When daylight Solar power is active on a connected grid, Coal Generators automatically enter
 *       STANDBY mode (pausing fuel burn with 0 waste!) and seamlessly resume when the sun goes down or storms!
 */
public final class ParkPowerGrid {
    private ParkPowerGrid() {
    }

    public static void recompute(ServerLevel level, BlockPos seedPos) {
        BlockEntity seedBe = level.getBlockEntity(seedPos);
        if (!(seedBe instanceof AbstractPowerNodeBlockEntity startNode)) {
            return;
        }

        // If starting on an OFF breaker, push OFF to it and let callers recompute its neighbors separately
        if (startNode instanceof PowerBreakerBlockEntity breaker && !breaker.isBreakerOn()) {
            breaker.applyGridResult(false, GridSource.OFF);
            return;
        }

        Set<BlockPos> visited = new LinkedHashSet<>();
        Queue<BlockPos> queue = new ArrayDeque<>();
        List<AbstractPowerNodeBlockEntity> component = new ArrayList<>();
        List<ElectricFencePoleBlockEntity> poles = new ArrayList<>();
        List<SolarGeneratorBlockEntity> solars = new ArrayList<>();
        List<CoalGeneratorBlockEntity> coals = new ArrayList<>();
        List<PowerBreakerBlockEntity> breakers = new ArrayList<>();
        List<PowerBreakerBlockEntity> offBreakers = new ArrayList<>();
        List<PowerRelayPoleBlockEntity> relays = new ArrayList<>();

        visited.add(seedPos.immutable());
        queue.add(seedPos.immutable());

        boolean hasRedstone = false;

        while (!queue.isEmpty()) {
            BlockPos p = queue.poll();
            if (!(level.getBlockEntity(p) instanceof AbstractPowerNodeBlockEntity node)) {
                continue;
            }
            if (node instanceof PowerBreakerBlockEntity br && !br.isBreakerOn()) {
                offBreakers.add(br);
                continue; // OFF breaker stops traversal!
            }
            component.add(node);

            if (node instanceof ElectricFencePoleBlockEntity pole) {
                poles.add(pole);
                if (pole.hasDirectRedstoneSignal()) {
                    hasRedstone = true;
                }
            } else if (node instanceof SolarGeneratorBlockEntity solar) {
                solars.add(solar);
            } else if (node instanceof CoalGeneratorBlockEntity coal) {
                coals.add(coal);
            } else if (node instanceof PowerBreakerBlockEntity br) {
                breakers.add(br);
            } else if (node instanceof PowerRelayPoleBlockEntity relay) {
                relays.add(relay);
            }

            for (BlockPos next : node.getConnections()) {
                if (visited.add(next.immutable())) {
                    queue.add(next.immutable());
                }
            }
        }

        for (PowerBreakerBlockEntity offBr : offBreakers) {
            offBr.applyGridResult(false, GridSource.OFF);
        }

        boolean hasSolar = false;
        for (SolarGeneratorBlockEntity solar : solars) {
            if (solar.canGenerate()) {
                hasSolar = true;
                break;
            }
        }

        boolean powered = false;
        GridSource source = GridSource.OFF;

        if (hasSolar) {
            powered = true;
            source = GridSource.SOLAR;
            for (CoalGeneratorBlockEntity coal : coals) {
                coal.setConnectedPoleCount(poles.size());
                coal.setStandbyMode(true, false);
            }
        } else if (hasRedstone) {
            powered = true;
            source = GridSource.REDSTONE;
            for (CoalGeneratorBlockEntity coal : coals) {
                coal.setConnectedPoleCount(poles.size());
                coal.setStandbyMode(true, false);
            }
        } else if (poles.isEmpty()) {
            // No connected fence load (or isolated behind OFF breaker) -> keep coal generators idle in standby
            for (CoalGeneratorBlockEntity coal : coals) {
                coal.setConnectedPoleCount(0);
                coal.setStandbyMode(true, false);
            }
        } else {
            // Night/storm/indoor with live pole load -> wake coal backup!
            boolean anyCoalRunning = false;
            for (CoalGeneratorBlockEntity coal : coals) {
                coal.setConnectedPoleCount(poles.size());
                coal.setStandbyMode(false, true);
                if (coal.hasActivePower()) {
                    anyCoalRunning = true;
                }
            }
            if (anyCoalRunning) {
                powered = true;
                source = GridSource.COAL;
            }
        }

        for (AbstractPowerNodeBlockEntity node : component) {
            if (node instanceof ElectricFencePoleBlockEntity pole) {
                pole.applyGridResult(powered, source);
            } else if (node instanceof PowerBreakerBlockEntity br) {
                br.applyGridResult(powered, source);
            } else if (node instanceof CoalGeneratorBlockEntity coal) {
                coal.setGridState(powered, source);
                coal.syncStatusBlockState();
            } else if (node instanceof SolarGeneratorBlockEntity solar) {
                solar.setGridState(powered, source);
            } else if (node instanceof PowerRelayPoleBlockEntity relay) {
                relay.setGridState(powered, source);
            }
        }

        // Update FenceWireRegistry spans for ALL canonical edges touching this component & OFF breakers
        List<AbstractPowerNodeBlockEntity> allNodes = new ArrayList<>(component.size() + offBreakers.size());
        allNodes.addAll(component);
        allNodes.addAll(offBreakers);
        for (AbstractPowerNodeBlockEntity nodeA : allNodes) {
            BlockPos posA = nodeA.getBlockPos();
            boolean aOffBreaker = nodeA instanceof PowerBreakerBlockEntity br && !br.isBreakerOn();
            for (BlockPos posB : nodeA.getConnections()) {
                if (posA.asLong() < posB.asLong()
                        && level.getBlockEntity(posB) instanceof AbstractPowerNodeBlockEntity nodeB) {
                    boolean bOffBreaker = nodeB instanceof PowerBreakerBlockEntity br && !br.isBreakerOn();
                    boolean edgePowered = powered && !aOffBreaker && !bOffBreaker;
                    FenceWireRegistry.registerEdge(level, nodeA, nodeB, edgePowered);
                }
            }
        }
        if (source != AbstractPowerNodeBlockEntity.GridSource.OFF) {
            for (var sp : level.getEntitiesOfClass(net.minecraft.server.level.ServerPlayer.class, new net.minecraft.world.phys.AABB(seedPos).inflate(16.0))) {
                com.prehistorica.advancement.PrehistoricaAdvancements.grant(sp, "hybrid_grid", "powered_grid");
            }
        }
    }

    public static String describeGrid(ServerLevel level, BlockPos seedPos) {
        BlockEntity seedBe = level.getBlockEntity(seedPos);
        if (!(seedBe instanceof AbstractPowerNodeBlockEntity node)) {
            return "No power node found.";
        }
        if (node instanceof PowerBreakerBlockEntity br && !br.isBreakerOn()) {
            return "Grid OFFLINE [Breaker OFF]";
        }
        Set<BlockPos> visited = new LinkedHashSet<>();
        Queue<BlockPos> queue = new ArrayDeque<>();
        visited.add(seedPos.immutable());
        queue.add(seedPos.immutable());
        int poleCount = 0;
        int coalFuel = 0;
        boolean hasCoal = false;
        while (!queue.isEmpty()) {
            BlockPos p = queue.poll();
            if (!(level.getBlockEntity(p) instanceof AbstractPowerNodeBlockEntity n)) {
                continue;
            }
            if (n instanceof PowerBreakerBlockEntity br && !br.isBreakerOn()) {
                continue;
            }
            if (n instanceof ElectricFencePoleBlockEntity) {
                poleCount++;
            } else if (n instanceof CoalGeneratorBlockEntity coal) {
                hasCoal = true;
                coalFuel += coal.getFuelCount();
            }
            for (BlockPos next : n.getConnections()) {
                if (visited.add(next.immutable())) {
                    queue.add(next.immutable());
                }
            }
        }
        String stateStr = node.isGridPowered() ? "ONLINE" : "OFFLINE";
        String srcStr = switch (node.getGridSource()) {
            case SOLAR -> hasCoal ? "Solar · Coal Standby (" + coalFuel + " fuel)" : "Solar";
            case COAL -> "Coal Backup (" + coalFuel + " fuel)";
            case REDSTONE -> "Redstone";
            case OFF -> hasCoal ? "No Power / Out of Fuel" : "Unpowered";
        };
        return "Grid " + stateStr + " [" + srcStr + "] — " + poleCount + " pole(s)";
    }
}
