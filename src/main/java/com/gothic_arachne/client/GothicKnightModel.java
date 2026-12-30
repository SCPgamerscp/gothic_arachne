package com.gothic_arachne.client;

import com.gothic_arachne.GothicArachneMod;
import com.gothic_arachne.entity.GothicKnightEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class GothicKnightModel extends GeoModel<GothicKnightEntity> {
    @Override
    public ResourceLocation getModelResource(GothicKnightEntity animatable) {
        return new ResourceLocation(GothicArachneMod.MOD_ID, "geo/gothic_knight.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(GothicKnightEntity animatable) {
        return new ResourceLocation(GothicArachneMod.MOD_ID, "textures/entity/gothic_knight.png");
    }

    @Override
    public ResourceLocation getAnimationResource(GothicKnightEntity animatable) {
        return new ResourceLocation(GothicArachneMod.MOD_ID, "animations/gothic_knight.animation.json");
    }
}
