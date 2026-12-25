package com.prehistorica.park;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Spatial registry of canonical wire spans (Fence Pole <-> Fence Pole and Feeder/Relay lines) used for:
 *   1. Exact 3D diagonal line-segment barrier collision & electric shock in server ticks
 *   2. Smart Dino Fence-Avoiding AI steering back away from live enclosure wires
 *   3. Wire obstruction checks (no wires passing through solid walls/blocks)
 *   4. Block-placement protection (prevents placing solid blocks inside strung wires)
 */
public final class FenceWireRegistry {
    public record WireSegment(
            BlockPos a,
            BlockPos b,
            int heightA,
            int heightB,
            boolean powered,
            boolean fenceSpan,
            Vec3 termA,
            Vec3 termB,
            double sag
    ) {
        public WireSegment(BlockPos a, BlockPos b, int heightA, int heightB, boolean powered) {
            this(a, b, heightA, heightB, powered, true,
                    new Vec3(a.getX() + 0.5, a.getY() + 0.85, a.getZ() + 0.5),
                    new Vec3(b.getX() + 0.5, b.getY() + 0.85, b.getZ() + 0.5),
                    0.0);
        }

        public long canonicalKeyLo() {
            return Math.min(a.asLong(), b.asLong());
        }

        public double maxWireY() {
            if (fenceSpan) {
                int shared = Math.max(1, Math.min(heightA, heightB));
                return Math.max(a.getY(), b.getY()) + (shared - 1) + 0.55;
            }
            return Math.max(termA.y, termB.y) + 0.15;
        }

        public double minWireY() {
            if (fenceSpan) {
                return Math.min(a.getY(), b.getY()) + 0.15;
            }
            return Math.min(termA.y, termB.y) - sag - 0.15;
        }
    }

    public record SegmentHit(double closestX, double closestZ, double t, double distXZ, double normalX, double normalZ) {}

    private static final Map<ResourceKey<Level>, Map<String, WireSegment>> SERVER_LEVELS = new ConcurrentHashMap<>();
    private static final Map<ResourceKey<Level>, Map<String, WireSegment>> CLIENT_LEVELS = new ConcurrentHashMap<>();

    private FenceWireRegistry() {
    }

    private static Map<ResourceKey<Level>, Map<String, WireSegment>> levelsFor(Level level) {
        return level.isClientSide() ? CLIENT_LEVELS : SERVER_LEVELS;
    }

    private static String segKey(BlockPos p1, BlockPos p2) {
        long l1 = p1.asLong();
        long l2 = p2.asLong();
        return l1 <= l2 ? (l1 + ":" + l2) : (l2 + ":" + l1);
    }

    public static void registerOrUpdate(ServerLevel level, BlockPos p1, BlockPos p2, int h1, int h2, boolean powered) {
        Vec3 t1 = new Vec3(p1.getX() + 0.5, p1.getY() + 0.85, p1.getZ() + 0.5);
        Vec3 t2 = new Vec3(p2.getX() + 0.5, p2.getY() + 0.85, p2.getZ() + 0.5);
        registerOrUpdate(level, p1, p2, h1, h2, powered, true, t1, t2, 0.0);
    }

    public static void registerEdge(
            Level level,
            AbstractPowerNodeBlockEntity nodeA,
            AbstractPowerNodeBlockEntity nodeB,
            boolean powered
    ) {
        BlockPos p1 = nodeA.getBlockPos();
        BlockPos p2 = nodeB.getBlockPos();
        boolean fenceSpan = (nodeA instanceof ElectricFencePoleBlockEntity) && (nodeB instanceof ElectricFencePoleBlockEntity);
        Vec3 t1 = Vec3.atLowerCornerOf(p1).add(nodeA.getTerminalOffset());
        Vec3 t2 = Vec3.atLowerCornerOf(p2).add(nodeB.getTerminalOffset());
        double sag = fenceSpan ? 0.0 : Math.min(0.45, t1.distanceTo(t2) * 0.045);
        registerOrUpdate(level, p1, p2, nodeA.getPoleHeight(), nodeB.getPoleHeight(), powered, fenceSpan, t1, t2, sag);
    }

