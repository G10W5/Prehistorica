package com.prehistorica.museum.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.prehistorica.museum.ExhibitPlaqueBlock;
import com.prehistorica.museum.ExhibitPlaqueBlockEntity;
import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Renders localized species name, diet/locomotion, and danger rating onto Exhibit Info Plaques
 * via MC 26.4.1 OrderedSubmitNodeCollector.submitText.
 */
public class ExhibitPlaqueBlockEntityRenderer implements BlockEntityRenderer<ExhibitPlaqueBlockEntity, ExhibitRenderState> {
    private final Font font;

    public ExhibitPlaqueBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.font();
    }

    @Override
    public ExhibitRenderState createRenderState() {
        return new ExhibitRenderState();
    }

    @Override
    public void extractRenderState(ExhibitPlaqueBlockEntity be, ExhibitRenderState state, float partialTicks,
                                   Vec3 cameraPos, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPos, breakProgress);
        state.speciesId = be.getSpeciesId();
        var bs = be.getBlockState();
        state.facing = bs.hasProperty(ExhibitPlaqueBlock.FACING) ? bs.getValue(ExhibitPlaqueBlock.FACING) : Direction.NORTH;
        state.face = bs.hasProperty(ExhibitPlaqueBlock.FACE) ? bs.getValue(ExhibitPlaqueBlock.FACE) : AttachFace.FLOOR;
    }

    @Override
    public void submit(ExhibitRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.speciesId == null || state.speciesId.isEmpty()) {
            return;
        }
        SpeciesDefinition def = SpeciesRegistry.byId(state.speciesId);
        if (def == null) {
            return;
        }

        Component title = Component.translatable("entity.prehistorica." + def.id());
        Component lineDiet = Component.translatable("diet.prehistorica." + def.diet().name().toLowerCase());
        Component lineTemp = Component.translatable("temperament.prehistorica." + def.temperament().name().toLowerCase());

        int tempColor = switch (def.temperament()) {
            case AGGRESSIVE -> 0xFFFF6B5E;
            case TERRITORIAL -> 0xFFFFBE55;
            case NEUTRAL -> 0xFFAED8FF;
            case DOCILE, SKITTISH -> 0xFF7BE392;
        };

        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-state.facing.toYRot()));

        if (state.face == AttachFace.WALL) {
            poseStack.translate(0.0F, 0.0F, 0.368F);
        } else {
            poseStack.translate(0.0F, 0.195F, -0.19F);
            poseStack.mulPose(Axis.XP.rotationDegrees(-22.5F));
            poseStack.translate(0.0F, 0.0F, -0.072F);
        }

        float scale = 0.0085F;
        poseStack.scale(scale, -scale, scale);

        FormattedCharSequence tSeq = title.getVisualOrderText();
        FormattedCharSequence dSeq = lineDiet.getVisualOrderText();
        FormattedCharSequence rSeq = lineTemp.getVisualOrderText();

        collector.submitText(poseStack, -this.font.width(tSeq) / 2.0F, -14.0F, tSeq,
                false, Font.DisplayMode.POLYGON_OFFSET, state.lightCoords, 0xFFFFE29A, 0, 0);
        collector.submitText(poseStack, -this.font.width(dSeq) / 2.0F, -1.0F, dSeq,
                false, Font.DisplayMode.POLYGON_OFFSET, state.lightCoords, 0xFFE6ECF2, 0, 0);
        collector.submitText(poseStack, -this.font.width(rSeq) / 2.0F, 11.0F, rSeq,
                false, Font.DisplayMode.POLYGON_OFFSET, state.lightCoords, tempColor, 0, 0);

        poseStack.popPose();
    }
}
