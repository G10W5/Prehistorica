package com.prehistorica.entity.client;

import com.geckolib.model.DefaultedEntityGeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import com.prehistorica.Prehistorica;
import com.prehistorica.entity.DinoEntity;
import net.minecraft.resources.Identifier;

public class DinoGeoModel extends DefaultedEntityGeoModel<DinoEntity> {
    private final Identifier[] variantTextures = new Identifier[DinoEntity.COLOR_VARIANT_COUNT];

    public DinoGeoModel(String speciesId) {
        super(Prehistorica.id(speciesId));
        // Variant 0 -> textures/entity/<id>.png, variants 1..3 -> textures/entity/<id>_v<N>.png
        for (int i = 0; i < variantTextures.length; i++) {
            String suffix = i == 0 ? "" : "_v" + i;
            variantTextures[i] = Prehistorica.id("textures/entity/" + speciesId + suffix + ".png");
        }
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        Integer variant = renderState.getGeckolibData(DinoGeoRenderer.COLOR_VARIANT);
        int v = variant == null ? 0 : Math.max(0, Math.min(variantTextures.length - 1, variant));
        return variantTextures[v];
    }
}