    public static void registerOrUpdate(
            Level level,
            BlockPos p1,
            BlockPos p2,
            int h1,
            int h2,
            boolean powered,
            boolean fenceSpan,
            Vec3 term1,
            Vec3 term2,
            double sag
    ) {
        boolean firstIsA = p1.asLong() <= p2.asLong();
        BlockPos a = firstIsA ? p1.immutable() : p2.immutable();
        BlockPos b = firstIsA ? p2.immutable() : p1.immutable();
        int ha = firstIsA ? h1 : h2;
        int hb = firstIsA ? h2 : h1;
        Vec3 ta = firstIsA ? term1 : term2;
        Vec3 tb = firstIsA ? term2 : term1;
        Map<String, WireSegment> map = levelsFor(level).computeIfAbsent(level.dimension(), k -> new ConcurrentHashMap<>());
        map.put(segKey(a, b), new WireSegment(a, b, ha, hb, powered, fenceSpan, ta, tb, sag));
    }

    public static void syncClientNode(Level level, AbstractPowerNodeBlockEntity node) {
        if (level == null || !level.isClientSide()) {
            return;
        }
        BlockPos pos = node.getBlockPos();
        Set<BlockPos> conns = node.getConnections();
        Map<String, WireSegment> map = levelsFor(level).computeIfAbsent(level.dimension(), k -> new ConcurrentHashMap<>());
        map.entrySet().removeIf(e -> {
            WireSegment seg = e.getValue();
            if (seg.a().equals(pos)) {
                return !conns.contains(seg.b());
            }
            if (seg.b().equals(pos)) {
                return !conns.contains(seg.a());
            }
            return false;
        });
        for (BlockPos otherPos : conns) {
            if (level.getBlockEntity(otherPos) instanceof AbstractPowerNodeBlockEntity other) {
                boolean powered = node.isGridPowered() || other.isGridPowered();
                registerEdge(level, node, other, powered);
            }
        }
    }

    public static void removeNode(Level level, BlockPos pos) {
        if (level == null) {
            return;
        }
        Map<String, WireSegment> map = levelsFor(level).get(level.dimension());
        if (map == null) {
            return;
        }
        map.entrySet().removeIf(e -> e.getValue().a().equals(pos) || e.getValue().b().equals(pos));
    }

    public static List<WireSegment> getNearbySegments(Level level, AABB box) {
        Map<String, WireSegment> map = levelsFor(level).get(level.dimension());
        if (map == null || map.isEmpty()) {
            return List.of();
        }
        List<WireSegment> out = new ArrayList<>();
        for (WireSegment seg : map.values()) {
            if (!seg.fenceSpan()) {
                continue;
            }
            double minX = Math.min(seg.a().getX(), seg.b().getX()) - 0.5;
            double maxX = Math.max(seg.a().getX(), seg.b().getX()) + 1.5;
            double minZ = Math.min(seg.a().getZ(), seg.b().getZ()) - 0.5;
            double maxZ = Math.max(seg.a().getZ(), seg.b().getZ()) + 1.5;
            if (maxX >= box.minX && minX <= box.maxX
                    && maxZ >= box.minZ && minZ <= box.maxZ
                    && seg.maxWireY() >= box.minY && seg.minWireY() <= box.maxY) {
                out.add(seg);
            }
        }
        return out;
    }

    /**
     * Traces all wire strands that would run between nodeA and nodeB and returns the first
     * solid obstructing block position encountered, or null if the path is clear.
     */
    @Nullable
    public static BlockPos findObstructingBlock(
            Level level,
            AbstractPowerNodeBlockEntity nodeA,
            AbstractPowerNodeBlockEntity nodeB
    ) {
        if (level == null || nodeA == null || nodeB == null) {
            return null;
        }
        BlockPos posA = nodeA.getBlockPos();
        BlockPos posB = nodeB.getBlockPos();
        int hA = nodeA.getPoleHeight();
        int hB = nodeB.getPoleHeight();
        boolean fenceSpan = (nodeA instanceof ElectricFencePoleBlockEntity) && (nodeB instanceof ElectricFencePoleBlockEntity);

        if (fenceSpan) {
            int sharedH = Math.max(1, Math.min(hA, hB));
            int strands = sharedH * 2 - 1;
            for (int s = 0; s < strands; s++) {
                double yOff = 0.375 + s * 0.5;
                Vec3 p0 = new Vec3(posA.getX() + 0.5, posA.getY() + yOff, posA.getZ() + 0.5);
                Vec3 p1 = new Vec3(posB.getX() + 0.5, posB.getY() + yOff, posB.getZ() + 0.5);
                boolean allowShallowGroundStep = (s == 0 && strands >= 3);
                BlockPos hit = findObstructionOnStrand(level, p0, p1, 0.0, posA, hA, posB, hB, allowShallowGroundStep);
                if (hit != null) {
                    return hit;
                }
            }
            return null;
        } else {
            Vec3 p0 = Vec3.atLowerCornerOf(posA).add(nodeA.getTerminalOffset());
            Vec3 p1 = Vec3.atLowerCornerOf(posB).add(nodeB.getTerminalOffset());
            double sag = Math.min(0.45, p0.distanceTo(p1) * 0.045);
            return findObstructionOnStrand(level, p0, p1, sag, posA, hA, posB, hB, false);
        }
    }

