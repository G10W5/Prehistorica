package com.prehistorica.entity.client;

import com.prehistorica.Prehistorica;
import com.prehistorica.entity.TranqArrowEntity;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.resources.Identifier;

public class TranqArrowRenderer extends ArrowRenderer<TranqArrowEntity, ArrowRenderState> {
    public static final Identifier TEXTURE = Prehistorica.id("textures/entity/projectiles/tranq_arrow.png");

    public TranqArrowRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected Identifier getTextureLocation(ArrowRenderState state) {
        return TEXTURE;
    }

    @Override
    public ArrowRenderState createRenderState() {
        return new ArrowRenderState();
    }
}
