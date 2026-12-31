package com.prehistorica.museum.client;

import com.geckolib.cache.GeckoLibResources;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.cache.model.GeoQuad;
import com.geckolib.cache.model.GeoVertex;
import com.geckolib.cache.model.cuboid.CuboidGeoBone;
import com.geckolib.cache.model.cuboid.GeoCube;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.prehistorica.Prehistorica;
import com.prehistorica.museum.MuseumPedestalBlock;
import com.prehistorica.museum.MuseumPedestalBlockEntity;
import com.prehistorica.species.Locomotion;
import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Renders an articulated 3D miniature fossil skeleton of any registered species on top of the Museum Pedestal.
 */
public class MuseumPedestalBlockEntityRenderer implements BlockEntityRenderer<MuseumPedestalBlockEntity, ExhibitRenderState> {
    private static final Identifier FOSSIL_TEXTURE = Prehistorica.id("textures/block/fossil_bone_tint.png");
    private static final Identifier BRASS_TEXTURE = Prehistorica.id("textures/block/museum_brass.png");
    private static final Identifier SLATE_STEEL_TEXTURE = Prehistorica.id("textures/block/viewing_railing_steel.png");
    private static final int BONE_ARGB = 0xFFE6DEC8;
    private static final Map<BakedGeoModel, ModelBounds> FULL_MODEL_BOUNDS =
            Collections.synchronizedMap(new WeakHashMap<>());

    public MuseumPedestalBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public ExhibitRenderState createRenderState() {
        return new ExhibitRenderState();
    }

