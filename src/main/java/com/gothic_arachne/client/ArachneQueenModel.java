package com.gothic_arachne.client;

import com.gothic_arachne.GothicArachneMod;
import com.gothic_arachne.entity.ArachneQueenEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class ArachneQueenModel extends GeoModel<ArachneQueenEntity> {
    @Override
    public ResourceLocation getModelResource(ArachneQueenEntity animatable) {
        return new ResourceLocation(GothicArachneMod.MOD_ID, "geo/arachne_queen.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(ArachneQueenEntity animatable) {
        return new ResourceLocation(GothicArachneMod.MOD_ID, "textures/entity/arachne_queen.png");
    }

    @Override
    public ResourceLocation getAnimationResource(ArachneQueenEntity animatable) {
        return new ResourceLocation(GothicArachneMod.MOD_ID, "animations/arachne_queen.animation.json");
    }
}
