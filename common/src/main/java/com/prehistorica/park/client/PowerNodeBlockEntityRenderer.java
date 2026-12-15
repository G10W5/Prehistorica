package com.prehistorica.park.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistorica.Prehistorica;
import com.prehistorica.item.ElectricWireSpoolItem;
import com.prehistorica.park.AbstractPowerNodeBlockEntity;
import com.prehistorica.park.AbstractPowerNodeBlockEntity.GridSource;
import com.prehistorica.park.ElectricFencePoleBlock;
import com.prehistorica.park.ElectricFencePoleBlockEntity;
import com.prehistorica.park.client.PowerNodeRenderState.WireDraw;
import com.prehistorica.registry.ModDataComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Renders 3D multi-strand electric fence wires, sagging generator/breaker feeder cables,
 * energized cyan glow sheaths, and live translucent Electric Wire Spool preview spans!
 */
public class PowerNodeBlockEntityRenderer<T extends AbstractPowerNodeBlockEntity> implements BlockEntityRenderer<T, PowerNodeRenderState> {
    private static final Identifier WIRE_TEX = Prehistorica.id("textures/entity/electric_wire.png");
    private static final int FULL_BRIGHT_LIGHT = 15728880; // 0xF000F0

    public PowerNodeBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public PowerNodeRenderState createRenderState() {
        return new PowerNodeRenderState();
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    @Override
    public void extractRenderState(
            T be,
            PowerNodeRenderState state,
            float partialTick,
            Vec3 cameraPos,
            @Nullable ModelFeatureRenderer.CrumblingOverlay crumbling
    ) {
        BlockEntityRenderState.extractBase(be, state, crumbling);
        state.wires.clear();

        Level level = be.getLevel();
        if (level == null) {
            return;
        }
        state.gameTime = level.getGameTime() + partialTick;
        BlockPos origin = be.getBlockPos();

        // 1. Permanent wired spans (render canonical edge once when origin < otherPos)
        for (BlockPos otherPos : be.getConnections()) {
            if (origin.asLong() >= otherPos.asLong()) {
                continue;
            }
            if (!(level.getBlockEntity(otherPos) instanceof AbstractPowerNodeBlockEntity other)) {
                continue;
            }
            double dx = otherPos.getX() - origin.getX();
            double dy = otherPos.getY() - origin.getY();
            double dz = otherPos.getZ() - origin.getZ();
            boolean powered = be.isGridPowered() || other.isGridPowered();

            if (be instanceof ElectricFencePoleBlockEntity poleA && other instanceof ElectricFencePoleBlockEntity poleB) {
                int sharedH = Math.max(1, Math.min(poleA.getPoleHeight(), poleB.getPoleHeight()));
                int strands = sharedH * 2 - 1;
                for (int s = 0; s < strands; s++) {
                    double yOff = 0.375 + s * 0.5;
                    Vec3 p0 = new Vec3(0.5, yOff, 0.5);
                    Vec3 p1 = new Vec3(dx + 0.5, dy + yOff, dz + 0.5);
                    if (powered) {
                        state.wires.add(new WireDraw(p0, p1, 0.022f, 0xFF56EEFF, 0.0f, 1, false, true));
                        state.wires.add(new WireDraw(p0, p1, 0.044f, 0x5542DCFF, 0.0f, 1, true, true));
                    } else {
                        state.wires.add(new WireDraw(p0, p1, 0.020f, 0xFF383E47, 0.0f, 1, false, false));
                    }
                }
            } else {
                Vec3 p0 = be.getTerminalOffset();
                Vec3 p1 = other.getTerminalOffset().add(dx, dy, dz);
                float sag = (float) Math.min(0.45, p0.distanceTo(p1) * 0.045);
                if (powered) {
                    GridSource src = be.isGridPowered() ? be.getGridSource() : other.getGridSource();
                    int coreCol = src == GridSource.SOLAR ? 0xFF5CEBFF : 0xFF42DCFF;
                    state.wires.add(new WireDraw(p0, p1, 0.028f, coreCol, sag, 6, false, true));
                    state.wires.add(new WireDraw(p0, p1, 0.052f, 0x4C4CE8FF, sag, 6, true, true));
                } else {
                    state.wires.add(new WireDraw(p0, p1, 0.026f, 0xFF2B3038, sag, 6, false, false));
                }
            }
        }

        // 2. Live translucent wire preview while player holds an anchored Electric Wire Spool
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        ItemStack held = findAnchoredSpool(player, origin);
        if (held.isEmpty()) {
            return;
        }

        HitResult hr = Minecraft.getInstance().hitResult;
        if (hr instanceof BlockHitResult bhr && hr.getType() == HitResult.Type.BLOCK) {
            BlockPos raw = bhr.getBlockPos();
            BlockPos target = level.getBlockState(raw).getBlock() instanceof ElectricFencePoleBlock
                    ? ElectricFencePoleBlock.findBasePos(level, raw)
                    : raw;
            if (!target.equals(origin) && level.getBlockEntity(target) instanceof AbstractPowerNodeBlockEntity targetNode) {
                double dist = Math.sqrt(origin.distSqr(target));
                boolean valid = dist <= AbstractPowerNodeBlockEntity.MAX_WIRE_RANGE && !be.isConnectedTo(target);
                int col = valid ? 0x9C4CEEFF : 0xAAFF4848;
                double dx = target.getX() - origin.getX();
                double dy = target.getY() - origin.getY();
                double dz = target.getZ() - origin.getZ();

                if (be instanceof ElectricFencePoleBlockEntity poleA && targetNode instanceof ElectricFencePoleBlockEntity poleB) {
                    int sharedH = Math.max(1, Math.min(poleA.getPoleHeight(), poleB.getPoleHeight()));
                    int strands = sharedH * 2 - 1;
                    for (int s = 0; s < strands; s++) {
                        double yOff = 0.375 + s * 0.5;
                        state.wires.add(new WireDraw(
                                new Vec3(0.5, yOff, 0.5),
                                new Vec3(dx + 0.5, dy + yOff, dz + 0.5),
                                0.032f, col, 0.0f, 1, true, true));
                    }
                } else {
                    Vec3 p0 = be.getTerminalOffset();
                    Vec3 p1 = targetNode.getTerminalOffset().add(dx, dy, dz);
                    float sag = (float) Math.min(0.45, p0.distanceTo(p1) * 0.045);
                    state.wires.add(new WireDraw(p0, p1, 0.036f, col, sag, 6, true, true));
                }
                return;
            }
            Vec3 eye = player.getEyePosition(partialTick);
            Vec3 hitWorld = hr.getLocation();
            Vec3 diff = hitWorld.subtract(eye);
            if (diff.length() > 6.0) {
                hitWorld = eye.add(diff.normalize().scale(6.0));
            }
            emitFreePreview(be, state, origin, hitWorld);
        } else {
            Vec3 aimWorld = player.getEyePosition(partialTick).add(player.getViewVector(partialTick).scale(4.5));
            emitFreePreview(be, state, origin, aimWorld);
        }
    }

    private static ItemStack findAnchoredSpool(LocalPlayer player, BlockPos origin) {
        ItemStack main = player.getMainHandItem();
        if (main.getItem() instanceof ElectricWireSpoolItem && origin.equals(main.get(ModDataComponents.WIRE_ANCHOR.get()))) {
            return main;
        }
        ItemStack off = player.getOffhandItem();
        if (off.getItem() instanceof ElectricWireSpoolItem && origin.equals(off.get(ModDataComponents.WIRE_ANCHOR.get()))) {
            return off;
        }
        return ItemStack.EMPTY;
    }

    private static void emitFreePreview(AbstractPowerNodeBlockEntity be, PowerNodeRenderState state, BlockPos origin, Vec3 aimWorld) {
        Vec3 endLocal = aimWorld.subtract(origin.getX(), origin.getY(), origin.getZ());
        double dist = Math.sqrt(origin.distToCenterSqr(aimWorld));
        int col = dist <= AbstractPowerNodeBlockEntity.MAX_WIRE_RANGE ? 0x884CEEFF : 0x99FF4848;
        if (be instanceof ElectricFencePoleBlockEntity) {
            for (int s = 0; s < 3; s++) {
                double yOff = 0.875 + s * 0.5;
                state.wires.add(new WireDraw(
                        new Vec3(0.5, yOff, 0.5),
                        endLocal.add(0.0, (s - 1) * 0.5, 0.0),
                        0.028f, col, 0.0f, 1, true, true));
            }
        } else {
            Vec3 p0 = be.getTerminalOffset();
            float sag = (float) Math.min(0.35, p0.distanceTo(endLocal) * 0.04);
            state.wires.add(new WireDraw(p0, endLocal, 0.034f, col, sag, 5, true, true));
        }
    }

    @Override
    public void submit(
            PowerNodeRenderState state,
            PoseStack poseStack,
            SubmitNodeCollector collector,
            CameraRenderState camera
    ) {
        if (state.wires.isEmpty()) {
            return;
        }
        List<WireDraw> solid = new ArrayList<>();
        List<WireDraw> translucent = new ArrayList<>();
        for (WireDraw w : state.wires) {
            if (w.translucent()) {
                translucent.add(w);
            } else {
                solid.add(w);
            }
        }
        if (!solid.isEmpty()) {
            collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WIRE_TEX),
                    (pose, consumer) -> renderWireBatch(pose, consumer, solid, state.lightCoords));
        }
        if (!translucent.isEmpty()) {
            collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(WIRE_TEX),
                    (pose, consumer) -> renderWireBatch(pose, consumer, translucent, state.lightCoords));
        }
    }

    private static void renderWireBatch(PoseStack.Pose pose, VertexConsumer consumer, List<WireDraw> batch, int blockLight) {
        for (WireDraw wire : batch) {
            int light = wire.fullBright() ? FULL_BRIGHT_LIGHT : blockLight;
            int segs = Math.max(1, wire.segments());
            Vec3 prev = sampleWire(wire, 0.0f);
            for (int i = 1; i <= segs; i++) {
                float t = (float) i / segs;
                Vec3 next = sampleWire(wire, t);
                emitPrism(pose, consumer, prev, next, wire.radius(), wire.argb(), light);
                prev = next;
            }
        }
    }

    private static Vec3 sampleWire(WireDraw wire, float t) {
        double x = Mth.lerp(t, wire.start().x, wire.end().x);
        double y = Mth.lerp(t, wire.start().y, wire.end().y) - wire.sag() * 4.0f * t * (1.0f - t);
        double z = Mth.lerp(t, wire.start().z, wire.end().z);
        return new Vec3(x, y, z);
    }

    private static void emitPrism(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            Vec3 a,
            Vec3 b,
            float radius,
            int argb,
            int light
    ) {
        Vec3 d = b.subtract(a);
        if (d.lengthSqr() < 1e-6) {
            return;
        }
        Vec3 dn = d.normalize();
        Vec3 refUp = Math.abs(dn.y) > 0.96 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
        Vec3 sDir = dn.cross(refUp).normalize();
        Vec3 pDir = sDir.cross(dn).normalize();
        Vec3 side = sDir.scale(radius);
        Vec3 perp = pDir.scale(radius);

        Vec3 c0 = side.add(perp);
        Vec3 c1 = side.scale(-1.0).add(perp);
        Vec3 c2 = side.scale(-1.0).subtract(perp);
        Vec3 c3 = side.subtract(perp);

        emitQuad(pose, consumer, a.add(c0), b.add(c0), b.add(c1), a.add(c1), pDir, argb, light);
        emitQuad(pose, consumer, a.add(c1), b.add(c1), b.add(c2), a.add(c2), sDir.scale(-1.0), argb, light);
        emitQuad(pose, consumer, a.add(c2), b.add(c2), b.add(c3), a.add(c3), pDir.scale(-1.0), argb, light);
        emitQuad(pose, consumer, a.add(c3), b.add(c3), b.add(c0), a.add(c0), sDir, argb, light);
    }

    private static void emitQuad(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            Vec3 v0,
            Vec3 v1,
            Vec3 v2,
            Vec3 v3,
            Vec3 normal,
            int argb,
            int light
    ) {
        float nx = (float) normal.x;
        float ny = (float) normal.y;
        float nz = (float) normal.z;
        putVertex(pose, consumer, v0, 0.0f, 0.0f, nx, ny, nz, argb, light);
        putVertex(pose, consumer, v1, 1.0f, 0.0f, nx, ny, nz, argb, light);
        putVertex(pose, consumer, v2, 1.0f, 1.0f, nx, ny, nz, argb, light);
        putVertex(pose, consumer, v3, 0.0f, 1.0f, nx, ny, nz, argb, light);
    }

    private static void putVertex(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            Vec3 pos,
            float u,
            float v,
            float nx,
            float ny,
            float nz,
            int argb,
            int light
    ) {
        consumer.addVertex(pose, (float) pos.x, (float) pos.y, (float) pos.z)
                .setColor(argb)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, nx, ny, nz);
    }
}
