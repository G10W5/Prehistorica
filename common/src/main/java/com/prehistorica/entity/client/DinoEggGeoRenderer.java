package com.prehistorica.entity.client;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.prehistorica.entity.DinoEggEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class DinoEggGeoRenderer<R extends EntityRenderState & GeoRenderState> extends GeoEntityRenderer<DinoEggEntity, R> {
    public static final DataTicket<Integer> CRACK_STAGE = DataTicket.create("prehistorica_egg_crack_stage", Integer.class);

    public DinoEggGeoRenderer(EntityRendererProvider.Context context) {
        super(context, new DinoEggGeoModel());
        this.shadowRadius = 0.28f;
    }

    @Override
    public void extractRenderState(DinoEggEntity entity, R renderState, float partialTick) {
        super.extractRenderState(entity, renderState, partialTick);
        renderState.addGeckolibData(CRACK_STAGE, entity.getCrackStage());
    }
}