    @Nullable
    private static BlockPos findObstructionOnStrand(
            Level level,
            Vec3 p0,
            Vec3 p1,
            double sag,
            BlockPos posA,
            int hA,
            BlockPos posB,
            int hB,
            boolean allowShallowGroundStep
    ) {
        double len = p0.distanceTo(p1);
        int steps = Math.max(8, (int) Math.ceil(len / 0.12));
        double stepLen = len / steps;
        double maxAllowedBlocked = allowShallowGroundStep ? 1.85 : 0.55;
        double maxDeepBlocked = 0.55;

        double blockedLen = 0.0;
        double deepBlockedLen = 0.0;
        BlockPos firstHit = null;
        BlockPos firstDeepHit = null;

        for (int i = 1; i < steps; i++) {
            double t = (double) i / steps;
            double x = p0.x + (p1.x - p0.x) * t;
            double y = p0.y + (p1.y - p0.y) * t - sag * 4.0 * t * (1.0 - t);
            double z = p0.z + (p1.z - p0.z) * t;
            BlockPos bp = BlockPos.containing(x, y, z);
            if (isInsideColumn(bp, posA, hA) || isInsideColumn(bp, posB, hB)) {
                continue;
            }
            BlockState bs = level.getBlockState(bp);
            if (bs.isAir() || bs.canBeReplaced()) {
                continue;
            }
            if ((bp.equals(posA.above(hA)) || bp.equals(posB.above(hB))) && bs.getBlock() instanceof AmberLanternBlock) {
                continue;
            }
            VoxelShape shape = bs.getCollisionShape(level, bp);
            if (shape.isEmpty()) {
                continue;
            }
            for (AABB localBox : shape.toAabbs()) {
                double xSize = localBox.getXsize();
                double ySize = localBox.getYsize();
                double zSize = localBox.getZsize();
                boolean isThinWall = Math.min(xSize, zSize) < 0.4 && ySize >= 0.8;

                double insetX = Math.min(0.14, xSize * 0.25);
                double insetZ = Math.min(0.14, zSize * 0.25);
                double insetTop = Math.min(0.18, ySize * 0.25);
                double insetBottom = Math.min(0.08, ySize * 0.20);

                AABB worldBox = localBox.move(bp);
                AABB inner = new AABB(
                        worldBox.minX + insetX,
                        worldBox.minY + insetBottom,
                        worldBox.minZ + insetZ,
                        worldBox.maxX - insetX,
                        worldBox.maxY - insetTop,
                        worldBox.maxZ - insetZ
                );

                if (isThinWall && !allowShallowGroundStep && worldBox.contains(x, y, z)) {
                    return bp;
                }

                if (inner.contains(x, y, z)) {
                    if (firstHit == null) {
                        firstHit = bp;
                    }
                    blockedLen += stepLen;
                    if (allowShallowGroundStep && y < worldBox.maxY - 0.55) {
                        if (firstDeepHit == null) {
                            firstDeepHit = bp;
                        }
                        deepBlockedLen += stepLen;
                        if (deepBlockedLen > maxDeepBlocked) {
                            return firstDeepHit;
                        }
                    }
                    if (blockedLen > maxAllowedBlocked) {
                        return firstHit;
                    }
                    break;
                }
            }
        }
        return null;
    }

