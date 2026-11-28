package com.prehistorica.entity.client;

import com.geckolib.model.DefaultedEntityGeoModel;
import com.prehistorica.Prehistorica;
import com.prehistorica.entity.DinoEntity;

public class DinoGeoModel extends DefaultedEntityGeoModel<DinoEntity> {
    public DinoGeoModel(String speciesId) {
        super(Prehistorica.id(speciesId));
    }
}
