package com.prehistorica.park;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Spatial registry of canonical Electric Fence wire spans (Pole <-> Pole) used for:
 *   1. Exact 3D diagonal line-segment barrier collision & electric shock in server ticks
 *   2. Smart Dino Fence-Avoiding AI steering back away from live enclosure wires
 */
public final class FenceWireRegistry {
    public record WireSegment(BlockPos a, BlockPos b, int heightA, int heightB, boolean powered) {
        public long canonicalKeyLo() {
            return Math.min(a.asLong(), b.asLong());
        }

        public double maxWireY() {
            int shared = Math.max(1, Math.min(heightA, heightB));
            return Math.max(a.getY(), b.getY()) + (shared - 1) + 0.55;
        }

        public double minWireY() {
            return Math.min(a.getY(), b.getY()) + 0.15;
        }
    }

    public record SegmentHit(double closestX, double closestZ, double t, double distXZ, double normalX, double normalZ) {}

    private static final Map<ResourceKey<Level>, Map<String, WireSegment>> LEVELS = new ConcurrentHashMap<>();

    private FenceWireRegistry() {
    }

    private static String segKey(BlockPos p1, BlockPos p2) {
        long l1 = p1.asLong();
        long l2 = p2.asLong();
        return l1 <= l2 ? (l1 + ":" + l2) : (l2 + ":" + l1);
    }

    public static void registerOrUpdate(ServerLevel level, BlockPos p1, BlockPos p2, int h1, int h2, boolean powered) {
        BlockPos a = p1.asLong() <= p2.asLong() ? p1.immutable() : p2.immutable();
        BlockPos b = p1.asLong() <= p2.asLong() ? p2.immutable() : p1.immutable();
        int ha = p1.asLong() <= p2.asLong() ? h1 : h2;
        int hb = p1.asLong() <= p2.asLong() ? h2 : h1;
        Map<String, WireSegment> map = LEVELS.computeIfAbsent(level.dimension(), k -> new ConcurrentHashMap<>());
        map.put(segKey(a, b), new WireSegment(a, b, ha, hb, powered));
    }

    public static void removeNode(ServerLevel level, BlockPos pos) {
        Map<String, WireSegment> map = LEVELS.get(level.dimension());
        if (map == null) {
            return;
        }
        map.entrySet().removeIf(e -> e.getValue().a().equals(pos) || e.getValue().b().equals(pos));
    }

    public static List<WireSegment> getNearbySegments(ServerLevel level, AABB box) {
        Map<String, WireSegment> map = LEVELS.get(level.dimension());
        if (map == null || map.isEmpty()) {
            return List.of();
        }
        List<WireSegment> out = new ArrayList<>();
        for (WireSegment seg : map.values()) {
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