    /**
     * Checks if placing placeState at placePos would intersect any active wire span in this level.
     */
    public static boolean isBlockedByWire(Level level, BlockPos placePos, BlockState placeState) {
        if (level == null || placePos == null || placeState == null || placeState.isAir() || placeState.canBeReplaced()) {
            return false;
        }
        VoxelShape shape = placeState.getCollisionShape(level, placePos);
        if (shape.isEmpty()) {
            return false;
        }
        Map<String, WireSegment> map = levelsFor(level).get(level.dimension());
        if (map == null || map.isEmpty()) {
            return false;
        }
        List<AABB> boxes = shape.toAabbs();
        if (boxes.isEmpty()) {
            return false;
        }

        double blockMinX = placePos.getX();
        double blockMaxX = placePos.getX() + 1.0;
        double blockMinY = placePos.getY();
        double blockMaxY = placePos.getY() + 1.0;
        double blockMinZ = placePos.getZ();
        double blockMaxZ = placePos.getZ() + 1.0;

        for (WireSegment seg : map.values()) {
            if (isInsideColumn(placePos, seg.a(), seg.heightA()) || isInsideColumn(placePos, seg.b(), seg.heightB())) {
                continue;
            }
            double minX = Math.min(seg.termA().x, seg.termB().x) - 0.1;
            double maxX = Math.max(seg.termA().x, seg.termB().x) + 0.1;
            double minZ = Math.min(seg.termA().z, seg.termB().z) - 0.1;
            double maxZ = Math.max(seg.termA().z, seg.termB().z) + 0.1;
            if (maxX < blockMinX || minX > blockMaxX || maxZ < blockMinZ || minZ > blockMaxZ) {
                continue;
            }
            if (seg.maxWireY() + 0.1 < blockMinY || seg.minWireY() - 0.1 > blockMaxY) {
                continue;
            }

            if (seg.fenceSpan()) {
                int sharedH = Math.max(1, Math.min(seg.heightA(), seg.heightB()));
                int strands = sharedH * 2 - 1;
                for (int s = 0; s < strands; s++) {
                    double yOff = 0.375 + s * 0.5;
                    Vec3 p0 = new Vec3(seg.a().getX() + 0.5, seg.a().getY() + yOff, seg.a().getZ() + 0.5);
                    Vec3 p1 = new Vec3(seg.b().getX() + 0.5, seg.b().getY() + yOff, seg.b().getZ() + 0.5);
                    if (Math.max(p0.y, p1.y) + 0.1 < blockMinY || Math.min(p0.y, p1.y) - 0.1 > blockMaxY) {
                        continue;
                    }
                    if (strandHitsBoxes(p0, p1, 0.0, placePos, boxes)) {
                        return true;
                    }
                }
            } else {
                if (strandHitsBoxes(seg.termA(), seg.termB(), seg.sag(), placePos, boxes)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean strandHitsBoxes(Vec3 p0, Vec3 p1, double sag, BlockPos placePos, List<AABB> localBoxes) {
        double len = p0.distanceTo(p1);
        int steps = Math.max(8, (int) Math.ceil(len / 0.12));
        for (int i = 1; i < steps; i++) {
            double t = (double) i / steps;
            double x = p0.x + (p1.x - p0.x) * t;
            double y = p0.y + (p1.y - p0.y) * t - sag * 4.0 * t * (1.0 - t);
            double z = p0.z + (p1.z - p0.z) * t;
            for (AABB box : localBoxes) {
                double dx = Math.min(0.12, box.getXsize() * 0.25);
                double dy = Math.min(0.12, box.getYsize() * 0.25);
                double dz = Math.min(0.12, box.getZsize() * 0.25);
                AABB inset = box.move(placePos).deflate(dx, dy, dz);
                if (inset.contains(x, y, z)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isInsideColumn(BlockPos check, BlockPos base, int height) {
        return check.getX() == base.getX()
                && check.getZ() == base.getZ()
                && check.getY() >= base.getY()
                && check.getY() < base.getY() + Math.max(1, height);
    }

    /** Exact XZ point-to-segment projection between pole centers. */
    public static SegmentHit closestPointXZ(double px, double pz, double awayFromX, double awayFromZ, WireSegment seg) {
        double ax = seg.a().getX() + 0.5;
        double az = seg.a().getZ() + 0.5;
        double bx = seg.b().getX() + 0.5;
        double bz = seg.b().getZ() + 0.5;
        double abx = bx - ax;
        double abz = bz - az;
        double lenSq = abx * abx + abz * abz;
        double t = lenSq < 1e-6 ? 0.0 : ((px - ax) * abx + (pz - az) * abz) / lenSq;
        t = Math.max(0.0, Math.min(1.0, t));
        double cx = ax + abx * t;
        double cz = az + abz * t;
        double dx = px - cx;
        double dz = pz - cz;
        double dist = Math.hypot(dx, dz);

        double nx, nz;
        if (dist > 1e-4) {
            nx = dx / dist;
            nz = dz / dist;
        } else {
            // Pick perpendicular normal toward the entity's previous / safe side
            double segLen = Math.max(1e-4, Math.sqrt(lenSq));
            double px1 = -abz / segLen;
            double pz1 = abx / segLen;
            double dot = (awayFromX - cx) * px1 + (awayFromZ - cz) * pz1;
            if (dot < 0) {
                px1 = -px1;
                pz1 = -pz1;
            }
            nx = px1;
            nz = pz1;
        }
        return new SegmentHit(cx, cz, t, dist, nx, nz);
    }
}

