package com.prehistorica.museum.client;

import com.geckolib.cache.GeckoLibResources;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.cache.model.GeoBone;
import com.mojang.blaze3d.vertex.PoseStack;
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
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Renders the fossilized skull (head/jaw/crest/horns/beak subtree) of any species on the Fossil Skull Display stand.
 */
public class FossilSkullDisplayBlockEntityRenderer implements BlockEntityRenderer<FossilSkullDisplayBlockEntity, ExhibitRenderState> {
    private static final Identifier FOSSIL_TEXTURE = Prehistorica.id("textures/block/fossil_bone_tint.png");
    private static final int BONE_ARGB = 0xFFEAE2CC;
    private static final float ROD_TOP_Y = 11.5f / 16.0f;
    private static final Set<String> MAMMOTH_SOFT_PARTS = Set.of("ear_l", "ear_r", "trunk_1");
    private static final Map<BakedGeoModel, MuseumPedestalBlockEntityRenderer.ModelBounds> SKULL_BOUNDS =
            Collections.synchronizedMap(new WeakHashMap<>());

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

        boolean useFullModel = "ammonite".equals(state.speciesId);
        GeoBone headBone = useFullModel ? null : findHeadBone(model);
        Set<String> skipChildren = "woolly_mammoth".equals(state.speciesId) ? MAMMOTH_SOFT_PARTS : Set.of();

        MuseumPedestalBlockEntityRenderer.ModelBounds bounds = SKULL_BOUNDS.computeIfAbsent(model, m -> {
            if (headBone != null) {
                return MuseumPedestalBlockEntityRenderer.computeBounds(headBone, skipChildren);
            }
            return MuseumPedestalBlockEntityRenderer.computeBounds(m.topLevelBones(), Set.of());
        });

        float widthX = Math.max(0.05f, bounds.maxX() - bounds.minX());
        float heightY = Math.max(0.05f, bounds.maxY() - bounds.minY());
        float depthZ = Math.max(0.05f, bounds.maxZ() - bounds.minZ());
        float maxHoriz = Math.max(widthX, depthZ);
        float scale = Math.clamp(Math.min(0.62f / maxHoriz, 0.56f / heightY), 0.20f, 1.05f);

        float centerX = (bounds.minX() + bounds.maxX()) * 0.5f;
        float centerZ = (bounds.minZ() + bounds.maxZ()) * 0.5f;
        float yaw = 180.0f - state.facing.toYRot() + state.poseIndex * 90.0f;
        int light = state.lightCoords;

        poseStack.pushPose();
        poseStack.translate(0.5f, ROD_TOP_Y, 0.5f);
        poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
        poseStack.scale(scale, scale, scale);
        poseStack.translate(-centerX, -bounds.minY(), -centerZ);

        collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(FOSSIL_TEXTURE), (pose, consumer) -> {
            PoseStack local = new PoseStack();
            local.last().set(pose);
            if (headBone != null) {
                MuseumPedestalBlockEntityRenderer.renderBoneRecursive(headBone, local, consumer, light, BONE_ARGB, skipChildren);
            } else {
                for (GeoBone bone : model.topLevelBones()) {
                    MuseumPedestalBlockEntityRenderer.renderBoneRecursive(bone, local, consumer, light, BONE_ARGB, Set.of());
                }
            }
        });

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
