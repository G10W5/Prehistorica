package com.prehistorica.entity.client;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.prehistorica.entity.DinoEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class DinoGeoRenderer<R extends LivingEntityRenderState & GeoRenderState> extends GeoEntityRenderer<DinoEntity, R> {
    public static final DataTicket<Float> VISUAL_SCALE = DataTicket.create("prehistorica_visual_scale", Float.class);
    public static final DataTicket<Integer> COLOR_VARIANT = DataTicket.create("prehistorica_color_variant", Integer.class);
    public static final DataTicket<Boolean> STRANDED_FISH = DataTicket.create("prehistorica_stranded_fish", Boolean.class);

    public DinoGeoRenderer(EntityRendererProvider.Context context, String speciesId) {
        super(context, new DinoGeoModel(speciesId));
        this.shadowRadius = 0.6f;
    }

    @Override
    public void extractRenderState(DinoEntity entity, R renderState, float partialTick) {
        float scale = entity.getVisualScale();
        this.shadowRadius = Math.max(0.3f, 0.45f * scale);
        super.extractRenderState(entity, renderState, partialTick);
        renderState.addGeckolibData(VISUAL_SCALE, scale);
        renderState.addGeckolibData(COLOR_VARIANT, entity.getColorVariant());
        renderState.addGeckolibData(STRANDED_FISH, entity.isPrehistoricFish() && !entity.isInWater());
    }

    @Override
    public void scaleModelForRender(RenderPassInfo<R> renderPassInfo, float widthScale, float heightScale) {
        Float scale = renderPassInfo.getGeckolibData(VISUAL_SCALE);
        float factor = scale != null ? scale : 1.0f;
        super.scaleModelForRender(renderPassInfo, widthScale * factor, heightScale * factor);
    }

    @Override
    protected void applyRotations(RenderPassInfo<R> renderPassInfo, PoseStack poseStack, float nativeScale) {
        super.applyRotations(renderPassInfo, poseStack, nativeScale);
        Boolean strandedFish = renderPassInfo.getGeckolibData(STRANDED_FISH);
        if (Boolean.TRUE.equals(strandedFish)) {
            Float scale = renderPassInfo.getGeckolibData(VISUAL_SCALE);
            float factor = scale != null ? scale : 1.0f;
            poseStack.translate(0.0f, 0.22f * factor, 0.0f);
            poseStack.mulPose(Axis.ZP.rotationDegrees(90.0f));
        }
    }
}
