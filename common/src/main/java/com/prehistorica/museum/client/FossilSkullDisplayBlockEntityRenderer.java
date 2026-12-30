package com.prehistorica.museum.client;

import com.geckolib.cache.GeckoLibResources;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.cache.model.cuboid.CuboidGeoBone;
import com.geckolib.cache.model.cuboid.GeoCube;
import com.geckolib.util.RenderUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.prehistorica.Prehistorica;
import com.prehistorica.museum.FossilSkullDisplayBlock;
import com.prehistorica.museum.FossilSkullDisplayBlockEntity;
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

import java.util.Locale;

/**
 * Renders the fossilized skull (head/jaw/crest/horns/beak subtree) of any species on the Fossil Skull Display stand.
 */
public class FossilSkullDisplayBlockEntityRenderer implements BlockEntityRenderer<FossilSkullDisplayBlockEntity, ExhibitRenderState> {
    private static final Identifier FOSSIL_TEXTURE = Prehistorica.id("textures/block/fossil_bone_tint.png");
    private static final int BONE_ARGB = 0xFFEAE2CC;

    public FossilSkullDisplayBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public ExhibitRenderState createRenderState() {
        return new ExhibitRenderState();
    }

    @Override
    public void extractRenderState(FossilSkullDisplayBlockEntity be, ExhibitRenderState state, float partialTicks,
                                   Vec3 cameraPos, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPos, breakProgress);
        state.speciesId = be.getSpeciesId();
        state.poseIndex = be.getPoseIndex();
        var bs = be.getBlockState();
        state.facing = bs.hasProperty(FossilSkullDisplayBlock.FACING) ? bs.getValue(FossilSkullDisplayBlock.FACING) : Direction.NORTH;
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
        GeoBone headBone = findHeadBone(model);
        float yaw = 180.0f - state.facing.toYRot() + state.poseIndex * 90.0f;
        int light = state.lightCoords;

        poseStack.pushPose();
        poseStack.translate(0.5f, headBone != null ? 0.68f : 0.62f, 0.5f);
        poseStack.mulPose(Axis.YP.rotationDegrees(yaw));

        if (headBone != null) {
            float pivotX = headBone.pivotX() / 16.0f;
            float pivotY = headBone.pivotY() / 16.0f;
            float pivotZ = headBone.pivotZ() / 16.0f;
            poseStack.scale(0.85f, 0.85f, 0.85f);
            poseStack.translate(-pivotX, -pivotY + 0.12f, -pivotZ + 0.12f);
            collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(FOSSIL_TEXTURE), (pose, consumer) -> {
                PoseStack local = new PoseStack();
                local.last().set(pose);
                MuseumPedestalBlockEntityRenderer.renderBoneRecursive(headBone, local, consumer, light, BONE_ARGB, false);
            });
        } else {
            poseStack.scale(0.45f, 0.45f, 0.45f);
            collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(FOSSIL_TEXTURE), (pose, consumer) -> {
                PoseStack local = new PoseStack();
                local.last().set(pose);
                for (GeoBone bone : model.topLevelBones()) {
                    MuseumPedestalBlockEntityRenderer.renderBoneRecursive(bone, local, consumer, light, BONE_ARGB, false);
                }
            });
        }

        poseStack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Nullable
    private static GeoBone findHeadBone(BakedGeoModel model) {
        for (GeoBone bone : model.topLevelBones()) {
            GeoBone found = searchHead(bone);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    @Nullable
    private static GeoBone searchHead(GeoBone bone) {
        String n = bone.name().toLowerCase(Locale.ROOT);
        if (n.equals("head") || n.equals("skull")) {
            return bone;
        }
        for (GeoBone child : bone.children()) {
            GeoBone found = searchHead(child);
            if (found != null) {
                return found;
            }
        }
        return null;
    }
}
