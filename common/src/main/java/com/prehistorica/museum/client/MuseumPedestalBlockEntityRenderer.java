package com.prehistorica.museum.client;

import com.geckolib.cache.GeckoLibResources;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.cache.model.cuboid.CuboidGeoBone;
import com.geckolib.cache.model.cuboid.GeoCube;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.prehistorica.Prehistorica;
import com.prehistorica.museum.MuseumPedestalBlock;
import com.prehistorica.museum.MuseumPedestalBlockEntity;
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

/**
 * Renders an articulated 3D miniature fossil skeleton of any registered species on top of the Museum Pedestal.
 */
public class MuseumPedestalBlockEntityRenderer implements BlockEntityRenderer<MuseumPedestalBlockEntity, ExhibitRenderState> {
    private static final Identifier FOSSIL_TEXTURE = Prehistorica.id("textures/block/fossil_bone_tint.png");
    private static final int BONE_ARGB = 0xFFE6DEC8;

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

        SpeciesDefinition def = SpeciesRegistry.byId(state.speciesId);
        float maxDim = def != null ? Math.max(def.hitboxWidth(), def.hitboxHeight()) : 2.0f;
        float scale = Math.clamp(0.95f / Math.max(0.8f, maxDim), 0.28f, 0.85f);
        float yaw = 180.0f - state.facing.toYRot() + state.poseIndex * 90.0f;
        int light = state.lightCoords;

        poseStack.pushPose();
        poseStack.translate(0.5f, 1.01f, 0.5f);
        poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
        poseStack.scale(scale, scale, scale);

        collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(FOSSIL_TEXTURE), (pose, consumer) -> {
            PoseStack local = new PoseStack();
            local.last().set(pose);
            for (GeoBone bone : model.topLevelBones()) {
                renderBoneRecursive(bone, local, consumer, light, BONE_ARGB, false);
            }
        });

        poseStack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    static void renderBoneRecursive(GeoBone bone, PoseStack poseStack, VertexConsumer consumer,
                                    int light, int argb, boolean skipChildrenIfEmpty) {
        poseStack.pushPose();
        bone.translateToPivotPoint(poseStack);
        if (bone.baseRotZ() != 0.0f) poseStack.mulPose(Axis.ZP.rotation(bone.baseRotZ()));
        if (bone.baseRotY() != 0.0f) poseStack.mulPose(Axis.YP.rotation(bone.baseRotY()));
        if (bone.baseRotX() != 0.0f) poseStack.mulPose(Axis.XP.rotation(bone.baseRotX()));
        bone.translateAwayFromPivotPoint(poseStack);

        if (bone instanceof CuboidGeoBone cuboid) {
            for (GeoCube cube : cuboid.cubes) {
                cube.render(poseStack, consumer, light, OverlayTexture.NO_OVERLAY, argb);
            }
        }
        for (GeoBone child : bone.children()) {
            renderBoneRecursive(child, poseStack, consumer, light, argb, skipChildrenIfEmpty);
        }
        poseStack.popPose();
    }
}
