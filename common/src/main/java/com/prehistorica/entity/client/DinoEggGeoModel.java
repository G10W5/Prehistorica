package com.prehistorica.entity.client;

import com.geckolib.model.DefaultedEntityGeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import com.prehistorica.Prehistorica;
import com.prehistorica.entity.DinoEggEntity;
import net.minecraft.resources.Identifier;

public class DinoEggGeoModel extends DefaultedEntityGeoModel<DinoEggEntity> {
    private static final Identifier[] STAGE_TEXTURES = new Identifier[]{
            Prehistorica.id("textures/entity/dino_egg_0.png"),
            Prehistorica.id("textures/entity/dino_egg_1.png"),
            Prehistorica.id("textures/entity/dino_egg_2.png"),
            Prehistorica.id("textures/entity/dino_egg_3.png"),
    };

    public DinoEggGeoModel() {
        super(Prehistorica.id("dino_egg"));
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        Integer stage = renderState.getGeckolibData(DinoEggGeoRenderer.CRACK_STAGE);
        int idx = stage == null ? 0 : Math.max(0, Math.min(STAGE_TEXTURES.length - 1, stage));
        return STAGE_TEXTURES[idx];
    }
}