    @Override
    public void extractRenderState(MuseumPedestalBlockEntity be, ExhibitRenderState state, float partialTicks,
                                   Vec3 cameraPos, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPos, breakProgress);
        state.speciesId = be.getSpeciesId();
        state.poseIndex = be.getPoseIndex();
        var bs = be.getBlockState();
        state.facing = bs.hasProperty(MuseumPedestalBlock.FACING) ? bs.getValue(MuseumPedestalBlock.FACING) : Direction.NORTH;
    }

    @Override
    public void submit(ExhibitRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.speciesId == null || state.speciesId.isEmpty()) {
            return;
        }
        BakedGeoModel model = GeckoLibResources.getBakedModels().getModel(Prehistorica.id("entity/" + state.speciesId));
        if (model == null || model.isMissingno()) {
            return;
        }

        ModelBounds bounds = getFullBounds(model);
        float widthX = Math.max(0.05f, bounds.maxX() - bounds.minX());
        float heightY = Math.max(0.05f, bounds.maxY() - bounds.minY());
        float depthZ = Math.max(0.05f, bounds.maxZ() - bounds.minZ());
        float maxHoriz = Math.max(widthX, depthZ);
        float scale = Math.clamp(Math.min(0.84f / maxHoriz, 0.94f / heightY), 0.12f, 0.88f);

        SpeciesDefinition def = SpeciesRegistry.byId(state.speciesId);
        boolean needsPole = def != null && (def.locomotion() == Locomotion.FLYING
                || (def.locomotion() == Locomotion.AQUATIC && !"trilobite".equals(state.speciesId)));
        float liftY = needsPole ? 0.24f : 0.0f;

        float centerX = (bounds.minX() + bounds.maxX()) * 0.5f;
        float centerZ = (bounds.minZ() + bounds.maxZ()) * 0.5f;
        float yaw = 180.0f - state.facing.toYRot() + state.poseIndex * 90.0f;
        int light = state.lightCoords;

        if (needsPole) {
            float rodTop = 1.0f + liftY + Math.max(0.06f, heightY * scale * 0.42f);
            poseStack.pushPose();
            collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(SLATE_STEEL_TEXTURE), (pose, consumer) -> {
                // Stepped dark-slate socket base matching pedestal cap + slim steel armature rod (1:1 block-pixel UVs)
                drawBoxBlockUv(pose, consumer, 6.5f / 16f, 1.0f, 6.5f / 16f, 9.5f / 16f, 1.0625f, 9.5f / 16f, light, 0xFFFFFFFF);
                drawBoxBlockUv(pose, consumer, 7.25f / 16f, 1.1125f, 7.25f / 16f, 8.75f / 16f, rodTop, 8.75f / 16f, light, 0xFFFFFFFF);
            });
            collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(BRASS_TEXTURE), (pose, consumer) -> {
                // Crisp 1px antique-brass accent collar ring echoing the pedestal's brass trim band
                drawBoxBlockUv(pose, consumer, 6.9f / 16f, 1.0625f, 6.9f / 16f, 9.1f / 16f, 1.1125f, 9.1f / 16f, light, 0xFFFFFFFF);
            });
            poseStack.popPose();
        }

        poseStack.pushPose();
        poseStack.translate(0.5f, 1.0f + liftY, 0.5f);
        poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
        poseStack.scale(scale, scale, scale);
        poseStack.translate(-centerX, -bounds.minY(), -centerZ);

        collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(FOSSIL_TEXTURE), (pose, consumer) -> {
            PoseStack local = new PoseStack();
            local.last().set(pose);
            for (GeoBone bone : model.topLevelBones()) {
                renderBoneRecursive(bone, local, consumer, light, BONE_ARGB, Set.of());
            }
        });

        poseStack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    static ModelBounds getFullBounds(BakedGeoModel model) {
        return FULL_MODEL_BOUNDS.computeIfAbsent(model, m -> computeBounds(m.topLevelBones(), Set.of()));
    }

    static ModelBounds computeBounds(GeoBone root, Set<String> skipChildren) {
        return computeBounds(new GeoBone[]{root}, skipChildren);
    }

    static ModelBounds computeBounds(GeoBone[] roots, Set<String> skipChildren) {
        float[] minMax = new float[]{
                Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY,
                Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY,
                Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY
        };
        PoseStack poseStack = new PoseStack();
        Vector3f tmp = new Vector3f();
        for (GeoBone root : roots) {
            accumulateBoundsRecursive(root, poseStack, tmp, minMax, skipChildren);
        }
        if (!Float.isFinite(minMax[0])) {
            return new ModelBounds(-0.5f, 0.5f, 0.0f, 1.0f, -0.5f, 0.5f);
        }
        return new ModelBounds(minMax[0], minMax[1], minMax[2], minMax[3], minMax[4], minMax[5]);
    }

    private static void accumulateBoundsRecursive(GeoBone bone, PoseStack poseStack, Vector3f tmp,
                                                  float[] minMax, Set<String> skipChildren) {
        if (skipChildren.contains(bone.name())) {
            return;
        }
        poseStack.pushPose();
        bone.translateToPivotPoint(poseStack);
        if (bone.baseRotZ() != 0.0f) poseStack.mulPose(Axis.ZP.rotation(bone.baseRotZ()));
        if (bone.baseRotY() != 0.0f) poseStack.mulPose(Axis.YP.rotation(bone.baseRotY()));
        if (bone.baseRotX() != 0.0f) poseStack.mulPose(Axis.XP.rotation(bone.baseRotX()));
        bone.translateAwayFromPivotPoint(poseStack);

        if (bone instanceof CuboidGeoBone cuboid) {
            for (GeoCube cube : cuboid.cubes) {
                poseStack.pushPose();
                cube.translateToPivotPoint(poseStack);
                cube.rotate(poseStack);
                cube.translateAwayFromPivotPoint(poseStack);
                Matrix4f mat = poseStack.last().pose();
                for (GeoQuad quad : cube.quads()) {
                    if (quad == null) {
                        continue;
                    }
                    for (GeoVertex v : quad.vertices()) {
                        if (v == null) {
                            continue;
                        }
                        mat.transformPosition(v.posX(), v.posY(), v.posZ(), tmp);
                        if (tmp.x < minMax[0]) minMax[0] = tmp.x;
                        if (tmp.x > minMax[1]) minMax[1] = tmp.x;
                        if (tmp.y < minMax[2]) minMax[2] = tmp.y;
                        if (tmp.y > minMax[3]) minMax[3] = tmp.y;
                        if (tmp.z < minMax[4]) minMax[4] = tmp.z;
                        if (tmp.z > minMax[5]) minMax[5] = tmp.z;
                    }
                }
                poseStack.popPose();
            }
        }
        for (GeoBone child : bone.children()) {
            accumulateBoundsRecursive(child, poseStack, tmp, minMax, skipChildren);
        }
        poseStack.popPose();
    }

    static void renderBoneRecursive(GeoBone bone, PoseStack poseStack, VertexConsumer consumer,
                                    int light, int argb, Set<String> skipChildren) {
        if (skipChildren.contains(bone.name())) {
            return;
        }
        poseStack.pushPose();
        bone.translateToPivotPoint(poseStack);
        if (bone.baseRotZ() != 0.0f) poseStack.mulPose(Axis.ZP.rotation(bone.baseRotZ()));
        if (bone.baseRotY() != 0.0f) poseStack.mulPose(Axis.YP.rotation(bone.baseRotY()));
        if (bone.baseRotX() != 0.0f) poseStack.mulPose(Axis.XP.rotation(bone.baseRotX()));
        bone.translateAwayFromPivotPoint(poseStack);

        if (bone instanceof CuboidGeoBone cuboid) {
            for (GeoCube cube : cuboid.cubes) {
                // GeoCube.render mutates poseStack in-place without push/pop, so wrap every cube!
                poseStack.pushPose();
                cube.render(poseStack, consumer, light, OverlayTexture.NO_OVERLAY, argb);
                poseStack.popPose();
            }
        }
        for (GeoBone child : bone.children()) {
            renderBoneRecursive(child, poseStack, consumer, light, argb, skipChildren);
        }
        poseStack.popPose();
    }

    static void drawBoxBlockUv(PoseStack.Pose pose, VertexConsumer consumer,
                               float x0, float y0, float z0, float x1, float y1, float z1,
                               int light, int argb) {
        float vH = Math.min(1.0f, Math.max(0.0f, y1 - y0));
        // +Y (top)
        emitQuadUv(pose, consumer,
                x0, y1, z0, x0, z0,
                x0, y1, z1, x0, z1,
                x1, y1, z1, x1, z1,
                x1, y1, z0, x1, z0,
                0f, 1f, 0f, light, argb);
        // -Y (bottom)
        emitQuadUv(pose, consumer,
                x0, y0, z1, x0, z1,
                x0, y0, z0, x0, z0,
                x1, y0, z0, x1, z0,
                x1, y0, z1, x1, z1,
                0f, -1f, 0f, light, argb);
        // -Z (north)
        emitQuadUv(pose, consumer,
                x1, y1, z0, x1, 0f,
                x1, y0, z0, x1, vH,
                x0, y0, z0, x0, vH,
                x0, y1, z0, x0, 0f,
                0f, 0f, -1f, light, argb);
        // +Z (south)
        emitQuadUv(pose, consumer,
                x0, y1, z1, x0, 0f,
                x0, y0, z1, x0, vH,
                x1, y0, z1, x1, vH,
                x1, y1, z1, x1, 0f,
                0f, 0f, 1f, light, argb);
        // -X (west)
        emitQuadUv(pose, consumer,
                x0, y1, z0, z0, 0f,
                x0, y0, z0, z0, vH,
                x0, y0, z1, z1, vH,
                x0, y1, z1, z1, 0f,
                -1f, 0f, 0f, light, argb);
        // +X (east)
        emitQuadUv(pose, consumer,
                x1, y1, z1, z1, 0f,
                x1, y0, z1, z1, vH,
                x1, y0, z0, z0, vH,
                x1, y1, z0, z0, 0f,
                1f, 0f, 0f, light, argb);
    }

    private static void emitQuadUv(PoseStack.Pose pose, VertexConsumer consumer,
                                   float x0, float y0, float z0, float u0, float v0,
                                   float x1, float y1, float z1, float u1, float v1,
                                   float x2, float y2, float z2, float u2, float v2,
                                   float x3, float y3, float z3, float u3, float v3,
                                   float nx, float ny, float nz,
                                   int light, int argb) {
        consumer.addVertex(pose, x0, y0, z0).setColor(argb).setUv(u0, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        consumer.addVertex(pose, x1, y1, z1).setColor(argb).setUv(u1, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        consumer.addVertex(pose, x2, y2, z2).setColor(argb).setUv(u2, v2).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        consumer.addVertex(pose, x3, y3, z3).setColor(argb).setUv(u3, v3).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
    }

    record ModelBounds(float minX, float maxX, float minY, float maxY, float minZ, float maxZ) {
    }
}
