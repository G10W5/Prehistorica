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
 * Renders either custom player-written text or localized species details onto the front face
 * of Exhibit Info Plaques via MC 26.4.1 SubmitNodeCollector.submitText.
 */
public class ExhibitPlaqueBlockEntityRenderer implements BlockEntityRenderer<ExhibitPlaqueBlockEntity, ExhibitRenderState> {
    private static final float BASE_SCALE = 0.0074F;
    private static final float MAX_TEXT_WIDTH = 94.0F;
    private static final int[] CUSTOM_COLORS = {0xFFFFE29A, 0xFFE8EEF2, 0xFFD4DEE6, 0xFFC0D0DE};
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
        state.lines = be.getLinesCopy();
        state.hasCustomText = be.hasCustomText();
        var bs = be.getBlockState();
        state.facing = bs.hasProperty(ExhibitPlaqueBlock.FACING) ? bs.getValue(ExhibitPlaqueBlock.FACING) : Direction.NORTH;
        state.face = bs.hasProperty(ExhibitPlaqueBlock.FACE) ? bs.getValue(ExhibitPlaqueBlock.FACE) : AttachFace.FLOOR;
    }

    @Override
    public void submit(ExhibitRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        FormattedCharSequence[] seqs = new FormattedCharSequence[4];
        int[] colors = new int[4];
        int count = 0;

        if (state.hasCustomText) {
            for (int i = 0; i < 4; i++) {
                String line = state.lines != null && i < state.lines.length ? state.lines[i] : "";
                if (!line.isBlank()) {
                    seqs[count] = Component.literal(line).getVisualOrderText();
                    colors[count] = CUSTOM_COLORS[i];
                    count++;
                }
            }
        } else if (state.speciesId != null && !state.speciesId.isEmpty()) {
            SpeciesDefinition def = SpeciesRegistry.byId(state.speciesId);
            if (def == null) {
                return;
            }
            int tempColor = switch (def.temperament()) {
                case AGGRESSIVE -> 0xFFFF6B5E;
                case TERRITORIAL -> 0xFFFFBE55;
                case NEUTRAL -> 0xFFAED8FF;
                case DOCILE, SKITTISH -> 0xFF7BE392;
            };
            seqs[0] = Component.translatable("entity.prehistorica." + def.id()).getVisualOrderText();
            colors[0] = 0xFFFFE29A;
            seqs[1] = Component.translatable("diet.prehistorica." + def.diet().name().toLowerCase()).getVisualOrderText();
            colors[1] = 0xFFE8EEF2;
            seqs[2] = Component.translatable("temperament.prehistorica." + def.temperament().name().toLowerCase()).getVisualOrderText();
            colors[2] = tempColor;
            seqs[3] = Component.translatable("locomotion.prehistorica." + def.locomotion().name().toLowerCase()).getVisualOrderText();
            colors[3] = 0xFFB8C7D6;
            count = 4;
        }

        if (count == 0) {
            return;
        }

        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-state.facing.toYRot()));

        if (state.face == AttachFace.WALL) {
            // Wall plaque slab is [1,3,14]..[15,13,16]: #face is on north (local z = -0.375, facing +Z).
            poseStack.translate(0.0F, 0.0F, -0.369F);
        } else {
            // Floor plaque board is [1,7.5,7]..[15,15.5,9] tilted +22.5 deg around X at [8,11.5,8].
            // In local +Z=facing frame: pivot is (0, +0.21875, 0), tilt top backward (-22.5 deg), #face at +0.0625.
            poseStack.translate(0.0F, 0.21875F, 0.0F);
            poseStack.mulPose(Axis.XP.rotationDegrees(-22.5F));
            poseStack.translate(0.0F, 0.0F, 0.069F);
        }

        poseStack.scale(BASE_SCALE, -BASE_SCALE, BASE_SCALE);

        float lineStep = 11.2F;
        float startY = -((count - 1) * lineStep) / 2.0F - 4.0F;
        for (int i = 0; i < count; i++) {
            FormattedCharSequence seq = seqs[i];
            int width = this.font.width(seq);
            float y = startY + i * lineStep;
            if (width > MAX_TEXT_WIDTH) {
                float fit = MAX_TEXT_WIDTH / width;
                poseStack.pushPose();
                poseStack.translate(0.0F, y + 4.0F, 0.0F);
                poseStack.scale(fit, fit, 1.0F);
                collector.submitText(poseStack, -width / 2.0F, -4.0F, seq,
                        false, Font.DisplayMode.POLYGON_OFFSET, state.lightCoords, colors[i], 0, 0);
                poseStack.popPose();
            } else {
                collector.submitText(poseStack, -width / 2.0F, y, seq,
                        false, Font.DisplayMode.POLYGON_OFFSET, state.lightCoords, colors[i], 0, 0);
            }
        }

        poseStack.popPose();
    }
}
